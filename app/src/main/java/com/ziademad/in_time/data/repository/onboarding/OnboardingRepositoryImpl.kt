package com.ziademad.in_time.data.repository.onboarding

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.ziademad.in_time.data.local.datastore.inTimeDataStore
import com.ziademad.in_time.domain.repository.startup.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OnboardingRepositoryImpl(context: Context) : OnboardingRepository {

    private val dataStore = context.applicationContext.inTimeDataStore

    private companion object {
        val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("OnboardingCompletedKey")
    }

    override val isOnboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED_KEY] ?: false
    }

    override suspend fun markOnboardingCompleted() {
        dataStore.edit { preferences -> preferences[ONBOARDING_COMPLETED_KEY] = true }
    }
}