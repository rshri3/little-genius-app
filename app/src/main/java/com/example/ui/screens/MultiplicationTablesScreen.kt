package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.NumbersAndTablesCurriculum
import com.example.data.curriculum.WorldCurriculum
import com.example.data.local.ProgressModules
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleContainer
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.WarmCream
import com.example.voice.SpeechPhrase
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguage
import com.example.voice.VoiceUiState
import kotlin.random.Random

private enum class TableMode(val label: String) {
    LEARN("Learn Table"),
    PRACTICE("Practice"),
    QUIZ("Quiz")
}

@Composable
fun MultiplicationTablesScreen(
    learnedKeys: Set<String>,
    totalStars: Int,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onMarkTablePracticed: (Int) -> Unit,
    onRecordQuizScore: (score: Int, total: Int, stars: Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedTable by rememberSaveable { mutableIntStateOf(2) }
    var activeMode by rememberSaveable { mutableStateOf(TableMode.LEARN) }
    var highlightedMultiplier by remember { mutableIntStateOf(-1) }

    val tableRows = remember(selectedTable) {
        NumbersAndTablesCurriculum.multiplicationTable(selectedTable)
    }

    DisposableEffect(Unit) {
        onDispose { voiceEngine.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
    ) {
        LittleGeniusTopBar(
            title = "Multiplication Tables",
            accentColor = BerryPurple,
            totalStars = totalStars,
            isMuted = voiceState.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute
        )

        // Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TableMode.entries.forEach { mode ->
                val selected = activeMode == mode
                Surface(
                    onClick = {
                        voiceEngine.stop()
                        highlightedMultiplier = -1
                        activeMode = mode
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) BerryPurple else SoftPaper,
                    border = BorderStroke(2.dp, BerryPurple),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("table_mode_${mode.name.lowercase()}")
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) SoftPaper else CocoaInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        // Table Number Selector (1..10)
        if (activeMode != TableMode.QUIZ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items((1..10).toList()) { num ->
                    val selected = selectedTable == num
                    val practiced = learnedKeys.contains("${ProgressModules.TABLES}_$num")
                    Surface(
                        onClick = {
                            voiceEngine.stop()
                            highlightedMultiplier = -1
                            selectedTable = num
                            onMarkTablePracticed(num)
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SunnyCoral else SoftPaper,
                        border = BorderStroke(2.dp, if (selected) SunnyCoral else BerryPurple.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("table_select_$num")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Table $num",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) SoftPaper else CocoaInk
                            )
                            if (practiced) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (selected) SunshineGold else SunshineGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        when (activeMode) {
            TableMode.LEARN -> {
                // Play Complete Table Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            onMarkTablePracticed(selectedTable)
                            val phrases = tableRows.map { row ->
                                SpeechPhrase(
                                    text = row.spokenEnglish,
                                    language = VoiceLanguage.ENGLISH,
                                    pauseAfterMs = 520L,
                                    stepIndex = row.multiplier
                                )
                            }
                            voiceEngine.speakSequence(
                                phrases = phrases,
                                onStep = { step -> highlightedMultiplier = step },
                                onComplete = { highlightedMultiplier = -1 }
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen, contentColor = SoftPaper),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("table_play_all_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play Table of $selectedTable", style = MaterialTheme.typography.titleMedium)
                    }

                    Surface(
                        onClick = { voiceEngine.togglePlayPause() },
                        shape = CircleShape,
                        color = SoftPaper,
                        border = BorderStroke(2.dp, SkyBlue),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("table_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (voiceState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or pause",
                                tint = SkyBlue
                            )
                        }
                    }

                    Surface(
                        onClick = { voiceEngine.replay() },
                        shape = CircleShape,
                        color = SoftPaper,
                        border = BorderStroke(2.dp, BerryPurple),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("table_replay_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Replay", tint = BerryPurple)
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(tableRows, key = { "${it.table}_${it.multiplier}" }) { row ->
                        val isHighlighted = highlightedMultiplier == row.multiplier && voiceState.isSpeaking
                        val bg by animateColorAsState(
                            targetValue = if (isHighlighted) BerryPurpleContainer else SoftPaper,
                            label = "row_bg"
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = bg,
                            border = BorderStroke(
                                width = if (isHighlighted) 3.dp else 1.5.dp,
                                color = if (isHighlighted) BerryPurple else BerryPurple.copy(alpha = 0.25f)
                            ),
                            shadowElevation = if (isHighlighted) 5.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMarkTablePracticed(selectedTable)
                                    highlightedMultiplier = row.multiplier
                                    voiceEngine.speakSequence(
                                        phrases = listOf(
                                            SpeechPhrase(
                                                text = row.spokenEnglish,
                                                language = VoiceLanguage.ENGLISH,
                                                pauseAfterMs = 0L,
                                                stepIndex = row.multiplier
                                            )
                                        ),
                                        onComplete = { highlightedMultiplier = -1 }
                                    )
                                }
                                .testTag("table_row_${row.multiplier}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "${row.table}  ×  ${row.multiplier}  =  ${row.product}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (isHighlighted) BerryPurple else CocoaInk
                                    )
                                    Text(
                                        text = row.spokenEnglish,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CocoaMuted
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (isHighlighted) BerryPurple else BerryPurpleContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Speak equation",
                                            tint = if (isHighlighted) SoftPaper else BerryPurple,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            TableMode.PRACTICE -> {
                TablePracticeSection(
                    tableNumber = selectedTable,
                    voiceEngine = voiceEngine,
                    onMarkPracticed = { onMarkTablePracticed(selectedTable) }
                )
            }

            TableMode.QUIZ -> {
                MultiplicationQuizSection(
                    voiceEngine = voiceEngine,
                    onQuizCompleted = onRecordQuizScore
                )
            }
        }
    }
}

@Composable
private fun TablePracticeSection(
    tableNumber: Int,
    voiceEngine: VoiceEngine,
    onMarkPracticed: () -> Unit
) {
    var multiplier by remember(tableNumber) { mutableIntStateOf(Random.nextInt(1, 11)) }
    var feedback by remember(tableNumber, multiplier) { mutableStateOf("") }
    var solved by remember(tableNumber, multiplier) { mutableStateOf(false) }

    val correct = tableNumber * multiplier
    val options = remember(tableNumber, multiplier) {
        val set = mutableSetOf(correct)
        while (set.size < 4) {
            val delta = Random.nextInt(-3, 5) * tableNumber
            val candidate = (correct + if (delta == 0) tableNumber else delta).coerceAtLeast(1)
            set.add(candidate)
        }
        set.shuffled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SoftPaper,
            border = BorderStroke(3.dp, BerryPurple),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Practice Table of $tableNumber",
                    style = MaterialTheme.typography.titleMedium,
                    color = BerryPurple
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$tableNumber × $multiplier = ?",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.displayMedium,
                    color = CocoaInk
                )
                if (feedback.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (solved) MeadowGreen else SunnyCoral,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.take(2).forEach { opt ->
                PracticeAnswerButton(
                    value = opt,
                    onClick = {
                        if (opt == correct) {
                            solved = true
                            onMarkPracticed()
                            val praise = WorldCurriculum.englishEncouragements.random()
                            feedback = "⭐ $praise $tableNumber × $multiplier = $correct"
                            voiceEngine.speakSingle(praise, VoiceLanguage.ENGLISH)
                        } else {
                            feedback = WorldCurriculum.gentleTryAgainEnglish.random()
                            voiceEngine.speakSingle("Almost! Try another one!", VoiceLanguage.ENGLISH)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.drop(2).forEach { opt ->
                PracticeAnswerButton(
                    value = opt,
                    onClick = {
                        if (opt == correct) {
                            solved = true
                            onMarkPracticed()
                            val praise = WorldCurriculum.englishEncouragements.random()
                            feedback = "⭐ $praise $tableNumber × $multiplier = $correct"
                            voiceEngine.speakSingle(praise, VoiceLanguage.ENGLISH)
                        } else {
                            feedback = WorldCurriculum.gentleTryAgainEnglish.random()
                            voiceEngine.speakSingle("Almost! Try another one!", VoiceLanguage.ENGLISH)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                multiplier = ((multiplier % 10) + 1)
            },
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SunnyCoral),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("table_practice_next")
        ) {
            Text("Next Question", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PracticeAnswerButton(
    value: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SkyBlue, contentColor = SoftPaper),
        modifier = modifier.height(66.dp)
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineLarge,
            color = SoftPaper
        )
    }
}

@Composable
private fun MultiplicationQuizSection(
    voiceEngine: VoiceEngine,
    onQuizCompleted: (score: Int, total: Int, stars: Int) -> Unit
) {
    val totalQuestions = 5
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey) {
        List(totalQuestions) {
            val a = Random.nextInt(1, 11)
            val b = Random.nextInt(1, 11)
            a to b
        }
    }
    var currentIndex by remember(roundKey) { mutableIntStateOf(0) }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var finished by remember(roundKey) { mutableStateOf(false) }
    var message by remember(roundKey, currentIndex) { mutableStateOf("") }

    if (finished) {
        val stars = score.coerceAtLeast(1)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MeadowGreen,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Super Math Star!", style = MaterialTheme.typography.headlineLarge, color = CocoaInk)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You scored $score out of $totalQuestions and won $stars ⭐!",
                style = MaterialTheme.typography.titleLarge,
                color = BerryPurple,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = { roundKey++ },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MeadowGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Play New Quiz", style = MaterialTheme.typography.titleMedium)
            }
        }
    } else {
        val (a, b) = questions[currentIndex]
        val correct = a * b
        val choices = remember(roundKey, currentIndex) {
            val set = mutableSetOf(correct)
            while (set.size < 4) {
                val cand = (correct + Random.nextInt(-8, 10)).coerceAtLeast(1)
                set.add(cand)
            }
            set.shuffled()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Question ${currentIndex + 1} of $totalQuestions • Score: $score",
                style = MaterialTheme.typography.titleMedium,
                color = CocoaMuted
            )
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = SoftPaper,
                border = BorderStroke(3.dp, SunnyCoral),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$a × $b = ?",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displayMedium,
                        color = CocoaInk
                    )
                    if (message.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(message, style = MaterialTheme.typography.titleMedium, color = MeadowGreen)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            choices.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { opt ->
                        PracticeAnswerButton(
                            value = opt,
                            onClick = {
                                if (opt == correct) {
                                    score++
                                    val praise = WorldCurriculum.englishEncouragements.random()
                                    message = "⭐ $praise"
                                    voiceEngine.speakSingle(praise, VoiceLanguage.ENGLISH)
                                } else {
                                    message = "Good try! $a × $b is $correct"
                                    voiceEngine.speakSingle("Good try! $a times $b is $correct", VoiceLanguage.ENGLISH)
                                }
                                if (currentIndex + 1 < totalQuestions) {
                                    currentIndex++
                                } else {
                                    finished = true
                                    val earned = score.coerceAtLeast(1)
                                    onQuizCompleted(score, totalQuestions, earned)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
