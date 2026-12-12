package com.example.voice

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.annotation.RawRes
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

enum class VoiceLanguage {
    ENGLISH,
    HINDI
}

enum class EnglishAccent(val tag: String, val label: String, val locale: Locale) {
    EN_IN("en-IN", "English (India)", Locale("en", "IN")),
    EN_US("en-US", "English (US)", Locale.US)
}

enum class SpeechSpeed(val key: String, val label: String, val rate: Float) {
    SLOW("slow", "Gentle (2–4 yrs)", 0.72f),
    NORMAL("normal", "Clear (4–6 yrs)", 0.88f),
    LIVELY("lively", "Lively (6–8 yrs)", 1.02f)
}

data class SpeechPhrase(
    val text: String,
    val language: VoiceLanguage,
    val pauseAfterMs: Long = 450L,
    val clipKey: String? = null,
    val stepIndex: Int = 0
)

/**
 * Extension point for future studio-recorded MP3/OGG voice packs in res/raw/.
 * Return a raw resource id for a clipKey to play recorded audio instead of TTS.
 */
interface AudioClipProvider {
    @RawRes
    fun resolveRawClip(clipKey: String): Int? = null
}

object DefaultAudioClipProvider : AudioClipProvider

data class VoiceUiState(
    val isInitialized: Boolean = false,
    val isEnglishAvailable: Boolean = true,
    val isHindiAvailable: Boolean = false,
    val hindiStatusMessage: String = "",
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val isMuted: Boolean = false,
    val activeStepIndex: Int = -1,
    val activeText: String = "",
    val canReplay: Boolean = false,
    val showHindiMissingDialog: Boolean = false,
    val englishAccent: EnglishAccent = EnglishAccent.EN_IN,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL
)

