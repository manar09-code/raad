const express = require('express');
const mongoose = require('mongoose');
const Order = require('../models/Order');
const Payment = require('../models/Payment');
const Restaurant = require('../models/Restaurant');
const MenuItem = require('../models/MenuItem');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();
router.use(auth);

// Amounts are in dinars with 3 decimals (millimes)
const round3 = (n) => Math.round(n * 1000) / 1000;

// The gateway token never leaves the API
function publicOrder(order) {
  const data = order.toObject();
  delete data.cardToken;
  return data;
}

// Calls the payment microservice. The card is forwarded and never saved or logged here.
async function callPayment(path, body) {
  try {
    const response = await fetch(process.env.PAYMENT_URL + path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    return { ok: response.ok, data: await response.json() };
  } catch (err) {
    return { ok: false, data: { reason: 'payment_service_unavailable' } };
  }
}

// Charges the 50% deposit. On success the order becomes "pending" and the restaurant can see it (RG02).
// When the balance is paid online, the gateway also returns a token so the second half can be charged at delivery.
async function chargeDeposit(order, card) {
  const { ok, data } = await callPayment('/charge', {
    amount: order.depositAmount,
    card,
    idempotencyKey: `order-${order._id}-deposit`,
    saveToken: order.balanceMethod === 'online',
  });
  await Payment.create({
    orderId: order._id,
    type: 'deposit',
    method: 'card',
    amount: order.depositAmount,
    status: ok ? 'succeeded' : 'failed',
    providerRef: ok ? data.ref : undefined,
  });
  if (ok) {
    if (data.cardToken) order.cardToken = data.cardToken;
    order.status = 'pending';
    await order.save();
  }
  return { ok, reason: data.reason };
}

// Refunds the deposit (cancellation or rejection, RG03 and RG04)
async function refundDeposit(order) {
  const payment = await Payment.findOne({ orderId: order._id, type: 'deposit', status: 'succeeded' });
  if (!payment) return;
  const { ok } = await callPayment('/refund', { ref: payment.providerRef });
  if (!ok) throw new Error('Refund failed, please try again');
  payment.status = 'refunded';
  await payment.save();
}

// ---------------------------------------------------------------- client

// POST /api/orders (client places an order and pays the deposit)
router.post('/', allowRoles('client'), wrap(async (req, res) => {
  const { restaurantId, items, deliveryAddress, balanceMethod, card, note } = req.body;
  if (!mongoose.isValidObjectId(restaurantId) || !Array.isArray(items) || items.length === 0 || !deliveryAddress || !card) {
    return res.status(400).json({ message: 'restaurantId, items, deliveryAddress and card are required' });
  }
  const restaurant = await Restaurant.findById(restaurantId);
  if (!restaurant) return res.status(404).json({ message: 'Restaurant not found' });
  if (!restaurant.isOpen) return res.status(400).json({ message: 'Restaurant is closed' });

  // Build the order lines with the real prices from the database
  const lines = [];
  let total = 0;
  for (const entry of items) {
    const quantity = parseInt(entry.quantity, 10);
    if (!mongoose.isValidObjectId(entry.menuItemId) || !(quantity >= 1)) {
      return res.status(400).json({ message: 'Invalid item' });
    }
    const dish = await MenuItem.findOne({ _id: entry.menuItemId, restaurantId, available: true });
    if (!dish) return res.status(400).json({ message: 'A dish is not available' });
    lines.push({ menuItemId: dish._id, name: dish.name, price: dish.price, quantity });
    total += dish.price * quantity;
  }

  total = round3(total);
  const depositAmount = round3(total / 2); // RG01
  const balanceAmount = round3(total - depositAmount);

  const order = await Order.create({
    clientId: req.user._id,
    restaurantId,
    items: lines,
    total,
    depositAmount,
    balanceAmount,
    balanceMethod: balanceMethod === 'online' ? 'online' : 'cash',
    deliveryAddress,
    note: typeof note === 'string' ? note.trim().slice(0, 200) : undefined,
  });

  const result = await chargeDeposit(order, card);
  if (!result.ok) {
    return res.status(402).json({ message: 'Payment failed', reason: result.reason, orderId: order._id });
  }
  res.status(201).json(publicOrder(order));
}));

// GET /api/orders/mine (client order history)
router.get('/mine', allowRoles('client'), wrap(async (req, res) => {
  res.json(await Order.find({ clientId: req.user._id }).sort({ createdAt: -1 }).populate('restaurantId', 'name phone'));
}));

// ---------------------------------------------------------------- restaurant

// GET /api/orders/restaurant (orders of the logged-in restaurant, paid deposits only)
router.get('/restaurant', allowRoles('restaurant'), wrap(async (req, res) => {
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  const filter = { restaurantId: restaurant._id, status: { $ne: 'awaiting_payment' } };
  if (req.query.status) filter.status = req.query.status;
  res.json(await Order.find(filter).sort({ createdAt: -1 }).populate('clientId', 'name phone'));
}));

// ---------------------------------------------------------------- driver (these routes must stay before /:id)

// GET /api/orders/available (ready orders that no driver has taken yet, RG05)
router.get('/available', allowRoles('driver'), wrap(async (req, res) => {
  res.json(await Order.find({ status: 'ready', driverId: null }).sort({ updatedAt: 1 }).populate('restaurantId', 'name phone city'));
}));

// GET /api/orders/deliveries (the driver's own deliveries, with restaurant and client contacts)
router.get('/deliveries', allowRoles('driver'), wrap(async (req, res) => {
  res.json(
    await Order.find({ driverId: req.user._id })
      .sort({ updatedAt: -1 })
      .limit(50)
      .populate('restaurantId', 'name phone city')
      .populate('clientId', 'name phone')
  );
}));

// ---------------------------------------------------------------- client again

// GET /api/orders/:id (client follows one of their orders)
router.get('/:id', allowRoles('client'), wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const found = await Order.findOne({ _id: req.params.id, clientId: req.user._id })
    .populate('restaurantId', 'name phone')
    .populate('driverId', 'name phone');
  if (!found) return res.status(404).json({ message: 'Order not found' });
  const payments = await Payment.find({ orderId: found._id });

  // The restaurant and driver contacts are sent beside the order, so the app can show call buttons
  const order = found.toObject();
  const restaurant = order.restaurantId && order.restaurantId.name ? { name: order.restaurantId.name, phone: order.restaurantId.phone } : null;
  const driver = order.driverId && order.driverId.name ? { name: order.driverId.name, phone: order.driverId.phone } : null;
  order.restaurantId = order.restaurantId && order.restaurantId._id ? order.restaurantId._id : order.restaurantId;
  order.driverId = order.driverId && order.driverId._id ? order.driverId._id : order.driverId;
  res.json({ order, payments, restaurant, driver });
}));

