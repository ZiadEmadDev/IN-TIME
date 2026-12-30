package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class ResetPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(code:String, email: String, password: String, confirmPassword: String): Result<String> {
        if (code.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("OTP, Email, Password and Confirm Password are required"))
        }
        if (code.length != 4) {
            return Result.failure(IllegalArgumentException("OTP must be 4 numbers"))
        }
        if (password != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match"))
        }
        return repository.resetPassword(code, email.trim(), password.trim(), confirmPassword.trim())
    }
}