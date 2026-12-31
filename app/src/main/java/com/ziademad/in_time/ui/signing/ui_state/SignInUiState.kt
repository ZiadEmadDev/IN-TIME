package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError
import com.ziademad.in_time.domain.model.auth.AuthSession

sealed interface SignInUiState {
    data object Idle : SignInUiState
    data object Loading : SignInUiState
    data class Success(val session: AuthSession) : SignInUiState
    data class Error(val error: AuthError) : SignInUiState
}
