package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val tokenFlow: Flow<String?>

    suspend fun login(
        username: String,
        password: String
    ): User

    suspend fun signup(
        fullName: String,
        username: String,
        password: String
    ): User

    suspend fun getCurrentUser(): User?

    suspend fun logout()
}