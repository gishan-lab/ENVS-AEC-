package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.CollegeNoticeEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.UserEntity
import com.example.util.BrandConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Performance Metrics (100% real MockTestAttemptEntity calculations)
// ─────────────────────────────────────────────────────────────────────────────

data class DashboardPerformanceStats(
    val hasAttempts: Boolean = false,
    val scorePercent: Int = 0,
    val correctPercent: Int = 0,
    val wrongPercent: Int = 0,
    val skippedPercent: Int = 0,
    val latestScoreLabel: String = "—",
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val totalSkipped: Int = 0
)

fun computeDashboardPerformance(attempts: List<MockTestAttemptEntity>): DashboardPerformanceStats {
    if (attempts.isEmpty()) return DashboardPerformanceStats()
    var totalQuestions = 0
    var totalCorrect = 0
    var totalWrong = 0
    var totalSkipped = 0

    for (attempt in attempts) {
        val qCount = attempt.totalQuestions.coerceAtLeast(0)
        val correct = attempt.correctCount.coerceIn(0, qCount)
        val answeredCount = runCatching {
            if (attempt.answersJson.isBlank()) qCount
            else {
                val obj = JSONObject(attempt.answersJson)
                var count = 0
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val v = obj.optInt(key, -1)
                    if (v >= 0) count++
                }
                count.coerceIn(0, qCount)
            }
        }.getOrDefault(qCount)

        val skipped = (qCount - answeredCount).coerceAtLeast(0)
        val wrong = (qCount - correct - skipped).coerceAtLeast(0)
        totalQuestions += qCount
        totalCorrect += correct
        totalWrong += wrong
        totalSkipped += skipped
    }

    val latest = attempts.maxByOrNull { it.completedAt } ?: attempts.first()
    val latestPct = if (latest.totalMarks > 0) {
        ((latest.score.toFloat() / latest.totalMarks) * 100f).toInt().coerceIn(0, 100)
    } else 0

    val correctPct = if (totalQuestions > 0) ((totalCorrect.toFloat() / totalQuestions) * 100f).toInt().coerceIn(0, 100) else 0
    val skippedPct = if (totalQuestions > 0) ((totalSkipped.toFloat() / totalQuestions) * 100f).toInt().coerceIn(0, 100) else 0
    val wrongPct = if (totalQuestions > 0) (100 - correctPct - skippedPct).coerceIn(0, 100) else 0

    return DashboardPerformanceStats(
        hasAttempts = true,
        scorePercent = if (totalQuestions > 0) correctPct else latestPct,
        correctPercent = correctPct,
        wrongPercent = wrongPct,
        skippedPercent = skippedPct,
        latestScoreLabel = "$latestPct/100",
        totalCorrect = totalCorrect,
        totalWrong = totalWrong,
        totalSkipped = totalSkipped
    )
}

@Composable
fun rememberPrefersReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared Luxury Canvas Helpers (3D Shading, Shimmer, Sparkles, Hearts)
// ─────────────────────────────────────────────────────────────────────────────

private fun DrawScope.drawGlossyHeart(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f
) {
    val path = Path().apply {
        val topY = center.y - radius * 0.28f
        moveTo(center.x, center.y + radius * 0.92f)
        cubicTo(
            center.x - radius * 1.35f, center.y + radius * 0.14f,
            center.x - radius * 0.96f, center.y - radius * 1.05f,
            center.x, topY
        )
        cubicTo(
            center.x + radius * 0.96f, center.y - radius * 1.05f,
            center.x + radius * 1.35f, center.y + radius * 0.14f,
            center.x, center.y + radius * 0.92f
        )
        close()
    }
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.72f * alpha), color.copy(alpha = alpha)),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.35f
        )
    )
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color.copy(alpha = alpha))
}

@Composable
private fun LuxuryShimmerBorderBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.6.dp,
    reducedMotion: Boolean = false,
    colors: List<Color> = listOf(
        Color(0xFFFFE57F),
        Color(0xFFD99800),
        Color(0xFFFF7EC3),
        Color(0xFFFFF4C2),
        Color(0xFFD99800),
        Color(0xFFFFE57F)
    ),
    content: @Composable () -> Unit
) {
    val angle = if (reducedMotion) 40f else {
        val transition = rememberInfiniteTransition(label = "luxury_border_spin")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "luxury_border_angle"
        )
        a
    }

    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                rotate(degrees = angle) {
                    val maxDim = size.maxDimension * 1.6f
                    drawRect(
                        brush = Brush.sweepGradient(colors = colors, center = center),
                        topLeft = Offset(center.x - maxDim / 2f, center.y - maxDim / 2f),
                        size = Size(maxDim, maxDim)
                    )
                }
            }
            .padding(borderWidth)
            .clip(shape)
    ) {
        content()
    }
}

