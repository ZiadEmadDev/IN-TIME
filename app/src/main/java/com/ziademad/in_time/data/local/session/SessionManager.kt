package com.ziademad.in_time.data.local.session

import android.content.Context

class SessionManager(context: Context) {

    private val tokenStorage = SecureTokenStorage(context.applicationContext)

    suspend fun saveAccessToken(token: String) {
        tokenStorage.saveAccessToken(token)
    }

    suspend fun fetchAccessToken(): String? {
        return tokenStorage.getAccessToken()
    }

    suspend fun clearAccessToken() {
        tokenStorage.clearAccessToken()
    }

    suspend fun saveRefreshToken(token: String) {
        tokenStorage.saveRefreshToken(token)
    }

    suspend fun fetchRefreshToken(): String? {
        return tokenStorage.getRefreshToken()
    }

    suspend fun clearRefreshToken() {
        tokenStorage.clearRefreshToken()
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        tokenStorage.saveTokens(accessToken, refreshToken)
    }

    suspend fun isSessionEmpty(): Boolean {
        return fetchAccessToken().isNullOrEmpty()
    }

    suspend fun logout() {
        tokenStorage.clearTokens()
    }
}
