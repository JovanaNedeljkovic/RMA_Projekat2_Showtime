package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.model.QuizActorData
import com.example.myapplication.domain.model.QuizStats
import kotlinx.coroutines.flow.Flow

interface QuizRepository {

    fun observeStats(): Flow<QuizStats>

    suspend fun getQuizPool(): List<Movie>

    suspend fun getActorDataForQuiz(
        movies: List<Movie>
    ): List<QuizActorData>

    suspend fun saveQuizResult(
        score: Double,
        correctAnswers: Int,
        incorrectAnswers: Int,
        usedTimeSeconds: Int
    )
}