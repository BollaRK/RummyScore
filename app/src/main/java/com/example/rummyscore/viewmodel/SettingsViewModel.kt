package com.example.rummyscore.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rummyscore.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val defaultOutLimitInput: String = "201",
    val errorMessage: String? = null,
    val savedMessage: String? = null
)

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.defaultOutLimit.collect { value ->
                _uiState.update { it.copy(defaultOutLimitInput = value.toString()) }
            }
        }
    }

    fun updateDefaultOutLimit(value: String) {
        _uiState.update { it.copy(defaultOutLimitInput = value, errorMessage = null, savedMessage = null) }
    }

    fun save() {
        val outLimit = uiState.value.defaultOutLimitInput.toIntOrNull()
        if (outLimit == null || outLimit <= 0) {
            _uiState.update { it.copy(errorMessage = "Enter a positive number.", savedMessage = null) }
            return
        }
        viewModelScope.launch {
            settingsRepository.setDefaultOutLimit(outLimit)
            _uiState.update { it.copy(savedMessage = "Saved!", errorMessage = null) }
        }
    }
}

class SettingsViewModelFactory(private val settingsRepository: SettingsRepository) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
