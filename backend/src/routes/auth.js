// Account routes: register, login, and the profile of the logged-in user.
// Base path: /api/auth
const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const User = require('../models/User');
const { auth } = require('../middleware/auth');

const router = express.Router();

// Creates the login token. It contains the user id and role, is signed with the
// secret JWT_SECRET so nobody can forge it, and expires after 7 days.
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
    // Validate the input before touching the database
    if (!name || !email || !password) {
      return res.status(400).json({ message: 'Name, email and password are required' });
    }
    if (password.length < 6) {
      return res.status(400).json({ message: 'Password must have at least 6 characters' });
    }
    // One account per email address
    const exists = await User.findOne({ email: email.toLowerCase() });
    if (exists) return res.status(409).json({ message: 'Email already used' });

    // Security: nobody can register as admin or restaurant from the app.
    // Only "driver" is accepted, everything else becomes "client".
    const safeRole = role === 'driver' ? 'driver' : 'client';
    // The password is hashed with bcrypt (10 rounds): the real password is never stored
    const passwordHash = await bcrypt.hash(password, 10);
    const user = await User.create({ name, email, passwordHash, phone, role: safeRole, language });
    // The user is logged in right away: the token is returned with the account
    res.status(201).json({ token: createToken(user), user: publicUser(user) });
  } catch (err) {
    // A schema validation problem is the client's mistake (400), anything else is ours (500)
    const status = err.name === 'ValidationError' ? 400 : 500;
    res.status(status).json({ message: err.message });
  }
});

// POST /api/auth/login (all roles)
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    const user = await User.findOne({ email: (email || '').toLowerCase() });
    // The same message for "unknown email" and "wrong password", so nobody can guess which emails exist
    if (!user || !user.isActive) return res.status(401).json({ message: 'Wrong email or password' });

    // Compares the typed password with the stored hash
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
    // Only the fields that were sent are changed (undefined means "not sent")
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
