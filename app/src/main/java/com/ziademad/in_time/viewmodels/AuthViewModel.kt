package com.ziademad.in_time.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ziademad.in_time.domain.model.auth.AuthError
import com.ziademad.in_time.domain.model.auth.AuthErrorException
import com.ziademad.in_time.domain.repository.session.SessionRepository
import com.ziademad.in_time.domain.use_case.auth.ActiveAccountUseCase
import com.ziademad.in_time.domain.use_case.auth.ChangePasswordUseCase
import com.ziademad.in_time.domain.use_case.auth.ForgetPasswordUseCase
import com.ziademad.in_time.domain.use_case.auth.ResendActivationCodeUseCase
import com.ziademad.in_time.domain.use_case.auth.ResetPasswordUseCase
import com.ziademad.in_time.domain.use_case.auth.SignInUseCase
import com.ziademad.in_time.domain.use_case.auth.SignUpUseCase
import com.ziademad.in_time.ui.signing.ui_state.AccountActivationUiState
import com.ziademad.in_time.ui.signing.ui_state.ChangePasswordUiState
import com.ziademad.in_time.ui.signing.ui_state.ForgetPasswordUiState
import com.ziademad.in_time.ui.signing.ui_state.ResendActivationCodeUiState
import com.ziademad.in_time.ui.signing.ui_state.ResetPasswordUiState
import com.ziademad.in_time.ui.signing.ui_state.SignInUiState
import com.ziademad.in_time.ui.signing.ui_state.SignUpUiState
import kotlinx.coroutines.launch
import java.io.IOException

class AuthViewModel(
    private val sessionRepository: SessionRepository,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val forgetPasswordUseCase: ForgetPasswordUseCase,
    private val activeAccountUseCase: ActiveAccountUseCase,
    private val resendActivationCodeUseCase: ResendActivationCodeUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase
) : ViewModel() {

    private val _signInState = MutableLiveData<SignInUiState>(SignInUiState.Idle)
    val signInState: LiveData<SignInUiState> = _signInState

    fun signIn(email: String, password: String) {
        _signInState.value = SignInUiState.Loading
        viewModelScope.launch {
            signInUseCase(email, password).onSuccess { session ->
                _signInState.value = SignInUiState.Success(session)
            }.onFailure { error ->
                _signInState.value = SignInUiState.Error(error.toAuthError())
            }
        }
    }

    private val _signUpState = MutableLiveData<SignUpUiState>(SignUpUiState.Idle)
    val signUpState: LiveData<SignUpUiState> = _signUpState

    fun signUp(name: String, email: String, phone: String, password: String) {
        _signUpState.value = SignUpUiState.Loading
        viewModelScope.launch {
            signUpUseCase(name, email, phone, password).onSuccess { message ->
                _signUpState.value = SignUpUiState.Success(message)
            }.onFailure { error ->
                _signUpState.value = SignUpUiState.Error(error.toAuthError())
            }
        }
    }

    private val _forgetPasswordState =
        MutableLiveData<ForgetPasswordUiState>(ForgetPasswordUiState.Idle)
    val forgetPasswordState: LiveData<ForgetPasswordUiState> = _forgetPasswordState

    fun forgetPassword(email: String) {
        _forgetPasswordState.value = ForgetPasswordUiState.Loading
        viewModelScope.launch {
            forgetPasswordUseCase(email).onSuccess { message ->
                _forgetPasswordState.value = ForgetPasswordUiState.Success(message)
            }.onFailure { error ->
                _forgetPasswordState.value = ForgetPasswordUiState.Error(error.toAuthError())
            }
        }
    }

    private val _activeAccountState =
        MutableLiveData<AccountActivationUiState>(AccountActivationUiState.Idle)
    val activeAccountState: LiveData<AccountActivationUiState> = _activeAccountState

    fun activeAccount(code: String, email: String) {
        _activeAccountState.value = AccountActivationUiState.Loading
        viewModelScope.launch {
            activeAccountUseCase(code, email).onSuccess { message ->
                _activeAccountState.value = AccountActivationUiState.Success(message)
            }.onFailure { error ->
                _activeAccountState.value = AccountActivationUiState.Error(error.toAuthError())
            }
        }
    }

    private val _resendActivationCodeState =
        MutableLiveData<ResendActivationCodeUiState>(ResendActivationCodeUiState.Idle)
    val resendActivationCodeState: LiveData<ResendActivationCodeUiState> =
        _resendActivationCodeState

    fun resendActivationCode(email: String, password: String) {
        _resendActivationCodeState.value = ResendActivationCodeUiState.Loading
        viewModelScope.launch {
            resendActivationCodeUseCase(email, password).onSuccess { message ->
                _resendActivationCodeState.value = ResendActivationCodeUiState.Success(message)
            }.onFailure { error ->
                _resendActivationCodeState.value =
                    ResendActivationCodeUiState.Error(error.toAuthError())
            }
        }
    }

    private val _resetPasswordState =
        MutableLiveData<ResetPasswordUiState>(ResetPasswordUiState.Idle)
    val resetPasswordState: LiveData<ResetPasswordUiState> = _resetPasswordState

    fun resetPassword(code: String, email: String, password: String, confirmPassword: String) {
        _resetPasswordState.value = ResetPasswordUiState.Loading
        viewModelScope.launch {
            resetPasswordUseCase(code, email, password, confirmPassword).onSuccess { message ->
                _resetPasswordState.value = ResetPasswordUiState.Success(message)
            }.onFailure { error ->
                _resetPasswordState.value = ResetPasswordUiState.Error(error.toAuthError())
            }
        }
    }

    private val _changePasswordState =
        MutableLiveData<ChangePasswordUiState>(ChangePasswordUiState.Idle)
    val changePasswordState: LiveData<ChangePasswordUiState> = _changePasswordState

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        _changePasswordState.value = ChangePasswordUiState.Loading
        viewModelScope.launch {
            changePasswordUseCase(currentPassword, newPassword, confirmPassword)
                .onSuccess { _changePasswordState.value = ChangePasswordUiState.Success }
                .onFailure { error ->
                    _changePasswordState.value = ChangePasswordUiState.Error(error.toAuthError())
                }
        }
    }

    private fun Throwable.toAuthError(): AuthError = when (this) {
        is AuthErrorException -> authError
        is IllegalArgumentException -> AuthError.Validation(message ?: "Invalid input.")
        is IOException -> AuthError.Network
        else -> AuthError.Unknown(message)
    }

    fun consumeSignInState() {
        _signInState.value = SignInUiState.Idle
    }

    fun consumeSignUpState() {
        _signUpState.value = SignUpUiState.Idle
    }

    fun consumeForgetPasswordState() {
        _forgetPasswordState.value = ForgetPasswordUiState.Idle
    }

    fun consumeActiveAccountState() {
        _activeAccountState.value = AccountActivationUiState.Idle
    }

    fun consumeResendActivationCodeState() {
        _resendActivationCodeState.value = ResendActivationCodeUiState.Idle
    }

    fun consumeResetPasswordState() {
        _resetPasswordState.value = ResetPasswordUiState.Idle
    }

    fun consumeChangePasswordState() {
        _changePasswordState.value = ChangePasswordUiState.Idle
    }

    fun clearSession() {
        viewModelScope.launch { sessionRepository.clearTokens() }
    }
}