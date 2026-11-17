package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raad.app.data.Api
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
}
