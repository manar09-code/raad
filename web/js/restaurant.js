// Restaurant dashboard: incoming orders and menu management.
// Everything here talks to the API through api() (defined in api.js).
const user = requireRole('restaurant');
document.getElementById('who').textContent = user.name;

// Texts of the page in French, English and Tunisian Arabic
addTranslations({
  fr: {
    'cur': 'DT',
    'tab.orders': 'Commandes', 'tab.menu': 'Menu',
    'rest.open': 'Ouvert', 'rest.closed': 'Fermé',
    'rest.setClosed': 'Fermer le restaurant', 'rest.setOpen': 'Ouvrir le restaurant',
    'orders.filter': 'Statut', 'orders.all': 'Toutes', 'orders.empty': 'Aucune commande',
    'status.pending': 'En attente', 'status.accepted': 'Acceptée', 'status.ready': 'Prête',
    'status.picked_up': 'En livraison', 'status.delivered': 'Livrée', 'status.rejected': 'Refusée',
    'status.cancelled': 'Annulée', 'status.awaiting_payment': 'À payer',
    'order.client': 'Client', 'order.address': 'Adresse', 'order.note': 'Note', 'order.total': 'Total',
    'order.deposit': 'Acompte payé', 'order.balance': 'Reste à payer',
    'order.cash': 'espèces', 'order.online': 'en ligne',
    'btn.accept': 'Accepter', 'btn.reject': 'Refuser', 'btn.ready': 'Marquer prête',
    'confirm.reject': 'Refuser cette commande ? L’acompte sera remboursé.',
    'menu.add': 'Ajouter un plat', 'menu.edit': 'Modifier le plat',
    'menu.name': 'Nom', 'menu.description': 'Description', 'menu.price': 'Prix (DT)',
    'menu.category': 'Catégorie', 'menu.state': 'État', 'menu.image': 'Image (lien ou /images/...)',
    'menu.save': 'Enregistrer', 'menu.cancel': 'Annuler',
    'menu.available': 'Disponible', 'menu.unavailable': 'Indisponible',
    'menu.markOff': 'Rendre indisponible', 'menu.markOn': 'Rendre disponible',
    'menu.editBtn': 'Modifier', 'menu.delete': 'Supprimer',
    'menu.confirmDelete': 'Supprimer ce plat ?', 'menu.empty': 'Aucun plat',
  },
  en: {
    'cur': 'TND',
    'tab.orders': 'Orders', 'tab.menu': 'Menu',
    'rest.open': 'Open', 'rest.closed': 'Closed',
    'rest.setClosed': 'Close restaurant', 'rest.setOpen': 'Open restaurant',
    'orders.filter': 'Status', 'orders.all': 'All', 'orders.empty': 'No orders',
    'status.pending': 'Pending', 'status.accepted': 'Accepted', 'status.ready': 'Ready',
    'status.picked_up': 'On the way', 'status.delivered': 'Delivered', 'status.rejected': 'Rejected',
    'status.cancelled': 'Cancelled', 'status.awaiting_payment': 'Awaiting payment',
    'order.client': 'Client', 'order.address': 'Address', 'order.note': 'Note', 'order.total': 'Total',
    'order.deposit': 'Deposit paid', 'order.balance': 'Balance due',
    'order.cash': 'cash', 'order.online': 'online',
    'btn.accept': 'Accept', 'btn.reject': 'Reject', 'btn.ready': 'Mark as ready',
    'confirm.reject': 'Reject this order? The deposit will be refunded.',
    'menu.add': 'Add a dish', 'menu.edit': 'Edit dish',
    'menu.name': 'Name', 'menu.description': 'Description', 'menu.price': 'Price (TND)',
    'menu.category': 'Category', 'menu.state': 'State', 'menu.image': 'Image (link or /images/...)',
    'menu.save': 'Save', 'menu.cancel': 'Cancel',
    'menu.available': 'Available', 'menu.unavailable': 'Unavailable',
    'menu.markOff': 'Mark unavailable', 'menu.markOn': 'Mark available',
    'menu.editBtn': 'Edit', 'menu.delete': 'Delete',
    'menu.confirmDelete': 'Delete this dish?', 'menu.empty': 'No dishes',
  },
  ar: {
    'cur': 'د.ت',
    'tab.orders': 'الطلبات', 'tab.menu': 'المينيو',
    'rest.open': 'مفتوح', 'rest.closed': 'مغلق',
    'rest.setClosed': 'سكّر المطعم', 'rest.setOpen': 'حلّ المطعم',
    'orders.filter': 'الحالة', 'orders.all': 'الكل', 'orders.empty': 'ما فما حتى طلب',
    'status.pending': 'في الانتظار', 'status.accepted': 'مقبول', 'status.ready': 'حاضر',
    'status.picked_up': 'في الطريق', 'status.delivered': 'تسلّم', 'status.rejected': 'مرفوض',
    'status.cancelled': 'ملغي', 'status.awaiting_payment': 'في انتظار الدفع',
    'order.client': 'الحريف', 'order.address': 'العنوان', 'order.note': 'ملاحظة', 'order.total': 'المجموع',
    'order.deposit': 'العربون المخلّص', 'order.balance': 'الباقي',
    'order.cash': 'كاش', 'order.online': 'أونلاين',
    'btn.accept': 'اقبل', 'btn.reject': 'ارفض', 'btn.ready': 'الطلب حاضر',
    'confirm.reject': 'تحب ترفض الطلب؟ العربون باش يترجّع.',
    'menu.add': 'زيد ماكلة', 'menu.edit': 'بدّل الماكلة',
    'menu.name': 'الاسم', 'menu.description': 'الوصف', 'menu.price': 'السوم (دينار)',
    'menu.category': 'الصنف', 'menu.state': 'الحالة', 'menu.image': 'صورة (رابط أو /images/...)',
    'menu.save': 'سجّل', 'menu.cancel': 'إلغاء',
    'menu.available': 'موجودة', 'menu.unavailable': 'مش موجودة',
    'menu.markOff': 'ما عادش موجودة', 'menu.markOn': 'رجّعها موجودة',
    'menu.editBtn': 'بدّل', 'menu.delete': 'امسح',
    'menu.confirmDelete': 'تحب تمسح هالماكلة؟', 'menu.empty': 'ما فما حتى ماكلة',
  },
});

