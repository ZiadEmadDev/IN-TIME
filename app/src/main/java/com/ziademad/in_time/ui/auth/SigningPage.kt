package com.ziademad.in_time.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ziademad.in_time.databinding.ActivitySigningPageBinding

class SigningPage : AppCompatActivity() {
    private lateinit var binding: ActivitySigningPageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySigningPageBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}