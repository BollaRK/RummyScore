package com.example.rummyscore.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rummyscore.data.GameRepository
import com.example.rummyscore.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewGameUiState(
    val gameName: String = "",
    val outLimitInput: String = "201",
    val playerNameInput: String = "",
    val players: List<String> = emptyList(),
    val errorMessage: String? = null,
    val createdGameId: Long? = null
)

class NewGameViewModel(
    private val repository: GameRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewGameUiState())
    val uiState: StateFlow<NewGameUiState> = _uiState.asStateFlow()

    private var outLimitEdited = false

    init {
        viewModelScope.launch {
            settingsRepository.defaultOutLimit.collect { defaultLimit ->
                if (!outLimitEdited) {
                    _uiState.update { it.copy(outLimitInput = defaultLimit.toString()) }
                }
            }
        }
    }

    fun updateGameName(value: String) {
        _uiState.update { it.copy(gameName = value, errorMessage = null) }
    }

    fun updateOutLimit(value: String) {
        outLimitEdited = true
        _uiState.update { it.copy(outLimitInput = value, errorMessage = null) }
    }

    fun updatePlayerName(value: String) {
        _uiState.update { it.copy(playerNameInput = value, errorMessage = null) }
    }

    fun addPlayer() {
        val name = uiState.value.playerNameInput.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter a player name.") }
            return
        }
        if (uiState.value.players.any { it.equals(name, ignoreCase = true) }) {
            _uiState.update { it.copy(errorMessage = "Player already added.") }
            return
        }
        _uiState.update {
            it.copy(
                players = it.players + name,
                playerNameInput = "",
                errorMessage = null
            )
        }
    }

    fun removePlayer(name: String) {
        _uiState.update { it.copy(players = it.players.filterNot { player -> player == name }) }
    }

    fun startGame() {
        val players = uiState.value.players
        if (players.size < 2) {
            _uiState.update { it.copy(errorMessage = "Add at least 2 players.") }
            return
        }
        val outLimit = uiState.value.outLimitInput.toIntOrNull()
        if (outLimit == null || outLimit <= 0) {
            _uiState.update { it.copy(errorMessage = "OUT limit must be a positive number.") }
            return
        }
        viewModelScope.launch {
            val gameId = repository.createGame(uiState.value.gameName, outLimit, players)
            _uiState.update { it.copy(createdGameId = gameId) }
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(createdGameId = null) }
    }
}

class NewGameViewModelFactory(
    private val repository: GameRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NewGameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NewGameViewModel(repository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
