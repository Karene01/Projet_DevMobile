package com.example.gymquest.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.time.LocalDate

class GameRepository(
    private val dataStore: DataStore<Preferences>,
    private val today: () -> LocalDate = LocalDate::now,
) {
    private val key = stringPreferencesKey("game_state")
    private val json = Json { ignoreUnknownKeys = true }

    val state: Flow<GameState> = dataStore.data.map { read(it) }

    suspend fun update(transform: (GameState) -> GameState) {
        dataStore.edit { prefs -> prefs[key] = json.encodeToString(transform(read(prefs))) }
    }

    private fun read(prefs: Preferences): GameState {
        val saved = prefs[key]?.let { json.decodeFromString<GameState>(it) } ?: GameState()
        return saved.renewedFor(today())
    }
}
