package com.example.gymquest

import com.example.gymquest.data.Category
import com.example.gymquest.data.Exercise
import com.example.gymquest.data.ExerciseImage
import com.example.gymquest.data.ExercisePage
import com.example.gymquest.data.Stat
import com.example.gymquest.data.Translation
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `prefers the french translation then english`() {
        val exercise = Exercise(
            id = 1,
            category = Category(10, "Abs"),
            translations = listOf(Translation("Bauchpresse", 1), Translation("Crunch", 2), Translation("Crunch FR", 12)),
        )
        assertEquals("Crunch FR", exercise.name)
        assertEquals("Crunch", exercise.copy(translations = exercise.translations.dropLast(1)).name)
        assertEquals("Exercice #1", exercise.copy(translations = emptyList()).name)
    }

    @Test
    fun `main image is chosen and missing image is null`() {
        val exercise = Exercise(
            id = 1,
            category = Category(8, "Arms"),
            images = listOf(ExerciseImage("a.png"), ExerciseImage("main.png", isMain = true)),
        )
        assertEquals("main.png", exercise.imageUrl)
        assertNull(exercise.copy(images = emptyList()).imageUrl)
    }

    @Test
    fun `category gives the trained stat`() {
        assertEquals(Stat.VITESSE, Exercise(1, Category(15, "Cardio")).stat)
        assertEquals(Stat.ENDURANCE, Exercise(1, Category(9, "Legs")).stat)
        assertEquals(Stat.FORCE, Exercise(1, Category(11, "Chest")).stat)
    }

    @Test
    fun `parses a wger api response`() {
        val body = """
            {"count": 1, "next": null, "results": [{
                "id": 31, "uuid": "x",
                "category": {"id": 11, "name": "Chest"},
                "images": [{"id": 3, "image": "https://wger.de/media/a.png", "is_main": true}],
                "translations": [{"id": 5, "name": "Bench Press", "language": 2, "description": "<p>Push</p>"}]
            }]}
        """.trimIndent()
        val exercise = json.decodeFromString<ExercisePage>(body).results.single()
        assertEquals("Bench Press", exercise.name)
        assertEquals("https://wger.de/media/a.png", exercise.imageUrl)
        assertEquals(Stat.FORCE, exercise.stat)
    }
}
