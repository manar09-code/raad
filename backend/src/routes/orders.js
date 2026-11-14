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

// Charges the 50% deposit. On success the order becomes "pending" and the restaurant can see it (RG02)
async function chargeDeposit(order, card) {
  const { ok, data } = await callPayment('/charge', {
    amount: order.depositAmount,
    card,
    idempotencyKey: `order-${order._id}-deposit`,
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

// POST /api/orders (client places an order and pays the deposit)
router.post('/', allowRoles('client'), wrap(async (req, res) => {
  const { restaurantId, items, deliveryAddress, balanceMethod, card } = req.body;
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
  });

  const result = await chargeDeposit(order, card);
  if (!result.ok) {
    return res.status(402).json({ message: 'Payment failed', reason: result.reason, orderId: order._id });
  }
  res.status(201).json(order);
}));

// GET /api/orders/mine (client order history)
router.get('/mine', allowRoles('client'), wrap(async (req, res) => {
  res.json(await Order.find({ clientId: req.user._id }).sort({ createdAt: -1 }).populate('restaurantId', 'name phone'));
}));

// GET /api/orders/restaurant (orders of the logged-in restaurant, paid deposits only)
router.get('/restaurant', allowRoles('restaurant'), wrap(async (req, res) => {
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  const filter = { restaurantId: restaurant._id, status: { $ne: 'awaiting_payment' } };
  if (req.query.status) filter.status = req.query.status;
  res.json(await Order.find(filter).sort({ createdAt: -1 }).populate('clientId', 'name phone'));
}));

// GET /api/orders/:id (client follows one of their orders)
router.get('/:id', allowRoles('client'), wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const order = await Order.findOne({ _id: req.params.id, clientId: req.user._id });
  if (!order) return res.status(404).json({ message: 'Order not found' });
  const payments = await Payment.find({ orderId: order._id });
  res.json({ order, payments });
}));

// POST /api/orders/:id/pay (client retries the deposit after a failed payment)
router.post('/:id/pay', allowRoles('client'), wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id) || !req.body.card) {
    return res.status(400).json({ message: 'Valid id and card are required' });
  }
  const order = await Order.findOne({ _id: req.params.id, clientId: req.user._id });
  if (!order) return res.status(404).json({ message: 'Order not found' });
  if (order.status !== 'awaiting_payment') return res.status(400).json({ message: `Order is ${order.status}` });
  const result = await chargeDeposit(order, req.body.card);
  if (!result.ok) return res.status(402).json({ message: 'Payment failed', reason: result.reason });
  res.json(order);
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

module.exports = router;
