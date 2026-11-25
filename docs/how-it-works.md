# How Ra’ad works

A guide to understand the whole project: the five parts, how they talk to each other, what happens to one order, how the payment service works, and the Kotlin ideas used in the phone app. It ends with the questions a jury is likely to ask.

Everything below comes from the real code. File names are given so you can open them and check.

---

## 1. The five parts

| Part | Folder | Technology | Port | Who uses it |
|---|---|---|---|---|
| **API** | `backend/` | Node.js, Express, MongoDB (Mongoose) | 5000 | Everyone: it is the only door to the data |
| **Payment service** | `payment-service/` | Node.js, Express | 5001 | Only the API |
| **Web apps** | `web/` | HTML, CSS, JavaScript | served by the API on 5000 | Restaurant and admin |
| **Mobile app** | `mobile/` | Kotlin, Jetpack Compose | – | Client and driver |
| **Database** | MongoDB Atlas (cloud) | MongoDB | – | Only the API |

The mobile app is one app with two roles: after login it shows the client screens or the driver screens depending on `user.role`. The web has two dashboards (restaurant and admin) that share the same login page.

```
   Phone (client / driver)          Browser (restaurant / admin)
   Kotlin + Retrofit                HTML + JavaScript fetch
          │  HTTP + JSON                      │  HTTP + JSON
          └──────────────┬────────────────────┘
                         ▼
                 API  (Express, port 5000)
                 │                     │
        Mongoose │                     │ fetch (HTTP + JSON)
                 ▼                     ▼
        MongoDB Atlas           Payment service (port 5001)
        (users, orders,         (simulated gateway:
         payments, reviews)      cards, refunds, tokens)
```

**The golden rule: the API is the only part that talks to everything.** The phone and the web never touch the database and never call the payment service directly. If you remember one sentence for the jury, remember this one.

---

## 2. How the parts are connected

| From → To | How | Where in the code |
|---|---|---|
| Phone → API | Retrofit turns each Kotlin function into an HTTP request | `mobile/.../data/ApiService.kt` |
| Phone keeps the login | Token saved in SharedPreferences, added to every request by an OkHttp interceptor | `data/Session.kt`, `Api` object in `ApiService.kt` |
| Web → API | `fetch('/api' + path)` with the token from `localStorage` | `web/js/api.js` (function `api()`) |
| Web pages are served by | The API itself (`express.static` on the `web/` folder) | `backend/src/server.js` |
| API → Database | Mongoose models | `backend/src/models/*.js` |
| API → Payment service | `fetch(PAYMENT_URL + '/charge')` and `/refund` | `callPayment()` in `backend/src/routes/orders.js` |

Three details that explain why it works on your PC:

- **`adb reverse tcp:5000 tcp:5000`** makes `localhost:5000` on the phone point to the API on your PC through the USB cable. That is why `BASE_URL` in the app is `http://localhost:5000/`. (On the emulator you would use `10.0.2.2` instead.)
- The **web pages need no address**: they are served by the API, so `/api/...` is enough.
- The API finds the payment service with `PAYMENT_URL=http://localhost:5001` in `backend/.env`. If that service is not running, the API answers “payment service unavailable” instead of crashing. This is the message you saw earlier.

### Security in three layers

1. **Login → token.** `POST /api/auth/login` checks the password (stored hashed with bcrypt, never in clear) and returns a JWT. The token holds the user id and role, is signed with `JWT_SECRET`, and expires after 7 days.
2. **Every request carries the token** in the header `Authorization: Bearer <token>`. The middleware `auth` (`backend/src/middleware/auth.js`) checks it and loads the user.
3. **Roles.** `allowRoles('client')`, `allowRoles('driver')`, etc. decide who may call a route. Hiding a button on the web (`requireRole()` in `api.js`) is only cosmetic; the real protection is on the API.

Other protections worth mentioning: nobody can register as admin or restaurant from the app (only `driver`, everything else becomes `client`); prices always come from the database, never from the phone; a deactivated account is refused even with a valid token; a driver can only act on deliveries assigned to him.

---

## 3. One order, from the phone to the door

