package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.AlphabetCurriculum
import com.example.data.curriculum.WorldCurriculum
import com.example.ui.components.BouncyKidCard
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.IndigoPlay
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.TangerineOrange
import com.example.ui.theme.WarmCream
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguage
import com.example.voice.VoiceUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class GameType(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accent: Color,
    val isHindi: Boolean = false
) {
    FIND_ALPHABET("Find the Alphabet", "Listen & tap the letter", "🔤", SunnyCoral),
    IDENTIFY_PICTURE("Identify the Picture", "Name what you see!", "🖼️", SkyBlue),
    MATCH_ALPHABET_OBJECT("Alphabet & Object", "Match letter to picture", "🍎", MeadowGreen),
    COUNT_OBJECTS("Count the Objects", "How many can you count?", "🔢", SunshineGold),
    IDENTIFY_HINDI("Identify Hindi Letters", "सुनें और अक्षर चुनें", "🪷", TangerineOrange, isHindi = true),
    MATCH_HINDI_PICTURE("Match Hindi & Picture", "शब्द को चित्र से मिलाएँ", "🎨", BubblegumPink, isHindi = true),
    MULTIPLICATION_QUIZ("Multiplication Quiz", "Quick table challenge!", "🧮", BerryPurple),
    MEMORY_MATCH("Memory Matching", "Flip cards & find pairs!", "🃏", AquaTeal)
}

enum class GameDifficulty(val label: String, val optionCount: Int, val maxCount: Int, val memoryPairs: Int) {
    EASY("Easy", 3, 6, 4),
    MEDIUM("Medium", 4, 10, 6),
    HARD("Hard", 4, 15, 8)
}

data class QuizOption(
    val id: String,
    val primaryLabel: String,
    val secondaryLabel: String = "",
    val emoji: String = "",
    val isDevanagari: Boolean = false
)

data class QuizQuestion(
    val promptTitle: String,
    val promptBigText: String = "",
    val promptEmoji: String = "",
    val countObjectsEmoji: String = "",
    val countObjectsQty: Int = 0,
    val spokenPrompt: String,
    val spokenLanguage: VoiceLanguage,
    val promptIsDevanagari: Boolean = false,
    val correctOptionId: String,
    val options: List<QuizOption>
)

