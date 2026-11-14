const express = require('express');
const bcrypt = require('bcryptjs');
const mongoose = require('mongoose');
const User = require('../models/User');
const Restaurant = require('../models/Restaurant');
const { auth, allowRoles } = require('../middleware/auth');
const wrap = require('../middleware/wrap');

const router = express.Router();

// All admin routes are only for the admin role
router.use(auth, allowRoles('admin'));

// GET /api/admin/users (list all users, without password hashes)
router.get('/users', wrap(async (req, res) => {
  res.json(await User.find({}, '-passwordHash').sort({ createdAt: -1 }));
}));

// PATCH /api/admin/users/:id/active (enable or disable an account)
router.patch('/users/:id/active', wrap(async (req, res) => {
  if (!mongoose.isValidObjectId(req.params.id)) return res.status(400).json({ message: 'Invalid id' });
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

  const passwordHash = await bcrypt.hash(password, 10);
  const owner = await User.create({ name: ownerName, email, passwordHash, role: 'restaurant', phone });
  const restaurant = await Restaurant.create({ ownerId: owner._id, name, cuisine, city, phone });
  res.status(201).json({ restaurant, owner: { id: owner._id, email: owner.email } });
}));

module.exports = router;
