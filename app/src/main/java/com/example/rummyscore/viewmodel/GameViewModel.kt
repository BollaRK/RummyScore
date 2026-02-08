package com.example.rummyscore.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rummyscore.data.GameEntity
import com.example.rummyscore.data.GameRepository
import com.example.rummyscore.data.PlayerEntity
import com.example.rummyscore.data.RoundEntity
import com.example.rummyscore.data.RoundScoreEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameUiState(
    val game: GameEntity? = null,
    val players: List<PlayerEntity> = emptyList(),
    val rounds: List<RoundEntity> = emptyList(),
    val scoresByRound: Map<Long, Map<Long, Int?>> = emptyMap(),
    val totals: Map<Long, Int> = emptyMap(),
    val outPlayers: Set<Long> = emptySet(),
    val winner: PlayerEntity? = null,
    val isGameOver: Boolean = false
)

class GameViewModel(
    private val repository: GameRepository,
    private val gameId: Long
) : ViewModel() {
    val uiState: StateFlow<GameUiState> = combine(
        repository.observeGame(gameId),
        repository.observePlayers(gameId),
        repository.observeRounds(gameId),
        repository.observeScores(gameId)
    ) { game, players, rounds, scores ->
        buildUiState(game, players, rounds, scores)
    }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Lazily, GameUiState())

    private val _gameDeleted = MutableStateFlow(false)
    val gameDeleted: StateFlow<Boolean> = _gameDeleted.asStateFlow()

    fun addRound(scoresByPlayer: Map<Long, Int>) {
        viewModelScope.launch {
            val currentState = uiState.value
            val scoreMap = currentState.players.associate { player ->
                if (currentState.outPlayers.contains(player.id)) {
                    player.id to null
                } else {
                    player.id to scoresByPlayer[player.id]
                }
            }
            repository.addRound(gameId, scoreMap)
        }
    }

    fun undoLastRound() {
        viewModelScope.launch {
            repository.undoLastRound(gameId)
        }
    }

    fun deleteGame() {
        viewModelScope.launch {
            repository.deleteGame(gameId)
            _gameDeleted.value = true
        }
    }

    fun onDeleteHandled() {
        _gameDeleted.value = false
    }

    private fun buildUiState(
        game: GameEntity?,
        players: List<PlayerEntity>,
        rounds: List<RoundEntity>,
        scores: List<RoundScoreEntity>
    ): GameUiState {
        val sortedRounds = rounds.sortedBy { it.roundIndex }
        val scoresByRound = scores.groupBy { it.roundId }.mapValues { entry ->
            entry.value.associate { it.playerId to it.score }
        }
        val totals = mutableMapOf<Long, Int>()
        scores.forEach { score ->
            val value = score.score ?: 0
            totals[score.playerId] = (totals[score.playerId] ?: 0) + value
        }
        players.forEach { player ->
            totals.putIfAbsent(player.id, 0)
        }
        val outLimit = game?.outLimit ?: 201
        val outPlayers = totals.filterValues { it >= outLimit }.keys
        val activePlayers = players.filterNot { outPlayers.contains(it.id) }
        val winner = if (players.size >= 2 && activePlayers.size == 1) activePlayers.first() else null
        return GameUiState(
            game = game,
            players = players,
            rounds = sortedRounds,
            scoresByRound = scoresByRound,
            totals = totals,
            outPlayers = outPlayers,
            winner = winner,
            isGameOver = winner != null
        )
    }
}

class GameViewModelFactory(
    private val repository: GameRepository,
    private val gameId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository, gameId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
