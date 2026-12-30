package com.ziademad.in_time.ui.signing.ui_state

sealed interface AccountActivationUiState {
    data object Idle : AccountActivationUiState
    data object Loading : AccountActivationUiState
    data class Success(val message: String) : AccountActivationUiState
    data class Error(val message: String) : AccountActivationUiState
}