const express = require('express');
const mongoose = require('mongoose');
const Restaurant = require('../models/Restaurant');
const MenuItem = require('../models/MenuItem');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();

// All menu routes are only for restaurant accounts
router.use(auth, allowRoles('restaurant'));

const fields = ['name', 'description', 'price', 'category', 'available', 'imageUrl'];

// Finds the dish only if it belongs to the logged-in restaurant (rule RG08)
async function findOwnItem(req) {
  if (!mongoose.isValidObjectId(req.params.id)) return null;
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return null;
  return MenuItem.findOne({ _id: req.params.id, restaurantId: restaurant._id });
}

// POST /api/menu (add a dish)
router.post('/', wrap(async (req, res) => {
  const restaurant = await Restaurant.findOne({ ownerId: req.user._id });
  if (!restaurant) return res.status(404).json({ message: 'No restaurant for this account' });
  const { name, price } = req.body;
  if (!name || price === undefined || price < 0) {
    return res.status(400).json({ message: 'Name and a valid price are required' });
  }
  const item = await MenuItem.create({
    restaurantId: restaurant._id,
    name,
    description: req.body.description,
    price,
    category: req.body.category,
    imageUrl: req.body.imageUrl,
  });
  res.status(201).json(item);
}));

// PATCH /api/menu/:id (edit a dish, or make it unavailable)
router.patch('/:id', wrap(async (req, res) => {
  const item = await findOwnItem(req);
  if (!item) return res.status(404).json({ message: 'Dish not found' });
  fields.forEach((field) => {
    if (req.body[field] !== undefined) item[field] = req.body[field];
  });
  await item.save();
  res.json(item);
}));

// DELETE /api/menu/:id (remove a dish)
router.delete('/:id', wrap(async (req, res) => {
  const item = await findOwnItem(req);
  if (!item) return res.status(404).json({ message: 'Dish not found' });
  await item.deleteOne();
  res.json({ message: 'Dish deleted' });
}));

module.exports = router;

