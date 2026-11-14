const mongoose = require('mongoose');

const userSchema = new mongoose.Schema(
  {
    name: { type: String, required: true, trim: true },
    email: { type: String, required: true, unique: true, lowercase: true, trim: true },
    passwordHash: { type: String, required: true },
    phone: { type: String, trim: true },
    role: { type: String, enum: ['client', 'driver', 'restaurant', 'admin'], default: 'client' },
    address: { type: String, trim: true },
    language: { type: String, enum: ['ar', 'fr', 'en'], default: 'fr' },
    favoriteRestaurantIds: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Restaurant' }],
    isActive: { type: Boolean, default: true },
  },
  { timestamps: true }
);

module.exports = mongoose.model('User', userSchema);
