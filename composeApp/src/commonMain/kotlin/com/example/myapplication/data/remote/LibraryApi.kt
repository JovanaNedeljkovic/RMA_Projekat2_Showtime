package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.MovieDto
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path

interface LibraryApi {

    @GET("me/favorites")
    suspend fun getFavorites(
        @Header("Authorization") authorization: String
    ): List<MovieDto>

    @POST("me/favorites/{movie_id}")
    suspend fun addFavorite(
        @Header("Authorization") authorization: String,
        @Path("movie_id") movieId: String
    )

    @DELETE("me/favorites/{movie_id}")
    suspend fun removeFavorite(
        @Header("Authorization") authorization: String,
        @Path("movie_id") movieId: String
    )

    @GET("me/watchlist")
    suspend fun getWatchlist(
        @Header("Authorization") authorization: String
    ): List<MovieDto>

    @POST("me/watchlist/{movie_id}")
    suspend fun addToWatchlist(
        @Header("Authorization") authorization: String,
        @Path("movie_id") movieId: String
    )

    @DELETE("me/watchlist/{movie_id}")
    suspend fun removeFromWatchlist(
        @Header("Authorization") authorization: String,
        @Path("movie_id") movieId: String
    )
}