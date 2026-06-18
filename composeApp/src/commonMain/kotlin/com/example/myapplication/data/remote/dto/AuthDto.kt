package com.example.myapplication.data.remote.dto

import com.example.myapplication.domain.model.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val username: String,
    val password: String
)

@Serializable
data class SignupRequestDto(
    @SerialName("full_name")
    val fullName: String,
    val username: String,
    val password: String
)

@Serializable
data class AuthResponseDto(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("expires_in")
    val expiresIn: Long,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    @SerialName("full_name")
    val fullName: String
) {
    fun toDomain(): User {
        return User(
            id = id,
            username = username,
            fullName = fullName
        )
    }
}