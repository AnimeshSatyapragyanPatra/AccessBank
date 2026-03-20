package com.accessbank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accessbank.model.AccessibilityState
import com.accessbank.model.TextSize
import com.accessbank.repository.AccessibilityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccessibilityViewModel @Inject constructor(
    private val repository: AccessibilityRepository
) : ViewModel() {

    val state: StateFlow<AccessibilityState> = repository.accessibilityState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilityState())

    fun setHighContrast(enabled: Boolean) = viewModelScope.launch {
        repository.updateHighContrast(enabled)
    }

    fun setTextSize(size: TextSize) = viewModelScope.launch {
        repository.updateTextSize(size)
    }

    fun setReduceMotion(enabled: Boolean) = viewModelScope.launch {
        repository.updateReduceMotion(enabled)
    }

    fun setOneTapConfirm(enabled: Boolean) = viewModelScope.launch {
        repository.updateOneTapConfirm(enabled)
    }

    fun setLargeTapTargets(enabled: Boolean) = viewModelScope.launch {
        repository.updateLargeTapTargets(enabled)
    }

    fun setScreenReader(enabled: Boolean) = viewModelScope.launch {
        repository.updateScreenReader(enabled)
    }

    fun setVoiceEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.updateVoiceEnabled(enabled)
    }

    fun setLanguage(lang: String) = viewModelScope.launch {
        repository.updateLanguage(lang)
    }
}
