// Logic of the driver screen: the available orders, the driver's own deliveries and the three actions
// (take, pick up, deliver). Routes: GET /api/orders/available and /deliveries, PATCH /api/orders/{id}/take, /pickup, /deliver.
// A ViewModel keeps the data of a screen alive while the screen redraws or the phone rotates.
// The screen only DISPLAYS the state; the ViewModel calls the API and UPDATES the state.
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

// Messages the screen can show: another driver took the order first, the action failed, or no network
enum class DriverMessage { TAKEN, FAILED, NETWORK }

// Everything the driver screen displays
data class DriverState(
    val loaded: Boolean = false,
    val available: List<AvailableOrder> = emptyList(),
    val deliveries: List<Delivery> = emptyList(),
    val unauthorized: Boolean = false,
    val message: DriverMessage? = null,
    // Id of the order an action is running on (its button is disabled meanwhile)
    val busyId: String? = null,
    // Set when the client's card was refused for the balance: the driver can collect cash instead
    val onlineFailedFor: Delivery? = null
)

class DriverViewModel : ViewModel() {
    private val _state = MutableStateFlow(DriverState())
    val state: StateFlow<DriverState> = _state

    // Called every 5 seconds by the screen
    // Reloads both lists. The screen calls it every 5 seconds (simple "polling"): this is how a ready order appears without any push notification.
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

    // Accept a delivery. The API gives it to the first driver only; the others get 409.
    fun take(orderId: String) = act(orderId) { Api.service.takeOrder(orderId) }

    // "I picked up the order" at the restaurant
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

    // The driver closes the "card refused" dialog
    fun dismissOnlineFailed() {
        _state.update { it.copy(onlineFailedFor = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    // Runs one driver action, shows 'taken by another driver' on a 409, then reloads the lists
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
