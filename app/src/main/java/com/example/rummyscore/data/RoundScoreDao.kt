package com.example.rummyscore.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoundScoreDao {
    @Insert
    suspend fun insertScores(scores: List<RoundScoreEntity>)

    @Query(
        "SELECT rs.* FROM round_scores rs " +
            "INNER JOIN rounds r ON r.id = rs.roundId " +
            "WHERE r.gameId = :gameId"
    )
    fun observeScoresForGame(gameId: Long): Flow<List<RoundScoreEntity>>

    @Query(
        "SELECT rs.* FROM round_scores rs " +
            "INNER JOIN rounds r ON r.id = rs.roundId " +
            "WHERE r.gameId = :gameId"
    )
    suspend fun getScoresForGame(gameId: Long): List<RoundScoreEntity>
}
