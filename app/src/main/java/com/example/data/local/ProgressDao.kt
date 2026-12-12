package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM learned_items")
    fun observeAllLearnedItems(): Flow<List<LearnedItemEntity>>

    @Query("SELECT itemKey FROM learned_items WHERE module = :module")
    fun observeLearnedKeysByModule(module: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markLearned(item: LearnedItemEntity)

    @Query("SELECT * FROM game_scores ORDER BY playedAt DESC")
    fun observeGameScores(): Flow<List<GameScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameScore(score: GameScoreEntity)

    @Query("SELECT COALESCE(SUM(starsEarned), 0) FROM game_scores")
    fun observeGameStars(): Flow<Int>

    @Query("DELETE FROM learned_items")
    suspend fun clearLearnedItems()

    @Query("DELETE FROM game_scores")
    suspend fun clearGameScores()
}
