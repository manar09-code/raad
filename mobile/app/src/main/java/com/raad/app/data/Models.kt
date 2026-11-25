// Data classes for login and register. They match the JSON of the API routes /api/auth/login and /api/auth/register.
// Gson (the JSON converter used by Retrofit) fills them from the response and turns them back into JSON for requests.
package com.raad.app.data

// These classes match the JSON sent and received by the API
// The logged-in user, as the API sends it (never contains the password)
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    // "client" or "driver" in this app (restaurants and admin use the web dashboards)
    val role: String,
    val address: String?,
    val language: String?
)

// Answer of login and register: the token proves who the user is on every later request
data class AuthResponse(val token: String, val user: User)
// Body sent to POST /api/auth/login
data class LoginRequest(val email: String, val password: String)
// Body sent to POST /api/auth/register
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String?,
    val role: String
)
