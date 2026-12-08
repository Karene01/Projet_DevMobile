package com.example.gymquest

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.gymquest.data.GameRepository

private val Context.dataStore by preferencesDataStore(name = "gymquest")

class GymQuestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        gameRepository = GameRepository(dataStore)
    }

    companion object {
        lateinit var gameRepository: GameRepository
            private set
    }
}
