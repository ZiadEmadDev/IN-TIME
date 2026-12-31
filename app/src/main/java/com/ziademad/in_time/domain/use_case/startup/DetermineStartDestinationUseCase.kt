package com.ziademad.in_time.domain.use_case.startup

import com.ziademad.in_time.domain.model.auth.SessionRefreshResult
import com.ziademad.in_time.domain.repository.startup.OnboardingRepository
import com.ziademad.in_time.domain.use_case.auth.RefreshSessionUseCase
import kotlinx.coroutines.flow.first

class DetermineStartDestinationUseCase(
    private val onboardingRepository: OnboardingRepository,
    private val refreshSessionUseCase: RefreshSessionUseCase
) {
    suspend operator fun invoke(): StartDestination {
        if (!onboardingRepository.isOnboardingCompleted.first()) {
            return StartDestination.ONBOARDING
        }

        return when (val refreshResult = refreshSessionUseCase()) {
            SessionRefreshResult.Refreshed -> StartDestination.HOME
            SessionRefreshResult.InvalidRefreshToken -> StartDestination.SIGNING
            is SessionRefreshResult.TemporaryFailure -> throw refreshResult.cause
        }
    }
}
