package com.example.rummyscore.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoundDao {
    @Insert
    suspend fun insertRound(round: RoundEntity): Long

    @Query("SELECT * FROM rounds WHERE gameId = :gameId ORDER BY roundIndex ASC")
    fun observeRounds(gameId: Long): Flow<List<RoundEntity>>

    @Query("SELECT MAX(roundIndex) FROM rounds WHERE gameId = :gameId")
    suspend fun getMaxRoundIndex(gameId: Long): Int?

    @Query("SELECT * FROM rounds WHERE gameId = :gameId ORDER BY roundIndex DESC LIMIT 1")
    suspend fun getLastRound(gameId: Long): RoundEntity?

    @Delete
    suspend fun deleteRound(round: RoundEntity)
}
