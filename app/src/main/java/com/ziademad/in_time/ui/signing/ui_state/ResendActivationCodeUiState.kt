package com.ziademad.in_time.ui.signing.ui_state

sealed interface ResendActivationCodeUiState {
    data object Idle : ResendActivationCodeUiState
    data object Loading : ResendActivationCodeUiState
    data class Success(val message: String) : ResendActivationCodeUiState
    data class Error(val message: String) : ResendActivationCodeUiState
}
