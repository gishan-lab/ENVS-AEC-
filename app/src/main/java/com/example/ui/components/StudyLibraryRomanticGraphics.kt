package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.drawStudyHeart(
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
        drawPath(
            path,
            color = color.copy(alpha = alpha),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    } else {
        drawPath(path, color = color.copy(alpha = alpha))
    }
}

private fun DrawScope.drawStudySparkle(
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
fun AnimatedFloatingHeartBadge(
    modifier: Modifier = Modifier,
    phaseOffset: Float = 0f,
    tint: Color = NeonPink
) {
    val transition = rememberInfiniteTransition(label = "study_heart_badge")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "heart_phase"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val floatY = sin(phase + phaseOffset) * h * 0.10f
        val pulse = 0.92f + 0.10f * sin(phase * 1.5f + phaseOffset)
        val c = Offset(w * 0.5f, h * 0.5f + floatY)
        val r = (minOf(w, h) * 0.36f) * pulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = 0.50f), Color.Transparent),
                center = c,
                radius = r * 1.7f
            ),
            radius = r * 1.7f,
            center = c
        )
        drawStudyHeart(c, r, tint, alpha = 0.96f)
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = r * 0.22f,
            center = Offset(c.x - r * 0.32f, c.y - r * 0.30f)
        )
    }
}

@Composable
fun Animated3DBookStackIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "study_book_stack")
    val floatY by transition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stack_float"
    )
    val tilt by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stack_tilt"
    )
    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = floatY
            rotationZ = tilt * 0.45f
        }
    ) {
        val w = size.width
        val h = size.height
        // Soft aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonGold.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.55f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.5f, h * 0.55f)
        )
        // Left leaning blue book
        rotate(degrees = -12f, pivot = Offset(w * 0.24f, h * 0.78f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF4FB3FF), Color(0xFF1354D1))),
                topLeft = Offset(w * 0.12f, h * 0.18f),
                size = Size(w * 0.22f, h * 0.66f),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFFDBEAFE),
                topLeft = Offset(w * 0.14f, h * 0.28f),
                size = Size(w * 0.18f, h * 0.06f),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
            drawRoundRect(
                color = NeonGold,
                topLeft = Offset(w * 0.14f, h * 0.68f),
                size = Size(w * 0.18f, h * 0.05f),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
        // Center red book
        rotate(degrees = -2f, pivot = Offset(w * 0.48f, h * 0.80f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFF6B81), Color(0xFFC81E3A))),
                topLeft = Offset(w * 0.37f, h * 0.12f),
                size = Size(w * 0.22f, h * 0.72f),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            drawRoundRect(
                color = NeonGold,
                topLeft = Offset(w * 0.39f, h * 0.24f),
                size = Size(w * 0.18f, h * 0.06f),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(w * 0.39f, h * 0.66f),
                size = Size(w * 0.18f, h * 0.05f),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
        // Right leaning emerald book
        rotate(degrees = 10f, pivot = Offset(w * 0.74f, h * 0.78f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))),
                topLeft = Offset(w * 0.62f, h * 0.20f),
                size = Size(w * 0.24f, h * 0.64f),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFFFEF08A),
                topLeft = Offset(w * 0.65f, h * 0.32f),
                size = Size(w * 0.18f, h * 0.06f),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
    }
}

@Composable
fun AnimatedScrollDocIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "study_scroll_doc")
    val lift by transition.animateFloat(
        initialValue = -1.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scroll_lift"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scroll_sparkle"
    )
    Canvas(modifier = modifier.graphicsLayer { translationY = lift }) {
        val w = size.width
        val h = size.height
        // Top roll
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFEA9F), Color(0xFFD99800))),
            topLeft = Offset(w * 0.14f, h * 0.13f),
            size = Size(w * 0.72f, h * 0.18f),
            cornerRadius = CornerRadius(h * 0.09f)
        )
        // Body parchment
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFE7B86A), Color(0xFFFFE5B0), Color(0xFFDAA44D))),
            topLeft = Offset(w * 0.20f, h * 0.24f),
            size = Size(w * 0.60f, h * 0.56f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Bottom roll
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF6C85F), Color(0xFFB4690E))),
            topLeft = Offset(w * 0.14f, h * 0.72f),
            size = Size(w * 0.72f, h * 0.17f),
            cornerRadius = CornerRadius(h * 0.09f)
        )
        // Writing lines
        val ink = Color(0xFF78350F).copy(alpha = 0.72f)
        listOf(0.38f, 0.50f, 0.62f).forEachIndexed { idx, fy ->
            drawLine(
                color = ink,
                start = Offset(w * 0.30f, h * fy),
                end = Offset(w * (if (idx == 2) 0.56f else 0.70f), h * fy),
                strokeWidth = (h * 0.055f).coerceAtLeast(1.4.dp.toPx()),
                cap = StrokeCap.Round
            )
        }
        drawStudySparkle(
            center = Offset(w * 0.84f, h * 0.20f),
            radius = minOf(w, h) * 0.12f * twinkle,
            color = Color(0xFFFFF59D),
            alpha = twinkle
        )
    }
}

