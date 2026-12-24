package com.ziademad.in_time.ui.on_boarding

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class OnBoardingAdapter(activity: OnBoardingPage) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = PAGE_COUNT

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OnBoardingPageOne()
            1 -> OnBoardingPageTwo()
            2 -> OnBoardingPageThree()
            else -> throw IndexOutOfBoundsException("Invalid onboarding page: $position")
        }
    }

    companion object {
        const val PAGE_COUNT = 3
    }
}
