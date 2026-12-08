package com.example.gymquest.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val LANGUAGE_FRENCH = 12
private const val LANGUAGE_ENGLISH = 2

@Serializable
data class ExercisePage(val results: List<Exercise> = emptyList())

@Serializable
data class Exercise(
    val id: Int,
    val category: Category,
    val images: List<ExerciseImage> = emptyList(),
    val translations: List<Translation> = emptyList(),
) {
    private val translation: Translation?
        get() = translations.firstOrNull { it.language == LANGUAGE_FRENCH }
            ?: translations.firstOrNull { it.language == LANGUAGE_ENGLISH }
            ?: translations.firstOrNull()

    val name: String get() = translation?.name ?: "Exercice #$id"
    val description: String get() = translation?.description.orEmpty()
    val imageUrl: String? get() = (images.firstOrNull { it.isMain } ?: images.firstOrNull())?.image

    val stat: Stat
        get() = when (category.name) {
            "Cardio" -> Stat.VITESSE
            "Abs", "Calves", "Legs" -> Stat.ENDURANCE
            else -> Stat.FORCE
        }
}

@Serializable
data class Category(val id: Int, val name: String) {
    val label: String get() = categoryLabels[id] ?: name
}

val categoryLabels = mapOf(
    10 to "Abdos",
    8 to "Bras",
    12 to "Dos",
    14 to "Mollets",
    15 to "Cardio",
    11 to "Pectoraux",
    9 to "Jambes",
    13 to "Épaules",
)

@Serializable
data class ExerciseImage(
    val image: String,
    @SerialName("is_main") val isMain: Boolean = false,
)

@Serializable
data class Translation(
    val name: String,
    val language: Int,
    val description: String = "",
)
