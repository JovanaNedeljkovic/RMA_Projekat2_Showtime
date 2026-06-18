package com.example.myapplication.presentation.movies

import com.example.myapplication.domain.model.MovieDetails

data class MovieDetailsState(
    val isLoading: Boolean = false,
    val movie: MovieDetails? = null,
    val isFavorite: Boolean = false,
    val isWatchlisted: Boolean = false,
    val isUpdatingFavorite: Boolean = false,
    val isUpdatingWatchlist: Boolean = false,
    val message: String? = null,
    val error: String? = null
)