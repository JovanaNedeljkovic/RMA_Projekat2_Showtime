package com.example.myapplication.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Query("SELECT * FROM quiz_stats WHERE id = 1 LIMIT 1")
    fun observeStats(): Flow<QuizStatsEntity?>

    @Query("SELECT * FROM quiz_stats WHERE id = 1 LIMIT 1")
    suspend fun getStats(): QuizStatsEntity?

    @Upsert
    suspend fun upsertStats(stats: QuizStatsEntity)
}