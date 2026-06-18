package com.example.myapplication.presentation.library

import com.example.myapplication.domain.model.Movie

data class MovieCollectionState(
    val isLoading: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val error: String? = null
)