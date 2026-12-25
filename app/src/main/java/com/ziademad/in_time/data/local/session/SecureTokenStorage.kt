package com.ziademad.in_time.data.local.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ziademad.in_time.data.local.datastore.inTimeDataStore
import kotlinx.coroutines.flow.first
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureTokenStorage(context: Context) {

    private val dataStore = context.applicationContext.inTimeDataStore

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("encrypted_access_token")
        val REFRESH_TOKEN_KEY = stringPreferencesKey("encrypted_refresh_token")
    }

    suspend fun saveAccessToken(token: String) {
        val encryptedAccessToken = TokenCipher.encrypt(token)
        dataStore.edit { preferences -> preferences[ACCESS_TOKEN_KEY] = encryptedAccessToken }
    }

    suspend fun getAccessToken(): String? {
        return getToken(ACCESS_TOKEN_KEY)
    }

    suspend fun clearAccessToken() {
        dataStore.edit { preferences -> preferences.remove(ACCESS_TOKEN_KEY) }
    }

    suspend fun saveRefreshToken(token: String) {
        val encryptedRefreshToken = TokenCipher.encrypt(token)
        dataStore.edit { preferences -> preferences[REFRESH_TOKEN_KEY] = encryptedRefreshToken }
    }

    suspend fun getRefreshToken(): String? {
        return getToken(REFRESH_TOKEN_KEY)
    }

    suspend fun clearRefreshToken() {
        dataStore.edit { preferences -> preferences.remove(REFRESH_TOKEN_KEY) }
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

private object TokenCipher {

    private const val ANDROID_KEY_STORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "in_time_token_encryption_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_SIZE_BITS = 256
    private const val IV_LENGTH_BYTES = 12
    private const val AUTHENTICATION_TAG_LENGTH_BITS = 128

    private val keyLock = Any()

    fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val encryptedBytes = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))

        val payload = cipher.iv + encryptedBytes

        return Base64.encodeToString(payload, Base64.NO_WRAP)
    }

    fun decrypt(encryptedValue: String): String {
        val payload = Base64.decode(encryptedValue, Base64.NO_WRAP)

        require(payload.size > IV_LENGTH_BYTES) { "Invalid encrypted token payload." }

        val iv = payload.copyOfRange(0, IV_LENGTH_BYTES)

        val encryptedBytes = payload.copyOfRange(IV_LENGTH_BYTES, payload.size)

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE, getExistingSecretKey(),
            GCMParameterSpec(AUTHENTICATION_TAG_LENGTH_BITS, iv)
        )

        return String(cipher.doFinal(encryptedBytes), StandardCharsets.UTF_8)
    }

    private fun getExistingSecretKey(): SecretKey = synchronized(keyLock) {
        val keyStore = loadKeyStore()

        val key = keyStore.getKey(KEY_ALIAS, null) ?: throw GeneralSecurityException("Token encryption key is unavailable.")

        key as? SecretKey ?: throw GeneralSecurityException("Invalid token encryption key.")
    }

    private fun getOrCreateSecretKey(): SecretKey = synchronized(keyLock) {
        val keyStore = loadKeyStore()

        val existingKey = keyStore.getKey(KEY_ALIAS, null)

        if (existingKey != null) {
            return@synchronized existingKey as? SecretKey ?: throw GeneralSecurityException("Invalid token encryption key.")
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)

        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setKeySize(KEY_SIZE_BITS).setBlockModes(
                KeyProperties.BLOCK_MODE_GCM
            ).setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            ).setRandomizedEncryptionRequired(true)
                .build()
        )

        keyGenerator.generateKey()
    }

    private fun loadKeyStore(): KeyStore {
        return KeyStore.getInstance(ANDROID_KEY_STORE).apply {
            load(null)
        }
    }
}
