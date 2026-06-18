package com.example.myapplication.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AuthEffect>()
    val effect: SharedFlow<AuthEffect> = _effect.asSharedFlow()

    private val usernameRegex = Regex("^[a-zA-Z0-9_]{3,}$")

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.FullNameChanged -> {
                _state.value = _state.value.copy(
                    fullName = intent.value,
                    error = null
                )
            }

            is AuthIntent.UsernameChanged -> {
                _state.value = _state.value.copy(
                    username = intent.value,
                    error = null
                )
            }

            is AuthIntent.PasswordChanged -> {
                _state.value = _state.value.copy(
                    password = intent.value,
                    error = null
                )
            }

            AuthIntent.LoginClicked -> login()
            AuthIntent.SignupClicked -> signup()
            AuthIntent.CheckSession -> checkSession()
            AuthIntent.LogoutClicked -> logout()
        }
    }

    private fun checkSession() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isCheckingSession = true,
                error = null
            )

            try {
                val user = authRepository.getCurrentUser()

                if (user != null) {
                    _effect.emit(AuthEffect.NavigateToMain)
                    return@launch
                }

                _state.value = _state.value.copy(
                    isCheckingSession = false,
                    error = null
                )
            } catch (_: Exception) {
                authRepository.logout()

                _state.value = _state.value.copy(
                    isCheckingSession = false,
                    error = null
                )
            }
        }
    }

    private fun login() {
        val username = state.value.username.trim()
        val password = state.value.password

        val validationError = validateLogin(
            username = username,
            password = password
        )

        if (validationError != null) {
            _state.value = _state.value.copy(
                error = validationError
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                authRepository.login(
                    username = username,
                    password = password
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    error = null
                )

                _effect.emit(AuthEffect.NavigateToMain)
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Prijava nije uspela. Proverite korisničko ime i lozinku."
                )
            }
        }
    }

    private fun signup() {
        val fullName = state.value.fullName.trim()
        val username = state.value.username.trim()
        val password = state.value.password

        val validationError = validateSignup(
            fullName = fullName,
            username = username,
            password = password
        )

        if (validationError != null) {
            _state.value = _state.value.copy(
                error = validationError
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                authRepository.signup(
                    fullName = fullName,
                    username = username,
                    password = password
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    error = null
                )

                _effect.emit(AuthEffect.NavigateToMain)
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Korisničko ime je već zauzeto ili registracija nije uspela. Pokušajte drugo korisničko ime."
                )
            }
        }
    }

    private fun validateLogin(
        username: String,
        password: String
    ): String? {
        if (username.isBlank() || password.isBlank()) {
            return "Unesite korisničko ime i lozinku."
        }

        if (!username.matches(usernameRegex)) {
            return "Korisničko ime mora imati najmanje 3 karaktera i sme da sadrži samo slova, cifre i donju crtu."
        }

        if (password.length < 8) {
            return "Lozinka mora imati najmanje 8 karaktera."
        }

        return null
    }

    private fun validateSignup(
        fullName: String,
        username: String,
        password: String
    ): String? {
        if (fullName.isBlank() || username.isBlank() || password.isBlank()) {
            return "Sva polja su obavezna."
        }

        if (!username.matches(usernameRegex)) {
            return "Korisničko ime mora imati najmanje 3 karaktera i sme da sadrži samo slova, cifre i donju crtu."
        }

        if (password.length < 8) {
            return "Lozinka mora imati najmanje 8 karaktera."
        }

        return null
    }

    private fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _effect.emit(AuthEffect.NavigateToAuth)
        }
    }
}