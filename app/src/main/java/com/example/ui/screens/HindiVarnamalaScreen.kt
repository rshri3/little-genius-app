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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.curriculum.HindiLetterItem
import com.example.data.local.ProgressModules
import com.example.ui.components.BouncyKidCard
import com.example.ui.components.HindiVoiceMissingBanner
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.components.VoiceControlBar
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.TangerineOrange
import com.example.ui.theme.WarmCream
import com.example.voice.VoiceEngine
import com.example.voice.VoiceUiState

@Composable
fun HindiVarnamalaScreen(
    learnedKeys: Set<String>,
    totalStars: Int,
    autoPlayVoice: Boolean,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: (module: String, id: String) -> Unit,
    onTraceHindiLetter: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Swar, 1 = Vyanjan
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    val activeList = if (selectedTab == 0) AlphabetCurriculum.hindiSwar else AlphabetCurriculum.hindiVyanjan

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    if (selectedIndex != null) {
        BackHandler {
            voiceEngine.stop()
            selectedIndex = null
        }
        val currentIdx = selectedIndex!!.coerceIn(0, activeList.lastIndex)
        val item = activeList[currentIdx]
        HindiLetterCardView(
            item = item,
            index = currentIdx,
            total = activeList.size,
            totalStars = totalStars,
            autoPlayVoice = autoPlayVoice,
            voiceState = voiceState,
            voiceEngine = voiceEngine,
            onToggleMute = onToggleMute,
            onMarkLearned = {
                val mod = if (item.isSwar) ProgressModules.HINDI_SWAR else ProgressModules.HINDI_VYANJAN
                onMarkLearned(mod, item.id)
            },
            onPrevious = {
                selectedIndex = if (currentIdx > 0) currentIdx - 1 else activeList.lastIndex
            },
            onNext = {
                selectedIndex = if (currentIdx < activeList.lastIndex) currentIdx + 1 else 0
            },
            onTrace = {
                voiceEngine.stop()
                onTraceHindiLetter(item.letter)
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
                title = "हिंदी वर्णमाला",
                accentColor = TangerineOrange,
                totalStars = totalStars,
                isMuted = voiceState.isMuted,
                onBack = onBack,
                onToggleMute = onToggleMute
            )

            if (voiceState.isInitialized && !voiceState.isHindiAvailable) {
                HindiVoiceMissingBanner(
                    onOpenSettings = { voiceEngine.openAndroidTtsSettings() }
                )
            }

            // Swar / Vyanjan Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HindiTabChip(
                    title = "स्वरमाला (13)",
                    subtitle = "अ से अः",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hindi_tab_swar")
                )
                HindiTabChip(
                    title = "व्यंजनमाला (36)",
                    subtitle = "क से ज्ञ",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hindi_tab_vyanjan")
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 98.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(activeList, key = { _, it -> it.id }) { index, item ->
                    val mod = if (item.isSwar) ProgressModules.HINDI_SWAR else ProgressModules.HINDI_VYANJAN
                    val isLearned = learnedKeys.contains("${mod}_${item.id}")
                    BouncyKidCard(
                        onClick = { selectedIndex = index },
                        containerColor = item.accentColor.copy(alpha = 0.14f),
                        borderColor = item.accentColor,
                        cornerRadius = 22.dp,
                        testTag = "hindi_tile_${item.id}"
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            if (isLearned) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Learned",
                                    tint = SunshineGold,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = item.letter,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = item.accentColor
                                )
                                Text(
                                    text = item.emoji,
                                    fontSize = 24.sp
                                )
                                Text(
                                    text = item.word,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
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
private fun HindiTabChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) TangerineOrange else SoftPaper,
        border = BorderStroke(2.dp, TangerineOrange),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (selected) SoftPaper else CocoaInk
            )
            Text(
                text = subtitle,
                fontFamily = DevanagariFontFamily,
                fontSize = 13.sp,
                color = if (selected) SoftPaper.copy(alpha = 0.9f) else CocoaMuted
            )
        }
    }
}

@Composable
private fun HindiLetterCardView(
    item: HindiLetterItem,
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
    LaunchedEffect(item.id) {
        onMarkLearned()
        if (autoPlayVoice && voiceState.isHindiAvailable) {
            voiceEngine.speakHindiLetterCard(item.letter, item.word)
        }
    }

    val imageScale by animateFloatAsState(
        targetValue = if (voiceState.isSpeaking) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "hindi_illustration_scale"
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
            title = if (item.isSwar) "स्वर ${index + 1}/$total" else "व्यंजन ${index + 1}/$total",
            accentColor = item.accentColor,
            totalStars = totalStars,
            isMuted = voiceState.isMuted,
            onBack = onBackToGrid,
            onToggleMute = onToggleMute
        )

        if (voiceState.isInitialized && !voiceState.isHindiAvailable) {
            HindiVoiceMissingBanner(onOpenSettings = { voiceEngine.openAndroidTtsSettings() })
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(targetState = item, label = "hindi_letter_card") { letter ->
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
                        Text(
                            text = letter.letter,
                            fontFamily = DevanagariFontFamily,
                            fontSize = 94.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = letter.accentColor
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .size(160.dp)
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
                                    voiceEngine.speakHindiLetterCard(letter.letter, letter.word)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter.emoji,
                                fontSize = 86.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (voiceState.activeStepIndex == 1) letter.accentColor else letter.accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${letter.letter} से ${letter.word}",
                                fontFamily = DevanagariFontFamily,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (voiceState.activeStepIndex == 1) SoftPaper else letter.accentColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = letter.englishMeaning,
                            style = MaterialTheme.typography.titleMedium,
                            color = CocoaMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            VoiceControlBar(
                voiceState = voiceState,
                accentColor = item.accentColor,
                onSpeak = { voiceEngine.speakHindiLetterCard(item.letter, item.word) },
                onReplay = { voiceEngine.replay() },
                onPlayPause = { voiceEngine.togglePlayPause() },
                speakLabel = "सुनें (${item.letter})"
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onTrace,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AquaTeal,
                    contentColor = SoftPaper
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("hindi_trace_button")
            ) {
                Icon(Icons.Rounded.Create, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trace ${item.letter} (अक्षर लिखें)",
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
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
                    .testTag("hindi_prev_button")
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
                    .testTag("hindi_next_button")
            ) {
                Text("Next", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = stringResource(R.string.next_button_desc))
            }
        }
    }
}
