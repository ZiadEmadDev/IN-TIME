package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class ResetPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(code: String, email: String, password: String, confirmPassword: String): Result<String> {
        if (code.isBlank()) {
            return Result.failure(IllegalArgumentException("Code is required"))
        }
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("Email is required"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password is required"))
        }
        if (confirmPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("Confirm Password is required"))
        }
        if (code.length != 4 || !code.all(Char::isDigit)) {
            return Result.failure(IllegalArgumentException("OTP must be 4 numbers"))
        }
        if (password != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match"))
        }
        return repository.resetPassword(code, email.trim(), password.trim(), confirmPassword.trim())
    }
}