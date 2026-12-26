package com.ziademad.in_time.domain.model.auth

data class AuthSession(
    val accessToken: String,
    val refreshToken: String
)
