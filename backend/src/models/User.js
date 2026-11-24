// A user of the platform. One collection for the four roles:
// client, driver, restaurant (owner of a restaurant) and admin.
const mongoose = require('mongoose');

const userSchema = new mongoose.Schema(
  {
    name: { type: String, required: true, trim: true },
    // Used to log in: unique, and always stored in lowercase
    email: { type: String, required: true, unique: true, lowercase: true, trim: true },
    // The password is never stored: only its bcrypt hash
    passwordHash: { type: String, required: true },
    phone: { type: String, trim: true },
    // The role decides which screens and which API routes the user can reach
    role: { type: String, enum: ['client', 'driver', 'restaurant', 'admin'], default: 'client' },
    address: { type: String, trim: true },
    // Preferred language of the app: Arabic, French or English
    language: { type: String, enum: ['ar', 'fr', 'en'], default: 'fr' },
    // Restaurants the client marked with a heart
    favoriteRestaurantIds: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Restaurant' }],
    // The admin can deactivate an account: it can no longer log in
    isActive: { type: Boolean, default: true },
  },
  // Adds createdAt and updatedAt automatically
  { timestamps: true }
);

module.exports = mongoose.model('User', userSchema);
