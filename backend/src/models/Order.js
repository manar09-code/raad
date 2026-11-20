const mongoose = require('mongoose');

// Items are copied into the order with their name and price at the time of purchase
const orderItemSchema = new mongoose.Schema(
  {
    menuItemId: { type: mongoose.Schema.Types.ObjectId, ref: 'MenuItem' },
    name: String,
    price: Number,
    quantity: { type: Number, min: 1 },
  },
  { _id: false }
);

const orderSchema = new mongoose.Schema(
  {
    clientId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    restaurantId: { type: mongoose.Schema.Types.ObjectId, ref: 'Restaurant', required: true },
    driverId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
    items: [orderItemSchema],
    total: { type: Number, required: true },
    depositAmount: { type: Number, required: true },
    balanceAmount: { type: Number, required: true },
    balanceMethod: { type: String, enum: ['cash', 'online'], default: 'cash' },
    // Token given by the payment service for the second charge at delivery.
    // It is not a card number, and it is hidden unless asked for with select('+cardToken').
    cardToken: { type: String, select: false },
    status: {
      type: String,
      enum: ['awaiting_payment', 'pending', 'accepted', 'ready', 'picked_up', 'delivered', 'rejected', 'cancelled'],
      default: 'awaiting_payment',
    },
    deliveryAddress: { type: String, required: true, trim: true },
    note: { type: String, trim: true, maxlength: 200 },
  },
  { timestamps: true }
);

module.exports = mongoose.model('Order', orderSchema);

