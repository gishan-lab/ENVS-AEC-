package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure-code, zero-asset GPU-accelerated luxury motion & graphics library.
 * Keeps APK footprint minimal while delivering rich aurora lighting,
 * holographic metallic borders, pulsing status badges, and live animated gauges.
 */

private fun DrawScope.drawDiamondStar(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color.copy(alpha = alpha.coerceIn(0f, 1f)))
}

/**
 * Subtle tactile spring press feedback for cards and hero banners.
 */
@Composable
fun Modifier.bouncyPress(
    pressedScale: Float = 0.965f,
    interactionSource: MutableInteractionSource
): Modifier {
    val reducedMotion = rememberPrefersReducedMotion()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_press_scale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Drifting aurora light orbs + twinkling constellation stars + diagonal sheen sweep.
 */
@Composable
fun AuroraConstellationBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val phase: Float
    val twinkle: Float
    val sweep: Float

    if (reducedMotion) {
        phase = 0.8f
        twinkle = 0.72f
        sweep = 0.35f
    } else {
        val infinite = rememberInfiniteTransition(label = "aurora_constellation")
        phase = infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aurora_phase"
        ).value
        twinkle = infinite.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aurora_twinkle"
        ).value
        sweep = infinite.animateFloat(
            initialValue = -0.3f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aurora_sweep"
        ).value
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alphaScale = intensity.coerceIn(0.2f, 1.5f)

        // Drifting radial aurora blobs
        val c1 = Offset(w * (0.18f + 0.08f * sin(phase)), h * (0.20f + 0.06f * cos(phase)))
        val c2 = Offset(w * (0.82f + 0.07f * cos(phase * 0.8f)), h * (0.30f + 0.08f * sin(phase)))
        val c3 = Offset(w * (0.50f + 0.10f * sin(phase + 1.8f)), h * (0.82f + 0.05f * cos(phase * 1.2f)))

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f * alphaScale), Color.Transparent),
                center = c1,
                radius = w * 0.56f
            ),
            center = c1,
            radius = w * 0.56f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFA855F7).copy(alpha = 0.22f * alphaScale), Color.Transparent),
                center = c2,
                radius = w * 0.52f
            ),
            center = c2,
            radius = w * 0.52f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFACC15).copy(alpha = 0.18f * alphaScale), Color.Transparent),
                center = c3,
                radius = w * 0.48f
            ),
            center = c3,
            radius = w * 0.48f
        )

        // Constellation hairline links
        val stars = listOf(
            Offset(w * 0.12f, h * 0.22f),
            Offset(w * 0.28f, h * 0.14f),
            Offset(w * 0.46f, h * 0.25f),
            Offset(w * 0.72f, h * 0.16f),
            Offset(w * 0.89f, h * 0.28f),
            Offset(w * 0.18f, h * 0.68f),
            Offset(w * 0.62f, h * 0.74f),
            Offset(w * 0.84f, h * 0.62f)
        )
        val linkColor = Color(0xFFFFEE9C).copy(alpha = 0.12f * alphaScale)
        drawLine(linkColor, stars[0], stars[1], strokeWidth = 1.2f)
        drawLine(linkColor, stars[1], stars[2], strokeWidth = 1.0f)
        drawLine(linkColor, stars[3], stars[4], strokeWidth = 1.2f)

        stars.forEachIndexed { idx, pt ->
            val pulse = if (idx % 2 == 0) twinkle else (1.25f - twinkle).coerceIn(0.25f, 1f)
            val tint = when (idx % 3) {
                0 -> Color(0xFFFFEE9C)
                1 -> Color(0xFF93C5FD)
                else -> Color(0xFFFFB4E6)
            }
            val driftY = if (reducedMotion) 0f else 5f * sin(phase + idx * 0.9f)
            drawDiamondStar(
                center = Offset(pt.x, pt.y + driftY),
                radius = (4.5f + (idx % 3) * 2.2f) * (0.75f + 0.35f * pulse),
                color = tint,
                alpha = 0.62f * pulse * alphaScale
            )
        }

        // Subtle diagonal specular shimmer sweep
        val sweepX = w * sweep
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.08f * alphaScale), Color.Transparent),
                start = Offset(sweepX - 110f, 0f),
                end = Offset(sweepX + 40f, h)
            ),
            start = Offset(sweepX - 110f, 0f),
            end = Offset(sweepX + 40f, h),
            strokeWidth = 90f
        )
    }
}

