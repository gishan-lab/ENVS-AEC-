package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.CollegeNoticeEntity
import com.example.data.local.CourseEntity
import com.example.data.local.SemesterEntity
import com.example.data.local.UserEntity
import com.example.util.BrandConstants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NavyDeep = Color(0xFF061947)
private val NavyMid = Color(0xFF0E348A)
private val NavyBright = Color(0xFF1749B8)
private val GoldBright = Color(0xFFF7C331)
private val GoldRich = Color(0xFFD99800)

data class HomeRecentActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val isTestAttempt: Boolean,
    val chapterId: String? = null
)

private data class HeroSlide(
    val headlineTop: String,
    val headlineGold: String,
    val subtitle: String,
    val ctaLabel: String,
    val rightNoteTop: String,
    val rightNoteBottom: String
)

private val HERO_SLIDES = listOf(
    HeroSlide(
        headlineTop = "Dream Big...",
        headlineGold = "Study Smart...",
        subtitle = "With ${BrandConstants.PLATFORM_TITLE}",
        ctaLabel = "Start Learning",
        rightNoteTop = "Your Success",
        rightNoteBottom = "Our Mission"
    ),
    HeroSlide(
        headlineTop = "Practice Daily...",
        headlineGold = "Ace Every Exam...",
        subtitle = "Timed Mock Tests & Instant Ranks",
        ctaLabel = "Take Mock Test",
        rightNoteTop = "Verified",
        rightNoteBottom = "Assessments"
    ),
    HeroSlide(
        headlineTop = "Track Streaks...",
        headlineGold = "Earn Certificates...",
        subtitle = "Official Completion Credentials",
        ctaLabel = "View Certificates",
        rightNoteTop = "Rank & Merit",
        rightNoteBottom = "Recognition"
    ),
    HeroSlide(
        headlineTop = "College Updates...",
        headlineGold = "Stay Ahead...",
        subtitle = "Published Academic Notices",
        ctaLabel = "Notice Board",
        rightNoteTop = "Learn • Practice",
        rightNoteBottom = "Achieve"
    )
)

fun Modifier.premiumTouchTilt(
    interactionSource: MutableInteractionSource,
    maxTiltDegrees: Float = 7f,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    var targetTiltX by remember { mutableFloatStateOf(0f) }
    var targetTiltY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(interactionSource, cardSize) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    val w = cardSize.width.coerceAtLeast(1).toFloat()
                    val h = cardSize.height.coerceAtLeast(1).toFloat()
                    val dx = ((interaction.pressPosition.x / w) - 0.5f) * 2f
                    val dy = ((interaction.pressPosition.y / h) - 0.5f) * 2f
                    targetTiltX = (-dy * maxTiltDegrees).coerceIn(-maxTiltDegrees, maxTiltDegrees)
                    targetTiltY = (dx * maxTiltDegrees).coerceIn(-maxTiltDegrees, maxTiltDegrees)
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    targetTiltX = 0f
                    targetTiltY = 0f
                }
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "tilt_scale"
    )
    val rotX by animateFloatAsState(
        targetValue = if (isPressed) targetTiltX else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "tilt_rot_x"
    )
    val rotY by animateFloatAsState(
        targetValue = if (isPressed) targetTiltY else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "tilt_rot_y"
    )
    val density = LocalDensity.current.density

    this
        .onSizeChanged { cardSize = it }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = rotX
            rotationY = rotY
            cameraDistance = 14f * density
        }
}

fun Modifier.diagonalLightSweep(
    durationMillis: Int = 4200,
    peakAlpha: Float = 0.16f,
    tint: Color = Color.White
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "light_sweep_transition")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "light_sweep_progress"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w > 0f && h > 0f) {
            val startX = w * progress - w * 0.25f
            val endX = startX + w * 0.45f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, tint.copy(alpha = peakAlpha), Color.Transparent),
                    start = Offset(startX, 0f),
                    end = Offset(endX, h)
                )
            )
        }
    }
}

fun Modifier.staggeredEntrance(
    index: Int,
    stepDelayMillis: Int = 45
): Modifier = composed {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }
    val delay = (index * stepDelayMillis).coerceAtMost(260)
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 360, delayMillis = delay, easing = FastOutSlowInEasing),
        label = "entrance_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 18f,
        animationSpec = tween(durationMillis = 380, delayMillis = delay, easing = FastOutSlowInEasing),
        label = "entrance_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.96f,
        animationSpec = tween(durationMillis = 360, delayMillis = delay, easing = FastOutSlowInEasing),
        label = "entrance_scale"
    )
    this.graphicsLayer {
        this.alpha = alpha
        this.translationY = offsetY
        this.scaleX = scale
        this.scaleY = scale
    }
}

