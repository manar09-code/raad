// Security of the API: who is calling (auth) and what they are allowed to do (allowRoles).
// Routes use them like this: router.use(auth, allowRoles('client'))
const jwt = require('jsonwebtoken');
const User = require('../models/User');

// Checks the token sent in the header "Authorization: Bearer <token>".
// The token is created at login (routes/auth.js). If it is valid, the user is
// loaded from the database and stored in req.user for the next steps.
async function auth(req, res, next) {
  const header = req.headers.authorization || '';
  // Keep only the part after "Bearer "
  const token = header.startsWith('Bearer ') ? header.slice(7) : null;
  if (!token) return res.status(401).json({ message: 'Token missing' });

  try {
    // Throws an error if the token is forged or expired
    const payload = jwt.verify(token, process.env.JWT_SECRET);
    const user = await User.findById(payload.id);
    // A deleted or deactivated account cannot use the API anymore, even with a valid token
    if (!user || !user.isActive) return res.status(401).json({ message: 'Invalid user' });
    req.user = user;
    next();
  } catch (err) {
    res.status(401).json({ message: 'Invalid token' });
  }
}

// Allows only the listed roles, for example allowRoles('admin', 'restaurant').
// Must run after auth, because it reads req.user.role.
function allowRoles(...roles) {
  return (req, res, next) => {
    if (!roles.includes(req.user.role)) {
      return res.status(403).json({ message: 'Access denied' });
    }
    next();
  };
}

module.exports = { auth, allowRoles };
