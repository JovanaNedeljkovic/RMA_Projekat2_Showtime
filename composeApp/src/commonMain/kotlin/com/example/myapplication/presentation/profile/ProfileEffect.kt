package com.example.myapplication.presentation.profile

sealed interface ProfileEffect {
    data object NavigateToAuth : ProfileEffect
}