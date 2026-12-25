package com.ziademad.in_time.data.local.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ziademad.in_time.data.local.datastore.inTimeDataStore
import kotlinx.coroutines.flow.first
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureTokenStorage(context: Context) {

    private val dataStore = context.applicationContext.inTimeDataStore

    suspend fun saveAccessToken(token: String) {
        val encryptedToken = TokenCipher.encrypt(token)
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = encryptedToken
        }
    }

    suspend fun getAccessToken(): String? {
        val encryptedToken = dataStore.data.first()[ACCESS_TOKEN_KEY]
        return encryptedToken?.let(TokenCipher::decrypt)
    }

    suspend fun clearAccessToken() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
        }
    }

    suspend fun saveRefreshToken(token: String) {
        val encryptedToken = TokenCipher.encrypt(token)
        dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN_KEY] = encryptedToken
        }
    }

    suspend fun getRefreshToken(): String? {
        val encryptedToken = dataStore.data.first()[REFRESH_TOKEN_KEY]
        return encryptedToken?.let(TokenCipher::decrypt)
    }

    suspend fun clearRefreshToken() {
        dataStore.edit { preferences ->
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        val encryptedAccessToken = TokenCipher.encrypt(accessToken)
        val encryptedRefreshToken = TokenCipher.encrypt(refreshToken)

        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = encryptedAccessToken
            preferences[REFRESH_TOKEN_KEY] = encryptedRefreshToken
        }
    }

    suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("encrypted_access_token")
        val REFRESH_TOKEN_KEY = stringPreferencesKey("encrypted_refresh_token")
    }
}

private object TokenCipher {

    private const val ANDROID_KEY_STORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "in_time_token_encryption_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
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
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(AUTHENTICATION_TAG_LENGTH_BITS, iv)
        )

        return String(cipher.doFinal(encryptedBytes), StandardCharsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): SecretKey = synchronized(keyLock) {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply {
            load(null)
        }

        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEY_STORE
        )

        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )

        keyGenerator.generateKey()
    }
}
