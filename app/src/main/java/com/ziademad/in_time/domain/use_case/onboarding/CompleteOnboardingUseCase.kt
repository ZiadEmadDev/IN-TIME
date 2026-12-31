package com.ziademad.in_time.domain.use_case.onboarding

import com.ziademad.in_time.domain.repository.startup.OnboardingRepository

class CompleteOnboardingUseCase(
    private val onboardingRepository: OnboardingRepository
) {
    suspend operator fun invoke() {
        onboardingRepository.markOnboardingCompleted()
    }
}
