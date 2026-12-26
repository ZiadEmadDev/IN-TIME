package com.ziademad.in_time.ui.onboarding.content

import com.ziademad.in_time.R

class OnboardingPageItems {
    companion object {
        val pages = listOf(
            OnboardingPageItem(
                imageRes = R.drawable.asset_onboarding_1,
                titleRes = R.string.onboarding_title_one,
                descriptionRes = R.string.onboarding_description_one
            ),
            OnboardingPageItem(
                imageRes = R.drawable.asset_onboarding_2,
                titleRes = R.string.onboarding_title_two,
                descriptionRes = R.string.onboarding_description_two
            ),
            OnboardingPageItem(
                imageRes = R.drawable.asset_onboarding_3,
                titleRes = R.string.onboarding_title_three,
                descriptionRes = R.string.onboarding_description_three
            )
        )
    }
}