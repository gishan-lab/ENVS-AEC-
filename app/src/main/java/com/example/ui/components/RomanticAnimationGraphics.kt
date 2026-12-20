package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val NeonPink = Color(0xFFFF3E9D)
internal val NeonPinkSoft = Color(0xFFFF7EC3)
internal val NeonPurple = Color(0xFF9E3DFF)
internal val NeonBlue = Color(0xFF38B6FF)
internal val NeonGreen = Color(0xFF28E07B)
internal val NeonOrange = Color(0xFFFF8C2B)
internal val NeonTeal = Color(0xFF1CE8D8)
internal val NeonGold = Color(0xFFFFD54F)
internal val RoseCrimson = Color(0xFFE11D48)
internal val RoseDeep = Color(0xFF9F1239)
internal val RoseLeaf = Color(0xFF15803D)
internal val RoseLeafLight = Color(0xFF4ADE80)

private fun DrawScope.drawHeartPath(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f,
    strokeWidth: Float = 0f
) {
    val path = Path().apply {
        val topCurveY = center.y - radius * 0.28f
        moveTo(center.x, center.y + radius * 0.92f)
        cubicTo(
            center.x - radius * 1.35f, center.y + radius * 0.12f,
            center.x - radius * 0.95f, center.y - radius * 1.05f,
            center.x, topCurveY
        )
        cubicTo(
            center.x + radius * 0.95f, center.y - radius * 1.05f,
            center.x + radius * 1.35f, center.y + radius * 0.12f,
            center.x, center.y + radius * 0.92f
        )
        close()
    }
    if (strokeWidth > 0f) {
        drawPath(path, color = color.copy(alpha = alpha), style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    } else {
        drawPath(path, color = color.copy(alpha = alpha))
    }
}

private fun DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f
) {
    val p = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(p, color = color.copy(alpha = alpha))
}

@Composable
fun RomanticAmbientBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "romantic_ambient_bg")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift_phase"
    )
    val twinklePhase by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val auraAlpha = if (isDark) 0.16f else 0.09f
        val pinkOrbX = w * (0.18f + 0.04f * sin(driftPhase))
        val pinkOrbY = h * (0.28f + 0.03f * cos(driftPhase))
        val purpleOrbX = w * (0.82f - 0.04f * cos(driftPhase))
        val purpleOrbY = h * (0.62f + 0.04f * sin(driftPhase))

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPink.copy(alpha = auraAlpha), Color.Transparent),
                center = Offset(pinkOrbX, pinkOrbY),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(pinkOrbX, pinkOrbY)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPurple.copy(alpha = auraAlpha * 0.9f), Color.Transparent),
                center = Offset(purpleOrbX, purpleOrbY),
                radius = w * 0.7f
            ),
            radius = w * 0.7f,
            center = Offset(purpleOrbX, purpleOrbY)
        )

        // Subtle floating mini glowing hearts spread gently around canvas edges
        val heartSeeds = listOf(
            Triple(0.08f, 0.22f, 9f),
            Triple(0.92f, 0.33f, 8f),
            Triple(0.06f, 0.56f, 7.5f),
            Triple(0.91f, 0.72f, 10f),
            Triple(0.11f, 0.84f, 8.5f),
            Triple(0.86f, 0.18f, 7f)
        )
        heartSeeds.forEachIndexed { idx, (fx, fy, baseR) ->
            val phaseOffset = idx * 1.1f
            val floatY = sin(driftPhase + phaseOffset) * 14f
            val floatX = cos(driftPhase * 0.7f + phaseOffset) * 6f
            val cx = w * fx + floatX
            val cy = h * fy + floatY
            val heartAlpha = (if (isDark) 0.42f else 0.24f) * (0.65f + 0.35f * sin(driftPhase + idx))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPink.copy(alpha = heartAlpha * 0.7f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = baseR * 2.4f
                ),
                radius = baseR * 2.4f,
                center = Offset(cx, cy)
            )
            drawHeartPath(
                center = Offset(cx, cy),
                radius = baseR,
                color = if (idx % 2 == 0) NeonPink else RoseCrimson,
                alpha = heartAlpha
            )
        }

        // Twinkling tiny sparkles
        val sparkles = listOf(
            Offset(0.15f * w, 0.36f * h),
            Offset(0.84f * w, 0.46f * h),
            Offset(0.24f * w, 0.76f * h),
            Offset(0.74f * w, 0.88f * h)
        )
        sparkles.forEachIndexed { idx, pt ->
            val a = (if (isDark) 0.55f else 0.32f) * if (idx % 2 == 0) twinklePhase else (1.35f - twinklePhase).coerceIn(0.25f, 1f)
            drawSparkleStar(
                center = pt,
                radius = 5.5f + (idx % 2) * 2.5f,
                color = if (idx % 2 == 0) NeonGold else NeonPinkSoft,
                alpha = a
            )
        }
    }
}

