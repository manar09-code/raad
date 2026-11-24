package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raad.app.data.Api
import com.raad.app.data.CreateReviewRequest
import com.raad.app.data.OrderDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class OrderViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoadState<OrderDetail>())
    val state: StateFlow<LoadState<OrderDetail>> = _state

    private val _cancelFailed = MutableStateFlow(false)
    val cancelFailed: StateFlow<Boolean> = _cancelFailed

    // Ratings already given for this order: "restaurant", "driver" or "app" -> stars
    private val _reviews = MutableStateFlow<Map<String, Int>>(emptyMap())
    val reviews: StateFlow<Map<String, Int>> = _reviews

    // The comment already saved for the restaurant (empty when there is none), used to pre-fill the comment box
    private val _savedComment = MutableStateFlow("")
    val savedComment: StateFlow<String> = _savedComment

    private val _rateFailed = MutableStateFlow(false)
    val rateFailed: StateFlow<Boolean> = _rateFailed

    // Called every 5 seconds by the screen. A failed refresh keeps the last order shown.
    fun load(orderId: String) {
        viewModelScope.launch {
            try {
                _state.value = LoadState(loading = false, data = Api.service.order(orderId))
            } catch (e: HttpException) {
                val old = _state.value
                _state.value = old.copy(loading = false, error = old.data == null, unauthorized = e.code() == 401)
            } catch (e: Exception) {
                val old = _state.value
                _state.value = old.copy(loading = false, error = old.data == null)
            }
        }
    }

    fun cancel(orderId: String) {
        viewModelScope.launch {
            try {
                Api.service.cancelOrder(orderId)
                _cancelFailed.value = false
            } catch (e: Exception) {
                _cancelFailed.value = true
            }
            load(orderId)
        }
    }

    fun loadReviews(orderId: String) {
        viewModelScope.launch {
            try {
                val given = Api.service.orderReviews(orderId)
                _reviews.value = given.associate { it.targetType to it.rating }
                _savedComment.value = given.firstOrNull { it.targetType == "restaurant" }?.comment.orEmpty()
            } catch (e: Exception) {
                // the next refresh tries again
            }
        }
    }

    // Sends (or updates) a rating. The server replaces the previous stars and comment of the same target,
    // so this can be called as many times as the client wants. The comment is optional: an empty one is not sent.
    fun rate(orderId: String, targetType: String, rating: Int, comment: String = "") {
        viewModelScope.launch {
            try {
                Api.service.createReview(CreateReviewRequest(orderId, targetType, rating, comment.trim().ifEmpty { null }))
                _rateFailed.value = false
            } catch (e: HttpException) {
                // A rating can be changed at any time, so any HTTP error here is a real failure
                _rateFailed.value = true
            } catch (e: Exception) {
                _rateFailed.value = true
            }
            loadReviews(orderId)
        }
    }
}
