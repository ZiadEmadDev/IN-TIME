package com.ziademad.in_time.ui.startup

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
import com.ziademad.in_time.data.repository.auth.AuthRepositoryImpl
import com.ziademad.in_time.network.api.InTimeApi
import com.ziademad.in_time.domain.use_case.auth.RefreshSessionUseCase
import com.ziademad.in_time.domain.use_case.startup.DetermineStartDestinationUseCase
import com.ziademad.in_time.domain.use_case.startup.StartDestination
import com.ziademad.in_time.ui.home.HomePage
import com.ziademad.in_time.ui.onboarding.OnboardingPage
import com.ziademad.in_time.ui.signing.SigningPage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class StartupScreen : AppCompatActivity() {

    private lateinit var determineStartDestination: DetermineStartDestinationUseCase
    private var isResolving = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // The launcher Activity is the composition root for startup dependencies.
        val sessionRepository = SessionManager(applicationContext)
        val authRepository = AuthRepositoryImpl(InTimeApi.retrofitService, sessionRepository)
        determineStartDestination = DetermineStartDestinationUseCase(
            onboardingRepository = OnboardingPreferences(applicationContext),
            refreshSessionUseCase = RefreshSessionUseCase(authRepository, sessionRepository)
        )

        splashScreen.setKeepOnScreenCondition { isResolving }
        resolveStartDestination()
    }

    private fun resolveStartDestination() {
        if (isResolving) return
        isResolving = true

        lifecycleScope.launch {
            try {
                val destination = determineStartDestination()
                val targetActivity = when (destination) {
                    StartDestination.ONBOARDING -> OnboardingPage::class.java
                    StartDestination.SIGNING -> SigningPage::class.java
                    StartDestination.HOME -> HomePage::class.java
                }
                navigateTo(targetActivity)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                isResolving = false
                showStorageErrorDialog()
            }
        }
    }

    private fun showStorageErrorDialog() {
        if (isFinishing || isDestroyed) return

        AlertDialog.Builder(this)
            .setTitle(R.string.startup_error_title)
            .setMessage(R.string.startup_error_message)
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
