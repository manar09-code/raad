// A rating (1 to 5 stars, with an optional comment) given by a client after a delivery.
// A client can rate the restaurant, the driver and the app, once each per order.
const mongoose = require('mongoose');

const reviewSchema = new mongoose.Schema(
  {
    orderId: { type: mongoose.Schema.Types.ObjectId, ref: 'Order', required: true },
    // The client who wrote the review
    authorId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    // What is being rated
    targetType: { type: String, enum: ['restaurant', 'driver', 'app'], required: true },
    // Id of the restaurant or of the driver (empty when the target is the app)
    targetId: { type: mongoose.Schema.Types.ObjectId, default: null },
    rating: { type: Number, min: 1, max: 5, required: true },
    comment: { type: String, trim: true },
  },
  { timestamps: true }
);

// A client rates each target of an order only once
reviewSchema.index({ orderId: 1, authorId: 1, targetType: 1 }, { unique: true });

module.exports = mongoose.model('Review', reviewSchema);
