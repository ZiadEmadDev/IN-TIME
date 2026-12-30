package com.ziademad.in_time.ui.signing.ui_state

sealed interface ForgetPasswordUiState {
    data object Idle : ForgetPasswordUiState
    data object Loading : ForgetPasswordUiState
    data class Success(val message: String) : ForgetPasswordUiState
    data class Error(val message: String) : ForgetPasswordUiState
}