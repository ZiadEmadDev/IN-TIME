package com.ziademad.in_time.ui.signing.ui_state

sealed interface ChangePasswordUiState {
    data object Idle : ChangePasswordUiState
    data object Loading : ChangePasswordUiState
    data object Success : ChangePasswordUiState
    data class Error(val message: String) : ChangePasswordUiState
}
