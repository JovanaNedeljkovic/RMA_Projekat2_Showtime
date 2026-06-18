package com.example.myapplication.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File

actual fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val appDir = File(System.getProperty("user.home"), ".showtime")

    if (!appDir.exists()) {
        appDir.mkdirs()
    }

    val dbFile = File(appDir, "showtime_database.db")

    return Room.databaseBuilder<AppDatabase>(
        name = dbFile.absolutePath
    )
}