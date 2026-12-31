package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError

sealed interface ResetPasswordUiState {
    data object Idle : ResetPasswordUiState
    data object Loading : ResetPasswordUiState
    data class Success(val message: String) : ResetPasswordUiState
    data class Error(val error: AuthError) : ResetPasswordUiState
}
