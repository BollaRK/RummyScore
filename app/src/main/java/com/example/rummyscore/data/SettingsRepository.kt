package com.example.rummyscore.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val defaultOutLimitKey = intPreferencesKey("default_out_limit")

    val defaultOutLimit: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[defaultOutLimitKey] ?: 201
    }

    suspend fun setDefaultOutLimit(value: Int) {
        context.dataStore.edit { prefs ->
            prefs[defaultOutLimitKey] = value
        }
    }
}
