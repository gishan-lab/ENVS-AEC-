package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BreakBreakBreakSeedData
import com.example.data.local.EnglishLiteratureQaSeedData
import com.example.data.local.Envs5MarksSeedData
import com.example.data.local.EnvsCvac01SeedData
import com.example.data.local.IndianConstitutionSeedData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val FOURTEEN_DAYS_MS = 14L * 86_400_000L

fun isNewAddedPdf(itemId: String, createdAt: Long = 0L): Boolean {
    val explicitNewIds = setOf(
        BreakBreakBreakSeedData.CHAPTER_ID,
        BreakBreakBreakSeedData.MATERIAL_ID,
        "matpdf_${BreakBreakBreakSeedData.MATERIAL_ID}",
        "chap_pdf_${BreakBreakBreakSeedData.CHAPTER_ID}",
        EnglishLiteratureQaSeedData.CHAPTER_ID,
        EnglishLiteratureQaSeedData.MATERIAL_ID,
        "matpdf_${EnglishLiteratureQaSeedData.MATERIAL_ID}",
        "chap_pdf_${EnglishLiteratureQaSeedData.CHAPTER_ID}",
        EnvsCvac01SeedData.CHAPTER_ID,
        EnvsCvac01SeedData.MATERIAL_ID,
        "matpdf_${EnvsCvac01SeedData.MATERIAL_ID}",
        "chap_pdf_${EnvsCvac01SeedData.CHAPTER_ID}",
        Envs5MarksSeedData.CHAPTER_ID,
        Envs5MarksSeedData.MATERIAL_ID,
        "matpdf_${Envs5MarksSeedData.MATERIAL_ID}",
        "chap_pdf_${Envs5MarksSeedData.CHAPTER_ID}",
        IndianConstitutionSeedData.CHAPTER_1_ID,
        IndianConstitutionSeedData.MATERIAL_1_ID,
        "matpdf_${IndianConstitutionSeedData.MATERIAL_1_ID}",
        "chap_pdf_${IndianConstitutionSeedData.CHAPTER_1_ID}",
        IndianConstitutionSeedData.CHAPTER_2_ID,
        IndianConstitutionSeedData.MATERIAL_2_ID,
        "matpdf_${IndianConstitutionSeedData.MATERIAL_2_ID}",
        "chap_pdf_${IndianConstitutionSeedData.CHAPTER_2_ID}"
    )
    if (itemId in explicitNewIds) return true
    if (createdAt <= 0L) return false
    val age = System.currentTimeMillis() - createdAt
    return age in 0L..FOURTEEN_DAYS_MS
}

