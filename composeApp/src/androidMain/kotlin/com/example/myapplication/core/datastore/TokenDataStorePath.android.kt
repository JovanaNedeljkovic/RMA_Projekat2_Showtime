package com.example.myapplication.core.datastore

import com.example.myapplication.core.database.AndroidDatabaseContext

actual fun getTokenDataStorePath(): String {
    val context = AndroidDatabaseContext.requireContext()
    return context.filesDir
        .resolve("showtime_token.preferences_pb")
        .absolutePath
}