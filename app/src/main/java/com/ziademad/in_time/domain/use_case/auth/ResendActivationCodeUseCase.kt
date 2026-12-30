package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class ResendActivationCodeUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<String> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and Password are required"))
        }
        return repository.resendActivationCode(email.trim(), password.trim())
    }
}