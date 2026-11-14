require('dotenv').config();
require('dns').setServers(['8.8.8.8', '1.1.1.1']);
const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const User = require('./models/User');
const Restaurant = require('./models/Restaurant');
const MenuItem = require('./models/MenuItem');

const PASSWORD = 'raad123';

const restaurants = [
  {
    ownerName: 'Ahmed Ben Salah', email: 'dar.ennour@raad.tn', phone: '71111111',
    name: 'Dar Ennour', cuisine: 'Tunisienne', city: 'Tunis',
    menu: [
      { name: "Couscous à l'agneau", price: 18.5, category: 'Plat' },
      { name: 'Tajine tunisien', price: 8, category: 'Plat' },
      { name: 'Ojja merguez', price: 12, category: 'Plat' },
      { name: 'Salade méchouia', price: 6, category: 'Entrée' },
      { name: 'Thé à la menthe et pignons', price: 4, category: 'Boisson' },
    ],
  },
  {
    ownerName: 'Sarra Trabelsi', email: 'brik.express@raad.tn', phone: '73222222',
    name: 'Brik Express', cuisine: 'Street food', city: 'Sousse',
    menu: [
      { name: "Brik à l'œuf", price: 4, category: 'Entrée' },
      { name: 'Lablabi', price: 5.5, category: 'Plat' },
      { name: 'Fricassé', price: 2.5, category: 'Plat' },
      { name: 'Makloub poulet', price: 9, category: 'Plat' },
      { name: "Jus d'orange frais", price: 4.5, category: 'Boisson' },
    ],
  },
  {
    ownerName: 'Karim Jlassi', email: 'carthage.pizza@raad.tn', phone: '71333333',
    name: 'Carthage Pizza', cuisine: 'Italienne', city: 'Tunis',
    menu: [
      { name: 'Pizza Margherita', price: 11, category: 'Plat' },
      { name: 'Pizza 4 fromages', price: 15, category: 'Plat' },
      { name: 'Pizza thon', price: 13, category: 'Plat' },
      { name: 'Tiramisu', price: 7, category: 'Dessert' },
      { name: 'Limonade maison', price: 4, category: 'Boisson' },
    ],
  },
];

async function seed() {
  await mongoose.connect(process.env.MONGO_URI);
  const hash = await bcrypt.hash(PASSWORD, 10);

  // Remove the old demo data so the script can be run again
  const demoEmails = ['admin@raad.tn', 'driver@raad.tn', 'client@raad.tn', ...restaurants.map((r) => r.email)];
  await User.deleteMany({ email: { $in: demoEmails } });
  await Restaurant.deleteMany({});
  await MenuItem.deleteMany({});

  await User.create([
    { name: 'Admin Raad', email: 'admin@raad.tn', passwordHash: hash, role: 'admin', phone: '71000000' },
    { name: 'Driver Demo', email: 'driver@raad.tn', passwordHash: hash, role: 'driver', phone: '22000001' },
    { name: 'Client Demo', email: 'client@raad.tn', passwordHash: hash, role: 'client', phone: '22000002', address: 'Rue de Marseille, Tunis' },
  ]);

  for (const r of restaurants) {
    const owner = await User.create({ name: r.ownerName, email: r.email, passwordHash: hash, role: 'restaurant', phone: r.phone });
    const restaurant = await Restaurant.create({ ownerId: owner._id, name: r.name, cuisine: r.cuisine, city: r.city, phone: r.phone });
    await MenuItem.insertMany(r.menu.map((m) => ({ ...m, restaurantId: restaurant._id })));
  }

  console.log('Demo data created. Password for all demo accounts: ' + PASSWORD);
  await mongoose.disconnect();
}

seed().catch((err) => {
  console.error('Seed error:', err.message);
  process.exit(1);
});
