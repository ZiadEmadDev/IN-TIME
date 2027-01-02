package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.model.auth.SessionRefreshResult
import com.ziademad.in_time.domain.repository.auth.AuthRepository
import com.ziademad.in_time.domain.repository.session.SessionRepository

class RefreshSessionUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository) {

    suspend operator fun invoke(): SessionRefreshResult {
        val refreshToken = sessionRepository.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            sessionRepository.clearTokens()
            return SessionRefreshResult.InvalidRefreshToken
        }

        return when (val result = authRepository.refreshSession(refreshToken)) {
            SessionRefreshResult.InvalidRefreshToken -> {
                sessionRepository.clearTokens()
                result
            }

            else -> result
        }
    }
}