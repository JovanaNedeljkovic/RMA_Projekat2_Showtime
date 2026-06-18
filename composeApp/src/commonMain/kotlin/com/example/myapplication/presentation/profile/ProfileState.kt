package com.example.myapplication.presentation.profile

import com.example.myapplication.domain.model.User

data class ProfileState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val favoriteCount: Int = 0,
    val watchlistCount: Int = 0,
    val bestQuizScore: Double = 0.0,
    val quizPlayCount: Int = 0
)