@Composable
fun RomanticHangingHeartsOverlay(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hanging_hearts")
    val sway by transition.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hanging_hearts_sway"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hanging_hearts_glow"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strings = listOf(
            Triple(0.18f, 0.30f, 5.5f),
            Triple(0.42f, 0.48f, 6.2f),
            Triple(0.66f, 0.66f, 7.2f),
            Triple(0.88f, 0.84f, 6.8f)
        )
        strings.forEachIndexed { idx, (fx, fyRatio, rDp) ->
            val xTop = w * fx
            val r = rDp.dp.toPx()
            val swayX = sway * (0.6f + idx * 0.25f)
            val center = Offset(xTop + swayX, h * fyRatio)
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(xTop, 0f),
                end = Offset(center.x, center.y - r * 0.4f),
                strokeWidth = 1.dp.toPx()
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPink.copy(alpha = 0.48f * glowAlpha), Color.Transparent),
                    center = center,
                    radius = r * 2.2f
                ),
                radius = r * 2.2f,
                center = center
            )
            drawHeartPath(
                center = center,
                radius = r,
                color = NeonPink,
                alpha = 0.92f
            )
            drawHeartPath(
                center = center,
                radius = r * 0.72f,
                color = Color(0xFFFFB3D9),
                alpha = 0.55f * glowAlpha
            )
        }
    }
}

