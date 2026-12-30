package com.ziademad.in_time.ui.signing.ui_state

sealed interface ResetPasswordUiState {
    data object Idle : ResetPasswordUiState
    data object Loading : ResetPasswordUiState
    data class Success(val message: String) : ResetPasswordUiState
    data class Error(val message: String) : ResetPasswordUiState
}