# Demo script

A 7 to 8 minute live demo that shows every part of the project in one story: **one order travels from the client’s phone, through the restaurant dashboard, to the driver, with a real payment flow.** Practise it twice before Monday.

## Before the jury arrives (10 minutes)

Do this in order, then do one complete test order.

1. **Terminal 1, API:** `cd backend` then `npm run dev`. Wait for `API running on port 5000`.
2. **Terminal 2, payment service:** `cd payment-service` then `npm run dev`. Wait for `Payment service running on port 5001`. Without it, ordering fails with “payment service not available”.
3. **Fresh data:** in `backend`, run `npm run seed` once. It resets orders and ratings, so the demo starts clean. Do it **before** the test order, not after.
4. **Phone:** plug in the USB cable, then run `adb reverse tcp:5000 tcp:5000` (see `guide-demarrage.md`). Repeat it every time the phone is unplugged.
5. **Browser:** open `http://localhost:5000` in two windows or two profiles: one logged in as the restaurant, one as the admin.
6. **Phone state:** logged out, language set to English, light theme.
7. Check `http://localhost:5000/api/health` and `http://localhost:5001/health` both answer `ok`.
8. Close notifications on the phone and put it in do-not-disturb.

Accounts (password for all: `raad123`):

| Role | E-mail | Where |
|---|---|---|
| Client | client@raad.tn | Phone |
| Driver | driver@raad.tn | Phone |
| Restaurant | dar.ennour@raad.tn | Browser |
| Admin | admin@raad.tn | Browser |

Cards: `4242 4242 4242 4242` (accepted), `4000 0000 0000 0002` (refused), `4000 0000 0000 0341` (deposit accepted, balance refused at delivery). Expiry `12/30`, CVC `123`.

## The story

| Time | Screen | What you do | What you say |
|---|---|---|---|
| 0:00 | Slide or `how-it-works.md` diagram | Show the 5 parts | “Ra’ad has a phone app for clients and drivers, web dashboards for restaurants and the admin, one API, one payment service and a cloud database. Everything goes through the API.” |
| 0:45 | Phone | Log in as **client**. Show the restaurants with photos, rating and the search | “The client sees restaurants with real photos and average ratings.” |
| 1:15 | Phone | Open Dar Ennour, add 2 dishes, open the cart | “The cart lives on the phone. The total is split: 50 % deposit now, 50 % at delivery.” |
| 1:45 | Phone | Order, enter an address, choose **balance: online**, pay with `4000 0000 0000 0002` | “First a refused card: the payment service says insufficient funds and the order stays unpaid. The restaurant never sees it.” |
| 2:30 | Phone | Pay again with `4242 4242 4242 4242` | “Now it works. The API called the payment service, which charged the deposit and returned a token for the second half. The app never keeps the card.” |
| 3:00 | Browser (restaurant) | The order appears. Click **Accept**, then **Mark ready** | “The restaurant dashboard shows the paid order within seconds. Each action updates the status that the client sees.” |
| 3:30 | Phone (client) | Show the status moving | “The phone refreshes itself every 5 seconds.” |
| 3:45 | Phone | Log out, log in as **driver**. Open the available order, **Accept**, **Picked up**, **Delivered** | “Only one driver can take an order, even if two tap at the same time. At delivery the balance is charged online using the saved token.” |
| 4:45 | Phone | Log in as **client** again, open the order: status **Delivered**, both payments shown | “Both halves are paid. The client can now rate.” |
| 5:15 | Phone | Rate the restaurant 4 stars with a comment, then change it to 5 | “Ratings and comments can be edited. The restaurant now shows its average and the comment.” |
| 5:45 | Browser (admin) | Statistics, payments, users | “The admin sees revenue, the order statuses, every payment, and can disable an account.” |
| 6:30 | Phone | Profile: switch to **Arabic**, then **dark mode** | “Three languages including Arabic right to left, and a dark theme.” |
| 7:00 | Slide or `how-it-works.md` | Limits and next steps | “The payment is simulated; with more time: a real provider, push notifications and a driver map.” |

## Backup moves (use one only if the jury asks)

- **Show a failed balance:** place a new order with balance **online** and the card `4000 0000 0000 0341`. After the driver taps **Picked up** and **Delivered**, the online charge is refused and the app offers **cash collection**. “The deposit was accepted, the balance was refused, and the driver can collect cash.”
- **Show a refund:** place an order, then cancel it while it is still **pending**. “The API asks the payment service to refund the deposit.”
- **Show the code:** `backend/src/routes/orders.js` (the order flow), `payment-service/server.js` (the card checks), `mobile/.../data/ApiService.kt` (how the phone calls the API).

## If something goes wrong

| Problem | Fix |
|---|---|
| “Payment service not available” | Terminal 2 is not running. Start it (`npm run dev` in `payment-service`). |
| The app cannot load restaurants | Run `adb reverse tcp:5000 tcp:5000` again and check that the API tab is still open. |
| The status does not change | Wait up to 5 seconds on the phone or 10 seconds in the restaurant dashboard. |
| The database does not answer | Check the internet connection; the database is in the cloud (MongoDB Atlas). |
| The phone crashes or freezes | Use the Android Studio emulator, and in `ApiService.kt` use the address `http://10.0.2.2:5000/`. Prepare this option in advance. |

Keep a **screen recording of one complete run** on your laptop as a last resort. If the network fails during the presentation, you can still show it.
