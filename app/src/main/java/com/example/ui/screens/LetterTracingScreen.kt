package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.AlphabetCurriculum
import com.example.data.curriculum.WorldCurriculum
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.FredokaFontFamily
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
import kotlin.math.hypot

enum class TracingCategory(val label: String, val isHindi: Boolean = false) {
    ENGLISH_UPPER("A–Z"),
    ENGLISH_LOWER("a–z"),
    HINDI_SWAR("स्वर", isHindi = true),
    HINDI_VYANJAN("व्यंजन", isHindi = true),
    NUMBERS("0–9")
}

private data class DrawnStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

@Composable
fun LetterTracingScreen(
    initialSymbol: String? = null,
    totalStars: Int,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkTraced: (String) -> Unit,
    onBack: () -> Unit
) {
    val initialCatAndIdx = remember(initialSymbol) {
        if (initialSymbol.isNullOrBlank()) {
            TracingCategory.ENGLISH_UPPER to 0
        } else {
            val upperIdx = AlphabetCurriculum.englishAlphabets.indexOfFirst { it.upper == initialSymbol }
            val swarIdx = AlphabetCurriculum.hindiSwar.indexOfFirst { it.letter == initialSymbol }
            val vyanjanIdx = AlphabetCurriculum.hindiVyanjan.indexOfFirst { it.letter == initialSymbol }
            when {
                upperIdx >= 0 -> TracingCategory.ENGLISH_UPPER to upperIdx
                swarIdx >= 0 -> TracingCategory.HINDI_SWAR to swarIdx
                vyanjanIdx >= 0 -> TracingCategory.HINDI_VYANJAN to vyanjanIdx
                else -> TracingCategory.ENGLISH_UPPER to 0
            }
        }
    }

    var selectedCategory by rememberSaveable { mutableStateOf(initialCatAndIdx.first) }
    var currentIndex by rememberSaveable { mutableIntStateOf(initialCatAndIdx.second) }

    val symbols: List<String> = remember(selectedCategory) {
        when (selectedCategory) {
            TracingCategory.ENGLISH_UPPER -> AlphabetCurriculum.englishAlphabets.map { it.upper }
            TracingCategory.ENGLISH_LOWER -> AlphabetCurriculum.englishAlphabets.map { it.lower }
            TracingCategory.HINDI_SWAR -> AlphabetCurriculum.hindiSwar.map { it.letter }
            TracingCategory.HINDI_VYANJAN -> AlphabetCurriculum.hindiVyanjan.map { it.letter }
            TracingCategory.NUMBERS -> (0..9).map { it.toString() }
        }
    }

    val safeIndex = currentIndex.coerceIn(0, symbols.lastIndex)
    val currentSymbol = symbols[safeIndex]

    val crayonColors = listOf(SunnyCoral, SkyBlue, MeadowGreen, BerryPurple, BubblegumPink, TangerineOrange)
    var selectedColor by remember { mutableStateOf(crayonColors.first()) }

    val strokes = remember(selectedCategory, safeIndex) { mutableStateListOf<DrawnStroke>() }
    var currentPoints by remember(selectedCategory, safeIndex) { mutableStateOf<List<Offset>>(emptyList()) }
    var totalTraceDistance by remember(selectedCategory, safeIndex) { mutableFloatStateOf(0f) }
    var celebrated by remember(selectedCategory, safeIndex) { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    LaunchedEffect(selectedCategory, safeIndex) {
        val lang = if (selectedCategory.isHindi) VoiceLanguage.HINDI else VoiceLanguage.ENGLISH
        if (!selectedCategory.isHindi || voiceState.isHindiAvailable) {
            voiceEngine.speakSingle(currentSymbol, lang)
        }
    }

    fun triggerCelebration() {
        if (celebrated) return
        celebrated = true
        onMarkTraced("${selectedCategory.name}_$currentSymbol")
        if (selectedCategory.isHindi && voiceState.isHindiAvailable) {
            voiceEngine.speakSingle(WorldCurriculum.hindiEncouragements.random(), VoiceLanguage.HINDI)
        } else {
            voiceEngine.speakSingle(WorldCurriculum.englishEncouragements.random(), VoiceLanguage.ENGLISH)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
    ) {
        LittleGeniusTopBar(
            title = "Drawing & Tracing",
            accentColor = AquaTeal,
            totalStars = totalStars,
            isMuted = voiceState.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute
        )

        // Category Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(TracingCategory.entries) { _, cat ->
                val selected = selectedCategory == cat
                Surface(
                    onClick = {
                        selectedCategory = cat
                        currentIndex = 0
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) AquaTeal else SoftPaper,
                    border = BorderStroke(2.dp, AquaTeal),
                    modifier = Modifier.testTag("trace_cat_${cat.name.lowercase()}")
                ) {
                    Text(
                        text = cat.label,
                        fontFamily = if (cat.isHindi) DevanagariFontFamily else FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (selected) SoftPaper else CocoaInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Character Quick Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(symbols) { idx, sym ->
                val selected = idx == safeIndex
                Surface(
                    onClick = { currentIndex = idx },
                    shape = CircleShape,
                    color = if (selected) SunnyCoral else SoftPaper,
                    border = BorderStroke(1.5.dp, if (selected) SunnyCoral else AquaTeal.copy(alpha = 0.4f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = sym,
                            fontFamily = if (selectedCategory.isHindi) DevanagariFontFamily else FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (selected) SoftPaper else CocoaInk
                        )
                    }
                }
            }
        }

        // Drawing Canvas Box with Centered Guide Letter
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(SoftPaper)
                .border(3.dp, AquaTeal.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                .testTag("tracing_canvas_box"),
            contentAlignment = Alignment.Center
        ) {
            // Subtle notebook guide lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), 0f)
                val lineColor = AquaTeal.copy(alpha = 0.22f)
                drawLine(lineColor, Offset(24f, size.height * 0.25f), Offset(size.width - 24f, size.height * 0.25f), strokeWidth = 3f, pathEffect = dash)
                drawLine(lineColor, Offset(24f, size.height * 0.5f), Offset(size.width - 24f, size.height * 0.5f), strokeWidth = 3f, pathEffect = dash)
                drawLine(lineColor, Offset(24f, size.height * 0.75f), Offset(size.width - 24f, size.height * 0.75f), strokeWidth = 3f, pathEffect = dash)
            }

            // Large Translucent Guide Character
            Text(
                text = currentSymbol,
                fontFamily = if (selectedCategory.isHindi) DevanagariFontFamily else FredokaFontFamily,
                fontSize = 210.sp,
                fontWeight = FontWeight.Bold,
                color = CocoaInk.copy(alpha = 0.14f),
                textAlign = TextAlign.Center
            )

            // Finger Drawing Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedCategory, safeIndex, selectedColor) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                val last = currentPoints.lastOrNull()
                                if (last != null) {
                                    totalTraceDistance += hypot(pos.x - last.x, pos.y - last.y)
                                }
                                currentPoints = currentPoints + pos
                                if (totalTraceDistance > 680f && !celebrated) {
                                    triggerCelebration()
                                }
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(DrawnStroke(currentPoints, selectedColor, 26f))
                                    currentPoints = emptyList()
                                }
                            }
                        )
                    }
            ) {
                fun drawPointsPath(pts: List<Offset>, color: Color, width: Float) {
                    if (pts.size == 1) {
                        drawCircle(color = color, radius = width / 2f, center = pts.first())
                        return
                    }
                    if (pts.size < 2) return
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            lineTo(pts[i].x, pts[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                strokes.forEach { s -> drawPointsPath(s.points, s.color, s.width) }
                if (currentPoints.isNotEmpty()) {
                    drawPointsPath(currentPoints, selectedColor, 26f)
                }
            }

            // Encouraging Completion Overlay Pill
            androidx.compose.animation.AnimatedVisibility(
                visible = celebrated,
                enter = fadeIn() + scaleIn(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MeadowGreen,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftPaper)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedCategory.isHindi) "शाबाश! बहुत बढ़िया ⭐" else "Awesome Tracing! ⭐",
                            fontFamily = if (selectedCategory.isHindi) DevanagariFontFamily else FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SoftPaper
                        )
                    }
                }
            }
        }

        // Crayon Color Picker & Clear/Restart/Speak Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                crayonColors.forEach { color ->
                    val chosen = selectedColor == color
                    Box(
                        modifier = Modifier
                            .size(if (chosen) 38.dp else 32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (chosen) 3.dp else 1.5.dp,
                                color = if (chosen) CocoaInk else SoftPaper,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = color }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        val lang = if (selectedCategory.isHindi) VoiceLanguage.HINDI else VoiceLanguage.ENGLISH
                        voiceEngine.speakSingle(currentSymbol, lang)
                    },
                    shape = CircleShape,
                    color = SkyBlue,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak letter", tint = SoftPaper)
                    }
                }
                Surface(
                    onClick = {
                        strokes.clear()
                        currentPoints = emptyList()
                        totalTraceDistance = 0f
                        celebrated = false
                    },
                    shape = CircleShape,
                    color = SunnyCoral,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tracing_clear_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear drawing", tint = SoftPaper)
                    }
                }
                Surface(
                    onClick = {
                        strokes.clear()
                        currentPoints = emptyList()
                        totalTraceDistance = 0f
                        celebrated = false
                        val lang = if (selectedCategory.isHindi) VoiceLanguage.HINDI else VoiceLanguage.ENGLISH
                        voiceEngine.speakSingle(currentSymbol, lang)
                    },
                    shape = CircleShape,
                    color = SunshineGold,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tracing_restart_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Restart tracing", tint = CocoaInk)
                    }
                }
            }
        }

        // Previous / Complete / Next Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { currentIndex = if (safeIndex > 0) safeIndex - 1 else symbols.lastIndex },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftPaper, contentColor = CocoaInk),
                border = BorderStroke(2.dp, AquaTeal),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous")
            }

            Button(
                onClick = { triggerCelebration() },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen),
                modifier = Modifier
                    .weight(1.6f)
                    .height(52.dp)
                    .testTag("tracing_done_button")
            ) {
                Text("I Traced It! ⭐", style = MaterialTheme.typography.titleMedium)
            }

            Button(
                onClick = { currentIndex = if (safeIndex < symbols.lastIndex) safeIndex + 1 else 0 },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AquaTeal),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next")
            }
        }
    }
}
