package com.ziademad.in_time.ui.signing

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsControllerCompat
import com.ziademad.in_time.databinding.ActivitySigningPageBinding

class SigningPage : AppCompatActivity() {

    private lateinit var binding: ActivitySigningPageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySigningPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setLightStatusBars()
    }

    private fun setLightStatusBars() {
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
    }
}