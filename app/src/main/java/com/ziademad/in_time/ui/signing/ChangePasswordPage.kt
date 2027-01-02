package com.ziademad.in_time.ui.signing

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityChangePasswordBinding
import com.ziademad.in_time.di.AuthViewModelFactory
import com.ziademad.in_time.domain.model.auth.AuthError
import com.ziademad.in_time.ui.signing.ui_state.ChangePasswordUiState
import com.ziademad.in_time.ui.signing.utils.AsteriskPasswordTransformation
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.ui.signing.utils.toDisplayMessage
import com.ziademad.in_time.viewmodels.AuthViewModel

class ChangePasswordPage : AppCompatActivity() {
    private lateinit var binding: ActivityChangePasswordBinding
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        observeChangePasswordState()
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

            viewModel.changePassword(currentPassword, newPassword, confirmPassword)
        }
    }

    private fun observeChangePasswordState() {
        viewModel.changePasswordState.observe(this) { state ->
            when (state) {
                ChangePasswordUiState.Idle -> Unit
                ChangePasswordUiState.Loading -> setLoading(true)
                ChangePasswordUiState.Success -> {
                    setLoading(false)
                    showMessage("Password changed successfully.")
                    finish()
                }

                is ChangePasswordUiState.Error -> {
                    viewModel.consumeChangePasswordState()
                    setLoading(false)
                    when (state.error) {
                        AuthError.WrongPassword -> {
                            binding.currentPasswordTextInputLayout.error =
                                getString(R.string.wrong_password)
                        }

                        AuthError.PasswordMustBeDifferent -> {
                            binding.newPasswordTextInputLayout.error =
                                getString(R.string.must_be_different_from_the_current_password)
                            binding.confirmPasswordTextInputLayout.error =
                                getString(R.string.must_be_different_from_the_current_password)
                        }

                        else -> showMessage(state.error.toDisplayMessage(this))
                    }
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
        val currentPasswordResult = AuthValidator.validatePassword(currentPassword)
        val newPasswordResult = AuthValidator.validatePassword(newPassword)
        val confirmPasswordResult = AuthValidator.passwordsMatch(newPassword, confirmPassword)

        if (currentPasswordResult != AuthValidator.VALIDATED) {
            binding.currentPasswordTextInputLayout.error = currentPasswordResult
            return false
        }
        if (newPasswordResult != AuthValidator.VALIDATED) {
            binding.newPasswordTextInputLayout.error = newPasswordResult
            return false
        }
        if (confirmPasswordResult != AuthValidator.VALIDATED) {
            binding.confirmPasswordTextInputLayout.error = confirmPasswordResult
            return false
        }
        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.changePasswordButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.changePasswordButton.text =
            if (isLoading) "" else getString(R.string.change_password)
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