@Composable
fun NewAddedBadge(
    modifier: Modifier = Modifier,
    label: String = "New added"
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val pulse = if (reducedMotion) 0.96f else {
        val inf = rememberInfiniteTransition(label = "new_added_pulse")
        inf.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "new_added_alpha"
        ).value
    }
    val sheenProgress = if (reducedMotion) -1f else {
        val inf = rememberInfiniteTransition(label = "new_added_sheen")
        inf.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "new_added_sheen_x"
        ).value
    }
    val glintScale = if (reducedMotion) 1f else 0.72f + (pulse - 0.86f) * 3.6f

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFFFFF8D6).copy(alpha = 0.95f),
                    Color(0xFFFFD54F).copy(alpha = 0.85f),
                    Color(0xFFFF9BD2).copy(alpha = 0.95f)
                )
            )
        ),
        shadowElevation = 5.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFFDB2777),
                            Color(0xFFF43F5E),
                            Color(0xFFF59E0B)
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    if (!reducedMotion && sheenProgress in -0.3f..1.5f) {
                        val sx = size.width * sheenProgress
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.42f),
                                    Color.Transparent
                                ),
                                start = Offset(sx - 18f, 0f),
                                end = Offset(sx + 18f, size.height)
                            )
                        )
                    }
                }
                .padding(horizontal = 8.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Twinkling 4-point diamond spark
            Canvas(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer {
                        scaleX = glintScale
                        scaleY = glintScale
                        rotationZ = if (reducedMotion) 0f else (pulse - 0.86f) * 180f
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rOuter = size.minDimension / 2f
                val rInner = rOuter * 0.28f
                val diamond = Path().apply {
                    moveTo(cx, cy - rOuter)
                    lineTo(cx + rInner, cy - rInner)
                    lineTo(cx + rOuter, cy)
                    lineTo(cx + rInner, cy + rInner)
                    lineTo(cx, cy + rOuter)
                    lineTo(cx - rInner, cy + rInner)
                    lineTo(cx - rOuter, cy)
                    lineTo(cx - rInner, cy - rInner)
                    close()
                }
                drawPath(diamond, color = Color(0xFFFFFBEB))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 0.35.sp
                ),
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

/**
 * Premium animated Electromagnetic Split Bridge separating ENVS and AEC into two distinct subjects
 * with rotating aurora border glow, triple harmonic glowing magnetic waves, forked golden-white
 * plasma lightning arcs, expanding concentric magnetic flux rings, streaming bidirectional electron
 * orbs, and a glossy vector horseshoe magnet core in the center.
 */
@Composable
fun ElectromagneticEnvsAecBridge(
    envsSelected: Boolean,
    aecSelected: Boolean,
    onSelectEnvs: () -> Unit,
    onSelectAec: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val phase = if (reducedMotion) 0.25f else {
        val inf = rememberInfiniteTransition(label = "em_bridge_inf")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "em_bridge_phase"
        ).value
    }
    val fastPhase = if (reducedMotion) 0.3f else {
        val inf = rememberInfiniteTransition(label = "em_bridge_fast")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "em_bridge_fast_phase"
        ).value
    }
    val pulse = if (reducedMotion) 0.8f else {
        val inf = rememberInfiniteTransition(label = "em_bridge_pulse")
        inf.animateFloat(
            initialValue = 0.42f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "em_bridge_glow"
        ).value
    }

    val auroraAngle = phase * 360f
    val borderBrush = Brush.sweepGradient(
        colors = listOf(
            Color(0xFF00F5D4).copy(alpha = 0.8f + 0.2f * pulse),
            Color(0xFF38BDF8).copy(alpha = 0.72f),
            Color(0xFFFFE57F).copy(alpha = 0.9f),
            Color(0xFFFF5DB1).copy(alpha = 0.8f + 0.2f * pulse),
            Color(0xFF818CF8).copy(alpha = 0.82f),
            Color(0xFF00F5D4).copy(alpha = 0.8f + 0.2f * pulse)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(borderBrush)
            .padding(1.6.dp)
            .testTag("em_envs_aec_bridge")
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(20.5.dp),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF030D2B),
                                Color(0xFF0C184A),
                                Color(0xFF1D0E47),
                                Color(0xFF0B1C45)
                            )
                        )
                    )
                    .drawWithContent {
                        // Ambient aurora corner glow & moving glass sheen behind content
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF00F5D4).copy(alpha = 0.16f * pulse),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.12f, h * 0.5f),
                                radius = h * 1.15f
                            ),
                            center = Offset(w * 0.12f, h * 0.5f),
                            radius = h * 1.15f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFF5DB1).copy(alpha = 0.18f * pulse),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.88f, h * 0.5f),
                                radius = h * 1.15f
                            ),
                            center = Offset(w * 0.88f, h * 0.5f),
                            radius = h * 1.15f
                        )
                        if (!reducedMotion) {
                            val sheenX = (phase * 1.8f - 0.4f) * w
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.08f),
                                        Color(0xFFFFE57F).copy(alpha = 0.07f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sheenX - 60f, 0f),
                                    end = Offset(sheenX + 60f, h)
                                )
                            )
                        }
                        // Floating cosmic dust micro-sparks
                        for (i in 0..7) {
                            val seed = i * 1.37f
                            val px = w * ((0.08f + i * 0.12f + sin(phase * 2f * PI.toFloat() + seed) * 0.02f).coerceIn(0.03f, 0.97f))
                            val py = h * ((0.18f + ((i * 29) % 68) / 100f + cos(phase * 2f * PI.toFloat() + seed) * 0.06f).coerceIn(0.08f, 0.92f))
                            val a = (0.28f + 0.55f * (0.5f + 0.5f * sin(phase * 4f * PI.toFloat() + seed))).coerceIn(0f, 1f)
                            val c = when (i % 3) {
                                0 -> Color(0xFF67E8F9)
                                1 -> Color(0xFFFFE57F)
                                else -> Color(0xFFF9A8D4)
                            }
                            drawCircle(color = c.copy(alpha = a), radius = (1.1f + (i % 2) * 0.7f).dp.toPx(), center = Offset(px, py))
                        }
                        drawContent()
                    }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color(0xFF00F5D4).copy(alpha = 0.65f + 0.35f * pulse))
                            )
                            Text(
                                text = "⚡ Separated Subjects",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFCCFBF1)
                            )
                        }
                        Text(
                            text = "ENVS  •  MAGNETIC LINK  •  AEC1",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.55.sp
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFE57F)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // ENVS Pole Button (Emerald-Cyan glossy plasma chip)
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(
                                width = if (envsSelected) 1.9.dp else 1.2.dp,
                                brush = Brush.linearGradient(
                                    if (envsSelected) {
                                        listOf(Color(0xFF6EE7B7), Color(0xFF00F5D4), Color(0xFFFFE57F))
                                    } else {
                                        listOf(Color(0xFF34D399).copy(alpha = 0.8f), Color(0xFF0EA5E9).copy(alpha = 0.65f))
                                    }
                                )
                            ),
                            shadowElevation = if (envsSelected) 8.dp else 2.dp,
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .clickable(onClick = onSelectEnvs)
                                .testTag("em_pole_envs")
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF044E3B).copy(alpha = if (envsSelected) 0.98f else 0.78f),
                                                Color(0xFF0E7490).copy(alpha = if (envsSelected) 0.95f else 0.72f)
                                            )
                                        )
                                    )
                                    .drawWithContent {
                                        drawContent()
                                        // Top specular glass highlight
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                                            ),
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, size.height * 0.45f),
                                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = "ENVS Subject",
                                    tint = Color(0xFF6EE7B7),
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        text = "ENVS",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Env. Studies",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                        color = Color(0xFFA7F3D0)
                                    )
                                }
                            }
                        }

                        // Ultra-Premium Live Electromagnetic Plasma & Flux Field Canvas
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val cy = h / 2f
                            val mx = w / 2f
                            val twoPi = (PI * 2.0).toFloat()
                            val rad = phase * twoPi
                            val fastRad = fastPhase * twoPi

                            // Expanding concentric magnetic flux pulse rings
                            for (ring in 0..1) {
                                val rp = (fastPhase + ring * 0.5f) % 1f
                                val rRadius = 11.dp.toPx() + rp * (h * 0.44f)
                                val rAlpha = (1f - rp) * 0.45f
                                drawCircle(
                                    color = if (ring == 0) Color(0xFF00F5D4).copy(alpha = rAlpha) else Color(0xFFFF5DB1).copy(alpha = rAlpha),
                                    radius = rRadius,
                                    center = Offset(mx, cy),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }

                            // Soft dual-tone plasma core aura
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFE57F).copy(alpha = 0.25f * pulse),
                                        Color(0xFF00F5D4).copy(alpha = 0.22f * pulse),
                                        Color(0xFFFF5DB1).copy(alpha = 0.14f * pulse),
                                        Color.Transparent
                                    ),
                                    center = Offset(mx, cy),
                                    radius = h * 0.72f
                                ),
                                center = Offset(mx, cy),
                                radius = h * 0.72f
                            )

                            // Three harmonic glowing magnetic waves + forked lightning filament
                            val cyanPath = Path()
                            val violetPath = Path()
                            val pinkPath = Path()
                            val arcMain = Path()
                            val arcFork = Path()
                            val steps = 34
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps.toFloat()
                                val x = w * t
                                val envelope = sin(t * PI.toFloat())
                                val y1 = cy + sin(t * twoPi * 2f - rad * 2f) * (h * 0.30f) * envelope
                                val y2 = cy + sin(t * twoPi * 1.5f + rad * 2f + 1.1f) * (h * 0.19f) * envelope
                                val y3 = cy - sin(t * twoPi * 2f + rad * 2f) * (h * 0.30f) * envelope
                                val jitter1 = if (i == 0 || i == steps) 0f else {
                                    (sin(i * 9.1f + fastRad * 7f) * 0.65f + cos(i * 13.7f - fastRad * 5f) * 0.35f) * (h * 0.16f) * envelope
                                }
                                val jitter2 = if (i == 0 || i == steps) 0f else {
                                    sin(i * 11.4f - fastRad * 8f) * (h * 0.10f) * envelope
                                }
                                if (i == 0) {
                                    cyanPath.moveTo(x, y1)
                                    violetPath.moveTo(x, y2)
                                    pinkPath.moveTo(x, y3)
                                    arcMain.moveTo(x, cy + jitter1)
                                    arcFork.moveTo(x, cy + jitter2)
                                } else {
                                    cyanPath.lineTo(x, y1)
                                    violetPath.lineTo(x, y2)
                                    pinkPath.lineTo(x, y3)
                                    arcMain.lineTo(x, cy + jitter1)
                                    arcFork.lineTo(x, cy + jitter2)
                                }
                            }

                            // Outer neon bloom layers
                            drawPath(
                                cyanPath,
                                color = Color(0xFF00F5D4).copy(alpha = 0.28f + 0.16f * pulse),
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                violetPath,
                                color = Color(0xFF818CF8).copy(alpha = 0.24f + 0.14f * pulse),
                                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                pinkPath,
                                color = Color(0xFFFF5DB1).copy(alpha = 0.28f + 0.16f * pulse),
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            // Crisp inner glowing wire filaments
                            drawPath(
                                cyanPath,
                                color = Color(0xFF67E8F9),
                                style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                violetPath,
                                color = Color(0xFFC4B5FD),
                                style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                pinkPath,
                                color = Color(0xFFF9A8D4),
                                style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            // Dual crackling golden-white plasma arcs
                            drawPath(
                                arcFork,
                                color = Color(0xFF38BDF8).copy(alpha = 0.45f * pulse),
                                style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                arcMain,
                                color = Color(0xFFFFE57F).copy(alpha = 0.55f + 0.45f * pulse),
                                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                arcMain,
                                color = Color.White.copy(alpha = 0.65f * pulse),
                                style = Stroke(width = 0.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            // 6 bidirectional streaming electron orbs across all 3 waves
                            for (k in 0..1) {
                                val tFwd = (fastPhase + k * 0.5f) % 1f
                                val envFwd = sin(tFwd * PI.toFloat())
                                val bx1 = w * tFwd
                                val by1 = cy + sin(tFwd * twoPi * 2f - rad * 2f) * (h * 0.30f) * envFwd
                                drawCircle(color = Color(0xFF00F5D4).copy(alpha = 0.4f), radius = 6.dp.toPx(), center = Offset(bx1, by1))
                                drawCircle(color = Color(0xFF00F5D4), radius = 3.2.dp.toPx(), center = Offset(bx1, by1))
                                drawCircle(color = Color.White, radius = 1.4.dp.toPx(), center = Offset(bx1, by1))

                                val tMid = (phase + k * 0.5f) % 1f
                                val envMid = sin(tMid * PI.toFloat())
                                val bxm = w * tMid
                                val bym = cy + sin(tMid * twoPi * 1.5f + rad * 2f + 1.1f) * (h * 0.19f) * envMid
                                drawCircle(color = Color(0xFFFFE57F).copy(alpha = 0.42f), radius = 5.dp.toPx(), center = Offset(bxm, bym))
                                drawCircle(color = Color(0xFFFFE57F), radius = 2.6.dp.toPx(), center = Offset(bxm, bym))
                                drawCircle(color = Color.White, radius = 1.2.dp.toPx(), center = Offset(bxm, bym))

                                val tRev = 1f - ((fastPhase + k * 0.5f + 0.25f) % 1f)
                                val envRev = sin(tRev * PI.toFloat())
                                val bx2 = w * tRev
                                val by2 = cy - sin(tRev * twoPi * 2f + rad * 2f) * (h * 0.30f) * envRev
                                drawCircle(color = Color(0xFFFF5DB1).copy(alpha = 0.4f), radius = 6.dp.toPx(), center = Offset(bx2, by2))
                                drawCircle(color = Color(0xFFFF5DB1), radius = 3.2.dp.toPx(), center = Offset(bx2, by2))
                                drawCircle(color = Color.White, radius = 1.4.dp.toPx(), center = Offset(bx2, by2))
                            }

                            // Glowing terminal sockets on left & right
                            drawCircle(color = Color(0xFF00F5D4).copy(alpha = 0.35f + 0.3f * pulse), radius = 7.dp.toPx(), center = Offset(2.dp.toPx(), cy))
                            drawCircle(color = Color(0xFF34D399), radius = 4.dp.toPx(), center = Offset(2.dp.toPx(), cy))
                            drawCircle(color = Color.White, radius = 1.7.dp.toPx(), center = Offset(2.dp.toPx(), cy))

                            drawCircle(color = Color(0xFFFF5DB1).copy(alpha = 0.35f + 0.3f * pulse), radius = 7.dp.toPx(), center = Offset(w - 2.dp.toPx(), cy))
                            drawCircle(color = Color(0xFFF472B6), radius = 4.dp.toPx(), center = Offset(w - 2.dp.toPx(), cy))
                            drawCircle(color = Color.White, radius = 1.7.dp.toPx(), center = Offset(w - 2.dp.toPx(), cy))

                            // Rotating orbital dashed ring around the central horseshoe magnet
                            val mr = 11.5.dp.toPx()
                            rotate(degrees = if (reducedMotion) 0f else auroraAngle, pivot = Offset(mx, cy)) {
                                drawCircle(
                                    color = Color(0xFF67E8F9).copy(alpha = 0.72f),
                                    radius = mr * 1.38f,
                                    center = Offset(mx, cy),
                                    style = Stroke(
                                        width = 1.3.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 7f), 0f)
                                    )
                                )
                            }

                            // Central dark glossy medallion housing the horseshoe magnet
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF1E293B), Color(0xFF060E2E)),
                                    center = Offset(mx - 2.dp.toPx(), cy - 2.dp.toPx()),
                                    radius = mr * 1.15f
                                ),
                                radius = mr * 1.12f,
                                center = Offset(mx, cy)
                            )
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color(0xFFFFE57F), Color(0xFF00F5D4), Color(0xFFFF5DB1), Color(0xFFFFE57F)),
                                    center = Offset(mx, cy)
                                ),
                                radius = mr * 1.12f,
                                center = Offset(mx, cy),
                                style = Stroke(width = 1.5.dp.toPx())
                            )

                            // Crisp 3D-shaded horseshoe magnet vector
                            val mSize = 12.dp.toPx()
                            val mLeft = mx - mSize / 2f - 0.8.dp.toPx()
                            val mTop = cy - mSize / 2f
                            drawArc(
                                color = Color(0xFFEF4444),
                                startAngle = 90f,
                                sweepAngle = 90f,
                                useCenter = false,
                                topLeft = Offset(mLeft, mTop),
                                size = Size(mSize, mSize),
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Butt)
                            )
                            drawArc(
                                color = Color(0xFF3B82F6),
                                startAngle = 180f,
                                sweepAngle = 90f,
                                useCenter = false,
                                topLeft = Offset(mLeft, mTop),
                                size = Size(mSize, mSize),
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Butt)
                            )
                            // Pole tips
                            drawRoundRect(
                                color = Color(0xFFEF4444),
                                topLeft = Offset(mx - 1.dp.toPx(), mTop - 1.5.dp.toPx()),
                                size = Size(4.2.dp.toPx(), 3.2.dp.toPx()),
                                cornerRadius = CornerRadius(0.6.dp.toPx())
                            )
                            drawRoundRect(
                                color = Color(0xFF3B82F6),
                                topLeft = Offset(mx - 1.dp.toPx(), mTop + mSize - 1.7.dp.toPx()),
                                size = Size(4.2.dp.toPx(), 3.2.dp.toPx()),
                                cornerRadius = CornerRadius(0.6.dp.toPx())
                            )
                            // Brushed silver end-caps
                            drawRoundRect(
                                color = Color(0xFFF1F5F9),
                                topLeft = Offset(mx + 2.6.dp.toPx(), mTop - 1.5.dp.toPx()),
                                size = Size(2.7.dp.toPx(), 3.2.dp.toPx()),
                                cornerRadius = CornerRadius(0.6.dp.toPx())
                            )
                            drawRoundRect(
                                color = Color(0xFFF1F5F9),
                                topLeft = Offset(mx + 2.6.dp.toPx(), mTop + mSize - 1.7.dp.toPx()),
                                size = Size(2.7.dp.toPx(), 3.2.dp.toPx()),
                                cornerRadius = CornerRadius(0.6.dp.toPx())
                            )
                        }

                        // AEC1 Pole Button (Violet-Rose glossy plasma chip)
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(
                                width = if (aecSelected) 1.9.dp else 1.2.dp,
                                brush = Brush.linearGradient(
                                    if (aecSelected) {
                                        listOf(Color(0xFFF9A8D4), Color(0xFFFF5DB1), Color(0xFFFFE57F))
                                    } else {
                                        listOf(Color(0xFFA78BFA).copy(alpha = 0.8f), Color(0xFFF472B6).copy(alpha = 0.65f))
                                    }
                                )
                            ),
                            shadowElevation = if (aecSelected) 8.dp else 2.dp,
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .clickable(onClick = onSelectAec)
                                .testTag("em_pole_aec")
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF4C1D95).copy(alpha = if (aecSelected) 0.98f else 0.78f),
                                                Color(0xFF9D174D).copy(alpha = if (aecSelected) 0.95f else 0.72f)
                                            )
                                        )
                                    )
                                    .drawWithContent {
                                        drawContent()
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                                            ),
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, size.height * 0.45f),
                                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "AEC1",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "English",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                        color = Color(0xFFFBCFE8)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.AutoStories,
                                    contentDescription = "AEC1 English Subject",
                                    tint = Color(0xFFF9A8D4),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
