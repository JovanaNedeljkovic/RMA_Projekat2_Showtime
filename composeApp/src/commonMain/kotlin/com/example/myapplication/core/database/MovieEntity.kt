package com.example.myapplication.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.Movie

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val posterPath: String,
    val description: String,
    val releaseDate: String,
    val rating: Double,
    val lastSyncedAt: Long,
    val isFavorite: Boolean = false,
    val isWatchlisted: Boolean = false
)

fun MovieEntity.toDomain(): Movie {
    return Movie(
        id = id,
        title = title,
        posterPath = posterPath,
        description = description,
        releaseDate = releaseDate,
        rating = rating
    )
}

fun Movie.toEntity(
    lastSyncedAt: Long,
    isFavorite: Boolean = false,
    isWatchlisted: Boolean = false
): MovieEntity {
    return MovieEntity(
        id = id,
        title = title,
        posterPath = posterPath,
        description = description,
        releaseDate = releaseDate,
        rating = rating,
        lastSyncedAt = lastSyncedAt,
        isFavorite = isFavorite,
        isWatchlisted = isWatchlisted
    )
}