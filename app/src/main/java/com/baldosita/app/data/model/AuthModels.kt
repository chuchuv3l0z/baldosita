package com.baldosita.app.data.model

data class LoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val id: Int,
    val username: String,
    val email: String,
    val roles: List<String>,
    val token: String, // Este es el JWT que guardaremos
    val type: String   // "Bearer"
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class GoogleLoginRequest(
    val idToken: String
)