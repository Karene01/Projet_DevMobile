package com.example.gymquest.data

class ExerciseRepository(private val webService: WgerWebService = Api.wgerWebService) {
    suspend fun getExercises(category: Int? = null): List<Exercise> =
        webService.getExercises(category = category).results.sortedByDescending { it.imageUrl != null }

    suspend fun getExercise(id: Int): Exercise = webService.getExercise(id)
}
