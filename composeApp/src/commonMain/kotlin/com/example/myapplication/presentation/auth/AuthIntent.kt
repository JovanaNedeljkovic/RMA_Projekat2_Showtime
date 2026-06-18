package com.example.myapplication.presentation.auth

sealed interface AuthIntent {
    data class FullNameChanged(val value: String) : AuthIntent
    data class UsernameChanged(val value: String) : AuthIntent
    data class PasswordChanged(val value: String) : AuthIntent
    data object LoginClicked : AuthIntent
    data object SignupClicked : AuthIntent
    data object CheckSession : AuthIntent
    data object LogoutClicked : AuthIntent
}