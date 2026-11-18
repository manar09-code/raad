const express = require('express');
const mongoose = require('mongoose');
const Order = require('../models/Order');
const Review = require('../models/Review');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();
router.use(auth, allowRoles('client'));

// POST /api/reviews  { orderId, targetType: restaurant | driver | app, rating: 1 to 5, comment }
router.post('/', wrap(async (req, res) => {
  const { orderId, targetType, rating, comment } = req.body || {};
  const value = Number(rating);
  if (!mongoose.isValidObjectId(orderId) || !['restaurant', 'driver', 'app'].includes(targetType) || !Number.isInteger(value) || value < 1 || value > 5) {
    return res.status(400).json({ message: 'orderId, targetType and a rating from 1 to 5 are required' });
  }
  const order = await Order.findOne({ _id: orderId, clientId: req.user._id });
  if (!order) return res.status(404).json({ message: 'Order not found' });
  // RG07: only a delivered order can be rated
  if (order.status !== 'delivered') return res.status(400).json({ message: 'Only a delivered order can be rated' });

  let targetId = null;
  if (targetType === 'restaurant') targetId = order.restaurantId;
  if (targetType === 'driver') {
    if (!order.driverId) return res.status(400).json({ message: 'This order has no driver' });
    targetId = order.driverId;
  }

  try {
    const review = await Review.create({ orderId, authorId: req.user._id, targetType, targetId, rating: value, comment });
    res.status(201).json(review);
  } catch (err) {
    if (err.code === 11000) return res.status(409).json({ message: 'Already rated' });
    throw err;
  }
}));

// GET /api/reviews/order/:orderId (the ratings this client already gave for the order)
router.get('/order/:orderId', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.orderId)) return res.status(400).json({ message: 'Invalid id' });
  res.json(await Review.find({ orderId: req.params.orderId, authorId: req.user._id }, 'targetType rating comment'));
}));

module.exports = router;