@Composable
fun RomanticCoupleHeartIllustration(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hero_couple_heart")
    val pulse by transition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_heart_pulse"
    )
    val bookFloat by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_couple_book_float"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.52f, h * 0.48f)
        val heartRadius = minOf(w, h) * 0.36f * pulse

        // Outer neon pink-purple radial halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonPink.copy(alpha = 0.52f),
                    NeonPurple.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = center,
                radius = minOf(w, h) * 0.55f
            ),
            radius = minOf(w, h) * 0.55f,
            center = center
        )

        // Glowing Heart silhouette behind the romantic study couple
        drawHeartPath(
            center = center,
            radius = heartRadius,
            color = Color(0xFFFF4D9E),
            alpha = 0.32f
        )
        drawHeartPath(
            center = center,
            radius = heartRadius,
            color = Color(0xFFFF9CE0),
            alpha = 0.92f,
            strokeWidth = 2.2.dp.toPx()
        )

        // Warm romantic sunset sky backdrop inside bottom rim + horizon trees
        val baseY = h * 0.88f
        val horizonPath = Path().apply {
            moveTo(0f, baseY)
            lineTo(w * 0.14f, baseY - h * 0.10f)
            lineTo(w * 0.24f, baseY)
            lineTo(w * 0.78f, baseY)
            lineTo(w * 0.88f, baseY - h * 0.14f)
            lineTo(w, baseY)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(horizonPath, color = Color(0xFF0A143A).copy(alpha = 0.85f))

        // Stylized couple silhouettes facing each other inside the glowing heart
        val leftX = center.x - heartRadius * 0.28f
        val rightX = center.x + heartRadius * 0.28f
        val shoulderY = center.y + heartRadius * 0.38f

        // Partner 1 (left silhouette)
        drawCircle(
            color = Color(0xFF141736),
            radius = heartRadius * 0.22f,
            center = Offset(leftX, center.y - heartRadius * 0.02f)
        )
        val bodyLeft = Path().apply {
            moveTo(leftX - heartRadius * 0.34f, baseY)
            quadraticTo(leftX - heartRadius * 0.18f, shoulderY * 0.92f, leftX + heartRadius * 0.08f, shoulderY * 0.94f)
            lineTo(leftX + heartRadius * 0.24f, baseY)
            close()
        }
        drawPath(bodyLeft, color = Color(0xFF141736))

        // Partner 2 (right silhouette)
        drawCircle(
            color = Color(0xFF191C40),
            radius = heartRadius * 0.20f,
            center = Offset(rightX, center.y + heartRadius * 0.05f)
        )
        val bodyRight = Path().apply {
            moveTo(rightX - heartRadius * 0.22f, baseY)
            lineTo(rightX - heartRadius * 0.08f, shoulderY * 0.96f)
            quadraticTo(rightX + heartRadius * 0.20f, shoulderY * 0.95f, rightX + heartRadius * 0.34f, baseY)
            close()
        }
        drawPath(bodyRight, color = Color(0xFF191C40))

        // Subtle rim-light outlines on the silhouettes
        drawCircle(
            color = Color(0xFFFF85CC).copy(alpha = 0.72f),
            radius = heartRadius * 0.22f,
            center = Offset(leftX, center.y - heartRadius * 0.02f),
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFFFB74D).copy(alpha = 0.72f),
            radius = heartRadius * 0.20f,
            center = Offset(rightX, center.y + heartRadius * 0.05f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Small floating glowing open book + golden sparkle + mini heart
        translate(top = bookFloat) {
            val bx = w * 0.18f
            val by = h * 0.22f
            val bw = 15.dp.toPx()
            val bh = 10.dp.toPx()
            drawRoundRect(
                color = Color(0xFFE0F2FE),
                topLeft = Offset(bx - bw * 0.5f, by),
                size = Size(bw * 0.48f, bh),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(bx + bw * 0.02f, by),
                size = Size(bw * 0.48f, bh),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            drawHeartPath(
                center = Offset(w * 0.85f, h * 0.18f),
                radius = 5.dp.toPx(),
                color = NeonPink,
                alpha = 0.95f
            )
            drawSparkleStar(
                center = Offset(w * 0.25f, h * 0.12f),
                radius = 4.5.dp.toPx(),
                color = NeonGold,
                alpha = 0.9f
            )
        }
    }
}

@Composable
fun Animated3DBookCoursesGraphic(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "3d_book_courses")
    val openFactor by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "book_open_factor"
    )
    val heartFloat by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "book_heart_rise"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val bookBottomY = h * 0.84f
        val bookTopY = h * 0.34f
        val halfSpan = w * (0.31f + 0.07f * openFactor)
        val archRise = h * (0.06f + 0.06f * openFactor)

        // Outer dark navy 3D book cover shadow
        val coverPath = Path().apply {
            moveTo(cx - halfSpan - 3.dp.toPx(), bookTopY + 3.dp.toPx())
            lineTo(cx, bookTopY + 8.dp.toPx())
            lineTo(cx + halfSpan + 3.dp.toPx(), bookTopY + 3.dp.toPx())
            lineTo(cx + halfSpan + 3.dp.toPx(), bookBottomY)
            lineTo(cx, bookBottomY + 5.dp.toPx())
            lineTo(cx - halfSpan - 3.dp.toPx(), bookBottomY)
            close()
        }
        drawPath(coverPath, color = Color(0xFF0A2463))

        // Left & Right curved open 3D book pages
        val leftPage = Path().apply {
            moveTo(cx, bookTopY + 5.dp.toPx())
            quadraticTo(cx - halfSpan * 0.55f, bookTopY - archRise, cx - halfSpan, bookTopY + 2.dp.toPx())
            lineTo(cx - halfSpan, bookBottomY - 3.dp.toPx())
            quadraticTo(cx - halfSpan * 0.55f, bookBottomY - archRise * 0.8f, cx, bookBottomY + 2.dp.toPx())
            close()
        }
        val rightPage = Path().apply {
            moveTo(cx, bookTopY + 5.dp.toPx())
            quadraticTo(cx + halfSpan * 0.55f, bookTopY - archRise, cx + halfSpan, bookTopY + 2.dp.toPx())
            lineTo(cx + halfSpan, bookBottomY - 3.dp.toPx())
            quadraticTo(cx + halfSpan * 0.55f, bookBottomY - archRise * 0.8f, cx, bookBottomY + 2.dp.toPx())
            close()
        }
        drawPath(leftPage, color = Color(0xFFEAF4FF))
        drawPath(rightPage, color = Color.White)
        drawLine(
            color = Color(0xFF93C5FD),
            start = Offset(cx, bookTopY + 5.dp.toPx()),
            end = Offset(cx, bookBottomY + 2.dp.toPx()),
            strokeWidth = 1.4.dp.toPx()
        )
        // Page text lines
        listOf(0.49f, 0.60f, 0.71f).forEach { yRatio ->
            drawLine(
                color = Color(0xFF93C5FD).copy(alpha = 0.75f),
                start = Offset(cx - halfSpan * 0.78f, h * yRatio),
                end = Offset(cx - halfSpan * 0.22f, h * yRatio),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF93C5FD).copy(alpha = 0.75f),
                start = Offset(cx + halfSpan * 0.22f, h * yRatio),
                end = Offset(cx + halfSpan * 0.78f, h * yRatio),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Graduation cap perched on top
        val capY = bookTopY - 2.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx, capY - 10.dp.toPx())
            lineTo(cx + 13.dp.toPx(), capY - 4.dp.toPx())
            lineTo(cx, capY + 2.dp.toPx())
            lineTo(cx - 13.dp.toPx(), capY - 4.dp.toPx())
            close()
        }
        drawPath(diamond, color = Color(0xFF111827))
        drawPath(diamond, color = NeonGold, style = Stroke(width = 0.9.dp.toPx()))
        drawLine(
            color = NeonGold,
            start = Offset(cx + 11.dp.toPx(), capY - 3.dp.toPx()),
            end = Offset(cx + 13.dp.toPx(), capY + 6.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Two small floating glowing pink hearts above the open book
        val yRise1 = h * (0.28f - 0.16f * heartFloat)
        val alpha1 = (1f - heartFloat).coerceIn(0.15f, 0.95f)
        drawHeartPath(Offset(cx - 12.dp.toPx(), yRise1), 3.6.dp.toPx(), NeonPink, alpha = alpha1)
        val f2 = (heartFloat + 0.5f) % 1f
        val yRise2 = h * (0.30f - 0.18f * f2)
        val alpha2 = (1f - f2).coerceIn(0.15f, 0.95f)
        drawHeartPath(Offset(cx + 13.dp.toPx(), yRise2), 3.1.dp.toPx(), NeonPinkSoft, alpha = alpha2)
    }
}

