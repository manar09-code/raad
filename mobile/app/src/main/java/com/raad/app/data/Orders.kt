// Data classes for placing an order and reading it back (routes under /api/orders).
// The card is sent to the API only to pay the deposit. The API forwards it to the payment service
// and never stores it.
package com.raad.app.data

import com.google.gson.annotations.SerializedName

// What the app sends to place an order and pay the deposit
// Card typed by the client at checkout
data class Card(val number: String, val expMonth: Int, val expYear: Int, val cvc: String)
// Only the dish id and the quantity are sent: the API reads the real price from the database
data class CreateOrderItem(val menuItemId: String, val quantity: Int)
// Body of POST /api/orders: places the order and pays the 50 % deposit in one step
data class CreateOrderRequest(
    val restaurantId: String,
    val items: List<CreateOrderItem>,
    val deliveryAddress: String,
    // "cash" (paid to the driver) or "online" (charged by card at delivery)
    val balanceMethod: String,
    val card: Card,
    val note: String?
)
// Body of POST /api/orders/{id}/pay: pay again an order whose first payment failed
data class PayRequest(val card: Card)

// What the API returns
// One dish of an order, with the name and price it had at purchase time
data class OrderLine(val name: String, val price: Double, val quantity: Int)
// An order as returned by the API. @SerializedName maps the JSON field "_id" to "id".
data class Order(
    @SerializedName("_id") val id: String,
    // awaiting_payment, pending, accepted, ready, picked_up, delivered, rejected or cancelled
    val status: String,
    val total: Double,
    val depositAmount: Double,
    val balanceAmount: Double,
    val balanceMethod: String,
    val deliveryAddress: String,
    val note: String?,
    val items: List<OrderLine>?
)
// One payment of an order: type (deposit or balance), method (card or cash), amount and status
data class PaymentInfo(val type: String, val method: String, val amount: Double, val status: String)

// One order with its payments, and the contacts used by the call buttons
// Answer of GET /api/orders/{id}: the order and everything shown on the tracking screen
data class OrderDetail(
    val order: Order,
    val payments: List<PaymentInfo>?,
    val restaurant: Contact?,
    val driver: Contact?
)
