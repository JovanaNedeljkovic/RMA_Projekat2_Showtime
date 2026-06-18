package com.example.myapplication.domain.quiz

import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.model.QuizActorData
import com.example.myapplication.domain.model.QuizAnswer
import com.example.myapplication.domain.model.QuizQuestion
import com.example.myapplication.domain.model.QuizQuestionType
import kotlin.random.Random

object QuizQuestionGenerator {

    private const val QUESTION_COUNT = 10
    private const val ANSWER_COUNT = 4
    private const val MAX_PER_TYPE = 4

    fun generateQuestions(
        movies: List<Movie>,
        actorData: List<QuizActorData>
    ): List<QuizQuestion> {
        val usableMovies = movies
            .filter { movie ->
                movie.posterPath.isNotBlank() && movie.title.isNotBlank()
            }
            .distinctBy { movie ->
                movie.id
            }

        if (usableMovies.size < 10) {
            return emptyList()
        }

        val actorDataByMovieId = actorData.associateBy { it.movieId }
        val allActorNames = actorData
            .flatMap { it.actorNames }
            .distinct()
            .filter { it.isNotBlank() }

        val shuffledMovies = usableMovies.shuffled()
        val usedImages = mutableSetOf<String>()
        val questions = mutableListOf<QuizQuestion>()

        val typeCounts = mutableMapOf(
            QuizQuestionType.GUESS_MOVIE to 0,
            QuizQuestionType.GUESS_YEAR to 0,
            QuizQuestionType.GUESS_LEAD_ACTOR to 0
        )

        for (movie in shuffledMovies) {
            if (questions.size >= QUESTION_COUNT) {
                break
            }

            if (usedImages.contains(movie.posterPath)) {
                continue
            }

            val candidateTypes = QuizQuestionType.entries
                .filter { type ->
                    (typeCounts[type] ?: 0) < MAX_PER_TYPE
                }
                .shuffled()

            var createdQuestion: QuizQuestion? = null
            var selectedType: QuizQuestionType? = null

            for (type in candidateTypes) {
                val question = when (type) {
                    QuizQuestionType.GUESS_MOVIE -> {
                        createGuessMovieQuestion(
                            movie = movie,
                            pool = usableMovies
                        )
                    }

                    QuizQuestionType.GUESS_YEAR -> {
                        createGuessYearQuestion(
                            movie = movie
                        )
                    }

                    QuizQuestionType.GUESS_LEAD_ACTOR -> {
                        createGuessLeadActorQuestion(
                            movie = movie,
                            actorData = actorDataByMovieId[movie.id],
                            allActorNames = allActorNames
                        )
                    }
                }

                if (question != null) {
                    createdQuestion = question
                    selectedType = type
                    break
                }
            }

            if (createdQuestion != null && selectedType != null) {
                questions.add(createdQuestion)
                usedImages.add(movie.posterPath)
                typeCounts[selectedType] = (typeCounts[selectedType] ?: 0) + 1
            }
        }

        return questions
    }

    private fun createGuessMovieQuestion(
        movie: Movie,
        pool: List<Movie>
    ): QuizQuestion? {
        val wrongAnswers = pool
            .filter { otherMovie ->
                otherMovie.id != movie.id
            }
            .shuffled()
            .take(ANSWER_COUNT - 1)

        if (wrongAnswers.size < ANSWER_COUNT - 1) {
            return null
        }

        val answers = buildList {
            add(
                QuizAnswer(
                    id = movie.id,
                    text = movie.title,
                    isCorrect = true
                )
            )

            wrongAnswers.forEach { wrongMovie ->
                add(
                    QuizAnswer(
                        id = wrongMovie.id,
                        text = wrongMovie.title,
                        isCorrect = false
                    )
                )
            }
        }.shuffled()

        return QuizQuestion(
            id = "guess_movie_${movie.id}",
            type = QuizQuestionType.GUESS_MOVIE,
            title = "Koji je ovo film?",
            imagePath = movie.posterPath,
            answers = answers
        )
    }

    private fun createGuessYearQuestion(
        movie: Movie
    ): QuizQuestion? {
        val correctYear = extractYear(movie.releaseDate) ?: return null

        val wrongYears = mutableSetOf<Int>()

        while (wrongYears.size < ANSWER_COUNT - 1) {
            val offset = Random.nextInt(1, 11)
            val sign = if (Random.nextBoolean()) 1 else -1
            val wrongYear = correctYear + offset * sign

            if (wrongYear > 1880 && wrongYear != correctYear) {
                wrongYears.add(wrongYear)
            }
        }

        val answers = buildList {
            add(
                QuizAnswer(
                    id = correctYear.toString(),
                    text = correctYear.toString(),
                    isCorrect = true
                )
            )

            wrongYears.forEach { year ->
                add(
                    QuizAnswer(
                        id = year.toString(),
                        text = year.toString(),
                        isCorrect = false
                    )
                )
            }
        }.shuffled()

        return QuizQuestion(
            id = "guess_year_${movie.id}",
            type = QuizQuestionType.GUESS_YEAR,
            title = "Koje godine je izašao film: ${movie.title}?",
            imagePath = movie.posterPath,
            answers = answers
        )
    }

    private fun createGuessLeadActorQuestion(
        movie: Movie,
        actorData: QuizActorData?,
        allActorNames: List<String>
    ): QuizQuestion? {
        val correctActor = actorData
            ?.actorNames
            ?.filter { it.isNotBlank() }
            ?.take(3)
            ?.randomOrNull()
            ?: return null

        val wrongActors = allActorNames
            .filter { actorName ->
                actorName != correctActor && !actorData.actorNames.contains(actorName)
            }
            .shuffled()
            .take(ANSWER_COUNT - 1)

        if (wrongActors.size < ANSWER_COUNT - 1) {
            return null
        }

        val answers = buildList {
            add(
                QuizAnswer(
                    id = correctActor,
                    text = correctActor,
                    isCorrect = true
                )
            )

            wrongActors.forEach { wrongActor ->
                add(
                    QuizAnswer(
                        id = wrongActor,
                        text = wrongActor,
                        isCorrect = false
                    )
                )
            }
        }.shuffled()

        return QuizQuestion(
            id = "guess_actor_${movie.id}",
            type = QuizQuestionType.GUESS_LEAD_ACTOR,
            title = "Ko glumi u filmu: ${movie.title}?",
            imagePath = movie.posterPath,
            answers = answers
        )
    }

    private fun extractYear(releaseDate: String): Int? {
        return releaseDate.take(4).toIntOrNull()
    }
}