const mongoose = require('mongoose');

const reviewSchema = new mongoose.Schema(
  {
    orderId: { type: mongoose.Schema.Types.ObjectId, ref: 'Order', required: true },
    authorId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    targetType: { type: String, enum: ['restaurant', 'driver', 'app'], required: true },
    targetId: { type: mongoose.Schema.Types.ObjectId, default: null },
    rating: { type: Number, min: 1, max: 5, required: true },
    comment: { type: String, trim: true },
  },
  { timestamps: true }
);

// A client rates each target of an order only once
reviewSchema.index({ orderId: 1, authorId: 1, targetType: 1 }, { unique: true });

module.exports = mongoose.model('Review', reviewSchema);
