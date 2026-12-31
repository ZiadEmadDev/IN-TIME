package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError

sealed interface ChangePasswordUiState {
    data object Idle : ChangePasswordUiState
    data object Loading : ChangePasswordUiState
    data object Success : ChangePasswordUiState
    data class Error(val error: AuthError) : ChangePasswordUiState
}
