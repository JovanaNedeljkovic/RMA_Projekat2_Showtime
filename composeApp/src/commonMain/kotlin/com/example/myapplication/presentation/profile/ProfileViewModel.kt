package com.example.myapplication.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.domain.repository.MoviesRepository
import com.example.myapplication.domain.repository.QuizRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val moviesRepository: MoviesRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ProfileEffect>()
    val effect: SharedFlow<ProfileEffect> = _effect.asSharedFlow()

    init {
        observeCounts()
        observeQuizStats()
        onIntent(ProfileIntent.LoadProfile)
    }

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.LoadProfile -> loadProfile()
            ProfileIntent.LogoutClicked -> logout()
        }
    }

    private fun observeCounts() {
        viewModelScope.launch {
            moviesRepository.observeFavoriteCount().collect { count ->
                _state.value = _state.value.copy(
                    favoriteCount = count
                )
            }
        }

        viewModelScope.launch {
            moviesRepository.observeWatchlistCount().collect { count ->
                _state.value = _state.value.copy(
                    watchlistCount = count
                )
            }
        }
    }

    private fun observeQuizStats() {
        viewModelScope.launch {
            quizRepository.observeStats().collect { stats ->
                _state.value = _state.value.copy(
                    bestQuizScore = stats.bestScore,
                    quizPlayCount = stats.playCount
                )
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                moviesRepository.syncFavorites()
                moviesRepository.syncWatchlist()

                val user = authRepository.getCurrentUser()

                if (user == null) {
                    authRepository.logout()
                    moviesRepository.clearUserLists()
                    _effect.emit(ProfileEffect.NavigateToAuth)
                    return@launch
                }

                _state.value = _state.value.copy(
                    isLoading = false,
                    user = user,
                    error = null
                )
            } catch (e: Exception) {
                authRepository.logout()
                moviesRepository.clearUserLists()

                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Sesija je istekla. Prijavite se ponovo."
                )

                _effect.emit(ProfileEffect.NavigateToAuth)
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            moviesRepository.clearUserLists()
            authRepository.logout()
            _effect.emit(ProfileEffect.NavigateToAuth)
        }
    }
}