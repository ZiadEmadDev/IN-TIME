package com.ziademad.in_time.domain.use_case.startup

import com.ziademad.in_time.domain.repository.session.SessionRepository
import com.ziademad.in_time.domain.repository.startup.OnboardingRepository
import kotlinx.coroutines.flow.first

class DetermineStartDestinationUseCase(
    private val onboardingRepository: OnboardingRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(): StartDestination {
        if (!onboardingRepository.isOnboardingCompleted.first()) {
            return StartDestination.ONBOARDING
        }

        return if (sessionRepository.isSessionEmpty()) {
            StartDestination.SIGNING
        } else {
            StartDestination.HOME
        }
    }
}