/**
 * Lightweight ambient floating sparkles to layer over dashboards or hero headers.
 */
@Composable
fun FloatingAmbientSparkles(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFFFE066),
    secondaryColor: Color = Color(0xFF7DD3FC)
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val t: Float = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "floating_sparkles")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sparkle_t"
        ).value
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val points = listOf(
            Triple(0.10f, 0.25f, 7f),
            Triple(0.24f, 0.72f, 5f),
            Triple(0.45f, 0.16f, 6f),
            Triple(0.68f, 0.80f, 5.5f),
            Triple(0.84f, 0.28f, 7.5f),
            Triple(0.92f, 0.65f, 4.5f)
        )
        points.forEachIndexed { i, (fx, fy, r) ->
            val wave = 0.5f + 0.5f * sin(t + i * 1.15f)
            val dy = if (reducedMotion) 0f else 6f * cos(t + i * 0.9f)
            drawDiamondStar(
                center = Offset(w * fx, h * fy + dy),
                radius = r * (0.65f + 0.5f * wave),
                color = if (i % 2 == 0) color else secondaryColor,
                alpha = 0.28f + 0.55f * wave
            )
        }
    }
}

/**
 * Rotating holographic metallic border wrapping any rounded card.
 */
@Composable
fun HolographicBorderCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 2.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val angle: Float = if (reducedMotion) {
        35f
    } else {
        val infinite = rememberInfiniteTransition(label = "holo_border")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "holo_angle"
        ).value
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .clip(shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            rotate(degrees = angle, pivot = center) {
                drawRect(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFFFEE9C),
                            Color(0xFFF59E0B),
                            Color(0xFFFF3E9D),
                            Color(0xFF38BDF8),
                            Color(0xFF2563EB),
                            Color(0xFF4ADE80),
                            Color(0xFFFFEE9C)
                        ),
                        center = center
                    ),
                    size = Size(size.width * 2.2f, size.height * 2.2f),
                    topLeft = Offset(-size.width * 0.6f, -size.height * 0.6f)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(borderWidth)
                .clip(RoundedCornerShape((cornerRadius - borderWidth).coerceAtLeast(8.dp)))
                .background(containerColor),
            content = content
        )
    }
}

/**
 * Triple-ring radar pulse pill for live status indicators.
 */