// POST /api/orders/:id/pay (client retries the deposit after a failed payment)
router.post('/:id/pay', allowRoles('client'), wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id) || !req.body || !req.body.card) {
    return res.status(400).json({ message: 'Valid id and card are required' });
  }
  const order = await Order.findOne({ _id: req.params.id, clientId: req.user._id });
  if (!order) return res.status(404).json({ message: 'Order not found' });
  if (order.status !== 'awaiting_payment') return res.status(400).json({ message: `Order is ${order.status}` });
  const result = await chargeDeposit(order, req.body.card);
  if (!result.ok) return res.status(402).json({ message: 'Payment failed', reason: result.reason });
  res.json(publicOrder(order));
}));

// PATCH /api/orders/:id/cancel (client cancels before the restaurant accepts, RG03)
router.patch('/:id/cancel', allowRoles('client'), wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const order = await Order.findOne({ _id: req.params.id, clientId: req.user._id });
  if (!order) return res.status(404).json({ message: 'Order not found' });
  if (order.status !== 'pending') return res.status(400).json({ message: `Order is ${order.status}, it can no longer be cancelled` });
  await refundDeposit(order);
  order.status = 'cancelled';
  await order.save();
  res.json(order);
}));

// ---------------------------------------------------------------- restaurant again

// Finds an order only if it belongs to the logged-in restaurant (RG08)
async function findRestaurantOrder(req) {
  if (!mongoose.isValidObjectId(req.params.id)) return null;
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return null;
  return Order.findOne({ _id: req.params.id, restaurantId: restaurant._id });
}

