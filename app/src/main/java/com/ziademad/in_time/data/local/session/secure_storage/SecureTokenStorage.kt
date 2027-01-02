package com.ziademad.in_time.data.local.session.secure_storage

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ziademad.in_time.data.local.datastore.inTimeDataStore
import kotlinx.coroutines.flow.first
import java.security.GeneralSecurityException

class SecureTokenStorage(context: Context) {

    private val dataStore = context.applicationContext.inTimeDataStore

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("EncryptedAccessToken")
        val REFRESH_TOKEN_KEY = stringPreferencesKey("EncryptedRefreshToken")
    }

    suspend fun saveAccessToken(token: String) {
        val encryptedToken = TokenCipher.encrypt(token)
        dataStore.edit { it[ACCESS_TOKEN_KEY] = encryptedToken }
    }

    suspend fun getAccessToken(): String? = getToken(ACCESS_TOKEN_KEY)

    suspend fun clearAccessToken() {
        dataStore.edit { it.remove(ACCESS_TOKEN_KEY) }
    }

    suspend fun saveRefreshToken(token: String) {
        val encryptedToken = TokenCipher.encrypt(token)
        dataStore.edit { it[REFRESH_TOKEN_KEY] = encryptedToken }
    }

    suspend fun getRefreshToken(): String? = getToken(REFRESH_TOKEN_KEY)

    suspend fun clearRefreshToken() {
        dataStore.edit { it.remove(REFRESH_TOKEN_KEY) }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        val encryptedAccessToken = TokenCipher.encrypt(accessToken)
        val encryptedRefreshToken = TokenCipher.encrypt(refreshToken)
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = encryptedAccessToken
            preferences[REFRESH_TOKEN_KEY] = encryptedRefreshToken
        }
    }

    private suspend fun getToken(key: Preferences.Key<String>): String? {
        val encryptedToken = dataStore.data.first()[key] ?: return null
        return try {
            TokenCipher.decrypt(encryptedToken)
        } catch (_: GeneralSecurityException) {
            clearTokens()
            null
        } catch (_: IllegalArgumentException) {
            clearTokens()
            null
        }
    }

    suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}