@Composable
fun AnimatedBrainNotesGraphic(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "3d_brain_notes")
    val heartbeat by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brain_heartbeat"
    )
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "brain_orbit_angle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.52f)
        val baseR = minOf(w, h) * 0.28f * heartbeat

        // Heartbeat pink-purple neon aura behind brain
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPink.copy(alpha = 0.55f), NeonPurple.copy(alpha = 0.25f), Color.Transparent),
                center = c,
                radius = minOf(w, h) * 0.52f * heartbeat
            ),
            radius = minOf(w, h) * 0.52f * heartbeat,
            center = c
        )

        // Left & Right 3D glowing brain lobes
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFB8D9), Color(0xFFFF6BA9)),
                center = Offset(c.x - baseR * 0.42f, c.y - baseR * 0.1f),
                radius = baseR * 0.95f
            ),
            radius = baseR * 0.78f,
            center = Offset(c.x - baseR * 0.42f, c.y)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFC9E3), Color(0xFFF4438F)),
                center = Offset(c.x + baseR * 0.42f, c.y - baseR * 0.1f),
                radius = baseR * 0.95f
            ),
            radius = baseR * 0.78f,
            center = Offset(c.x + baseR * 0.42f, c.y)
        )
        // Upper frontal lobes
        drawCircle(color = Color(0xFFFF8EC0), radius = baseR * 0.55f, center = Offset(c.x - baseR * 0.36f, c.y - baseR * 0.46f))
        drawCircle(color = Color(0xFFFF79B6), radius = baseR * 0.55f, center = Offset(c.x + baseR * 0.36f, c.y - baseR * 0.46f))

        // Brain fold details & neon outline
        drawLine(
            color = Color(0xFF831843).copy(alpha = 0.55f),
            start = Offset(c.x, c.y - baseR * 0.86f),
            end = Offset(c.x, c.y + baseR * 0.70f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawArc(
            color = Color(0xFF9D174D).copy(alpha = 0.5f),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(c.x - baseR * 0.88f, c.y - baseR * 0.35f),
            size = Size(baseR * 0.6f, baseR * 0.5f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFF9D174D).copy(alpha = 0.5f),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(c.x + baseR * 0.28f, c.y - baseR * 0.35f),
            size = Size(baseR * 0.6f, baseR * 0.5f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Small orbiting glowing particles around the 3D brain
        val orbitR = minOf(w, h) * 0.43f
        listOf(0f, 2.1f, 4.2f).forEachIndexed { idx, offset ->
            val px = c.x + cos(orbitAngle + offset) * orbitR
            val py = c.y + sin(orbitAngle + offset) * (orbitR * 0.72f)
            val particleColor = when (idx) {
                0 -> NeonGold
                1 -> Color.White
                else -> NeonPinkSoft
            }
            drawCircle(color = particleColor, radius = 2.1.dp.toPx(), center = Offset(px, py))
        }
    }
}

@Composable
fun AnimatedMockTestGraphic(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "3d_mock_test")
    val writePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pencil_writing"
    )
    val tickStep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "moving_checkmarks"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padLeft = w * 0.16f
        val padTop = h * 0.14f
        val padW = w * 0.56f
        val padH = h * 0.74f

        // 3D Notepad Sheet
        drawRoundRect(
            color = Color(0xFF0B5D38).copy(alpha = 0.35f),
            topLeft = Offset(padLeft + 2.dp.toPx(), padTop + 2.dp.toPx()),
            size = Size(padW, padH),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(padLeft, padTop),
            size = Size(padW, padH),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        // 3 Animated Checkmarks + lines
        listOf(0, 1, 2).forEach { row ->
            val y = padTop + padH * (0.24f + row * 0.25f)
            val active = (tickStep >= row)
            val tickColor = if (active) Color(0xFF10B981) else Color(0xFFCBD5E1)
            val cx = padLeft + padW * 0.22f
            val checkPath = Path().apply {
                moveTo(cx - 2.5.dp.toPx(), y)
                lineTo(cx - 0.5.dp.toPx(), y + 2.2.dp.toPx())
                lineTo(cx + 3.2.dp.toPx(), y - 2.4.dp.toPx())
            }
            drawPath(checkPath, color = tickColor, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(
                color = if (active) Color(0xFF334155) else Color(0xFFCBD5E1),
                start = Offset(padLeft + padW * 0.40f, y),
                end = Offset(padLeft + padW * 0.84f, y),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Animated Writing Pencil angled on the right side
        val tipX = padLeft + padW * (0.58f + 0.14f * writePhase)
        val tipY = padTop + padH * (0.68f - 0.08f * sin(writePhase * PI).toFloat())
        rotate(degrees = -35f, pivot = Offset(tipX, tipY)) {
            // Wood tip
            val tip = Path().apply {
                moveTo(tipX, tipY)
                lineTo(tipX + 4.dp.toPx(), tipY - 6.dp.toPx())
                lineTo(tipX + 8.dp.toPx(), tipY)
                close()
            }
            drawPath(tip, color = Color(0xFFFDE68A))
            // Pencil yellow body
            drawRoundRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(tipX + 2.dp.toPx(), tipY - 19.dp.toPx()),
                size = Size(5.dp.toPx(), 14.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
            // Pink eraser tip
            drawRoundRect(
                color = Color(0xFFFB7185),
                topLeft = Offset(tipX + 2.dp.toPx(), tipY - 22.dp.toPx()),
                size = Size(5.dp.toPx(), 3.5.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }

        // Sparkle star above corner
        drawSparkleStar(
            center = Offset(w * 0.84f, h * 0.22f),
            radius = (3.5f + 1.5f * writePhase).dp.toPx(),
            color = NeonGold,
            alpha = 0.9f
        )
    }
}

@Composable
fun AnimatedClockHistoryGraphic(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "3d_clock_history")
    val ringSweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock_light_ring"
    )
    val minuteAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock_minute_hand"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.52f)
        val r = minOf(w, h) * 0.34f

        // Rotating orange-pink halo arc
        rotate(degrees = ringSweep, pivot = c) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, NeonPink, NeonGold, Color.Transparent),
                    center = c
                ),
                startAngle = 0f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(c.x - r * 1.18f, c.y - r * 1.18f),
                size = Size(r * 2.36f, r * 2.36f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // 3D Clock body & crisp white dial
        drawCircle(color = Color(0xFF7C2D12), radius = r * 1.04f, center = Offset(c.x, c.y + 1.5.dp.toPx()))
        drawCircle(color = Color.White, radius = r * 0.92f, center = c)
        drawCircle(color = Color(0xFF9A3412), radius = r * 0.92f, center = c, style = Stroke(width = 2.dp.toPx()))

        // Smoothly moving Hour & Minute hands
        val hrRad = (minuteAngle * 0.15f - 90f) * (PI / 180f).toFloat()
        val minRad = (minuteAngle - 90f) * (PI / 180f).toFloat()
        drawLine(
            color = Color(0xFF0F172A),
            start = c,
            end = Offset(c.x + cos(hrRad) * r * 0.45f, c.y + sin(hrRad) * r * 0.45f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = RoseCrimson,
            start = c,
            end = Offset(c.x + cos(minRad) * r * 0.68f, c.y + sin(minRad) * r * 0.68f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = Color(0xFF0F172A), radius = 2.2.dp.toPx(), center = c)

        // Small floating warm particle
        drawCircle(color = NeonGold, radius = 1.8.dp.toPx(), center = Offset(w * 0.84f, h * 0.22f))
    }
}

@Composable
fun AnimatedCertificateTrophyGraphic(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "3d_cert_trophy")
    val shine by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophy_shine_pulse"
    )
    val starFloat by transition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophy_star_float"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Warm golden halo glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonGold.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(cx, h * 0.45f),
                radius = minOf(w, h) * 0.48f * shine
            ),
            radius = minOf(w, h) * 0.48f * shine,
            center = Offset(cx, h * 0.45f)
        )

        // Golden laurel arcs left & right
        drawArc(
            color = NeonGold,
            startAngle = 125f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.36f, h * 0.24f),
            size = Size(w * 0.34f, h * 0.50f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = NeonGold,
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx + w * 0.02f, h * 0.24f),
            size = Size(w * 0.34f, h * 0.50f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // 3D Golden Trophy cup
        val cup = Path().apply {
            moveTo(cx - 10.dp.toPx(), h * 0.25f)
            lineTo(cx + 10.dp.toPx(), h * 0.25f)
            quadraticTo(cx + 9.dp.toPx(), h * 0.58f, cx, h * 0.62f)
            quadraticTo(cx - 9.dp.toPx(), h * 0.58f, cx - 10.dp.toPx(), h * 0.25f)
            close()
        }
        drawPath(
            cup,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFBC02D), Color(0xFFF57F17))
            )
        )
        // Pedestal & stem
        drawRect(
            color = Color(0xFFF57F17),
            topLeft = Offset(cx - 2.dp.toPx(), h * 0.60f),
            size = Size(4.dp.toPx(), h * 0.14f)
        )
        drawRoundRect(
            color = Color(0xFF78350F),
            topLeft = Offset(cx - 8.dp.toPx(), h * 0.74f),
            size = Size(16.dp.toPx(), 5.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )

        // Floating golden stars above/beside trophy
        drawSparkleStar(Offset(cx - 14.dp.toPx(), h * 0.22f + starFloat), 3.4.dp.toPx(), Color.White, 0.95f)
        drawSparkleStar(Offset(cx + 14.dp.toPx(), h * 0.26f - starFloat), 3.8.dp.toPx(), NeonGold, 0.95f)
    }
}

