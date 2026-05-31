package com.unab.chocapp.data.remote.dto.request

data class LoginRequest(
    val email: String,
    val password: String
)

data class SocialLoginRequest(
    val provider: String,   // "google" | "apple" | "facebook"
    val token: String
)

data class ForgotPasswordRequest(val email: String)

data class ResetPasswordRequest(
    val token: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String
)
