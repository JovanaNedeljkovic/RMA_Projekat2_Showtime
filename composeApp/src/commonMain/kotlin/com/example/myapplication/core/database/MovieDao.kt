package com.example.myapplication.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    @Query("SELECT * FROM movies ORDER BY rating DESC")
    fun observeMovies(): Flow<List<MovieEntity>>

    @Query(
        """
        SELECT * FROM movies
        WHERE title LIKE '%' || :query || '%'
        AND rating >= :minRating
        ORDER BY rating DESC
        """
    )
    fun observeFilteredMovies(
        query: String,
        minRating: Double
    ): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isFavorite = 1 ORDER BY lastSyncedAt DESC")
    fun observeFavorites(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isWatchlisted = 1 ORDER BY lastSyncedAt DESC")
    fun observeWatchlist(): Flow<List<MovieEntity>>

    @Query("SELECT COUNT(*) FROM movies WHERE isFavorite = 1")
    fun observeFavoriteCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM movies WHERE isWatchlisted = 1")
    fun observeWatchlistCount(): Flow<Int>

    @Query("SELECT * FROM movies WHERE posterPath != '' ORDER BY rating DESC LIMIT :limit")
    suspend fun getQuizPool(limit: Int): List<MovieEntity>

    @Query("SELECT id FROM movies WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<String>

    @Query("SELECT id FROM movies WHERE isWatchlisted = 1")
    suspend fun getWatchlistIds(): List<String>

    @Query("SELECT isFavorite FROM movies WHERE id = :movieId LIMIT 1")
    suspend fun isFavorite(movieId: String): Boolean?

    @Query("SELECT isWatchlisted FROM movies WHERE id = :movieId LIMIT 1")
    suspend fun isWatchlisted(movieId: String): Boolean?

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE id = :movieId")
    suspend fun updateFavorite(
        movieId: String,
        isFavorite: Boolean
    )

    @Query("UPDATE movies SET isWatchlisted = :isWatchlisted WHERE id = :movieId")
    suspend fun updateWatchlist(
        movieId: String,
        isWatchlisted: Boolean
    )

    @Query("UPDATE movies SET isFavorite = 0")
    suspend fun clearFavoriteFlags()

    @Query("UPDATE movies SET isWatchlisted = 0")
    suspend fun clearWatchlistFlags()

    @Query("UPDATE movies SET isFavorite = 0, isWatchlisted = 0")
    suspend fun clearUserLists()

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun getMovieById(id: String): MovieEntity?

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun countMovies(): Int

    @Upsert
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Query("DELETE FROM movies")
    suspend fun clearMovies()
}