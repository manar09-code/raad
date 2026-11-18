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
                _reviews.value = Api.service.orderReviews(orderId).associate { it.targetType to it.rating }
            } catch (e: Exception) {
                // the next refresh tries again
            }
        }
    }

    fun rate(orderId: String, targetType: String, rating: Int) {
        viewModelScope.launch {
            try {
                Api.service.createReview(CreateReviewRequest(orderId, targetType, rating))
                _rateFailed.value = false
            } catch (e: HttpException) {
                // 409 means it was already rated: not an error for the client
                _rateFailed.value = e.code() != 409
            } catch (e: Exception) {
                _rateFailed.value = true
            }
            loadReviews(orderId)
        }
    }
}
