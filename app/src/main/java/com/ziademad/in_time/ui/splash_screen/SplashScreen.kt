package com.ziademad.in_time.ui.splash_screen

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.ziademad.in_time.R
import com.ziademad.in_time.data.local.preferences.OnboardingPreferences
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.domain.usecase.startup.DetermineStartDestinationUseCase
import com.ziademad.in_time.domain.usecase.startup.StartDestination
import com.ziademad.in_time.ui.auth.SigningPage
import com.ziademad.in_time.ui.home.HomePage
import com.ziademad.in_time.ui.on_boarding.OnBoardingPage
import kotlinx.coroutines.launch
import java.io.IOException

class SplashScreen : AppCompatActivity() {

    private val determineStartDestination by lazy {
        DetermineStartDestinationUseCase(
            onboardingPreferences = OnboardingPreferences(applicationContext),
            sessionManager = SessionManager(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        resolveStartDestination()
    }

    private fun resolveStartDestination() {
        lifecycleScope.launch {
            try {
                val destination = determineStartDestination()

                when (destination) {
                    StartDestination.ONBOARDING -> navigateTo(OnBoardingPage::class.java)
                    StartDestination.SIGN_IN -> navigateTo(SigningPage::class.java)
                    StartDestination.HOME -> navigateTo(HomePage::class.java)
                }
            } catch (_: IOException) {
                showStorageErrorDialog()
            }
        }
    }

    private fun showStorageErrorDialog() {
        if (isFinishing || isDestroyed) return

        AlertDialog.Builder(this)
            .setTitle(R.string.startup_storage_error_title)
            .setMessage(R.string.startup_storage_error_message)
            .setCancelable(false)
            .setPositiveButton(R.string.retry) { _, _ -> resolveStartDestination() }
            .setNegativeButton(R.string.close) { _, _ -> finish() }
            .show()
    }

    private fun navigateTo(destination: Class<out Activity>) {
        startActivity(Intent(this, destination))
        finish()
    }
}