@Composable
fun HomeMockupTopHeader(
    user: UserEntity,
    branding: BrandingSettingsEntity,
    course: CourseEntity?,
    semester: SemesterEntity?,
    unreadCount: Int,
    welcomePrefix: String,
    hasAchievementCrown: Boolean,
    institutionLabel: String = "",
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSemesterClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        // 1. Royal Navy + Campus Split Banner with Diagonal Gold-Trimmed Curve
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(NavyDeep, NavyMid, Color(0xFF0A2A7A))
                    )
                )
        ) {
            // Right-side Campus Photo
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.56f)
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd)
            ) {
                CollegeBannerImage(
                    bannerPath = branding.bannerImagePath,
                    modifier = Modifier.fillMaxSize()
                )
                // Diagonal blend fade from navy on left to campus photo on right
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyMid,
                                    Color(0xBB0E348A),
                                    Color(0x220E348A),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // Curved white/gold wave along bottom edge of hero
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
            val waveSurfaceColor = if (isDark) MaterialTheme.colorScheme.background else Color(0xFFF3F7FF)
            RomanticHangingHeartsOverlay(
                modifier = Modifier
                    .width(96.dp)
                    .height(66.dp)
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp)
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .align(Alignment.BottomCenter)
            ) {
                val w = size.width
                val h = size.height
                val goldPath = Path().apply {
                    moveTo(0f, h * 0.14f)
                    cubicTo(w * 0.25f, -h * 0.08f, w * 0.56f, h * 0.92f, w, h * 0.30f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(goldPath, color = GoldBright)

                val bgPath = Path().apply {
                    moveTo(0f, h * 0.24f)
                    cubicTo(w * 0.25f, h * 0.02f, w * 0.56f, h * 1.00f, w, h * 0.42f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(bgPath, color = waveSurfaceColor)
            }

            // Top Row: College Crest Logo + Brand Title + Notifications & Settings Icons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 58.dp,
                        showGoldRing = true,
                        modifier = Modifier.testTag("home_header_logo")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = institutionLabel.ifBlank { BrandConstants.ALL_COLLEGE_TITLE },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = BrandConstants.PLATFORM_TITLE,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldBright,
                            maxLines = 1
                        )
                        Text(
                            text = BrandConstants.MOTTO,
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFFE6F0FF),
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(
                                    containerColor = Color(0xFFE53935),
                                    contentColor = Color.White
                                ) {
                                    Text(unreadCount.coerceAtMost(99).toString())
                                }
                            }
                        }
                    ) {
                        Surface(
                            color = Color(0xCC0A2875),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = onNotificationsClick,
                                modifier = Modifier.testTag("notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Surface(
                        color = Color(0xCC0A2875),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f)),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Profile and Settings",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 2, 3, 4: Student Avatar + Welcome + Name + Student ID + Semester Card
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 128.dp, start = 14.dp, end = 14.dp)
        ) {
            val isCompactNarrow = maxWidth < 360.dp
            val displayStudentId = user.studentId.ifBlank { user.id.uppercase() }
            val semesterTitle = semester?.title ?: "Select Semester"
            val baseCourseLabel = course?.let { "${it.code} (${it.name})" } ?: "Enrolled Course"
            val subjectTag = listOfNotNull(
                user.subjectName.takeIf { it.isNotBlank() },
                user.subjectCode.takeIf { it.isNotBlank() }?.let { "($it)" }
            ).joinToString(" ")
            val courseLabel = if (subjectTag.isNotBlank()) "$baseCourseLabel • $subjectTag" else baseCourseLabel

            if (isCompactNarrow) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudentWelcomeIdentityRow(
                        user = user,
                        welcomePrefix = welcomePrefix,
                        displayStudentId = displayStudentId,
                        hasAchievementCrown = hasAchievementCrown
                    )
                    SemesterPillCard(
                        semesterTitle = semesterTitle,
                        courseSubtitle = courseLabel,
                        onClick = onSemesterClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1.22f)) {
                        StudentWelcomeIdentityRow(
                            user = user,
                            welcomePrefix = welcomePrefix,
                            displayStudentId = displayStudentId,
                            hasAchievementCrown = hasAchievementCrown
                        )
                    }
                    SemesterPillCard(
                        semesterTitle = semesterTitle,
                        courseSubtitle = courseLabel,
                        onClick = onSemesterClick,
                        modifier = Modifier.weight(0.92f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentWelcomeIdentityRow(
    user: UserEntity,
    welcomePrefix: String,
    displayStudentId: String,
    hasAchievementCrown: Boolean
) {
    val crownPulse = rememberInfiniteTransition(label = "crown_pulse")
    val crownScale by crownPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crown_scale"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.staggeredEntrance(index = 0)
    ) {
        Box(contentAlignment = Alignment.TopStart) {
            UserAvatarBadge(
                avatarPath = user.avatarPath,
                fallbackText = user.fullName,
                size = 64.dp,
                modifier = Modifier.shadow(6.dp, CircleShape)
            )
            if (hasAchievementCrown) {
                Surface(
                    color = GoldBright,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier
                        .size(22.dp)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .graphicsLayer {
                            scaleX = crownScale
                            scaleY = crownScale
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Achiever badge",
                            tint = NavyDeep,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
        val welcomeColor = if (isDark) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f) else Color(0xFF284273)
        val studentNameColor = if (isDark) MaterialTheme.colorScheme.onBackground else NavyDeep

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = welcomePrefix,
                style = MaterialTheme.typography.labelMedium,
                color = welcomeColor
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = studentNameColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("home_student_name")
                )
                if (user.isPhoneVerified) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified student",
                        tint = Color(0xFF1D74F5),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Surface(
                color = NavyDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Student ID: $displayStudentId",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_student_id")
                    )
                }
            }
        }
    }
}

