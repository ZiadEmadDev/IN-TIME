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
import com.ziademad.in_time.databinding.FragmentSignUpBinding
import com.ziademad.in_time.di.AuthViewModelFactory
import com.ziademad.in_time.ui.signing.ui_state.SignUpUiState
import com.ziademad.in_time.domain.model.auth.AuthError
import com.ziademad.in_time.ui.signing.utils.toDisplayMessage
import com.ziademad.in_time.ui.signing.utils.AsteriskPasswordTransformation
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.viewmodels.AuthViewModel

class SignUpFragment : Fragment() {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels { AuthViewModelFactory(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        signInButton()
        signUpButton()
        observeSignUpState()

        binding.passwordEditText.transformationMethod = AsteriskPasswordTransformation()
    }

    private fun signInButton() {
        binding.signInButton.setOnClickListener {
            findNavController().navigate(SignUpFragmentDirections.actionSignUpFragmentToSignInFragment())
        }
    }

    private fun signUpButton() {
        binding.signUpButton.setOnClickListener {
            val name = binding.nameEditText.text.toString().trim()
            val email = binding.emailEditText.text.toString().trim()
            val phone = binding.phoneEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()

            clearErrors()

            if (!isValidateInput(name, email, phone, password)) {
                return@setOnClickListener
            }

            viewModel.signUp(name, email, phone, password)
        }
    }

    private fun observeSignUpState() {
        viewModel.signUpState.observe(viewLifecycleOwner) { state ->

            when (state) {
                SignUpUiState.Idle -> Unit
                SignUpUiState.Loading -> setLoading(true)
                is SignUpUiState.Success -> {
                    viewModel.consumeSignUpState()
                    setLoading(false)
                    val email = binding.emailEditText.text.toString().trim()
                    findNavController().navigate(
                        SignUpFragmentDirections.actionSignUpFragmentToAccountActivationFragment(
                            email
                        )
                    )
                }

                is SignUpUiState.Error -> {
                    viewModel.consumeSignUpState()
                    setLoading(false)
                    binding.emailTextInputLayout.error = when (state.error) {
                        AuthError.EmailAlreadyExists -> getString(R.string.this_email_already_exists)
                        else -> state.error.toDisplayMessage(requireContext())
                    }
                }
            }
        }
    }

    private fun clearErrors() {
        binding.nameTextInputLayout.error = null
        binding.emailTextInputLayout.error = null
        binding.phoneTextInputLayout.error = null
        binding.passwordTextInputLayout.error = null
    }

    private fun isValidateInput(
        username: String,
        email: String,
        phone: String,
        password: String,
    ): Boolean {

        val usernameValidationResult = AuthValidator.validateUsername(username)
        val emailValidationResult = AuthValidator.validateEmail(email)
        val phoneValidationResult = AuthValidator.validatePhone(phone)
        val passwordValidationResult = AuthValidator.validatePassword(password)

        if (usernameValidationResult != AuthValidator.VALIDATED) {
            binding.nameTextInputLayout.error = usernameValidationResult
            return false
        }

        if (emailValidationResult != AuthValidator.VALIDATED) {
            binding.emailTextInputLayout.error = emailValidationResult
            return false
        }

        if (phoneValidationResult != AuthValidator.VALIDATED) {
            binding.phoneTextInputLayout.error = phoneValidationResult
            return false
        }

        if (passwordValidationResult != AuthValidator.VALIDATED) {
            binding.passwordTextInputLayout.error = passwordValidationResult
            return false
        }

        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.signUpButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.signUpButton.text = when {
            isLoading -> ""
            else -> getString(R.string.sign_up)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}