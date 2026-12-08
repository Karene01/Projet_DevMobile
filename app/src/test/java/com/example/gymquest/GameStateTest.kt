package com.example.gymquest

import com.example.gymquest.data.BASE_STAT
import com.example.gymquest.data.Difficulty
import com.example.gymquest.data.GameState
import com.example.gymquest.data.HeroClass
import com.example.gymquest.data.HistoryEntry
import com.example.gymquest.data.Quest
import com.example.gymquest.data.Stat
import com.example.gymquest.data.achievements
import com.example.gymquest.data.challenges
import com.example.gymquest.data.questXp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GameStateTest {
    private val today = LocalDate.of(2026, 12, 8)

    private fun quest(id: String, xp: Int, stat: Stat) = Quest(id, id, xp, stat)

    @Test
    fun `a new hero starts at level 1 with base stats`() {
        val state = GameState()
        assertEquals(1, state.level)
        assertEquals(0, state.totalXp)
        Stat.entries.forEach { assertEquals(BASE_STAT, state.statValue(it)) }
    }

    @Test
    fun `completing a quest gives xp and stats`() {
        val state = GameState(quests = listOf(quest("q", 300, Stat.VITESSE))).toggleQuest("q", today)
        assertTrue(state.quests.single().done)
        assertEquals(300, state.totalXp)
        assertEquals(BASE_STAT + 30, state.statValue(Stat.VITESSE))
    }

    @Test
    fun `class bonus gives 10 percent more xp on its stat`() {
        val state = GameState(heroClass = HeroClass.GUERRIER, quests = listOf(quest("f", 100, Stat.FORCE), quest("v", 100, Stat.VITESSE)))
            .toggleQuest("f", today)
            .toggleQuest("v", today)
        assertEquals(listOf(110, 100), state.history.map { it.xp })
    }

    @Test
    fun `unchecking a quest removes its xp`() {
        val state = GameState(quests = listOf(quest("q", 50, Stat.FORCE)))
            .toggleQuest("q", today)
            .toggleQuest("q", today)
        assertFalse(state.quests.single().done)
        assertEquals(0, state.totalXp)
    }

    @Test
    fun `deleting a completed quest keeps its xp`() {
        val state = GameState(quests = listOf(quest("q", 50, Stat.FORCE)))
            .toggleQuest("q", today)
            .deleteQuest("q")
        assertTrue(state.quests.isEmpty())
        assertEquals(50, state.totalXp)
    }

    @Test
    fun `quests are renewed on a new day`() {
        val state = GameState(quests = listOf(quest("q", 50, Stat.FORCE)), lastResetDay = today.toEpochDay())
            .toggleQuest("q", today)
        assertTrue(state.renewedFor(today).quests.single().done)
        val tomorrow = state.renewedFor(today.plusDays(1))
        assertFalse(tomorrow.quests.single().done)
        assertEquals(50, tomorrow.totalXp)
    }

    @Test
    fun `daily challenges are rewarded once`() {
        val quests = listOf(quest("f", 10, Stat.FORCE), quest("v", 10, Stat.VITESSE), quest("e", 10, Stat.ENDURANCE))
        val state = GameState(quests = quests)
            .toggleQuest("f", today)
            .toggleQuest("v", today)
            .toggleQuest("e", today)
            .toggleQuest("e", today)
            .toggleQuest("e", today)
        val threeQuests = challenges.first { it.id == "day-3" }
        val allStats = challenges.first { it.id == "day-all" }
        assertTrue(state.isClaimed(threeQuests, today))
        assertTrue(state.isClaimed(allStats, today))
        assertEquals(30 + threeQuests.reward + allStats.reward, state.totalXp)
    }

    @Test
    fun `streak counts consecutive active days`() {
        val history = listOf(0L, 1L, 2L, 4L).map { HistoryEntry("q", 10, today.minusDays(it).toEpochDay(), Stat.FORCE) }
        assertEquals(3, GameState(history = history).streak(today))
        assertEquals(2, GameState(history = history.drop(1)).streak(today))
        assertEquals(0, GameState().streak(today))
    }

    @Test
    fun `achievements unlock from progress`() {
        val firstStep = achievements.first { it.title == "Premier pas" }
        val titan = achievements.first { it.title == "Titan" }
        val state = GameState(history = listOf(HistoryEntry("q", 4600, today.toEpochDay(), Stat.FORCE)))
        assertFalse(firstStep.isUnlocked(GameState()))
        assertTrue(firstStep.isUnlocked(state))
        assertTrue(titan.isUnlocked(state))
    }

    @Test
    fun `quest xp depends on sets reps and difficulty`() {
        assertEquals(30, questXp(3, 10, Difficulty.FACILE))
        assertEquals(60, questXp(3, 10, Difficulty.NORMAL))
        assertEquals(90, questXp(3, 10, Difficulty.DIFFICILE))
    }
}
