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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.WorldCurriculum
import com.example.data.curriculum.WorldItem
import com.example.data.local.LanguagePreference
import com.example.data.local.ProgressModules
import com.example.ui.components.BouncyKidCard
import com.example.ui.components.ColorSplashIllustration
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.components.ShapeCanvasIllustration
import com.example.ui.components.VoiceControlBar
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.IndigoPlay
import com.example.ui.theme.LimePop
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.TangerineOrange
import com.example.ui.theme.WarmCream
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguage
import com.example.voice.VoiceUiState

enum class WorldCategoryGroup(
    val title: String,
    val accentColor: Color,
    val tab1Title: String,
    val tab2Title: String?
) {
    FRUITS_VEGETABLES("Fruits & Vegetables", MeadowGreen, "Fruits (8)", "Vegetables (6)"),
    ANIMALS_BIRDS("Animals & Birds", LimePop, "Animals (7)", "Birds (5)"),
    COLORS_SHAPES("Colors & Shapes", BubblegumPink, "Colors (9)", "Shapes (6)"),
    BODY_PARTS("Body Parts", AquaTeal, "Body Parts (7)", null),
    DAYS_MONTHS("Days & Months", IndigoPlay, "7 Days", "12 Months")
}

@Composable
fun WorldLearningScreen(
    group: WorldCategoryGroup,
    learnedKeys: Set<String>,
    totalStars: Int,
    autoPlayVoice: Boolean,
    languagePreference: LanguagePreference,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable(group) { mutableIntStateOf(0) }
    var selectedIndex by rememberSaveable(group) { mutableStateOf<Int?>(null) }

    val items: List<WorldItem> = when (group) {
        WorldCategoryGroup.FRUITS_VEGETABLES -> if (selectedTab == 0) WorldCurriculum.fruits else WorldCurriculum.vegetables
        WorldCategoryGroup.ANIMALS_BIRDS -> if (selectedTab == 0) WorldCurriculum.animals else WorldCurriculum.birds
        WorldCategoryGroup.COLORS_SHAPES -> if (selectedTab == 0) WorldCurriculum.colors else WorldCurriculum.shapes
        WorldCategoryGroup.BODY_PARTS -> WorldCurriculum.bodyParts
        WorldCategoryGroup.DAYS_MONTHS -> if (selectedTab == 0) WorldCurriculum.daysOfWeek else WorldCurriculum.monthsOfYear
    }

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    if (selectedIndex != null) {
        BackHandler {
            voiceEngine.stop()
            selectedIndex = null
        }
        val idx = selectedIndex!!.coerceIn(0, items.lastIndex)
        val item = items[idx]
        WorldItemDetailCard(
            item = item,
            index = idx,
            total = items.size,
            totalStars = totalStars,
            autoPlayVoice = autoPlayVoice,
            languagePreference = languagePreference,
            voiceState = voiceState,
            voiceEngine = voiceEngine,
            onToggleMute = onToggleMute,
            onMarkLearned = { onMarkLearned(item.id) },
            onPrevious = { selectedIndex = if (idx > 0) idx - 1 else items.lastIndex },
            onNext = { selectedIndex = if (idx < items.lastIndex) idx + 1 else 0 },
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
                title = group.title,
                accentColor = group.accentColor,
                totalStars = totalStars,
                isMuted = voiceState.isMuted,
                onBack = onBack,
                onToggleMute = onToggleMute
            )

            if (group.tab2Title != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WorldTabButton(
                        text = group.tab1Title,
                        selected = selectedTab == 0,
                        accent = group.accentColor,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("world_tab_0")
                    )
                    WorldTabButton(
                        text = group.tab2Title,
                        selected = selectedTab == 1,
                        accent = group.accentColor,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("world_tab_1")
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(items, key = { _, it -> it.id }) { index, item ->
                    val isLearned = learnedKeys.contains("${ProgressModules.WORLD_KNOWLEDGE}_${item.id}")
                    BouncyKidCard(
                        onClick = { selectedIndex = index },
                        containerColor = item.accentColor.copy(alpha = 0.14f),
                        borderColor = item.accentColor,
                        cornerRadius = 24.dp,
                        testTag = "world_tile_${item.id}"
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
                                when {
                                    item.swatchColor != null -> {
                                        ColorSplashIllustration(
                                            swatchColor = item.swatchColor,
                                            modifier = Modifier.size(66.dp)
                                        )
                                    }
                                    item.shapeVisual != null -> {
                                        ShapeCanvasIllustration(
                                            shapeVisual = item.shapeVisual,
                                            fillColor = item.accentColor,
                                            modifier = Modifier.size(66.dp)
                                        )
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .size(66.dp)
                                                .clip(CircleShape)
                                                .background(SoftPaper)
                                                .border(2.dp, item.accentColor.copy(alpha = 0.4f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(item.emoji, fontSize = 36.sp)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.englishName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = item.hindiName,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = item.accentColor,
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

@Composable
private fun WorldTabButton(
    text: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent else SoftPaper,
        border = BorderStroke(2.dp, accent),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) SoftPaper else CocoaInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp)
        )
    }
}

@Composable
private fun WorldItemDetailCard(
    item: WorldItem,
    index: Int,
    total: Int,
    totalStars: Int,
    autoPlayVoice: Boolean,
    languagePreference: LanguagePreference,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkLearned: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToGrid: () -> Unit
) {
    LaunchedEffect(item.id) {
        onMarkLearned()
        if (autoPlayVoice) {
            voiceEngine.speakBilingualItem(item.englishName, item.hindiName, languagePreference.key)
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
            title = "${item.englishName} (${index + 1}/$total)",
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
            AnimatedContent(targetState = item, label = "world_card_anim") { current ->
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = SoftPaper,
                    shadowElevation = 6.dp,
                    border = BorderStroke(3.dp, current.accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(176.dp)
                                .clickable {
                                    voiceEngine.speakBilingualItem(
                                        current.englishName,
                                        current.hindiName,
                                        languagePreference.key
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                current.swatchColor != null -> ColorSplashIllustration(
                                    swatchColor = current.swatchColor,
                                    modifier = Modifier.size(160.dp)
                                )
                                current.shapeVisual != null -> ShapeCanvasIllustration(
                                    shapeVisual = current.shapeVisual,
                                    fillColor = current.accentColor,
                                    modifier = Modifier.size(164.dp)
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(168.dp)
                                        .clip(CircleShape)
                                        .background(current.accentColor.copy(alpha = 0.16f))
                                        .border(4.dp, current.accentColor.copy(alpha = 0.45f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(current.emoji, fontSize = 90.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = current.englishName,
                            style = MaterialTheme.typography.displayMedium,
                            color = current.accentColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = current.hindiName,
                            fontFamily = DevanagariFontFamily,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = CocoaInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = current.funFact,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CocoaMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                onClick = { voiceEngine.speakSingle(current.englishName, VoiceLanguage.ENGLISH) },
                                shape = RoundedCornerShape(16.dp),
                                color = SkyBlue.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, SkyBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "English 🔊",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SkyBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                            Surface(
                                onClick = { voiceEngine.speakSingle(current.hindiName, VoiceLanguage.HINDI) },
                                shape = RoundedCornerShape(16.dp),
                                color = TangerineOrange.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, TangerineOrange),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "हिंदी 🔊",
                                    fontFamily = DevanagariFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TangerineOrange,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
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
                    voiceEngine.speakBilingualItem(item.englishName, item.hindiName, languagePreference.key)
                },
                onReplay = { voiceEngine.replay() },
                onPlayPause = { voiceEngine.togglePlayPause() },
                speakLabel = "Listen Both"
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
            ) {
                Text("Next", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = stringResource(R.string.next_button_desc))
            }
        }
    }
}
