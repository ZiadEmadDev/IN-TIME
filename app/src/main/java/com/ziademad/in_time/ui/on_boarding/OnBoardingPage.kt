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
    private val sessionManager: SessionManager by lazy { SessionManager(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnBoardingPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        setupViewPager()
        setupPagesDescriptions()
        setupNextButton()
    }

    @Suppress("DEPRECATION")
    private fun setupStatusBar() {
        window.statusBarColor = getColor(R.color.color_onboarding_background)
    }

    private fun setupViewPager() {
        val fragmentList = arrayListOf(
            OnBoardingPageOne(),
            OnBoardingPageTwo(),
            OnBoardingPageThree()
        )

        binding.onBoardingViewPager.adapter =
            OnBoardingAdapter(fragmentList, supportFragmentManager, lifecycle)
        binding.dotsIndicator.attachTo(binding.onBoardingViewPager)
    }

    private fun setupPagesDescriptions() {
        binding.onBoardingViewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                when (position) {
                    0 -> {
                        binding.nextButton.text = getString(R.string.next)
                        binding.appDesc.text =
                            getString(R.string.create_a_unique_emotional_story_that_n_describes_better_than_words)
                    }

                    1 -> {
                        binding.nextButton.text = getString(R.string.next)
                        binding.appDesc.text =
                            getString(R.string.Craft_a_seamless_timeline_of_productivity_where_actions_speak_louder_than_schedules)
                    }

                    else -> {
                        binding.nextButton.text = getString(R.string.get_started)
                        binding.appDesc.text =
                            getString(R.string.Promote_teamwork_among_managers_and_team_members_Facilitate_communication)
                    }
                }
            }
        })
    }

    private fun setupNextButton() {
        binding.nextButton.setOnClickListener {
            val currentItem = binding.onBoardingViewPager.currentItem
            val totalItems = binding.onBoardingViewPager.adapter?.itemCount ?: 0

            if (currentItem == totalItems - 1) {
                sessionManager.markOnboardingCompleted()
                val intent = Intent(this, SigningPage::class.java)
                startActivity(intent)
                finish()
            } else {
                binding.onBoardingViewPager.currentItem = currentItem + 1
            }
        }
    }
}