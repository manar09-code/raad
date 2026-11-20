package com.raad.app.data

import com.google.gson.annotations.SerializedName

// Name and phone of a restaurant or a client, as the API sends them
data class Contact(val name: String?, val phone: String?, val city: String?)

// A ready order that no driver has taken yet (the client is not shown to the driver yet)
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

data class DeliverRequest(val collectCash: Boolean)
