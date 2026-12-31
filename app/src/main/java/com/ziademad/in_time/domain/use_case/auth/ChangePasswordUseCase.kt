package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.repository.auth.AuthRepository

class ChangePasswordUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit> {
        if (currentPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("Current password is required"))
        }
        if (newPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("New password is required"))
        }
        if (confirmPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("Confirm password is required"))
        }
        if (newPassword != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match"))
        }
        return repository.changePassword(
            currentPassword.trim(),
            newPassword.trim(),
            confirmPassword.trim()
        )
    }
}
