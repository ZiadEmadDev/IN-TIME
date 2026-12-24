package com.ziademad.in_time.ui.on_boarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityOnBoardingPageBinding
import com.ziademad.in_time.network.auth.SessionManager
import com.ziademad.in_time.ui.auth.SigningPage

class OnBoardingPage : AppCompatActivity() {

    private lateinit var binding: ActivityOnBoardingPageBinding
    private val sessionManager: SessionManager by lazy {
        SessionManager(applicationContext)
    }

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            updatePageContent(position)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnBoardingPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        setupViewPager()
        setupNextButton()
    }

    @Suppress("DEPRECATION")
    private fun setupStatusBar() {
        window.statusBarColor = getColor(R.color.color_onboarding_background)
    }

    private fun setupViewPager() {
        binding.onBoardingViewPager.adapter = OnBoardingAdapter(this)
        binding.onBoardingViewPager.registerOnPageChangeCallback(pageChangeCallback)
        binding.dotsIndicator.attachTo(binding.onBoardingViewPager)

        updatePageContent(binding.onBoardingViewPager.currentItem)
    }

    private fun updatePageContent(position: Int) {
        val isLastPage = position == OnBoardingAdapter.PAGE_COUNT - 1

        binding.nextButton.setText(
            if (isLastPage) R.string.get_started else R.string.next
        )

        val descriptionResId = when (position) {
            0 -> R.string.create_a_unique_emotional_story_that_n_describes_better_than_words
            1 -> R.string.Craft_a_seamless_timeline_of_productivity_where_actions_speak_louder_than_schedules
            else -> R.string.Promote_teamwork_among_managers_and_team_members_Facilitate_communication
        }

        binding.appDesc.setText(descriptionResId)
    }

    private fun setupNextButton() {
        binding.nextButton.setOnClickListener {
            val currentItem = binding.onBoardingViewPager.currentItem
            val lastItem = OnBoardingAdapter.PAGE_COUNT - 1

            if (currentItem < lastItem) {
                binding.onBoardingViewPager.currentItem = currentItem + 1
            } else {
                completeOnboarding()
            }
        }
    }

    private fun completeOnboarding() {
        sessionManager.markOnboardingCompleted()
        startActivity(Intent(this, SigningPage::class.java))
        finish()
    }

    override fun onDestroy() {
        binding.onBoardingViewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }
}
