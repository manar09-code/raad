package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raad.app.data.Api
import com.raad.app.data.AuthResponse
import com.raad.app.data.LoginRequest
import com.raad.app.data.RegisterRequest
import com.raad.app.data.Session
import com.raad.app.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class AuthError { WRONG_CREDENTIALS, EMAIL_USED, INVALID, NETWORK, WRONG_APP, OTHER }

data class AuthState(val loading: Boolean = false, val error: AuthError? = null)

// Holds the state of the login and register screens and calls the API
class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun clearError() {
        _state.value = AuthState()
    }

    fun login(email: String, password: String, onSuccess: (User) -> Unit) {
        submit({ Api.service.login(LoginRequest(email.trim(), password)) }, onSuccess)
    }

    fun register(name: String, email: String, password: String, phone: String, role: String, onSuccess: (User) -> Unit) {
        val body = RegisterRequest(name.trim(), email.trim(), password, phone.trim().ifEmpty { null }, role)
        submit({ Api.service.register(body) }, onSuccess)
    }

    private fun submit(call: suspend () -> AuthResponse, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _state.value = AuthState(loading = true)
            try {
                val response = call()
                // Restaurants and admins use the web app, not the mobile app
                if (response.user.role != "client" && response.user.role != "driver") {
                    _state.value = AuthState(error = AuthError.WRONG_APP)
                    return@launch
                }
                Session.token = response.token
                Session.user = response.user
                _state.value = AuthState()
                onSuccess(response.user)
            } catch (e: HttpException) {
                val error = when (e.code()) {
                    401 -> AuthError.WRONG_CREDENTIALS
                    409 -> AuthError.EMAIL_USED
                    400 -> AuthError.INVALID
                    else -> AuthError.OTHER
                }
                _state.value = AuthState(error = error)
            } catch (e: IOException) {
                _state.value = AuthState(error = AuthError.NETWORK)
            } catch (e: Exception) {
                _state.value = AuthState(error = AuthError.OTHER)
            }
        }
    }
}
