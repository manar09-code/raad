// Data classes of the driver screens (routes /api/orders/available and /api/orders/deliveries).
package com.raad.app.data

import com.google.gson.annotations.SerializedName

// Name and phone of a restaurant or a client, as the API sends them
// Name and phone of the other party, used by the "Call" buttons
data class Contact(val name: String?, val phone: String?, val city: String?)

// A ready order that no driver has taken yet (the client is not shown to the driver yet)
// A ready order that no driver has taken yet (the client's details are hidden until a driver takes it)
data class AvailableOrder(
    @SerializedName("_id") val id: String,
    val status: String,
    val total: Double,
    val balanceAmount: Double,
    val balanceMethod: String,
    val deliveryAddress: String,
    val note: String?,
    val items: List<OrderLine>?,
    val restaurantId: Contact?
)

// An order assigned to the logged-in driver
// An order assigned to the logged-in driver: now the client's name and phone are included
data class Delivery(
    @SerializedName("_id") val id: String,
    val status: String,
    val total: Double,
    val balanceAmount: Double,
    val balanceMethod: String,
    val deliveryAddress: String,
    val note: String?,
    val items: List<OrderLine>?,
    val restaurantId: Contact?,
    val clientId: Contact?
)

// Body of PATCH /api/orders/{id}/deliver. true = the driver collected the balance in cash.
data class DeliverRequest(val collectCash: Boolean)