@Composable
fun RomanticRoseCornerDecoration(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "rose_cluster")
    val sway by transition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rose_sway"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        rotate(degrees = sway, pivot = Offset(w * 0.75f, h * 0.85f)) {
            // Emerald Rose Leaves
            val leaf1 = Path().apply {
                moveTo(w * 0.42f, h * 0.72f)
                quadraticTo(w * 0.10f, h * 0.62f, w * 0.16f, h * 0.86f)
                quadraticTo(w * 0.30f, h * 0.90f, w * 0.42f, h * 0.72f)
                close()
            }
            val leaf2 = Path().apply {
                moveTo(w * 0.68f, h * 0.42f)
                quadraticTo(w * 0.68f, h * 0.12f, w * 0.90f, h * 0.22f)
                quadraticTo(w * 0.86f, h * 0.40f, w * 0.68f, h * 0.42f)
                close()
            }
            drawPath(leaf1, color = RoseLeaf)
            drawPath(leaf2, color = RoseLeafLight.copy(alpha = 0.88f))

            // Primary Crimson Rose Bloom
            val c1 = Offset(w * 0.52f, h * 0.58f)
            val r1 = minOf(w, h) * 0.27f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFB7185), RoseCrimson, RoseDeep),
                    center = c1,
                    radius = r1
                ),
                radius = r1,
                center = c1
            )
            // Rose spiral petals
            drawArc(
                color = Color(0xFFFFD1DC).copy(alpha = 0.65f),
                startAngle = 30f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(c1.x - r1 * 0.62f, c1.y - r1 * 0.62f),
                size = Size(r1 * 1.24f, r1 * 1.24f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = RoseDeep,
                startAngle = 210f,
                sweepAngle = 200f,
                useCenter = false,
                topLeft = Offset(c1.x - r1 * 0.34f, c1.y - r1 * 0.34f),
                size = Size(r1 * 0.68f, r1 * 0.68f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Secondary Side Rose Bloom
            val c2 = Offset(w * 0.80f, h * 0.72f)
            val r2 = minOf(w, h) * 0.20f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF43F5E), RoseCrimson, RoseDeep),
                    center = c2,
                    radius = r2
                ),
                radius = r2,
                center = c2
            )
            drawArc(
                color = Color(0xFFFFC1D3).copy(alpha = 0.6f),
                startAngle = 10f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(c2.x - r2 * 0.55f, c2.y - r2 * 0.55f),
                size = Size(r2 * 1.1f, r2 * 1.1f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Small glowing crimson heart beside the rose petals
            drawHeartPath(
                center = Offset(w * 0.18f, h * 0.86f),
                radius = 5.5.dp.toPx(),
                color = RoseCrimson,
                alpha = 0.92f
            )
        }
    }
}

