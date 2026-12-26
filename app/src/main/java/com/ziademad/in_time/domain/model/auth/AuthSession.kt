package com.ziademad.in_time.domain.model.auth

data class AuthSession(
    val email: String,
    val accessToken: String,
    val refreshToken: String
)
