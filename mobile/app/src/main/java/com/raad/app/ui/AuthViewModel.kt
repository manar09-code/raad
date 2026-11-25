// Logic of the login and register screens: sends the credentials to the API and keeps the result.
// A ViewModel keeps the data of a screen alive while the screen redraws or the phone rotates.
// The screen only DISPLAYS the state; the ViewModel calls the API and UPDATES the state.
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

// The possible failures. The screen turns each one into a message in the user's language (see Common.kt).
enum class AuthError { WRONG_CREDENTIALS, EMAIL_USED, INVALID, NETWORK, WRONG_APP, OTHER }

// What the screen shows: a loading spinner, or an error message, or nothing
data class AuthState(val loading: Boolean = false, val error: AuthError? = null)

// Holds the state of the login and register screens and calls the API
class AuthViewModel : ViewModel() {
    // _state can be changed only here; state is the read-only copy the screen observes (a StateFlow redraws the screen when its value changes)
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    // Hides the error message when the user starts typing again
    fun clearError() {
        _state.value = AuthState()
    }

    // Calls POST /api/auth/login. onSuccess is run by the screen to open the home screen.
    fun login(email: String, password: String, onSuccess: (User) -> Unit) {
        submit({ Api.service.login(LoginRequest(email.trim(), password)) }, onSuccess)
    }

    // Calls POST /api/auth/register. An empty phone is sent as null.
    fun register(name: String, email: String, password: String, phone: String, role: String, onSuccess: (User) -> Unit) {
        val body = RegisterRequest(name.trim(), email.trim(), password, phone.trim().ifEmpty { null }, role)
        submit({ Api.service.register(body) }, onSuccess)
    }

    // Shared by login and register: runs the API call, saves the session, or maps the error
    private fun submit(call: suspend () -> AuthResponse, onSuccess: (User) -> Unit) {
        // launch starts a coroutine: the network call runs in the background without freezing the screen
        viewModelScope.launch {
            _state.value = AuthState(loading = true)
            try {
                val response = call()
                // The API accepts every role, but this app is only for clients and drivers
                // Restaurants and admins use the web app, not the mobile app
                if (response.user.role != "client" && response.user.role != "driver") {
                    _state.value = AuthState(error = AuthError.WRONG_APP)
                    return@launch
                }
                // Saved on the phone: the user stays logged in, and Api.kt sends the token with every request
                Session.token = response.token
                Session.user = response.user
                _state.value = AuthState()
                onSuccess(response.user)
            } catch (e: HttpException) {
                // HttpException = the API answered with an error code: 401 wrong login, 409 email already used, 400 invalid input
                val error = when (e.code()) {
                    401 -> AuthError.WRONG_CREDENTIALS
                    409 -> AuthError.EMAIL_USED
                    400 -> AuthError.INVALID
                    else -> AuthError.OTHER
                }
                _state.value = AuthState(error = error)
            // IOException = the phone could not reach the API at all (no connection, adb reverse missing)
            } catch (e: IOException) {
                _state.value = AuthState(error = AuthError.NETWORK)
            } catch (e: Exception) {
                _state.value = AuthState(error = AuthError.OTHER)
            }
        }
    }
}
