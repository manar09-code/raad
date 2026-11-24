// Ratings: a client rates the restaurant, the driver and the app after a delivery.
// Base path: /api/reviews. Clients only.
const express = require('express');
const mongoose = require('mongoose');
const Order = require('../models/Order');
const Review = require('../models/Review');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();
// Every route here needs a logged-in client
router.use(auth, allowRoles('client'));

// POST /api/reviews  { orderId, targetType: restaurant | driver | app, rating: 1 to 5, comment }
// Rating again the same target of the same order UPDATES the existing review (stars and comment),
// so a client can change their mind as many times as they like.
router.post('/', wrap(async (req, res) => {
  const { orderId, targetType, rating, comment } = req.body || {};
  // Basic validation: a real order id, a known target and a whole rating from 1 to 5
  const value = Number(rating);
  // The comment is optional: it is trimmed and limited to 300 characters
  const text = typeof comment === 'string' && comment.trim() ? comment.trim().slice(0, 300) : undefined;
  if (!mongoose.isValidObjectId(orderId) || !['restaurant', 'driver', 'app'].includes(targetType) || !Number.isInteger(value) || value < 1 || value > 5) {
    return res.status(400).json({ message: 'orderId, targetType and a rating from 1 to 5 are required' });
  }
  // A client can only rate their own orders
  const order = await Order.findOne({ _id: orderId, clientId: req.user._id });
  if (!order) return res.status(404).json({ message: 'Order not found' });
  // RG07: only a delivered order can be rated
  if (order.status !== 'delivered') return res.status(400).json({ message: 'Only a delivered order can be rated' });

  // Who is being rated: the restaurant or the driver of this order (nobody for the app)
  let targetId = null;
  if (targetType === 'restaurant') targetId = order.restaurantId;
  if (targetType === 'driver') {
    if (!order.driverId) return res.status(400).json({ message: 'This order has no driver' });
    targetId = order.driverId;
  }

  // Create the review, or update it if this client already rated this target for this order.
  // The filter is the same triple as the unique index of the Review model, so there is never a duplicate.
  // The comment is always written: sending no comment clears the previous one.
  const review = await Review.findOneAndUpdate(
    { orderId, authorId: req.user._id, targetType },
    { $set: { targetId, rating: value, comment: text || '' } },
    { upsert: true, new: true, runValidators: true, setDefaultsOnInsert: true }
  );
  res.json(review);
}));

// GET /api/reviews/order/:orderId (the ratings this client already gave for the order)
router.get('/order/:orderId', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.orderId)) return res.status(400).json({ message: 'Invalid id' });
  res.json(await Review.find({ orderId: req.params.orderId, authorId: req.user._id }, 'targetType rating comment'));
}));

// GET /api/reviews/restaurant/:id (the ratings of a restaurant: average, count and the latest 20 with their author's first name)
router.get('/restaurant/:id', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const filter = { targetType: 'restaurant', targetId: req.params.id };
  const reviews = await Review.find(filter).sort({ createdAt: -1 }).limit(20).populate('authorId', 'name');
  // The average and the count are computed on ALL the ratings, not only on the 20 shown
  const stats = await Review.aggregate([
    { $match: { targetType: 'restaurant', targetId: new mongoose.Types.ObjectId(req.params.id) } },
    { $group: { _id: null, average: { $avg: '$rating' }, count: { $sum: 1 } } },
  ]);
  res.json({
    average: stats[0] ? Math.round(stats[0].average * 10) / 10 : null,
    count: stats[0] ? stats[0].count : 0,
    reviews: reviews.map((review) => ({
      rating: review.rating,
      comment: review.comment || null,
      // Privacy: only the first name of the author is shown to other clients
      author: review.authorId && review.authorId.name ? review.authorId.name.split(' ')[0] : null,
      createdAt: review.createdAt,
    })),
  });
}));

module.exports = router;
