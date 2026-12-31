package com.ziademad.in_time.domain.use_case.auth

import com.ziademad.in_time.domain.model.auth.AuthSession
import com.ziademad.in_time.domain.model.auth.SessionRefreshResult
import com.ziademad.in_time.domain.repository.auth.AuthRepository
import com.ziademad.in_time.domain.repository.session.SessionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RefreshSessionUseCaseTest {

    @Test
    fun `missing refresh token clears local session without calling server`() = runBlocking {
        val sessionRepository = FakeSessionRepository(refreshToken = null)
        val authRepository = FakeAuthRepository(SessionRefreshResult.Refreshed)

        val result = RefreshSessionUseCase(authRepository, sessionRepository)()

        assertEquals(SessionRefreshResult.InvalidRefreshToken, result)
        assertEquals(0, authRepository.refreshCalls)
        assertEquals(1, sessionRepository.clearCalls)
        assertNull(sessionRepository.accessToken)
    }

    @Test
    fun `successful refresh preserves the refreshed session`() = runBlocking {
        val sessionRepository = FakeSessionRepository(refreshToken = "refresh-token")
        val authRepository = FakeAuthRepository(SessionRefreshResult.Refreshed)

        val result = RefreshSessionUseCase(authRepository, sessionRepository)()

        assertEquals(SessionRefreshResult.Refreshed, result)
        assertEquals(1, authRepository.refreshCalls)
        assertEquals(0, sessionRepository.clearCalls)
    }

    @Test
    fun `invalid refresh token clears local session`() = runBlocking {
        val sessionRepository = FakeSessionRepository(refreshToken = "expired-token")
        val authRepository = FakeAuthRepository(SessionRefreshResult.InvalidRefreshToken)

        val result = RefreshSessionUseCase(authRepository, sessionRepository)()

        assertEquals(SessionRefreshResult.InvalidRefreshToken, result)
        assertEquals(1, sessionRepository.clearCalls)
        assertNull(sessionRepository.refreshToken)
    }

    @Test
    fun `temporary refresh failure keeps local tokens for retry`() = runBlocking {
        val sessionRepository = FakeSessionRepository(refreshToken = "refresh-token")
        val failure = IllegalStateException("Server unavailable")
        val authRepository = FakeAuthRepository(SessionRefreshResult.TemporaryFailure(failure))

        val result = RefreshSessionUseCase(authRepository, sessionRepository)()

        assertEquals(SessionRefreshResult.TemporaryFailure(failure), result)
        assertEquals(0, sessionRepository.clearCalls)
        assertEquals("refresh-token", sessionRepository.refreshToken)
    }

    private class FakeAuthRepository(
        private val refreshResult: SessionRefreshResult
    ) : AuthRepository {
        var refreshCalls = 0
            private set

        override suspend fun signIn(email: String, password: String): Result<AuthSession> =
            error("Not used in this test")

        override suspend fun signUp(
            name: String,
            email: String,
            phone: String,
            password: String
        ): Result<String> = error("Not used in this test")

        override suspend fun forgetPassword(email: String): Result<String> =
            error("Not used in this test")

        override suspend fun activeAccount(code: String, email: String): Result<String> =
            error("Not used in this test")

        override suspend fun resendActivationCode(email: String, password: String): Result<String> =
            error("Not used in this test")

        override suspend fun resetPassword(
            code: String,
            email: String,
            password: String,
            confirmPassword: String
        ): Result<String> = error("Not used in this test")

        override suspend fun changePassword(
            currentPassword: String,
            newPassword: String,
            confirmPassword: String
        ): Result<Unit> = error("Not used in this test")

        override suspend fun refreshSession(refreshToken: String): SessionRefreshResult {
            refreshCalls++
            return refreshResult
        }
    }

    private class FakeSessionRepository(
        var accessToken: String? = "access-token",
        var refreshToken: String?
    ) : SessionRepository {
        var clearCalls = 0
            private set

        override suspend fun saveAccessToken(token: String) {
            accessToken = token
        }

        override suspend fun getAccessToken(): String? = accessToken

        override suspend fun clearAccessToken() {
            accessToken = null
        }

        override suspend fun saveRefreshToken(token: String) {
            refreshToken = token
        }

        override suspend fun getRefreshToken(): String? = refreshToken

        override suspend fun clearRefreshToken() {
            refreshToken = null
        }

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            this.accessToken = accessToken
            this.refreshToken = refreshToken
        }

        override suspend fun clearTokens() {
            clearCalls++
            accessToken = null
            refreshToken = null
        }

        override suspend fun isSessionEmpty(): Boolean =
            accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()
    }
}
