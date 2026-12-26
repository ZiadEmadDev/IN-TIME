package com.ziademad.in_time.domain.repository.auth

import com.ziademad.in_time.domain.model.auth.AuthSession

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<AuthSession>
}