@Composable
fun AnimatedEarthGlobeBooksGraphic(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "envs_globe_books")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globe_spin"
    )
    val leafSway by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leaf_sway"
    )
    val floatY by transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "globe_float"
    )

    Canvas(modifier = modifier.graphicsLayer { translationY = floatY }) {
        val w = size.width
        val h = size.height
        val cx = w * 0.46f
        val cy = h * 0.40f
        val r = minOf(w, h) * 0.30f

        // Golden-emerald halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4ADE80).copy(alpha = 0.40f), Color(0xFF22D3EE).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.55f
            ),
            radius = r * 1.55f,
            center = Offset(cx, cy)
        )

        // Swaying green leaves behind globe
        rotate(degrees = -18f + leafSway, pivot = Offset(cx - r * 0.55f, h * 0.62f)) {
            val leftLeaf = Path().apply {
                moveTo(cx - r * 0.52f, h * 0.64f)
                cubicTo(cx - r * 1.38f, h * 0.50f, cx - r * 1.25f, h * 0.18f, cx - r * 0.68f, h * 0.18f)
                cubicTo(cx - r * 0.52f, h * 0.34f, cx - r * 0.50f, h * 0.50f, cx - r * 0.52f, h * 0.64f)
                close()
            }
            drawPath(leftLeaf, brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))))
        }
        rotate(degrees = 14f - leafSway * 0.7f, pivot = Offset(cx + r * 0.68f, h * 0.60f)) {
            val rightLeaf = Path().apply {
                moveTo(cx + r * 0.68f, h * 0.60f)
                cubicTo(cx + r * 1.40f, h * 0.44f, cx + r * 1.35f, h * 0.24f, cx + r * 0.96f, h * 0.18f)
                cubicTo(cx + r * 0.76f, h * 0.32f, cx + r * 0.68f, h * 0.48f, cx + r * 0.68f, h * 0.60f)
                close()
            }
            drawPath(rightLeaf, brush = Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF16A34A))))
        }

        // Stacked 3D books base
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFD9381E), Color(0xFFF97316), Color(0xFFEA580C))),
            topLeft = Offset(w * 0.10f, h * 0.73f),
            size = Size(w * 0.78f, h * 0.14f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFFFFBEB),
            topLeft = Offset(w * 0.16f, h * 0.76f),
            size = Size(w * 0.68f, h * 0.08f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF15803D), Color(0xFF22C55E), Color(0xFF166534))),
            topLeft = Offset(w * 0.18f, h * 0.62f),
            size = Size(w * 0.66f, h * 0.12f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFFEF3C7),
            topLeft = Offset(w * 0.24f, h * 0.65f),
            size = Size(w * 0.56f, h * 0.06f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )

        // Brass meridian stand
        drawArc(
            color = Color(0xFFF7C331),
            startAngle = -55f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(cx - r * 1.15f, cy - r * 1.15f),
            size = Size(r * 2.3f, r * 2.3f),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
        // Earth sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0C4A6E)),
                center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                radius = r * 1.35f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        // Drifting stylized continents inside globe
        val offset1 = ((spin * 2f) % 2f - 1f) * r * 0.48f
        val offset2 = (((spin + 0.52f) * 2f) % 2f - 1f) * r * 0.48f
        drawOval(
            color = Color(0xFF4ADE80),
            topLeft = Offset(cx + offset1 - r * 0.34f, cy - r * 0.46f),
            size = Size(r * 0.58f, r * 0.44f),
            alpha = 0.90f
        )
        drawOval(
            color = Color(0xFF22C55E),
            topLeft = Offset(cx + offset2 - r * 0.28f, cy + r * 0.06f),
            size = Size(r * 0.50f, r * 0.36f),
            alpha = 0.88f
        )
        // Meridian & specular sheen
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = r * 0.98f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.52f), Color.Transparent),
                center = Offset(cx - r * 0.35f, cy - r * 0.35f),
                radius = r * 0.55f
            ),
            radius = r * 0.55f,
            center = Offset(cx - r * 0.35f, cy - r * 0.35f)
        )
        drawStudySparkle(
            center = Offset(cx + r * 0.95f, cy - r * 0.72f),
            radius = r * 0.28f,
            color = Color(0xFFFFF59D),
            alpha = 0.75f + 0.25f * sin(spin * 2f * PI).toFloat()
        )
    }
}

