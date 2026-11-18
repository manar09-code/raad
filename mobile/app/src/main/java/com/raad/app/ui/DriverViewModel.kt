package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raad.app.data.Api
import com.raad.app.data.AvailableOrder
import com.raad.app.data.DeliverRequest
import com.raad.app.data.Delivery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

enum class DriverMessage { TAKEN, FAILED, NETWORK }

data class DriverState(
    val loaded: Boolean = false,
    val available: List<AvailableOrder> = emptyList(),
    val deliveries: List<Delivery> = emptyList(),
    val unauthorized: Boolean = false,
    val message: DriverMessage? = null,
    val busyId: String? = null,
    // Set when the client's card was refused for the balance: the driver can collect cash instead
    val onlineFailedFor: Delivery? = null
)

class DriverViewModel : ViewModel() {
    private val _state = MutableStateFlow(DriverState())
    val state: StateFlow<DriverState> = _state

    // Called every 5 seconds by the screen
    fun refresh() {
        viewModelScope.launch {
            try {
                val available = Api.service.availableOrders()
                val deliveries = Api.service.deliveries()
                _state.update {
                    it.copy(
                        loaded = true,
                        available = available,
                        deliveries = deliveries,
                        message = if (it.message == DriverMessage.NETWORK) null else it.message
                    )
                }
            } catch (e: HttpException) {
                _state.update { it.copy(loaded = true, unauthorized = e.code() == 401) }
            } catch (e: Exception) {
                _state.update { it.copy(loaded = true, message = DriverMessage.NETWORK) }
            }
        }
    }

    fun take(orderId: String) = act(orderId) { Api.service.takeOrder(orderId) }

    fun pickup(orderId: String) = act(orderId) { Api.service.pickupOrder(orderId) }

    // Confirms the delivery. For an online balance the API charges the client's card;
    // if that is refused (402), the driver is offered to collect the balance in cash.
    fun deliver(delivery: Delivery, collectCash: Boolean = false) {
        viewModelScope.launch {
            _state.update { it.copy(busyId = delivery.id, message = null, onlineFailedFor = null) }
            try {
                Api.service.deliverOrder(delivery.id, DeliverRequest(collectCash))
            } catch (e: HttpException) {
                if (e.code() == 402) _state.update { it.copy(onlineFailedFor = delivery) }
                else _state.update { it.copy(message = DriverMessage.FAILED) }
            } catch (e: Exception) {
                _state.update { it.copy(message = DriverMessage.NETWORK) }
            }
            _state.update { it.copy(busyId = null) }
            refresh()
        }
    }

    fun dismissOnlineFailed() {
        _state.update { it.copy(onlineFailedFor = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun act(orderId: String, call: suspend () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(busyId = orderId, message = null) }
            try {
                call()
            } catch (e: HttpException) {
                val message = if (e.code() == 409) DriverMessage.TAKEN else DriverMessage.FAILED
                _state.update { it.copy(message = message) }
            } catch (e: Exception) {
                _state.update { it.copy(message = DriverMessage.NETWORK) }
            }
            _state.update { it.copy(busyId = null) }
            refresh()
        }
    }
}
