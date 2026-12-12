package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LanguagePreference
import com.example.data.local.LittleGeniusDatabase
import com.example.data.local.ParentSettings
import com.example.data.local.SettingsDataStore
import com.example.data.repository.ChildProgressSummary
import com.example.data.repository.LearningRepository
import com.example.voice.EnglishAccent
import com.example.voice.SpeechSpeed
import com.example.voice.VoiceEngine
import com.example.voice.VoiceUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LittleGeniusViewModel(application: Application) : AndroidViewModel(application) {

    private val database = LittleGeniusDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val repository = LearningRepository(database.progressDao(), settingsStore)
    val voiceEngine = VoiceEngine(application)

    val voiceState: StateFlow<VoiceUiState> = voiceEngine.state

    val settings: StateFlow<ParentSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ParentSettings()
    )

    val progress: StateFlow<ChildProgressSummary> = repository.progressSummaryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChildProgressSummary()
    )

    init {
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { prefs ->
                voiceEngine.applySettings(
                    isMuted = prefs.isMuted,
                    englishAccent = prefs.englishAccent,
                    speechSpeed = prefs.speechSpeed
                )
            }
        }
    }

    fun markLearned(module: String, itemId: String) {
        viewModelScope.launch {
            repository.markItemLearned(module, itemId)
        }
    }

    fun recordGameScore(
        gameType: String,
        difficulty: String,
        score: Int,
        totalQuestions: Int,
        starsEarned: Int
    ) {
        viewModelScope.launch {
            repository.recordGameResult(gameType, difficulty, score, totalQuestions, starsEarned)
        }
    }

    fun toggleMute() {
        viewModelScope.launch {
            repository.setMuted(!settings.value.isMuted)
        }
    }

    fun setAutoPlayVoice(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoPlayVoice(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEffectsEnabled(enabled) }
    }

    fun setEnglishAccent(accent: EnglishAccent) {
        viewModelScope.launch { repository.setEnglishAccent(accent) }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        viewModelScope.launch { repository.setSpeechSpeed(speed) }
    }

    fun setLanguagePreference(pref: LanguagePreference) {
        viewModelScope.launch { repository.setLanguagePreference(pref) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    fun stopVoice() {
        voiceEngine.stop()
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.shutdown()
    }
}
