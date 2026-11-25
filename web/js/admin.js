// admin.js: the admin dashboard (admin.html): statistics, restaurants, users and payments.
// Files it works with: api.js (api(), requireRole()), i18n.js (t(), applyLang()), admin.html (the elements found by id).
// API routes used (all admin only, see backend/src/routes/admin.js): GET /admin/stats, GET /admin/restaurants,
// POST /admin/restaurants, PATCH /admin/restaurants/:id, GET /admin/users, PATCH /admin/users/:id/active, GET /admin/payments.
// Only a logged-in admin may stay on this page, otherwise api.js sends the visitor to the login page
const user = requireRole('admin');
// Show the admin's name in the top bar
document.getElementById('who').textContent = user.name;

addTranslations({
  fr: {
    'cur': 'DT',
    'tab.stats': 'Statistiques', 'tab.restaurants': 'Restaurants', 'tab.users': 'Utilisateurs', 'tab.payments': 'Paiements',
    'stats.orders': 'Commandes', 'stats.revenue': 'Chiffre d’affaires (livrées)',
    'stats.collected': 'Paiements encaissés', 'stats.refunded': 'Paiements remboursés',
    'stats.restaurants': 'Restaurants', 'stats.clients': 'Clients', 'stats.drivers': 'Livreurs',
    'stats.byStatus': 'Commandes par statut', 'stats.perRestaurant': 'Commandes par restaurant',
    'stats.restaurant': 'Restaurant', 'stats.ordersCol': 'Commandes', 'stats.revenueCol': 'CA livré',
    'status.awaiting_payment': 'À payer', 'status.pending': 'En attente', 'status.accepted': 'Acceptée',
    'status.ready': 'Prête', 'status.picked_up': 'En livraison', 'status.delivered': 'Livrée',
    'status.rejected': 'Refusée', 'status.cancelled': 'Annulée',
    'rest.add': 'Créer un restaurant', 'rest.ownerName': 'Nom du propriétaire', 'rest.email': 'E-mail du compte',
    'rest.password': 'Mot de passe', 'rest.name': 'Restaurant', 'rest.cuisine': 'Cuisine', 'rest.city': 'Ville',
    'rest.phone': 'Téléphone', 'rest.owner': 'Propriétaire', 'rest.state': 'État',
    'rest.open': 'Ouvert', 'rest.closed': 'Fermé', 'rest.close': 'Fermer', 'rest.reopen': 'Ouvrir',
    'rest.create': 'Créer', 'rest.created': 'Restaurant créé',
    'users.name': 'Nom', 'users.email': 'E-mail', 'users.role': 'Rôle', 'users.phone': 'Téléphone', 'users.state': 'Compte',
    'users.active': 'Actif', 'users.disabled': 'Désactivé', 'users.disable': 'Désactiver', 'users.enable': 'Activer',
    'users.confirmDisable': 'Désactiver ce compte ?',
    'role.client': 'Client', 'role.driver': 'Livreur', 'role.restaurant': 'Restaurant', 'role.admin': 'Admin',
    'pay.date': 'Date', 'pay.order': 'Commande', 'pay.type': 'Type', 'pay.method': 'Méthode',
    'pay.amount': 'Montant', 'pay.status': 'Statut', 'pay.ref': 'Référence',
    'type.deposit': 'Acompte', 'type.balance': 'Solde', 'method.card': 'Carte', 'method.cash': 'Espèces',
    'pstatus.pending': 'En cours', 'pstatus.succeeded': 'Réussi', 'pstatus.failed': 'Échoué', 'pstatus.refunded': 'Remboursé',
    'empty': 'Aucune donnée',
  },
  en: {
    'cur': 'TND',
    'tab.stats': 'Statistics', 'tab.restaurants': 'Restaurants', 'tab.users': 'Users', 'tab.payments': 'Payments',
    'stats.orders': 'Orders', 'stats.revenue': 'Revenue (delivered)',
    'stats.collected': 'Payments collected', 'stats.refunded': 'Payments refunded',
    'stats.restaurants': 'Restaurants', 'stats.clients': 'Clients', 'stats.drivers': 'Drivers',
    'stats.byStatus': 'Orders by status', 'stats.perRestaurant': 'Orders per restaurant',
    'stats.restaurant': 'Restaurant', 'stats.ordersCol': 'Orders', 'stats.revenueCol': 'Delivered revenue',
    'status.awaiting_payment': 'Awaiting payment', 'status.pending': 'Pending', 'status.accepted': 'Accepted',
    'status.ready': 'Ready', 'status.picked_up': 'On the way', 'status.delivered': 'Delivered',
    'status.rejected': 'Rejected', 'status.cancelled': 'Cancelled',
    'rest.add': 'Create a restaurant', 'rest.ownerName': 'Owner name', 'rest.email': 'Account e-mail',
    'rest.password': 'Password', 'rest.name': 'Restaurant', 'rest.cuisine': 'Cuisine', 'rest.city': 'City',
    'rest.phone': 'Phone', 'rest.owner': 'Owner', 'rest.state': 'State',
    'rest.open': 'Open', 'rest.closed': 'Closed', 'rest.close': 'Close', 'rest.reopen': 'Open',
    'rest.create': 'Create', 'rest.created': 'Restaurant created',
    'users.name': 'Name', 'users.email': 'E-mail', 'users.role': 'Role', 'users.phone': 'Phone', 'users.state': 'Account',
    'users.active': 'Active', 'users.disabled': 'Disabled', 'users.disable': 'Disable', 'users.enable': 'Enable',
    'users.confirmDisable': 'Disable this account?',
    'role.client': 'Client', 'role.driver': 'Driver', 'role.restaurant': 'Restaurant', 'role.admin': 'Admin',
    'pay.date': 'Date', 'pay.order': 'Order', 'pay.type': 'Type', 'pay.method': 'Method',
    'pay.amount': 'Amount', 'pay.status': 'Status', 'pay.ref': 'Reference',
    'type.deposit': 'Deposit', 'type.balance': 'Balance', 'method.card': 'Card', 'method.cash': 'Cash',
    'pstatus.pending': 'Pending', 'pstatus.succeeded': 'Succeeded', 'pstatus.failed': 'Failed', 'pstatus.refunded': 'Refunded',
    'empty': 'No data',
  },
  ar: {
    'cur': 'د.ت',
    'tab.stats': 'الإحصائيات', 'tab.restaurants': 'المطاعم', 'tab.users': 'المستخدمين', 'tab.payments': 'الدفوعات',
    'stats.orders': 'الطلبات', 'stats.revenue': 'المداخيل (الطلبات المتسلّمة)',
    'stats.collected': 'الدفوعات المقبوضة', 'stats.refunded': 'الدفوعات المرجّعة',
    'stats.restaurants': 'المطاعم', 'stats.clients': 'الحرفاء', 'stats.drivers': 'الليفرور',
    'stats.byStatus': 'الطلبات حسب الحالة', 'stats.perRestaurant': 'الطلبات حسب المطعم',
    'stats.restaurant': 'المطعم', 'stats.ordersCol': 'الطلبات', 'stats.revenueCol': 'المداخيل',
    'status.awaiting_payment': 'في انتظار الدفع', 'status.pending': 'في الانتظار', 'status.accepted': 'مقبول',
    'status.ready': 'حاضر', 'status.picked_up': 'في الطريق', 'status.delivered': 'تسلّم',
    'status.rejected': 'مرفوض', 'status.cancelled': 'ملغي',
    'rest.add': 'اعمل مطعم جديد', 'rest.ownerName': 'اسم المالك', 'rest.email': 'إيميل الحساب',
    'rest.password': 'كلمة السر', 'rest.name': 'المطعم', 'rest.cuisine': 'نوع الماكلة', 'rest.city': 'المدينة',
    'rest.phone': 'التليفون', 'rest.owner': 'المالك', 'rest.state': 'الحالة',
    'rest.open': 'مفتوح', 'rest.closed': 'مغلق', 'rest.close': 'سكّر', 'rest.reopen': 'حلّ',
    'rest.create': 'اعمل', 'rest.created': 'تعمل المطعم',
    'users.name': 'الاسم', 'users.email': 'الإيميل', 'users.role': 'الدور', 'users.phone': 'التليفون', 'users.state': 'الحساب',
    'users.active': 'مفعّل', 'users.disabled': 'موقّف', 'users.disable': 'وقّف', 'users.enable': 'فعّل',
    'users.confirmDisable': 'تحب توقّف هالحساب؟',
    'role.client': 'حريف', 'role.driver': 'ليفرور', 'role.restaurant': 'مطعم', 'role.admin': 'أدمين',
    'pay.date': 'التاريخ', 'pay.order': 'الطلب', 'pay.type': 'النوع', 'pay.method': 'الطريقة',
    'pay.amount': 'المبلغ', 'pay.status': 'الحالة', 'pay.ref': 'المرجع',
    'type.deposit': 'عربون', 'type.balance': 'الباقي', 'method.card': 'كارت', 'method.cash': 'كاش',
    'pstatus.pending': 'في الانتظار', 'pstatus.succeeded': 'نجح', 'pstatus.failed': 'فشل', 'pstatus.refunded': 'مرجّع',
    'empty': 'ما فما حتى معطيات',
  },
});

