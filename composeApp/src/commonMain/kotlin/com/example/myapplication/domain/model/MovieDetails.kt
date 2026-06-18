package com.example.myapplication.domain.model

data class MovieDetails(
    val id: String,
    val title: String,
    val originalTitle: String,
    val overview: String,
    val tagline: String,
    val releaseDate: String,
    val year: Int?,
    val runtime: Int?,
    val imdbRating: Double?,
    val tmdbRating: Double?,
    val posterPath: String,
    val backdropPath: String,
    val genres: List<String>,
    val cast: List<CastMember>
)