@Composable
private fun Modifier.specularSheenSweep(
    enabled: Boolean,
    durationMillis: Int = 3800,
    delayMillis: Int = 0,
    peakAlpha: Float = 0.24f,
    tint: Color = Color.White
): Modifier {
    if (!enabled) return this
    val transition = rememberInfiniteTransition(label = "spec_sheen")
    val p by transition.animateFloat(
        initialValue = -0.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spec_sheen_pos"
    )
    return this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w > 0f && h > 0f) {
            val sx = w * p - w * 0.28f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, tint.copy(alpha = peakAlpha), Color.Transparent),
                    start = Offset(sx, 0f),
                    end = Offset(sx + w * 0.42f, h)
                )
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. Luxury Studio Header (3D Liquid-Gold Silk BG + Glowing Crest + Bell + Gear)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AnimatedDashboardHeader(
    branding: BrandingSettingsEntity,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val scope = rememberCoroutineScope()
    val gearRotation = remember { Animatable(0f) }
    var reveal by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { reveal = true }

    val infinite = rememberInfiniteTransition(label = "dash_hdr_inf")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hdr_wave_phase"
    )
    val bgDrift by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hdr_bg_drift"
    )
    val bellAngle by infinite.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hdr_bell_shake"
    )
    val crestAlpha by animateFloatAsState(
        targetValue = if (reveal) 1f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "hdr_crest_alpha"
    )
    val crestScale by animateFloatAsState(
        targetValue = if (reveal) 1f else 0.78f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "hdr_crest_scale"
    )

    val activeHeaderShape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, activeHeaderShape, ambientColor = Color(0xFF0A2A78), spotColor = Color(0xFF06163E))
            .clip(activeHeaderShape)
    ) {
        // Studio-rendered 3D liquid gold & royal navy silk backdrop with gentle Ken Burns drift
        Image(
            painter = painterResource(id = R.drawable.img_dash_header_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    if (!reducedMotion) {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        translationX = bgDrift * 14f
                        translationY = bgDrift * 4f
                    }
                }
        )

        // Subtle atmospheric gradient scrim for ultra-crisp text contrast
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x66041033),
                            Color(0x3307205E),
                            Color(0x55040F2E)
                        )
                    )
                )
        )

        // Floating golden bokeh & shimmering light ribbon along curved bottom edge
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (!reducedMotion) {
                val p1 = wavePhase * 2f * PI.toFloat()
                // Twinkling micro stars & glowing specks
                val stars = listOf(
                    Triple(0.14f, 0.22f, 5f),
                    Triple(0.42f, 0.16f, 4f),
                    Triple(0.68f, 0.26f, 6f),
                    Triple(0.86f, 0.18f, 4.5f),
                    Triple(0.56f, 0.64f, 4f),
                    Triple(0.28f, 0.72f, 5f)
                )
                stars.forEachIndexed { idx, (fx, fy, r) ->
                    val tw = 0.25f + 0.75f * ((sin(p1 + idx * 1.4f) + 1f) * 0.5f)
                    drawFourPointStar(
                        center = Offset(w * fx, h * fy + sin(p1 + idx) * 6f),
                        radius = r.dp.toPx() * (0.65f + 0.45f * tw),
                        color = if (idx % 2 == 0) Color(0xFFFFEC99) else Color(0xFFFFA8D5),
                        alpha = 0.72f * tw
                    )
                }
            }

            // Moving liquid-gold shimmer along the curved rim
            val rimPath = Path().apply {
                moveTo(0f, h - 18.dp.toPx())
                quadraticTo(w * 0.28f, h - 2.dp.toPx(), w * 0.55f, h - 11.dp.toPx())
                quadraticTo(w * 0.80f, h - 20.dp.toPx(), w, h - 7.dp.toPx())
            }
            drawPath(
                path = rimPath,
                color = Color(0x66F7C331),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            if (!reducedMotion) {
                val glowX = w * ((wavePhase * 1.4f) - 0.2f)
                drawPath(
                    path = rimPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0xFFFFF3B0), Color(0xFFFF9BD2), Color.Transparent),
                        startX = glowX - w * 0.22f,
                        endX = glowX + w * 0.22f
                    ),
                    style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        alpha = crestAlpha
                        scaleX = crestScale
                        scaleY = crestScale
                    }
            ) {
                // Rotating jewel-gold halo framing the official ENVS / AEC® crest
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(60.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val spin = if (reducedMotion) 25f else wavePhase * 360f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x99F7C331), Color(0x44FF7EC3), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.56f
                        )
                        rotate(spin) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color(0xFFFFE57F),
                                        Color(0xFFD99800),
                                        Color(0xFFFF7EC3),
                                        Color(0xFFFFFFFF),
                                        Color(0xFFFFE57F)
                                    )
                                ),
                                radius = size.minDimension * 0.45f,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 48.dp,
                        showGoldRing = false
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ENVS / ",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "AEC®",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFD84D),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = BrandConstants.MOTTO,
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.6.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFE89C),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.16f), CircleShape)
                            .border(1.dp, Color(0x88FFE082), CircleShape)
                            .testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    if (!reducedMotion && unreadCount > 0) {
                                        rotationZ = bellAngle
                                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.1f)
                                    }
                                }
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = (-4).dp, y = 4.dp)
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFFF3E78), Color(0xFFDC2626))),
                                    CircleShape
                                )
                                .border(1.5.dp, Color.White, CircleShape)
                                .padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                val gearIdleInf = rememberInfiniteTransition(label = "hdr_gear_idle")
                val gearIdleSpin by gearIdleInf.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 14000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "hdr_gear_idle_spin"
                )
                IconButton(
                    onClick = {
                        if (!reducedMotion) {
                            scope.launch {
                                gearRotation.animateTo(
                                    targetValue = gearRotation.value + 360f,
                                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                        onSettingsClick()
                    },
                    modifier = Modifier
                        .background(
                            Brush.radialGradient(listOf(Color(0x44FFE57F), Color(0x26FF7EC3))),
                            CircleShape
                        )
                        .border(
                            1.2.dp,
                            Brush.linearGradient(listOf(Color(0xAAFFE57F), Color(0x88FF9BD2), Color(0xAAFFE57F))),
                            CircleShape
                        )
                        .testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings and Profile",
                        tint = Color(0xFFFFF4C2),
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                rotationZ = gearRotation.value + if (reducedMotion) 0f else gearIdleSpin
                            }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. Romantic 3D Student Profile Card (Studio Roses & Glass Hearts BG)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun RomanticStudentProfileCard(
    user: UserEntity,
    universityLabel: String,
    collegeLabel: String,
    courseSemesterLabel: String,
    isPendingVerification: Boolean,
    isDark: Boolean,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    var entered by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { entered = true }

    val cardAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "prof_card_alpha"
    )
    val cardSlideY by animateFloatAsState(
        targetValue = if (entered) 0f else 28f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "prof_card_slide"
    )

    val inf = rememberInfiniteTransition(label = "prof_inf")
    val ringSpin by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "prof_ring_spin"
    )
    val floatPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "prof_float"
    )
    val checkPulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "prof_check_pulse"
    )

    val avatarPath = user.avatarPath
    val avatarFileExists = remember(avatarPath) {
        !avatarPath.isNullOrBlank() && File(avatarPath).exists()
    }

    val shape = RoundedCornerShape(24.dp)

    LuxuryShimmerBorderBox(
        shape = shape,
        borderWidth = 2.dp,
        reducedMotion = reducedMotion,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .offset(y = (-24).dp)
            .graphicsLayer {
                alpha = cardAlpha
                translationY = cardSlideY
            }
            .shadow(18.dp, shape, ambientColor = Color(0xFF0E348A).copy(alpha = 0.25f), spotColor = Color(0xFFBE185D).copy(alpha = 0.22f))
            .premiumTouchTilt(interactionSource = interactionSource, maxTiltDegrees = 4f, pressedScale = 0.985f)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onProfileClick)
            .testTag("home_profile_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .specularSheenSweep(enabled = !reducedMotion, durationMillis = 4800, peakAlpha = 0.14f, tint = Color(0xFFFFF5D6))
        ) {
            // Studio-rendered pearl & 3D roses/glass-hearts background
            Image(
                painter = painterResource(id = R.drawable.img_dash_profile_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Readability veil (especially for dark mode and left side text)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xEB0E1E46), Color(0xDD142654), Color(0x661C1233))
                            } else {
                                listOf(Color(0xE8FFFFFF), Color(0xBBFFFFFF), Color(0x00FFFFFF))
                            }
                        )
                    )
            )

            // Floating mini translucent hearts & sparkles on the right floral zone only
            if (!reducedMotion) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    drawGlossyHeart(
                        center = Offset(w * 0.78f + cos(floatPhase) * 4f, h * 0.22f + sin(floatPhase) * 6f),
                        radius = 5.5.dp.toPx(),
                        color = Color(0xFFFF4D94),
                        alpha = 0.72f
                    )
                    drawGlossyHeart(
                        center = Offset(w * 0.92f - sin(floatPhase) * 3f, h * 0.42f + cos(floatPhase) * 5f),
                        radius = 4.2.dp.toPx(),
                        color = Color(0xFFFF85B8),
                        alpha = 0.65f
                    )
                    drawFourPointStar(
                        center = Offset(w * 0.73f, h * 0.68f + sin(floatPhase * 1.4f) * 4f),
                        radius = 5.5.dp.toPx(),
                        color = Color(0xFFFFD54F),
                        alpha = 0.5f + 0.5f * ((sin(floatPhase * 1.8f) + 1f) * 0.5f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rotating jewel-gold avatar frame
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x88F7C331), Color(0x33FF7EC3), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.54f
                        )
                        rotate(if (reducedMotion) 25f else ringSpin) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color(0xFFFFE57F),
                                        Color(0xFFD99800),
                                        Color(0xFFFFF8D6),
                                        Color(0xFFFF7EC3),
                                        Color(0xFFFFE57F)
                                    )
                                ),
                                radius = size.minDimension * 0.46f,
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF0A2463), Color(0xFF1E4FD6)))
                            )
                    ) {
                        if (avatarFileExists && !avatarPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(avatarPath),
                                contentDescription = "Student profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = user.fullName.take(1).uppercase().ifBlank { "S" },
                                color = Color(0xFFFFE89C),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 68.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = user.fullName,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color.White else Color(0xFF061947),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified student profile",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier
                                .size(19.dp)
                                .graphicsLayer {
                                    if (!reducedMotion) {
                                        scaleX = checkPulse
                                        scaleY = checkPulse
                                    }
                                }
                        )
                    }
                    Text(
                        text = "🎓 $universityLabel",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color(0xFFDCEBFF) else Color(0xFF334155),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "🏛️ $collegeLabel",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color(0xFFDCEBFF) else Color(0xFF334155),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "📖 $courseSemesterLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFFFD84D) else Color(0xFF0E348A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isPendingVerification) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            color = Color(0xFFFFF3CD),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B))
                        ) {
                            Text(
                                text = "⏳ Pending Verification",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Romantic tagline tucked gracefully over the right floral band
            Text(
                text = "Dream Big...\nStudy Hard...",
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) Color(0xFFF9A8D4) else Color(0xFF9D174D),
                textAlign = TextAlign.End,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 10.dp)
                    .background(
                        color = if (isDark) Color(0x88161130) else Color(0xCCFFFFFF),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. Premium 3D Glass Statistics Row (4 Cards with Spring Entrance & Counting)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun DashboardStatsRow(
    completedChapters: Int,
    totalChapters: Int,
    progressPercent: Int,
    latestScoreLabel: String,
    streakDays: Int,
    selectedIndex: Int,
    onSelectStat: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    var animateTrigger by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { animateTrigger = true }

    val animDone by animateIntAsState(
        targetValue = if (animateTrigger) completedChapters else 0,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "stat_done"
    )
    val animPct by animateIntAsState(
        targetValue = if (animateTrigger) progressPercent else 0,
        animationSpec = tween(durationMillis = 880, easing = FastOutSlowInEasing),
        label = "stat_pct"
    )
    val animStreak by animateIntAsState(
        targetValue = if (animateTrigger) streakDays else 0,
        animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing),
        label = "stat_streak"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard3D(
            value = "$animDone/$totalChapters",
            label = "Chapters",
            icon = Icons.Default.MenuBook,
            accent = Color(0xFF2563EB),
            glowBg = Color(0xFFDBEAFE),
            selected = selectedIndex == 0,
            entranceIndex = 0,
            reducedMotion = reducedMotion,
            onClick = { onSelectStat(0) },
            modifier = Modifier.weight(1f).testTag("stat_card_chapters")
        )
        StatCard3D(
            value = "$animPct%",
            label = "Progress",
            icon = Icons.Default.Check,
            accent = Color(0xFF16A34A),
            glowBg = Color(0xFFDCFCE7),
            selected = selectedIndex == 1,
            entranceIndex = 1,
            reducedMotion = reducedMotion,
            onClick = { onSelectStat(1) },
            modifier = Modifier.weight(1f).testTag("stat_card_progress")
        )
        StatCard3D(
            value = latestScoreLabel,
            label = "Test Score",
            icon = Icons.Default.WorkspacePremium,
            accent = Color(0xFFD97706),
            glowBg = Color(0xFFFEF3C7),
            selected = selectedIndex == 2,
            entranceIndex = 2,
            reducedMotion = reducedMotion,
            onClick = { onSelectStat(2) },
            modifier = Modifier.weight(1f).testTag("stat_card_score")
        )
        StatCard3D(
            value = "$animStreak",
            label = "Day Streak",
            icon = Icons.Default.LocalFireDepartment,
            accent = Color(0xFFEA580C),
            glowBg = Color(0xFFFFEDD5),
            selected = selectedIndex == 3,
            entranceIndex = 3,
            reducedMotion = reducedMotion,
            onClick = { onSelectStat(3) },
            modifier = Modifier.weight(1f).testTag("stat_card_streak")
        )
    }
}

@Composable
private fun StatCard3D(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    glowBg: Color,
    selected: Boolean,
    entranceIndex: Int,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    val borderBrush = if (selected) {
        Brush.linearGradient(listOf(Color(0xFFFFE066), Color(0xFFFF7EC3), Color(0xFFD99800)))
    } else {
        Brush.linearGradient(listOf(Color.White, accent.copy(alpha = 0.22f)))
    }

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (selected) 10.dp else 5.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 82.dp)
            .staggeredEntrance(entranceIndex, stepDelayMillis = 55)
            .premiumTouchTilt(interactionSource, maxTiltDegrees = 8f, pressedScale = 0.94f)
            .border(if (selected) 2.dp else 1.2.dp, borderBrush, shape)
            .clip(shape)
            .specularSheenSweep(
                enabled = !reducedMotion,
                durationMillis = 4400,
                delayMillis = entranceIndex * 320,
                peakAlpha = 0.20f,
                tint = if (selected) Color(0xFFFFE57F) else Color.White
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            glowBg.copy(alpha = 0.42f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 4.dp, vertical = 10.dp)
        ) {
            val icoInf = rememberInfiniteTransition(label = "stat_ico_$entranceIndex")
            val icoPhase by icoInf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2200 + entranceIndex * 360, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "stat_ico_phase_$entranceIndex"
            )
            val icoScale = if (reducedMotion) 1f else 1f + sin(icoPhase) * if (entranceIndex == 3) 0.14f else 0.08f
            val icoRot = if (reducedMotion) 0f else sin(icoPhase * 1.1f) * if (entranceIndex == 2) 7f else 4f
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .shadow(if (selected) 8.dp else 5.dp, CircleShape, ambientColor = accent, spotColor = accent)
                    .background(
                        Brush.radialGradient(listOf(Color.White, glowBg)),
                        CircleShape
                    )
                    .border(1.2.dp, accent.copy(alpha = 0.42f), CircleShape)
                    .graphicsLayer {
                        scaleX = icoScale
                        scaleY = icoScale
                    }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            rotationZ = icoRot
                            translationY = if (reducedMotion) 0f else -sin(icoPhase).coerceAtLeast(0f) * 1.8f
                        }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. 8 Luxury 3D Animated Feature Cards (2 Rows × 4 Columns)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun DashboardFeatureGrid(
    onStudyMaterials: () -> Unit,
    onAiStudy: () -> Unit,
    onMockTest: () -> Unit,
    onLearningProgress: () -> Unit,
    onExamRoutine: () -> Unit,
    onNoticeBoard: () -> Unit,
    onStudyGroups: () -> Unit,
    onAchievements: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            FeatureTile3D(
                title = "Study\nMaterials",
                topColor = Color(0xFFEFF6FF),
                bottomColor = Color(0xFFBFDBFE),
                accent = Color(0xFF1D4ED8),
                index = 0,
                reducedMotion = reducedMotion,
                onClick = onStudyMaterials,
                modifier = Modifier.weight(1f).testTag("feature_study_materials")
            ) { phase -> Icon3DStudyBooks(phase, reducedMotion) }

            FeatureTile3D(
                title = "AI Study\nAssistant",
                topColor = Color(0xFFFAF5FF),
                bottomColor = Color(0xFFE9D5FF),
                accent = Color(0xFF7C3AED),
                index = 1,
                reducedMotion = reducedMotion,
                onClick = onAiStudy,
                modifier = Modifier.weight(1f).testTag("feature_ai_study")
            ) { phase -> Icon3DAiRobot(phase, reducedMotion) }

            FeatureTile3D(
                title = "Mock\nTest",
                topColor = Color(0xFFF0FDF4),
                bottomColor = Color(0xFFBBF7D0),
                accent = Color(0xFF15803D),
                index = 2,
                reducedMotion = reducedMotion,
                onClick = onMockTest,
                modifier = Modifier.weight(1f).testTag("feature_mock_test")
            ) { phase -> Icon3DMockChecklist(phase, reducedMotion) }

            FeatureTile3D(
                title = "Learning\nProgress",
                topColor = Color(0xFFFFF7ED),
                bottomColor = Color(0xFFFED7AA),
                accent = Color(0xFFC2410C),
                index = 3,
                reducedMotion = reducedMotion,
                onClick = onLearningProgress,
                modifier = Modifier.weight(1f).testTag("feature_learning_progress")
            ) { phase -> Icon3DRisingAnalytics(phase, reducedMotion) }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            FeatureTile3D(
                title = "Exam\nRoutine",
                topColor = Color(0xFFEEF2FF),
                bottomColor = Color(0xFFC7D2FE),
                accent = Color(0xFF3730A3),
                index = 4,
                reducedMotion = reducedMotion,
                onClick = onExamRoutine,
                modifier = Modifier.weight(1f).testTag("feature_exam_routine")
            ) { phase -> Icon3DFlipCalendar(phase, reducedMotion) }

            FeatureTile3D(
                title = "Notice\nBoard",
                topColor = Color(0xFFFFF1F2),
                bottomColor = Color(0xFFFECDD3),
                accent = Color(0xFFBE123C),
                index = 5,
                reducedMotion = reducedMotion,
                onClick = onNoticeBoard,
                modifier = Modifier.weight(1f).testTag("feature_notice_board")
            ) { phase -> Icon3DMegaphone(phase, reducedMotion) }

            FeatureTile3D(
                title = "Study\nGroups",
                topColor = Color(0xFFF0F9FF),
                bottomColor = Color(0xFFBAE6FD),
                accent = Color(0xFF0369A1),
                index = 6,
                reducedMotion = reducedMotion,
                onClick = onStudyGroups,
                modifier = Modifier.weight(1f).testTag("feature_study_groups")
            ) { phase -> Icon3DStudyGroups(phase, reducedMotion) }

            FeatureTile3D(
                title = "Achieve-\nments",
                topColor = Color(0xFFFEFCE8),
                bottomColor = Color(0xFFFDE68A),
                accent = Color(0xFFB45309),
                index = 7,
                reducedMotion = reducedMotion,
                onClick = onAchievements,
                modifier = Modifier.weight(1f).testTag("feature_achievements")
            ) { phase -> Icon3DAchievementMedal(phase, reducedMotion) }
        }
    }
}

