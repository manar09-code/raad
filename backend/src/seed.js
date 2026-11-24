// ---------------------------------------------------------------------------
// Demo data: run it with "npm run seed" from the backend folder.
// It RESETS the database and creates the demo accounts (admin, driver, client),
// 6 Tunisian restaurants with their owner accounts, and their dishes with photos.
// All demo accounts use the password raad123.
// ---------------------------------------------------------------------------
// Loads backend/.env (MONGO_URI)
require('dotenv').config();
require('dns').setServers(['8.8.8.8', '1.1.1.1']);
const fs = require('fs');
const path = require('path');
const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
const User = require('./models/User');
const Restaurant = require('./models/Restaurant');
const MenuItem = require('./models/MenuItem');
const Order = require('./models/Order');
const Payment = require('./models/Payment');
const Review = require('./models/Review');

// Password of every demo account (it is hashed before being saved)
const PASSWORD = 'raad123';

// The photos live in web/images, which the API serves at /images
const IMAGES = path.join(__dirname, '..', '..', 'web', 'images');

// Looks for a photo with the given name (jpg, jpeg, png or webp). Returns its URL, or null if there is none.
function findImage(folder, name) {
  for (const ext of ['jpg', 'jpeg', 'png', 'webp']) {
    if (fs.existsSync(path.join(IMAGES, folder, `${name}.${ext}`))) return `/images/${folder}/${name}.${ext}`;
  }
  return null;
}

// The restaurants to create. Each one has an owner account, a cover photo name and its menu.
// The photo names match the files in web/images/restaurants and web/images/dishes.
const restaurants = [
  {
    ownerName: 'Ahmed Ben Salah', email: 'dar.ennour@raad.tn', phone: '71111111',
    name: 'Dar Ennour', cuisine: 'Tunisienne', city: 'Tunis', cover: 'dar-ennour',
    menu: [
      { name: "Couscous à l'agneau", price: 18.5, category: 'Plat', image: 'couscous-agneau', description: 'Semoule fine, agneau tendre, légumes et pois chiches' },
      { name: 'Tajine tunisien', price: 8, category: 'Plat', image: 'tajine', description: 'Gratin aux œufs, poulet, fromage et persil' },
      { name: 'Ojja merguez', price: 12, category: 'Plat', image: 'ojja', description: 'Œufs, merguez et sauce tomate épicée' },
      { name: 'Salade méchouia', price: 6, category: 'Entrée', image: 'salade-mechouia', description: 'Poivrons et tomates grillés, huile d’olive' },
      { name: 'Thé à la menthe et pignons', price: 4, category: 'Boisson', image: 'the-menthe', description: 'Thé vert à la menthe fraîche avec des pignons' },
      { name: 'Baklawa', price: 5, category: 'Dessert', image: 'baklawa', description: 'Pâte feuilletée, amandes et miel' },
    ],
  },
  {
    ownerName: 'Sarra Trabelsi', email: 'brik.express@raad.tn', phone: '73222222',
    name: 'Brik Express', cuisine: 'Street food', city: 'Sousse', cover: 'brik-express',
    menu: [
      { name: "Brik à l'œuf", price: 4, category: 'Entrée', image: 'brik', description: 'Feuille croustillante, œuf, thon et câpres' },
      { name: 'Lablabi', price: 5.5, category: 'Plat', image: 'lablabi', description: 'Soupe de pois chiches, pain, harissa et cumin' },
      { name: 'Fricassé', price: 2.5, category: 'Plat', image: 'fricasse', description: 'Petit pain frit, thon, œuf et olives' },
      { name: 'Makloub poulet', price: 9, category: 'Plat', image: 'makloub', description: 'Pain plié garni de poulet, frites et sauce' },
      { name: "Jus d'orange frais", price: 4.5, category: 'Boisson', image: 'jus-orange', description: 'Oranges pressées minute' },
    ],
  },
  {
    ownerName: 'Karim Jlassi', email: 'carthage.pizza@raad.tn', phone: '71333333',
    name: 'Carthage Pizza', cuisine: 'Italienne', city: 'Tunis', cover: 'carthage-pizza',
    menu: [
      { name: 'Pizza Margherita', price: 11, category: 'Plat', image: 'pizza-margherita', description: 'Tomate, mozzarella et basilic' },
      { name: 'Pizza 4 fromages', price: 15, category: 'Plat', image: 'pizza-4-fromages', description: 'Mozzarella, gorgonzola, parmesan et chèvre' },
      { name: 'Pizza thon', price: 13, category: 'Plat', image: 'pizza-thon', description: 'Tomate, mozzarella, thon et olives' },
      { name: 'Tiramisu', price: 7, category: 'Dessert', image: 'tiramisu', description: 'Mascarpone, café et cacao' },
      { name: 'Limonade maison', price: 4, category: 'Boisson', image: 'limonade', description: 'Citrons pressés et menthe' },
    ],
  },
  {
    ownerName: 'Mourad Gharbi', email: 'grill@raad.tn', phone: '74444444',
    name: 'Le Sultan Grill', cuisine: 'Grillades', city: 'Sfax', cover: 'le-sultan-grill',
    menu: [
      { name: 'Mixed grill', price: 24, category: 'Plat', image: 'mixed-grill', description: 'Agneau, poulet et merguez grillés au charbon' },
      { name: "Brochettes d'agneau", price: 19, category: 'Plat', image: 'brochettes-agneau', description: 'Trois brochettes, frites et salade' },
      { name: 'Kefta grillée', price: 14, category: 'Plat', image: 'kefta-grillee', description: 'Viande hachée épicée, grillée, avec du riz' },
      { name: 'Salade tunisienne', price: 5, category: 'Entrée', image: 'salade-tunisienne', description: 'Tomates, concombres, oignons et olives' },
      { name: 'Jus de citron', price: 4.5, category: 'Boisson', image: 'jus-citron', description: 'Citron pressé et sucre de canne' },
    ],
  },
  {
    ownerName: 'Ines Mekki', email: 'bambalouni@raad.tn', phone: '72555555',
    name: 'Bambalouni & Co', cuisine: 'Desserts', city: 'Bizerte', cover: 'bambalouni-co',
    menu: [
      { name: 'Bambalouni', price: 2.5, category: 'Dessert', image: 'bambalouni', description: 'Beignet tunisien frit, sucre ou miel' },
      { name: 'Makroudh', price: 3, category: 'Dessert', image: 'makroudh', description: 'Gâteau de semoule aux dattes' },
      { name: 'Assida zgougou', price: 6, category: 'Dessert', image: 'assida-zgougou', description: 'Crème de pignes d’Alep et noix' },
      { name: 'Capucin', price: 3, category: 'Boisson', image: 'capucin', description: 'Petit café avec une touche de lait' },
      { name: 'Thé aux amandes', price: 5, category: 'Boisson', image: 'the-amandes', description: 'Thé vert, amandes et pignons' },
    ],
  },
  {
    ownerName: 'Walid Hamdi', email: 'burger@raad.tn', phone: '71666666',
    name: 'Burger Medina', cuisine: 'Burgers', city: 'Tunis', cover: 'burger-medina',
    menu: [
      { name: 'Burger classique', price: 12, category: 'Plat', image: 'burger-classique', description: 'Bœuf, cheddar, salade, tomate et sauce maison' },
      { name: 'Cheeseburger', price: 13.5, category: 'Plat', image: 'cheeseburger', description: 'Double steak et double fromage' },
      { name: 'Burger poulet croustillant', price: 12.5, category: 'Plat', image: 'burger-poulet', description: 'Poulet pané, coleslaw et sauce épicée' },
      { name: 'Frites maison', price: 4.5, category: 'Entrée', image: 'frites', description: 'Pommes de terre fraîches, sel et paprika' },
      { name: 'Milkshake vanille', price: 7, category: 'Boisson', image: 'milkshake', description: 'Glace à la vanille et lait frais' },
    ],
  },
];

