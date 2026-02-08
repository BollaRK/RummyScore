package com.example.rummyscore.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rummyscore.data.PlayerEntity
import com.example.rummyscore.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddRound by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.game?.name ?: "Game") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.undoLastRound() },
                        enabled = uiState.rounds.isNotEmpty()
                    ) {
                        Icon(imageVector = Icons.Default.Undo, contentDescription = "Undo last round")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete game")
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                if (uiState.isGameOver) {
                    Text("Game finished. You can review the history below.")
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.undoLastRound() },
                        enabled = uiState.rounds.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Undo Last Round")
                    }
                    Button(
                        onClick = { showAddRound = true },
                        enabled = !uiState.isGameOver && uiState.players.size >= 2,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add Round")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (uiState.game == null) {
                Text("Loading game...")
                return@Column
            }
            Text(
                text = "OUT limit: ${uiState.game.outLimit}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (uiState.winner != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "\uD83C\uDFC6 Winner: ${uiState.winner.name}",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (uiState.players.isEmpty()) {
                Text("No players found.")
                return@Column
            }
            if (uiState.rounds.isEmpty()) {
                Text("No rounds yet. Tap Add Round to start scoring.")
                Spacer(modifier = Modifier.height(8.dp))
            }
            val verticalScroll = rememberScrollState()
            val horizontalScroll = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(verticalScroll)
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(horizontalScroll)
                ) {
                    RoundIndexColumn(roundCount = uiState.rounds.size)
                    uiState.players.forEach { player ->
                        PlayerScoreColumn(
                            player = player,
                            totals = uiState.totals[player.id] ?: 0,
                            rounds = uiState.rounds.map { round ->
                                uiState.scoresByRound[round.id]?.get(player.id)
                            },
                            isOut = uiState.outPlayers.contains(player.id)
                        )
                    }
                }
            }
        }
    }

    if (showAddRound) {
        AddRoundDialog(
            players = uiState.players,
            outPlayers = uiState.outPlayers,
            onDismiss = { showAddRound = false },
            onSave = { scores ->
                viewModel.addRound(scores)
                showAddRound = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete game?") },
            text = { Text("This will remove the game and all scores.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteGame()
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RoundIndexColumn(roundCount: Int) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .padding(end = 8.dp)
    ) {
        Text(
            text = "Round",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        repeat(roundCount) { index ->
            Text(text = "#${index + 1}")
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PlayerScoreColumn(
    player: PlayerEntity,
    totals: Int,
    rounds: List<Int?>,
    isOut: Boolean
) {
    val statusText = if (isOut) "OUT" else "IN"
    val statusColor = if (isOut) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
    Column(
        modifier = Modifier
            .width(140.dp)
            .padding(end = 12.dp)
            .alpha(if (isOut) 0.5f else 1f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp)
    ) {
        Text(text = player.name, style = MaterialTheme.typography.titleSmall)
        Text(text = "Total: $totals", fontWeight = FontWeight.Bold)
        Text(text = statusText, color = statusColor)
        Spacer(modifier = Modifier.height(8.dp))
        rounds.forEach { score ->
            Text(text = score?.toString() ?: "-", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun AddRoundDialog(
    players: List<PlayerEntity>,
    outPlayers: Set<Long>,
    onDismiss: () -> Unit,
    onSave: (Map<Long, Int>) -> Unit
) {
    val scoreInputs = remember { mutableStateMapOf<Long, String>() }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val activePlayers = players.filterNot { outPlayers.contains(it.id) }

    LaunchedEffect(players, outPlayers) {
        scoreInputs.clear()
        activePlayers.forEach { player -> scoreInputs[player.id] = "" }
        errorMessage = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Round Scores") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                activePlayers.forEach { player ->
                    OutlinedTextField(
                        value = scoreInputs[player.id] ?: "",
                        onValueChange = { value ->
                            scoreInputs[player.id] = value.filter { it.isDigit() }
                            errorMessage = null
                        },
                        label = { Text("${player.name} score") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                players.filter { outPlayers.contains(it.id) }.forEach { player ->
                    OutlinedTextField(
                        value = "-",
                        onValueChange = {},
                        enabled = false,
                        label = { Text("${player.name} (OUT)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val missingInput = activePlayers.any { scoreInputs[it.id].isNullOrBlank() }
                    val invalidInput = activePlayers.any { (scoreInputs[it.id]?.toIntOrNull() ?: -1) < 0 }
                    val zeroCount = activePlayers.count { scoreInputs[it.id]?.toIntOrNull() == 0 }
                    when {
                        missingInput || invalidInput ->
                            errorMessage = "Enter a non-negative score for each IN player."
                        zeroCount == 0 ->
                            errorMessage = "At least one player must score 0."
                        else -> {
                            val scores = activePlayers.associate { player ->
                                player.id to (scoreInputs[player.id]?.toIntOrNull() ?: 0)
                            }
                            onSave(scores)
                        }
                    }
                }
            ) {
                Text("Save Round")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