@Composable
private fun SemesterPillCard(
    semesterTitle: String,
    courseSubtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.4.dp, GoldBright),
        shadowElevation = 5.dp,
        color = Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .staggeredEntrance(index = 1)
            .premiumTouchTilt(interactionSource = interactionSource, maxTiltDegrees = 5f, pressedScale = 0.97f)
            .testTag("home_semester_card")
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(NavyMid, NavyDeep)
                    )
                )
                .diagonalLightSweep(durationMillis = 5200, peakAlpha = 0.12f, tint = GoldBright)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = GoldBright.copy(alpha = 0.22f),
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = semesterTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = courseSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = Color(0xFFD6E4FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open enrolled semester courses",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun DreamBigHeroBanner(
    hasProgressToResume: Boolean,
    onStartLearning: () -> Unit,
    onOpenMockTests: () -> Unit,
    onOpenCertificates: () -> Unit,
    onOpenNotices: () -> Unit
) {
    var slideIndex by remember { mutableIntStateOf(0) }
    val slide = HERO_SLIDES[slideIndex]
    val heroTransition = rememberInfiniteTransition(label = "hero_banner_motion")
    val bookFloatY by heroTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_book_float"
    )
    val haloScale by heroTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_halo_scale"
    )
    val pinkBorderPulse by heroTransition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_pink_border_pulse"
    )
    val ctaInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    NeonPink.copy(alpha = pinkBorderPulse),
                    GoldBright.copy(alpha = 0.92f),
                    NeonPurple.copy(alpha = pinkBorderPulse)
                )
            )
        ),
        shadowElevation = 8.dp,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .staggeredEntrance(index = 1)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0A1D56),
                            Color(0xFF28196E),
                            Color(0xFF5A166C),
                            Color(0xFF0B2568)
                        )
                    )
                )
                .diagonalLightSweep(durationMillis = 4600, peakAlpha = 0.14f, tint = NeonPinkSoft)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedContent(
                        targetState = slide,
                        label = "hero_slide_text",
                        modifier = Modifier.weight(1.25f)
                    ) { current ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = current.headlineTop,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = current.headlineGold,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = current.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = Color(0xFFEAE2FF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                onClick = {
                                    when (slideIndex) {
                                        0 -> onStartLearning()
                                        1 -> onOpenMockTests()
                                        2 -> onOpenCertificates()
                                        else -> onOpenNotices()
                                    }
                                },
                                interactionSource = ctaInteraction,
                                shape = RoundedCornerShape(22.dp),
                                color = GoldBright,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .graphicsLayer {
                                        val ctaPulse = 1f + (haloScale - 1f) * 0.25f
                                        scaleX = ctaPulse
                                        scaleY = ctaPulse
                                    }
                                    .premiumTouchTilt(interactionSource = ctaInteraction, maxTiltDegrees = 4f, pressedScale = 0.96f)
                                    .testTag("home_hero_cta_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (slideIndex == 0 && hasProgressToResume) "Continue Study" else current.ctaLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NavyDeep
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = NavyDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Romantic Glowing Couple Heart + Floating Book Illustration + Mission Tag
                    Column(
                        modifier = Modifier.weight(0.95f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(92.dp)
                                .graphicsLayer {
                                    translationY = bookFloatY * 0.65f
                                }
                        ) {
                            RomanticCoupleHeartIllustration(
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = "${slide.rightNoteTop}\n${slide.rightNoteBottom}",
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 13.sp
                        )
                    }
                }

                // Interactive Pager Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HERO_SLIDES.indices.forEach { idx ->
                        val active = idx == slideIndex
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 18.dp else 7.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "hero_dot_width"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(7.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(if (active) GoldBright else Color.White.copy(alpha = 0.45f))
                                .clickable { slideIndex = idx }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VibrantQuickActionRow(
    onOpenCourses: () -> Unit,
    onOpenAiStudy: () -> Unit,
    onOpenMockTest: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCertificates: () -> Unit
) {
    val actions = listOf(
        Triple("My Courses", "Study & Learn", Icons.AutoMirrored.Filled.MenuBook) to (Color(0xFF1D8CF8) to Color(0xFF0A4EC2)),
        Triple("Study Notes", "Ask Anything", Icons.Default.Psychology) to (Color(0xFFC03BFF) to Color(0xFF6B16C9)),
        Triple("Mock Test", "Test Knowledge", Icons.Default.FactCheck) to (Color(0xFF18BA5E) to Color(0xFF07793D)),
        Triple("My History", "View Activity", Icons.Default.History) to (Color(0xFFFFB71B) to Color(0xFFDE5B0A)),
        Triple("Certificates", "Get Certificate", Icons.Default.EmojiEvents) to (Color(0xFF0BB6C6) to Color(0xFF076D8E))
    )
    val tags = listOf(
        "home_tile_courses",
        "home_tile_ai_study",
        "home_tile_mock_test",
        "home_tile_history",
        "home_tile_certificates"
    )
    val callbacks = listOf(
        onOpenCourses,
        onOpenAiStudy,
        onOpenMockTest,
        onOpenHistory,
        onOpenCertificates
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        val density = LocalDensity.current
        val useSingleRow = maxWidth >= 360.dp && density.fontScale <= 1.2f
        if (useSingleRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                actions.forEachIndexed { idx, (meta, gradientPair) ->
                    VibrantShortcutTile(
                        tileIndex = idx,
                        title = meta.first,
                        subtitle = meta.second,
                        icon = meta.third,
                        gradientColors = listOf(gradientPair.first, gradientPair.second),
                        compactMode = true,
                        onClick = callbacks[idx],
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tags[idx])
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (0..2).forEach { idx ->
                        val (meta, gradientPair) = actions[idx]
                        VibrantShortcutTile(
                            tileIndex = idx,
                            title = meta.first,
                            subtitle = meta.second,
                            icon = meta.third,
                            gradientColors = listOf(gradientPair.first, gradientPair.second),
                            compactMode = false,
                            onClick = callbacks[idx],
                            modifier = Modifier
                                .weight(1f)
                                .testTag(tags[idx])
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (3..4).forEach { idx ->
                        val (meta, gradientPair) = actions[idx]
                        VibrantShortcutTile(
                            tileIndex = idx,
                            title = meta.first,
                            subtitle = meta.second,
                            icon = meta.third,
                            gradientColors = listOf(gradientPair.first, gradientPair.second),
                            compactMode = false,
                            onClick = callbacks[idx],
                            modifier = Modifier
                                .weight(1f)
                                .testTag(tags[idx])
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VibrantShortcutTile(
    tileIndex: Int,
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    compactMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tileMotion = rememberInfiniteTransition(label = "tile_motion_$tileIndex")
    val iconFloatY by tileMotion.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200 + tileIndex * 220, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_float_$tileIndex"
    )
    val goldBorderAlpha by tileMotion.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_gold_border_$tileIndex"
    )
    val iconWaveAngle by tileMotion.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400 + tileIndex * 180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_wave_$tileIndex"
    )
    val trophyGlowScale by tileMotion.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_trophy_scale"
    )

    val isCourses = tileIndex == 0
    val isCert = tileIndex == 4
    val neonGlowColor = when (tileIndex) {
        0 -> NeonBlue
        1 -> NeonPink
        2 -> NeonGreen
        3 -> NeonOrange
        else -> NeonTeal
    }
    val secondaryBorderColor = when (tileIndex) {
        0 -> GoldBright
        1 -> NeonPurple
        2 -> Color(0xFF86EFAC)
        3 -> NeonPink
        else -> NeonGold
    }
    val borderStroke = BorderStroke(
        width = if (isCourses || isCert) 1.8.dp else 1.4.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                neonGlowColor.copy(alpha = goldBorderAlpha),
                secondaryBorderColor.copy(alpha = 0.72f + 0.25f * goldBorderAlpha)
            )
        )
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        border = borderStroke,
        shadowElevation = if (isCourses) 9.dp else 6.dp,
        color = Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .staggeredEntrance(index = tileIndex + 1, stepDelayMillis = 45)
            .premiumTouchTilt(
                interactionSource = interactionSource,
                maxTiltDegrees = if (isCourses) 9f else 7f,
                pressedScale = 0.955f
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = gradientColors))
                .then(
                    if (isCourses) {
                        Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        GoldBright.copy(alpha = 0.14f * goldBorderAlpha),
                                        Color.Transparent
                                    )
                                )
                            )
                            .diagonalLightSweep(durationMillis = 3600, peakAlpha = 0.20f, tint = GoldBright)
                    } else if (isCert) {
                        Modifier.diagonalLightSweep(durationMillis = 4200, peakAlpha = 0.18f, tint = GoldBright)
                    } else {
                        Modifier.diagonalLightSweep(durationMillis = 5200 + tileIndex * 280, peakAlpha = 0.12f, tint = secondaryBorderColor)
                    }
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compactMode) 4.dp else 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, secondaryBorderColor.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(if (compactMode) 38.dp else 44.dp)
                        .graphicsLayer {
                            when (tileIndex) {
                                0, 1 -> {
                                    translationY = iconFloatY * 0.8f
                                }
                                2 -> rotationZ = iconWaveAngle * 0.25f
                                3 -> translationY = iconFloatY * 0.6f
                                4 -> {
                                    translationY = iconFloatY * 0.7f
                                    scaleX = trophyGlowScale
                                    scaleY = trophyGlowScale
                                }
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(2.dp)) {
                        when (tileIndex) {
                            0 -> Animated3DBookCoursesGraphic(modifier = Modifier.fillMaxSize())
                            1 -> AnimatedBrainNotesGraphic(modifier = Modifier.fillMaxSize())
                            2 -> AnimatedMockTestGraphic(modifier = Modifier.fillMaxSize())
                            3 -> AnimatedClockHistoryGraphic(modifier = Modifier.fillMaxSize())
                            else -> AnimatedCertificateTrophyGraphic(modifier = Modifier.fillMaxSize())
                        }
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = if (compactMode) 10.5.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = if (compactMode) 8.sp else 9.5.sp,
                        color = Color(0xFFF2F6FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (isCourses) GoldBright else Color.White,
                        modifier = Modifier.size(if (compactMode) 10.dp else 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressAndStreakRow(
    completedChapters: Int,
    totalChapters: Int,
    completionPercent: Int,
    streakDays: Int,
    onSeeProgressDetails: () -> Unit,
    onOpenStreakDetails: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val sideBySide = maxWidth >= 360.dp && density.fontScale <= 1.2f
        if (sideBySide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LearningProgressCard(
                    completedChapters = completedChapters,
                    totalChapters = totalChapters,
                    completionPercent = completionPercent,
                    onSeeDetails = onSeeProgressDetails,
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxHeight()
                )
                StudyStreakCard(
                    streakDays = streakDays,
                    onClick = onOpenStreakDetails,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LearningProgressCard(
                    completedChapters = completedChapters,
                    totalChapters = totalChapters,
                    completionPercent = completionPercent,
                    onSeeDetails = onSeeProgressDetails,
                    modifier = Modifier.fillMaxWidth()
                )
                StudyStreakCard(
                    streakDays = streakDays,
                    onClick = onOpenStreakDetails,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun LearningProgressCard(
    completedChapters: Int,
    totalChapters: Int,
    completionPercent: Int,
    onSeeDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (completionPercent / 100f) * 360f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "progress_ring_sweep"
    )
    val animatedPercent by animateIntAsState(
        targetValue = completionPercent,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "progress_percent_counter"
    )
    val animatedCompletedCount by animateIntAsState(
        targetValue = completedChapters,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progress_done_counter"
    )
    val animatedTotalCount by animateIntAsState(
        targetValue = totalChapters,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progress_total_counter"
    )
    val ringGlowTransition = rememberInfiniteTransition(label = "progress_ring_glow")
    val ringGlowAlpha by ringGlowTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.58f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress_ring_aura"
    )
    val encouragementTitle = when {
        totalChapters == 0 -> "No Chapters Yet"
        completionPercent >= 100 -> "Course Mastered!"
        completedChapters > 0 -> "Keep Going!"
        else -> "Start Today!"
    }
    val encouragementSubtitle = when {
        totalChapters == 0 -> "Enroll to track progress"
        completionPercent >= 100 -> "Ready for mock exams"
        completedChapters > 0 -> "You're doing great!"
        else -> "Open your first chapter"
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.3f
    val headlineColor = if (isDark) MaterialTheme.colorScheme.onSurface else NavyDeep
    val seeDetailsBg = if (isDark) MaterialTheme.colorScheme.primaryContainer else Color(0xFFEAF2FF)
    val seeDetailsText = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else NavyMid
    val ringTrackColor = if (isDark) Color(0xFF243356) else Color(0xFFE6EDF8)
    val bannerBg = if (isDark) Color(0xFF103A29) else Color(0xFFE6F7EE)
    val bannerTitleColor = if (isDark) Color(0xFF9DF0C5) else Color(0xFF0B5D38)
    val bannerSubColor = if (isDark) Color(0xFF7AD9A8) else Color(0xFF287A54)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .staggeredEntrance(index = 4)
            .testTag("home_learning_progress_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = GoldRich,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Your Learning Progress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = headlineColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onSeeDetails,
                    color = seeDetailsBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("home_progress_see_details")
                ) {
                    Text(
                        text = "See Details →",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = seeDetailsText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Glowing Circular Progress Ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                        val strokeWidth = 9.dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    NeonPink.copy(alpha = ringGlowAlpha * 0.30f),
                                    NeonPurple.copy(alpha = ringGlowAlpha * 0.14f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.58f
                        )
                        drawArc(
                            color = ringTrackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        if (animatedSweep > 0f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color(0xFF0E8A4B), Color(0xFF28C76F), NeonTeal, Color(0xFF0E8A4B))
                                ),
                                startAngle = -90f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        text = "$animatedPercent%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = headlineColor
                    )
                }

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
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF15A456), modifier = Modifier.size(14.dp))
                            Text("Completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = animatedCompletedCount.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = headlineColor
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color(0xFF1A6AF0), modifier = Modifier.size(14.dp))
                            Text("Total Chapters", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = animatedTotalCount.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = headlineColor
                        )
                    }

                    Surface(
                        color = bannerBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Eco, contentDescription = null, tint = Color(0xFF0E8A4B), modifier = Modifier.size(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = encouragementTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = bannerTitleColor,
                                    maxLines = 1
                                )
                                Text(
                                    text = encouragementSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = bannerSubColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF0E8A4B), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyStreakCard(
    streakDays: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val streakInteraction = remember { MutableInteractionSource() }
    val flameMotion = rememberInfiniteTransition(label = "streak_flame_motion")
    val flameScale by flameMotion.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "streak_flame_scale"
    )
    Surface(
        onClick = onClick,
        interactionSource = streakInteraction,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, GoldBright.copy(alpha = 0.75f)),
        shadowElevation = 4.dp,
        color = Color.Transparent,
        modifier = modifier
            .staggeredEntrance(index = 5)
            .premiumTouchTilt(interactionSource = streakInteraction, maxTiltDegrees = 6f, pressedScale = 0.965f)
            .testTag("home_streak_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF081F5C), Color(0xFF242478), Color(0xFF3E1C7A))
                    )
                )
                .diagonalLightSweep(durationMillis = 5200, peakAlpha = 0.13f, tint = GoldBright)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color(0x33FF9800),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = flameScale
                                scaleY = flameScale
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "Study Streak",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = streakDays.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = if (streakDays == 1) "Day" else "Days",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldBright,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Surface(
                        color = Color(0x28FFFFFF),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Text(
                    text = if (streakDays > 0) "Continue your streak!" else "Start your streak today!",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE4EDFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RecentActivityAndNoticeRow(
    recentItems: List<HomeRecentActivityItem>,
    latestNotice: CollegeNoticeEntity?,
    hasEarnedCertificate: Boolean,
    onSeeAllHistory: () -> Unit,
    onSeeAllNotices: () -> Unit,
    onOpenActivityItem: (HomeRecentActivityItem) -> Unit,
    onOpenCertificateOrExam: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val sideBySide = maxWidth >= 370.dp && density.fontScale <= 1.2f
        if (sideBySide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RecentActivityCard(
                    recentItems = recentItems,
                    onSeeAll = onSeeAllHistory,
                    onOpenItem = onOpenActivityItem,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                NoticeBoardSummaryCard(
                    latestNotice = latestNotice,
                    hasEarnedCertificate = hasEarnedCertificate,
                    onSeeAll = onSeeAllNotices,
                    onOpenFooterInfo = onOpenCertificateOrExam,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RecentActivityCard(
                    recentItems = recentItems,
                    onSeeAll = onSeeAllHistory,
                    onOpenItem = onOpenActivityItem,
                    modifier = Modifier.fillMaxWidth()
                )
                NoticeBoardSummaryCard(
                    latestNotice = latestNotice,
                    hasEarnedCertificate = hasEarnedCertificate,
                    onSeeAll = onSeeAllNotices,
                    onOpenFooterInfo = onOpenCertificateOrExam,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RecentActivityCard(
    recentItems: List<HomeRecentActivityItem>,
    onSeeAll: () -> Unit,
    onOpenItem: (HomeRecentActivityItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.3f
    val headlineColor = if (isDark) MaterialTheme.colorScheme.onSurface else NavyDeep
    val seeAllBg = if (isDark) MaterialTheme.colorScheme.primaryContainer else Color(0xFFEAF2FF)
    val seeAllText = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else NavyMid

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag("home_recent_activity_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = GoldRich, modifier = Modifier.size(17.dp))
                    Text(
                        text = "Recent Activity",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = headlineColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onSeeAll,
                    color = seeAllBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("home_history_see_all")
                ) {
                    Text(
                        text = "See All →",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = seeAllText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }

            if (recentItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HistoryToggleOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No activity yet. Open a chapter or mock test to start tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                recentItems.take(2).forEachIndexed { idx, item ->
                    if (idx > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenItem(item) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = if (item.isTestAttempt) Color(0xFFDCF6E8) else Color(0xFFFFEAE8),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (item.isTestAttempt) Icons.Default.CheckCircle else Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = if (item.isTestAttempt) Color(0xFF0E8A4B) else Color(0xFFD93025),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = headlineColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.subtitle} • ${item.timeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeBoardSummaryCard(
    latestNotice: CollegeNoticeEntity?,
    hasEarnedCertificate: Boolean,
    onSeeAll: () -> Unit,
    onOpenFooterInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.3f
    val headlineColor = if (isDark) MaterialTheme.colorScheme.onSurface else NavyDeep
    val seeAllBg = if (isDark) MaterialTheme.colorScheme.primaryContainer else Color(0xFFEAF2FF)
    val seeAllText = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else NavyMid
    val footerBg = if (isDark) {
        if (hasEarnedCertificate) Color(0xFF103A29) else MaterialTheme.colorScheme.primaryContainer
    } else {
        if (hasEarnedCertificate) Color(0xFFE8F7EE) else Color(0xFFEAF2FF)
    }
    val footerTextColor = if (isDark) {
        if (hasEarnedCertificate) Color(0xFF9DF0C5) else MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        if (hasEarnedCertificate) Color(0xFF0B5D38) else NavyDeep
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag("home_notice_board_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(17.dp))
                        Text(
                            text = "College Notice Board",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = headlineColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = onSeeAll,
                        color = seeAllBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("home_notices_see_all")
                    ) {
                        Text(
                            text = "See All →",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = seeAllText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }

                if (latestNotice == null) {
                    Text(
                        text = "No college notices published yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    val isRecent = (System.currentTimeMillis() - latestNotice.publishedAt) <= 14L * 86_400_000L
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSeeAll),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (latestNotice.isPinned || isRecent) {
                                Surface(
                                    color = Color(0xFFE53935),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "NEW",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = latestNotice.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = headlineColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = latestNotice.summary,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Event, contentDescription = null, tint = seeAllText, modifier = Modifier.size(12.dp))
                            Text(
                                text = dateFormatter.format(Date(latestNotice.publishedAt)),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = seeAllText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                onClick = onOpenFooterInfo,
                color = footerBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (hasEarnedCertificate) Icons.Default.WorkspacePremium else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (hasEarnedCertificate) Color(0xFF0E8A4B) else Color(0xFF1A6AF0),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (hasEarnedCertificate) "Certificate ready to view" else "Certificate available after exam",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = footerTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumCurvedBottomNavigation(
    currentRoute: String?,
    studyLabel: String,
    testLabel: String,
    homeLabel: String,
    historyLabel: String,
    profileLabel: String,
    showKnowledgeFooter: Boolean,
    onSelectStudy: () -> Unit,
    onSelectTest: () -> Unit,
    onSelectHome: () -> Unit,
    onSelectHistory: () -> Unit,
    onSelectProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyDeep)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
        ) {
            // Royal Navy curved dock with romantic gold-pink neon accent rim
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            NeonPink.copy(alpha = 0.78f),
                            GoldBright.copy(alpha = 0.9f),
                            NeonPink.copy(alpha = 0.78f)
                        )
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NavyDeep, Color(0xFF161E5E), NavyMid, Color(0xFF161E5E), NavyDeep)
                            )
                        )
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavSlot(
                        label = studyLabel,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        selected = currentRoute == "study",
                        onClick = onSelectStudy,
                        modifier = Modifier.weight(1f).testTag("nav_study")
                    )
                    BottomNavSlot(
                        label = testLabel,
                        icon = Icons.Default.FactCheck,
                        selected = currentRoute == "mock_test",
                        onClick = onSelectTest,
                        modifier = Modifier.weight(1f).testTag("nav_mock_test")
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    BottomNavSlot(
                        label = historyLabel,
                        icon = Icons.Default.History,
                        selected = currentRoute == "history",
                        onClick = onSelectHistory,
                        modifier = Modifier.weight(1f).testTag("nav_history")
                    )
                    BottomNavSlot(
                        label = profileLabel,
                        icon = Icons.Default.Person,
                        selected = currentRoute == "profile",
                        onClick = onSelectProfile,
                        modifier = Modifier.weight(1f).testTag("nav_profile")
                    )
                }
            }

            // Elevated Center Circular Home Button with Gold + Pink Halo Ring & Sparkle
            val isHome = currentRoute == "home"
            val fabPulse = rememberInfiniteTransition(label = "nav_home_halo")
            val fabHaloScale by fabPulse.animateFloat(
                initialValue = 1f,
                targetValue = if (isHome) 1.09f else 1.02f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "nav_home_halo_scale"
            )
            val fabInteraction = remember { MutableInteractionSource() }
            val fabPressed by fabInteraction.collectIsPressedAsState()
            val fabPressScale by animateFloatAsState(
                targetValue = if (fabPressed) 0.92f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "nav_home_press_scale"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(66.dp)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        val s = fabPressScale * (1f + (fabHaloScale - 1f) * 0.45f)
                        scaleX = s
                        scaleY = s
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    GoldBright.copy(alpha = if (isHome) 0.42f else 0.16f),
                                    NeonPink.copy(alpha = if (isHome) 0.24f else 0.08f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )
                Surface(
                    onClick = onSelectHome,
                    interactionSource = fabInteraction,
                    shape = CircleShape,
                    color = if (isHome) NavyBright else NavyDeep,
                    border = BorderStroke(
                        width = if (isHome) 2.5.dp else 1.6.dp,
                        brush = Brush.linearGradient(colors = listOf(GoldBright, NeonPinkSoft, GoldBright))
                    ),
                    shadowElevation = if (isHome) 12.dp else 6.dp,
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("nav_home")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = homeLabel,
                            tint = if (isHome) Color.White else Color(0xFFD6E4FF),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = homeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHome) GoldBright else Color(0xFFD6E4FF),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (showKnowledgeFooter) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF041235))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(GoldBright.copy(alpha = 0.55f))
                    )
                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(12.dp))
                    Text(
                        text = "Knowledge is Power",
                        style = MaterialTheme.typography.titleSmall,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldBright,
                        maxLines = 1
                    )
                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(12.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(GoldBright.copy(alpha = 0.55f))
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatorWidth by animateDpAsState(
        targetValue = if (selected) 24.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_slot_indicator"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_slot_scale"
    )
    val iconLiftY by animateFloatAsState(
        targetValue = if (selected) -3f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_slot_lift"
    )
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) GoldBright else Color(0xFFDCEBFF),
            modifier = Modifier
                .size(21.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                    translationY = iconLiftY
                }
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) GoldBright else Color(0xFFDCEBFF),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(colors = listOf(NeonPink, GoldBright, NeonPinkSoft))
                )
        )
    }
}
