// Favorite restaurants of a client (the heart on the restaurant card).
// Base path: /api/favorites. Clients only.
const express = require('express');
const mongoose = require('mongoose');
const User = require('../models/User');
const Restaurant = require('../models/Restaurant');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();
router.use(auth, allowRoles('client'));

// The favorites are sent as a list of restaurant ids
const ids = (user) => user.favoriteRestaurantIds.map(String);

// GET /api/favorites
router.get('/', wrap(async (req, res) => {
  res.json(ids(req.user));
}));

// PUT /api/favorites/:id (add a restaurant)
router.put('/:id', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  const restaurant = await Restaurant.findById(req.params.id);
  if (!restaurant) return res.status(404).json({ message: 'Restaurant not found' });
  // $addToSet adds the id only if it is not already in the list (no duplicates)
  const user = await User.findByIdAndUpdate(
    req.user._id,
    { $addToSet: { favoriteRestaurantIds: restaurant._id } },
    { new: true }
  );
  res.json(ids(user));
}));

// DELETE /api/favorites/:id (remove a restaurant)
router.delete('/:id', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
  // $pull removes the id from the list
  const user = await User.findByIdAndUpdate(
    req.user._id,
    { $pull: { favoriteRestaurantIds: req.params.id } },
    { new: true }
  );
  res.json(ids(user));
}));

module.exports = router;
