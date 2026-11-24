// A dish of a restaurant menu.
const mongoose = require('mongoose');

const menuItemSchema = new mongoose.Schema(
  {
    // The restaurant this dish belongs to
    restaurantId: { type: mongoose.Schema.Types.ObjectId, ref: 'Restaurant', required: true },
    name: { type: String, required: true, trim: true },
    description: { type: String, trim: true },
    // Price in Tunisian dinars (3 decimals are shown in the app)
    price: { type: Number, required: true, min: 0 },
    category: { type: String, trim: true },
    // The restaurant can hide a dish that is out of stock without deleting it
    available: { type: Boolean, default: true },
    // Photo of the dish (when empty, the app shows an emoji tile)
    imageUrl: { type: String, trim: true },
  },
  { timestamps: true }
);

module.exports = mongoose.model('MenuItem', menuItemSchema);