@Composable
fun RomanticAuthNeonHeartLoop(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "auth_neon_heart_loop")
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_heart_pulse"
    )
    val particleFloat by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "neon_heart_particle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mainCenter = Offset(w * 0.44f, h * 0.48f)
        val mainR = minOf(w, h) * 0.30f * pulse

        // Outer neon pink halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPink.copy(alpha = 0.45f), NeonPurple.copy(alpha = 0.18f), Color.Transparent),
                center = mainCenter,
                radius = mainR * 1.9f
            ),
            radius = mainR * 1.9f,
            center = mainCenter
        )

        // Sweeping ribbon trail curving under tagline
        val ribbon = Path().apply {
            moveTo(0f, h * 0.84f)
            cubicTo(w * 0.25f, h * 0.92f, w * 0.40f, h * 0.72f, mainCenter.x, mainCenter.y + mainR * 0.88f)
            cubicTo(w * 0.64f, h * 0.78f, w * 0.84f, h * 0.82f, w, h * 0.76f)
        }
        drawPath(
            path = ribbon,
            color = NeonPinkSoft.copy(alpha = 0.72f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Primary double neon pink heart outline
        drawHeartPath(mainCenter, mainR * 1.12f, NeonPink, alpha = 0.36f, strokeWidth = 4.2.dp.toPx())
        drawHeartPath(mainCenter, mainR, Color(0xFFFF9CE0), alpha = 0.96f, strokeWidth = 1.9.dp.toPx())

        // Secondary tilted mini neon heart on the right
        val miniCenter = Offset(w * 0.77f, h * 0.56f)
        val miniR = minOf(w, h) * 0.14f * (2f - pulse * 0.95f)
        drawHeartPath(miniCenter, miniR * 1.15f, NeonPink, alpha = 0.4f, strokeWidth = 3.dp.toPx())
        drawHeartPath(miniCenter, miniR, Color(0xFFFFB8E6), alpha = 0.95f, strokeWidth = 1.5.dp.toPx())

        // Tiny floating heart particle rising gently
        val riseY = h * (0.34f - 0.24f * particleFloat)
        val riseAlpha = (1f - particleFloat).coerceIn(0.15f, 0.95f)
        drawHeartPath(Offset(w * 0.62f, riseY), 3.2.dp.toPx(), NeonPinkSoft, alpha = riseAlpha)
        drawSparkleStar(Offset(w * 0.22f, h * 0.22f), 3.dp.toPx(), NeonGold, alpha = 0.85f * riseAlpha)
    }
}

