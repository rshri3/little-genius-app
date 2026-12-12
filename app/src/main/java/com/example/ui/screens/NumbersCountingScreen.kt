package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.NumberItem
import com.example.data.curriculum.NumbersAndTablesCurriculum
import com.example.data.local.ProgressModules
import com.example.ui.components.BouncyKidCard
import com.example.ui.components.HindiVoiceMissingBanner
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.components.VoiceControlBar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.TangerineOrange
import com.example.ui.theme.WarmCream
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguage
import com.example.voice.VoiceUiState

@Composable
fun NumbersCountingScreen(
    hindiFirst: Boolean,
    learnedKeys: Set<String>,
    totalStars: Int,
    autoPlayVoice: Boolean,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: (Int) -> Unit,
    onOpenCountingGame: () -> Unit,
    onBack: () -> Unit
) {
    val allNumbers = NumbersAndTablesCurriculum.numbers1To100
    var selectedDecade by rememberSaveable { mutableIntStateOf(0) } // 0..9 -> 1-10 .. 91-100
    var selectedNumberValue by rememberSaveable { mutableStateOf<Int?>(null) }

    val decadeNumbers = remember(selectedDecade) {
        val start = selectedDecade * 10
        allNumbers.subList(start, start + 10)
    }

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    if (selectedNumberValue != null) {
        BackHandler {
            voiceEngine.stop()
            selectedNumberValue = null
        }
        val numItem = allNumbers[(selectedNumberValue!! - 1).coerceIn(0, 99)]
        NumberCardView(
            item = numItem,
            hindiFirst = hindiFirst,
            totalStars = totalStars,
            autoPlayVoice = autoPlayVoice,
            voiceState = voiceState,
            voiceEngine = voiceEngine,
            onToggleMute = onToggleMute,
            onMarkLearned = { onMarkLearned(numItem.value) },
            onPrevious = {
                selectedNumberValue = if (numItem.value > 1) numItem.value - 1 else 100
            },
            onNext = {
                selectedNumberValue = if (numItem.value < 100) numItem.value + 1 else 1
            },
            onBackToGrid = {
                voiceEngine.stop()
                selectedNumberValue = null
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
        ) {
            LittleGeniusTopBar(
                title = if (hindiFirst) "हिंदी गिनती (१–१००)" else "Numbers (1–100)",
                accentColor = if (hindiFirst) TangerineOrange else SkyBlue,
                totalStars = totalStars,
                isMuted = voiceState.isMuted,
                onBack = onBack,
                onToggleMute = onToggleMute
            )

            if (hindiFirst && voiceState.isInitialized && !voiceState.isHindiAvailable) {
                HindiVoiceMissingBanner(onOpenSettings = { voiceEngine.openAndroidTtsSettings() })
            }

            // Decade Range Selector Chips
            val decadeRanges = (0..9).map { "${it * 10 + 1}–${(it + 1) * 10}" }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(decadeRanges) { idx, label ->
                    val selected = selectedDecade == idx
                    Surface(
                        onClick = { selectedDecade = idx },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) (if (hindiFirst) TangerineOrange else SkyBlue) else SoftPaper,
                        border = BorderStroke(2.dp, if (hindiFirst) TangerineOrange else SkyBlue),
                        modifier = Modifier.testTag("numbers_decade_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) SoftPaper else CocoaInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Quick launch Counting Game banner
            Surface(
                onClick = onOpenCountingGame,
                shape = RoundedCornerShape(20.dp),
                color = MeadowGreen.copy(alpha = 0.16f),
                border = BorderStroke(2.dp, MeadowGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("numbers_counting_game_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = MeadowGreen,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Counting Practice Game",
                                style = MaterialTheme.typography.titleMedium,
                                color = CocoaInk
                            )
                            Text(
                                text = "Count objects & win golden stars!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted
                            )
                        }
                    }
                    Text("🎯", fontSize = 26.sp)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(decadeNumbers, key = { it.value }) { num ->
                    val isLearned = learnedKeys.contains("${ProgressModules.NUMBERS}_${num.value}")
                    BouncyKidCard(
                        onClick = { selectedNumberValue = num.value },
                        containerColor = num.accentColor.copy(alpha = 0.14f),
                        borderColor = num.accentColor,
                        cornerRadius = 22.dp,
                        testTag = "number_tile_${num.value}"
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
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
                                Text(
                                    text = if (hindiFirst) num.devanagariNumeral else num.value.toString(),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontFamily = if (hindiFirst) DevanagariFontFamily else MaterialTheme.typography.displayMedium.fontFamily,
                                    color = num.accentColor
                                )
                                Text(
                                    text = if (hindiFirst) "${num.value} • ${num.hindiWord}" else num.englishWord,
                                    fontFamily = if (hindiFirst) DevanagariFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CocoaInk,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (hindiFirst) num.englishWord else num.hindiWord,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 14.sp,
                                    color = CocoaMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberCardView(
    item: NumberItem,
    hindiFirst: Boolean,
    totalStars: Int,
    autoPlayVoice: Boolean,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToGrid: () -> Unit
) {
    var tappedCount by remember(item.value) { mutableIntStateOf(0) }

    LaunchedEffect(item.value) {
        onMarkLearned()
        if (autoPlayVoice) {
            voiceEngine.speakNumberBilingual(
                englishWord = item.englishWord,
                hindiWord = item.hindiWord,
                hindiFirst = hindiFirst
            )
        }
    }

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
            title = "Number ${item.value}",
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
            AnimatedContent(targetState = item, label = "number_card_anim") { num ->
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = SoftPaper,
                    shadowElevation = 6.dp,
                    border = BorderStroke(3.dp, num.accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                text = num.value.toString(),
                                fontSize = 76.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = num.accentColor,
                                style = MaterialTheme.typography.displayLarge
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = num.accentColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = num.devanagariNumeral,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = num.accentColor,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Tap English or Hindi word pills separately too!
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                onClick = { voiceEngine.speakSingle(num.englishWord, VoiceLanguage.ENGLISH) },
                                shape = RoundedCornerShape(18.dp),
                                color = SkyBlue.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, SkyBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("English 🔊", style = MaterialTheme.typography.labelMedium, color = SkyBlue)
                                    Text(
                                        text = num.englishWord,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CocoaInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Surface(
                                onClick = { voiceEngine.speakSingle(num.hindiWord, VoiceLanguage.HINDI) },
                                shape = RoundedCornerShape(18.dp),
                                color = TangerineOrange.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, TangerineOrange),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("हिंदी 🔊", fontFamily = DevanagariFontFamily, fontSize = 13.sp, color = TangerineOrange, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = num.hindiWord,
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CocoaInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Visual Counting Objects Area
                        Text(
                            text = if (num.value <= 20) "Tap objects to count aloud!" else "Tens & Ones Visual Blocks",
                            style = MaterialTheme.typography.labelLarge,
                            color = CocoaMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (num.value <= 20) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                for (i in 1..num.value) {
                                    val lit = i <= tappedCount
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (lit) num.accentColor.copy(alpha = 0.25f) else WarmCream)
                                            .border(
                                                width = 2.dp,
                                                color = if (lit) num.accentColor else num.accentColor.copy(alpha = 0.25f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                tappedCount = i
                                                val spoken = NumbersAndTablesCurriculum.numbers1To100[i - 1]
                                                voiceEngine.speakSingle(
                                                    text = if (hindiFirst) spoken.hindiWord else spoken.englishWord,
                                                    language = if (hindiFirst) VoiceLanguage.HINDI else VoiceLanguage.ENGLISH
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(num.objectEmoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        } else {
                            // Tens groups + ones
                            val tens = num.value / 10
                            val ones = num.value % 10
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                repeat(tens) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = num.accentColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.5.dp, num.accentColor)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(num.objectEmoji, fontSize = 20.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("×10", style = MaterialTheme.typography.titleMedium, color = num.accentColor)
                                        }
                                    }
                                }
                                repeat(ones) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(WarmCream)
                                            .border(1.5.dp, num.accentColor.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(num.objectEmoji, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            VoiceControlBar(
                voiceState = voiceState,
                accentColor = item.accentColor,
                onSpeak = {
                    voiceEngine.speakNumberBilingual(item.englishWord, item.hindiWord, hindiFirst)
                },
                onReplay = { voiceEngine.replay() },
                onPlayPause = { voiceEngine.togglePlayPause() },
                speakLabel = "Speak ${item.value}"
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Button(
                onClick = onPrevious,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftPaper, contentColor = CocoaInk),
                border = BorderStroke(2.dp, item.accentColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("number_prev_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.previous_button_desc))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Previous", style = MaterialTheme.typography.titleMedium)
            }
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = item.accentColor, contentColor = SoftPaper),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("number_next_button")
            ) {
                Text("Next", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = stringResource(R.string.next_button_desc))
            }
        }
    }
}
