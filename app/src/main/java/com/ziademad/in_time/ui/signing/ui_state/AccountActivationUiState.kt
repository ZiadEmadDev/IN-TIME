package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError

sealed interface AccountActivationUiState {
    data object Idle : AccountActivationUiState
    data object Loading : AccountActivationUiState
    data class Success(val message: String) : AccountActivationUiState
    data class Error(val error: AuthError) : AccountActivationUiState
}
