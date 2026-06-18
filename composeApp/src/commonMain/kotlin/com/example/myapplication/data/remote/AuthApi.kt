package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.AuthResponseDto
import com.example.myapplication.data.remote.dto.LoginRequestDto
import com.example.myapplication.data.remote.dto.SignupRequestDto
import com.example.myapplication.data.remote.dto.UserDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): AuthResponseDto

    @POST("auth/signup")
    suspend fun signup(
        @Body request: SignupRequestDto
    ): AuthResponseDto

    @GET("me")
    suspend fun getMe(
        @Header("Authorization") authorization: String
    ): UserDto
}