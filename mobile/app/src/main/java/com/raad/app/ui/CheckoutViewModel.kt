package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.raad.app.data.Api
import com.raad.app.data.Card
import com.raad.app.data.Cart
import com.raad.app.data.CreateOrderItem
import com.raad.app.data.CreateOrderRequest
import com.raad.app.data.PayRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class CheckoutError {
    INVALID_CARD, INVALID_CVC, EXPIRED_CARD, DECLINED, SERVICE_DOWN, CLOSED, NETWORK, UNAUTHORIZED, OTHER
}

data class CheckoutState(val loading: Boolean = false, val error: CheckoutError? = null)

// The error body the API sends when a payment fails
private data class ApiError(val message: String?, val reason: String?, val orderId: String?)

class CheckoutViewModel : ViewModel() {
    private val _state = MutableStateFlow(CheckoutState())
    val state: StateFlow<CheckoutState> = _state

    // After a refused payment the order already exists: the next attempt pays it instead of creating another one
    private var unpaidOrderId: String? = null

    fun submit(address: String, balanceMethod: String, note: String, card: Card, onSuccess: (String) -> Unit) {
        val restaurantId = Cart.restaurantId ?: return
        viewModelScope.launch {
            _state.value = CheckoutState(loading = true)
            try {
                val existing = unpaidOrderId
                val order = if (existing != null) {
                    Api.service.payOrder(existing, PayRequest(card))
                } else {
                    val items = Cart.lines.map { CreateOrderItem(it.itemId, it.quantity) }
                    Api.service.createOrder(
                        CreateOrderRequest(restaurantId, items, address, balanceMethod, card, note.ifBlank { null })
                    )
                }
                Cart.clear()
                _state.value = CheckoutState()
                onSuccess(order.id)
            } catch (e: HttpException) {
                val body = try { e.response()?.errorBody()?.string() } catch (ex: Exception) { null }
                val apiError = try { Gson().fromJson(body, ApiError::class.java) } catch (ex: Exception) { null }
                apiError?.orderId?.let { unpaidOrderId = it }
                val error = when {
                    e.code() == 401 -> CheckoutError.UNAUTHORIZED
                    e.code() == 402 -> when (apiError?.reason) {
                        "invalid_card" -> CheckoutError.INVALID_CARD
                        "invalid_cvc" -> CheckoutError.INVALID_CVC
                        "expired_card" -> CheckoutError.EXPIRED_CARD
                        "payment_service_unavailable" -> CheckoutError.SERVICE_DOWN
                        else -> CheckoutError.DECLINED
                    }
                    e.code() == 400 && apiError?.message?.contains("closed", ignoreCase = true) == true -> CheckoutError.CLOSED
                    else -> CheckoutError.OTHER
                }
                _state.value = CheckoutState(error = error)
            } catch (e: IOException) {
                _state.value = CheckoutState(error = CheckoutError.NETWORK)
            } catch (e: Exception) {
                _state.value = CheckoutState(error = CheckoutError.OTHER)
            }
        }
    }
}