@Composable
private fun FeatureTile3D(
    title: String,
    topColor: Color,
    bottomColor: Color,
    accent: Color,
    index: Int,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable (phase: Float) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val inf = rememberInfiniteTransition(label = "feat_tile_$index")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600 + index * 220, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "feat_phase_$index"
    )
    val floatY = if (reducedMotion) 0f else sin(phase + index * 0.8f) * 3.5f

    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 114.dp)
            .staggeredEntrance(index, stepDelayMillis = 48)
            .premiumTouchTilt(interactionSource, maxTiltDegrees = 9f, pressedScale = 0.93f)
            .shadow(10.dp, shape, ambientColor = accent.copy(alpha = 0.35f), spotColor = accent.copy(alpha = 0.4f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.6.dp,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), accent.copy(alpha = 0.32f))),
                shape = shape
            )
            .specularSheenSweep(
                enabled = !reducedMotion,
                durationMillis = 4200,
                delayMillis = index * 260,
                peakAlpha = 0.32f
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        // Glossy top-half glass dome reflection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.46f)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer { translationY = floatY }
            ) {
                iconContent(if (reducedMotion) 0.4f else phase)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 10.5.sp,
                lineHeight = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0A1F54),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .shadow(3.dp, CircleShape, ambientColor = accent)
                    .background(
                        Brush.linearGradient(listOf(Color.White, topColor)),
                        CircleShape
                    )
                    .border(1.dp, accent.copy(alpha = 0.25f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

// ── 8 Multi-Layer 3D-Shaded Feature Icons ────────────────────────────────────

@Composable
private fun Icon3DStudyBooks(phase: Float, reducedMotion: Boolean) {
    val fanAngle = if (reducedMotion) 0f else sin(phase) * 4.5f
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        // Contact shadow
        drawOval(Color(0x331E3A8A), topLeft = Offset(w * 0.10f, h * 0.80f), size = Size(w * 0.80f, h * 0.14f))
        // Bottom navy book
        rotate(-fanAngle * 0.35f, Offset(w * 0.5f, h * 0.72f)) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                topLeft = Offset(w * 0.08f, h * 0.56f), size = Size(w * 0.84f, h * 0.24f),
                cornerRadius = CornerRadius(5.dp.toPx())
            )
            drawRoundRect(Color(0xFFDBEAFE), Offset(w * 0.14f, h * 0.62f), Size(w * 0.72f, h * 0.09f), CornerRadius(3.dp.toPx()))
        }
        // Middle gold-amber book
        rotate(fanAngle * 0.45f, Offset(w * 0.5f, h * 0.52f)) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFFBBF24), Color(0xFFF59E0B))),
                topLeft = Offset(w * 0.13f, h * 0.36f), size = Size(w * 0.74f, h * 0.22f),
                cornerRadius = CornerRadius(5.dp.toPx())
            )
            drawRoundRect(Color(0xFFFFFBEB), Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.08f), CornerRadius(3.dp.toPx()))
        }
        // Top sapphire-cyan book
        rotate(-fanAngle * 0.8f, Offset(w * 0.5f, h * 0.32f)) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFF0369A1), Color(0xFF38BDF8), Color(0xFF2563EB))),
                topLeft = Offset(w * 0.18f, h * 0.16f), size = Size(w * 0.64f, h * 0.22f),
                cornerRadius = CornerRadius(5.dp.toPx())
            )
            drawRoundRect(Color(0xFFFFF8E1), Offset(w * 0.24f, h * 0.21f), Size(w * 0.52f, h * 0.08f), CornerRadius(3.dp.toPx()))
        }
        // Gold sparkle on top corner
        drawFourPointStar(
            Offset(w * 0.82f, h * 0.14f),
            4.5.dp.toPx() * (0.7f + 0.3f * sin(phase * 1.8f)),
            Color(0xFFFFD54F),
            alpha = 0.9f
        )
    }
}