@Composable
fun AnimatedWavingHandIcon(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "waving_hand")
    val waveAngle by transition.animateFloat(
        initialValue = -14f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hand_wave_angle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pivot = Offset(w * 0.54f, h * 0.78f)
        rotate(degrees = waveAngle, pivot = pivot) {
            // Warm golden palm
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFFE066), Color(0xFFF59E0B))),
                topLeft = Offset(w * 0.30f, h * 0.40f),
                size = Size(w * 0.40f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.16f)
            )
            // Fingers
            val fingerOffsets = listOf(0.26f, 0.38f, 0.50f, 0.62f)
            fingerOffsets.forEachIndexed { idx, fx ->
                val fh = if (idx == 1 || idx == 2) 0.34f else 0.28f
                drawRoundRect(
                    color = Color(0xFFFACC15),
                    topLeft = Offset(w * fx, h * (0.44f - fh)),
                    size = Size(w * 0.10f, h * fh),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
            }
            // Thumb
            rotate(degrees = -34f, pivot = Offset(w * 0.28f, h * 0.60f)) {
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(w * 0.16f, h * 0.44f),
                    size = Size(w * 0.11f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
            }
        }
        // Subtle cyan/blue wave motion arcs
        drawArc(
            color = NeonBlue.copy(alpha = 0.85f),
            startAngle = 195f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(w * 0.06f, h * 0.12f),
            size = Size(w * 0.28f, h * 0.28f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = NeonPink.copy(alpha = 0.78f),
            startAngle = -55f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(w * 0.68f, h * 0.10f),
            size = Size(w * 0.24f, h * 0.24f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AnimatedGraduationCapIcon(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "grad_cap_anim")
    val sway by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cap_tassel_sway"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val capColor = if (isActive) Color.White else Color(0xFF0A2E8A)
        val trimColor = if (isActive) NeonGold else Color(0xFF38B6FF)

        val diamond = Path().apply {
            moveTo(cx, cy - h * 0.24f)
            lineTo(cx + w * 0.40f, cy)
            lineTo(cx, cy + h * 0.20f)
            lineTo(cx - w * 0.40f, cy)
            close()
        }
        drawPath(diamond, color = capColor)
        drawPath(diamond, color = trimColor, style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))

        val base = Path().apply {
            moveTo(cx - w * 0.23f, cy + h * 0.10f)
            lineTo(cx - w * 0.23f, cy + h * 0.28f)
            quadraticTo(cx, cy + h * 0.40f, cx + w * 0.23f, cy + h * 0.28f)
            lineTo(cx + w * 0.23f, cy + h * 0.10f)
            close()
        }
        drawPath(base, color = capColor.copy(alpha = 0.9f))

        rotate(degrees = sway, pivot = Offset(cx + w * 0.34f, cy + h * 0.02f)) {
            drawLine(
                color = NeonGold,
                start = Offset(cx + w * 0.34f, cy + h * 0.02f),
                end = Offset(cx + w * 0.34f, cy + h * 0.32f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(color = NeonGold, radius = 2.1.dp.toPx(), center = Offset(cx + w * 0.34f, cy + h * 0.34f))
        }
    }
}

@Composable
fun AnimatedSecurityShieldLock(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "otp_shield_lock")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shield_pulse"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonGold.copy(alpha = 0.52f), NeonBlue.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, h * 0.5f),
                radius = w * 0.54f * pulse
            ),
            radius = w * 0.54f * pulse,
            center = Offset(cx, h * 0.5f)
        )

        val shield = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.86f, h * 0.22f)
            cubicTo(w * 0.86f, h * 0.62f, cx + w * 0.16f, h * 0.84f, cx, h * 0.93f)
            cubicTo(cx - w * 0.16f, h * 0.84f, w * 0.14f, h * 0.62f, w * 0.14f, h * 0.22f)
            close()
        }
        drawPath(
            shield,
            brush = Brush.verticalGradient(listOf(Color(0xFF38B6FF), Color(0xFF0E47C2), Color(0xFF061B54)))
        )
        drawPath(
            shield,
            color = NeonGold,
            style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
        )

        // Lock inside shield
        val shackleTop = h * 0.31f
        drawArc(
            color = Color.White,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.12f, shackleTop),
            size = Size(w * 0.24f, h * 0.22f),
            style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - w * 0.17f, h * 0.44f),
            size = Size(w * 0.34f, h * 0.24f),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        drawCircle(color = Color(0xFF0A2E8A), radius = 2.2.dp.toPx(), center = Offset(cx, h * 0.56f))
    }
}