@Composable
fun AnimatedGreekTempleGraphic(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "phil_temple")
    val haloRot by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "temple_halo"
    )
    val floatY by transition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "temple_float"
    )
    Canvas(modifier = modifier.graphicsLayer { translationY = floatY }) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Rotating golden halo rays behind temple
        rotate(degrees = haloRot, pivot = Offset(cx, h * 0.44f)) {
            for (i in 0 until 8) {
                val angle = i * (PI / 4f)
                val sx = cx + cos(angle).toFloat() * w * 0.14f
                val sy = h * 0.44f + sin(angle).toFloat() * h * 0.14f
                val ex = cx + cos(angle).toFloat() * w * 0.46f
                val ey = h * 0.44f + sin(angle).toFloat() * h * 0.46f
                drawLine(
                    color = NeonGold.copy(alpha = 0.34f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D).copy(alpha = 0.42f), NeonPink.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(cx, h * 0.46f),
                radius = w * 0.44f
            ),
            radius = w * 0.44f,
            center = Offset(cx, h * 0.46f)
        )

        // Triangular Pediment
        val roof = Path().apply {
            moveTo(cx, h * 0.12f)
            lineTo(w * 0.16f, h * 0.36f)
            lineTo(w * 0.84f, h * 0.36f)
            close()
        }
        drawPath(roof, brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3E8FF), Color(0xFFD8B4FE))))
        drawPath(roof, color = NeonGold.copy(alpha = 0.72f), style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))

        // Inner pediment recess
        val innerRoof = Path().apply {
            moveTo(cx, h * 0.19f)
            lineTo(w * 0.28f, h * 0.33f)
            lineTo(w * 0.72f, h * 0.33f)
            close()
        }
        drawPath(innerRoof, color = Color(0xFF9333EA).copy(alpha = 0.26f))

        // Entablature bar
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE9D5FF))),
            topLeft = Offset(w * 0.15f, h * 0.36f),
            size = Size(w * 0.70f, h * 0.07f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Dark interior backdrop behind columns
        drawRect(
            color = Color(0xFF311B69).copy(alpha = 0.75f),
            topLeft = Offset(w * 0.22f, h * 0.43f),
            size = Size(w * 0.56f, h * 0.31f)
        )
        // 4 Classical marble columns
        val colPositions = listOf(0.24f, 0.40f, 0.56f, 0.72f)
        colPositions.forEach { fx ->
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFE9D5FF), Color.White, Color(0xFFD8B4FE))),
                topLeft = Offset(w * fx - w * 0.045f, h * 0.43f),
                size = Size(w * 0.09f, h * 0.31f),
                cornerRadius = CornerRadius(1.5.dp.toPx())
            )
            // Column cap
            drawRoundRect(
                color = Color(0xFFFFF7ED),
                topLeft = Offset(w * fx - w * 0.058f, h * 0.43f),
                size = Size(w * 0.116f, h * 0.045f),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
        // Stepped Stylobate base
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFD8B4FE))),
            topLeft = Offset(w * 0.14f, h * 0.74f),
            size = Size(w * 0.72f, h * 0.06f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF3E8FF), Color(0xFFA855F7))),
            topLeft = Offset(w * 0.09f, h * 0.80f),
            size = Size(w * 0.82f, h * 0.07f),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        // Tiny green shrubs flanking base
        listOf(Offset(w * 0.14f, h * 0.75f), Offset(w * 0.86f, h * 0.75f)).forEach { c ->
            drawCircle(color = Color(0xFF16A34A), radius = w * 0.085f, center = c)
            drawCircle(color = Color(0xFF4ADE80), radius = w * 0.055f, center = Offset(c.x, c.y - h * 0.03f))
            drawCircle(color = NeonGold, radius = w * 0.022f, center = Offset(c.x - w * 0.02f, c.y))
        }
        drawStudySparkle(
            center = Offset(w * 0.84f, h * 0.18f),
            radius = w * 0.08f,
            color = Color(0xFFFFF59D),
            alpha = 0.85f
        )
    }
}

