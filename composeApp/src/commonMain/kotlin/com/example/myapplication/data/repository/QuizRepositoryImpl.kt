package com.example.myapplication.data.repository

import com.example.myapplication.core.database.MovieDao
import com.example.myapplication.core.database.QuizDao
import com.example.myapplication.core.database.toDomain
import com.example.myapplication.core.database.toEntity
import com.example.myapplication.data.remote.MoviesApi
import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.model.QuizActorData
import com.example.myapplication.domain.model.QuizStats
import com.example.myapplication.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepositoryImpl(
    private val movieDao: MovieDao,
    private val quizDao: QuizDao,
    private val moviesApi: MoviesApi
) : QuizRepository {

    override fun observeStats(): Flow<QuizStats> {
        return quizDao.observeStats().map { entity ->
            entity?.toDomain() ?: QuizStats()
        }
    }

    override suspend fun getQuizPool(): List<Movie> {
        return movieDao.getQuizPool(limit = 100).map { entity ->
            entity.toDomain()
        }
    }

    override suspend fun getActorDataForQuiz(
        movies: List<Movie>
    ): List<QuizActorData> {
        return movies
            .shuffled()
            .take(30)
            .mapNotNull { movie ->
                try {
                    val details = moviesApi.getMovieDetails(movie.id)
                    val cast = moviesApi.getMovieCast(
                        id = movie.id,
                        page = 1,
                        pageSize = 8
                    ).items.map { it.toDomain() }

                    val actorNames = cast
                        .map { it.name }
                        .filter { it.isNotBlank() }
                        .distinct()

                    if (actorNames.isEmpty()) {
                        null
                    } else {
                        QuizActorData(
                            movieId = movie.id,
                            movieTitle = details.title,
                            imagePath = movie.posterPath,
                            actorNames = actorNames
                        )
                    }
                } catch (_: Exception) {
                    null
                }
            }
    }

    override suspend fun saveQuizResult(
        score: Double,
        correctAnswers: Int,
        incorrectAnswers: Int,
        usedTimeSeconds: Int
    ) {
        val oldStats = quizDao.getStats()?.toDomain() ?: QuizStats()

        val newStats = oldStats.copy(
            bestScore = maxOf(oldStats.bestScore, score),
            playCount = oldStats.playCount + 1,
            lastScore = score,
            lastCorrectAnswers = correctAnswers,
            lastIncorrectAnswers = incorrectAnswers,
            lastUsedTimeSeconds = usedTimeSeconds
        )

        quizDao.upsertStats(newStats.toEntity())
    }
}