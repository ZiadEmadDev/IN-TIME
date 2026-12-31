package com.ziademad.in_time.ui.signing.ui_state

import com.ziademad.in_time.domain.model.auth.AuthError

sealed interface SignUpUiState {
    data object Idle : SignUpUiState
    data object Loading : SignUpUiState
    data class Success(val message: String) : SignUpUiState
    data class Error(val error: AuthError) : SignUpUiState
}
