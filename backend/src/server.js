require('dns').setServers(['8.8.8.8', '1.1.1.1']);
require('dotenv').config();
const express = require('express');
const cors = require('cors');
const connectDB = require('./config/db');

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.static(require('path').join(__dirname, '..', '..', 'web')));

app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', app: "Ra'ad API" });
});

app.use('/api/auth', require('./routes/auth'));

app.use('/api/restaurants', require('./routes/restaurants'));
app.use('/api/menu', require('./routes/menu'));
app.use('/api/admin', require('./routes/admin'));

app.use('/api/orders', require('./routes/orders'));

app.use('/api/reviews', require('./routes/reviews'));

app.use('/api/favorites', require('./routes/favorites'));

// Any error thrown in a route ends here
app.use((err, req, res, next) => {
  res.status(500).json({ message: err.message });
});
const PORT = process.env.PORT || 5000;

connectDB()
  .then(() => app.listen(PORT, () => console.log(`API running on port ${PORT}`)))
  .catch((err) => {
    console.error('Database error:', err.message);
    process.exit(1);
  });







