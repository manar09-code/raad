package com.raad.app.data

// These classes match the JSON sent and received by the API
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String,
    val address: String?,
    val language: String?
)

data class AuthResponse(val token: String, val user: User)
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String?,
    val role: String
)
