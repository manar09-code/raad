package com.raad.app.data

// What the app sends to edit the profile (fields left null are not sent)
data class UpdateProfileRequest(
    val name: String,
    val phone: String,
    val address: String,
    val language: String?
)

data class UserResponse(val user: User)
