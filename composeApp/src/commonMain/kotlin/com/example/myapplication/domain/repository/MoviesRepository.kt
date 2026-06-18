package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.model.MovieDetails
import kotlinx.coroutines.flow.Flow

interface MoviesRepository {

    fun observeMovies(
        query: String,
        minRating: Double
    ): Flow<List<Movie>>

    fun observeFavorites(): Flow<List<Movie>>

    fun observeWatchlist(): Flow<List<Movie>>

    fun observeFavoriteCount(): Flow<Int>

    fun observeWatchlistCount(): Flow<Int>

    suspend fun syncPopularMovies()

    suspend fun syncFavorites()

    suspend fun syncWatchlist()

    suspend fun getMovieDetails(id: String): MovieDetails

    suspend fun isFavorite(movieId: String): Boolean

    suspend fun isWatchlisted(movieId: String): Boolean

    suspend fun toggleFavorite(
        movieId: String,
        shouldBeFavorite: Boolean
    )

    suspend fun toggleWatchlist(
        movieId: String,
        shouldBeWatchlisted: Boolean
    )

    suspend fun clearUserLists()
}