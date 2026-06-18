package com.example.myapplication.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

object AndroidDatabaseContext {

    private var context: Context? = null

    fun initialize(context: Context) {
        this.context = context.applicationContext
    }

    fun requireContext(): Context {
        return context ?: error("AndroidDatabaseContext nije inicijalizovan.")
    }
}

actual fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val appContext = AndroidDatabaseContext.requireContext()
    val dbFile = appContext.getDatabasePath("showtime_database.db")

    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}