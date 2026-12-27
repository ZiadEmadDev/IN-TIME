package com.ziademad.in_time.ui.signing

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.ziademad.in_time.di.AuthViewModelFactory
import androidx.navigation.fragment.findNavController
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentResetPasswordBinding
import com.ziademad.in_time.ui.signing.utils.AsteriskPasswordTransformation
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.viewmodels.AuthViewModel

class ResetPasswordFragment : Fragment() {
    private var _binding: FragmentResetPasswordBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels { AuthViewModelFactory(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResetPasswordBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setTimer()
        resendOTP()
        resetPasswordButton()

        binding.passwordEditText.transformationMethod = AsteriskPasswordTransformation()
        binding.confirmPasswordEditText.transformationMethod = AsteriskPasswordTransformation()
    }

    private fun resetPasswordButton() {
        binding.resetPasswordButton.setOnClickListener {

            val otpCode = binding.otpPin.text.toString()
            val email = requireArguments().getString("email").toString()
            val password = binding.passwordEditText.text.toString().trim()
            val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()

            clearErrors()

            if (!validateInput(otpCode, password, confirmPassword)) {
                return@setOnClickListener
            }

            setLoading(true)

            viewModel.resetPassword(otpCode, email, password, confirmPassword)

            waitingForResponse()
        }
    }

    private fun waitingForResponse() {
        viewModel.message.observe(viewLifecycleOwner) { message ->

            setLoading(false)

            when (message) {
                "Invalid OTP" -> {
                    binding.otpPin.setLineColor(Color.RED)
                    showMessage("Code is Wrong, Try Again")
                }

                "true" -> {
                    binding.otpPin.setLineColor(Color.GREEN)
                    showMessage("Password Changed Successfully, Sign in now")
                    findNavController().navigate(ResetPasswordFragmentDirections.actionResetPasswordFragmentToSignInFragment())
                }

                "password must be unique" -> {
                    binding.passwordTextInputLayout.error =
                        getString(R.string.password_must_be_unique)
                    binding.confirmPasswordTextInputLayout.error =
                        getString(R.string.password_must_be_unique)
                }

                else -> {
                    showMessage(message)
                }
            }
        }
    }

    private fun setTimer() {
        AuthValidator.startTimer()
        AuthValidator.timer.observe(viewLifecycleOwner) { timer ->
            binding.otpTimer.text = timer
        }
    }

    private fun resendOTP() {
        binding.otpTimer.setOnClickListener {
            if (binding.otpTimer.text == "Now") {
                val email = requireArguments().getString("email").toString()
                viewModel.checkEmail(email)
                viewModel.message.observe(viewLifecycleOwner) { message ->
                    showMessage(message)
                }
                setTimer()
            }
        }
    }

    private fun clearErrors() {
        binding.otpPin.error = null
        binding.passwordTextInputLayout.error = null
        binding.confirmPasswordTextInputLayout.error = null
    }

    private fun validateInput(otpCode: String, password: String, confirmPassword: String): Boolean {

        val otpCodeValidationResult = AuthValidator.validateOTPCode(otpCode)
        val passwordValidationResult = AuthValidator.validatePassword(password)
        val confirmPasswordValidationResult =
            AuthValidator.passwordsMatch(password, confirmPassword)

        if (otpCodeValidationResult != AuthValidator.VALIDATED) {
            binding.otpPin.setLineColor(Color.RED)
            showMessage(otpCodeValidationResult)
            return false
        }

        if (passwordValidationResult != AuthValidator.VALIDATED) {
            binding.passwordTextInputLayout.error = passwordValidationResult
            return false
        }

        if (confirmPasswordValidationResult != AuthValidator.VALIDATED) {
            binding.confirmPasswordTextInputLayout.error = confirmPasswordValidationResult
            return false
        }

        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.resetPasswordButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.resetPasswordButton.text = when {
            isLoading -> ""
            else -> getString(R.string.reset_password)
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}