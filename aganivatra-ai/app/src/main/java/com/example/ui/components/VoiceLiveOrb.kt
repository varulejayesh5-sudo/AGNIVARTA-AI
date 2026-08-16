package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun VoiceLiveOrb(
    isSpeaking: Boolean,
    isListening: Boolean,
    soundLevel: Float = 0f,
    size: Dp = 220.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")

    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val rotationAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val dynamicPulse = if (isSpeaking || isListening) {
        (scaleAnim + soundLevel * 0.25f).coerceIn(0.9f, 1.35f)
    } else {
        scaleAnim
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer Ethereal Glow
        Box(
            modifier = Modifier
                .size(size * 0.95f * dynamicPulse)
                .blur(32.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF818CF8).copy(alpha = 0.6f),
                            Color(0xFF38BDF8).copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Mid Orb with shifting gradients
        Box(
            modifier = Modifier
                .size(size * 0.85f * dynamicPulse)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF818CF8),
                            Color(0xFF93C5FD),
                            Color(0xFFEDE9FE)
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.size(size * 0.85f * dynamicPulse)) {
                val centerOffset = Offset(this.size.width / 2, this.size.height / 2)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.8f),
                            Color(0xFFA5B4FC).copy(alpha = 0.4f),
                            Color.Transparent
                        ),
                        center = centerOffset.copy(y = centerOffset.y * 0.7f),
                        radius = this.size.width * 0.45f
                    )
                )
            }
        }
    }
}
