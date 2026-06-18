package com.example.myapplication.data.repository

import com.example.myapplication.core.database.MovieDao
import com.example.myapplication.core.database.toDomain
import com.example.myapplication.core.database.toEntity
import com.example.myapplication.core.datastore.TokenStorage
import com.example.myapplication.data.remote.LibraryApi
import com.example.myapplication.data.remote.MoviesApi
import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.model.MovieDetails
import com.example.myapplication.domain.repository.MoviesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class MoviesRepositoryImpl(
    private val api: MoviesApi,
    private val libraryApi: LibraryApi,
    private val movieDao: MovieDao,
    private val tokenStorage: TokenStorage
) : MoviesRepository {

    override fun observeMovies(
        query: String,
        minRating: Double
    ): Flow<List<Movie>> {
        return movieDao.observeFilteredMovies(
            query = query,
            minRating = minRating
        ).map { entities ->
            entities.map { entity ->
                entity.toDomain()
            }
        }
    }

    override fun observeFavorites(): Flow<List<Movie>> {
        return movieDao.observeFavorites().map { entities ->
            entities.map { entity ->
                entity.toDomain()
            }
        }
    }

    override fun observeWatchlist(): Flow<List<Movie>> {
        return movieDao.observeWatchlist().map { entities ->
            entities.map { entity ->
                entity.toDomain()
            }
        }
    }

    override fun observeFavoriteCount(): Flow<Int> {
        return movieDao.observeFavoriteCount()
    }

    override fun observeWatchlistCount(): Flow<Int> {
        return movieDao.observeWatchlistCount()
    }

    override suspend fun syncPopularMovies() {
        val favoriteIds = movieDao.getFavoriteIds().toSet()
        val watchlistIds = movieDao.getWatchlistIds().toSet()

        val movies = api.getMovies(
            page = 1,
            pageSize = 100,
            sortBy = "imdb_rating",
            sortOrder = "desc"
        ).items.map { dto ->
            dto.toDomain()
        }

        val now = currentTimeMillis()

        movieDao.upsertMovies(
            movies = movies.map { movie ->
                movie.toEntity(
                    lastSyncedAt = now,
                    isFavorite = favoriteIds.contains(movie.id),
                    isWatchlisted = watchlistIds.contains(movie.id)
                )
            }
        )
    }

    override suspend fun syncFavorites() {
        val token = requireToken()
        val watchlistIds = movieDao.getWatchlistIds().toSet()

        val favorites = libraryApi.getFavorites(
            authorization = "Bearer $token"
        ).map { dto ->
            dto.toDomain()
        }

        val now = currentTimeMillis()

        movieDao.clearFavoriteFlags()

        movieDao.upsertMovies(
            movies = favorites.map { movie ->
                movie.toEntity(
                    lastSyncedAt = now,
                    isFavorite = true,
                    isWatchlisted = watchlistIds.contains(movie.id)
                )
            }
        )
    }

    override suspend fun syncWatchlist() {
        val token = requireToken()
        val favoriteIds = movieDao.getFavoriteIds().toSet()

        val watchlist = libraryApi.getWatchlist(
            authorization = "Bearer $token"
        ).map { dto ->
            dto.toDomain()
        }

        val now = currentTimeMillis()

        movieDao.clearWatchlistFlags()

        movieDao.upsertMovies(
            movies = watchlist.map { movie ->
                movie.toEntity(
                    lastSyncedAt = now,
                    isFavorite = favoriteIds.contains(movie.id),
                    isWatchlisted = true
                )
            }
        )
    }

    override suspend fun getMovieDetails(id: String): MovieDetails {
        val details = api.getMovieDetails(id)

        val cast = api.getMovieCast(
            id = id,
            page = 1,
            pageSize = 10
        ).items.map { castDto ->
            castDto.toDomain()
        }

        return details.toDomain(cast = cast)
    }

    override suspend fun isFavorite(movieId: String): Boolean {
        return movieDao.isFavorite(movieId) ?: false
    }

    override suspend fun isWatchlisted(movieId: String): Boolean {
        return movieDao.isWatchlisted(movieId) ?: false
    }

    override suspend fun toggleFavorite(
        movieId: String,
        shouldBeFavorite: Boolean
    ) {
        val token = requireToken()
        val previousValue = movieDao.isFavorite(movieId) ?: false

        movieDao.updateFavorite(
            movieId = movieId,
            isFavorite = shouldBeFavorite
        )

        try {
            if (shouldBeFavorite) {
                libraryApi.addFavorite(
                    authorization = "Bearer $token",
                    movieId = movieId
                )
            } else {
                libraryApi.removeFavorite(
                    authorization = "Bearer $token",
                    movieId = movieId
                )
            }
        } catch (e: Exception) {
            movieDao.updateFavorite(
                movieId = movieId,
                isFavorite = previousValue
            )
            throw e
        }
    }

    override suspend fun toggleWatchlist(
        movieId: String,
        shouldBeWatchlisted: Boolean
    ) {
        val token = requireToken()
        val previousValue = movieDao.isWatchlisted(movieId) ?: false

        movieDao.updateWatchlist(
            movieId = movieId,
            isWatchlisted = shouldBeWatchlisted
        )

        try {
            if (shouldBeWatchlisted) {
                libraryApi.addToWatchlist(
                    authorization = "Bearer $token",
                    movieId = movieId
                )
            } else {
                libraryApi.removeFromWatchlist(
                    authorization = "Bearer $token",
                    movieId = movieId
                )
            }
        } catch (e: Exception) {
            movieDao.updateWatchlist(
                movieId = movieId,
                isWatchlisted = previousValue
            )
            throw e
        }
    }

    override suspend fun clearUserLists() {
        movieDao.clearUserLists()
    }

    private suspend fun requireToken(): String {
        val token = tokenStorage.tokenFlow.first()

        if (token.isNullOrBlank()) {
            error("Korisnik nije prijavljen.")
        }

        return token
    }

    @OptIn(ExperimentalTime::class)
    private fun currentTimeMillis(): Long {
        return Clock.System.now().toEpochMilliseconds()
    }
}