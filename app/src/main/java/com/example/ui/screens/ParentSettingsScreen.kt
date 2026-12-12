package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LanguagePreference
import com.example.data.local.ParentSettings
import com.example.data.repository.ChildProgressSummary
import com.example.ui.components.LittleGeniusTopBar
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.TangerineOrange
import com.example.ui.theme.WarmCream
import com.example.voice.EnglishAccent
import com.example.voice.SpeechSpeed
import com.example.voice.VoiceEngine
import com.example.voice.VoiceUiState
import kotlin.random.Random

@Composable
fun ParentSettingsScreen(
    settings: ParentSettings,
    progress: ChildProgressSummary,
    voiceState: VoiceUiState,
    voiceEngine: VoiceEngine,
    onToggleMute: () -> Unit,
    onSetAutoPlay: (Boolean) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onSetEnglishAccent: (EnglishAccent) -> Unit,
    onSetSpeechSpeed: (SpeechSpeed) -> Unit,
    onSetLanguagePref: (LanguagePreference) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var gatePassed by rememberSaveable { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
    ) {
        LittleGeniusTopBar(
            title = stringResource(R.string.parent_zone_title),
            accentColor = BerryPurple,
            totalStars = progress.totalStars,
            isMuted = settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute
        )

        if (!gatePassed) {
            ParentalGateView(onUnlocked = { gatePassed = true })
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Learning Progress & Statistics Card
                ParentSectionCard(title = "Child Learning Progress", accent = MeadowGreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadge("Total Stars", "${progress.totalStars} ⭐", SunshineGold, Modifier.weight(1f))
                        StatBadge("Games Played", progress.gamesPlayed.toString(), SkyBlue, Modifier.weight(1f))
                        StatBadge("Avg Score", "${progress.averageQuizPercent}%", MeadowGreen, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    ProgressBarRow("English Alphabets", progress.englishAlphabetsCount, 26, SunnyCoral)
                    ProgressBarRow("Hindi Varnamala", progress.hindiTotalCount, 49, TangerineOrange)
                    ProgressBarRow("Numbers Learned", progress.numbersCount, 100, SkyBlue)
                    ProgressBarRow("Tables Practiced", progress.tablesCount, 10, BerryPurple)
                    ProgressBarRow("General Knowledge", progress.worldItemsCount, 67, MeadowGreen)
                    ProgressBarRow("Letters Traced", progress.tracedCount, 50, AquaTeal)
                }

                // Voice Diagnostics & Setup Card
                ParentSectionCard(title = "Android Voice Status (TTS)", accent = SkyBlue) {
                    VoiceStatusRow(
                        label = "English Voice (${settings.englishAccent.tag})",
                        isAvailable = voiceState.isEnglishAvailable,
                        detail = if (voiceState.isEnglishAvailable) "Installed & Ready" else "Check Android TTS settings"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    VoiceStatusRow(
                        label = "Hindi Voice (hi-IN)",
                        isAvailable = voiceState.isHindiAvailable,
                        detail = voiceState.hindiStatusMessage.ifEmpty { "Checking..." }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { voiceEngine.openAndroidTtsSettings() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("parent_open_tts_settings")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Android TTS Settings")
                        }
                        Surface(
                            onClick = { voiceEngine.refreshVoiceAvailability() },
                            shape = RoundedCornerShape(16.dp),
                            color = WarmCream,
                            border = BorderStroke(1.5.dp, SkyBlue),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Recheck voices", tint = SkyBlue)
                            }
                        }
                    }
                }

                // Voice & Audio Preferences
                ParentSectionCard(title = "Voice & Sound Controls", accent = BerryPurple) {
                    ToggleSettingRow(
                        title = "Auto-Play Voice on Cards",
                        subtitle = "Speak automatically when a learning card opens",
                        checked = settings.autoPlayVoice,
                        onCheckedChange = onSetAutoPlay,
                        testTag = "setting_autoplay_switch"
                    )
                    ToggleSettingRow(
                        title = "Mute All Audio",
                        subtitle = "Silence all spoken voice clips",
                        checked = settings.isMuted,
                        onCheckedChange = { onToggleMute() },
                        testTag = "setting_mute_switch"
                    )
                    ToggleSettingRow(
                        title = "Celebration Voice & Sounds",
                        subtitle = "Friendly praise during games and tracing",
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = onSetSoundEffects,
                        testTag = "setting_sfx_switch"
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("English Accent", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EnglishAccent.entries.forEach { accent ->
                            val selected = settings.englishAccent == accent
                            Surface(
                                onClick = { onSetEnglishAccent(accent) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) BerryPurple else WarmCream,
                                border = BorderStroke(1.5.dp, BerryPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = accent.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) SoftPaper else CocoaInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Voice Speed", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpeechSpeed.entries.forEach { speed ->
                            val selected = settings.speechSpeed == speed
                            Surface(
                                onClick = { onSetSpeechSpeed(speed) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) AquaTeal else WarmCream,
                                border = BorderStroke(1.5.dp, AquaTeal),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = speed.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SoftPaper else CocoaInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Language Preference", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguagePreference.entries.forEach { pref ->
                            val selected = settings.languagePreference == pref
                            Surface(
                                onClick = { onSetLanguagePref(pref) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) TangerineOrange else WarmCream,
                                border = BorderStroke(1.5.dp, TangerineOrange),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = pref.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SoftPaper else CocoaInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Reset Progress Section
                ParentSectionCard(title = "Manage Learning Data", accent = BubblegumPink) {
                    Text(
                        text = "All learning progress is stored privately and offline on this Android device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CocoaMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showResetConfirm = true },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BubblegumPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("parent_reset_progress_button")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Child Progress", style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            shape = RoundedCornerShape(26.dp),
            containerColor = SoftPaper,
            title = { Text("Reset All Progress?", style = MaterialTheme.typography.headlineMedium, color = CocoaInk) },
            text = {
                Text(
                    "This will clear all learned letters, numbers, tables, game scores, and stars on this device.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CocoaMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BubblegumPink)
                ) {
                    Text("Reset Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ParentalGateView(onUnlocked: () -> Unit) {
    var seed by remember { mutableIntStateOf(0) }
    val (a, b) = remember(seed) {
        Random.nextInt(6, 13) to Random.nextInt(4, 10)
    }
    val answer = a + b
    val options = remember(seed) {
        val set = mutableSetOf(answer)
        while (set.size < 4) {
            set.add((answer + Random.nextInt(-5, 6)).coerceAtLeast(2))
        }
        set.shuffled()
    }
    var wrongHint by remember(seed) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = SoftPaper,
            border = BorderStroke(3.dp, BerryPurple),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = BerryPurple,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.parent_gate_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = CocoaInk
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.parent_gate_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = CocoaMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$a + $b = ?",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BerryPurple
                )
                if (wrongHint) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Please try again", style = MaterialTheme.typography.bodyMedium, color = SunnyCoral)
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.forEach { opt ->
                        Button(
                            onClick = {
                                if (opt == answer) {
                                    onUnlocked()
                                } else {
                                    wrongHint = true
                                    seed++
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BerryPurple),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("parent_gate_opt_$opt")
                        ) {
                            Text(opt.toString(), style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentSectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SoftPaper,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.4f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = accent)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = CocoaInk)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = CocoaMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ProgressBarRow(label: String, current: Int, total: Int, color: Color) {
    val fraction = (current.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = CocoaInk)
            Text("$current / $total", style = MaterialTheme.typography.labelLarge, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    }
}

@Composable
private fun VoiceStatusRow(label: String, isAvailable: Boolean, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isAvailable) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
            contentDescription = null,
            tint = if (isAvailable) MeadowGreen else TangerineOrange,
            modifier = Modifier.size(26.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = SoftPaper, checkedTrackColor = MeadowGreen),
            modifier = Modifier.testTag(testTag)
        )
    }
}