@Composable
private fun Icon3DAiRobot(phase: Float, reducedMotion: Boolean) {
    val blink = if (reducedMotion) 1f else {
        val m = (sin(phase * 1.3f) + 1f) * 0.5f
        if (m > 0.95f) 0.14f else 1f
    }
    val pulse = if (reducedMotion) 0.8f else 0.55f + 0.45f * ((sin(phase * 2.2f) + 1f) * 0.5f)
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        // Soft violet aura ring
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x66A855F7), Color.Transparent)),
            radius = w * 0.52f * (0.94f + 0.08f * pulse),
            center = Offset(w * 0.5f, h * 0.54f)
        )
        // Antenna & glowing crystal
        drawLine(Color(0xFF7C3AED), Offset(w * 0.5f, h * 0.12f), Offset(w * 0.5f, h * 0.26f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(Color(0x66EC4899), radius = 6.dp.toPx() * pulse, center = Offset(w * 0.5f, h * 0.11f))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFEC4899))),
            radius = 3.6.dp.toPx(),
            center = Offset(w * 0.5f, h * 0.11f)
        )
        // Head 3D pearl shell
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFEDE9FE), Color(0xFFC4B5FD))),
            topLeft = Offset(w * 0.16f, h * 0.26f), size = Size(w * 0.68f, h * 0.56f),
            cornerRadius = CornerRadius(14.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF7C3AED),
            topLeft = Offset(w * 0.16f, h * 0.26f), size = Size(w * 0.68f, h * 0.56f),
            cornerRadius = CornerRadius(14.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )
        // Side ear pods
        drawRoundRect(Color(0xFF8B5CF6), Offset(w * 0.08f, h * 0.44f), Size(w * 0.10f, h * 0.22f), CornerRadius(4.dp.toPx()))
        drawRoundRect(Color(0xFF8B5CF6), Offset(w * 0.82f, h * 0.44f), Size(w * 0.10f, h * 0.22f), CornerRadius(4.dp.toPx()))
        // Glossy dark visor
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF4C1D95))),
            topLeft = Offset(w * 0.25f, h * 0.37f), size = Size(w * 0.50f, h * 0.28f),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
        // Glowing cyan eyes
        val eyeH = 6.dp.toPx() * blink
        drawOval(Color(0xFF67E8F9), Offset(w * 0.33f, h * 0.51f - eyeH / 2f), Size(5.5.dp.toPx(), eyeH))
        drawOval(Color(0xFF67E8F9), Offset(w * 0.56f, h * 0.51f - eyeH / 2f), Size(5.5.dp.toPx(), eyeH))
        // Smile
        val smile = Path().apply {
            moveTo(w * 0.38f, h * 0.72f)
            quadraticTo(w * 0.50f, h * 0.79f, w * 0.62f, h * 0.72f)
        }
        drawPath(smile, Color(0xFF7C3AED), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun Icon3DMockChecklist(phase: Float, reducedMotion: Boolean) {
    val drawProg = if (reducedMotion) 1f else ((sin(phase) + 1f) * 0.5f).coerceIn(0.15f, 1f)
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        // Contact shadow
        drawOval(Color(0x33166534), Offset(w * 0.18f, h * 0.85f), Size(w * 0.64f, h * 0.11f))
        // Clipboard body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))),
            topLeft = Offset(w * 0.16f, h * 0.18f), size = Size(w * 0.68f, h * 0.70f),
            cornerRadius = CornerRadius(9.dp.toPx())
        )
        // Metallic clip
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B))),
            topLeft = Offset(w * 0.33f, h * 0.08f), size = Size(w * 0.34f, h * 0.18f),
            cornerRadius = CornerRadius(5.dp.toPx())
        )
        // White paper sheet inside
        drawRoundRect(Color(0xFFF0FDF4), Offset(w * 0.24f, h * 0.30f), Size(w * 0.52f, h * 0.49f), CornerRadius(5.dp.toPx()))
        // Animated checks
        val c1 = Path().apply {
            moveTo(w * 0.30f, h * 0.44f)
            lineTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.38f)
        }
        drawPath(c1, Color(0xFF16A34A), alpha = drawProg, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(Color(0xFF86EFAC), Offset(w * 0.52f, h * 0.44f), Offset(w * 0.69f, h * 0.44f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)

        val c2 = Path().apply {
            moveTo(w * 0.30f, h * 0.64f)
            lineTo(w * 0.36f, h * 0.70f)
            lineTo(w * 0.46f, h * 0.58f)
        }
        drawPath(c2, Color(0xFF16A34A), alpha = (drawProg * 1.15f).coerceIn(0f, 1f), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(Color(0xFF86EFAC), Offset(w * 0.52f, h * 0.64f), Offset(w * 0.69f, h * 0.64f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun Icon3DRisingAnalytics(phase: Float, reducedMotion: Boolean) {
    val b1 = if (reducedMotion) 0.35f else 0.25f + 0.14f * ((sin(phase) + 1f) * 0.5f)
    val b2 = if (reducedMotion) 0.54f else 0.42f + 0.16f * ((sin(phase + 0.9f) + 1f) * 0.5f)
    val b3 = if (reducedMotion) 0.72f else 0.58f + 0.18f * ((sin(phase + 1.8f) + 1f) * 0.5f)
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        val base = h * 0.84f
        drawOval(Color(0x289A3412), Offset(w * 0.10f, h * 0.82f), Size(w * 0.80f, h * 0.12f))
        // Bar 1
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFDBA74), Color(0xFFEA580C))),
            topLeft = Offset(w * 0.13f, base - h * b1), size = Size(w * 0.19f, h * b1),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Bar 2
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFB923C), Color(0xFFDC2626))),
            topLeft = Offset(w * 0.40f, base - h * b2), size = Size(w * 0.19f, h * b2),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Bar 3
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFEA580C))),
            topLeft = Offset(w * 0.67f, base - h * b3), size = Size(w * 0.19f, h * b3),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Trend arrow
        val trend = Path().apply {
            moveTo(w * 0.12f, h * 0.46f)
            quadraticTo(w * 0.46f, h * 0.30f, w * 0.82f, h * 0.12f)
        }
        drawPath(trend, Color(0xFF9A3412), style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
        drawFourPointStar(Offset(w * 0.84f, h * 0.12f), 5.dp.toPx(), Color(0xFFFACC15), 0.95f)
    }
}

