const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const User = require('../models/User');
const { auth } = require('../middleware/auth');

const router = express.Router();

function createToken(user) {
  return jwt.sign({ id: user._id, role: user.role }, process.env.JWT_SECRET, { expiresIn: '7d' });
}

// Only the fields the apps need (never the password hash)
function publicUser(user) {
  return {
    id: user._id,
    name: user.name,
    email: user.email,
    phone: user.phone,
    role: user.role,
    address: user.address,
    language: user.language,
  };
}

// POST /api/auth/register (clients and drivers only)
router.post('/register', async (req, res) => {
  try {
    const { name, email, password, phone, role, language } = req.body;
    if (!name || !email || !password) {
      return res.status(400).json({ message: 'Name, email and password are required' });
    }
    if (password.length < 6) {
      return res.status(400).json({ message: 'Password must have at least 6 characters' });
    }
    const exists = await User.findOne({ email: email.toLowerCase() });
    if (exists) return res.status(409).json({ message: 'Email already used' });

    const safeRole = role === 'driver' ? 'driver' : 'client';
    const passwordHash = await bcrypt.hash(password, 10);
    const user = await User.create({ name, email, passwordHash, phone, role: safeRole, language });
    res.status(201).json({ token: createToken(user), user: publicUser(user) });
  } catch (err) {
    const status = err.name === 'ValidationError' ? 400 : 500;
    res.status(status).json({ message: err.message });
  }
});

// POST /api/auth/login (all roles)
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    const user = await User.findOne({ email: (email || '').toLowerCase() });
    if (!user || !user.isActive) return res.status(401).json({ message: 'Wrong email or password' });

    const ok = await bcrypt.compare(password || '', user.passwordHash);
    if (!ok) return res.status(401).json({ message: 'Wrong email or password' });

    res.json({ token: createToken(user), user: publicUser(user) });
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
});

// GET /api/auth/me (returns the logged-in user)
router.get('/me', auth, (req, res) => {
  res.json({ user: publicUser(req.user) });
});

// PATCH /api/auth/me (the logged-in user edits name, phone, address or language)
router.patch('/me', auth, async (req, res) => {
  try {
    const { name, phone, address, language } = req.body || {};
    if (name !== undefined) {
      if (!String(name).trim()) return res.status(400).json({ message: 'Name cannot be empty' });
      req.user.name = String(name).trim();
    }
    if (phone !== undefined) req.user.phone = String(phone).trim();
    if (address !== undefined) req.user.address = String(address).trim();
    if (language !== undefined) {
      if (!['ar', 'fr', 'en'].includes(language)) return res.status(400).json({ message: 'Invalid language' });
      req.user.language = language;
    }
    await req.user.save();
    res.json({ user: publicUser(req.user) });
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
});

module.exports = router;

