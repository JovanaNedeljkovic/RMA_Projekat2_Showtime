package com.example.myapplication.domain.model

enum class QuizQuestionType {
    GUESS_MOVIE,
    GUESS_YEAR,
    GUESS_LEAD_ACTOR
}

data class QuizAnswer(
    val id: String,
    val text: String,
    val isCorrect: Boolean
)

data class QuizQuestion(
    val id: String,
    val type: QuizQuestionType,
    val title: String,
    val imagePath: String,
    val answers: List<QuizAnswer>
)