// Main function: connect, reset the collections, create everything, disconnect
async function seed() {
  await mongoose.connect(process.env.MONGO_URI);
  // One hash is reused for all the accounts
  const hash = await bcrypt.hash(PASSWORD, 10);

  // Full demo reset: orders, payments and ratings are removed too, because they point to the old restaurants
  // Delete in an order that leaves no orphan: ratings, payments and orders first
  await Review.deleteMany({});
  await Payment.deleteMany({});
  await Order.deleteMany({});
  await MenuItem.deleteMany({});
  await Restaurant.deleteMany({});
  // Only the demo accounts are deleted, accounts created by real use are kept
  const demoEmails = ['admin@raad.tn', 'driver@raad.tn', 'client@raad.tn', ...restaurants.map((r) => r.email)];
  await User.deleteMany({ email: { $in: demoEmails } });

  // The three accounts used on the phone and in the admin dashboard
  await User.create([
    { name: 'Admin Raad', email: 'admin@raad.tn', passwordHash: hash, role: 'admin', phone: '71000000' },
    { name: 'Driver Demo', email: 'driver@raad.tn', passwordHash: hash, role: 'driver', phone: '22000001' },
    { name: 'Client Demo', email: 'client@raad.tn', passwordHash: hash, role: 'client', phone: '22000002', address: 'Rue de Marseille, Tunis' },
  ]);

  // For each restaurant: create the owner account, the restaurant, then all its dishes
  const missing = [];
  let found = 0;
  for (const r of restaurants) {
    const owner = await User.create({ name: r.ownerName, email: r.email, passwordHash: hash, role: 'restaurant', phone: r.phone });
    const imageUrl = findImage('restaurants', r.cover);
    if (!imageUrl) missing.push('restaurants/' + r.cover);
    const restaurant = await Restaurant.create({ ownerId: owner._id, name: r.name, cuisine: r.cuisine, city: r.city, phone: r.phone, imageUrl });

    // A dish without a photo file gets imageUrl null: the app shows an emoji tile instead
    const dishes = r.menu.map((m) => {
      const dishImage = findImage('dishes', m.image);
      if (dishImage) found += 1;
      else missing.push('dishes/' + m.image);
      return { name: m.name, description: m.description, price: m.price, category: m.category, imageUrl: dishImage, restaurantId: restaurant._id };
    });
    await MenuItem.insertMany(dishes);
  }

  // Summary printed in the terminal
  console.log('Demo data created: ' + restaurants.length + ' restaurants. Password for all demo accounts: ' + PASSWORD);
  console.log('Dish photos found: ' + found);
  if (missing.length) console.log('No photo yet for (a colored tile with an emoji is shown instead): ' + missing.join(', '));
  await mongoose.disconnect();
}

// Run the seed, and show a clear message if something goes wrong
seed().catch((err) => {
  console.error('Seed error:', err.message);
  process.exit(1);
});
