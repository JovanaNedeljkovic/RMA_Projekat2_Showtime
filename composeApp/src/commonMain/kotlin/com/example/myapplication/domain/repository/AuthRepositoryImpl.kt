package com.example.myapplication.data.repository

import com.example.myapplication.core.datastore.TokenStorage
import com.example.myapplication.data.remote.AuthApi
import com.example.myapplication.data.remote.dto.LoginRequestDto
import com.example.myapplication.data.remote.dto.SignupRequestDto
import com.example.myapplication.domain.model.User
import com.example.myapplication.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override val tokenFlow: Flow<String?> = tokenStorage.tokenFlow

    override suspend fun login(
        username: String,
        password: String
    ): User {
        val response = authApi.login(
            request = LoginRequestDto(
                username = username,
                password = password
            )
        )

        tokenStorage.saveToken(response.accessToken)

        return response.user.toDomain()
    }

    override suspend fun signup(
        fullName: String,
        username: String,
        password: String
    ): User {
        val response = authApi.signup(
            request = SignupRequestDto(
                fullName = fullName,
                username = username,
                password = password
            )
        )

        tokenStorage.saveToken(response.accessToken)

        return response.user.toDomain()
    }

    override suspend fun getCurrentUser(): User? {
        val token = tokenStorage.tokenFlow.first()

        if (token.isNullOrBlank()) {
            return null
        }

        return authApi.getMe(
            authorization = "Bearer $token"
        ).toDomain()
    }

    override suspend fun logout() {
        tokenStorage.clearToken()
    }
}