package com.example.myapplication.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MoviesResponse(
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalItems: Int = 0,
    val totalPages: Int = 0,
    val items: List<MovieDto> = emptyList()
)