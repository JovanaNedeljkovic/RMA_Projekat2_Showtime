package com.example.myapplication.core.session

import com.example.myapplication.core.datastore.TokenStorage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class SessionManager(
    private val tokenStorage: TokenStorage
) {
    private val _sessionExpired = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1
    )

    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    suspend fun notifySessionExpired() {
        tokenStorage.clearToken()
        _sessionExpired.emit(Unit)
    }
}