package com.ziademad.in_time.ui.splash_screen

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ziademad.in_time.databinding.ActivitySplashScreenBinding
import com.ziademad.in_time.network.auth.SessionManager
import com.ziademad.in_time.ui.auth.SigningPage
import com.ziademad.in_time.ui.home.HomePage
import com.ziademad.in_time.ui.on_boarding.OnBoardingPage

@SuppressLint("CustomSplashScreen")
class SplashScreen : AppCompatActivity() {
    private lateinit var binding: ActivitySplashScreenBinding
    private val sessionManager: SessionManager by lazy { SessionManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startApp()
    }

    private fun startApp() {
        binding.root.post {
            if (sessionManager.isFirstTimeUse()) {
                sessionManager.setOnBoardingSkipped()
                navigateTo(OnBoardingPage::class.java)
            } else {
                if (sessionManager.isSessionEmpty()) {
                    navigateTo(SigningPage::class.java)
                } else {
                    navigateTo(HomePage::class.java)
                }
            }
        }
    }

    private fun navigateTo(page: Class<*>) {
        val intent = Intent(this, page)
        startActivity(intent)
        finish()
    }
}