// Short name for document.getElementById
const $ = (id) => document.getElementById(id);
// State of the page: the data as last received from the API
let stats = null;
let restaurants = [];
let users = [];
let payments = [];

// Escapes text before it is placed in HTML, so a name like <b> cannot break the page
function esc(s) {
  return String(s === undefined || s === null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
// Amounts have 3 decimals because the Tunisian dinar is divided in 1000 millimes
function money(n) { return Number(n || 0).toFixed(3) + ' ' + t('cur'); }
// Language code used to format dates
function locale() { return LANG === 'ar' ? 'ar-TN' : LANG === 'en' ? 'en-GB' : 'fr-FR'; }
// A table row saying 'no data', used when a list is empty
function emptyRow(cols) { return '<tr><td colspan="' + cols + '">' + esc(t('empty')) + '</td></tr>'; }

// ---------- Statistics ----------
// HTML of one number card of the statistics tab
function statCard(label, value) {
  return '<div class="card stat"><div class="order-meta">' + esc(label) + '</div><div class="num">' + value + '</div></div>';
}

// Draws the statistics tab from the answer of GET /admin/stats
function renderStats() {
  if (!stats) return;
  // Number of users per role: { client: 3, driver: 1, ... }
  const roles = stats.usersByRole || {};
  $('statCards').innerHTML = [
    statCard(t('stats.orders'), stats.totalOrders),
    statCard(t('stats.revenue'), esc(money(stats.revenue))),
    statCard(t('stats.collected'), esc(money(stats.paymentsCollected))),
    statCard(t('stats.refunded'), esc(money(stats.paymentsRefunded))),
    statCard(t('stats.restaurants'), stats.restaurantCount),
    statCard(t('stats.clients'), roles.client || 0),
    statCard(t('stats.drivers'), roles.driver || 0),
  ].join('');

  // One bar per order status, in the order of the order life cycle
  const statuses = ['awaiting_payment', 'pending', 'accepted', 'ready', 'picked_up', 'delivered', 'rejected', 'cancelled'];
  const counts = stats.ordersByStatus || {};
  // The longest bar is 100% wide, the others are relative to it (at least 1 to avoid dividing by zero)
  const max = Math.max(1, ...statuses.map((s) => counts[s] || 0));
  $('statusBars').innerHTML = statuses.map((s) => {
    const n = counts[s] || 0;
    return '<div class="bar-row"><div class="bar-label">' + esc(t('status.' + s)) + '</div>' +
      '<div class="bar-track"><div class="bar-fill" style="width:' + (n / max * 100) + '%"></div></div>' +
      '<div class="bar-num">' + n + '</div></div>';
  }).join('');

  // Table of orders and revenue per restaurant
  $('perRestaurantBody').innerHTML = stats.perRestaurant.length
    ? stats.perRestaurant.map((r) => '<tr><td>' + esc(r.name) + '</td><td>' + r.orders + '</td><td>' + esc(money(r.revenue)) + '</td></tr>').join('')
    : emptyRow(3);
}

// ---------- Restaurants ----------
// Draws the restaurants table (the owner's name and e-mail come from the API)
function renderRestaurants() {
  $('restBody').innerHTML = restaurants.length ? restaurants.map((r) => {
    const owner = r.ownerId || {};
    return '<tr><td>' + esc(r.name) + '</td><td>' + esc(r.cuisine) + '</td><td>' + esc(r.city) + '</td>' +
      '<td>' + esc(owner.name) + '<div class="order-meta">' + esc(owner.email) + '</div></td>' +
      '<td><span class="badge ' + (r.isOpen ? 'pill-open' : 'pill-closed') + '">' + esc(r.isOpen ? t('rest.open') : t('rest.closed')) + '</span></td>' +
      '<td><button class="btn btn-ghost btn-sm" data-action="toggle-rest" data-id="' + r._id + '">' + esc(r.isOpen ? t('rest.close') : t('rest.reopen')) + '</button></td></tr>';
  }).join('') : emptyRow(6);
}

// ---------- Users ----------
// Draws the users table, with a button to disable or enable each account
function renderUsers() {
  $('usersBody').innerHTML = users.length ? users.map((u) => {
    // The admin gets no button on their own row: the API also refuses it, so nobody can lock themselves out
    const self = u._id === user.id;
    const button = self ? '' :
      '<button class="btn ' + (u.isActive ? 'btn-bad' : 'btn-ok') + ' btn-sm" data-action="toggle-user" data-id="' + u._id + '">' +
      esc(u.isActive ? t('users.disable') : t('users.enable')) + '</button>';
    return '<tr class="' + (u.isActive ? '' : 'dim') + '"><td>' + esc(u.name) + '</td><td>' + esc(u.email) + '</td>' +
      '<td><span class="badge">' + esc(t('role.' + u.role)) + '</span></td><td>' + esc(u.phone) + '</td>' +
      '<td>' + esc(u.isActive ? t('users.active') : t('users.disabled')) + '</td><td>' + button + '</td></tr>';
  }).join('') : emptyRow(6);
}

// ---------- Payments ----------
// Draws the payments table: the deposit and the balance of an order are two separate rows
function renderPayments() {
  $('paymentsBody').innerHTML = payments.length ? payments.map((p) => {
    const order = p.orderId ? '#' + String(p.orderId._id).slice(-6) : '-';
    return '<tr><td>' + esc(new Date(p.createdAt).toLocaleString(locale())) + '</td><td>' + esc(order) + '</td>' +
      '<td>' + esc(t('type.' + p.type)) + '</td><td>' + esc(t('method.' + p.method)) + '</td>' +
      '<td>' + esc(money(p.amount)) + '</td><td><span class="badge">' + esc(t('pstatus.' + p.status)) + '</span></td>' +
      '<td class="order-meta">' + esc(p.providerRef ? String(p.providerRef).slice(-8) : '-') + '</td></tr>';
  }).join('') : emptyRow(7);
}

// ---------- Loading ----------
// One loader per tab: ask the API, keep the answer, redraw the tab
async function loadStats() { stats = await api('GET', '/admin/stats'); renderStats(); }
async function loadRestaurants() { restaurants = await api('GET', '/admin/restaurants'); renderRestaurants(); }
async function loadUsers() { users = await api('GET', '/admin/users'); renderUsers(); }
async function loadPayments() { payments = await api('GET', '/admin/payments'); renderPayments(); }
// The names match the panel ids in admin.html (statsPanel, restaurantsPanel...)
const loaders = { stats: loadStats, restaurants: loadRestaurants, users: loadUsers, payments: loadPayments };

// ---------- Events ----------
// Tabs: show the clicked panel, hide the others, and reload its data so it is fresh
document.querySelectorAll('[data-tab]').forEach((btn) => {
  btn.addEventListener('click', () => {
    const current = btn.dataset.tab;
    document.querySelectorAll('[data-tab]').forEach((b) => b.classList.toggle('active', b === btn));
    Object.keys(loaders).forEach((name) => $(name + 'Panel').classList.toggle('hidden', name !== current));
    loaders[current]().catch((err) => alert(err.message));
  });
});

// Form that creates a restaurant AND its owner account (POST /admin/restaurants). This is the only way to get a restaurant account.
$('restForm').addEventListener('submit', async (e) => {
  // Stop the browser from reloading the page when the form is sent
  e.preventDefault();
  const msg = $('restMsg');
  msg.textContent = '';
  try {
    await api('POST', '/admin/restaurants', {
      ownerName: $('fOwnerName').value.trim(),
      email: $('fEmail').value.trim(),
      password: $('fPassword').value,
      name: $('fName').value.trim(),
      cuisine: $('fCuisine').value.trim(),
      city: $('fCity').value.trim(),
      phone: $('fPhone').value.trim(),
    });
    $('restForm').reset();
    // Green message on success, red message on error (colors defined in style.css)
    msg.style.color = 'var(--ok)';
    msg.textContent = t('rest.created');
    await loadRestaurants();
  } catch (err) {
    msg.style.color = 'var(--bad)';
    msg.textContent = err.message;
  }
});

// One listener for all buttons created by the render functions (event delegation), as in restaurant.js
document.addEventListener('click', async (e) => {
  const el = e.target.closest('[data-action]');
  if (!el) return;
  const id = el.dataset.id;
  try {
    // Close or reopen a restaurant
    if (el.dataset.action === 'toggle-rest') {
      const r = restaurants.find((x) => x._id === id);
      await api('PATCH', '/admin/restaurants/' + id, { isOpen: !r.isOpen });
      await loadRestaurants();
    // Disable or enable an account (a disabled user can no longer log in); ask for confirmation before disabling
    } else if (el.dataset.action === 'toggle-user') {
      const u = users.find((x) => x._id === id);
      if (u.isActive && !confirm(t('users.confirmDisable'))) return;
      await api('PATCH', '/admin/users/' + id + '/active', { isActive: !u.isActive });
      await loadUsers();
    }
  } catch (err) { alert(err.message); }
});

// Called by applyLang() each time the language changes
// Called by applyLang() each time the language changes: redraw everything in the new language
function onLangChange() {
  renderStats();
  renderRestaurants();
  renderUsers();
  renderPayments();
}

// Start: translate the page, then load the four lists
applyLang();
Object.values(loaders).forEach((load) => load().catch((err) => alert(err.message)));
