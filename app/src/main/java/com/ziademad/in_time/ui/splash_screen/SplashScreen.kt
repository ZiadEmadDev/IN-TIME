package com.ziademad.in_time.ui.splash_screen

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ziademad.in_time.network.auth.SessionManager
import com.ziademad.in_time.ui.auth.SigningPage
import com.ziademad.in_time.ui.home.HomePage
import com.ziademad.in_time.ui.on_boarding.OnBoardingPage

class SplashScreen : AppCompatActivity() {

    private val sessionManager: SessionManager by lazy {
        SessionManager(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        navigateToStartDestination()
    }

    private fun navigateToStartDestination() {
        val destination = when {
            sessionManager.isFirstTimeUse() -> OnBoardingPage::class.java
            sessionManager.isSessionEmpty() -> SigningPage::class.java
            else -> HomePage::class.java
        }

        navigateTo(destination)
    }

    private fun navigateTo(destination: Class<out Activity>) {
        startActivity(Intent(this, destination))
        finish()
    }
}
