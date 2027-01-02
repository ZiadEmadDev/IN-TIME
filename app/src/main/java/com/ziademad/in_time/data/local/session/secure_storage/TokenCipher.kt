package com.ziademad.in_time.data.local.session.secure_storage

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal object TokenCipher {

    private const val ANDROID_KEY_STORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "InTimeTokenEncryptionKey"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_SIZE_BITS = 256
    private const val IV_LENGTH_BYTES = 12
    private const val AUTHENTICATION_TAG_LENGTH_BITS = 128

    private val keyLock = Any()

    fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encryptedBytes = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encryptedBytes, Base64.NO_WRAP)
    }

    fun decrypt(encryptedValue: String): String {
        val payload = Base64.decode(encryptedValue, Base64.NO_WRAP)
        require(payload.size > IV_LENGTH_BYTES) { "Invalid encrypted token payload." }

        val iv = payload.copyOfRange(0, IV_LENGTH_BYTES)
        val encryptedBytes = payload.copyOfRange(IV_LENGTH_BYTES, payload.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getExistingSecretKey(),
            GCMParameterSpec(AUTHENTICATION_TAG_LENGTH_BITS, iv)
        )
        return String(cipher.doFinal(encryptedBytes), StandardCharsets.UTF_8)
    }

    private fun getExistingSecretKey(): SecretKey = synchronized(keyLock) {
        val keyStore = loadKeyStore()
        val key = keyStore.getKey(KEY_ALIAS, null)
            ?: throw GeneralSecurityException("Token encryption key is unavailable.")
        key as? SecretKey ?: throw GeneralSecurityException("Invalid token encryption key.")
    }

    private fun getOrCreateSecretKey(): SecretKey = synchronized(keyLock) {
        val keyStore = loadKeyStore()
        val existingKey = keyStore.getKey(KEY_ALIAS, null)
        if (existingKey != null) {
            return@synchronized existingKey as? SecretKey
                ?: throw GeneralSecurityException("Invalid token encryption key.")
        }

        val keyGenerator =
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)

        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setKeySize(KEY_SIZE_BITS).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true).build()
        )
        keyGenerator.generateKey()
    }

    private fun loadKeyStore(): KeyStore =
        KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
}