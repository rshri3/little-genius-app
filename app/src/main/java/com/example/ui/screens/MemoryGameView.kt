package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.WorldCurriculum
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.WarmCream
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguage
import com.example.voice.VoiceUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MemoryCard(
    val uid: Int,
    val pairId: String,
    val emoji: String,
    val label: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun MemoryMatchingGameScreen(
    difficulty: GameDifficulty,
    totalStars: Int,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onRecordResult: (moves: Int, pairs: Int, stars: Int) -> Unit,
    onBack: () -> Unit
) {
    val pairCount = difficulty.memoryPairs
    var gameRound by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    var cards by remember(gameRound, difficulty) {
        val chosen = (WorldCurriculum.fruits + WorldCurriculum.animals + WorldCurriculum.birds)
            .shuffled()
            .take(pairCount)
        var uid = 0
        val deck = chosen.flatMap { item ->
            listOf(
                MemoryCard(uid++, item.id, item.emoji, item.englishName),
                MemoryCard(uid++, item.id, item.emoji, item.englishName)
            )
        }.shuffled()
        mutableStateOf(deck)
    }

    var firstFlippedIndex by remember(gameRound) { mutableStateOf<Int?>(null) }
    var isBusy by remember(gameRound) { mutableStateOf(false) }
    var moves by remember(gameRound) { mutableIntStateOf(0) }
    var matches by remember(gameRound) { mutableIntStateOf(0) }
    var completed by remember(gameRound) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
    ) {
        LittleGeniusTopBar(
            title = "Memory Matching",
            accentColor = AquaTeal,
            totalStars = totalStars,
            isMuted = voiceState.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute
        )

        if (completed) {
            val starsEarned = when {
                moves <= pairCount + 3 -> 5
                moves <= pairCount * 2 -> 4
                else -> 3
            }
            GameCelebrationView(
                score = matches,
                total = pairCount,
                starsEarned = starsEarned,
                accentColor = AquaTeal,
                onPlayAgain = { gameRound++ },
                onBackToGames = onBack
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AquaTeal.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "Matched: $matches / $pairCount",
                        style = MaterialTheme.typography.titleMedium,
                        color = AquaTeal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SunshineGold.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "Moves: $moves",
                        style = MaterialTheme.typography.titleMedium,
                        color = CocoaInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(if (pairCount <= 4) 2 else if (pairCount <= 6) 3 else 4),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(cards, key = { _, c -> c.uid }) { index, card ->
                    val revealed = card.isFlipped || card.isMatched
                    val rotation by animateFloatAsState(
                        targetValue = if (revealed) 0f else 180f,
                        animationSpec = tween(280),
                        label = "memory_flip"
                    )
                    Surface(
                        onClick = {
                            if (isBusy || revealed) return@Surface
                            val updated = cards.toMutableList()
                            updated[index] = card.copy(isFlipped = true)
                            cards = updated

                            val prevIndex = firstFlippedIndex
                            if (prevIndex == null) {
                                firstFlippedIndex = index
                            } else {
                                moves++
                                val prevCard = cards[prevIndex]
                                if (prevCard.pairId == card.pairId) {
                                    // Match!
                                    val matchedList = cards.toMutableList()
                                    matchedList[prevIndex] = prevCard.copy(isMatched = true)
                                    matchedList[index] = card.copy(isFlipped = true, isMatched = true)
                                    cards = matchedList
                                    firstFlippedIndex = null
                                    matches++
                                    val praise = WorldCurriculum.englishEncouragements.random()
                                    voiceEngine.speakSingle("${card.label}! $praise", VoiceLanguage.ENGLISH)

                                    if (matches == pairCount) {
                                        scope.launch {
                                            delay(900L)
                                            completed = true
                                            val stars = if (moves <= pairCount + 3) 5 else 4
                                            onRecordResult(moves, pairCount, stars)
                                        }
                                    }
                                } else {
                                    isBusy = true
                                    scope.launch {
                                        delay(750L)
                                        val resetList = cards.toMutableList()
                                        resetList[prevIndex] = resetList[prevIndex].copy(isFlipped = false)
                                        resetList[index] = resetList[index].copy(isFlipped = false)
                                        cards = resetList
                                        firstFlippedIndex = null
                                        isBusy = false
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(22.dp),
                        color = when {
                            card.isMatched -> MeadowGreen.copy(alpha = 0.22f)
                            revealed -> SoftPaper
                            else -> AquaTeal
                        },
                        border = BorderStroke(
                            width = 2.5.dp,
                            color = when {
                                card.isMatched -> MeadowGreen
                                revealed -> SunnyCoral
                                else -> SoftPaper
                            }
                        ),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .aspectRatio(0.92f)
                            .graphicsLayer {
                                scaleX = if (rotation > 90f) 0.96f else 1f
                            }
                            .testTag("memory_card_$index")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (revealed) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(card.emoji, fontSize = if (pairCount >= 8) 32.sp else 44.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = card.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CocoaInk
                                    )
                                }
                            } else {
                                Text("⭐", fontSize = 34.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