@Composable
fun AnimatedSubject3DGraphic(
    code: String,
    name: String,
    modifier: Modifier = Modifier
) {
    val key = "${code.lowercase()} ${name.lowercase()}"
    when {
        key.contains("envs") || key.contains("env") || key.contains("geog") ->
            AnimatedEarthGlobeBooksGraphic(modifier = modifier)
        key.contains("phil") ->
            AnimatedGreekTempleGraphic(modifier = modifier)
        key.contains("beng") || key.contains("bangla") || key.contains("বাংলা") ->
            AnimatedGlyphBookBadge(glyph = "অ", accent = Color(0xFF4ADE80), modifier = modifier)
        key.contains("eng") || key.contains("aec") ->
            AnimatedGlyphBookBadge(glyph = "A–Z", accent = Color(0xFF93C5FD), modifier = modifier)
        key.contains("sans") || key.contains("সংস্কৃত") ->
            AnimatedGlyphBookBadge(glyph = "ॐ", accent = Color(0xFFFDE047), modifier = modifier)
        key.contains("econ") ->
            AnimatedEconomicsChartGraphic(modifier = modifier)
        key.contains("hist") || key.contains("ইতিহাস") ->
            AnimatedScrollDocIcon(modifier = modifier)
        key.contains("edu") || key.contains("শিক্ষা") ->
            AnimatedGraduationCapIcon(isActive = true, modifier = modifier)
        else ->
            Animated3DBookStackIcon(modifier = modifier)
    }
}

@Composable
private fun AnimatedGlyphBookBadge(
    glyph: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "glyph_book_$glyph")
    val floatY by transition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glyph_float"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.graphicsLayer { translationY = floatY }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.50f
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
            // Open book pages
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE0F2FE))),
                topLeft = Offset(w * 0.12f, h * 0.20f),
                size = Size(w * 0.76f, h * 0.60f),
                cornerRadius = CornerRadius(7.dp.toPx())
            )
            drawRoundRect(
                color = NeonGold,
                topLeft = Offset(w * 0.12f, h * 0.20f),
                size = Size(w * 0.76f, h * 0.60f),
                cornerRadius = CornerRadius(7.dp.toPx()),
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(w * 0.5f, h * 0.22f),
                end = Offset(w * 0.5f, h * 0.78f),
                strokeWidth = 1.2.dp.toPx()
            )
        }
        Text(
            text = glyph,
            color = Color(0xFF0A2563),
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (glyph.length > 1) 15.sp else 20.sp
        )
    }
}

