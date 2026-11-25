// Data classes for the profile screen (route PATCH /api/auth/me).
package com.raad.app.data

// What the app sends to edit the profile (fields left null are not sent)
data class UpdateProfileRequest(
    val name: String,
    val phone: String,
    val address: String,
    val language: String?
)

// The API answers with the updated user
data class UserResponse(val user: User)
