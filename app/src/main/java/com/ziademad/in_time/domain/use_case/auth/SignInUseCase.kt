package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.repository.auth.AuthRepository

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<AuthSession> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and Password are required"))
        }
        return repository.signIn(email.trim(), password.trim())
    }
}