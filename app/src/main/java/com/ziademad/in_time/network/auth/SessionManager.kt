package com.ziademad.in_time.network.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {

    companion object {
        private const val APP_SESSION = "App Session"
        private const val ACCESS_TOKEN = "Access Token"
        private const val REFRESH_TOKEN = "Refresh Token"
        private const val IS_FIRST_TIME = "Is First Time"
    }

    private val sharedPreferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(APP_SESSION, Context.MODE_PRIVATE)

    fun saveAccessToken(token: String) {
        sharedPreferences.edit { putString(ACCESS_TOKEN, token) }
    }

    fun fetchAccessToken(): String? = sharedPreferences.getString(ACCESS_TOKEN, null)

    fun clearAccessToken() {
        sharedPreferences.edit { remove(ACCESS_TOKEN) }
    }

    fun saveRefreshToken(token: String) {
        sharedPreferences.edit { putString(REFRESH_TOKEN, token) }
    }

    fun fetchRefreshToken(): String? = sharedPreferences.getString(REFRESH_TOKEN, null)

    fun clearRefreshToken() {
        sharedPreferences.edit { remove(REFRESH_TOKEN) }
    }

    fun isSessionEmpty(): Boolean = fetchAccessToken().isNullOrEmpty()

    fun logout() {
        sharedPreferences.edit {
            remove(ACCESS_TOKEN)
            remove(REFRESH_TOKEN)
        }
    }

    fun isFirstTimeUse(): Boolean {
        return sharedPreferences.getBoolean(IS_FIRST_TIME, true)
    }

    fun markOnboardingCompleted() {
        sharedPreferences.edit { putBoolean(IS_FIRST_TIME, false) }
    }
}