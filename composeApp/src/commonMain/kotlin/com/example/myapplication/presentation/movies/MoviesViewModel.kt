package com.example.myapplication.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.repository.MoviesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MoviesViewModel(
    private val repository: MoviesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MoviesState())
    val state: StateFlow<MoviesState> = _state.asStateFlow()

    private var observeJob: Job? = null

    private var allMovies: List<Movie> = emptyList()

    private var currentQuery: String = ""
    private var currentGenre: String = ""
    private var currentMinRating: Double = 0.0
    private var currentYearFrom: Int? = null
    private var currentYearTo: Int? = null
    private var sortByRatingDescending: Boolean = false

    init {
        observeMovies()
        syncMovies()
    }

    fun onIntent(intent: MoviesIntent) {
        when (intent) {
            MoviesIntent.LoadMovies -> syncMovies()
            MoviesIntent.RefreshMovies -> syncMovies()
        }
    }

    fun applyFilter(
        query: String,
        genre: String,
        minRating: Double?,
        yearFrom: Int?,
        yearTo: Int?
    ) {
        currentQuery = query.trim()
        currentGenre = genre.trim()
        currentMinRating = minRating ?: 0.0
        currentYearFrom = yearFrom
        currentYearTo = yearTo

        applyFiltersToState()
    }

    fun resetFilters() {
        currentQuery = ""
        currentGenre = ""
        currentMinRating = 0.0
        currentYearFrom = null
        currentYearTo = null
        sortByRatingDescending = false

        applyFiltersToState()
    }

    fun sortByRatingDescending() {
        sortByRatingDescending = true
        applyFiltersToState()
    }

    private fun observeMovies() {
        observeJob?.cancel()

        observeJob = viewModelScope.launch {
            repository.observeMovies(
                query = "",
                minRating = 0.0
            ).collect { movies ->
                allMovies = movies

                _state.value = _state.value.copy(
                    isLoading = false
                )

                applyFiltersToState()
            }
        }
    }

    private fun applyFiltersToState() {
        var filteredMovies = allMovies.filter { movie ->
            val matchesTitle = movie.title.contains(
                other = currentQuery,
                ignoreCase = true
            )

            val matchesGenre = movie.description.contains(
                other = currentGenre,
                ignoreCase = true
            )

            val matchesRating = movie.rating >= currentMinRating

            val movieYear = extractYear(movie.releaseDate)

            val matchesYearFrom = currentYearFrom?.let { from ->
                movieYear != null && movieYear >= from
            } ?: true

            val matchesYearTo = currentYearTo?.let { to ->
                movieYear != null && movieYear <= to
            } ?: true

            matchesTitle &&
                    matchesGenre &&
                    matchesRating &&
                    matchesYearFrom &&
                    matchesYearTo
        }

        if (sortByRatingDescending) {
            filteredMovies = filteredMovies.sortedByDescending { movie ->
                movie.rating
            }
        }

        _state.value = _state.value.copy(
            movies = filteredMovies,
            isLoading = false
        )
    }

    private fun extractYear(releaseDate: String): Int? {
        return releaseDate
            .take(4)
            .toIntOrNull()
    }

    private fun syncMovies() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                repository.syncPopularMovies()

                _state.value = _state.value.copy(
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Došlo je do greške prilikom sinhronizacije filmova."
                )
            }
        }
    }
}