@Composable
private fun Icon3DFlipCalendar(phase: Float, reducedMotion: Boolean) {
    val flipScale = if (reducedMotion) 1f else {
        val v = sin(phase * 0.9f)
        if (v > 0.72f) 1f - (v - 0.72f) * 1.4f else 1f
    }
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        drawOval(Color(0x28312E81), Offset(w * 0.14f, h * 0.84f), Size(w * 0.72f, h * 0.11f))
        // Body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE0E7FF))),
            topLeft = Offset(w * 0.12f, h * 0.20f), size = Size(w * 0.76f, h * 0.66f),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF3730A3),
            topLeft = Offset(w * 0.12f, h * 0.20f), size = Size(w * 0.76f, h * 0.66f),
            cornerRadius = CornerRadius(8.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Flip header band
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF4F46E5), Color(0xFF2563EB))),
            topLeft = Offset(w * 0.12f, h * 0.20f), size = Size(w * 0.76f, h * 0.22f * flipScale),
            cornerRadius = CornerRadius(7.dp.toPx())
        )
        // Spiral rings
        drawRoundRect(Color(0xFFFACC15), Offset(w * 0.28f, h * 0.11f), Size(5.dp.toPx(), 10.dp.toPx()), CornerRadius(3.dp.toPx()))
        drawRoundRect(Color(0xFFFACC15), Offset(w * 0.60f, h * 0.11f), Size(5.dp.toPx(), 10.dp.toPx()), CornerRadius(3.dp.toPx()))
        // Date blocks
        val cols = listOf(0.24f, 0.43f, 0.62f)
        cols.forEachIndexed { i, fx ->
            drawRoundRect(
                color = if (i == 1) Color(0xFFEF4444) else Color(0xFF6366F1),
                topLeft = Offset(w * fx, h * 0.50f), size = Size(6.dp.toPx(), 5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF93C5FD),
                topLeft = Offset(w * fx, h * 0.66f), size = Size(6.dp.toPx(), 5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
    }
}

@Composable
private fun Icon3DMegaphone(phase: Float, reducedMotion: Boolean) {
    val wave = if (reducedMotion) 0.5f else (phase / (2f * PI.toFloat()))
    val tilt = if (reducedMotion) 0f else sin(phase * 1.4f) * 5f
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        rotate(tilt, Offset(w * 0.30f, h * 0.52f)) {
            // Handle
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF9F1239), Color(0xFFBE123C))),
                topLeft = Offset(w * 0.24f, h * 0.56f), size = Size(w * 0.13f, h * 0.28f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            // Horn body
            val horn = Path().apply {
                moveTo(w * 0.12f, h * 0.42f)
                lineTo(w * 0.28f, h * 0.36f)
                lineTo(w * 0.66f, h * 0.16f)
                lineTo(w * 0.66f, h * 0.72f)
                lineTo(w * 0.28f, h * 0.56f)
                lineTo(w * 0.12f, h * 0.52f)
                close()
            }
            drawPath(
                path = horn,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF6B81), Color(0xFFEF4444), Color(0xFF9F1239)),
                    start = Offset(w * 0.16f, h * 0.18f),
                    end = Offset(w * 0.66f, h * 0.72f)
                )
            )
            // Bright horn rim
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE4E6), Color(0xFFFDA4AF))),
                topLeft = Offset(w * 0.59f, h * 0.16f), size = Size(w * 0.13f, h * 0.56f)
            )
        }
        // Radiating sound waves
        for (i in 0..1) {
            val p = ((wave + i * 0.5f) % 1f)
            val rad = 6.dp.toPx() + p * 12.dp.toPx()
            drawArc(
                color = Color(0xFFE11D48).copy(alpha = (1f - p) * 0.85f),
                startAngle = -38f,
                sweepAngle = 76f,
                useCenter = false,
                topLeft = Offset(w * 0.68f - rad * 0.2f, h * 0.44f - rad),
                size = Size(rad * 1.1f, rad * 2f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun Icon3DStudyGroups(phase: Float, reducedMotion: Boolean) {
    val bobL = if (reducedMotion) 0f else sin(phase) * 2.5f
    val bobC = if (reducedMotion) 0f else sin(phase + 1.1f) * 3.5f
    val bobR = if (reducedMotion) 0f else sin(phase + 2.2f) * 2.5f
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        // Soft aura behind center leader
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x5538BDF8), Color.Transparent)),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.48f)
        )
        // Left student
        drawCircle(Brush.radialGradient(listOf(Color(0xFF93C5FD), Color(0xFF2563EB))), radius = 5.5.dp.toPx(), center = Offset(w * 0.22f, h * 0.36f + bobL))
        drawArc(Color(0xFF2563EB), 180f, 180f, true, Offset(w * 0.05f, h * 0.49f + bobL), Size(w * 0.34f, h * 0.48f))
        // Right student
        drawCircle(Brush.radialGradient(listOf(Color(0xFF93C5FD), Color(0xFF2563EB))), radius = 5.5.dp.toPx(), center = Offset(w * 0.78f, h * 0.36f + bobR))
        drawArc(Color(0xFF2563EB), 180f, 180f, true, Offset(w * 0.61f, h * 0.49f + bobR), Size(w * 0.34f, h * 0.48f))
        // Center leader
        drawCircle(Brush.radialGradient(listOf(Color(0xFFE0F2FE), Color(0xFF1D4ED8))), radius = 7.dp.toPx(), center = Offset(w * 0.50f, h * 0.28f + bobC))
        drawArc(
            brush = Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF0F2B7A))),
            startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(w * 0.28f, h * 0.44f + bobC), size = Size(w * 0.44f, h * 0.64f)
        )
    }
}

