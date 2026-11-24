// Connection to the MongoDB Atlas database.
const mongoose = require('mongoose');

// Opens the connection using the address stored in backend/.env (MONGO_URI).
// server.js waits for it to finish before it starts listening for requests.
async function connectDB() {
  await mongoose.connect(process.env.MONGO_URI);
  console.log('MongoDB connected');
}

module.exports = connectDB;
