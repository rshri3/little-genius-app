package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Create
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.AlphabetCurriculum
import com.example.data.curriculum.EnglishLetterItem
import com.example.data.local.ProgressModules
import com.example.ui.components.BouncyKidCard
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.components.VoiceControlBar
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.WarmCream
import com.example.voice.VoiceEngine
import com.example.voice.VoiceUiState

@Composable
fun EnglishAlphabetScreen(
    learnedKeys: Set<String>,
    totalStars: Int,
    autoPlayVoice: Boolean,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: (String) -> Unit,
    onTraceLetter: (String) -> Unit,
    onBack: () -> Unit
) {
    val letters = AlphabetCurriculum.englishAlphabets
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    if (selectedIndex != null) {
        BackHandler {
            voiceEngine.stop()
            selectedIndex = null
        }
        val currentIdx = selectedIndex!!
        val item = letters[currentIdx]
        EnglishLetterCardView(
            item = item,
            index = currentIdx,
            total = letters.size,
            totalStars = totalStars,
            autoPlayVoice = autoPlayVoice,
            voiceState = voiceState,
            voiceEngine = voiceEngine,
            onToggleMute = onToggleMute,
            onMarkLearned = { onMarkLearned(item.upper) },
            onPrevious = {
                selectedIndex = if (currentIdx > 0) currentIdx - 1 else letters.lastIndex
            },
            onNext = {
                selectedIndex = if (currentIdx < letters.lastIndex) currentIdx + 1 else 0
            },
            onTrace = {
                voiceEngine.stop()
                onTraceLetter(item.upper)
            },
            onBackToGrid = {
                voiceEngine.stop()
                selectedIndex = null
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
        ) {
            LittleGeniusTopBar(
                title = "English Alphabet",
                accentColor = SunnyCoral,
                totalStars = totalStars,
                isMuted = voiceState.isMuted,
                onBack = onBack,
                onToggleMute = onToggleMute
            )

            Text(
                text = "Tap any letter to see and hear it!",
                style = MaterialTheme.typography.titleMedium,
                color = CocoaMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(letters, key = { _, it -> it.upper }) { index, letter ->
                    val isLearned = learnedKeys.contains("${ProgressModules.ENGLISH_ALPHABET}_${letter.upper}")
                    BouncyKidCard(
                        onClick = { selectedIndex = index },
                        containerColor = letter.accentColor.copy(alpha = 0.14f),
                        borderColor = letter.accentColor,
                        cornerRadius = 22.dp,
                        testTag = "alphabet_tile_${letter.upper}"
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            if (isLearned) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Learned",
                                    tint = SunshineGold,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = letter.upper,
                                        style = MaterialTheme.typography.displayMedium,
                                        color = letter.accentColor
                                    )
                                    Text(
                                        text = letter.lower,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = CocoaInk.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = letter.emoji,
                                    fontSize = 26.sp
                                )
                                Text(
                                    text = letter.word,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CocoaInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnglishLetterCardView(
    item: EnglishLetterItem,
    index: Int,
    total: Int,
    totalStars: Int,
    autoPlayVoice: Boolean,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTrace: () -> Unit,
    onBackToGrid: () -> Unit
) {
    LaunchedEffect(item.upper) {
        onMarkLearned()
        if (autoPlayVoice) {
            voiceEngine.speakEnglishLetterCard(item.upper, item.word)
        }
    }

    val imageScale by animateFloatAsState(
        targetValue = if (voiceState.isSpeaking) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_illustration_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(item.accentColor.copy(alpha = 0.16f), WarmCream, WarmCream)
                )
            )
            .navigationBarsPadding()
    ) {
        LittleGeniusTopBar(
            title = "Letter ${item.upper} (${index + 1}/$total)",
            accentColor = item.accentColor,
            totalStars = totalStars,
            isMuted = voiceState.isMuted,
            onBack = onBackToGrid,
            onToggleMute = onToggleMute
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(targetState = item, label = "english_letter_card") { letter ->
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = SoftPaper,
                    shadowElevation = 6.dp,
                    border = BorderStroke(3.dp, letter.accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Huge Uppercase & Lowercase Display
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                text = letter.upper,
                                fontSize = 86.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = letter.accentColor,
                                style = MaterialTheme.typography.displayLarge
                            )
                            Text(
                                text = letter.lower,
                                fontSize = 66.sp,
                                fontWeight = FontWeight.Bold,
                                color = CocoaInk.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.displayMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Large Cartoon Illustration Circle (tappable to speak!)
                        Box(
                            modifier = Modifier
                                .size(168.dp)
                                .scale(imageScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            letter.accentColor.copy(alpha = 0.28f),
                                            letter.accentColor.copy(alpha = 0.08f)
                                        )
                                    )
                                )
                                .border(4.dp, letter.accentColor.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    voiceEngine.speakEnglishLetterCard(letter.upper, letter.word)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter.emoji,
                                fontSize = 92.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Phrase highlight pills
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (voiceState.activeStepIndex == 1) letter.accentColor else letter.accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${letter.upper} for ${letter.word}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = if (voiceState.activeStepIndex == 1) SoftPaper else letter.accentColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = letter.funHint,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CocoaMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            VoiceControlBar(
                voiceState = voiceState,
                accentColor = item.accentColor,
                onSpeak = { voiceEngine.speakEnglishLetterCard(item.upper, item.word) },
                onReplay = { voiceEngine.replay() },
                onPlayPause = { voiceEngine.togglePlayPause() },
                speakLabel = "Speak ${item.upper}"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Direct Trace This Letter Button
            Button(
                onClick = onTrace,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BerryPurple,
                    contentColor = SoftPaper
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("alphabet_trace_button")
            ) {
                Icon(Icons.Rounded.Create, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trace Letter ${item.upper} & ${item.lower}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Bottom Previous & Next Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Button(
                onClick = onPrevious,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPaper,
                    contentColor = CocoaInk
                ),
                border = BorderStroke(2.dp, item.accentColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("alphabet_prev_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.previous_button_desc)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Previous", style = MaterialTheme.typography.titleMedium)
            }

            Button(
                onClick = onNext,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = item.accentColor,
                    contentColor = SoftPaper
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("alphabet_next_button")
            ) {
                Text("Next", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = stringResource(R.string.next_button_desc)
                )
            }
        }
    }
}