class VoiceEngine(
    private val context: Context,
    private val clipProvider: AudioClipProvider = DefaultAudioClipProvider
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activeJob: Job? = null

    private val pendingUtterances = ConcurrentHashMap<String, CompletableDeferred<Unit>>()

    private var lastSequence: List<SpeechPhrase> = emptyList()
    private var pausedRemainingSequence: List<SpeechPhrase> = emptyList()
    private var onStepCallback: ((Int) -> Unit)? = null
    private var onCompleteCallback: (() -> Unit)? = null

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    init {
        initializeTts()
    }

    private fun initializeTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
                    }
                })
                refreshVoiceAvailability()
            } else {
                _state.update {
                    it.copy(
                        isInitialized = true,
                        isEnglishAvailable = false,
                        isHindiAvailable = false,
                        hindiStatusMessage = "Android Text-to-Speech engine is unavailable on this device."
                    )
                }
            }
        }
    }

    fun refreshVoiceAvailability() {
        val engine = tts ?: return
        val enInResult = engine.isLanguageAvailable(Locale("en", "IN"))
        val enUsResult = engine.isLanguageAvailable(Locale.US)
        val englishOk = enInResult >= TextToSpeech.LANG_AVAILABLE || enUsResult >= TextToSpeech.LANG_AVAILABLE

        val hiLocale = Locale("hi", "IN")
        val hiResult = engine.isLanguageAvailable(hiLocale)
        val hindiOk = hiResult >= TextToSpeech.LANG_AVAILABLE

        val hiMessage = when {
            hindiOk -> "Hindi (hi-IN) voice ready"
            hiResult == TextToSpeech.LANG_MISSING_DATA ->
                "Hindi voice data is not downloaded yet. Please install Hindi (India) voice data in Android Text-to-Speech settings."
            else ->
                "Hindi (hi-IN) voice is not installed on this device. Install Google Speech Services Hindi voice pack in Android Settings."
        }

        _state.update {
            it.copy(
                isInitialized = true,
                isEnglishAvailable = englishOk,
                isHindiAvailable = hindiOk,
                hindiStatusMessage = hiMessage
            )
        }
    }

    fun applySettings(
        isMuted: Boolean,
        englishAccent: EnglishAccent,
        speechSpeed: SpeechSpeed
    ) {
        if (isMuted && _state.value.isSpeaking) {
            stop()
        }
        _state.update {
            it.copy(
                isMuted = isMuted,
                englishAccent = englishAccent,
                speechSpeed = speechSpeed
            )
        }
    }

    fun dismissHindiMissingDialog() {
        _state.update { it.copy(showHindiMissingDialog = false) }
    }

    fun openAndroidTtsSettings(): Boolean {
        val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val settingsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(settingsIntent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(installIntent)
                true
            }.getOrDefault(false)
        }
    }

    fun speakSingle(
        text: String,
        language: VoiceLanguage,
        clipKey: String? = null
    ) {
        speakSequence(
            phrases = listOf(SpeechPhrase(text = text, language = language, pauseAfterMs = 0L, clipKey = clipKey))
        )
    }

    fun speakEnglishLetterCard(letter: String, word: String) {
        speakSequence(
            phrases = listOf(
                SpeechPhrase(letter, VoiceLanguage.ENGLISH, pauseAfterMs = 450L, clipKey = "en_letter_${letter.lowercase()}", stepIndex = 0),
                SpeechPhrase("$letter for $word", VoiceLanguage.ENGLISH, pauseAfterMs = 520L, clipKey = "en_phrase_${letter.lowercase()}", stepIndex = 1),
                SpeechPhrase(word, VoiceLanguage.ENGLISH, pauseAfterMs = 0L, clipKey = "en_word_${word.lowercase()}", stepIndex = 2)
            )
        )
    }

    fun speakHindiLetterCard(letter: String, word: String) {
        speakSequence(
            phrases = listOf(
                SpeechPhrase(letter, VoiceLanguage.HINDI, pauseAfterMs = 480L, stepIndex = 0),
                SpeechPhrase("$letter से $word", VoiceLanguage.HINDI, pauseAfterMs = 550L, stepIndex = 1),
                SpeechPhrase(word, VoiceLanguage.HINDI, pauseAfterMs = 0L, stepIndex = 2)
            )
        )
    }

    fun speakNumberBilingual(englishWord: String, hindiWord: String, hindiFirst: Boolean = false) {
        val phrases = if (hindiFirst) {
            listOf(
                SpeechPhrase(hindiWord, VoiceLanguage.HINDI, pauseAfterMs = 500L, stepIndex = 0),
                SpeechPhrase(englishWord, VoiceLanguage.ENGLISH, pauseAfterMs = 0L, stepIndex = 1)
            )
        } else {
            listOf(
                SpeechPhrase(englishWord, VoiceLanguage.ENGLISH, pauseAfterMs = 500L, stepIndex = 0),
                SpeechPhrase(hindiWord, VoiceLanguage.HINDI, pauseAfterMs = 0L, stepIndex = 1)
            )
        }
        speakSequence(phrases)
    }

    fun speakBilingualItem(englishName: String, hindiName: String, languagePreference: String = "BILINGUAL") {
        val phrases = when (languagePreference) {
            "ENGLISH_ONLY" -> listOf(SpeechPhrase(englishName, VoiceLanguage.ENGLISH, pauseAfterMs = 0L, stepIndex = 0))
            "HINDI_ONLY" -> listOf(SpeechPhrase(hindiName, VoiceLanguage.HINDI, pauseAfterMs = 0L, stepIndex = 0))
            else -> listOf(
                SpeechPhrase(englishName, VoiceLanguage.ENGLISH, pauseAfterMs = 500L, stepIndex = 0),
                SpeechPhrase(hindiName, VoiceLanguage.HINDI, pauseAfterMs = 0L, stepIndex = 1)
            )
        }
        speakSequence(phrases)
    }

    fun speakSequence(
        phrases: List<SpeechPhrase>,
        onStep: ((Int) -> Unit)? = null,
        onComplete: (() -> Unit)? = null
    ) {
        if (phrases.isEmpty()) return
        stopInternal(clearCallbacks = false)

        lastSequence = phrases
        pausedRemainingSequence = emptyList()
        onStepCallback = onStep
        onCompleteCallback = onComplete

        _state.update { it.copy(canReplay = true, isPaused = false) }

        if (_state.value.isMuted) {
            onComplete?.invoke()
            return
        }

        // Strict rule: never silently substitute English voice for Hindi text.
        val needsHindi = phrases.any { it.language == VoiceLanguage.HINDI }
        if (needsHindi && !_state.value.isHindiAvailable) {
            refreshVoiceAvailability()
            if (!_state.value.isHindiAvailable) {
                val onlyHindi = phrases.all { it.language == VoiceLanguage.HINDI }
                _state.update { it.copy(showHindiMissingDialog = true) }
                if (onlyHindi) {
                    onComplete?.invoke()
                    return
                }
            }
        }

        val playablePhrases = phrases.filter { phrase ->
            if (phrase.language == VoiceLanguage.HINDI && !_state.value.isHindiAvailable) {
                false // Never substitute wrong language voice for Hindi!
            } else {
                true
            }
        }

        if (playablePhrases.isEmpty()) {
            onComplete?.invoke()
            return
        }

        runPlaybackJob(playablePhrases)
    }

    private fun runPlaybackJob(phrases: List<SpeechPhrase>) {
        activeJob = scope.launch {
            _state.update { it.copy(isSpeaking = true, isPaused = false) }
            try {
                for (index in phrases.indices) {
                    val phrase = phrases[index]
                    pausedRemainingSequence = phrases.subList(index, phrases.size)
                    _state.update {
                        it.copy(activeStepIndex = phrase.stepIndex, activeText = phrase.text)
                    }
                    onStepCallback?.invoke(phrase.stepIndex)

                    val rawClip = phrase.clipKey?.let { clipProvider.resolveRawClip(it) }
                    if (rawClip != null) {
                        playRawAudio(rawClip)
                    } else {
                        speakUtteranceSuspend(phrase)
                    }

                    if (phrase.pauseAfterMs > 0L) {
                        delay(phrase.pauseAfterMs)
                    }
                }
                pausedRemainingSequence = emptyList()
                _state.update {
                    it.copy(isSpeaking = false, isPaused = false, activeStepIndex = -1, activeText = "")
                }
                onCompleteCallback?.invoke()
            } finally {
                if (!_state.value.isPaused) {
                    _state.update {
                        it.copy(isSpeaking = false, activeStepIndex = -1, activeText = "")
                    }
                }
            }
        }
    }

    fun pause() {
        if (!_state.value.isSpeaking) return
        _state.update { it.copy(isSpeaking = false, isPaused = true) }
        activeJob?.cancel()
        activeJob = null
        stopTtsAndMediaOnly()
    }

    fun resume() {
        if (!_state.value.isPaused || pausedRemainingSequence.isEmpty()) {
            replay()
            return
        }
        if (_state.value.isMuted) return
        runPlaybackJob(pausedRemainingSequence)
    }

    fun togglePlayPause() {
        when {
            _state.value.isSpeaking -> pause()
            _state.value.isPaused -> resume()
            lastSequence.isNotEmpty() -> replay()
        }
    }

    fun replay() {
        if (lastSequence.isNotEmpty()) {
            speakSequence(lastSequence, onStepCallback, onCompleteCallback)
        }
    }

    fun stop() {
        stopInternal(clearCallbacks = true)
    }

    private fun stopInternal(clearCallbacks: Boolean) {
        activeJob?.cancel()
        activeJob = null
        stopTtsAndMediaOnly()
        pendingUtterances.values.forEach { it.complete(Unit) }
        pendingUtterances.clear()
        pausedRemainingSequence = emptyList()
        if (clearCallbacks) {
            onStepCallback = null
            onCompleteCallback = null
        }
        _state.update {
            it.copy(isSpeaking = false, isPaused = false, activeStepIndex = -1, activeText = "")
        }
    }

    private fun stopTtsAndMediaOnly() {
        runCatching { tts?.stop() }
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private suspend fun playRawAudio(@RawRes rawResId: Int) {
        val done = CompletableDeferred<Unit>()
        try {
            val player = MediaPlayer.create(context, rawResId)
            mediaPlayer = player
            if (player == null) {
                done.complete(Unit)
                return
            }
            player.setOnCompletionListener {
                it.release()
                mediaPlayer = null
                done.complete(Unit)
            }
            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                mediaPlayer = null
                done.complete(Unit)
                true
            }
            player.start()
            withTimeoutOrNull(12_000L) { done.await() }
        } catch (_: Exception) {
            done.complete(Unit)
        }
    }

    private suspend fun speakUtteranceSuspend(phrase: SpeechPhrase) {
        val engine = tts ?: return
        val locale = when (phrase.language) {
            VoiceLanguage.ENGLISH -> {
                val preferred = _state.value.englishAccent.locale
                if (engine.isLanguageAvailable(preferred) >= TextToSpeech.LANG_AVAILABLE) {
                    preferred
                } else {
                    Locale.US
                }
            }
            VoiceLanguage.HINDI -> {
                val hi = Locale("hi", "IN")
                if (engine.isLanguageAvailable(hi) < TextToSpeech.LANG_AVAILABLE) {
                    // Never silently substitute wrong language!
                    _state.update { it.copy(isHindiAvailable = false, showHindiMissingDialog = true) }
                    return
                }
                hi
            }
        }

        engine.language = locale
        engine.setSpeechRate(_state.value.speechSpeed.rate)
        engine.setPitch(1.06f) // Slightly warm, child-friendly pitch

        val utteranceId = UUID.randomUUID().toString()
        val deferred = CompletableDeferred<Unit>()
        pendingUtterances[utteranceId] = deferred

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val result = engine.speak(phrase.text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (result == TextToSpeech.ERROR) {
            pendingUtterances.remove(utteranceId)
            deferred.complete(Unit)
            return
        }

        // Wait for utterance completion with generous safety timeout
        val estimatedTimeout = (phrase.text.length * 140L).coerceIn(2200L, 9000L)
        withTimeoutOrNull(estimatedTimeout) {
            deferred.await()
        }
        pendingUtterances.remove(utteranceId)
    }

    fun shutdown() {
        stop()
        scope.cancel()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
