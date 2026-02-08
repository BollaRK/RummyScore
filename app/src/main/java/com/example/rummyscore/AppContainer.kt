package com.example.rummyscore

import android.content.Context
import com.example.rummyscore.data.AppDatabase
import com.example.rummyscore.data.GameRepository
import com.example.rummyscore.data.SettingsRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)
    val gameRepository = GameRepository(database)
    val settingsRepository = SettingsRepository(context)
}
