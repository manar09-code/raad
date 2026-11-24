package com.raad.app.data

import com.google.gson.annotations.SerializedName

// The API names the identifier "_id", so it is mapped to "id" here
data class Restaurant(
    @SerializedName("_id") val id: String,
    val name: String,
    val cuisine: String?,
    val city: String?,
    val phone: String?,
    val imageUrl: String?,
    val isOpen: Boolean
)

data class MenuItem(
    @SerializedName("_id") val id: String,
    val name: String,
    val description: String?,
    val price: Double,
    val category: String?,
    val imageUrl: String?,
    val available: Boolean
)

data class RestaurantDetail(val restaurant: Restaurant, val menu: List<MenuItem>)