@Composable
private fun Icon3DAchievementMedal(phase: Float, reducedMotion: Boolean) {
    val sway = if (reducedMotion) 0f else sin(phase) * 5f
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
        // Golden-rose rotating aura halo with orbiting tiny sparkle stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(if (reducedMotion) 0f else phase * 57f) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xEEFFE57F), Color(0x66D97706), Color(0xEEFF99C8), Color(0xFFFFFBEB), Color(0xEEFFE57F))
                    ),
                    radius = size.minDimension * 0.50f
                )
            }
            if (!reducedMotion) {
                val starAngle = phase * 1.4f
                val r = size.minDimension * 0.45f
                drawFourPointStar(
                    center = Offset(center.x + cos(starAngle) * r, center.y + sin(starAngle) * r),
                    radius = 3.6.dp.toPx(),
                    color = Color.White,
                    alpha = 0.92f
                )
                drawGlossyHeart(
                    center = Offset(center.x - cos(starAngle) * r, center.y - sin(starAngle) * r),
                    radius = 3.1.dp.toPx(),
                    color = Color(0xFFFF6EB4),
                    alpha = 0.88f
                )
            }
        }
        Image(
            painter = painterResource(id = R.drawable.img_dash_trophy_3d),
            contentDescription = "Achievements trophy",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .border(1.8.dp, Color(0xFFFFE066), CircleShape)
                .graphicsLayer { rotationZ = sway }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. Continue Learning Banner (Studio 3D Glowing Emerald Sprout BG)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ContinueLearningBanner(
    chapterTitle: String,
    subjectName: String,
    progressPercent: Int,
    hasProgressToResume: Boolean,
    onResumeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    var entered by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { entered = true }

    val animProgress by animateFloatAsState(
        targetValue = if (entered) (progressPercent / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "continue_bar_prog"
    )
    val inf = rememberInfiniteTransition(label = "continue_inf")
    val drift by inf.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "continue_drift"
    )
    val btnGlow by inf.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "continue_btn_glow"
    )

    val shape = RoundedCornerShape(22.dp)

    LuxuryShimmerBorderBox(
        shape = shape,
        borderWidth = 1.8.dp,
        reducedMotion = reducedMotion,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .shadow(14.dp, shape, ambientColor = Color(0xFF0A2463), spotColor = Color(0xFF0A2463))
            .premiumTouchTilt(interactionSource, maxTiltDegrees = 3.5f, pressedScale = 0.98f)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onResumeClick)
            .testTag("home_continue_learning_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
        ) {
            // Studio-rendered 3D glowing emerald sprout + gold fairy dust on royal blue
            Image(
                painter = painterResource(id = R.drawable.img_dash_continue_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        if (!reducedMotion) {
                            scaleX = 1.07f
                            scaleY = 1.07f
                            translationX = drift * 10f
                        }
                    }
            )

            // Gradient scrim on the right 2/3 so white text & gold button pop razor-sharp
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0x1105143B), Color(0x88071D52), Color(0xCC061844))
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Leave clear breathing room over the gorgeous 3D glowing sprout!
                Spacer(modifier = Modifier.weight(0.36f))

                Column(
                    modifier = Modifier.weight(0.64f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Continue Learning",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFE484),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = subjectName.ifBlank { "Study Library" },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = chapterTitle.ifBlank { "Open your syllabus to begin" },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color(0xFFDCEBFF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        // Shimmering gold progress track with glowing leading spark bead
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animProgress.coerceAtLeast(0.03f))
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFF59E0B), Color(0xFFFFE89A), Color(0xFFFF9BD2))
                                        )
                                    )
                                    .specularSheenSweep(enabled = !reducedMotion, durationMillis = 2200, peakAlpha = 0.55f)
                            )
                        }
                        Text(
                            text = "${(animProgress * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFE484)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Transparent,
                            shadowElevation = (6f * btnGlow).dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFFFEE9C), Color(0xFFF7C331), Color(0xFFD99800)))
                                )
                                .specularSheenSweep(enabled = !reducedMotion, durationMillis = 2800, peakAlpha = 0.45f)
                                .clickable(onClick = onResumeClick)
                                .testTag("home_resume_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (hasProgressToResume) "Resume" else "Start",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF061947)
                                )
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFF061947),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. Dual Bottom Cards: Latest Notices & Multi-Segment 3D Performance Donut
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LatestNoticesAndPerformanceRow(
    notices: List<CollegeNoticeEntity>,
    performance: DashboardPerformanceStats,
    formatRelativeTime: (Long) -> String,
    onViewAllNotices: () -> Unit,
    onOpenPerformance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val inf = rememberInfiniteTransition(label = "dual_inf")
    val ribbonAlpha by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "new_ribbon_alpha"
    )
    val bellAngle by inf.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "notice_bell_swing"
    )

    val hasRecentNotice = notices.any { (System.currentTimeMillis() - it.publishedAt) < 7L * 86_400_000L }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ── Latest Notices Card ──
        val cardShape = RoundedCornerShape(22.dp)
        Surface(
            shape = cardShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.2.dp, Color(0x280E348A)),
            modifier = Modifier
                .weight(1.12f)
                .defaultMinSize(minHeight = 166.dp)
                .testTag("home_latest_notices_card")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (hasRecentNotice) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-18).dp, y = 10.dp)
                            .graphicsLayer {
                                rotationZ = -42f
                                alpha = if (reducedMotion) 1f else ribbonAlpha
                            }
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFFB7185), Color(0xFFDC2626)))
                            )
                            .padding(horizontal = 24.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NEW",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(start = if (hasRecentNotice) 12.dp else 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier
                                    .size(16.dp)
                                    .graphicsLayer {
                                        if (!reducedMotion && notices.isNotEmpty()) rotationZ = bellAngle
                                    }
                            )
                            Text(
                                text = "Latest Notices",
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onViewAllNotices)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("home_view_all_notices")
                        ) {
                            Text(
                                text = "All →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (notices.isEmpty()) {
                        Text(
                            text = "No notices published for your institution yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    } else {
                        notices.take(3).forEachIndexed { idx, notice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onViewAllNotices)
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(7.dp)
                                        .background(
                                            if (notice.isPinned) Color(0xFFEF4444) else if (idx == 1) Color(0xFFF59E0B) else Color(0xFF2563EB),
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = notice.title,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatRelativeTime(notice.publishedAt),
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Your Performance Multi-Segment 3D Donut Card ──
        Surface(
            shape = cardShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.2.dp, Color(0x280E348A)),
            modifier = Modifier
                .weight(0.88f)
                .defaultMinSize(minHeight = 166.dp)
                .clip(cardShape)
                .clickable(onClick = onOpenPerformance)
                .testTag("home_performance_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Performance",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (!performance.hasAttempts) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(66.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color(0x220E348A),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text("—", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = "Take a mock test to track accuracy",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    var sweepGo by remember { mutableStateOf(reducedMotion) }
                    LaunchedEffect(Unit) { sweepGo = true }
                    val sweepFactor by animateFloatAsState(
                        targetValue = if (sweepGo) 1f else 0f,
                        animationSpec = tween(durationMillis = 980, easing = FastOutSlowInEasing),
                        label = "donut_sweep"
                    )
                    val animPct by animateIntAsState(
                        targetValue = if (sweepGo) performance.scorePercent else 0,
                        animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing),
                        label = "donut_num"
                    )

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 9.5.dp.toPx()
                            val inset = strokeW / 2f + 2.dp.toPx()
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            val tl = Offset(inset, inset)

                            drawArc(
                                color = Color(0x180E348A),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = tl,
                                size = arcSize,
                                style = Stroke(width = strokeW)
                            )

                            val cSweep = (performance.correctPercent / 100f) * 360f * sweepFactor
                            val wSweep = (performance.wrongPercent / 100f) * 360f * sweepFactor
                            val sSweep = (performance.skippedPercent / 100f) * 360f * sweepFactor

                            if (cSweep > 0.5f) {
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFF1D4ED8))),
                                    startAngle = -90f,
                                    sweepAngle = cSweep,
                                    useCenter = false,
                                    topLeft = tl,
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                            if (wSweep > 0.5f) {
                                drawArc(
                                    color = Color(0xFFF97316),
                                    startAngle = -90f + cSweep,
                                    sweepAngle = wSweep,
                                    useCenter = false,
                                    topLeft = tl,
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                            }
                            if (sSweep > 0.5f) {
                                drawArc(
                                    color = Color(0xFF16A34A),
                                    startAngle = -90f + cSweep + wSweep,
                                    sweepAngle = sSweep,
                                    useCenter = false,
                                    topLeft = tl,
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                            }
                        }
                        Text(
                            text = "$animPct%",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PerfMiniLegend(Color(0xFF2563EB), "${performance.correctPercent}%")
                        PerfMiniLegend(Color(0xFFF97316), "${performance.wrongPercent}%")
                        PerfMiniLegend(Color(0xFF16A34A), "${performance.skippedPercent}%")
                    }
                }
            }
        }
    }
}

@Composable
private fun PerfMiniLegend(color: Color, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(modifier = Modifier.size(7.dp).background(color, CircleShape))
        Text(value, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. Shimmer Skeleton Placeholder (shown only when genuinely loading & empty)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun DashboardSkeletonPlaceholder(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "dash_skel")
    val alpha by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dash_skel_alpha"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFFCBD5E1).copy(alpha = alpha)))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                Box(Modifier.weight(1f).height(76.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFCBD5E1).copy(alpha = alpha)))
            }
        }
        Box(Modifier.fillMaxWidth().height(114.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFCBD5E1).copy(alpha = alpha)))
    }
}
