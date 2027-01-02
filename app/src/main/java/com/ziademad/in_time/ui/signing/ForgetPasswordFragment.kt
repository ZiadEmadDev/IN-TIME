package com.ziademad.in_time.ui.signing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentForgetPasswordBinding
import com.ziademad.in_time.di.AuthViewModelFactory
import com.ziademad.in_time.ui.signing.ui_state.ForgetPasswordUiState
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.ui.signing.utils.toDisplayMessage
import com.ziademad.in_time.viewmodels.AuthViewModel

class ForgetPasswordFragment : Fragment() {
    private var _binding: FragmentForgetPasswordBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(requireContext().applicationContext)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgetPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sendOTPButton()
        observeForgetPasswordState()
    }

    private fun sendOTPButton() {
        binding.sendOTPButton.setOnClickListener {
            val email = binding.emailEditText.text.toString().trim()
            binding.emailTextInputLayout.error = null
            if (!validateInput(email)) return@setOnClickListener
            viewModel.forgetPassword(email)
        }
    }

    private fun observeForgetPasswordState() {
        viewModel.forgetPasswordState.observe(viewLifecycleOwner) { state ->
            when (state) {
                ForgetPasswordUiState.Idle -> Unit
                ForgetPasswordUiState.Loading -> setLoading(true)
                is ForgetPasswordUiState.Success -> {
                    viewModel.consumeForgetPasswordState()
                    setLoading(false)
                    val email = binding.emailEditText.text.toString().trim()
                    findNavController().navigate(
                        ForgetPasswordFragmentDirections
                            .actionForgetPasswordFragmentToResetPasswordFragment(email)
                    )
                }

                is ForgetPasswordUiState.Error -> {
                    viewModel.consumeForgetPasswordState()
                    setLoading(false)
                    binding.emailTextInputLayout.error =
                        state.error.toDisplayMessage(requireContext())
                }
            }
        }
    }

    private fun validateInput(email: String): Boolean {
        val result = AuthValidator.validateEmail(email)
        if (result != AuthValidator.VALIDATED) {
            binding.emailTextInputLayout.error = result
            return false
        }
        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.sendOTPButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.sendOTPButton.text = if (isLoading) "" else getString(R.string.send_otp)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
