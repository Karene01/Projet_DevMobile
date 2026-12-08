package com.example.gymquest.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WgerWebService {
    @GET("exerciseinfo/")
    suspend fun getExercises(
        @Query("limit") limit: Int = 40,
        @Query("offset") offset: Int = 0,
        @Query("category") category: Int? = null,
    ): ExercisePage

    @GET("exerciseinfo/{id}/")
    suspend fun getExercise(@Path("id") id: Int): Exercise
}
