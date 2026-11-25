// api.js: shared by every web page (login, restaurant dashboard, admin dashboard).
// It does three jobs: keep the login (token + user) in the browser, call the API with that token,
// and send visitors with the wrong role back to the login page.
// It is the web equivalent of ApiService.kt + Session.kt in the mobile app.
// Keys under which the browser (localStorage) remembers the login. The token is the JWT given by POST /api/auth/login.
const TOKEN_KEY = 'raad_token';
const USER_KEY = 'raad_user';

// Called by the login page after a successful login: stores the token and the user (name, role...).
function saveSession(token, user) {
  localStorage.setItem(TOKEN_KEY, token);
  // localStorage only stores text, so the user object is turned into JSON text first
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

// Returns the logged-in user, or null if nobody is logged in (or if the saved text is broken)
function getUser() {
  try { return JSON.parse(localStorage.getItem(USER_KEY)); } catch (e) { return null; }
}

// Forgets the login and goes back to the login page ('/')
function logout() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  location.href = '/';
}

// Calls the API with the saved token. Throws an Error carrying the API message on failure.
// method: 'GET', 'POST', 'PATCH'...; path: what comes after /api, for example '/orders/restaurant'; body: an object sent as JSON (optional)
async function api(method, path, body) {
  // Every request says it sends JSON
  const headers = { 'Content-Type': 'application/json' };
  const token = localStorage.getItem(TOKEN_KEY);
  // The token proves who we are: the backend reads this header in middleware/auth.js
  if (token) headers.Authorization = 'Bearer ' + token;

  // The web pages are served by the same server as the API, so a relative URL is enough (no address to configure)
  const res = await fetch('/api' + path, {
    method,
    headers,
    // Only send a body when there is one (a GET has none)
    body: body ? JSON.stringify(body) : undefined,
  });
  // Read the JSON answer; if the answer is not JSON, use an empty object instead of crashing
  const data = await res.json().catch(() => ({}));
  // 401 = the token is missing, wrong or expired (it lasts 7 days): log out so the user logs in again
  if (res.status === 401 && token) logout();
  // Any other error (400, 403, 404...): throw an Error with the backend's message so the page can show it
  if (!res.ok) {
    const err = new Error(data.message || 'Error');
    err.status = res.status;
    throw err;
  }
  // Success: give the JSON answer to the page
  return data;
}

// Sends the visitor back to the login page if the role is wrong
// Called at the top of each dashboard, for example requireRole('admin'). This only hides the page: the real protection is allowRoles() on the backend.
function requireRole(role) {
  const user = getUser();
  if (!user || user.role !== role) location.href = '/';
  return user;
}