| # | Who | What they do | Request | What the API does | Order status |
|---|---|---|---|---|---|
| 1 | Client (phone) | Logs in | `POST /api/auth/login` | Checks password, returns token + user | – |
| 2 | Client | Browses restaurants | `GET /api/restaurants` | Lists restaurants with average rating | – |
| 3 | Client | Adds dishes | *(nothing)* | The cart lives only in phone memory (`data/Cart.kt`) | – |
| 4 | Client | Orders, enters address, card and how to pay the balance | `POST /api/orders` | Rebuilds the lines with the **real prices**, computes total, deposit (50 %), balance, saves the order | `awaiting_payment` |
| 5 | API → payment service | – | `POST /charge` | Charges the deposit, returns a reference (and a token if the balance is online) | |
| 6 | API | – | – | Saves a `Payment` (deposit), sets the order status | **`pending`** |
| 7 | Restaurant (browser) | Sees the order, clicks Accept | `PATCH /api/orders/:id/accept` | Checks the order belongs to this restaurant | `accepted` |
| 8 | Restaurant | Marks it ready | `PATCH /api/orders/:id/ready` | – | `ready` |
| 9 | Driver (phone) | Sees it in “available orders”, takes it | `PATCH /api/orders/:id/take` | One atomic update: only one driver can win (otherwise 409) | `ready` + driver set |
| 10 | Driver | Picked up | `PATCH /api/orders/:id/pickup` | – | `picked_up` |
| 11 | Driver | Delivered | `PATCH /api/orders/:id/deliver` | Cash: records the balance as paid. Online: charges the saved token | **`delivered`** |
| 12 | Client | Rates restaurant, driver and app, adds a comment | `POST /api/reviews` | Creates or updates the rating | – |

Other endings:

- **The client cancels** while the order is `pending` (`PATCH /orders/:id/cancel`): the deposit is refunded, status `cancelled`.
- **The restaurant rejects** (`PATCH /orders/:id/reject`): the deposit is refunded, status `rejected`.
- **The card is refused** at step 5: the order stays `awaiting_payment`, the restaurant never sees it, and the client can try again with `POST /api/orders/:id/pay`.

### How does everyone see the changes?

There are no push notifications and no websockets: the screens **ask again regularly (polling)**.

- Order screen on the phone: every 5 seconds (`OrderScreen.kt`, loop with `delay(5000)` inside a `LaunchedEffect`).
- Driver screen: every 5 seconds (`DriverScreen.kt`).
- Restaurant dashboard: every 10 seconds (`setInterval(loadOrders, 10000)` in `restaurant.js`).

That is simple and reliable for a demo. A production version would use websockets or push notifications (see section 7).

### The order life cycle

```
awaiting_payment ──deposit paid──▶ pending ──accept──▶ accepted ──ready──▶ ready ──pickup──▶ picked_up ──deliver──▶ delivered
                                      │
                                      ├──client cancels──▶ cancelled   (deposit refunded)
                                      └──restaurant rejects──▶ rejected (deposit refunded)
```

The API refuses a move that is not allowed (for example accepting an order that is already `ready` answers 400). The business rules RG01 to RG08 are listed in `docs/besoins.md` and mentioned in the comments of `orders.js`.

---

## 4. The payment service, step by step

It is a **separate small server that simulates a payment gateway** such as Stripe. Why separate? Because in a real project the card data must never go through your own server logic or database: a specialised provider handles it. The separation also lets you explain the architecture clearly.

**What the API sends** (`backend/src/routes/orders.js`):

```
POST http://localhost:5001/charge
{ amount, card: { number, expMonth, expYear, cvc }, idempotencyKey, saveToken }
```

**What the payment service does** (`payment-service/server.js`):

1. Refuses the request if the amount is missing or there is no card or token (400).
2. **Idempotency key:** if the same key was already charged, it returns the first result and charges nothing. The keys are `order-<id>-deposit` and `order-<id>-balance`, so a repeated request never charges the client twice.
3. Checks the card: the number with the **Luhn algorithm**, the CVC (3 or 4 digits) and the expiry date. A bad card answers **402** with a reason (`invalid_card`, `invalid_cvc`, `expired_card`).
4. Special test cards (see below) trigger a refusal on purpose.
5. Keeps only the **card brand and the last 4 digits**, never the full number.
6. Creates a payment with a random reference `pay_...` and status `succeeded`.
7. If `saveToken` is true, it also creates a **token** `tok_...` that stands for the card. The API keeps this token on the order (hidden field `cardToken`).
8. Everything is saved in `payment-service/payments.json` (a tiny file database, ignored by Git).

**Why a token?** The client pays 50 % by card at ordering, and the other 50 % at delivery. If the client chose to pay the balance online, the API needs to charge the card again later **without having the card number**. It sends the token, and the payment service finds the card behind it.

