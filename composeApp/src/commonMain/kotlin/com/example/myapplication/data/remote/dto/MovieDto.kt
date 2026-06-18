package com.example.myapplication.data.remote.dto

import com.example.myapplication.domain.model.CastMember
import com.example.myapplication.domain.model.Movie
import com.example.myapplication.domain.model.MovieDetails
import kotlinx.serialization.Serializable

@Serializable
data class GenreDto(
    val id: Int,
    val name: String
)

@Serializable
data class MovieDto(
    val imdbId: String,
    val title: String,
    val year: Int? = null,
    val imdbRating: Double? = null,
    val imdbVotes: Int? = null,
    val posterPath: String? = null,
    val genres: List<GenreDto> = emptyList()
) {
    fun toDomain(): Movie {
        return Movie(
            id = imdbId,
            title = title,
            posterPath = posterPath.orEmpty(),
            description = genres.joinToString(", ") { it.name },
            releaseDate = year?.toString().orEmpty(),
            rating = imdbRating ?: 0.0
        )
    }
}

@Serializable
data class MovieDetailsDto(
    val imdbId: String,
    val tmdbId: Int? = null,
    val title: String,
    val originalTitle: String? = null,
    val overview: String? = null,
    val tagline: String? = null,
    val releaseDate: String? = null,
    val year: Int? = null,
    val runtime: Int? = null,
    val budget: Long? = null,
    val revenue: Long? = null,
    val languageCode: String? = null,
    val popularity: Double? = null,
    val imdbRating: Double? = null,
    val imdbVotes: Int? = null,
    val tmdbRating: Double? = null,
    val tmdbVotes: Int? = null,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val homepage: String? = null,
    val genres: List<GenreDto> = emptyList()
) {
    fun toDomain(cast: List<CastMember>): MovieDetails {
        return MovieDetails(
            id = imdbId,
            title = title,
            originalTitle = originalTitle.orEmpty(),
            overview = overview.orEmpty(),
            tagline = tagline.orEmpty(),
            releaseDate = releaseDate.orEmpty(),
            year = year,
            runtime = runtime,
            imdbRating = imdbRating,
            tmdbRating = tmdbRating,
            posterPath = posterPath.orEmpty(),
            backdropPath = backdropPath.orEmpty(),
            genres = genres.map { it.name },
            cast = cast
        )
    }
}

@Serializable
data class CastMemberDto(
    val imdbId: String,
    val name: String,
    val professions: String? = null,
    val department: String? = null,
    val profilePath: String? = null
) {
    fun toDomain(): CastMember {
        return CastMember(
            id = imdbId,
            name = name,
            department = department.orEmpty(),
            profilePath = profilePath.orEmpty()
        )
    }
}

@Serializable
data class CastResponseDto(
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalItems: Int = 0,
    val totalPages: Int = 0,
    val items: List<CastMemberDto> = emptyList()
)