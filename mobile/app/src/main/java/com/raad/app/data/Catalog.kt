// Data classes for the restaurants and their menu (routes GET /api/restaurants and /api/restaurants/{id}).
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
    val isOpen: Boolean,
    // Average of the clients' ratings (null when nobody rated yet) and how many ratings there are
    val rating: Double?,
    val ratingCount: Int
)

// A dish of a menu. imageUrl is a path like /images/dishes/tajine.jpg served by the API.
data class MenuItem(
    @SerializedName("_id") val id: String,
    val name: String,
    val description: String?,
    val price: Double,
    val category: String?,
    val imageUrl: String?,
    val available: Boolean
)

// Answer of GET /api/restaurants/{id}: the restaurant and its available dishes
data class RestaurantDetail(val restaurant: Restaurant, val menu: List<MenuItem>)