@Composable
fun AnimatedGreenVerifiedShield(
    isSuccess: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "green_verified_shield")
    val pulse by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "green_shield_pulse"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonGreen.copy(alpha = if (isSuccess) 0.72f else 0.45f), Color.Transparent),
                center = Offset(cx, h * 0.5f),
                radius = w * 0.55f * pulse
            ),
            radius = w * 0.55f * pulse,
            center = Offset(cx, h * 0.5f)
        )

        val shield = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.86f, h * 0.22f)
            cubicTo(w * 0.86f, h * 0.62f, cx + w * 0.16f, h * 0.84f, cx, h * 0.93f)
            cubicTo(cx - w * 0.16f, h * 0.84f, w * 0.14f, h * 0.62f, w * 0.14f, h * 0.22f)
            close()
        }
        drawPath(
            shield,
            brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A), Color(0xFF065F46)))
        )
        drawPath(shield, color = Color.White, style = Stroke(width = 1.7.dp.toPx(), join = StrokeJoin.Round))

        val tick = Path().apply {
            moveTo(w * 0.34f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.62f)
            lineTo(w * 0.69f, h * 0.37f)
        }
        drawPath(tick, color = Color.White, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun AnimatedGoldenLockBadge(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "golden_lock_badge")
    val glow by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "golden_lock_glow"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonGold.copy(alpha = 0.42f * glow), Color.Transparent),
                center = Offset(cx, h * 0.54f),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(cx, h * 0.54f)
        )
        // Green rounded outer shackle or classic gold/green privacy lock matching reference
        drawArc(
            color = Color(0xFF15803D),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.22f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.40f),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFEA70), Color(0xFFF7C331), Color(0xFFD99800))),
            topLeft = Offset(cx - w * 0.32f, h * 0.38f),
            size = Size(w * 0.64f, h * 0.48f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF78350F),
            topLeft = Offset(cx - w * 0.32f, h * 0.38f),
            size = Size(w * 0.64f, h * 0.48f),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(color = Color(0xFF1E293B), radius = 2.1.dp.toPx(), center = Offset(cx, h * 0.58f))
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(cx, h * 0.58f),
            end = Offset(cx, h * 0.72f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun RomanticBottomRibbonHeartDecoration(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "bottom_ribbon_heart")
    val shimmer by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ribbon_shimmer"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ribbon = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.25f, h * 0.96f, w * 0.52f, h * 0.42f, w * 0.72f, h * 0.68f)
            cubicTo(w * 0.85f, h * 0.82f, w * 0.94f, h * 0.62f, w, h * 0.70f)
        }
        drawPath(
            ribbon,
            color = RoseCrimson.copy(alpha = 0.78f * shimmer),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        drawHeartPath(Offset(w * 0.56f, h * 0.36f), 11.dp.toPx(), RoseCrimson, alpha = 0.88f, strokeWidth = 2.2.dp.toPx())
        drawHeartPath(Offset(w * 0.34f, h * 0.58f), 6.5.dp.toPx(), RoseCrimson, alpha = 0.92f)
    }
}
