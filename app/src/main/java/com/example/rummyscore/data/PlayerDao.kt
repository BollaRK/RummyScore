package com.example.rummyscore.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Insert
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Query("SELECT * FROM players WHERE gameId = :gameId ORDER BY createdAt ASC")
    fun observePlayers(gameId: Long): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE gameId = :gameId ORDER BY createdAt ASC")
    suspend fun getPlayers(gameId: Long): List<PlayerEntity>
}
