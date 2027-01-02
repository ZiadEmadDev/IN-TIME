package com.ziademad.in_time.data.local.session

import android.content.Context
import com.ziademad.in_time.data.local.session.secure_storage.SecureTokenStorage
import com.ziademad.in_time.domain.repository.session.SessionRepository

class SessionManager(context: Context) : SessionRepository {

    private val secureTokenStorage = SecureTokenStorage(context.applicationContext)

    override suspend fun saveAccessToken(token: String) {
        secureTokenStorage.saveAccessToken(token)
    }

    override suspend fun getAccessToken(): String? = secureTokenStorage.getAccessToken()

    override suspend fun clearAccessToken() {
        secureTokenStorage.clearAccessToken()
    }

    override suspend fun saveRefreshToken(token: String) {
        secureTokenStorage.saveRefreshToken(token)
    }

    override suspend fun getRefreshToken(): String? = secureTokenStorage.getRefreshToken()

    override suspend fun clearRefreshToken() {
        secureTokenStorage.clearRefreshToken()
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        secureTokenStorage.saveTokens(accessToken, refreshToken)
    }

    override suspend fun clearTokens() {
        secureTokenStorage.clearTokens()
    }

    override suspend fun isSessionEmpty(): Boolean {
        val accessToken = getAccessToken()
        val refreshToken = getRefreshToken()
        return accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()
    }
}