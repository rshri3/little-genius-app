package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.ShapeVisual
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineGoldContainer
import com.example.voice.VoiceUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BouncyKidCard(
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_card_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .scale(scale)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)

    // Tactile toy-block card with a crisp darker bottom lip
    Box(
        modifier = baseModifier
            .clip(shape)
            .background(borderColor.copy(alpha = 0.85f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(bottom = 5.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(2.dp, borderColor.copy(alpha = 0.45f))
        ) {
            content()
        }
    }
}

@Composable
fun LittleGeniusTopBar(
    title: String,
    accentColor: Color,
    totalStars: Int,
    isMuted: Boolean,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = SoftPaper,
            shadowElevation = 3.dp,
            border = BorderStroke(2.dp, accentColor.copy(alpha = 0.35f)),
            modifier = Modifier
                .size(48.dp)
                .testTag("top_bar_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back_button_desc),
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = CocoaInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SunshineGoldContainer,
            border = BorderStroke(1.5.dp, SunshineGold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = SunshineGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = totalStars.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = CocoaInk
                )
            }
        }

        Surface(
            onClick = onToggleMute,
            shape = CircleShape,
            color = if (isMuted) Color(0xFFFFE2EC) else SoftPaper,
            shadowElevation = 3.dp,
            border = BorderStroke(2.dp, if (isMuted) SunnyCoral else accentColor.copy(alpha = 0.35f)),
            modifier = Modifier
                .size(48.dp)
                .testTag("top_bar_mute_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(if (isMuted) R.string.unmute_button_desc else R.string.mute_button_desc),
                    tint = if (isMuted) SunnyCoral else accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun VoiceControlBar(
    voiceState: VoiceUiState,
    accentColor: Color,
    onSpeak: () -> Unit,
    onReplay: () -> Unit,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    speakLabel: String = "Listen"
) {
    val pulse = rememberInfiniteTransition(label = "speaker_pulse")
    val speakScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (voiceState.isSpeaking) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaker_scale"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Large primary Speaker button
        Button(
            onClick = onSpeak,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = SoftPaper
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            modifier = Modifier
                .height(58.dp)
                .scale(speakScale)
                .testTag("voice_speaker_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.speaker_button_desc),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (voiceState.isSpeaking) "Speaking..." else speakLabel,
                style = MaterialTheme.typography.titleMedium,
                color = SoftPaper
            )
        }

        // Play / Pause button
        Surface(
            onClick = onPlayPause,
            shape = CircleShape,
            color = SoftPaper,
            shadowElevation = 3.dp,
            border = BorderStroke(2.dp, SkyBlue.copy(alpha = 0.55f)),
            modifier = Modifier
                .size(56.dp)
                .testTag("voice_play_pause_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (voiceState.isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (voiceState.isSpeaking) R.string.pause_button_desc else R.string.play_button_desc),
                    tint = SkyBlue,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // Replay button
        Surface(
            onClick = onReplay,
            shape = CircleShape,
            color = SoftPaper,
            shadowElevation = 3.dp,
            border = BorderStroke(2.dp, MeadowGreen.copy(alpha = 0.55f)),
            modifier = Modifier
                .size(56.dp)
                .testTag("voice_replay_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = stringResource(R.string.replay_button_desc),
                    tint = MeadowGreen,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun HindiVoiceMissingBanner(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFFF0D9),
        border = BorderStroke(1.5.dp, Color(0xFFFF9800))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = Color(0xFFE65100),
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Parent Note: Hindi Voice Needed",
                    style = MaterialTheme.typography.titleMedium,
                    color = CocoaInk
                )
                Text(
                    text = "Install Hindi (hi-IN) voice data in Android Text-to-Speech settings for authentic pronunciation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CocoaInk.copy(alpha = 0.8f)
                )
            }
            Surface(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFF9800),
                modifier = Modifier.testTag("banner_open_tts_settings")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = SoftPaper,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Setup",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftPaper
                    )
                }
            }
        }
    }
}

@Composable
fun HindiVoiceMissingDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = SoftPaper,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = SunnyCoral,
                modifier = Modifier.size(40.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.hindi_voice_missing_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = CocoaInk
            )
        },
        text = {
            Text(
                text = stringResource(R.string.hindi_voice_missing_message),
                style = MaterialTheme.typography.bodyLarge,
                color = CocoaInk.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onOpenSettings()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SunnyCoral),
                modifier = Modifier.testTag("dialog_open_tts_settings")
            ) {
                Text(stringResource(R.string.open_tts_settings))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
}

