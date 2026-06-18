package com.example.myapplication.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.QuizAnswer
import com.example.myapplication.domain.quiz.QuizQuestionGenerator
import com.example.myapplication.domain.repository.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.round

class QuizViewModel(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _state = MutableStateFlow(QuizState())
    val state: StateFlow<QuizState> = _state.asStateFlow()

    private var timerJob: Job? = null

    init {
        startQuiz()
    }

    fun startQuiz() {
        viewModelScope.launch {
            timerJob?.cancel()

            _state.value = QuizState(
                isLoading = true
            )

            try {
                val pool = quizRepository.getQuizPool()

                if (pool.size < 10) {
                    _state.value = QuizState(
                        isLoading = false,
                        error = "Browse the catalog first to populate your quiz pool."
                    )
                    return@launch
                }

                val actorData = quizRepository.getActorDataForQuiz(pool)

                val questions = QuizQuestionGenerator.generateQuestions(
                    movies = pool,
                    actorData = actorData
                )

                if (questions.size < 10) {
                    _state.value = QuizState(
                        isLoading = false,
                        error = "Nema dovoljno podataka za stabilan kviz. Otvorite katalog i pokušajte ponovo."
                    )
                    return@launch
                }

                _state.value = QuizState(
                    isLoading = false,
                    questions = questions.take(10),
                    timeLeftSeconds = 60
                )

                startTimer()
            } catch (e: Exception) {
                _state.value = QuizState(
                    isLoading = false,
                    error = e.message ?: "Greška pri pokretanju kviza."
                )
            }
        }
    }

    fun selectAnswer(answer: QuizAnswer) {
        val currentState = _state.value

        if (
            currentState.isFinished ||
            currentState.showAnswerResult ||
            currentState.selectedAnswerId != null
        ) {
            return
        }

        val newCorrect = if (answer.isCorrect) {
            currentState.correctAnswers + 1
        } else {
            currentState.correctAnswers
        }

        val newIncorrect = if (!answer.isCorrect) {
            currentState.incorrectAnswers + 1
        } else {
            currentState.incorrectAnswers
        }

        _state.value = currentState.copy(
            selectedAnswerId = answer.id,
            showAnswerResult = true,
            correctAnswers = newCorrect,
            incorrectAnswers = newIncorrect
        )

        viewModelScope.launch {
            delay(850)
            moveToNextQuestion()
        }
    }

    fun abandonQuiz() {
        timerJob?.cancel()

        _state.value = QuizState(
            error = "Quiz abandoned. Progress was not saved."
        )
    }

    private fun moveToNextQuestion() {
        val currentState = _state.value

        val isLastQuestion = currentState.currentQuestionIndex >= currentState.questions.lastIndex

        if (isLastQuestion) {
            finishQuiz()
            return
        }

        _state.value = currentState.copy(
            currentQuestionIndex = currentState.currentQuestionIndex + 1,
            selectedAnswerId = null,
            showAnswerResult = false
        )
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (_state.value.timeLeftSeconds > 0 && !_state.value.isFinished) {
                delay(1000)

                val currentState = _state.value

                if (!currentState.isFinished) {
                    _state.value = currentState.copy(
                        timeLeftSeconds = currentState.timeLeftSeconds - 1
                    )
                }
            }

            if (!_state.value.isFinished) {
                finishQuiz()
            }
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()

        val currentState = _state.value
        val usedTime = 60 - currentState.timeLeftSeconds
        val unanswered = 10 - currentState.correctAnswers - currentState.incorrectAnswers
        val finalIncorrect = currentState.incorrectAnswers + unanswered

        val score = calculateScore(
            correctAnswers = currentState.correctAnswers,
            remainingTimeSeconds = currentState.timeLeftSeconds
        )

        _state.value = currentState.copy(
            isFinished = true,
            incorrectAnswers = finalIncorrect,
            score = score
        )

        viewModelScope.launch {
            quizRepository.saveQuizResult(
                score = score,
                correctAnswers = currentState.correctAnswers,
                incorrectAnswers = finalIncorrect,
                usedTimeSeconds = usedTime
            )
        }
    }

    private fun calculateScore(
        correctAnswers: Int,
        remainingTimeSeconds: Int
    ): Double {
        val rawScore = correctAnswers * (9.0 + remainingTimeSeconds / 60.0)
        val limitedScore = rawScore.coerceAtMost(100.0)

        return round(limitedScore * 100.0) / 100.0
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}