**Refund:** `POST /refund { ref }`. The API uses the reference saved in the `Payment` document. Refunding twice changes nothing the second time.

**What the API stores:** a `Payment` document per money movement (`type` deposit or balance, `method` card or cash, `amount`, `status`, `providerRef`). Never a card number. The admin dashboard shows these payments.

### Test cards

| Card number | Result |
|---|---|
| 4242 4242 4242 4242 (Visa) | Accepted |
| 5555 5555 5555 4444 (Mastercard) | Accepted |
| 3782 822463 10005 (Amex) | Accepted |
| 4000 0000 0000 0002 | Refused: insufficient funds |
| 4000 0000 0000 0341 | Deposit accepted, but the **balance charge at delivery is refused** |

Expiry: any future date (for example 12/30). CVC: 3 digits (4 for Amex).

**The failed balance:** with the card ending in 0341, the online charge at delivery returns 402. The order stays `picked_up`, the app tells the driver, and he can confirm with `collectCash: true` to take the balance in cash. This is the best way to show the jury that failures are handled.

---

## 5. A guided tour of the mobile code (Kotlin and Compose)

Open the files while you read. All of them are commented.

### Folder map (`mobile/app/src/main/java/com/raad/app/`)

| Folder / file | What it is |
|---|---|
| `MainActivity.kt` | The only Android activity. It starts the session and shows `RaadApp()` |
| `data/` | Everything about data: API calls, models, session, cart, settings |
| `data/ApiService.kt` | The list of API calls (Retrofit) and the `Api` object that builds the client |
| `data/Session.kt` | The saved login (token and user) |
| `data/Cart.kt` | The shopping cart, in memory |
| `ui/` | The screens (`...Screen.kt`) and their logic (`...ViewModel.kt`) |
| `ui/RaadApp.kt` | The root: theme, bottom navigation bar, list of screens (navigation) |
| `ui/theme/` | Colors, typography and the light/dark theme |
| `res/values`, `values-fr`, `values-ar` | The texts in English, French and Arabic |

### The Kotlin ideas you will meet, with your own code

**`data class`.** A class made to hold data. Retrofit and Gson turn JSON into these objects automatically. Examples: `CartLine`, `Review`, `CreateReviewRequest`.

**`object`.** A class with a single instance for the whole app. `Session`, `Cart`, `Api` and `AppSettings` are objects, so every screen shares the same login and the same cart.

**`suspend fun` and coroutines.** A network call takes time. `suspend` marks a function that can wait without freezing the screen, and it must run inside a coroutine, for example `viewModelScope.launch { ... }`. Every function of `ApiService` is `suspend`.

**Retrofit.** You write an interface, and Retrofit builds the HTTP calls:

```kotlin
@POST("api/orders")
suspend fun createOrder(@Body body: CreateOrderRequest): Order
```

The annotation gives the method and path, `@Body` is the JSON sent, and the return type is the JSON received. The interceptor in `Api` adds the token header to each call.

**ViewModel and StateFlow.** A ViewModel keeps the data of a screen alive when the screen redraws or the phone rotates. It exposes a `StateFlow` (an observable value). The screen only **displays** the state, and the ViewModel **calls the API and updates** the state. Example: `OrderViewModel` and `OrderScreen`.

**Compose.** The UI is written as functions marked `@Composable`. When the state they read changes, they redraw by themselves.

- `remember { mutableStateOf(...) }` keeps a local value, like the text of the comment box.
- `vm.state.collectAsState()` turns a ViewModel `StateFlow` into a value the screen reads.
- `LaunchedEffect` runs a block when the screen appears, which is how the 5-second refresh loop works.
- `Cart` uses `mutableStateOf` and `mutableStateListOf`, so adding a dish updates every screen that shows the cart.

**Navigation.** `NavHost` in `RaadApp.kt` lists the screens by route name (`"login"`, `"home"`, `"orders"`, `"profile"`, ...). The bottom bar is shown only on the main screens, and its tabs depend on the role: three for a client, two for a driver.

**Three languages and dark mode.** Texts are never written inside the screens: they use `stringResource(R.string.xxx)`, which picks `values/` (English), `values-fr/` or `values-ar/`. Arabic switches the layout right to left. The theme comes from `ui/theme/Theme.kt`, and the choice (phone setting, light or dark) is kept in `AppSettings`.

### Follow one action through the code: “the client taps Pay”

