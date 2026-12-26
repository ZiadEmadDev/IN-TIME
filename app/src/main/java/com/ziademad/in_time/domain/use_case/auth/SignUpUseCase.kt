package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class SignUpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, phone: String, password: String): Result<String> {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please fill your form"))
        }
        return repository.signUp(name.trim(), email.trim(), phone.trim(), password.trim())
    }
}