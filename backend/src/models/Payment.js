// One money movement of an order. An order has up to two payments:
// the deposit (50 %, by card) and the balance (50 %, cash or card).
// No card number is ever stored here, only the reference given by the payment service.
const mongoose = require('mongoose');

const paymentSchema = new mongoose.Schema(
  {
    orderId: { type: mongoose.Schema.Types.ObjectId, ref: 'Order', required: true },
    // deposit = paid at ordering, balance = paid at delivery
    type: { type: String, enum: ['deposit', 'balance'], required: true },
    method: { type: String, enum: ['card', 'cash'], required: true },
    amount: { type: Number, required: true },
    // refunded is used when an order is cancelled or rejected
    status: { type: String, enum: ['pending', 'succeeded', 'failed', 'refunded'], default: 'pending' },
    // Transaction id returned by the payment service (used to refund)
    providerRef: { type: String },
  },
  { timestamps: true }
);

module.exports = mongoose.model('Payment', paymentSchema);
