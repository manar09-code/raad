// An order placed by a client. It is the central document of the platform:
// it links a client, a restaurant and (once accepted) a driver.
const mongoose = require('mongoose');

// Items are copied into the order with their name and price at the time of purchase,
// so changing the menu later never changes an old order
const orderItemSchema = new mongoose.Schema(
  {
    menuItemId: { type: mongoose.Schema.Types.ObjectId, ref: 'MenuItem' },
    name: String,
    price: Number,
    quantity: { type: Number, min: 1 },
  },
  // These small sub-documents do not need their own id
  { _id: false }
);

const orderSchema = new mongoose.Schema(
  {
    clientId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    restaurantId: { type: mongoose.Schema.Types.ObjectId, ref: 'Restaurant', required: true },
    // Empty until a driver accepts the delivery
    driverId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
    items: [orderItemSchema],
    // The money is split in two halves: deposit paid by card at ordering (50 %),
    // and balance paid at delivery (the other 50 %)
    total: { type: Number, required: true },
    depositAmount: { type: Number, required: true },
    balanceAmount: { type: Number, required: true },
    // How the client chose to pay the balance: cash to the driver, or online by card
    balanceMethod: { type: String, enum: ['cash', 'online'], default: 'cash' },
    // Token given by the payment service for the second charge at delivery.
    // It is not a card number, and it is hidden unless asked for with select('+cardToken').
    cardToken: { type: String, select: false },
    // Life cycle of an order:
    // awaiting_payment -> pending -> accepted -> ready -> picked_up -> delivered
    // and it can end as rejected (by the restaurant) or cancelled (by the client)
    status: {
      type: String,
      enum: ['awaiting_payment', 'pending', 'accepted', 'ready', 'picked_up', 'delivered', 'rejected', 'cancelled'],
      default: 'awaiting_payment',
    },
    deliveryAddress: { type: String, required: true, trim: true },
    // Message for the restaurant, for example "no onions"
    note: { type: String, trim: true, maxlength: 200 },
  },
  { timestamps: true }
);

module.exports = mongoose.model('Order', orderSchema);
