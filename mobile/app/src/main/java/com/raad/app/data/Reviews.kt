// Data classes for the order history and the ratings (routes /api/orders/mine and /api/reviews).
package com.raad.app.data

import com.google.gson.annotations.SerializedName

// An order in the client's history
// One line of the "My orders" list
data class HistoryOrder(
    @SerializedName("_id") val id: String,
    val status: String,
    val total: Double,
    val createdAt: String?,
    val restaurantId: Contact?
)

// Ratings
// The comment is only filled for the restaurant rating (null otherwise)
// A rating the client already gave for an order (the stars, and the comment for the restaurant)
data class Review(val targetType: String, val rating: Int, val comment: String? = null)
// The comment is optional (null is not sent)
data class CreateReviewRequest(val orderId: String, val targetType: String, val rating: Int, val comment: String?)

// One rating of a restaurant, as shown in its reviews list (author is the first name only)
data class RestaurantReview(val rating: Int, val comment: String?, val author: String?, val createdAt: String?)

// The average, the number of ratings and the latest reviews of a restaurant
data class ReviewsResponse(val average: Double?, val count: Int, val reviews: List<RestaurantReview>)
