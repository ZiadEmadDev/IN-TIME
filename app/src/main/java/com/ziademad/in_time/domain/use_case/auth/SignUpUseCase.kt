package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class SignUpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, phone: String, password: String): Result<String> {
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("Name is required"))
        }
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("Email is required"))
        }
        if (phone.isBlank()) {
            return Result.failure(IllegalArgumentException("Phone is required"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password is required"))
        }
        return repository.signUp(name.trim(), email.trim(), phone.trim(), password.trim())
    }
}