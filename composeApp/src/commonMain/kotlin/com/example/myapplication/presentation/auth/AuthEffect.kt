package com.example.myapplication.presentation.auth

sealed interface AuthEffect {
    data object NavigateToMain : AuthEffect
    data object NavigateToAuth : AuthEffect
}