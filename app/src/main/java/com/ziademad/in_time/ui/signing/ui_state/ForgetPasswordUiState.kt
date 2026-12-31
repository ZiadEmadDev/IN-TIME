package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError

sealed interface ForgetPasswordUiState {
    data object Idle : ForgetPasswordUiState
    data object Loading : ForgetPasswordUiState
    data class Success(val message: String) : ForgetPasswordUiState
    data class Error(val error: AuthError) : ForgetPasswordUiState
}
