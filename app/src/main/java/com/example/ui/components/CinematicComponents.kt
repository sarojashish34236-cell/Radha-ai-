package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.RadhaMode
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.ElevatedAubergine
import com.example.ui.theme.ObsidianPlum
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.RoyalGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun modeAccentColor(mode: RadhaMode): Color = when (mode) {
    RadhaMode.VILLAIN -> CrimsonGlow
    RadhaMode.ROYAL -> RoyalGold
    RadhaMode.FUNNY -> ElectricMagenta
    RadhaMode.VOICE_CHAT -> RoyalAmethyst
}

fun modeIcon(mode: RadhaMode): ImageVector = when (mode) {
    RadhaMode.VILLAIN -> Icons.Filled.Whatshot
    RadhaMode.ROYAL -> Icons.Filled.AutoAwesome
    RadhaMode.FUNNY -> Icons.Filled.Mood
    RadhaMode.VOICE_CHAT -> Icons.Filled.RecordVoiceOver
}

@Composable
fun CinematicBackdrop(
    activeMode: RadhaMode,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val accent by animateColorAsState(
        targetValue = modeAccentColor(activeMode),
        animationSpec = tween(600),
        label = "mode_accent"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPlum)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_cinematic_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.45f)
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ObsidianPlum.copy(alpha = 0.72f),
                        DeepRoyalPurple.copy(alpha = 0.50f),
                        ObsidianPlum.copy(alpha = 0.90f)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.22f),
                    radius = size.width * 0.85f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.22f),
                radius = size.width * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RoyalAmethyst.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.78f),
                    radius = size.width * 0.70f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.78f),
                radius = size.width * 0.70f
            )
        }
        content()
    }
}

@Composable
fun RadhaVoiceOrb(
    activeMode: RadhaMode,
    isListening: Boolean,
    isSpeaking: Boolean,
    isThinking: Boolean,
    rmsNormalized: Float,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp
) {
    val accent by animateColorAsState(
        targetValue = modeAccentColor(activeMode),
        animationSpec = tween(500),
        label = "orb_accent"
    )
    val infinite = rememberInfiniteTransition(label = "orb_transition")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isThinking || isListening) 4200 else 12000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = if (isSpeaking || isListening || isThinking) 1.07f else 1.01f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isSpeaking || isListening) 650 else 1900,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )
    val rmsScale by animateFloatAsState(
        targetValue = if (isListening) 1f + rmsNormalized * 0.12f else 1f,
        animationSpec = spring(stiffness = 380f),
        label = "rms_scale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension / 2f

            // Soft outer aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = if (isSpeaking || isListening) 0.48f else 0.25f),
                        RoyalAmethyst.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * pulse
                ),
                radius = baseRadius * pulse,
                center = center
            )

            // Rotating glowing arc ring
            rotate(degrees = rotation, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent,
                            RoyalAmethyst,
                            if (activeMode == RadhaMode.ROYAL) RoyalGold else CrimsonPrimary,
                            Color.Transparent
                        ),
                        center = center
                    ),
                    radius = baseRadius * 0.84f,
                    center = center,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Radial waveform ticks when speaking or listening
            if (isSpeaking || isListening || isThinking) {
                val barCount = 32
                val innerR = baseRadius * 0.74f
                for (i in 0 until barCount) {
                    val angleDeg = (360f / barCount) * i + rotation * 0.35f
                    val rad = angleDeg * (PI / 180f)
                    val wave = sin(i * 1.4f + rotation * 0.12f).toFloat()
                    val energy = if (isListening) (0.35f + rmsNormalized * 0.65f) else 0.72f
                    val len = (4.dp.toPx() + (wave * 0.5f + 0.5f) * 11.dp.toPx()) * energy
                    val sx = center.x + cos(rad).toFloat() * innerR
                    val sy = center.y + sin(rad).toFloat() * innerR
                    val ex = center.x + cos(rad).toFloat() * (innerR + len)
                    val ey = center.y + sin(rad).toFloat() * (innerR + len)
                    drawLine(
                        color = if (i % 2 == 0) accent else RoyalAmethyst,
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Portrait Avatar
        Box(
            modifier = Modifier
                .size(size * 0.68f)
                .scale(rmsScale * (if (isSpeaking) pulse else 1f))
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(accent, RoyalAmethyst, accent)
                    ),
                    shape = CircleShape
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_radha_avatar),
                contentDescription = stringResource(id = R.string.cd_radha_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun CinematicWaveBars(
    active: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 18
) {
    val infinite = rememberInfiniteTransition(label = "wave_bars")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Row(
        modifier = modifier.height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val fraction = if (active) {
                val raw = (sin(phase + i * 0.65f) * 0.5f + 0.5f)
                0.22f + raw * 0.78f
            } else {
                0.18f + (sin(i * 0.9f) * 0.5f + 0.5f) * 0.14f
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(26.dp * fraction)
                    .clip(RoundedCornerShape(50))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (active) 1f else 0.45f),
                                RoyalAmethyst.copy(alpha = if (active) 0.85f else 0.30f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun GlassPlumCard(
    modifier: Modifier = Modifier,
    accentBorder: Color? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = ElevatedAubergine.copy(alpha = 0.82f),
        border = BorderStroke(
            width = if (accentBorder != null) 1.2.dp else 1.dp,
            color = accentBorder?.copy(alpha = 0.68f) ?: PlumBorder.copy(alpha = 0.65f)
        ),
        tonalElevation = 4.dp
    ) {
        content()
    }
}

@Composable
fun ModePillBadge(
    mode: RadhaMode,
    modifier: Modifier = Modifier
) {
    val accent = modeAccentColor(mode)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = modeIcon(mode),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = mode.badge,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
fun EmptyStageState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = RoyalAmethyst.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, RoyalAmethyst.copy(alpha = 0.4f)),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CrimsonGlow,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
