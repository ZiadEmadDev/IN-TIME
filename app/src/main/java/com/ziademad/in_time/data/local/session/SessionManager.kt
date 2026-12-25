package com.ziademad.in_time.data.local.session

import android.content.Context

class SessionManager(context: Context) {

    private val secureTokenStorage = SecureTokenStorage(context.applicationContext)

    suspend fun saveAccessToken(token: String) {
        secureTokenStorage.saveAccessToken(token)
    }

    suspend fun getAccessToken(): String? {
        return secureTokenStorage.getAccessToken()
    }

    suspend fun clearAccessToken() {
        secureTokenStorage.clearAccessToken()
    }

    suspend fun saveRefreshToken(token: String) {
        secureTokenStorage.saveRefreshToken(token)
    }

    suspend fun getRefreshToken(): String? {
        return secureTokenStorage.getRefreshToken()
    }

    suspend fun clearRefreshToken() {
        secureTokenStorage.clearRefreshToken()
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        secureTokenStorage.saveTokens(accessToken, refreshToken)
    }

    suspend fun clearTokens() {
        secureTokenStorage.clearTokens()
    }

    suspend fun isSessionEmpty(): Boolean {
        return getAccessToken().isNullOrEmpty()
    }
}
