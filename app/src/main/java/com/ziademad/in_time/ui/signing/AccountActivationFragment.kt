package com.ziademad.in_time.ui.signing

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentAccountActivationBinding
import com.ziademad.in_time.di.AuthViewModelFactory
import com.ziademad.in_time.ui.signing.ui_state.AccountActivationUiState
import com.ziademad.in_time.ui.signing.ui_state.ResendActivationCodeUiState
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.ui.signing.utils.OtpCountdownTimer
import com.ziademad.in_time.ui.signing.utils.toDisplayMessage
import com.ziademad.in_time.viewmodels.AuthViewModel

class AccountActivationFragment : Fragment() {
    private var _binding: FragmentAccountActivationBinding? = null
    private val binding get() = _binding!!
    private var otpCountdownTimer: OtpCountdownTimer? = null
    private val viewModel: AuthViewModel by activityViewModels {
        AuthViewModelFactory(requireActivity().applicationContext)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccountActivationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setTimer()
        activeAccountButton()
        observeAccountActivationState()
        observeResendActivationCodeState()
    }

    private fun activeAccountButton() {
        binding.activeAccountButton.setOnClickListener {
            val email = requireArguments().getString("email").orEmpty()
            val otpCode = binding.pinOTP.text.toString()

            if (!validateInput(otpCode)) return@setOnClickListener
            setLoading(true)
            viewModel.activeAccount(otpCode, email)
        }
    }

    private fun observeAccountActivationState() {
        viewModel.activeAccountState.observe(viewLifecycleOwner) { state ->
            when (state) {
                AccountActivationUiState.Idle -> Unit
                AccountActivationUiState.Loading -> setLoading(true)
                is AccountActivationUiState.Success -> {
                    viewModel.consumeActiveAccountState()
                    setLoading(false)
                    binding.pinOTP.setLineColor(Color.GREEN)
                    showMessage(state.message)
                    findNavController().navigate(
                        AccountActivationFragmentDirections.actionAccountActivationFragmentToSignInFragment()
                    )
                }

                is AccountActivationUiState.Error -> {
                    viewModel.consumeActiveAccountState()
                    setLoading(false)
                    binding.pinOTP.setLineColor(Color.RED)
                    showMessage(state.error.toDisplayMessage(requireContext()))
                }
            }
        }
    }

    private fun observeResendActivationCodeState() {
        viewModel.resendActivationCodeState.observe(viewLifecycleOwner) { state ->
            when (state) {
                ResendActivationCodeUiState.Idle -> Unit
                ResendActivationCodeUiState.Loading -> showMessage("Sending a new activation code…")
                is ResendActivationCodeUiState.Success -> {
                    viewModel.consumeResendActivationCodeState()
                    showMessage(state.message)
                }

                is ResendActivationCodeUiState.Error -> {
                    viewModel.consumeResendActivationCodeState()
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

    private fun validateInput(otpCode: String): Boolean {
        val result = AuthValidator.validateOTPCode(otpCode)
        if (result != AuthValidator.VALIDATED) {
            binding.pinOTP.setLineColor(Color.RED)
            showMessage(result)
            return false
        }
        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.activeAccountButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.activeAccountButton.text =
            if (isLoading) "" else getString(R.string.active_account)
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
