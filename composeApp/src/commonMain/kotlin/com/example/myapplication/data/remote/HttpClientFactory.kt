package com.example.myapplication.data.remote

import com.example.myapplication.core.session.SessionManager
import io.ktor.client.HttpClient

expect object HttpClientFactory {
    fun create(
        sessionManager: SessionManager
    ): HttpClient
}