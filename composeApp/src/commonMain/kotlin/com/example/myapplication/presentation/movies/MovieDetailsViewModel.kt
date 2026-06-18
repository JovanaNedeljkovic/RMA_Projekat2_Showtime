package com.example.myapplication.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.repository.MoviesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    private val movieId: String,
    private val repository: MoviesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MovieDetailsState())
    val state: StateFlow<MovieDetailsState> = _state.asStateFlow()

    init {
        loadMovie()
    }

    fun loadMovie() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                message = null
            )

            try {
                val movie = repository.getMovieDetails(movieId)
                val isFavorite = repository.isFavorite(movieId)
                val isWatchlisted = repository.isWatchlisted(movieId)

                _state.value = _state.value.copy(
                    isLoading = false,
                    movie = movie,
                    isFavorite = isFavorite,
                    isWatchlisted = isWatchlisted,
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Došlo je do greške prilikom učitavanja detalja filma."
                )
            }
        }
    }

    fun toggleFavorite() {
        val nextValue = !_state.value.isFavorite

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isFavorite = nextValue,
                isUpdatingFavorite = true,
                error = null,
                message = null
            )

            try {
                repository.toggleFavorite(
                    movieId = movieId,
                    shouldBeFavorite = nextValue
                )

                _state.value = _state.value.copy(
                    isUpdatingFavorite = false,
                    message = if (nextValue) {
                        "Film je dodat u omiljene filmove."
                    } else {
                        "Film je uklonjen iz omiljenih filmova."
                    }
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isFavorite = !nextValue,
                    isUpdatingFavorite = false,
                    error = "Došlo je do greške prilikom izmene omiljenih filmova."
                )
            }
        }
    }

    fun toggleWatchlist() {
        val nextValue = !_state.value.isWatchlisted

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isWatchlisted = nextValue,
                isUpdatingWatchlist = true,
                error = null,
                message = null
            )

            try {
                repository.toggleWatchlist(
                    movieId = movieId,
                    shouldBeWatchlisted = nextValue
                )

                _state.value = _state.value.copy(
                    isUpdatingWatchlist = false,
                    message = if (nextValue) {
                        "Film je dodat u listu za gledanje."
                    } else {
                        "Film je uklonjen iz liste za gledanje."
                    }
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isWatchlisted = !nextValue,
                    isUpdatingWatchlist = false,
                    error = "Došlo je do greške prilikom izmene liste za gledanje."
                )
            }
        }
    }
}