package com.raad.app.data

import com.google.gson.annotations.SerializedName

// An order in the client's history
data class HistoryOrder(
    @SerializedName("_id") val id: String,
    val status: String,
    val total: Double,
    val createdAt: String?,
    val restaurantId: Contact?
)

// Ratings
data class Review(val targetType: String, val rating: Int)
data class CreateReviewRequest(val orderId: String, val targetType: String, val rating: Int)
