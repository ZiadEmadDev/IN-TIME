package com.ziademad.in_time.ui.onboarding.content

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class OnboardingPageItem(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @DrawableRes val imageRes: Int
)
