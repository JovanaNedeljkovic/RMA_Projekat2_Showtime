package com.example.myapplication.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.repository.MoviesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: MoviesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MovieCollectionState())
    val state: StateFlow<MovieCollectionState> = _state.asStateFlow()

    init {
        observeFavorites()
        syncFavorites()
    }

    fun syncFavorites() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                repository.syncFavorites()
                _state.value = _state.value.copy(
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Greška pri sinhronizaciji Favorite liste."
                )
            }
        }
    }

    fun removeFavorite(movieId: String) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(
                    movieId = movieId,
                    shouldBeFavorite = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Greška pri uklanjanju filma."
                )
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.observeFavorites().collect { movies ->
                _state.value = _state.value.copy(
                    movies = movies
                )
            }
        }
    }
}