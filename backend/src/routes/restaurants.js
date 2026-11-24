// Restaurant routes: the list clients browse, and the own restaurant of a restaurant owner.
// Base path: /api/restaurants. Every route needs a logged-in user.
const express = require('express');
const mongoose = require('mongoose');
const Restaurant = require('../models/Restaurant');
const MenuItem = require('../models/MenuItem');
const Review = require('../models/Review');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();

// Average rating (1 decimal) and number of ratings of every rated restaurant, as a Map
// restaurantId -> { rating, ratingCount }. A restaurant nobody rated is simply not in the Map.
async function ratingsByRestaurant() {
  const rows = await Review.aggregate([
    { $match: { targetType: 'restaurant' } },
    { $group: { _id: '$targetId', average: { $avg: '$rating' }, count: { $sum: 1 } } },
  ]);
  return new Map(rows.map((row) => [String(row._id), { rating: Math.round(row.average * 10) / 10, ratingCount: row.count }]));
}

// Adds the rating fields to a restaurant: rating is null when nobody rated it yet
function withRating(restaurant, ratings) {
  const found = ratings.get(String(restaurant._id));
  return { ...restaurant.toObject(), rating: found ? found.rating : null, ratingCount: found ? found.ratingCount : 0 };
}

// GET /api/restaurants (optional filter: ?cuisine=Tunisienne)
router.get('/', auth, wrap(async (req, res) => {
  const filter = {};
  if (req.query.cuisine) filter.cuisine = req.query.cuisine;
  const restaurants = await Restaurant.find(filter).sort({ name: 1 });
  const ratings = await ratingsByRestaurant();
  res.json(restaurants.map((restaurant) => withRating(restaurant, ratings)));
}));

// GET /api/restaurants/mine (restaurant owner: own restaurant and full menu)
// This route is declared before "/:id", otherwise "mine" would be read as an id
router.get('/mine', auth, allowRoles('restaurant'), wrap(async (req, res) => {
  // The restaurant of the logged-in owner (a restaurant account manages exactly one)
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  const menu = await MenuItem.find({ restaurantId: restaurant._id }).sort({ category: 1, name: 1 });
  res.json({ restaurant, menu });
}));

// PATCH /api/restaurants/mine (restaurant owner edits own information, open or closed)
router.patch('/mine', auth, allowRoles('restaurant'), wrap(async (req, res) => {
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  // Only these fields can be edited: ownerId can never be changed from outside
  const allowed = ['name', 'cuisine', 'city', 'phone', 'imageUrl', 'isOpen'];
  allowed.forEach((field) => {
    if (req.body[field] !== undefined) restaurant[field] = req.body[field];
  });
  await restaurant.save();
  res.json(restaurant);
}));

// GET /api/restaurants/:id (a restaurant with its available dishes)
router.get('/:id', auth, wrap(async (req, res) => {
  // Refuse anything that is not a valid MongoDB id, instead of crashing
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const restaurant = await Restaurant.findById(req.params.id);
  if (!restaurant) return res.status(404).json({ message: 'Restaurant not found' });
  // Clients only see the dishes marked as available
  const menu = await MenuItem.find({ restaurantId: restaurant._id, available: true }).sort({ category: 1, name: 1 });
  res.json({ restaurant: withRating(restaurant, await ratingsByRestaurant()), menu });
}));

module.exports = router;
