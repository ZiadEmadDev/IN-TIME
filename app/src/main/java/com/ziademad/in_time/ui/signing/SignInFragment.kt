package com.ziademad.in_time.ui.signing

import android.content.Intent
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
import com.ziademad.in_time.databinding.FragmentSignInBinding
import com.ziademad.in_time.di.AuthViewModelFactory
import com.ziademad.in_time.domain.model.auth.AuthError
import com.ziademad.in_time.ui.home.HomePage
import com.ziademad.in_time.ui.signing.ui_state.SignInUiState
import com.ziademad.in_time.ui.signing.utils.AsteriskPasswordTransformation
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.ui.signing.utils.toDisplayMessage
import com.ziademad.in_time.viewmodels.AuthViewModel

class SignInFragment : Fragment() {
    private var _binding: FragmentSignInBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by activityViewModels {
        AuthViewModelFactory(requireActivity().applicationContext)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        forgetPasswordButton()
        signUpButton()
        signInButton()
        observeSignInState()
        binding.passwordEditText.transformationMethod = AsteriskPasswordTransformation()
    }

    private fun forgetPasswordButton() {
        binding.forgetPasswordButton.setOnClickListener {
            findNavController().navigate(R.id.action_signInFragment_to_forgetPasswordFragment)
        }
    }

    private fun signUpButton() {
        binding.signUpButton.setOnClickListener {
            findNavController().navigate(R.id.action_signInFragment_to_signUpFragment)
        }
    }

    private fun signInButton() {
        binding.signInButton.setOnClickListener {
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()

            clearErrors()
            if (!validateInput(email, password)) return@setOnClickListener

            setLoading(true)
            viewModel.signIn(email, password)
        }
    }

    private fun observeSignInState() {
        viewModel.signInState.observe(viewLifecycleOwner) { state ->
            when (state) {
                SignInUiState.Idle -> Unit
                SignInUiState.Loading -> setLoading(true)
                is SignInUiState.Success -> {
                    viewModel.consumeSignInState()
                    setLoading(false)
                    goToHomeActivity()
                }

                is SignInUiState.Error -> {
                    viewModel.consumeSignInState()
                    setLoading(false)
                    when (state.error) {
                        AuthError.EmailNotRegistered -> {
                            binding.emailTextInputLayout.error =
                                getString(R.string.email_not_registered)
                        }

                        AuthError.WrongPassword -> {
                            binding.passwordTextInputLayout.error =
                                getString(R.string.wrong_password)
                        }

                        AuthError.AccountNotActivated -> {
                            val email = binding.emailEditText.text.toString().trim()
                            val password = binding.passwordEditText.text.toString().trim()
                            viewModel.resendActivationCode(email, password)
                            findNavController().navigate(
                                SignInFragmentDirections.actionSignInFragmentToAccountActivationFragment(
                                    email
                                )
                            )
                        }

                        else -> Toast.makeText(
                            requireContext(),
                            state.error.toDisplayMessage(requireContext()),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun clearErrors() {
        binding.emailTextInputLayout.error = null
        binding.passwordTextInputLayout.error = null
    }

    private fun validateInput(email: String, password: String): Boolean {
        val emailValidationResult = AuthValidator.validateEmail(email)
        val passwordValidationResult = AuthValidator.validatePassword(password)

        if (emailValidationResult != AuthValidator.VALIDATED) {
            binding.emailTextInputLayout.error = emailValidationResult
            return false
        }
        if (passwordValidationResult != AuthValidator.VALIDATED) {
            binding.passwordTextInputLayout.error = passwordValidationResult
            return false
        }
        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.signInButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.signInButton.text = if (isLoading) "" else getString(R.string.sign_in)
    }

    private fun goToHomeActivity() {
        val intent = Intent(requireContext(), HomePage::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
