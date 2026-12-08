package com.example.gymquest.data

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

const val XP_PER_LEVEL = 500
const val BASE_STAT = 10

@Serializable
enum class Stat(val label: String) {
    FORCE("Force"),
    VITESSE("Vitesse"),
    ENDURANCE("Endurance"),
}

@Serializable
enum class HeroClass(val label: String, val description: String, val bonusStat: Stat) {
    GUERRIER("Guerrier", "Musculation", Stat.FORCE),
    ASSASSIN("Assassin", "Sprint et explosivité", Stat.VITESSE),
    RODEUR("Rôdeur", "Cardio et endurance", Stat.ENDURANCE);

    fun xpFor(quest: Quest): Int =
        if (quest.stat == bonusStat) (quest.xp * 1.1).roundToInt() else quest.xp
}

enum class Difficulty(val label: String, val factor: Int) {
    FACILE("Facile", 1),
    NORMAL("Normal", 2),
    DIFFICILE("Difficile", 3),
}

fun questXp(sets: Int, reps: Int, difficulty: Difficulty): Int = sets * reps * difficulty.factor

@Serializable
data class Quest(
    val id: String,
    val title: String,
    val xp: Int,
    val stat: Stat,
    val detail: String = "",
    val done: Boolean = false,
)

@Serializable
data class HistoryEntry(
    val title: String,
    val xp: Int,
    val day: Long,
    val stat: Stat? = null,
    val questId: String? = null,
)

@Serializable
data class GameState(
    val heroName: String = "",
    val heroClass: HeroClass? = null,
    val quests: List<Quest> = defaultQuests,
    val history: List<HistoryEntry> = emptyList(),
    val claimedChallenges: Set<String> = emptySet(),
    val lastResetDay: Long = 0,
) {
    val totalXp: Int get() = history.sumOf { it.xp }
    val level: Int get() = totalXp / XP_PER_LEVEL + 1
    val xpInLevel: Int get() = totalXp % XP_PER_LEVEL
    val completions: List<HistoryEntry> get() = history.filter { it.stat != null }
    val activeDays: Set<Long> get() = completions.map { it.day }.toSet()

    fun statValue(stat: Stat): Int = BASE_STAT + completions.filter { it.stat == stat }.sumOf { it.xp } / 10

    fun streak(today: LocalDate): Int {
        val days = activeDays
        var day = today.toEpochDay()
        if (day !in days) day--
        var count = 0
        while (day in days) {
            count++
            day--
        }
        return count
    }

    fun renewedFor(today: LocalDate): GameState =
        if (lastResetDay == today.toEpochDay()) this
        else copy(quests = quests.map { it.copy(done = false) }, lastResetDay = today.toEpochDay())

    fun withHero(name: String, heroClass: HeroClass): GameState = copy(heroName = name.trim(), heroClass = heroClass)

    fun addQuest(quest: Quest): GameState = copy(quests = quests + quest)

    fun deleteQuest(id: String): GameState = copy(quests = quests.filterNot { it.id == id })

    fun toggleQuest(id: String, today: LocalDate): GameState {
        val quest = quests.find { it.id == id } ?: return this
        val updatedQuests = quests.map { if (it.id == id) it.copy(done = !it.done) else it }
        if (quest.done) {
            val index = history.indexOfLast { it.questId == id && it.day == today.toEpochDay() }
            return copy(quests = updatedQuests, history = history.filterIndexed { i, _ -> i != index })
        }
        val entry = HistoryEntry(
            title = quest.title,
            xp = heroClass?.xpFor(quest) ?: quest.xp,
            day = today.toEpochDay(),
            stat = quest.stat,
            questId = quest.id,
        )
        return copy(quests = updatedQuests, history = history + entry).withChallengeRewards(today)
    }

    fun challengeProgress(challenge: Challenge, today: LocalDate): Int {
        val start = challenge.period.start(today).toEpochDay()
        return challenge.progress(completions.filter { it.day >= start }).coerceAtMost(challenge.target)
    }

    fun isClaimed(challenge: Challenge, today: LocalDate): Boolean = challenge.key(today) in claimedChallenges

    private fun withChallengeRewards(today: LocalDate): GameState =
        challenges
            .filter { challengeProgress(it, today) >= it.target && !isClaimed(it, today) }
            .fold(this) { state, challenge ->
                state.copy(
                    history = state.history + HistoryEntry("Défi : ${challenge.title}", challenge.reward, today.toEpochDay()),
                    claimedChallenges = state.claimedChallenges + challenge.key(today),
                )
            }

    companion object {
        val defaultQuests = listOf(
            Quest("pompes", "Faire 30 pompes", 50, Stat.FORCE, "3 × 10 répétitions"),
            Quest("course", "Courir 3 km", 150, Stat.VITESSE, "Course à pied"),
            Quest("gainage", "Faire 2 min de gainage", 100, Stat.ENDURANCE, "2 × 60 secondes"),
        )
    }
}

enum class Period(val label: String) {
    DAY("Aujourd'hui"),
    WEEK("Cette semaine"),
    MONTH("Ce mois-ci");

    fun start(today: LocalDate): LocalDate = when (this) {
        DAY -> today
        WEEK -> today.with(DayOfWeek.MONDAY)
        MONTH -> today.withDayOfMonth(1)
    }
}

class Challenge(
    val id: String,
    val title: String,
    val target: Int,
    val reward: Int,
    val period: Period,
    val progress: (List<HistoryEntry>) -> Int,
) {
    fun key(today: LocalDate): String = "$id-${period.start(today)}"
}

val challenges = listOf(
    Challenge("day-3", "Terminer 3 quêtes", 3, 100, Period.DAY) { it.size },
    Challenge("day-all", "Une quête de chaque statistique", 3, 150, Period.DAY) { list -> list.mapNotNull { it.stat }.distinct().size },
    Challenge("week-days", "S'entraîner 3 jours", 3, 200, Period.WEEK) { list -> list.map { it.day }.distinct().size },
    Challenge("week-10", "Terminer 10 quêtes", 10, 500, Period.WEEK) { it.size },
    Challenge("month-30", "Terminer 30 quêtes", 30, 1000, Period.MONTH) { it.size },
)

class Achievement(val title: String, val description: String, val isUnlocked: (GameState) -> Boolean)

val achievements = listOf(
    Achievement("Premier pas", "Terminer 1 quête") { it.completions.isNotEmpty() },
    Achievement("Guerrier", "Terminer 10 quêtes") { it.completions.size >= 10 },
    Achievement("Infatigable", "Terminer 50 quêtes") { it.completions.size >= 50 },
    Achievement("Polyvalent", "Une quête de chaque statistique") { state -> state.completions.mapNotNull { it.stat }.distinct().size == Stat.entries.size },
    Achievement("Défi relevé", "Réussir un défi") { it.claimedChallenges.isNotEmpty() },
    Achievement("Discipline", "7 jours actifs") { it.activeDays.size >= 7 },
    Achievement("Titan", "Atteindre le niveau 10") { it.level >= 10 },
    Achievement("Légende", "Atteindre le niveau 20") { it.level >= 20 },
)
