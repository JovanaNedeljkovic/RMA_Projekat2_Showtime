package com.example.myapplication.presentation.quiz

import com.example.myapplication.domain.model.QuizQuestion

data class QuizState(
    val isLoading: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswerId: String? = null,
    val showAnswerResult: Boolean = false,
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
    val timeLeftSeconds: Int = 60,
    val isFinished: Boolean = false,
    val score: Double = 0.0,
    val error: String? = null
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentQuestionIndex)

    val questionNumber: Int
        get() = currentQuestionIndex + 1
}