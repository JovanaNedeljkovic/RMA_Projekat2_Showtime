package com.example.myapplication.domain.model

data class QuizStats(
    val bestScore: Double = 0.0,
    val playCount: Int = 0,
    val lastScore: Double = 0.0,
    val lastCorrectAnswers: Int = 0,
    val lastIncorrectAnswers: Int = 0,
    val lastUsedTimeSeconds: Int = 0
)