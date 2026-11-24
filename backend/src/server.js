// ---------------------------------------------------------------------------
// Entry point of the Ra’ad API.
// It starts the Express server, connects to MongoDB Atlas and plugs in all the
// routes. The mobile app and the web dashboards only talk to this server.
// Start it with: npm run dev
// ---------------------------------------------------------------------------

// Use public DNS servers: some networks block the DNS lookup that MongoDB Atlas needs
require('dns').setServers(['8.8.8.8', '1.1.1.1']);
// Loads the secrets of the file backend/.env (MONGO_URI, JWT_SECRET, PAYMENT_URL, PORT)
require('dotenv').config();
const express = require('express');
const cors = require('cors');
const connectDB = require('./config/db');

const app = express();

// Allow requests from other origins (the web dashboards and the phone)
app.use(cors());
// Read the JSON body of POST and PATCH requests into req.body
app.use(express.json());
// Serve the web dashboards (the folder /web) so http://localhost:5000 opens them
app.use(express.static(require('path').join(__dirname, '..', '..', 'web')));

// Simple route to check that the API is alive
app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', app: "Ra'ad API" });
});

// Each group of routes lives in its own file in the folder routes/
// Register, login and profile
app.use('/api/auth', require('./routes/auth'));

// Restaurants (list for clients, details, own restaurant for the dashboard)
app.use('/api/restaurants', require('./routes/restaurants'));
// Menu items of a restaurant (dishes, prices, availability)
app.use('/api/menu', require('./routes/menu'));
// Admin only: users, restaurants, payments and statistics
app.use('/api/admin', require('./routes/admin'));

// Orders: placing, paying, cancelling and the whole delivery flow
app.use('/api/orders', require('./routes/orders'));

// Ratings given by clients after a delivery
app.use('/api/reviews', require('./routes/reviews'));

// Favorite restaurants of a client
app.use('/api/favorites', require('./routes/favorites'));

// Any error thrown in a route ends here and is sent back as a JSON message
app.use((err, req, res, next) => {
  res.status(500).json({ message: err.message });
});

const PORT = process.env.PORT || 5000;

// Connect to the database first, and only then accept requests
connectDB()
  .then(() => app.listen(PORT, () => console.log(`API running on port ${PORT}`)))
  .catch((err) => {
    console.error('Database error:', err.message);
    process.exit(1);
  });