// PATCH /api/orders/:id/accept
router.patch('/:id/accept', allowRoles('restaurant'), wrap(async (req, res) => {
  const order = await findRestaurantOrder(req);
  if (!order) return res.status(404).json({ message: 'Order not found' });
  if (order.status !== 'pending') return res.status(400).json({ message: `Order is ${order.status}` });
  order.status = 'accepted';
  await order.save();
  res.json(order);
}));

// PATCH /api/orders/:id/reject (the deposit is refunded, RG04)
router.patch('/:id/reject', allowRoles('restaurant'), wrap(async (req, res) => {
  const order = await findRestaurantOrder(req);
  if (!order) return res.status(404).json({ message: 'Order not found' });
  if (order.status !== 'pending') return res.status(400).json({ message: `Order is ${order.status}` });
  await refundDeposit(order);
  order.status = 'rejected';
  await order.save();
  res.json(order);
}));

// PATCH /api/orders/:id/ready (drivers can then see it, RG05)
router.patch('/:id/ready', allowRoles('restaurant'), wrap(async (req, res) => {
  const order = await findRestaurantOrder(req);
  if (!order) return res.status(404).json({ message: 'Order not found' });
  if (order.status !== 'accepted') return res.status(400).json({ message: `Order is ${order.status}` });
  order.status = 'ready';
  await order.save();
  res.json(order);
}));

// ---------------------------------------------------------------- driver again

// PATCH /api/orders/:id/take (the driver accepts the delivery; only one driver can win, RG05 and RG06)
router.patch('/:id/take', allowRoles('driver'), wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const order = await Order.findOneAndUpdate(
    { _id: req.params.id, status: 'ready', driverId: null },
    { driverId: req.user._id },
    { new: true }
  );
  if (!order) return res.status(409).json({ message: 'This order is no longer available' });
  res.json(order);
}));

// Finds a delivery only if it is assigned to the logged-in driver (RG06)
function findMyDelivery(req) {
  if (!mongoose.isValidObjectId(req.params.id)) return null;
  return Order.findOne({ _id: req.params.id, driverId: req.user._id }).select('+cardToken');
}

// PATCH /api/orders/:id/pickup (the driver has the food)
router.patch('/:id/pickup', allowRoles('driver'), wrap(async (req, res) => {
  const order = await findMyDelivery(req);
  if (!order) return res.status(404).json({ message: 'Delivery not found' });
  if (order.status !== 'ready') return res.status(400).json({ message: `Order is ${order.status}` });
  order.status = 'picked_up';
  await order.save();
  res.json(publicOrder(order));
}));

// PATCH /api/orders/:id/deliver (the driver hands the order over and the balance is settled)
// Cash: the driver confirms the money was collected. Online: the saved card token is charged.
// If the online charge fails, the driver can send { "collectCash": true } to take the balance in cash instead.
router.patch('/:id/deliver', allowRoles('driver'), wrap(async (req, res) => {
  const order = await findMyDelivery(req);
  if (!order) return res.status(404).json({ message: 'Delivery not found' });
  if (order.status !== 'picked_up') return res.status(400).json({ message: `Order is ${order.status}` });

  const collectCash = order.balanceMethod === 'cash' || (req.body && req.body.collectCash === true);
  if (collectCash) {
    await Payment.create({
      orderId: order._id,
      type: 'balance',
      method: 'cash',
      amount: order.balanceAmount,
      status: 'succeeded',
    });
  } else {
    const { ok, data } = await callPayment('/charge', {
      amount: order.balanceAmount,
      cardToken: order.cardToken,
      idempotencyKey: `order-${order._id}-balance`,
    });
    await Payment.create({
      orderId: order._id,
      type: 'balance',
      method: 'card',
      amount: order.balanceAmount,
      status: ok ? 'succeeded' : 'failed',
      providerRef: ok ? data.ref : undefined,
    });
    if (!ok) {
      return res.status(402).json({ message: 'Online payment of the balance failed', reason: data.reason });
    }
  }

  order.status = 'delivered';
  await order.save();
  res.json(publicOrder(order));
}));

module.exports = router;


