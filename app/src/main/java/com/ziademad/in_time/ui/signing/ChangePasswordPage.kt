package com.ziademad.in_time.ui.signing

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import com.ziademad.in_time.di.AuthViewModelFactory
import androidx.core.view.isVisible
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityChangePasswordBinding
import com.ziademad.in_time.ui.signing.utils.AsteriskPasswordTransformation
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.viewmodels.AuthViewModel

class ChangePasswordPage : AppCompatActivity() {
    private lateinit var binding: ActivityChangePasswordBinding
    private val viewModel: AuthViewModel by viewModels { AuthViewModelFactory(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()

        changePasswordButton()

        binding.currentPasswordEditText.transformationMethod = AsteriskPasswordTransformation()
        binding.newPasswordEditText.transformationMethod = AsteriskPasswordTransformation()
        binding.confirmPasswordEditText.transformationMethod = AsteriskPasswordTransformation()
    }

    private fun setupToolbar() {
        binding.toolbar.toolbarTitle.text = getString(R.string.change_password)
        binding.toolbar.back.setOnClickListener { finish() }
    }

    private fun changePasswordButton() {
        binding.changePasswordButton.setOnClickListener {

            val currentPassword = binding.currentPasswordEditText.text.toString().trim()
            val newPassword = binding.newPasswordEditText.text.toString().trim()
            val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()

            clearErrors()

            if (!validateInputs(currentPassword, newPassword, confirmPassword)) {
                return@setOnClickListener
            }

            setLoading(true)

            viewModel.changePassword(currentPassword, newPassword, confirmPassword)

            waitingForResponse()
        }
    }

    private fun waitingForResponse() {
        viewModel.changePasswordMessage.observe(this) { message ->

            setLoading(false)

            when (message) {
                "wrong password" -> {
                    binding.currentPasswordTextInputLayout.error =
                        getString(R.string.wrong_password)
                }

                "\"newPassword\" contains an invalid value" -> {
                    binding.newPasswordTextInputLayout.error =
                        getString(R.string.must_be_different_from_the_current_password)
                    binding.confirmPasswordEditText.error =
                        getString(R.string.must_be_different_from_the_current_password)
                }

                "true" -> {
                    showMessage("Password changed successfully")
                    finish()
                }

                else -> {
                    showMessage(message)
                }
            }
        }
    }

    private fun clearErrors() {
        binding.currentPasswordTextInputLayout.error = null
        binding.newPasswordTextInputLayout.error = null
        binding.confirmPasswordTextInputLayout.error = null
    }

    private fun validateInputs(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Boolean {

        val currentPasswordValidatorResult = AuthValidator.validatePassword(currentPassword)
        val newPasswordValidatorResult = AuthValidator.validatePassword(newPassword)
        val confirmPasswordValidatorResult =
            AuthValidator.passwordsMatch(newPassword, confirmPassword)

        if (currentPasswordValidatorResult != AuthValidator.VALIDATED) {
            binding.currentPasswordTextInputLayout.error = currentPasswordValidatorResult
            return false
        }

        if (newPasswordValidatorResult != AuthValidator.VALIDATED) {
            binding.newPasswordTextInputLayout.error = newPasswordValidatorResult
            return false
        }

        if (confirmPasswordValidatorResult != AuthValidator.VALIDATED) {
            binding.confirmPasswordTextInputLayout.error = confirmPasswordValidatorResult
            return false
        }

        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.changePasswordButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.changePasswordButton.apply {
            text = if (isLoading) ""
            else getString(R.string.change_password)
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}