@Composable
fun PulseOrbitPill(
    label: String,
    modifier: Modifier = Modifier,
    dotColor: Color = Color(0xFF4ADE80),
    backgroundColor: Color = Color.White.copy(alpha = 0.14f),
    contentColor: Color = Color(0xFFFFF4C2)
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val pulse: Float = if (reducedMotion) {
        0.5f
    } else {
        val infinite = rememberInfiniteTransition(label = "pulse_orbit")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit_pulse"
        ).value
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Canvas(modifier = Modifier.size(14.dp)) {
                val c = center
                if (!reducedMotion) {
                    drawCircle(
                        color = dotColor.copy(alpha = (1f - pulse) * 0.65f),
                        radius = size.minDimension * (0.28f + 0.42f * pulse),
                        center = c,
                        style = Stroke(width = 2f)
                    )
                }
                drawCircle(
                    color = dotColor.copy(alpha = 0.30f),
                    radius = size.minDimension * 0.34f,
                    center = c
                )
                drawCircle(
                    color = dotColor,
                    radius = size.minDimension * 0.21f,
                    center = c
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Computes normalized 7-day activity intensity directly from real user timestamps.
 */
fun computeLast7DayActivityLevels(timestampsMillis: List<Long>, nowMillis: Long = System.currentTimeMillis()): List<Int> {
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dayStarts = LongArray(7)
    for (i in 6 downTo 0) {
        dayStarts[i] = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    val counts = IntArray(7)
    val dayMs = 86_400_000L
    timestampsMillis.forEach { ts ->
        for (i in 0..6) {
            if (ts >= dayStarts[i] && ts < dayStarts[i] + dayMs) {
                counts[i]++
                break
            }
        }
    }
    return counts.toList()
}

/**
 * Flagship luxury Home dashboard card with:
 * - Animated spring circular progress ring with glowing orbiting tip dot
 * - Live 7-day activity wave bars built from real user timestamps
 * - Flickering streak pill + iridescent holographic border
 */
@Composable
fun LiveStudyMomentumCard(
    completionPercent: Int,
    completedChapters: Int,
    totalChapters: Int,
    streakDays: Int,
    totalAttempts: Int,
    weeklyActivityCounts: List<Int>,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val clampedPct = completionPercent.coerceIn(0, 100)

    val animatedPct by animateFloatAsState(
        targetValue = clampedPct.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "momentum_pct"
    )

    val shimmerPhase: Float = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "momentum_wave")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        ).value
    }

    val dayLabels = remember {
        val cal = Calendar.getInstance()
        val symbols = listOf("S", "M", "T", "W", "T", "F", "S")
        val list = Array(7) { "" }
        for (i in 6 downTo 0) {
            list[i] = symbols[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        list.toList()
    }

    val maxCount = remember(weeklyActivityCounts) {
        (weeklyActivityCounts.maxOrNull() ?: 0).coerceAtLeast(1)
    }

    HolographicBorderCard(
        cornerRadius = 22.dp,
        borderWidth = 1.6.dp,
        containerColor = if (isDark) Color(0xFF0A1638) else Color(0xFF081B4D),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .bouncyPress(pressedScale = 0.975f, interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AuroraConstellationBackdrop(
                modifier = Modifier.matchParentSize(),
                intensity = 0.85f
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Circular animated neon progress gauge
                Box(
                    modifier = Modifier.size(86.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
                        val inset = stroke / 2f + 4.dp.toPx()
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        val topLeft = Offset(inset, inset)
                        val radius = arcSize.width / 2f
                        val c = Offset(size.width / 2f, size.height / 2f)

                        // Soft outer halo
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.14f + if (reducedMotion) 0f else 0.06f * sin(shimmerPhase)),
                            radius = size.minDimension * 0.49f,
                            center = c
                        )

                        // Track
                        drawArc(
                            color = Color.White.copy(alpha = 0.14f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )

                        // Active gradient arc
                        val sweep = (animatedPct / 100f) * 360f
                        if (sweep > 0.5f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color(0xFF38BDF8),
                                        Color(0xFF4ADE80),
                                        Color(0xFFFFEE9C),
                                        Color(0xFFFF7EC3),
                                        Color(0xFF38BDF8)
                                    ),
                                    center = c
                                ),
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )

                            // Orbiting glowing tip dot
                            val tipRad = Math.toRadians((-90.0 + sweep))
                            val tipX = c.x + (radius * cos(tipRad)).toFloat()
                            val tipY = c.y + (radius * sin(tipRad)).toFloat()
                            drawCircle(
                                color = Color(0xFFFFEE9C).copy(alpha = 0.45f),
                                radius = 7.dp.toPx(),
                                center = Offset(tipX, tipY)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3.2.dp.toPx(),
                                center = Offset(tipX, tipY)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${animatedPct.toInt()}%",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "DONE",
                            color = Color(0xFFFFE89C),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                    }
                }

                // Right column: title + 7-day animated wave bars + live stats
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFFE066),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Study Momentum",
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFFF8C2B).copy(alpha = 0.24f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${streakDays}d",
                                    color = Color(0xFFFFF4C2),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Text(
                        text = "$completedChapters/$totalChapters chapters • $totalAttempts tests taken",
                        color = Color(0xFFDCEBFF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    // 7-day animated wave sparkline
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        for (i in 0..6) {
                            val count = weeklyActivityCounts.getOrElse(i) { 0 }
                            val ratio = if (count > 0) (count.toFloat() / maxCount).coerceIn(0.28f, 1f) else 0.14f
                            val isToday = i == 6
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(21.dp)
                                ) {
                                    val breathe = if (reducedMotion) 0f else 0.08f * sin(shimmerPhase + i * 0.65f)
                                    val barRatio = (ratio + if (count > 0) breathe else breathe * 0.35f).coerceIn(0.14f, 1f)
                                    val barH = size.height * barRatio
                                    val topY = size.height - barH
                                    val brush = when {
                                        isToday && count > 0 -> Brush.verticalGradient(listOf(Color(0xFFFFEE9C), Color(0xFFFF8C2B)))
                                        count > 0 -> Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF38BDF8)))
                                        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.12f)))
                                    }
                                    drawRoundRect(
                                        brush = brush,
                                        topLeft = Offset(size.width * 0.16f, topY),
                                        size = Size(size.width * 0.68f, barH),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                }
                                Text(
                                    text = dayLabels.getOrElse(i) { "" },
                                    color = if (isToday) Color(0xFFFFEE9C) else Color(0xFF93C5FD),
                                    fontSize = 8.5.sp,
                                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "View progress",
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