@Composable
private fun AnimatedEconomicsChartGraphic(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "econ_chart")
    val barPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "econ_pulse"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bars = listOf(0.28f to Color(0xFF38BDF8), 0.48f to Color(0xFF4ADE80), 0.68f to Color(0xFFFACC15))
        bars.forEachIndexed { idx, (heightRatio, c) ->
            val bh = h * heightRatio * (if (idx == 2) barPulse else 1f)
            val x = w * (0.14f + idx * 0.26f)
            drawRoundRect(
                color = c,
                topLeft = Offset(x, h * 0.82f - bh),
                size = Size(w * 0.18f, bh),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
        }
        // Golden coin floating top-left
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFF59E0B))),
            radius = w * 0.13f,
            center = Offset(w * 0.26f, h * 0.26f)
        )
        drawCircle(
            color = Color(0xFFB45309),
            radius = w * 0.13f,
            center = Offset(w * 0.26f, h * 0.26f),
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.14f, h * 0.83f),
            end = Offset(w * 0.88f, h * 0.83f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AnimatedCradledEarthEmblem(
    code: String,
    name: String,
    modifier: Modifier = Modifier
) {
    val isEarthSubject = "${code.lowercase()} ${name.lowercase()}".let {
        it.contains("envs") || it.contains("env") || it.contains("geog")
    }
    if (!isEarthSubject) {
        Box(contentAlignment = Alignment.Center, modifier = modifier) {
            AnimatedSubject3DGraphic(code = code, name = name, modifier = Modifier.fillMaxSize())
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "cradled_earth")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cradled_spin"
    )
    val glow by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cradled_glow"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val r = minOf(w, h) * 0.30f

        // Halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4ADE80).copy(alpha = 0.35f * glow), Color(0xFF38BDF8).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(cx, cy),
                radius = minOf(w, h) * 0.48f
            ),
            radius = minOf(w, h) * 0.48f,
            center = Offset(cx, cy)
        )
        // Radiating leafy ring
        val leafCount = 7
        for (i in 0 until leafCount) {
            val angleDeg = -140f + i * (280f / (leafCount - 1))
            rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
                val p = Path().apply {
                    moveTo(cx, cy - r * 1.02f)
                    cubicTo(cx - r * 0.24f, cy - r * 1.38f, cx - r * 0.10f, cy - r * 1.56f, cx, cy - r * 1.60f)
                    cubicTo(cx + r * 0.10f, cy - r * 1.56f, cx + r * 0.24f, cy - r * 1.38f, cx, cy - r * 1.02f)
                    close()
                }
                drawPath(p, color = if (i % 2 == 0) Color(0xFF22C55E) else Color(0xFF4ADE80))
            }
        }
        // Earth sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF075985)),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 1.3f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        val drift = ((spin * 2f) % 2f - 1f) * r * 0.4f
        drawOval(
            color = Color(0xFF4ADE80),
            topLeft = Offset(cx + drift - r * 0.35f, cy - r * 0.40f),
            size = Size(r * 0.56f, r * 0.46f)
        )
        drawOval(
            color = Color(0xFF16A34A),
            topLeft = Offset(cx - drift - r * 0.18f, cy + r * 0.04f),
            size = Size(r * 0.44f, r * 0.34f)
        )
        // Warm cradled hands beneath globe
        val leftHand = Path().apply {
            moveTo(cx - r * 0.06f, h * 0.90f)
            cubicTo(cx - r * 0.95f, h * 0.90f, cx - r * 1.25f, h * 0.56f, cx - r * 0.92f, h * 0.52f)
            cubicTo(cx - r * 0.68f, h * 0.56f, cx - r * 0.55f, h * 0.72f, cx - r * 0.06f, h * 0.78f)
            close()
        }
        val rightHand = Path().apply {
            moveTo(cx + r * 0.06f, h * 0.90f)
            cubicTo(cx + r * 0.95f, h * 0.90f, cx + r * 1.25f, h * 0.56f, cx + r * 0.92f, h * 0.52f)
            cubicTo(cx + r * 0.68f, h * 0.56f, cx + r * 0.55f, h * 0.72f, cx + r * 0.06f, h * 0.78f)
            close()
        }
        drawPath(leftHand, brush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706))))
        drawPath(rightHand, brush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706))))
        drawStudySparkle(Offset(cx - r * 0.9f, cy + r * 0.1f), r * 0.24f * glow, Color(0xFFFFF59D), glow)
        drawStudySparkle(Offset(cx + r * 0.95f, cy - r * 0.3f), r * 0.20f * glow, Color(0xFFFFF59D), glow)
    }
}

