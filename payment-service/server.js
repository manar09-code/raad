const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const app = express();
app.use(cors());
app.use(express.json());

// Tiny file database: payments by reference, idempotency keys already used, and card tokens
const DB_FILE = path.join(__dirname, 'payments.json');
function load() {
  let db;
  try { db = JSON.parse(fs.readFileSync(DB_FILE, 'utf8')); } catch (e) { db = {}; }
  db.payments = db.payments || {};
  db.keys = db.keys || {};
  db.tokens = db.tokens || {};
  return db;
}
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

function cardType(number) {
  if (/^4/.test(number)) return 'visa';
  if (/^(5[1-5]|2[2-7])/.test(number)) return 'mastercard';
  if (/^3[47]/.test(number)) return 'amex';
  return 'other';
}

function isExpired(month, year) {
  const now = new Date();
  const fullYear = year < 100 ? 2000 + year : year;
  return fullYear < now.getFullYear() || (fullYear === now.getFullYear() && month < now.getMonth() + 1);
}

function decline(res, reason) {
  return res.status(402).json({ status: 'failed', reason });
}

app.get('/health', (req, res) => res.json({ status: 'ok', service: 'payment' }));

// POST /charge  { amount, card: { number, expMonth, expYear, cvc } | cardToken, idempotencyKey, saveToken }
// With saveToken, the answer contains a cardToken that can be charged later without the card number.
app.post('/charge', (req, res) => {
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
    const number = String(card.number || '').replace(/\s/g, '');
    if (!/^\d{12,19}$/.test(number) || !luhnValid(number)) return decline(res, 'invalid_card');
    if (!/^\d{3,4}$/.test(String(card.cvc || ''))) return decline(res, 'invalid_cvc');
    if (isExpired(Number(card.expMonth), Number(card.expYear))) return decline(res, 'expired_card');
    // Test card that always fails, to demonstrate a refused payment
    if (number === '4000000000000002') return decline(res, 'insufficient_funds');
    info = { cardType: cardType(number), last4: number.slice(-4), failLater: number === '4000000000000341' };
  }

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

  let newToken;
  if (!cardToken && saveToken) {
    newToken = 'tok_' + crypto.randomBytes(10).toString('hex');
    db.tokens[newToken] = info;
  }
  save(db);
  res.status(201).json({ ...payment, cardToken: newToken });
});

// POST /refund  { ref }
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
