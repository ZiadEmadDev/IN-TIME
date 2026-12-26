package com.ziademad.in_time.domain.repository.auth

import com.ziademad.in_time.domain.model.auth.AuthSession

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<AuthSession>
    suspend fun signUp(name: String, email: String, phone: String, password: String): Result<String>
}