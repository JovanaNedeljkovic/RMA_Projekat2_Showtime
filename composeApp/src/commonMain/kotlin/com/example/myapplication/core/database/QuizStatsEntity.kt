package com.example.myapplication.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.QuizStats

@Entity(tableName = "quiz_stats")
data class QuizStatsEntity(
    @PrimaryKey
    val id: Int = 1,
    val bestScore: Double,
    val playCount: Int,
    val lastScore: Double,
    val lastCorrectAnswers: Int,
    val lastIncorrectAnswers: Int,
    val lastUsedTimeSeconds: Int
)

fun QuizStatsEntity.toDomain(): QuizStats {
    return QuizStats(
        bestScore = bestScore,
        playCount = playCount,
        lastScore = lastScore,
        lastCorrectAnswers = lastCorrectAnswers,
        lastIncorrectAnswers = lastIncorrectAnswers,
        lastUsedTimeSeconds = lastUsedTimeSeconds
    )
}

fun QuizStats.toEntity(): QuizStatsEntity {
    return QuizStatsEntity(
        id = 1,
        bestScore = bestScore,
        playCount = playCount,
        lastScore = lastScore,
        lastCorrectAnswers = lastCorrectAnswers,
        lastIncorrectAnswers = lastIncorrectAnswers,
        lastUsedTimeSeconds = lastUsedTimeSeconds
    )
}