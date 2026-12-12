package com.example.data.repository

import com.example.data.local.GameScoreEntity
import com.example.data.local.LanguagePreference
import com.example.data.local.LearnedItemEntity
import com.example.data.local.ParentSettings
import com.example.data.local.ProgressDao
import com.example.data.local.ProgressModules
import com.example.data.local.SettingsDataStore
import com.example.voice.EnglishAccent
import com.example.voice.SpeechSpeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ChildProgressSummary(
    val learnedKeys: Set<String> = emptySet(),
    val englishAlphabetsCount: Int = 0,
    val hindiSwarCount: Int = 0,
    val hindiVyanjanCount: Int = 0,
    val numbersCount: Int = 0,
    val tablesCount: Int = 0,
    val worldItemsCount: Int = 0,
    val tracedCount: Int = 0,
    val gamesPlayed: Int = 0,
    val totalQuizCorrect: Int = 0,
    val totalQuizQuestions: Int = 0,
    val totalStars: Int = 0,
    val recentGames: List<GameScoreEntity> = emptyList()
) {
    val hindiTotalCount: Int get() = hindiSwarCount + hindiVyanjanCount
    val averageQuizPercent: Int
        get() = if (totalQuizQuestions > 0) ((totalQuizCorrect * 100) / totalQuizQuestions) else 0
}

class LearningRepository(
    private val progressDao: ProgressDao,
    private val settingsDataStore: SettingsDataStore
) {
    val settingsFlow: Flow<ParentSettings> = settingsDataStore.settingsFlow

    val progressSummaryFlow: Flow<ChildProgressSummary> = combine(
        progressDao.observeAllLearnedItems(),
        progressDao.observeGameScores()
    ) { learnedList, gameScores ->
        val keys = learnedList.map { it.itemKey }.toSet()
        val byModule = learnedList.groupBy { it.module }
        val learningStars = learnedList.size // 1 star per newly mastered item
        val gameStars = gameScores.sumOf { it.starsEarned }
        ChildProgressSummary(
            learnedKeys = keys,
            englishAlphabetsCount = byModule[ProgressModules.ENGLISH_ALPHABET]?.size ?: 0,
            hindiSwarCount = byModule[ProgressModules.HINDI_SWAR]?.size ?: 0,
            hindiVyanjanCount = byModule[ProgressModules.HINDI_VYANJAN]?.size ?: 0,
            numbersCount = byModule[ProgressModules.NUMBERS]?.size ?: 0,
            tablesCount = byModule[ProgressModules.TABLES]?.size ?: 0,
            worldItemsCount = byModule[ProgressModules.WORLD_KNOWLEDGE]?.size ?: 0,
            tracedCount = byModule[ProgressModules.TRACING]?.size ?: 0,
            gamesPlayed = gameScores.size,
            totalQuizCorrect = gameScores.sumOf { it.score },
            totalQuizQuestions = gameScores.sumOf { it.totalQuestions },
            totalStars = learningStars + gameStars,
            recentGames = gameScores.take(10)
        )
    }

    suspend fun markItemLearned(module: String, rawId: String) {
        progressDao.markLearned(
            LearnedItemEntity(
                itemKey = "${module}_$rawId",
                module = module
            )
        )
    }

    suspend fun recordGameResult(
        gameType: String,
        difficulty: String,
        score: Int,
        totalQuestions: Int,
        starsEarned: Int
    ) {
        progressDao.insertGameScore(
            GameScoreEntity(
                gameType = gameType,
                difficulty = difficulty,
                score = score,
                totalQuestions = totalQuestions,
                starsEarned = starsEarned
            )
        )
    }

    suspend fun resetAllProgress() {
        progressDao.clearLearnedItems()
        progressDao.clearGameScores()
    }

    suspend fun setAutoPlayVoice(enabled: Boolean) = settingsDataStore.setAutoPlayVoice(enabled)
    suspend fun setMuted(muted: Boolean) = settingsDataStore.setMuted(muted)
    suspend fun setSoundEffectsEnabled(enabled: Boolean) = settingsDataStore.setSoundEffectsEnabled(enabled)
    suspend fun setEnglishAccent(accent: EnglishAccent) = settingsDataStore.setEnglishAccent(accent)
    suspend fun setSpeechSpeed(speed: SpeechSpeed) = settingsDataStore.setSpeechSpeed(speed)
    suspend fun setLanguagePreference(pref: LanguagePreference) = settingsDataStore.setLanguagePreference(pref)
}
