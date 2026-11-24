// A restaurant shown to clients. Each restaurant belongs to one user with the role "restaurant".
const mongoose = require('mongoose');

const restaurantSchema = new mongoose.Schema(
  {
    // The user account that manages this restaurant in the web dashboard
    ownerId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    name: { type: String, required: true, trim: true },
    // Type of food, used by the filter chips in the app (Grillades, Desserts, Burgers...)
    cuisine: { type: String, trim: true },
    city: { type: String, trim: true },
    phone: { type: String, trim: true },
    // Cover image shown on the restaurant card
    imageUrl: { type: String, trim: true },
    // A closed restaurant is still visible, but clients cannot order from it
    isOpen: { type: Boolean, default: true },
  },
  { timestamps: true }
);

module.exports = mongoose.model('Restaurant', restaurantSchema);
