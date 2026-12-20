package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Futuristic holographic AI Human / Robot avatar rendered with crisp vector Canvas paths,
 * blinking cyan eyes, speaking mouth waveform, glowing crown sensor, chest heart-core,
 * rotating golden orbital ring, and soft breathing aura.
 */
@Composable
fun AiHumanRobotAvatar(
    size: Dp = 64.dp,
    isThinking: Boolean = false,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val inf = if (reducedMotion) null else rememberInfiniteTransition(label = "ai_human_avatar")
    val orbitAngle = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 2400 else 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ai_orbit"
    )?.value ?: 0f

    val breathe = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 900 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ai_breathe"
    )?.value ?: 0.6f

    val blinkCycle = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ai_blink"
    )?.value ?: 0f

    val eyeOpen = when {
        reducedMotion -> 1f
        blinkCycle in 0.88f..0.93f -> 0.14f
        else -> 1f
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) / 2f
        val bobY = if (reducedMotion) 0f else (breathe - 0.5f) * r * 0.08f

        // Outer neon breathing halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isThinking) Color(0xFFFFE57F) else Color(0xFF00F5D4)).copy(alpha = 0.38f + 0.18f * breathe),
                    Color(0xFFFF5DB1).copy(alpha = 0.16f + 0.1f * breathe),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r * 1.02f
            ),
            radius = r * 1.02f,
            center = Offset(cx, cy)
        )

        // Rotating dashed golden-cyan energy ring
        rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF00F5D4),
                        Color(0xFFFFE57F),
                        Color(0xFFFF5DB1),
                        Color(0xFF818CF8),
                        Color(0xFF00F5D4)
                    ),
                    center = Offset(cx, cy)
                ),
                radius = r * 0.90f,
                center = Offset(cx, cy),
                style = Stroke(
                    width = r * 0.055f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.55f, r * 0.25f), 0f),
                    cap = StrokeCap.Round
                )
            )
        }

        // Cosmic navy-indigo glass medallion base
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1E3A8A), Color(0xFF0A1642), Color(0xFF040B24)),
                center = Offset(cx - r * 0.14f, cy - r * 0.2f),
                radius = r * 0.95f
            ),
            radius = r * 0.78f,
            center = Offset(cx, cy)
        )
        drawCircle(
            brush = Brush.linearGradient(
                listOf(Color(0xFF67E8F9), Color(0xFFFFE57F), Color(0xFFF472B6))
            ),
            radius = r * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.045f)
        )

        // --- Humanoid Robot Bust ---
        val bodyCenterY = cy + bobY

        // Shoulders / metallic chest plate
        val shoulderPath = Path().apply {
            moveTo(cx - r * 0.44f, bodyCenterY + r * 0.55f)
            cubicTo(
                cx - r * 0.42f, bodyCenterY + r * 0.26f,
                cx - r * 0.18f, bodyCenterY + r * 0.22f,
                cx, bodyCenterY + r * 0.22f
            )
            cubicTo(
                cx + r * 0.18f, bodyCenterY + r * 0.22f,
                cx + r * 0.42f, bodyCenterY + r * 0.26f,
                cx + r * 0.44f, bodyCenterY + r * 0.55f
            )
            close()
        }
        drawPath(
            shoulderPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8), Color(0xFF334155)),
                startY = bodyCenterY + r * 0.22f,
                endY = bodyCenterY + r * 0.58f
            )
        )
        drawPath(
            shoulderPath,
            color = Color(0xFF38BDF8).copy(alpha = 0.65f),
            style = Stroke(width = r * 0.025f)
        )

        // Glowing romantic-cyan chest core emblem
        drawCircle(
            color = (if (isThinking) Color(0xFFFFE57F) else Color(0xFF00F5D4)).copy(alpha = 0.65f + 0.35f * breathe),
            radius = r * 0.095f,
            center = Offset(cx, bodyCenterY + r * 0.40f)
        )
        drawCircle(
            color = Color.White,
            radius = r * 0.048f,
            center = Offset(cx, bodyCenterY + r * 0.40f)
        )

        // Neck collar
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(cx - r * 0.11f, bodyCenterY + r * 0.14f),
            size = Size(r * 0.22f, r * 0.13f),
            cornerRadius = CornerRadius(r * 0.04f)
        )

        // Antenna / crown neural sensor
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(cx, bodyCenterY - r * 0.38f),
            end = Offset(cx, bodyCenterY - r * 0.53f),
            strokeWidth = r * 0.045f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = (if (isThinking) Color(0xFFFFE57F) else Color(0xFF34D399)).copy(alpha = 0.5f + 0.5f * breathe),
            radius = r * 0.11f,
            center = Offset(cx, bodyCenterY - r * 0.55f)
        )
        drawCircle(
            color = if (isThinking) Color(0xFFFFF8D6) else Color(0xFF6EE7B7),
            radius = r * 0.062f,
            center = Offset(cx, bodyCenterY - r * 0.55f)
        )

        // Side glowing ear-nodes (audio receivers)
        drawRoundRect(
            color = Color(0xFF0EA5E9),
            topLeft = Offset(cx - r * 0.47f, bodyCenterY - r * 0.16f),
            size = Size(r * 0.11f, r * 0.26f),
            cornerRadius = CornerRadius(r * 0.055f)
        )
        drawRoundRect(
            color = Color(0xFFF472B6),
            topLeft = Offset(cx + r * 0.36f, bodyCenterY - r * 0.16f),
            size = Size(r * 0.11f, r * 0.26f),
            cornerRadius = CornerRadius(r * 0.055f)
        )

        // Sculpted pearl-white AI Humanoid Head
        val headW = r * 0.78f
        val headH = r * 0.60f
        val headTop = bodyCenterY - r * 0.39f
        val headLeft = cx - headW / 2f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                startY = headTop,
                endY = headTop + headH
            ),
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(r * 0.26f, r * 0.26f)
        )
        drawRoundRect(
            color = Color(0xFF67E8F9).copy(alpha = 0.55f),
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(r * 0.26f, r * 0.26f),
            style = Stroke(width = r * 0.025f)
        )

        // Glossy curved dark-glass visor face
        val visorW = r * 0.62f
        val visorH = r * 0.36f
        val visorLeft = cx - visorW / 2f
        val visorTop = bodyCenterY - r * 0.27f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF061538), Color(0xFF0F2557), Color(0xFF1E1B4B)),
                start = Offset(visorLeft, visorTop),
                end = Offset(visorLeft + visorW, visorTop + visorH)
            ),
            topLeft = Offset(visorLeft, visorTop),
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
        )

        // Top glass specular glint on visor
        drawArc(
            color = Color.White.copy(alpha = 0.22f),
            startAngle = 195f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(visorLeft + r * 0.05f, visorTop + r * 0.03f),
            size = Size(visorW - r * 0.10f, visorH * 0.55f),
            style = Stroke(width = r * 0.03f, cap = StrokeCap.Round)
        )

        // Expressive glowing human-like cyan eyes
        val eyeY = visorTop + visorH * 0.44f
        val eyeOffsetX = r * 0.145f
        val eyeRx = r * 0.078f
        val eyeRy = (r * 0.088f * eyeOpen).coerceAtLeast(r * 0.018f)
        val eyeColor = if (isThinking) Color(0xFFFFE57F) else Color(0xFF00F5D4)

        listOf(cx - eyeOffsetX, cx + eyeOffsetX).forEach { ex ->
            drawOval(
                color = eyeColor.copy(alpha = 0.35f),
                topLeft = Offset(ex - eyeRx * 1.45f, eyeY - eyeRy * 1.45f),
                size = Size(eyeRx * 2.9f, eyeRy * 2.9f)
            )
            drawOval(
                color = eyeColor,
                topLeft = Offset(ex - eyeRx, eyeY - eyeRy),
                size = Size(eyeRx * 2f, eyeRy * 2f)
            )
            if (eyeOpen > 0.5f) {
                drawCircle(
                    color = Color.White,
                    radius = r * 0.028f,
                    center = Offset(ex - r * 0.022f, eyeY - r * 0.024f)
                )
            }
        }

        // Smiling / Speaking animated mouth LED wave
        val mouthY = visorTop + visorH * 0.78f
        val mouthPath = Path()
        if (isSpeaking || isThinking) {
            val steps = 10
            val mw = r * 0.24f
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val mx = cx - mw / 2f + mw * t
                val wave = sin(t * PI.toFloat() * 3f + orbitAngle * 0.12f) * r * (if (isSpeaking) 0.042f else 0.026f)
                if (i == 0) mouthPath.moveTo(mx, mouthY + wave)
                else mouthPath.lineTo(mx, mouthY + wave)
            }
        } else {
            mouthPath.moveTo(cx - r * 0.105f, mouthY - r * 0.01f)
            mouthPath.quadraticTo(cx, mouthY + r * 0.068f, cx + r * 0.105f, mouthY - r * 0.01f)
        }
        drawPath(
            mouthPath,
            color = if (isThinking) Color(0xFFFFE57F) else Color(0xFFF9A8D4),
            style = Stroke(width = r * 0.036f, cap = StrokeCap.Round)
        )
    }
}
