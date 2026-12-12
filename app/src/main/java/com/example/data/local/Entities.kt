package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learned_items")
data class LearnedItemEntity(
    @PrimaryKey val itemKey: String,
    val module: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameType: String,
    val difficulty: String,
    val score: Int,
    val totalQuestions: Int,
    val starsEarned: Int,
    val playedAt: Long = System.currentTimeMillis()
)

object ProgressModules {
    const val ENGLISH_ALPHABET = "english_alphabet"
    const val HINDI_SWAR = "hindi_swar"
    const val HINDI_VYANJAN = "hindi_vyanjan"
    const val NUMBERS = "numbers"
    const val TABLES = "tables"
    const val WORLD_KNOWLEDGE = "world_knowledge"
    const val TRACING = "tracing"
}
