package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ProgressModules
import com.example.ui.components.HindiVoiceMissingDialog
import com.example.ui.screens.AppRoutes
import com.example.ui.screens.EnglishAlphabetScreen
import com.example.ui.screens.GameType
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HindiVarnamalaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LetterTracingScreen
import com.example.ui.screens.MultiplicationTablesScreen
import com.example.ui.screens.NumbersCountingScreen
import com.example.ui.screens.ParentSettingsScreen
import com.example.ui.screens.WorldCategoryGroup
import com.example.ui.screens.WorldLearningScreen
import com.example.ui.theme.LittleGeniusTheme
import com.example.ui.theme.WarmCream
import com.example.viewmodel.LittleGeniusViewModel
import com.example.voice.VoiceLanguage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittleGeniusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = WarmCream
                ) {
                    LittleGeniusApp()
                }
            }
        }
    }
}

@Composable
fun LittleGeniusApp(
    viewModel: LittleGeniusViewModel = viewModel()
) {
    val navController = rememberNavController()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    var pendingTraceSymbol by remember { mutableStateOf<String?>(null) }
    var pendingInitialGame by remember { mutableStateOf<GameType?>(null) }

    fun navigateSafe(route: String) {
        viewModel.stopVoice()
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateBack() {
        viewModel.stopVoice()
        navController.popBackStack()
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                progress = progress,
                isMuted = settings.isMuted,
                onToggleMute = { viewModel.toggleMute() },
                onMascotTap = {
                    viewModel.voiceEngine.speakSingle(
                        text = "Hi Little Genius! Tap any colorful card to play and learn!",
                        language = VoiceLanguage.ENGLISH
                    )
                },
                onOpenModule = { route ->
                    if (route == AppRoutes.DRAWING_TRACING) {
                        pendingTraceSymbol = null
                    }
                    if (route == AppRoutes.LEARNING_GAMES) {
                        pendingInitialGame = null
                    }
                    navigateSafe(route)
                },
                onOpenParentSettings = {
                    navigateSafe(AppRoutes.PARENT_SETTINGS)
                }
            )
        }

        composable(AppRoutes.ENGLISH_ALPHABET) {
            EnglishAlphabetScreen(
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { letter ->
                    viewModel.markLearned(ProgressModules.ENGLISH_ALPHABET, letter)
                },
                onTraceLetter = { letter ->
                    pendingTraceSymbol = letter
                    navigateSafe(AppRoutes.DRAWING_TRACING)
                },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.HINDI_VARNAMALA) {
            HindiVarnamalaScreen(
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { module, id ->
                    viewModel.markLearned(module, id)
                },
                onTraceHindiLetter = { hindiLetter ->
                    pendingTraceSymbol = hindiLetter
                    navigateSafe(AppRoutes.DRAWING_TRACING)
                },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.NUMBERS_ENGLISH) {
            NumbersCountingScreen(
                hindiFirst = false,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { num ->
                    viewModel.markLearned(ProgressModules.NUMBERS, num.toString())
                },
                onOpenCountingGame = {
                    pendingInitialGame = GameType.COUNT_OBJECTS
                    navigateSafe(AppRoutes.LEARNING_GAMES)
                },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.NUMBERS_HINDI) {
            NumbersCountingScreen(
                hindiFirst = true,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { num ->
                    viewModel.markLearned(ProgressModules.NUMBERS, num.toString())
                },
                onOpenCountingGame = {
                    pendingInitialGame = GameType.COUNT_OBJECTS
                    navigateSafe(AppRoutes.LEARNING_GAMES)
                },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.MULTIPLICATION_TABLES) {
            MultiplicationTablesScreen(
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkTablePracticed = { table ->
                    viewModel.markLearned(ProgressModules.TABLES, table.toString())
                },
                onRecordQuizScore = { score, total, stars ->
                    viewModel.recordGameScore(
                        gameType = "Multiplication Quiz",
                        difficulty = "Tables 1-10",
                        score = score,
                        totalQuestions = total,
                        starsEarned = stars
                    )
                },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.FRUITS_VEGETABLES) {
            WorldLearningScreen(
                group = WorldCategoryGroup.FRUITS_VEGETABLES,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                languagePreference = settings.languagePreference,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { id -> viewModel.markLearned(ProgressModules.WORLD_KNOWLEDGE, id) },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.ANIMALS_BIRDS) {
            WorldLearningScreen(
                group = WorldCategoryGroup.ANIMALS_BIRDS,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                languagePreference = settings.languagePreference,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { id -> viewModel.markLearned(ProgressModules.WORLD_KNOWLEDGE, id) },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.COLORS_SHAPES) {
            WorldLearningScreen(
                group = WorldCategoryGroup.COLORS_SHAPES,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                languagePreference = settings.languagePreference,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { id -> viewModel.markLearned(ProgressModules.WORLD_KNOWLEDGE, id) },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.BODY_PARTS) {
            WorldLearningScreen(
                group = WorldCategoryGroup.BODY_PARTS,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                languagePreference = settings.languagePreference,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { id -> viewModel.markLearned(ProgressModules.WORLD_KNOWLEDGE, id) },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.DAYS_MONTHS) {
            WorldLearningScreen(
                group = WorldCategoryGroup.DAYS_MONTHS,
                learnedKeys = progress.learnedKeys,
                totalStars = progress.totalStars,
                autoPlayVoice = settings.autoPlayVoice,
                languagePreference = settings.languagePreference,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkLearned = { id -> viewModel.markLearned(ProgressModules.WORLD_KNOWLEDGE, id) },
                onBack = { navigateBack() }
            )
        }

        composable(AppRoutes.LEARNING_GAMES) {
            GamesHubScreen(
                initialGame = pendingInitialGame,
                totalStars = progress.totalStars,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onRecordGameScore = { type, diff, score, total, stars ->
                    viewModel.recordGameScore(type, diff, score, total, stars)
                },
                onBack = {
                    pendingInitialGame = null
                    navigateBack()
                }
            )
        }

        composable(AppRoutes.DRAWING_TRACING) {
            LetterTracingScreen(
                initialSymbol = pendingTraceSymbol,
                totalStars = progress.totalStars,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onMarkTraced = { id -> viewModel.markLearned(ProgressModules.TRACING, id) },
                onBack = {
                    pendingTraceSymbol = null
                    navigateBack()
                }
            )
        }

        composable(AppRoutes.PARENT_SETTINGS) {
            ParentSettingsScreen(
                settings = settings,
                progress = progress,
                voiceState = voiceState,
                voiceEngine = viewModel.voiceEngine,
                onToggleMute = { viewModel.toggleMute() },
                onSetAutoPlay = { viewModel.setAutoPlayVoice(it) },
                onSetSoundEffects = { viewModel.setSoundEffectsEnabled(it) },
                onSetEnglishAccent = { viewModel.setEnglishAccent(it) },
                onSetSpeechSpeed = { viewModel.setSpeechSpeed(it) },
                onSetLanguagePref = { viewModel.setLanguagePreference(it) },
                onResetProgress = { viewModel.resetAllProgress() },
                onBack = { navigateBack() }
            )
        }
    }

    // Friendly Parent Dialog if Hindi TTS voice data is missing on device
    if (voiceState.showHindiMissingDialog) {
        HindiVoiceMissingDialog(
            onOpenSettings = { viewModel.voiceEngine.openAndroidTtsSettings() },
            onDismiss = { viewModel.voiceEngine.dismissHindiMissingDialog() }
        )
    }
}
