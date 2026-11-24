// Administration routes: users, restaurants, payments and the statistics of the dashboard.
// Base path: /api/admin. Admin accounts only.
const express = require('express');
const bcrypt = require('bcryptjs');
const mongoose = require('mongoose');
const User = require('../models/User');
const Restaurant = require('../models/Restaurant');
const Order = require('../models/Order');
const Payment = require('../models/Payment');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();

// All admin routes are only for the admin role
router.use(auth, allowRoles('admin'));

// GET /api/admin/users (list all users, without password hashes)
router.get('/users', wrap(async (req, res) => {
  // '-passwordHash' means "all fields except the password hash"
  res.json(await User.find({}, '-passwordHash').sort({ createdAt: -1 }));
}));

// PATCH /api/admin/users/:id/active (enable or disable an account)
router.patch('/users/:id/active', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  // Safety: an admin cannot lock themselves out
  if (req.params.id === String(req.user._id)) {
    return res.status(400).json({ message: 'You cannot disable your own account' });
  }
  const user = await User.findByIdAndUpdate(req.params.id, { isActive: !!req.body.isActive }, { new: true });
  if (!user) return res.status(404).json({ message: 'User not found' });
  res.json({ id: user._id, email: user.email, isActive: user.isActive });
}));

// POST /api/admin/restaurants (create a restaurant and its owner account)
router.post('/restaurants', wrap(async (req, res) => {
  const { ownerName, email, password, name, cuisine, city, phone } = req.body;
  if (!ownerName || !email || !password || !name) {
    return res.status(400).json({ message: 'ownerName, email, password and name are required' });
  }
  const exists = await User.findOne({ email: email.toLowerCase() });
  if (exists) return res.status(409).json({ message: 'Email already used' });

  // Two documents are created: the owner account (role restaurant) and the restaurant itself.
  // This is the only way to create a restaurant account, since nobody can register as one.
  const passwordHash = await bcrypt.hash(password, 10);
  const owner = await User.create({ name: ownerName, email, passwordHash, role: 'restaurant', phone });
  const restaurant = await Restaurant.create({ ownerId: owner._id, name, cuisine, city, phone });
  res.status(201).json({ restaurant, owner: { id: owner._id, email: owner.email } });
}));

// GET /api/admin/restaurants (all restaurants with their owner)
router.get('/restaurants', wrap(async (req, res) => {
  // populate replaces the ownerId by the name and email of the owner
  res.json(await Restaurant.find().sort({ name: 1 }).populate('ownerId', 'name email'));
}));

// PATCH /api/admin/restaurants/:id (edit information, open or closed)
router.patch('/restaurants/:id', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  // Only the allowed fields that were sent are updated
  const update = {};
  ['name', 'cuisine', 'city', 'phone', 'imageUrl', 'isOpen'].forEach((field) => {
    if (req.body[field] !== undefined) update[field] = req.body[field];
  });
  const restaurant = await Restaurant.findByIdAndUpdate(req.params.id, update, { new: true });
  if (!restaurant) return res.status(404).json({ message: 'Restaurant not found' });
  res.json(restaurant);
}));

// GET /api/admin/payments (latest 200 payments)
router.get('/payments', wrap(async (req, res) => {
  res.json(await Payment.find().sort({ createdAt: -1 }).limit(200).populate('orderId', 'total status'));
}));

// GET /api/admin/stats (numbers for the dashboard)
router.get('/stats', wrap(async (req, res) => {
  // Helpers: turn "group by" results into { key: count }, and read a single sum
  const toMap = (rows) => Object.fromEntries(rows.map((row) => [row._id, row.count]));
  const sumOf = (rows) => (rows[0] ? rows[0].total : 0);

  // Number of users per role, and number of orders per status
  const usersByRole = toMap(await User.aggregate([{ $group: { _id: '$role', count: { $sum: 1 } } }]));
  const ordersByStatus = toMap(await Order.aggregate([{ $group: { _id: '$status', count: { $sum: 1 } } }]));
  // Revenue counts only delivered orders
  const revenue = sumOf(await Order.aggregate([{ $match: { status: 'delivered' } }, { $group: { _id: null, total: { $sum: '$total' } } }]));
  // Money really collected, and money given back (cancelled or rejected orders)
  const paymentsCollected = sumOf(await Payment.aggregate([{ $match: { status: 'succeeded' } }, { $group: { _id: null, total: { $sum: '$amount' } } }]));
  const paymentsRefunded = sumOf(await Payment.aggregate([{ $match: { status: 'refunded' } }, { $group: { _id: null, total: { $sum: '$amount' } } }]));
  const restaurantCount = await Restaurant.countDocuments();
  // Orders still waiting for the deposit are not counted: they are not real orders yet
  const totalOrders = await Order.countDocuments({ status: { $ne: 'awaiting_payment' } });

  // Orders and revenue per restaurant, best restaurant first
  const perRestaurant = await Order.aggregate([
    { $match: { status: { $ne: 'awaiting_payment' } } },
    { $group: { _id: '$restaurantId', orders: { $sum: 1 }, revenue: { $sum: { $cond: [{ $eq: ['$status', 'delivered'] }, '$total', 0] } } } },
    { $sort: { orders: -1 } },
    // Join with the restaurants collection to get the name
    { $lookup: { from: 'restaurants', localField: '_id', foreignField: '_id', as: 'restaurant' } },
    { $unwind: '$restaurant' },
    { $project: { name: '$restaurant.name', orders: 1, revenue: 1 } },
  ]);

  res.json({ usersByRole, ordersByStatus, totalOrders, revenue, paymentsCollected, paymentsRefunded, restaurantCount, perRestaurant });
}));

module.exports = router;
