package com.ziademad.in_time.ui.signing

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivitySigningPageBinding

class SigningPage : AppCompatActivity() {

    private lateinit var binding: ActivitySigningPageBinding

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        binding = ActivitySigningPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setLightStatusBars()
        setHeaderContent()
    }

    private fun setLightStatusBars() {
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
    }

    private fun setHeaderContent() {
        binding.signingHeader.appName.appNameIn.setTextColor(ContextCompat.getColor(this, R.color.white))
    }
}