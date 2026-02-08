package com.example.rummyscore.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val outLimit: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val isCompleted: Boolean = false
)
