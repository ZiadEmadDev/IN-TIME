package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class ActiveAccountUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(code: String, email: String): Result<String> {
        if (code.isBlank()) {
            return Result.failure(IllegalArgumentException("Code is required"))
        }
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("Email is required"))
        }
        if (code.length != 4 || !code.all(Char::isDigit)) {
            return Result.failure(IllegalArgumentException("Code must be 4 numbers"))
        }
        return repository.activeAccount(code, email.trim())
    }
}