@Composable
fun GamesHubScreen(
    initialGame: GameType? = null,
    totalStars: Int,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onRecordGameScore: (gameType: String, difficulty: String, score: Int, total: Int, stars: Int) -> Unit,
    onBack: () -> Unit
) {
    var activeGame by rememberSaveable { mutableStateOf(initialGame) }
    var difficulty by rememberSaveable { mutableStateOf(GameDifficulty.EASY) }

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    if (activeGame != null) {
        BackHandler {
            voiceEngine.stop()
            activeGame = null
        }
        val game = activeGame!!
        if (game == GameType.MEMORY_MATCH) {
            MemoryMatchingGameScreen(
                difficulty = difficulty,
                totalStars = totalStars,
                voiceState = voiceState,
                voiceEngine = voiceEngine,
                onToggleMute = onToggleMute,
                onRecordResult = { moves, pairs, stars ->
                    onRecordGameScore(game.title, difficulty.label, pairs, pairs, stars)
                },
                onBack = {
                    voiceEngine.stop()
                    activeGame = null
                }
            )
        } else {
            InteractiveQuizGameScreen(
                gameType = game,
                difficulty = difficulty,
                totalStars = totalStars,
                voiceState = voiceState,
                voiceEngine = voiceEngine,
                onToggleMute = onToggleMute,
                onRecordResult = { score, total, stars ->
                    onRecordGameScore(game.title, difficulty.label, score, total, stars)
                },
                onBack = {
                    voiceEngine.stop()
                    activeGame = null
                }
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
        ) {
            LittleGeniusTopBar(
                title = "Learning Games",
                accentColor = SunnyCoral,
                totalStars = totalStars,
                isMuted = voiceState.isMuted,
                onBack = onBack,
                onToggleMute = onToggleMute
            )

            // Difficulty Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Level:",
                    style = MaterialTheme.typography.titleMedium,
                    color = CocoaInk
                )
                GameDifficulty.entries.forEach { level ->
                    val selected = difficulty == level
                    Surface(
                        onClick = { difficulty = level },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) IndigoPlay else SoftPaper,
                        border = BorderStroke(2.dp, IndigoPlay),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("game_difficulty_${level.name.lowercase()}")
                    ) {
                        Text(
                            text = level.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) SoftPaper else CocoaInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(GameType.entries, key = { it.name }) { game ->
                    BouncyKidCard(
                        onClick = { activeGame = game },
                        containerColor = game.accent.copy(alpha = 0.14f),
                        borderColor = game.accent,
                        testTag = "game_card_${game.name.lowercase()}"
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(SoftPaper),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(game.emoji, fontSize = 36.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = CocoaInk,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                minLines = 2
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = game.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveQuizGameScreen(
    gameType: GameType,
    difficulty: GameDifficulty,
    totalStars: Int,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onRecordResult: (score: Int, total: Int, stars: Int) -> Unit,
    onBack: () -> Unit
) {
    val totalQuestions = 5
    var roundId by remember { mutableIntStateOf(0) }
    val questions = remember(gameType, difficulty, roundId) {
        List(totalQuestions) { generateQuestion(gameType, difficulty) }
    }

    var currentIndex by remember(roundId) { mutableIntStateOf(0) }
    var score by remember(roundId) { mutableIntStateOf(0) }
    var attemptsOnCurrent by remember(roundId, currentIndex) { mutableIntStateOf(0) }
    var feedbackBanner by remember(roundId, currentIndex) { mutableStateOf("") }
    var answeredCorrectly by remember(roundId, currentIndex) { mutableStateOf(false) }
    var finished by remember(roundId) { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val currentQuestion = questions[currentIndex.coerceIn(0, questions.lastIndex)]

    LaunchedEffect(roundId, currentIndex, finished) {
        if (!finished) {
            voiceEngine.speakSingle(currentQuestion.spokenPrompt, currentQuestion.spokenLanguage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
    ) {
        LittleGeniusTopBar(
            title = gameType.title,
            accentColor = gameType.accent,
            totalStars = totalStars,
            isMuted = voiceState.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute
        )

        if (finished) {
            val starsEarned = (score + 1).coerceAtMost(5)
            GameCelebrationView(
                score = score,
                total = totalQuestions,
                starsEarned = starsEarned,
                accentColor = gameType.accent,
                onPlayAgain = { roundId++ },
                onBackToGames = onBack
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress & Score pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = gameType.accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1}/$totalQuestions",
                            style = MaterialTheme.typography.titleMedium,
                            color = gameType.accent,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SunshineGold.copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Score: $score", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Prompt Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SoftPaper,
                    border = BorderStroke(3.dp, gameType.accent.copy(alpha = 0.5f)),
                    shadowElevation = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentQuestion.promptTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (currentQuestion.countObjectsQty > 0) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                repeat(currentQuestion.countObjectsQty) {
                                    Text(currentQuestion.countObjectsEmoji, fontSize = 36.sp)
                                }
                            }
                        } else {
                            if (currentQuestion.promptEmoji.isNotEmpty()) {
                                Text(currentQuestion.promptEmoji, fontSize = 78.sp)
                            }
                            if (currentQuestion.promptBigText.isNotEmpty()) {
                                Text(
                                    text = currentQuestion.promptBigText,
                                    fontFamily = if (currentQuestion.promptIsDevanagari) DevanagariFontFamily else MaterialTheme.typography.displayMedium.fontFamily,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = gameType.accent,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                voiceEngine.speakSingle(currentQuestion.spokenPrompt, currentQuestion.spokenLanguage)
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = gameType.accent),
                            modifier = Modifier.testTag("game_hear_again_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hear Question Again")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedVisibility(
                    visible = feedbackBanner.isNotEmpty(),
                    enter = fadeIn() + scaleIn()
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (answeredCorrectly) MeadowGreen.copy(alpha = 0.2f) else SunshineGold.copy(alpha = 0.25f),
                        border = BorderStroke(2.dp, if (answeredCorrectly) MeadowGreen else SunshineGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackBanner,
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Answer Option Cards
                currentQuestion.options.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { option ->
                            val isCorrectOpt = option.id == currentQuestion.correctOptionId
                            val cardColor = if (answeredCorrectly && isCorrectOpt) {
                                MeadowGreen.copy(alpha = 0.28f)
                            } else {
                                SoftPaper
                            }
                            val cardBorder = if (answeredCorrectly && isCorrectOpt) {
                                MeadowGreen
                            } else {
                                gameType.accent
                            }
                            BouncyKidCard(
                                onClick = {
                                    if (answeredCorrectly) return@BouncyKidCard
                                    if (isCorrectOpt) {
                                        answeredCorrectly = true
                                        if (attemptsOnCurrent == 0) score++
                                        val praise = if (gameType.isHindi && voiceState.isHindiAvailable) {
                                            WorldCurriculum.hindiEncouragements.random()
                                        } else {
                                            WorldCurriculum.englishEncouragements.random()
                                        }
                                        val lang = if (gameType.isHindi && voiceState.isHindiAvailable) {
                                            VoiceLanguage.HINDI
                                        } else {
                                            VoiceLanguage.ENGLISH
                                        }
                                        feedbackBanner = "⭐ $praise"
                                        voiceEngine.speakSingle(praise, lang)

                                        scope.launch {
                                            delay(1200L)
                                            if (currentIndex + 1 < totalQuestions) {
                                                currentIndex++
                                            } else {
                                                finished = true
                                                val starsEarned = (score + 1).coerceAtMost(5)
                                                onRecordResult(score, totalQuestions, starsEarned)
                                                voiceEngine.speakSingle("Wow! You did it! You earned $starsEarned stars!", VoiceLanguage.ENGLISH)
                                            }
                                        }
                                    } else {
                                        attemptsOnCurrent++
                                        val gentle = WorldCurriculum.gentleTryAgainEnglish.random()
                                        feedbackBanner = "💛 $gentle"
                                        voiceEngine.speakSingle("Almost! Try another one!", VoiceLanguage.ENGLISH)
                                    }
                                },
                                containerColor = cardColor,
                                borderColor = cardBorder,
                                modifier = Modifier.weight(1f),
                                testTag = "game_option_${option.id}"
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (option.emoji.isNotEmpty()) {
                                        Text(option.emoji, fontSize = 44.sp)
                                    }
                                    if (option.primaryLabel.isNotEmpty()) {
                                        Text(
                                            text = option.primaryLabel,
                                            fontFamily = if (option.isDevanagari) DevanagariFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
                                            fontSize = if (option.emoji.isEmpty()) 34.sp else 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CocoaInk,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (option.secondaryLabel.isNotEmpty()) {
                                        Text(
                                            text = option.secondaryLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CocoaMuted,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameCelebrationView(
    score: Int,
    total: Int,
    starsEarned: Int,
    accentColor: Color,
    onPlayAgain: () -> Unit,
    onBackToGames: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "trophy_pop"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_trophy_stars_1797071202965),
            contentDescription = stringResource(R.string.trophy_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(180.dp)
                .scale(scale)
                .clip(RoundedCornerShape(32.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Wow! You Did It!",
            style = MaterialTheme.typography.displayMedium,
            color = accentColor,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Score: $score / $total",
            style = MaterialTheme.typography.headlineMedium,
            color = CocoaInk
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(starsEarned) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineGold, modifier = Modifier.size(38.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onPlayAgain,
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("game_play_again_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Play Again", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onBackToGames,
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SoftPaper, contentColor = CocoaInk),
            border = BorderStroke(2.dp, accentColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Choose Another Game", style = MaterialTheme.typography.titleMedium)
        }
    }
}

private fun generateQuestion(gameType: GameType, difficulty: GameDifficulty): QuizQuestion {
    val count = difficulty.optionCount
    return when (gameType) {
        GameType.FIND_ALPHABET -> {
            val pool = AlphabetCurriculum.englishAlphabets.shuffled().take(count)
            val target = pool.first()
            QuizQuestion(
                promptTitle = "Tap the letter you hear!",
                promptEmoji = "🔊",
                spokenPrompt = "Find the letter ${target.upper}. ${target.upper} for ${target.word}",
                spokenLanguage = VoiceLanguage.ENGLISH,
                correctOptionId = target.upper,
                options = pool.shuffled().map {
                    QuizOption(id = it.upper, primaryLabel = "${it.upper} ${it.lower}")
                }
            )
        }
        GameType.IDENTIFY_PICTURE -> {
            val allItems = (WorldCurriculum.fruits + WorldCurriculum.animals + WorldCurriculum.birds + WorldCurriculum.vegetables).shuffled().take(count)
            val target = allItems.first()
            QuizQuestion(
                promptTitle = "What is this picture?",
                promptEmoji = target.emoji,
                spokenPrompt = "Which word matches this picture?",
                spokenLanguage = VoiceLanguage.ENGLISH,
                correctOptionId = target.id,
                options = allItems.shuffled().map {
                    QuizOption(id = it.id, primaryLabel = it.englishName, secondaryLabel = it.hindiName)
                }
            )
        }
        GameType.MATCH_ALPHABET_OBJECT -> {
            val pool = AlphabetCurriculum.englishAlphabets.shuffled().take(count)
            val target = pool.first()
            QuizQuestion(
                promptTitle = "Which object starts with this letter?",
                promptBigText = "${target.upper}  ${target.lower}",
                spokenPrompt = "Which picture starts with ${target.upper}?",
                spokenLanguage = VoiceLanguage.ENGLISH,
                correctOptionId = target.upper,
                options = pool.shuffled().map {
                    QuizOption(id = it.upper, primaryLabel = it.word, emoji = it.emoji)
                }
            )
        }
        GameType.COUNT_OBJECTS -> {
            val qty = Random.nextInt(1, difficulty.maxCount + 1)
            val emoji = listOf("🍎", "⭐", "🎈", "🦋", "🍓", "🧁").random()
            val nums = mutableSetOf(qty)
            while (nums.size < count) {
                nums.add(Random.nextInt(1, difficulty.maxCount + 2))
            }
            QuizQuestion(
                promptTitle = "Count the objects!",
                countObjectsEmoji = emoji,
                countObjectsQty = qty,
                spokenPrompt = "How many objects do you see? Count carefully!",
                spokenLanguage = VoiceLanguage.ENGLISH,
                correctOptionId = qty.toString(),
                options = nums.shuffled().map {
                    QuizOption(id = it.toString(), primaryLabel = it.toString())
                }
            )
        }
        GameType.IDENTIFY_HINDI -> {
            val source = if (difficulty == GameDifficulty.EASY) AlphabetCurriculum.hindiSwar else AlphabetCurriculum.allHindiLetters
            val pool = source.shuffled().take(count)
            val target = pool.first()
            QuizQuestion(
                promptTitle = "सही हिंदी अक्षर चुनें (${target.word})",
                promptEmoji = target.emoji,
                spokenPrompt = "${target.letter}, ${target.letter} से ${target.word}",
                spokenLanguage = VoiceLanguage.HINDI,
                correctOptionId = target.id,
                options = pool.shuffled().map {
                    QuizOption(id = it.id, primaryLabel = it.letter, isDevanagari = true)
                }
            )
        }
        GameType.MATCH_HINDI_PICTURE -> {
            val source = if (difficulty == GameDifficulty.EASY) AlphabetCurriculum.hindiSwar else AlphabetCurriculum.allHindiLetters
            val pool = source.shuffled().take(count)
            val target = pool.first()
            QuizQuestion(
                promptTitle = "सही चित्र चुनें!",
                promptBigText = "${target.letter} से ${target.word}",
                promptIsDevanagari = true,
                spokenPrompt = "${target.letter} से ${target.word}",
                spokenLanguage = VoiceLanguage.HINDI,
                correctOptionId = target.id,
                options = pool.shuffled().map {
                    QuizOption(id = it.id, primaryLabel = it.englishMeaning, emoji = it.emoji)
                }
            )
        }
        GameType.MULTIPLICATION_QUIZ, GameType.MEMORY_MATCH -> {
            val maxTable = when (difficulty) {
                GameDifficulty.EASY -> 5
                GameDifficulty.MEDIUM -> 8
                GameDifficulty.HARD -> 10
            }
            val a = Random.nextInt(1, maxTable + 1)
            val b = Random.nextInt(1, 11)
            val ans = a * b
            val opts = mutableSetOf(ans)
            while (opts.size < count) {
                opts.add((ans + Random.nextInt(-6, 9)).coerceAtLeast(1))
            }
            QuizQuestion(
                promptTitle = "Solve this table!",
                promptBigText = "$a × $b = ?",
                spokenPrompt = "What is $a times $b?",
                spokenLanguage = VoiceLanguage.ENGLISH,
                correctOptionId = ans.toString(),
                options = opts.shuffled().map {
                    QuizOption(id = it.toString(), primaryLabel = it.toString())
                }
            )
        }
    }
}