1. `CheckoutScreen.kt`: the Pay button calls `vm.submit(...)`.
2. `CheckoutViewModel.kt`: starts a coroutine, shows a spinner, calls `Api.service.createOrder(...)`.
3. `ApiService.kt`: Retrofit sends `POST /api/orders` with the token.
4. `backend/src/routes/orders.js`: builds the order, calls the payment service, answers 201, or 402 with a reason.
5. Back in `CheckoutViewModel.kt`: success → opens the tracking screen; error → maps the reason to an error message (`INVALID_CARD`, `DECLINED`, `SERVICE_DOWN`...).
6. `OrderScreen.kt`: shows the status and refreshes every 5 seconds.

The same pattern repeats for every feature: **Screen → ViewModel → ApiService → API route → database**.

---

## 6. A guided tour of the web code

- `web/index.html`: the login page. After login, `saveSession()` stores the token, then the page opens the restaurant or admin dashboard depending on the role.
- `web/js/api.js`: shared by all pages. `api(method, path, body)` calls the API with the token, and logs out automatically on a 401. It is the web version of `ApiService.kt` + `Session.kt`.
- `web/js/i18n.js`: the French, English and Arabic texts of the pages.
- `web/js/restaurant.js` (with `restaurant.html`): orders with their action buttons (Accept, Reject, Mark ready), the menu (add, edit, delete dishes, photo field), the open/closed button.
- `web/js/admin.js` (with `admin.html`): statistics, restaurants (create one with its owner account), users (enable or disable), payments.

The web pages build their HTML from the API answers and redraw. Texts coming from the API are escaped (`esc()`) so a name containing `<b>` cannot break the page.

---

## 7. Honest limits (say them before the jury does)

- **The payment is simulated.** The payment service imitates a gateway; no real money moves. A real project would plug in Stripe or a Tunisian provider behind the same two calls (`/charge`, `/refund`).
- **Polling, not push.** Updates arrive within 5 to 10 seconds. Websockets or push notifications would be instant.
- **Restaurant and dish names are not translated**: they are data in the database. Only the app texts change language.
- **No live map or GPS** for the driver, and no delivery fee calculation.
- **No automated tests**: the project was tested by hand along the full order flow.
- **The payment service stores its data in a JSON file**, which is fine for a demonstration but not for production.

---

## 8. Likely jury questions

**Why is the payment a separate service?**
Because card handling must be isolated from the rest of the application. Only that service sees the card; the API keeps only a reference and a token. It also makes it replaceable by a real provider without touching the apps.

**Why does the client pay only 50 % first?**
It is the business rule RG01: a deposit protects the restaurant and the driver against fake orders, and the balance is paid at delivery, in cash or online.

**What if the balance charge fails at delivery?**
The order stays `picked_up`, the API answers 402, and the driver can confirm that he collected the balance in cash. The card ending in 0341 demonstrates it.

**How do you avoid charging a client twice?**
With an idempotency key per payment (`order-<id>-deposit`, `order-<id>-balance`). The payment service returns the first result when it sees the same key again.

**How is the application secured?**
Passwords hashed with bcrypt, a signed JWT that expires after 7 days, a role check on every route, prices read from the database, no card number stored, and a driver or restaurant can only act on their own orders.

**What if two drivers take the same order at the same moment?**
The `take` route does one atomic database update that matches only an order that is still `ready` and without a driver. One driver wins, the other gets a 409.

**Why can the phone not just send the price?**
Because a client could change it. The API reads every price from the database when the order is created.

**How does the restaurant see a new order?**
The dashboard asks the API for its orders every 10 seconds; the client’s phone asks every 5 seconds. It is polling.

**How do the web and the mobile app share the same data?**
They both call the same API, which is the only part that reads and writes the database.

**How does the app handle three languages?**
Android resource folders (`values`, `values-fr`, `values-ar`) on the phone, and a translation file (`i18n.js`) on the web. Arabic displays right to left.

**Which architecture pattern did you use on the phone?**
Screens (Compose) display a state, ViewModels hold the state and call the API, and the data layer (Retrofit) talks to the server. This separation is MVVM.

**What would you add with more time?**
Real payment provider, push notifications or websockets, driver GPS and map, delivery fees, promo codes, automated tests, and translated restaurant data.

**How did you split the work in the project?**
Use your own answer here: the backlog (`docs/backlog.md`) lists the 34 user stories and the steps in which they were built.
