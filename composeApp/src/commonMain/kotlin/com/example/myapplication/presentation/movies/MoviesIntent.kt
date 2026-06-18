package com.example.myapplication.presentation.movies

sealed interface MoviesIntent {
    data object LoadMovies : MoviesIntent
    data object RefreshMovies : MoviesIntent
}