// State of the page: the restaurant, its dishes and its orders, as last received from the API
let restaurant = null;
let menu = [];
let orders = [];
let editingId = null; // id of the dish being edited, or null when the form adds a new dish

// Short name for document.getElementById
const $ = (id) => document.getElementById(id);

// Escapes text before it is placed in HTML, so a name like <b> cannot break the page
function esc(s) {
  return String(s === undefined || s === null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
function money(n) { return Number(n).toFixed(3) + ' ' + t('cur'); }
function locale() { return LANG === 'ar' ? 'ar-TN' : LANG === 'en' ? 'en-GB' : 'fr-FR'; }

// ---------- Header (restaurant name and open/closed) ----------
function renderHeader() {
  if (!restaurant) return;
  $('restName').textContent = restaurant.name;
  $('restMeta').textContent = [restaurant.cuisine, restaurant.city, restaurant.phone].filter(Boolean).join(' · ');
  const badge = $('openBadge');
  badge.textContent = restaurant.isOpen ? t('rest.open') : t('rest.closed');
  badge.className = 'badge ' + (restaurant.isOpen ? 'pill-open' : 'pill-closed');
  $('toggleOpen').textContent = restaurant.isOpen ? t('rest.setClosed') : t('rest.setOpen');
}

// ---------- Orders ----------
function renderFilter() {
  const current = $('statusFilter').value;
  const statuses = ['pending', 'accepted', 'ready', 'picked_up', 'delivered', 'rejected', 'cancelled'];
  $('statusFilter').innerHTML = '<option value="">' + esc(t('orders.all')) + '</option>' +
    statuses.map((s) => '<option value="' + s + '">' + esc(t('status.' + s)) + '</option>').join('');
  $('statusFilter').value = current;
}

// HTML of one order card, with the buttons that fit its status
function orderCard(o) {
  const client = o.clientId || {};
  const items = (o.items || []).map((i) =>
    `<li><span>${i.quantity} × ${esc(i.name)}</span><span>${money(i.price * i.quantity)}</span></li>`).join('');
  let buttons = '';
  if (o.status === 'pending') {
    buttons = `<button class="btn btn-ok btn-sm" data-action="accept" data-id="${o._id}">${esc(t('btn.accept'))}</button>
               <button class="btn btn-bad btn-sm" data-action="reject" data-id="${o._id}">${esc(t('btn.reject'))}</button>`;
  } else if (o.status === 'accepted') {
    buttons = `<button class="btn btn-primary btn-sm" data-action="ready" data-id="${o._id}">${esc(t('btn.ready'))}</button>`;
  }
  const note = o.note ? '<div class="order-meta"><strong>' + esc(t('order.note')) + ':</strong> ' + esc(o.note) + '</div>' : '';
  return `<div class="card">
    <div class="order-head">
      <strong>#${esc(String(o._id).slice(-6))}</strong>
      <span class="badge st-${o.status}">${esc(t('status.' + o.status))}</span>
    </div>
    <div class="order-meta">${esc(new Date(o.createdAt).toLocaleString(locale()))}</div>
    <div class="order-meta">${esc(t('order.client'))}: ${esc(client.name)} · ${esc(client.phone)}</div>
    <div class="order-meta">${esc(t('order.address'))}: ${esc(o.deliveryAddress)}</div>
    ${note}
    <ul class="order-items">${items}</ul>
    <div class="money">
      <div><span>${esc(t('order.total'))}</span><strong>${money(o.total)}</strong></div>
      <div><span>${esc(t('order.deposit'))}</span><span>${money(o.depositAmount)}</span></div>
      <div><span>${esc(t('order.balance'))} (${esc(t('order.' + o.balanceMethod))})</span><span>${money(o.balanceAmount)}</span></div>
    </div>
    <div class="actions">${buttons}</div>
  </div>`;
}

function renderOrders() {
  const filter = $('statusFilter').value;
  const list = filter ? orders.filter((o) => o.status === filter) : orders;
  const pending = orders.filter((o) => o.status === 'pending').length;
  $('pendingCount').textContent = pending;
  $('pendingCount').classList.toggle('hidden', pending === 0);
  $('ordersList').innerHTML = list.length ? list.map(orderCard).join('') : '<div class="card">' + esc(t('orders.empty')) + '</div>';
}

// ---------- Menu ----------
function renderMenu() {
  if (!menu.length) {
    $('menuBody').innerHTML = '<tr><td colspan="5">' + esc(t('menu.empty')) + '</td></tr>';
    return;
  }
  $('menuBody').innerHTML = menu.map((m) => {
    // small photo of the dish, or a grey square when there is none
    const photo = m.imageUrl
      ? '<img class="thumb" src="' + esc(m.imageUrl) + '" alt="">'
      : '<div class="thumb thumb-empty"></div>';
    return `<tr class="${m.available ? '' : 'dim'}">
    <td><div class="dish-cell">${photo}<div>${esc(m.name)}<div class="order-meta">${esc(m.description)}</div></div></div></td>
    <td>${esc(m.category)}</td>
    <td>${money(m.price)}</td>
    <td><span class="badge">${esc(m.available ? t('menu.available') : t('menu.unavailable'))}</span></td>
    <td><div class="actions" style="margin:0">
      <button class="btn btn-dark btn-sm" data-action="edit-dish" data-id="${m._id}">${esc(t('menu.editBtn'))}</button>
      <button class="btn btn-ghost btn-sm" data-action="toggle-dish" data-id="${m._id}">${esc(m.available ? t('menu.markOff') : t('menu.markOn'))}</button>
      <button class="btn btn-bad btn-sm" data-action="delete-dish" data-id="${m._id}">${esc(t('menu.delete'))}</button>
    </div></td>
  </tr>`;
  }).join('');
}

function setFormTitle() { $('formTitle').textContent = t(editingId ? 'menu.edit' : 'menu.add'); }

function resetForm() {
  editingId = null;
  $('dishForm').reset();
  $('cancelEdit').classList.add('hidden');
  $('formError').textContent = '';
  setFormTitle();
}

// Fills the form with a dish so it can be edited
function startEdit(id) {
  const m = menu.find((x) => x._id === id);
  if (!m) return;
  editingId = id;
  $('dishName').value = m.name;
  $('dishPrice').value = m.price;
  $('dishCategory').value = m.category || '';
  $('dishDescription').value = m.description || '';
  $('dishImage').value = m.imageUrl || '';
  $('cancelEdit').classList.remove('hidden');
  setFormTitle();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

// ---------- Loading data ----------
async function loadRestaurant() {
  const data = await api('GET', '/restaurants/mine');
  restaurant = data.restaurant;
  menu = data.menu;
  renderHeader();
  renderMenu();
}

async function loadOrders() {
  try {
    orders = await api('GET', '/orders/restaurant');
    renderOrders();
  } catch (err) { /* ignored: the next refresh tries again */ }
}

// ---------- Events ----------
document.querySelectorAll('[data-tab]').forEach((btn) => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('[data-tab]').forEach((b) => b.classList.toggle('active', b === btn));
    $('ordersPanel').classList.toggle('hidden', btn.dataset.tab !== 'orders');
    $('menuPanel').classList.toggle('hidden', btn.dataset.tab !== 'menu');
  });
});

