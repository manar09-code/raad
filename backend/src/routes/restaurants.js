const express = require('express');
const mongoose = require('mongoose');
const Restaurant = require('../models/Restaurant');
const MenuItem = require('../models/MenuItem');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();

// GET /api/restaurants (optional filter: ?cuisine=Tunisienne)
router.get('/', auth, wrap(async (req, res) => {
  const filter = {};
  if (req.query.cuisine) filter.cuisine = req.query.cuisine;
  res.json(await Restaurant.find(filter).sort({ name: 1 }));
}));

// GET /api/restaurants/mine (restaurant owner: own restaurant and full menu)
router.get('/mine', auth, allowRoles('restaurant'), wrap(async (req, res) => {
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  const menu = await MenuItem.find({ restaurantId: restaurant._id }).sort({ category: 1, name: 1 });
  res.json({ restaurant, menu });
}));

// PATCH /api/restaurants/mine (restaurant owner edits own information, open or closed)
router.patch('/mine', auth, allowRoles('restaurant'), wrap(async (req, res) => {
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  const allowed = ['name', 'cuisine', 'city', 'phone', 'imageUrl', 'isOpen'];
  allowed.forEach((field) => {
    if (req.body[field] !== undefined) restaurant[field] = req.body[field];
  });
  await restaurant.save();
  res.json(restaurant);
}));

// GET /api/restaurants/:id (a restaurant with its available dishes)
router.get('/:id', auth, wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const restaurant = await Restaurant.findById(req.params.id);
  if (!restaurant) return res.status(404).json({ message: 'Restaurant not found' });
  const menu = await MenuItem.find({ restaurantId: restaurant._id, available: true }).sort({ category: 1, name: 1 });
  res.json({ restaurant, menu });
}));

module.exports = router;
