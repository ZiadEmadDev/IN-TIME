package com.ziademad.in_time.ui.startup.destinations

import com.ziademad.in_time.data.local.preferences.OnboardingPreferences
import com.ziademad.in_time.data.local.session.SessionManager
import kotlinx.coroutines.flow.first

class DetermineStartDestinationUseCase(
    private val onboardingPreferences: OnboardingPreferences,
    private val sessionManager: SessionManager) {

    suspend operator fun invoke(): StartDestination {
        val isOnboardingCompleted = onboardingPreferences.isOnboardingCompleted.first()

        if (!isOnboardingCompleted) {
            return StartDestination.ONBOARDING
        }

        return if (sessionManager.isSessionEmpty()) {
            StartDestination.SINGING
        } else {
            StartDestination.HOME
        }
    }
}
