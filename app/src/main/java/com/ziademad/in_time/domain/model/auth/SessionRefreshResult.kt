package com.ziademad.in_time.domain.model.auth

sealed interface SessionRefreshResult {
    data object Refreshed : SessionRefreshResult
    data object InvalidRefreshToken : SessionRefreshResult
    data class TemporaryFailure(val cause: Throwable) : SessionRefreshResult
}
