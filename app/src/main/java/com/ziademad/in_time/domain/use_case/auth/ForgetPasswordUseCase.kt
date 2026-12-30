package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class ForgetPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): Result<String> {
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your email"))
        }
        return repository.forgetPassword(email.trim())
    }
}