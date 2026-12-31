package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError

sealed interface ResendActivationCodeUiState {
    data object Idle : ResendActivationCodeUiState
    data object Loading : ResendActivationCodeUiState
    data class Success(val message: String) : ResendActivationCodeUiState
    data class Error(val error: AuthError) : ResendActivationCodeUiState
}
