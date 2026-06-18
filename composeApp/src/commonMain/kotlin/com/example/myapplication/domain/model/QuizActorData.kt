package com.example.myapplication.domain.model

data class QuizActorData(
    val movieId: String,
    val movieTitle: String,
    val imagePath: String,
    val actorNames: List<String>
)