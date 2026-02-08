package com.example.rummyscore.data

import androidx.room.withTransaction

class GameRepository(private val database: AppDatabase) {
    private val gameDao = database.gameDao()
    private val playerDao = database.playerDao()
    private val roundDao = database.roundDao()
    private val roundScoreDao = database.roundScoreDao()

    fun observeGames() = gameDao.observeGames()

    fun observeGame(gameId: Long) = gameDao.observeGame(gameId)

    fun observePlayers(gameId: Long) = playerDao.observePlayers(gameId)

    fun observeRounds(gameId: Long) = roundDao.observeRounds(gameId)

    fun observeScores(gameId: Long) = roundScoreDao.observeScoresForGame(gameId)

    suspend fun createGame(name: String?, outLimit: Int, playerNames: List<String>): Long {
        val trimmedName = name?.trim().orEmpty().ifBlank { "Rummy Game" }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val gameId = gameDao.insertGame(
                GameEntity(
                    name = trimmedName,
                    outLimit = outLimit,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val players = playerNames.map { playerName ->
                PlayerEntity(
                    gameId = gameId,
                    name = playerName.trim(),
                    createdAt = now
                )
            }
            playerDao.insertPlayers(players)
            gameId
        }
    }

    suspend fun addRound(gameId: Long, scoresByPlayer: Map<Long, Int?>) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val nextIndex = (roundDao.getMaxRoundIndex(gameId) ?: 0) + 1
            val roundId = roundDao.insertRound(
                RoundEntity(
                    gameId = gameId,
                    roundIndex = nextIndex,
                    createdAt = now
                )
            )
            val scores = scoresByPlayer.map { (playerId, score) ->
                RoundScoreEntity(
                    roundId = roundId,
                    playerId = playerId,
                    score = score
                )
            }
            roundScoreDao.insertScores(scores)
            val game = gameDao.getGame(gameId) ?: return@withTransaction
            gameDao.updateGame(game.copy(updatedAt = now))
        }
    }

    suspend fun undoLastRound(gameId: Long) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val lastRound = roundDao.getLastRound(gameId) ?: return@withTransaction
            roundDao.deleteRound(lastRound)
            val game = gameDao.getGame(gameId) ?: return@withTransaction
            gameDao.updateGame(game.copy(updatedAt = now, isCompleted = false))
        }
    }

    suspend fun deleteGame(gameId: Long) {
        gameDao.deleteGame(gameId)
    }

    suspend fun createSampleGame(): Long {
        val gameId = createGame(
            name = "Sample Rummy Game",
            outLimit = 201,
            playerNames = listOf("A", "B", "C", "D")
        )
        val players = playerDao.getPlayers(gameId).associateBy { it.name }
        val round1 = mapOf(
            players.getValue("A").id to 0,
            players.getValue("B").id to 34,
            players.getValue("C").id to 56,
            players.getValue("D").id to 72
        )
        addRound(gameId, round1)
        val round2 = mapOf(
            players.getValue("A").id to 45,
            players.getValue("B").id to 0,
            players.getValue("C").id to 80,
            players.getValue("D").id to 60
        )
        addRound(gameId, round2)
        return gameId
    }
}
