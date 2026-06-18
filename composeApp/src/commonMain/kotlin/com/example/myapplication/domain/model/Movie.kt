package com.example.myapplication.domain.model

data class Movie(
    val id: String,
    val title: String,
    val posterPath: String,
    val description: String,
    val releaseDate: String,
    val rating: Double
)