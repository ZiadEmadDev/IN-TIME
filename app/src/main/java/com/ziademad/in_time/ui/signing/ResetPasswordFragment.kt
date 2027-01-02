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
import androidx.navigation.fragment.findNavController
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentResetPasswordBinding
import com.ziademad.in_time.di.AuthViewModelFactory
import com.ziademad.in_time.ui.signing.ui_state.ResetPasswordUiState
import com.ziademad.in_time.ui.signing.utils.AsteriskPasswordTransformation
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.ui.signing.utils.OtpCountdownTimer
import com.ziademad.in_time.ui.signing.utils.toDisplayMessage
import com.ziademad.in_time.viewmodels.AuthViewModel

class ResetPasswordFragment : Fragment() {
    private var _binding: FragmentResetPasswordBinding? = null
    private val binding get() = _binding!!
    private var otpCountdownTimer: OtpCountdownTimer? = null
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(requireContext().applicationContext)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResetPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setTimer()
        resetPasswordButton()
        observeResetPasswordState()
        binding.newPasswordEditText.transformationMethod = AsteriskPasswordTransformation()
        binding.confirmPasswordEditText.transformationMethod = AsteriskPasswordTransformation()
    }

    private fun resetPasswordButton() {
        binding.resetPasswordButton.setOnClickListener {
            val otpCode = binding.pinOTP.text.toString()
            val email = requireArguments().getString("email").orEmpty()
            val password = binding.newPasswordEditText.text.toString().trim()
            val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()

            clearErrors()
            if (!validateInput(otpCode, password, confirmPassword)) {
                return@setOnClickListener
            }
            viewModel.resetPassword(otpCode, email, password, confirmPassword)
        }
    }

    private fun observeResetPasswordState() {
        viewModel.resetPasswordState.observe(viewLifecycleOwner) { state ->
            when (state) {
                ResetPasswordUiState.Idle -> Unit
                ResetPasswordUiState.Loading -> setLoading(true)
                is ResetPasswordUiState.Success -> {
                    viewModel.consumeResetPasswordState()
                    setLoading(false)
                    binding.pinOTP.setLineColor(Color.GREEN)
                    showMessage(state.message)
                    findNavController().navigate(
                        ResetPasswordFragmentDirections.actionResetPasswordFragmentToSignInFragment()
                    )
                }

                is ResetPasswordUiState.Error -> {
                    viewModel.consumeResetPasswordState()
                    setLoading(false)
                    binding.pinOTP.setLineColor(Color.RED)
                    showMessage(state.error.toDisplayMessage(requireContext()))
                }
            }
        }
    }

    private fun setTimer() {
        otpCountdownTimer = OtpCountdownTimer(
            onTick = { binding.timerOTP.text = it },
            onCompleted = { binding.timerOTP.text = getString(R.string.resend_otp_in) }
        ).also(OtpCountdownTimer::start)
    }

    private fun clearErrors() {
        binding.pinOTP.error = null
        binding.newPasswordTextInputLayout.error = null
        binding.confirmPasswordTextInputLayout.error = null
    }

    private fun validateInput(otpCode: String, password: String, confirmPassword: String): Boolean {
        val otpResult = AuthValidator.validateOTPCode(otpCode)
        val passwordResult = AuthValidator.validatePassword(password)
        val confirmPasswordResult = AuthValidator.passwordsMatch(password, confirmPassword)

        if (otpResult != AuthValidator.VALIDATED) {
            binding.pinOTP.setLineColor(Color.RED)
            showMessage(otpResult)
            return false
        }
        if (passwordResult != AuthValidator.VALIDATED) {
            binding.newPasswordEditText.error = passwordResult
            return false
        }
        if (confirmPasswordResult != AuthValidator.VALIDATED) {
            binding.confirmPasswordTextInputLayout.error = confirmPasswordResult
            return false
        }
        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.resetPasswordButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.resetPasswordButton.text =
            if (isLoading) "" else getString(R.string.reset_password)
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        otpCountdownTimer?.cancel()
        otpCountdownTimer = null
        super.onDestroyView()
        _binding = null
    }
}
