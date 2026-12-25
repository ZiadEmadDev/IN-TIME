package com.ziademad.in_time.ui.on_boarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityOnBoardingPageBinding
import com.ziademad.in_time.ui.auth.SigningPage
import com.ziademad.in_time.viewmodels.OnboardingViewModel
import kotlinx.coroutines.launch

class OnBoardingPage : AppCompatActivity() {

    private lateinit var binding: ActivityOnBoardingPageBinding
    private val onboardingViewModel: OnboardingViewModel by viewModels()

    private var hasNavigatedToSigningPage = false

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
        setupNavigationButtons()
        observeOnboardingCompletion()
    }

    @Suppress("DEPRECATION")
    private fun setupStatusBar() {
        window.statusBarColor = getColor(R.color.color_onboarding_background)
    }

    private fun setupViewPager() {
        binding.onBoardingViewPager.adapter = OnBoardingAdapter(
            listOf(
                R.drawable.asset_onboarding_1,
                R.drawable.asset_onboarding_2,
                R.drawable.asset_onboarding_3
            )
        )
        binding.onBoardingViewPager.registerOnPageChangeCallback(pageChangeCallback)
        updatePageContent(binding.onBoardingViewPager.currentItem)
    }

    private fun updatePageContent(position: Int) {
        val isLastPage = position == OnBoardingAdapter.PAGE_COUNT - 1

        binding.pageCounter.text = getString(
            R.string.onboarding_page_counter,
            position + 1,
            OnBoardingAdapter.PAGE_COUNT
        )
        binding.nextButton.setText(
            if (isLastPage) R.string.get_started else R.string.next
        )
        binding.skipButton.visibility = if (isLastPage) View.GONE else View.VISIBLE

        val nextButtonParams =
            binding.nextButton.layoutParams as android.widget.LinearLayout.LayoutParams
        nextButtonParams.width = if (isLastPage) {
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        } else {
            0
        }
        nextButtonParams.weight = if (isLastPage) 0f else 1f
        nextButtonParams.marginEnd = if (isLastPage) {
            0
        } else {
            resources.getDimensionPixelSize(R.dimen.dimen_16)
        }
        binding.nextButton.layoutParams = nextButtonParams

        val (titleResId, descriptionResId) = when (position) {
            0 -> R.string.onboarding_title_one to R.string.onboarding_description_one
            1 -> R.string.onboarding_title_two to R.string.onboarding_description_two
            else -> R.string.onboarding_title_three to R.string.onboarding_description_three
        }

        binding.appTitle.setText(titleResId)
        binding.appDesc.setText(descriptionResId)
    }

    private fun setupNavigationButtons() {
        binding.nextButton.setOnClickListener {
            val currentItem = binding.onBoardingViewPager.currentItem
            val lastItem = OnBoardingAdapter.PAGE_COUNT - 1

            if (currentItem < lastItem) {
                binding.onBoardingViewPager.currentItem = currentItem + 1
            } else {
                onboardingViewModel.completeOnboarding()
            }
        }

        binding.skipButton.setOnClickListener {
            onboardingViewModel.completeOnboarding()
        }
    }

    private fun observeOnboardingCompletion() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                onboardingViewModel.completionState.collect { state ->
                    when (state) {
                        OnboardingViewModel.CompletionState.IDLE -> {
                            setNavigationButtonsEnabled(true)
                        }

                        OnboardingViewModel.CompletionState.SAVING -> {
                            setNavigationButtonsEnabled(false)
                        }

                        OnboardingViewModel.CompletionState.COMPLETED -> {
                            setNavigationButtonsEnabled(false)
                            navigateToSigningPage()
                        }

                        OnboardingViewModel.CompletionState.ERROR -> {
                            setNavigationButtonsEnabled(true)
                            Toast.makeText(
                                this@OnBoardingPage,
                                getString(R.string.onboarding_save_error),
                                Toast.LENGTH_LONG
                            ).show()
                            onboardingViewModel.acknowledgeError()
                        }
                    }
                }
            }
        }
    }

    private fun setNavigationButtonsEnabled(isEnabled: Boolean) {
        binding.nextButton.isEnabled = isEnabled
        binding.skipButton.isEnabled = isEnabled
    }

    private fun navigateToSigningPage() {
        if (hasNavigatedToSigningPage) return

        hasNavigatedToSigningPage = true
        startActivity(Intent(this, SigningPage::class.java))
        finish()
    }

    override fun onDestroy() {
        binding.onBoardingViewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }
}
