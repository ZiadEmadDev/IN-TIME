package com.ziademad.in_time.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.data.repository.auth.AuthRepositoryImpl
import com.ziademad.in_time.domain.use_case.auth.SignInUseCase
import com.ziademad.in_time.network.InTimeApi
import com.ziademad.in_time.viewmodels.AuthViewModel

class AuthViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }

        val sessionManager = SessionManager(appContext)
        val repository = AuthRepositoryImpl(InTimeApi.retrofitService, sessionManager)
        val signInUseCase = SignInUseCase(repository)

        @Suppress("UNCHECKED_CAST")
        return AuthViewModel(signInUseCase, sessionManager) as T
    }
}
