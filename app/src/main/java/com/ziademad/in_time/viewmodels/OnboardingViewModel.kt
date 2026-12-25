package com.ziademad.in_time.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ziademad.in_time.data.local.preferences.OnboardingPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val onboardingPreferences = OnboardingPreferences(application)

    private val _completionState =
        MutableStateFlow(CompletionState.IDLE)
    val completionState: StateFlow<CompletionState> = _completionState.asStateFlow()

    fun completeOnboarding() {
        if (_completionState.value == CompletionState.SAVING ||
            _completionState.value == CompletionState.COMPLETED
        ) {
            return
        }

        _completionState.value = CompletionState.SAVING

        viewModelScope.launch {
            try {
                onboardingPreferences.markOnboardingCompleted()
                _completionState.value = CompletionState.COMPLETED
            } catch (_: IOException) {
                _completionState.value = CompletionState.ERROR
            }
        }
    }

    fun acknowledgeError() {
        if (_completionState.value == CompletionState.ERROR) {
            _completionState.value = CompletionState.IDLE
        }
    }

    enum class CompletionState {
        IDLE,
        SAVING,
        COMPLETED,
        ERROR
    }
}
