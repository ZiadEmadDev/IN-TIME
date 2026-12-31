package com.ziademad.in_time.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.data.repository.auth.AuthRepositoryImpl
import com.ziademad.in_time.domain.use_case.auth.ActiveAccountUseCase
import com.ziademad.in_time.domain.use_case.auth.ChangePasswordUseCase
import com.ziademad.in_time.domain.use_case.auth.ForgetPasswordUseCase
import com.ziademad.in_time.domain.use_case.auth.ResendActivationCodeUseCase
import com.ziademad.in_time.domain.use_case.auth.ResetPasswordUseCase
import com.ziademad.in_time.domain.use_case.auth.SignInUseCase
import com.ziademad.in_time.domain.use_case.auth.SignUpUseCase
import com.ziademad.in_time.network.api.InTimeApi
import com.ziademad.in_time.viewmodels.AuthViewModel

class AuthViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val sessionRepository = SessionManager(context.applicationContext)
    private val authRepository = AuthRepositoryImpl(InTimeApi.retrofitService, sessionRepository)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }

        val viewModel = AuthViewModel(
            sessionRepository = sessionRepository,
            signInUseCase = SignInUseCase(authRepository),
            signUpUseCase = SignUpUseCase(authRepository),
            forgetPasswordUseCase = ForgetPasswordUseCase(authRepository),
            activeAccountUseCase = ActiveAccountUseCase(authRepository),
            resendActivationCodeUseCase = ResendActivationCodeUseCase(authRepository),
            resetPasswordUseCase = ResetPasswordUseCase(authRepository),
            changePasswordUseCase = ChangePasswordUseCase(authRepository)
        )

        @Suppress("UNCHECKED_CAST")
        return viewModel as T
    }
}