@Composable
fun AnimatedBookmark3DIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.22f, h * 0.12f)
            lineTo(w * 0.78f, h * 0.12f)
            lineTo(w * 0.78f, h * 0.88f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.22f, h * 0.88f)
            close()
        }
        drawPath(p, brush = Brush.verticalGradient(listOf(Color(0xFFFF4D6D), Color(0xFFE11D48), Color(0xFF9F1239))))
        drawPath(p, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun AnimatedBluePadlockIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "private_lock_icon")
    val glow by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blue_lock_glow"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        drawArc(
            color = Color(0xFF1D4ED8).copy(alpha = 0.85f * glow),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.22f, h * 0.10f),
            size = Size(w * 0.44f, h * 0.42f),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF60A5FA), Color(0xFF1D4ED8), Color(0xFF1E3A8A))),
            topLeft = Offset(cx - w * 0.30f, h * 0.38f),
            size = Size(w * 0.60f, h * 0.48f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(cx, h * 0.58f))
        drawLine(
            color = Color.White,
            start = Offset(cx, h * 0.58f),
            end = Offset(cx, h * 0.72f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AnimatedPageTurnBookIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "page_turn_book")
    val flip by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "book_flip"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Book cover base
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF1E40AF), Color(0xFF3B82F6))),
            topLeft = Offset(w * 0.08f, h * 0.22f),
            size = Size(w * 0.84f, h * 0.62f),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        // Left & right pages
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.34f, h * 0.56f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(w * 0.52f, h * 0.18f),
            size = Size(w * 0.34f, h * 0.56f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Animated flipping page
        val tipX = w * (0.20f + flip * 0.60f)
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.72f)
            lineTo(w * 0.50f, h * 0.18f)
            quadraticTo(tipX, h * 0.12f, tipX, h * 0.66f)
            close()
        }
        drawPath(p, color = Color(0xFFFFF7ED).copy(alpha = 0.92f))
        drawPath(p, color = Color(0xFF93C5FD), style = Stroke(width = 1.dp.toPx()))
    }
}

@Composable
fun AnimatedGoldenStarSparkleIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "gold_star_qa")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outerR = minOf(w, h) * 0.42f * pulse
        val innerR = outerR * 0.46f
        drawCircle(
            brush = Brush.radialGradient(listOf(NeonGold.copy(alpha = 0.50f), Color.Transparent), Offset(cx, cy), outerR * 1.4f),
            radius = outerR * 1.4f,
            center = Offset(cx, cy)
        )
        val star = Path().apply {
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outerR else innerR
                val angle = -PI / 2 + i * (PI / 5)
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(star, brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFACC15), Color(0xFFD97706))))
        drawPath(star, color = Color(0xFFB45309).copy(alpha = 0.4f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun AnimatedMcqCheckPencilIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "mcq_check_pencil")
    val nudge by transition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pencil_nudge"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))),
            topLeft = Offset(w * 0.12f, h * 0.12f),
            size = Size(w * 0.72f, h * 0.76f),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        val check = Path().apply {
            moveTo(w * 0.26f, h * 0.50f)
            lineTo(w * 0.42f, h * 0.66f)
            lineTo(w * 0.69f, h * 0.34f)
        }
        drawPath(check, color = Color.White, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Small animated gold pencil on bottom-right corner
        rotate(degrees = -42f, pivot = Offset(w * 0.78f + nudge, h * 0.74f)) {
            drawRoundRect(
                color = NeonGold,
                topLeft = Offset(w * 0.66f + nudge, h * 0.68f),
                size = Size(w * 0.26f, h * 0.13f),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            drawCircle(color = Color(0xFFEC4899), radius = w * 0.06f, center = Offset(w * 0.90f + nudge, h * 0.745f))
        }
    }
}

@Composable
fun AnimatedSearchPulseIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "search_pulse_icon")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "search_scale"
    )
    Canvas(modifier = modifier.graphicsLayer { scaleX = pulse; scaleY = pulse }) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.42f, h * 0.42f)
        val r = minOf(w, h) * 0.28f
        drawCircle(color = Color(0xFFBFDBFE).copy(alpha = 0.45f), radius = r, center = c)
        drawCircle(color = Color(0xFF0E348A), radius = r, center = c, style = Stroke(width = 2.4.dp.toPx()))
        drawLine(
            color = Color(0xFF0E348A),
            start = Offset(c.x + r * 0.72f, c.y + r * 0.72f),
            end = Offset(w * 0.84f, h * 0.84f),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun RomanticStudyBannerBackgroundOverlay(
    crestSize: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        AnimatedFloatingHeartBadge(
            phaseOffset = 0.8f,
            tint = NeonPink,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-10).dp, y = 4.dp)
                .fillMaxSize(0.18f)
        )
    }
}