@Composable
fun ShapeCanvasIllustration(
    shapeVisual: ShapeVisual,
    fillColor: Color,
    modifier: Modifier = Modifier.size(150.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.12f
        val stroke = Stroke(width = 7f, cap = StrokeCap.Round)
        val borderColor = CocoaInk.copy(alpha = 0.75f)

        when (shapeVisual) {
            ShapeVisual.CIRCLE -> {
                val r = (minOf(w, h) / 2f) - pad
                drawCircle(color = fillColor, radius = r)
                drawCircle(color = borderColor, radius = r, style = stroke)
            }
            ShapeVisual.SQUARE -> {
                val side = minOf(w, h) - pad * 2
                val topLeft = Offset((w - side) / 2f, (h - side) / 2f)
                drawRoundRect(
                    color = fillColor,
                    topLeft = topLeft,
                    size = Size(side, side),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = borderColor,
                    topLeft = topLeft,
                    size = Size(side, side),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = stroke
                )
            }
            ShapeVisual.RECTANGLE -> {
                val rw = w - pad * 1.4f
                val rh = h * 0.56f
                val topLeft = Offset((w - rw) / 2f, (h - rh) / 2f)
                drawRoundRect(
                    color = fillColor,
                    topLeft = topLeft,
                    size = Size(rw, rh),
                    cornerRadius = CornerRadius(22f, 22f)
                )
                drawRoundRect(
                    color = borderColor,
                    topLeft = topLeft,
                    size = Size(rw, rh),
                    cornerRadius = CornerRadius(22f, 22f),
                    style = stroke
                )
            }
            ShapeVisual.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(w / 2f, pad)
                    lineTo(w - pad, h - pad)
                    lineTo(pad, h - pad)
                    close()
                }
                drawPath(path = path, color = fillColor)
                drawPath(path = path, color = borderColor, style = stroke)
            }
            ShapeVisual.OVAL -> {
                val ow = w * 0.68f
                val oh = h - pad * 1.6f
                val topLeft = Offset((w - ow) / 2f, (h - oh) / 2f)
                drawOval(color = fillColor, topLeft = topLeft, size = Size(ow, oh))
                drawOval(color = borderColor, topLeft = topLeft, size = Size(ow, oh), style = stroke)
            }
            ShapeVisual.STAR -> {
                val cx = w / 2f
                val cy = h / 2f
                val outerR = minOf(w, h) / 2f - pad
                val innerR = outerR * 0.45f
                val path = Path()
                for (i in 0 until 10) {
                    val angle = (-PI / 2.0) + i * (PI / 5.0)
                    val r = if (i % 2 == 0) outerR else innerR
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path = path, color = fillColor)
                drawPath(path = path, color = borderColor, style = stroke)
            }
        }

        // Cute smiling face in the center of every shape!
        val eyeY = if (shapeVisual == ShapeVisual.TRIANGLE) h * 0.58f else h * 0.45f
        val eyeOffset = w * 0.10f
        drawCircle(color = CocoaInk, radius = 6.5f, center = Offset(w / 2f - eyeOffset, eyeY))
        drawCircle(color = CocoaInk, radius = 6.5f, center = Offset(w / 2f + eyeOffset, eyeY))
        val smilePath = Path().apply {
            val sy = eyeY + 12f
            moveTo(w / 2f - 14f, sy)
            quadraticTo(w / 2f, sy + 16f, w / 2f + 14f, sy)
        }
        drawPath(path = smilePath, color = CocoaInk, style = Stroke(width = 5f, cap = StrokeCap.Round))
    }
}

@Composable
fun ColorSplashIllustration(
    swatchColor: Color,
    modifier: Modifier = Modifier.size(150.dp)
) {
    val isWhite = swatchColor == Color.White
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(swatchColor)
            .border(
                width = 6.dp,
                color = if (isWhite) Color(0xFFB0BEC5) else Color.White,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Glossy cartoon highlight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isWhite) 0.25f else 0.45f))
                    .align(Alignment.TopStart)
            )
            Text(
                text = "🎨",
                fontSize = 44.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
