package com.ziademad.in_time.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.ziademad.in_time.R
import com.ziademad.in_time.data.local.preferences.OnboardingPreferences
import com.ziademad.in_time.databinding.ActivityOnBoardingPageBinding
import com.ziademad.in_time.ui.signing.SigningPage
import com.ziademad.in_time.ui.onboarding.content.OnboardingPageItems
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class OnboardingPage : AppCompatActivity() {

    private lateinit var binding: ActivityOnBoardingPageBinding
    private lateinit var onboardingPreferences: OnboardingPreferences

    private var isCompletingOnboarding = false

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            updatePageContent(position)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnBoardingPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onboardingPreferences = OnboardingPreferences(applicationContext)

        setupViewPager()
        setupNavigationButtons()
    }

    private fun setupViewPager() {
        binding.onboardingViewPager.adapter = OnBoardingAdapter(OnboardingPageItems.pages.map { it.imageRes })
        binding.onboardingViewPager.registerOnPageChangeCallback(pageChangeCallback)
        binding.onboardingDotsIndicator.attachTo(binding.onboardingViewPager)
        updatePageContent(binding.onboardingViewPager.currentItem)
    }

    private fun updatePageContent(position: Int) {
        val safePosition = position.coerceIn(0, OnboardingPageItems.pages.lastIndex)
        val page = OnboardingPageItems.pages[safePosition]
        val isLastPage = safePosition == OnboardingPageItems.pages.lastIndex

        binding.appTitle.setText(page.titleRes)
        binding.appDesc.setText(page.descriptionRes)

        binding.nextButton.setText(if (isLastPage) R.string.get_started else R.string.next)
        binding.skipButton.visibility = if (isLastPage) View.GONE else View.VISIBLE
    }

    private fun setupNavigationButtons() {
        binding.nextButton.setOnClickListener {
            val currentItem = binding.onboardingViewPager.currentItem
            if (currentItem < OnboardingPageItems.pages.lastIndex) {
                binding.onboardingViewPager.currentItem = currentItem + 1
            } else {
                completeOnboarding()
            }
        }

        binding.skipButton.setOnClickListener {
            completeOnboarding()
        }
    }

    private fun completeOnboarding() {
        if (isCompletingOnboarding) return
        setCompletingState(true)

        lifecycleScope.launch {
            try {
                onboardingPreferences.markOnboardingCompleted()
                navigateToSigningPage()
            } catch (_: Exception) {
                ensureActive()
                setCompletingState(false)
                Toast.makeText(this@OnboardingPage, getString(R.string.onboarding_save_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToSigningPage() {
        val intent = Intent(this, SigningPage::class.java)
        startActivity(intent)
        finish()
    }

    private fun setCompletingState(completing: Boolean) {
        isCompletingOnboarding = completing
        binding.nextButton.isEnabled = !completing
        binding.skipButton.isEnabled = !completing
    }

    override fun onDestroy() {
        binding.onboardingViewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }
}