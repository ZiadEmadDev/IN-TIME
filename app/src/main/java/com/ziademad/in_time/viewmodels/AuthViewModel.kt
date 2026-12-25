package com.ziademad.in_time.viewmodels

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.network.InTimeApi
import com.ziademad.in_time.network.auth.activate_account.ActivateAccountRequest
import com.ziademad.in_time.network.auth.activate_account.ActivateAccountResponse
import com.ziademad.in_time.network.auth.check_email.CheckEmailRequest
import com.ziademad.in_time.network.auth.check_email.CheckEmailResponse
import com.ziademad.in_time.network.auth.resend_activation_code.ResendActivationCodeRequest
import com.ziademad.in_time.network.auth.resend_activation_code.ResendActivationCodeResponse
import com.ziademad.in_time.network.auth.reset_password.ResetPasswordRequest
import com.ziademad.in_time.network.auth.reset_password.ResetPasswordResponse
import com.ziademad.in_time.network.auth.sign_in.SignInRequest
import com.ziademad.in_time.network.auth.sign_in.SignInResponse
import com.ziademad.in_time.network.auth.sign_up.SignUpRequest
import com.ziademad.in_time.network.auth.sign_up.SignUpResponse
import com.ziademad.in_time.network.profile.change_password.ChangePasswordRequest
import com.ziademad.in_time.network.profile.change_password.ChangePasswordResponse
import kotlinx.coroutines.launch

class AuthViewModel(context: Context) : ViewModel() {

    companion object {
        private const val FAILED_CONNECT = "Failed Connect, Try Again"
    }

    private val sessionManager = SessionManager(context)

    private val _signInMessage = MutableLiveData<String>()
    val signInMessage get() = _signInMessage

    fun signIn(email: String, password: String) {
        val request = SignInRequest(email = email, password = password)

        viewModelScope.launch {
            try {
                val response = InTimeApi.retrofitService.signIn(request)
                if (response.isSuccessful) {
                    val signInResponse = response.body()
                    val accessToken = signInResponse?.accessToken
                    val refreshToken = signInResponse?.refreshToken

                    if (signInResponse?.success == true && !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
                        sessionManager.saveTokens(accessToken, refreshToken)
                        _signInMessage.value = signInResponse?.success.toString()
                    } else {
                        _signInMessage.value = signInResponse?.message ?: FAILED_CONNECT
                    }
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorSignInResponse =
                        Gson().fromJson(errorResponse, SignInResponse::class.java)
                    _signInMessage.value = errorSignInResponse?.message.toString()
                }
            } catch (e: Exception) {
                _signInMessage.value = FAILED_CONNECT
            }
        }
    }

    private val _message = MutableLiveData<String>()
    val message get() = _message

    fun signUp(name: String, email: String, phone: String, password: String) {
        val request = SignUpRequest(name = name, email = email, phone = phone, password = password)

        viewModelScope.launch {
            try {
                val response = InTimeApi.retrofitService.signUp(request)
                if (response.isSuccessful) {
                    _message.value = response.body()?.message.toString()
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorSignUpResponse =
                        Gson().fromJson(errorResponse, SignUpResponse::class.java)
                    _message.value = errorSignUpResponse?.message.toString()
                }
            } catch (e: Exception) {
                _message.value = FAILED_CONNECT
            }
        }
    }

    fun activateAccount(code: String, email: String) {
        val request = ActivateAccountRequest(email = email)

        viewModelScope.launch {
            try {
                val response = InTimeApi.retrofitService.activateAccount(code = code, request)
                if (response.isSuccessful) {
                    _message.value = response.body()?.success.toString()
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorActivateAccountRequest =
                        Gson().fromJson(errorResponse, ActivateAccountResponse::class.java)
                    _message.value = errorActivateAccountRequest?.message.toString()
                }
            } catch (e: Exception) {
                _message.value = FAILED_CONNECT
            }
        }
    }

    private val _resendActivationCodeMessage = MutableLiveData<String>()
    val resendActivationCodeMessage get() = _resendActivationCodeMessage

    fun resendActivationCode(email: String) {
        val request = ResendActivationCodeRequest(email = email)

        viewModelScope.launch {
            try {
                val response = InTimeApi.retrofitService.resendActivationCode(request)
                if (response.isSuccessful) {
                    _resendActivationCodeMessage.value = response.body()?.message.toString()
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorResendActivationCodeRequest =
                        Gson().fromJson(errorResponse, ResendActivationCodeResponse::class.java)
                    _resendActivationCodeMessage.value =
                        errorResendActivationCodeRequest?.message.toString()
                }
            } catch (e: Exception) {
                _resendActivationCodeMessage.value = FAILED_CONNECT
            }
        }
    }

    fun checkEmail(email: String) {
        val request = CheckEmailRequest(email = email)

        viewModelScope.launch {
            try {
                val response = InTimeApi.retrofitService.checkEmail(request)
                if (response.isSuccessful) {
                    _message.value = response.body()?.success.toString()
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorCheckEmailRequest =
                        Gson().fromJson(errorResponse, CheckEmailResponse::class.java)
                    _message.value = errorCheckEmailRequest.success.toString()
                }
            } catch (e: Exception) {
                _message.value = FAILED_CONNECT
            }
        }
    }

    fun resetPassword(code: String, email: String, password: String, confirmPassword: String) {
        val request = ResetPasswordRequest(
            email = email,
            password = password,
            confirmPassword = confirmPassword
        )

        viewModelScope.launch {
            try {
                val response = InTimeApi.retrofitService.resetPassword(code = code, request)
                if (response.isSuccessful) {
                    _message.value = response.body()?.success.toString()
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorResetPasswordRequest =
                        Gson().fromJson(errorResponse, ResetPasswordResponse::class.java)
                    _message.value = errorResetPasswordRequest?.message.toString()
                }
            } catch (e: Exception) {
                _message.value = FAILED_CONNECT
            }
        }
    }

    private val _changePasswordMessage = MutableLiveData<String>()
    val changePasswordMessage get() = _changePasswordMessage

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {

        viewModelScope.launch {
            try {
                val request = ChangePasswordRequest(currentPassword, newPassword, confirmPassword)
                val response = InTimeApi.retrofitService.changePassword(
                    "Bearer ${sessionManager.getAccessToken().orEmpty()}",
                    request
                )

                if (response.isSuccessful) {
                    _changePasswordMessage.value = response.body()?.success.toString()
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val errorChangePasswordRequest =
                        Gson().fromJson(errorResponse, ChangePasswordResponse::class.java)
                    _changePasswordMessage.value = errorChangePasswordRequest?.message.toString()
                }
            } catch (e: Exception) {
                _changePasswordMessage.value = FAILED_CONNECT
            }
        }
    }
}