$('statusFilter').addEventListener('change', renderOrders);
$('cancelEdit').addEventListener('click', resetForm);

$('toggleOpen').addEventListener('click', async () => {
  try {
    restaurant = await api('PATCH', '/restaurants/mine', { isOpen: !restaurant.isOpen });
    renderHeader();
  } catch (err) { alert(err.message); }
});

// Add or update a dish
$('dishForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  $('formError').textContent = '';
  const body = {
    name: $('dishName').value.trim(),
    description: $('dishDescription').value.trim(),
    price: parseFloat($('dishPrice').value),
    category: $('dishCategory').value.trim(),
    imageUrl: $('dishImage').value.trim(),
  };
  try {
    if (editingId) await api('PATCH', '/menu/' + editingId, body);
    else await api('POST', '/menu', body);
    resetForm();
    await loadRestaurant();
  } catch (err) { $('formError').textContent = err.message; }
});

// One listener for all buttons created by the render functions
document.addEventListener('click', async (e) => {
  const el = e.target.closest('[data-action]');
  if (!el) return;
  const action = el.dataset.action;
  const id = el.dataset.id;
  try {
    if (action === 'accept' || action === 'ready') {
      await api('PATCH', '/orders/' + id + '/' + action);
      await loadOrders();
    } else if (action === 'reject') {
      if (confirm(t('confirm.reject'))) {
        await api('PATCH', '/orders/' + id + '/reject');
        await loadOrders();
      }
    } else if (action === 'edit-dish') {
      startEdit(id);
    } else if (action === 'toggle-dish') {
      const m = menu.find((x) => x._id === id);
      await api('PATCH', '/menu/' + id, { available: !m.available });
      await loadRestaurant();
    } else if (action === 'delete-dish') {
      if (confirm(t('menu.confirmDelete'))) {
        await api('DELETE', '/menu/' + id);
        await loadRestaurant();
      }
    }
  } catch (err) { alert(err.message); }
});

// Called by applyLang() each time the language changes
function onLangChange() {
  renderFilter();
  renderHeader();
  renderOrders();
  renderMenu();
  setFormTitle();
}

applyLang();
loadRestaurant().catch((err) => alert(err.message));
loadOrders();
setInterval(loadOrders, 10000); // refresh the orders every 10 seconds
