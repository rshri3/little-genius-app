package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.voice.EnglishAccent
import com.example.voice.SpeechSpeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.littleGeniusSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "little_genius_settings"
)

enum class LanguagePreference(val key: String, val label: String) {
    BILINGUAL("BILINGUAL", "English + Hindi"),
    ENGLISH_ONLY("ENGLISH_ONLY", "English Focus"),
    HINDI_ONLY("HINDI_ONLY", "Hindi Focus")
}

data class ParentSettings(
    val autoPlayVoice: Boolean = true,
    val isMuted: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val englishAccent: EnglishAccent = EnglishAccent.EN_IN,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val languagePreference: LanguagePreference = LanguagePreference.BILINGUAL
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val AUTO_PLAY = booleanPreferencesKey("auto_play_voice")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val ENGLISH_ACCENT = stringPreferencesKey("english_accent")
        val SPEECH_SPEED = stringPreferencesKey("speech_speed")
        val LANGUAGE_PREF = stringPreferencesKey("language_pref")
    }

    val settingsFlow: Flow<ParentSettings> = context.littleGeniusSettingsDataStore.data.map { prefs ->
        ParentSettings(
            autoPlayVoice = prefs[Keys.AUTO_PLAY] ?: true,
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            englishAccent = EnglishAccent.entries.firstOrNull { it.tag == prefs[Keys.ENGLISH_ACCENT] }
                ?: EnglishAccent.EN_IN,
            speechSpeed = SpeechSpeed.entries.firstOrNull { it.key == prefs[Keys.SPEECH_SPEED] }
                ?: SpeechSpeed.NORMAL,
            languagePreference = LanguagePreference.entries.firstOrNull { it.key == prefs[Keys.LANGUAGE_PREF] }
                ?: LanguagePreference.BILINGUAL
        )
    }

    suspend fun setAutoPlayVoice(enabled: Boolean) {
        context.littleGeniusSettingsDataStore.edit { it[Keys.AUTO_PLAY] = enabled }
    }

    suspend fun setMuted(muted: Boolean) {
        context.littleGeniusSettingsDataStore.edit { it[Keys.IS_MUTED] = muted }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.littleGeniusSettingsDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setEnglishAccent(accent: EnglishAccent) {
        context.littleGeniusSettingsDataStore.edit { it[Keys.ENGLISH_ACCENT] = accent.tag }
    }

    suspend fun setSpeechSpeed(speed: SpeechSpeed) {
        context.littleGeniusSettingsDataStore.edit { it[Keys.SPEECH_SPEED] = speed.key }
    }

    suspend fun setLanguagePreference(pref: LanguagePreference) {
        context.littleGeniusSettingsDataStore.edit { it[Keys.LANGUAGE_PREF] = pref.key }
    }
}
