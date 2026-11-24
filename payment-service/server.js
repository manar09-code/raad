// ---------------------------------------------------------------------------
// Payment service: a small separate server that SIMULATES a payment gateway
// (like Stripe). The Ra'ad API calls it to charge and refund cards, and never
// stores a card number itself.
//
// What it does: checks the card (Luhn, expiry, cvc), charges an amount, refuses
// some test cards on purpose, avoids charging twice (idempotency key), gives
// back a token so the second half can be charged later, and refunds.
// It stores only the card type and the last 4 digits, never the full number.
// Runs on port 5001: npm run dev
// ---------------------------------------------------------------------------
const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const app = express();
app.use(cors());
app.use(express.json());

// Tiny file database: payments by reference, idempotency keys already used, and card tokens
// The data is saved in payments.json (not published on GitHub, see .gitignore)
const DB_FILE = path.join(__dirname, 'payments.json');
// Reads the file; if it does not exist yet, starts with an empty database
function load() {
  let db;
  try { db = JSON.parse(fs.readFileSync(DB_FILE, 'utf8')); } catch (e) { db = {}; }
  db.payments = db.payments || {};
  db.keys = db.keys || {};
  db.tokens = db.tokens || {};
  return db;
}
// Writes the whole database back to the file
function save(db) {
  fs.writeFileSync(DB_FILE, JSON.stringify(db, null, 2));
}

// Standard card number check (Luhn algorithm)
function luhnValid(number) {
  let sum = 0;
  let alternate = false;
  for (let i = number.length - 1; i >= 0; i--) {
    let digit = parseInt(number[i], 10);
    if (alternate) {
      digit *= 2;
      if (digit > 9) digit -= 9;
    }
    sum += digit;
    alternate = !alternate;
  }
  return sum % 10 === 0;
}

// Guesses the card brand from the first digits
function cardType(number) {
  if (/^4/.test(number)) return 'visa';
  if (/^(5[1-5]|2[2-7])/.test(number)) return 'mastercard';
  if (/^3[47]/.test(number)) return 'amex';
  return 'other';
}

// A card is expired if its year is past, or it is this year and its month is past. A 2 digit year like 30 means 2030
function isExpired(month, year) {
  const now = new Date();
  const fullYear = year < 100 ? 2000 + year : year;
  return fullYear < now.getFullYear() || (fullYear === now.getFullYear() && month < now.getMonth() + 1);
}

// Answers 402 (payment required) with the reason of the refusal
function decline(res, reason) {
  return res.status(402).json({ status: 'failed', reason });
}

// Simple route to check that the service is running
app.get('/health', (req, res) => res.json({ status: 'ok', service: 'payment' }));

// POST /charge  { amount, card: { number, expMonth, expYear, cvc } | cardToken, idempotencyKey, saveToken }
// With saveToken, the answer contains a cardToken that can be charged later without the card number.
app.post('/charge', (req, res) => {
  // The request is either a new card, or a token saved from an earlier charge
  const { amount, card, cardToken, idempotencyKey, saveToken } = req.body;
  if (!amount || amount <= 0 || (!card && !cardToken)) {
    return res.status(400).json({ message: 'amount and a card or a cardToken are required' });
  }

  const db = load();
  // Same key already charged: return the first result, never charge twice
  if (idempotencyKey && db.keys[idempotencyKey]) {
    return res.json(db.payments[db.keys[idempotencyKey]]);
  }

  let info; // card type and last 4 digits, from the card or from the token
  if (cardToken) {
    info = db.tokens[cardToken];
    if (!info) return decline(res, 'invalid_token');
    // Test card whose later charge is always refused, to demonstrate a failed balance at delivery
    if (info.failLater) return decline(res, 'insufficient_funds');
  } else {
    // New card: remove the spaces, then check the number, the cvc and the expiry date
    const number = String(card.number || '').replace(/\s/g, '');
    if (!/^\d{12,19}$/.test(number) || !luhnValid(number)) return decline(res, 'invalid_card');
    if (!/^\d{3,4}$/.test(String(card.cvc || ''))) return decline(res, 'invalid_cvc');
    if (isExpired(Number(card.expMonth), Number(card.expYear))) return decline(res, 'expired_card');
    // Test card that always fails, to demonstrate a refused payment
    if (number === '4000000000000002') return decline(res, 'insufficient_funds');
    // Only the brand and the last 4 digits are kept. 4000 0000 0000 0341 is accepted now but refused at delivery
    info = { cardType: cardType(number), last4: number.slice(-4), failLater: number === '4000000000000341' };
  }

  // The payment is accepted: create a random reference. The API keeps it, because it is needed to refund
  const ref = 'pay_' + crypto.randomBytes(8).toString('hex');
  const payment = {
    ref,
    amount,
    status: 'succeeded',
    cardType: info.cardType,
    last4: info.last4, // the full number is never stored
    createdAt: new Date().toISOString(),
  };
  db.payments[ref] = payment;
  if (idempotencyKey) db.keys[idempotencyKey] = ref;

  // If asked, create a token that stands for the card, so the balance can be charged at delivery without the card number
  let newToken;
  if (!cardToken && saveToken) {
    newToken = 'tok_' + crypto.randomBytes(10).toString('hex');
    db.tokens[newToken] = info;
  }
  save(db);
  res.status(201).json({ ...payment, cardToken: newToken });
});

// POST /refund  { ref }
// Refunding twice changes nothing the second time
app.post('/refund', (req, res) => {
  const db = load();
  const payment = db.payments[req.body.ref];
  if (!payment) return res.status(404).json({ message: 'Payment not found' });
  if (payment.status !== 'refunded') {
    payment.status = 'refunded';
    payment.refundedAt = new Date().toISOString();
    save(db);
  }
  res.json(payment);
});

const PORT = process.env.PORT || 5001;
app.listen(PORT, () => console.log(`Payment service running on port ${PORT}`));
