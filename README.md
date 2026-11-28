# Ra’ad

**Ra’ad** (« thunder » in Arabic) is a food delivery platform for Tunisian restaurants. Clients order from their phone, restaurants prepare the orders on a web dashboard, drivers deliver them with a second mobile app, and an admin supervises everything. Academic project.

## What it does

| Who | Where | Main features |
|---|---|---|
| **Client** | Android app | Browse restaurants with photos and ratings, search, favorites, cart, pay a 50 % deposit by card, choose cash or online for the balance, follow the order live, cancel with refund, rate the restaurant, the driver and the app (with a comment) |
| **Driver** | Android app | See ready orders, take a delivery (only one driver can win), mark it picked up and delivered, collect the balance in cash or online |
| **Restaurant** | Web dashboard | Accept, reject and prepare orders, manage the menu and photos, open or close the restaurant |
| **Admin** | Web dashboard | Statistics, create restaurants, enable or disable users, see every payment |

Also: three languages (French, English, Arabic with right-to-left layout), light and dark themes, and a simulated payment gateway.

## Architecture

```
   Android app (client / driver)        Browser (restaurant / admin)
   Kotlin, Jetpack Compose              HTML, CSS, JavaScript
              │                                   │
              └─────────────┬─────────────────────┘
                            ▼
                  REST API  (Node.js + Express)  :5000
                    │                      │
                    ▼                      ▼
           MongoDB Atlas           Payment service  :5001
                                   (simulated gateway)
```

The API is the only part that reads the database and the only one that calls the payment service. Read [docs/how-it-works.md](docs/how-it-works.md) for a full explanation.

## Tech stack

| Part | Technologies |
|---|---|
| Mobile | Kotlin, Jetpack Compose, Material 3, Retrofit, ViewModel + StateFlow, Navigation Compose |
| API | Node.js, Express, Mongoose, JWT, bcrypt |
| Payment service | Node.js, Express (card checks with the Luhn algorithm, idempotency keys, tokens, refunds) |
| Web | HTML, CSS, JavaScript (no framework) |
| Database | MongoDB Atlas |

## Quick start

You need Node.js, a free MongoDB Atlas cluster, Android Studio and an Android phone (or an emulator). The full guide is in [docs/guide-demarrage.md](docs/guide-demarrage.md).

```powershell
# 1. API (create backend/.env first, see the guide)
cd backend
npm install
npm run seed      # creates the demo data (resets the database)
npm run dev       # http://localhost:5000

# 2. Payment service, in a second terminal
cd payment-service
npm install
npm run dev       # http://localhost:5001

# 3. Web apps: open http://localhost:5000 (served by the API)

# 4. Phone: open the mobile folder in Android Studio, plug the phone, then
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:5000 tcp:5000
```

## Demo accounts

Password for all accounts: `raad123`

| Role | E-mail | Uses |
|---|---|---|
| Client | client@raad.tn | Mobile app |
| Driver | driver@raad.tn | Mobile app |
| Restaurant | dar.ennour@raad.tn | Web dashboard |
| Admin | admin@raad.tn | Web dashboard |

Test cards (expiry `12/30`, CVC `123`): `4242 4242 4242 4242` is accepted, `4000 0000 0000 0002` is refused, `4000 0000 0000 0341` is accepted for the deposit and refused for the balance at delivery.

## Repository structure

| Folder | Content |
|---|---|
| `backend/` | REST API: routes, models, security middleware, demo data (`seed.js`) |
| `payment-service/` | Payment microservice (simulated gateway) |
| `web/` | Restaurant and admin dashboards, dish and restaurant photos in `images/` |
| `mobile/` | Android app (clients and drivers) |
| `docs/` | Documentation |

## Documentation

| Document | Content |
|---|---|
| [docs/how-it-works.md](docs/how-it-works.md) | How the five parts connect, one order step by step, the payment flow, a guided tour of the Kotlin code, likely jury questions |
| [docs/demo-script.md](docs/demo-script.md) | The live demo, minute by minute |
| [docs/api.md](docs/api.md) | REST API and payment service reference |
| [docs/architecture.md](docs/architecture.md) | Architecture, data model and diagrams |
| [docs/besoins.md](docs/besoins.md) | Requirements and business rules |
| [docs/backlog.md](docs/backlog.md) | Product backlog: 34 user stories |
| [docs/guide-demarrage.md](docs/guide-demarrage.md) | Installation and first launch |
| [docs/presentation.md](docs/presentation.md) | Content of the 14 presentation slides |
| [docs/Raad_delivery_app.pdf](docs/Raad_delivery_app.pdf) | The final presentation (PDF) |

The code is commented throughout, so each file explains what it does and how it connects to the others.

## Known limits

The payment is simulated (no real money), orders refresh by polling every few seconds instead of push notifications, and restaurant and dish names are not translated. See the limits section of [docs/how-it-works.md](docs/how-it-works.md).
