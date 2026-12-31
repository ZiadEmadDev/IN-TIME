package com.ziademad.in_time.domain.repository.auth

import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.model.auth.SessionRefreshResult

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<AuthSession>
    suspend fun signUp(name: String, email: String, phone: String, password: String): Result<String>
    suspend fun forgetPassword(email: String): Result<String>
    suspend fun activeAccount(code: String, email: String): Result<String>
    suspend fun resendActivationCode(email: String, password: String): Result<String>
    suspend fun resetPassword(code: String, email: String, password: String, confirmPassword: String): Result<String>
    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit>
    suspend fun refreshSession(refreshToken: String): SessionRefreshResult
}
