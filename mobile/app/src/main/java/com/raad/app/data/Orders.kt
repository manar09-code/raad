package com.raad.app.data

import com.google.gson.annotations.SerializedName

// What the app sends to place an order and pay the deposit
data class Card(val number: String, val expMonth: Int, val expYear: Int, val cvc: String)
data class CreateOrderItem(val menuItemId: String, val quantity: Int)
data class CreateOrderRequest(
    val restaurantId: String,
    val items: List<CreateOrderItem>,
    val deliveryAddress: String,
    val balanceMethod: String,
    val card: Card,
    val note: String?
)
data class PayRequest(val card: Card)

// What the API returns
data class OrderLine(val name: String, val price: Double, val quantity: Int)
data class Order(
    @SerializedName("_id") val id: String,
    val status: String,
    val total: Double,
    val depositAmount: Double,
    val balanceAmount: Double,
    val balanceMethod: String,
    val deliveryAddress: String,
    val note: String?,
    val items: List<OrderLine>?
)
data class PaymentInfo(val type: String, val method: String, val amount: Double, val status: String)

// One order with its payments, and the contacts used by the call buttons
data class OrderDetail(
    val order: Order,
    val payments: List<PaymentInfo>?,
    val restaurant: Contact?,
    val driver: Contact?
)
