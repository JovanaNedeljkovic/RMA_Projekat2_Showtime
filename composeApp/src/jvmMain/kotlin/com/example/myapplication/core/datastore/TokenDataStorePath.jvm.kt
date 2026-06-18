package com.example.myapplication.core.datastore

import java.io.File

actual fun getTokenDataStorePath(): String {
    val appDir = File(System.getProperty("user.home"), ".showtime")

    if (!appDir.exists()) {
        appDir.mkdirs()
    }

    return File(appDir, "showtime_token.preferences_pb").absolutePath
}