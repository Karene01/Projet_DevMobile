package com.example.gymquest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymquest.data.GameRepository
import com.example.gymquest.data.GameState
import com.example.gymquest.data.HeroClass
import com.example.gymquest.data.Quest
import com.example.gymquest.data.Stat
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class GameViewModel(
    private val repository: GameRepository = GymQuestApplication.gameRepository,
) : ViewModel() {
    val state: StateFlow<GameState?> = repository.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun update(transform: (GameState) -> GameState) {
        viewModelScope.launch { repository.update(transform) }
    }

    fun chooseHero(name: String, heroClass: HeroClass) = update { it.withHero(name, heroClass) }

    fun changeClass() = update { it.copy(heroClass = null) }

    fun toggle(quest: Quest) = update { it.toggleQuest(quest.id, LocalDate.now()) }

    fun delete(quest: Quest) = update { it.deleteQuest(quest.id) }

    fun addQuest(title: String, xp: Int, stat: Stat, detail: String = "") {
        if (title.isBlank() || xp <= 0) return
        update { it.addQuest(Quest(UUID.randomUUID().toString(), title.trim(), xp, stat, detail)) }
    }
}
