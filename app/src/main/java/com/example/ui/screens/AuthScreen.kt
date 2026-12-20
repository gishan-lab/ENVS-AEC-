package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BrandingSettingsEntity
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.data.repository.OtpDispatch
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.components.AnimatedGoldenLockBadge
import com.example.ui.components.AnimatedGraduationCapIcon
import com.example.ui.components.AnimatedGreenVerifiedShield
import com.example.ui.components.AnimatedSecurityShieldLock
import com.example.ui.components.AnimatedWavingHandIcon
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.NeonBlue
import com.example.ui.components.NeonGold
import com.example.ui.components.NeonGreen
import com.example.ui.components.NeonPink
import com.example.ui.components.NeonPinkSoft
import com.example.ui.components.NeonPurple
import com.example.ui.components.RomanticAmbientBackground
import com.example.ui.components.RomanticAuthNeonHeartLoop
import com.example.ui.components.RomanticBottomRibbonHeartDecoration
import com.example.ui.components.RomanticRoseCornerDecoration
import com.example.util.BrandConstants
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
import com.example.util.NumericInputGuard
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class AuthScreenMode {
    STUDENT_LOGIN,
    STUDENT_REGISTER,
    ADMIN_PORTAL
}

private enum class OtpFlowTarget {
    LOGIN,
    REGISTER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: ScholarViewModel,
    catalog: AcademicCatalogState,
    branding: BrandingSettingsEntity,
    currentLanguage: AppLanguage,
    adminExists: Boolean,
    isBusy: Boolean
) {
    val strings = LocalAppStrings.current
    val authStrings = LocalAuthStrings.current

    var mode by remember { mutableStateOf(AuthScreenMode.STUDENT_LOGIN) }

    // Student Login & Registration fields (TextFieldValue + NumericInputGuard prevents double-digit echo)
    var loginMobile by remember { mutableStateOf(TextFieldValue("")) }
    var usePasswordLogin by remember { mutableStateOf(false) }
    var loginEmailOrPhone by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }
    var useOpenAllCollegeSignup by remember { mutableStateOf(true) }
    var regFullName by remember { mutableStateOf(TextFieldValue("")) }
    var regMobile by remember { mutableStateOf(TextFieldValue("")) }
    var regDob by remember { mutableStateOf(TextFieldValue("")) }

    val loginMobileGuard = remember { NumericInputGuard(maxLength = 15) }
    val regMobileGuard = remember { NumericInputGuard(maxLength = 15) }
    val regDobGuard = remember { NumericInputGuard(maxLength = 10, allowDateSeparators = true) }
    val otpGuard = remember { NumericInputGuard(maxLength = 6) }

    // Academic assignment
    val defaultCourseId = catalog.courses.firstOrNull()?.id ?: "course_ba"
    var selectedCourseId by remember(catalog.courses) { mutableStateOf(defaultCourseId) }
    val matchingUniv = catalog.universities.firstOrNull { it.courseId == selectedCourseId }
        ?: catalog.universities.firstOrNull()
    val resolvedUnivId = matchingUniv?.id ?: "univ_cu_ba"
    val matchingSemesters = remember(catalog.semesters, resolvedUnivId) {
        catalog.semesters.filter { it.universityId == resolvedUnivId }.ifEmpty { catalog.semesters }
    }
    var selectedSemId by remember(matchingSemesters) {
        mutableStateOf(matchingSemesters.firstOrNull()?.id ?: "sem_cu_ba_1")
    }
    var showCourseMenu by remember { mutableStateOf(false) }
    var showSemMenu by remember { mutableStateOf(false) }

    // OTP challenge state
    var pendingOtp by remember { mutableStateOf<OtpDispatch?>(null) }
    var otpTarget by remember { mutableStateOf<OtpFlowTarget?>(null) }
    var otpInput by remember { mutableStateOf(TextFieldValue("")) }
    var otpShakeTrigger by remember { mutableIntStateOf(0) }
    var otpVerifiedSuccess by remember { mutableStateOf(false) }

    // Tab switch sparkle counter
    var tabSparkleTick by remember { mutableIntStateOf(0) }

    // Date picker state
    var showDobPicker by remember { mutableStateOf(false) }

    // Admin portal fields
    var adminIdentifier by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminPasswordVisible by remember { mutableStateOf(false) }
    var adminFullName by remember { mutableStateOf("") }
    var adminEmail by remember { mutableStateOf("") }
    var adminRecoverySecret by remember { mutableStateOf("") }

    var feedbackError by remember { mutableStateOf<String?>(null) }
    var feedbackSuccess by remember { mutableStateOf<String?>(null) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    BackHandler(enabled = pendingOtp != null || mode != AuthScreenMode.STUDENT_LOGIN) {
        if (pendingOtp != null) {
            pendingOtp = null
            otpTarget = null
            otpInput = TextFieldValue("")
            otpGuard.reset()
            otpVerifiedSuccess = false
            feedbackError = null
        } else {
            mode = AuthScreenMode.STUDENT_LOGIN
            feedbackError = null
            feedbackSuccess = null
        }
    }

    val navyDeep = Color(0xFF061A4C)
    val navyMid = Color(0xFF10358B)
    val goldAccent = Color(0xFFF7C331)
    val softIceSurface = Color(0xFFF5F8FF)
    val inputBorder = Color(0xFFC8DBF6)

    // Ambient header glow animation
    val infiniteGlow = rememberInfiniteTransition(label = "auth_romantic_glow")
    val headerGlowPulse by infiniteGlow.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "header_glow_alpha"
    )
    val headerShimmerOffset by infiniteGlow.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "header_shimmer_sweep"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEEF3FF),
                        Color(0xFFF7ECFF),
                        Color(0xFFFFF0F7),
                        Color(0xFFF4EFFF)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Non-interactive Romantic Ambient Graphics behind content
        RomanticAmbientBackground(
            isDark = false,
            modifier = Modifier.fillMaxSize()
        )
        RomanticBottomRibbonHeartDecoration(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(196.dp)
                .height(82.dp)
        )
        RomanticRoseCornerDecoration(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(104.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // =========================================================
                // 1. ROMANTIC NEON ENVS / AEC® HEADER (Crest + Neon Hearts)
                // =========================================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .border(
                            width = 1.6.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    NeonPink.copy(alpha = 0.72f * headerGlowPulse),
                                    NeonPurple.copy(alpha = 0.85f * headerGlowPulse),
                                    NeonGold.copy(alpha = 0.78f * headerGlowPulse)
                                )
                            ),
                            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                        )
                        .shadow(10.dp, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                ) {
                    CollegeBannerImage(
                        bannerPath = branding.bannerImagePath,
                        modifier = Modifier.matchParentSize()
                    )
                    // Deep royal romantic purple-navy gradient wash + moving subtle shine
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xEE081848),
                                        Color(0xE014276D),
                                        Color(0xDA3B1668)
                                    ),
                                    start = Offset.Zero,
                                    end = Offset(900f, 360f)
                                )
                            )
                    )
                    // Subtle golden-pink sweep across header
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color.Transparent,
                                    (headerShimmerOffset - 0.16f).coerceIn(0f, 1f) to Color.Transparent,
                                    headerShimmerOffset.coerceIn(0f, 1f) to Color.White.copy(alpha = 0.08f),
                                    (headerShimmerOffset + 0.16f).coerceIn(0f, 1f) to Color.Transparent,
                                    1.0f to Color.Transparent
                                )
                            )
                    )

                    // Neon Double Heart & Ribbon Graphic on right side of header
                    RomanticAuthNeonHeartLoop(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 6.dp)
                            .width(124.dp)
                            .height(78.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Top bar: Back button (>= 48.dp touch target) + College subtitle + Language pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (mode != AuthScreenMode.STUDENT_LOGIN || pendingOtp != null) {
                                IconButton(
                                    onClick = {
                                        if (pendingOtp != null) {
                                            pendingOtp = null
                                            otpTarget = null
                                            otpInput = TextFieldValue("")
                                            otpGuard.reset()
                                            otpVerifiedSuccess = false
                                            feedbackError = null
                                        } else {
                                            mode = AuthScreenMode.STUDENT_LOGIN
                                            feedbackError = null
                                            feedbackSuccess = null
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("auth_back_button")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.94f),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Back",
                                                tint = navyDeep,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(48.dp))
                            }

                            Text(
                                text = BrandConstants.ALL_COLLEGE_TITLE,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDCEBFF),
                                letterSpacing = 0.7.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp),
                                textAlign = TextAlign.Center
                            )

                            Box {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color.White.copy(alpha = 0.96f),
                                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.85f)),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable { showLanguageMenu = true }
                                        .testTag("auth_language_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = strings.languageLabel,
                                            tint = navyDeep,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = when (currentLanguage) {
                                                AppLanguage.ENGLISH -> "EN"
                                                AppLanguage.BENGALI -> "বাংলা"
                                                AppLanguage.HINDI -> "हिन्दी"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = navyDeep
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = navyDeep,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showLanguageMenu,
                                    onDismissRequest = { showLanguageMenu = false }
                                ) {
                                    AppLanguage.entries.forEach { lang ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = lang.nativeLabel,
                                                    fontWeight = if (currentLanguage == lang) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            leadingIcon = {
                                                if (currentLanguage == lang) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = navyDeep)
                                                }
                                            },
                                            onClick = {
                                                viewModel.setLanguage(lang)
                                                showLanguageMenu = false
                                            },
                                            modifier = Modifier.testTag("auth_lang_${lang.code}")
                                        )
                                    }
                                }
                            }
                        }

                        // Brand Row: Glowing Education Crest + ENVS / AEC® + Learn • Practice • Achieve
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 92.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (branding.showOnAuth) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .shadow(10.dp, CircleShape, ambientColor = goldAccent, spotColor = goldAccent)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        goldAccent.copy(alpha = 0.55f * headerGlowPulse),
                                                        Color.Transparent
                                                    )
                                                ),
                                                shape = CircleShape
                                            )
                                    )
                                    CollegeCrestLogo(
                                        logoPath = branding.activeLogoPath,
                                        size = 76.dp,
                                        showGoldRing = true,
                                        modifier = Modifier.testTag(
                                            if (mode == AuthScreenMode.STUDENT_REGISTER) "register_logo" else "login_logo"
                                        )
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = Color.White)) {
                                            append("ENVS / ")
                                        }
                                        withStyle(SpanStyle(color = goldAccent)) {
                                            append("AEC®")
                                        }
                                    },
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                        shadow = Shadow(
                                            color = NeonPink.copy(alpha = 0.5f * headerGlowPulse),
                                            offset = Offset(0f, 2f),
                                            blurRadius = 10f
                                        )
                                    )
                                )
                                Text(
                                    text = BrandConstants.MOTTO,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFF3E8FF)
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // =========================================================
                // 2. SEGMENTED PILL TABS (Student Registration | Welcome Back!)
                // =========================================================
                if (mode != AuthScreenMode.ADMIN_PORTAL) {
                    val isRegisterTab = if (otpTarget != null) {
                        otpTarget == OtpFlowTarget.REGISTER
                    } else {
                        mode == AuthScreenMode.STUDENT_REGISTER
                    }

                    RomanticAuthSegmentedBar(
                        isRegisterSelected = isRegisterTab,
                        registerLabel = authStrings.registrationBadgeTitle,
                        loginLabel = authStrings.welcomeBackTitle,
                        sparkleTick = tabSparkleTick,
                        onSelectRegister = {
                            if (mode != AuthScreenMode.STUDENT_REGISTER || pendingOtp != null) {
                                tabSparkleTick++
                            }
                            mode = AuthScreenMode.STUDENT_REGISTER
                            pendingOtp = null
                            otpTarget = null
                            otpInput = TextFieldValue("")
                            otpGuard.reset()
                            otpVerifiedSuccess = false
                            feedbackError = null
                            feedbackSuccess = null
                        },
                        onSelectLogin = {
                            if (mode != AuthScreenMode.STUDENT_LOGIN || pendingOtp != null) {
                                tabSparkleTick++
                            }
                            mode = AuthScreenMode.STUDENT_LOGIN
                            pendingOtp = null
                            otpTarget = null
                            otpInput = TextFieldValue("")
                            otpGuard.reset()
                            otpVerifiedSuccess = false
                            feedbackError = null
                            feedbackSuccess = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                // =========================================================
                // 3. MAIN CONTENT AREA
                // =========================================================
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Error & Success Banners
                    AnimatedVisibility(visible = feedbackError != null) {
                        Surface(
                            color = Color(0xFFFFEFEF),
                            border = BorderStroke(1.2.dp, Color(0xFFE53935).copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_error_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFC62828)
                                )
                                Text(
                                    text = feedbackError.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFB71C1C),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = feedbackSuccess != null) {
                        Surface(
                            color = Color(0xFFE8F7EE),
                            border = BorderStroke(1.2.dp, Color(0xFF0E7C5B).copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF0E7C5B)
                                )
                                Text(
                                    text = feedbackSuccess.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF0B5D44),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    val activeOtp = pendingOtp
                    val activeTarget = otpTarget

                    if (activeOtp != null && activeTarget != null) {
                        // =================================================
                        // ROMANTIC PREMIUM OTP VERIFICATION VIEW
                        // =================================================
                        OtpVerificationCard(
                            otpDispatch = activeOtp,
                            otpTarget = activeTarget,
                            otpValue = otpInput,
                            shakeTrigger = otpShakeTrigger,
                            isVerifiedSuccess = otpVerifiedSuccess,
                            onOtpChange = { updated ->
                                otpInput = otpGuard.sanitize(otpInput, updated)
                                feedbackError = null
                            },
                            isBusy = isBusy,
                            onVerify = {
                                if (otpInput.text.length < 6) {
                                    feedbackError = authStrings.errOtpRequired
                                    otpShakeTrigger++
                                    return@OtpVerificationCard
                                }
                                feedbackError = null
                                when (activeTarget) {
                                    OtpFlowTarget.LOGIN -> {
                                        viewModel.verifyStudentLoginOtp(
                                            challengeId = activeOtp.challengeId,
                                            otp = otpInput.text,
                                            mobileNumber = loginMobile.text,
                                            language = currentLanguage
                                        ) { res ->
                                            if (res.isSuccess) {
                                                otpVerifiedSuccess = true
                                            } else {
                                                feedbackError = res.exceptionOrNull()?.message
                                                otpShakeTrigger++
                                            }
                                        }
                                    }
                                    OtpFlowTarget.REGISTER -> {
                                        viewModel.verifyRegistrationOtpAndCreateStudent(
                                            challengeId = activeOtp.challengeId,
                                            otp = otpInput.text,
                                            fullName = regFullName.text,
                                            mobileNumber = regMobile.text,
                                            rawDob = regDob.text,
                                            courseId = selectedCourseId,
                                            universityId = resolvedUnivId,
                                            semesterId = selectedSemId,
                                            language = currentLanguage
                                        ) { res ->
                                            if (res.isSuccess) {
                                                otpVerifiedSuccess = true
                                            } else {
                                                feedbackError = res.exceptionOrNull()?.message
                                                otpShakeTrigger++
                                            }
                                        }
                                    }
                                }
                            },
                            onResend = {
                                feedbackError = null
                                otpInput = TextFieldValue("")
                                otpGuard.reset()
                                otpVerifiedSuccess = false
                                when (activeTarget) {
                                    OtpFlowTarget.LOGIN -> {
                                        viewModel.requestStudentLoginOtp(loginMobile.text, currentLanguage) { res ->
                                            res.onSuccess { pendingOtp = it }
                                                .onFailure {
                                                    feedbackError = it.message
                                                    otpShakeTrigger++
                                                }
                                        }
                                    }
                                    OtpFlowTarget.REGISTER -> {
                                        viewModel.requestStudentRegistrationOtp(
                                            regFullName.text,
                                            regMobile.text,
                                            regDob.text,
                                            currentLanguage
                                        ) { res ->
                                            res.onSuccess { pendingOtp = it }
                                                .onFailure {
                                                    feedbackError = it.message
                                                    otpShakeTrigger++
                                                }
                                        }
                                    }
                                }
                            },
                            onChangeDetails = {
                                pendingOtp = null
                                otpTarget = null
                                otpInput = TextFieldValue("")
                                otpGuard.reset()
                                otpVerifiedSuccess = false
                                feedbackError = null
                            }
                        )
                    } else {
                        AnimatedContent(
                            targetState = mode,
                            transitionSpec = {
                                (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 16 })
                                    .togetherWith(fadeOut(tween(180)))
                            },
                            label = "auth_mode_transition"
                        ) { currentMode ->
                            when (currentMode) {
                                AuthScreenMode.STUDENT_LOGIN -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Welcome Back Romantic Aura Header Card
                                        RomanticWelcomeHeaderBanner(
                                            title = authStrings.welcomeBackTitle,
                                            subtitle = authStrings.loginSubtitle
                                        )

                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.94f)),
                                            shape = RoundedCornerShape(22.dp),
                                            border = BorderStroke(
                                                1.2.dp,
                                                Brush.horizontalGradient(
                                                    listOf(NeonBlue.copy(alpha = 0.65f), NeonPurple.copy(alpha = 0.5f))
                                                )
                                            ),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    FilterChip(
                                                        selected = !usePasswordLogin,
                                                        onClick = { usePasswordLogin = false; feedbackError = null },
                                                        label = { Text("Mobile OTP", maxLines = 1) },
                                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                                    )
                                                    FilterChip(
                                                        selected = usePasswordLogin,
                                                        onClick = { usePasswordLogin = true; feedbackError = null },
                                                        label = { Text("Email / Password", maxLines = 1) },
                                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("toggle_password_login_chip")
                                                    )
                                                }

                                                if (!usePasswordLogin) {
                                                    OutlinedTextField(
                                                        value = loginMobile,
                                                        onValueChange = { incoming ->
                                                            loginMobile = loginMobileGuard.sanitize(loginMobile, incoming)
                                                            feedbackError = null
                                                        },
                                                        label = { Text(authStrings.enterMobileHint) },
                                                        leadingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Default.Phone,
                                                                contentDescription = null,
                                                                tint = navyMid
                                                            )
                                                        },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(18.dp),
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedContainerColor = softIceSurface,
                                                            unfocusedContainerColor = Color.White,
                                                            focusedBorderColor = NeonBlue,
                                                            unfocusedBorderColor = inputBorder
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("login_identifier_input")
                                                    )

                                                    RoyalGoldButton(
                                                        text = authStrings.loginNowButton,
                                                        icon = Icons.AutoMirrored.Filled.Login,
                                                        enabled = !isBusy,
                                                        onClick = {
                                                            feedbackError = null
                                                            feedbackSuccess = null
                                                            viewModel.requestStudentLoginOtp(loginMobile.text, currentLanguage) { res ->
                                                                res.onSuccess { dispatch ->
                                                                    pendingOtp = dispatch
                                                                    otpTarget = OtpFlowTarget.LOGIN
                                                                    otpInput = TextFieldValue("")
                                                                    otpGuard.reset()
                                                                    otpVerifiedSuccess = false
                                                                }.onFailure { err ->
                                                                    feedbackError = err.message
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.testTag("login_submit_button")
                                                    )
                                                } else {
                                                    OutlinedTextField(
                                                        value = loginEmailOrPhone,
                                                        onValueChange = { loginEmailOrPhone = it; feedbackError = null },
                                                        label = { Text(strings.gmailOrMobile) },
                                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = navyMid) },
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(18.dp),
                                                        modifier = Modifier.fillMaxWidth().testTag("email_login_identifier_input")
                                                    )
                                                    OutlinedTextField(
                                                        value = loginPassword,
                                                        onValueChange = { loginPassword = it; feedbackError = null },
                                                        label = { Text(strings.password) },
                                                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = navyMid) },
                                                        trailingIcon = {
                                                            IconButton(onClick = { loginPasswordVisible = !loginPasswordVisible }) {
                                                                Icon(
                                                                    if (loginPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                                    contentDescription = "Toggle password"
                                                                )
                                                            }
                                                        },
                                                        visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(18.dp),
                                                        modifier = Modifier.fillMaxWidth().testTag("email_login_password_input")
                                                    )
                                                    RoyalGoldButton(
                                                        text = authStrings.loginNowButton,
                                                        icon = Icons.AutoMirrored.Filled.Login,
                                                        enabled = !isBusy,
                                                        onClick = {
                                                            feedbackError = null
                                                            viewModel.login(loginEmailOrPhone, loginPassword, UserRole.STUDENT) { res ->
                                                                if (res.isFailure) feedbackError = res.exceptionOrNull()?.message
                                                            }
                                                        },
                                                        modifier = Modifier.testTag("email_login_submit_button")
                                                    )
                                                }
                                            }
                                        }

                                        // OR Divider
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            HorizontalDivider(modifier = Modifier.weight(1f), color = inputBorder)
                                            Surface(
                                                shape = CircleShape,
                                                color = Color(0xFFFFF4D1),
                                                border = BorderStroke(1.dp, goldAccent),
                                                modifier = Modifier.padding(horizontal = 10.dp)
                                            ) {
                                                Text(
                                                    text = authStrings.orLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = navyDeep,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            HorizontalDivider(modifier = Modifier.weight(1f), color = inputBorder)
                                        }

                                        // New Student? Register Now card
                                        Surface(
                                            color = Color.White.copy(alpha = 0.88f),
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, NeonPinkSoft.copy(alpha = 0.6f)),
                                            shadowElevation = 2.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable {
                                                    tabSparkleTick++
                                                    mode = AuthScreenMode.STUDENT_REGISTER
                                                    feedbackError = null
                                                    feedbackSuccess = null
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PersonAdd,
                                                    contentDescription = null,
                                                    tint = Color(0xFF1A56DB),
                                                    modifier = Modifier.size(26.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(horizontalAlignment = Alignment.Start) {
                                                    Text(
                                                        text = authStrings.newStudentPrompt,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color(0xFF334E7B)
                                                    )
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = authStrings.registerNowAction,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0A2E8A)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                            contentDescription = null,
                                                            tint = Color(0xFF0A2E8A),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        RomanticPrivacyNoticePill(text = authStrings.privacyNoticeAccurate)

                                        TextButton(
                                            onClick = {
                                                mode = AuthScreenMode.ADMIN_PORTAL
                                                feedbackError = null
                                                feedbackSuccess = null
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("open_admin_portal_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AdminPanelSettings,
                                                contentDescription = null,
                                                tint = Color(0xFF425A8A),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = authStrings.adminPortalLink,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color(0xFF425A8A)
                                            )
                                        }
                                    }
                                }

                                AuthScreenMode.STUDENT_REGISTER -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = useOpenAllCollegeSignup,
                                                onClick = { useOpenAllCollegeSignup = true; feedbackError = null },
                                                label = { Text("All College Signup", maxLines = 1) },
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("signup_mode_all_college")
                                            )
                                            FilterChip(
                                                selected = !useOpenAllCollegeSignup,
                                                onClick = { useOpenAllCollegeSignup = false; feedbackError = null },
                                                label = { Text("Quick Mobile OTP", maxLines = 1) },
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("signup_mode_otp")
                                            )
                                        }

                                        if (useOpenAllCollegeSignup) {
                                            com.example.ui.components.OpenStudentRegistrationCard(
                                                catalog = catalog,
                                                currentLanguage = currentLanguage,
                                                isBusy = isBusy,
                                                onLanguageChange = { viewModel.setLanguage(it) },
                                                onSubmitRegistration = { fullName, email, phone, password, stateId, univId, colId, courseId, sessId, semId, subIds, subSummary, lang, customUniv, customCol, customCity, stateName, parentUnivName ->
                                                    feedbackError = null
                                                    viewModel.registerOpenStudent(
                                                        fullName = fullName,
                                                        email = email,
                                                        phone = phone,
                                                        password = password,
                                                        stateId = stateId,
                                                        universityId = univId,
                                                        collegeId = colId,
                                                        courseId = courseId,
                                                        academicSessionId = sessId,
                                                        semesterId = semId,
                                                        selectedSubjectIds = subIds,
                                                        subjectSummaryName = subSummary,
                                                        language = lang,
                                                        customUniversityName = customUniv,
                                                        customCollegeName = customCol,
                                                        customCity = customCity,
                                                        stateName = stateName,
                                                        parentUniversityName = parentUnivName
                                                    ) { res ->
                                                        res.onFailure { err -> feedbackError = err.message }
                                                    }
                                                },
                                                onError = { feedbackError = it }
                                            )
                                        } else {
                                        RomanticWelcomeHeaderBanner(
                                            title = authStrings.registrationBadgeTitle,
                                            subtitle = authStrings.registrationSubtitle
                                        )

                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                                            shape = RoundedCornerShape(22.dp),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                            border = BorderStroke(
                                                1.2.dp,
                                                Brush.horizontalGradient(
                                                    listOf(NeonBlue.copy(alpha = 0.65f), NeonPink.copy(alpha = 0.55f))
                                                )
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = regFullName,
                                                    onValueChange = {
                                                        regFullName = it
                                                        feedbackError = null
                                                    },
                                                    label = { Text(authStrings.enterFullNameHint) },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Default.PersonAdd,
                                                            contentDescription = null,
                                                            tint = navyMid
                                                        )
                                                    },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedContainerColor = softIceSurface,
                                                        unfocusedContainerColor = softIceSurface,
                                                        focusedBorderColor = navyMid,
                                                        unfocusedBorderColor = inputBorder
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("reg_name_input")
                                                )

                                                OutlinedTextField(
                                                    value = regMobile,
                                                    onValueChange = { incoming ->
                                                        regMobile = regMobileGuard.sanitize(regMobile, incoming)
                                                        feedbackError = null
                                                    },
                                                    label = { Text(authStrings.enterMobileHint) },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Default.Phone,
                                                            contentDescription = null,
                                                            tint = navyMid
                                                        )
                                                    },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedContainerColor = softIceSurface,
                                                        unfocusedContainerColor = softIceSurface,
                                                        focusedBorderColor = navyMid,
                                                        unfocusedBorderColor = inputBorder
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("reg_phone_input")
                                                )

                                                OutlinedTextField(
                                                    value = regDob,
                                                    onValueChange = { incoming ->
                                                        regDob = regDobGuard.sanitize(regDob, incoming)
                                                        feedbackError = null
                                                    },
                                                    label = { Text(authStrings.selectDobHint) },
                                                    placeholder = { Text("DD/MM/YYYY") },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Default.CalendarMonth,
                                                            contentDescription = null,
                                                            tint = navyMid
                                                        )
                                                    },
                                                    trailingIcon = {
                                                        IconButton(
                                                            onClick = { showDobPicker = true },
                                                            modifier = Modifier.testTag("reg_dob_picker_button")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.DateRange,
                                                                contentDescription = authStrings.selectDobHint,
                                                                tint = navyMid
                                                            )
                                                        }
                                                    },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedContainerColor = softIceSurface,
                                                        unfocusedContainerColor = softIceSurface,
                                                        focusedBorderColor = navyMid,
                                                        unfocusedBorderColor = inputBorder
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("reg_dob_input")
                                                )

                                                if (catalog.courses.isNotEmpty() || matchingSemesters.isNotEmpty()) {
                                                    val currentCourseObj = catalog.courses.find { it.id == selectedCourseId }
                                                    val currentSemObj = matchingSemesters.find { it.id == selectedSemId }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            OutlinedButton(
                                                                onClick = { showCourseMenu = true },
                                                                shape = RoundedCornerShape(14.dp),
                                                                border = BorderStroke(1.dp, inputBorder),
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("reg_course_picker")
                                                            ) {
                                                                Text(
                                                                    text = currentCourseObj?.code ?: "Course",
                                                                    maxLines = 1,
                                                                    color = navyDeep,
                                                                    style = MaterialTheme.typography.labelLarge
                                                                )
                                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Course", tint = navyMid)
                                                            }
                                                            DropdownMenu(
                                                                expanded = showCourseMenu,
                                                                onDismissRequest = { showCourseMenu = false }
                                                            ) {
                                                                catalog.courses.forEach { c ->
                                                                    DropdownMenuItem(
                                                                        text = { Text("${c.code} — ${c.name}") },
                                                                        onClick = {
                                                                            selectedCourseId = c.id
                                                                            val nextUniv = catalog.universities.firstOrNull { it.courseId == c.id }
                                                                            val nextSems = nextUniv?.let { u ->
                                                                                catalog.semesters.filter { it.universityId == u.id }
                                                                            }.orEmpty()
                                                                            if (nextSems.isNotEmpty()) {
                                                                                selectedSemId = nextSems.first().id
                                                                            }
                                                                            showCourseMenu = false
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            OutlinedButton(
                                                                onClick = { showSemMenu = true },
                                                                shape = RoundedCornerShape(14.dp),
                                                                border = BorderStroke(1.dp, inputBorder),
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("reg_semester_picker")
                                                            ) {
                                                                Text(
                                                                    text = currentSemObj?.title ?: "Semester",
                                                                    maxLines = 1,
                                                                    color = navyDeep,
                                                                    style = MaterialTheme.typography.labelLarge
                                                                )
                                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Semester", tint = navyMid)
                                                            }
                                                            DropdownMenu(
                                                                expanded = showSemMenu,
                                                                onDismissRequest = { showSemMenu = false }
                                                            ) {
                                                                matchingSemesters.forEach { s ->
                                                                    DropdownMenuItem(
                                                                        text = { Text(s.title) },
                                                                        onClick = {
                                                                            selectedSemId = s.id
                                                                            showSemMenu = false
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                RoyalGoldButton(
                                                    text = authStrings.continueToAppButton,
                                                    icon = Icons.Default.CheckCircle,
                                                    trailingArrow = true,
                                                    enabled = !isBusy,
                                                    onClick = {
                                                        feedbackError = null
                                                        viewModel.requestStudentRegistrationOtp(
                                                            fullName = regFullName.text,
                                                            mobileNumber = regMobile.text,
                                                            rawDob = regDob.text,
                                                            language = currentLanguage
                                                        ) { res ->
                                                            res.onSuccess { dispatch ->
                                                                pendingOtp = dispatch
                                                                otpTarget = OtpFlowTarget.REGISTER
                                                                otpInput = TextFieldValue("")
                                                                otpGuard.reset()
                                                                otpVerifiedSuccess = false
                                                            }.onFailure { err ->
                                                                feedbackError = err.message
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("register_submit_button")
                                                )
                                            }
                                        }
                                        }

                                        RomanticPrivacyNoticePill(text = authStrings.privacyNoticeAccurate)

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = authStrings.alreadyRegisteredPrompt,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF334E7B)
                                            )
                                            TextButton(
                                                onClick = {
                                                    tabSparkleTick++
                                                    mode = AuthScreenMode.STUDENT_LOGIN
                                                    feedbackError = null
                                                    feedbackSuccess = null
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text(
                                                    text = authStrings.loginHereAction,
                                                    fontWeight = FontWeight.Bold,
                                                    color = navyMid
                                                )
                                            }
                                        }
                                    }
                                }

                                AuthScreenMode.ADMIN_PORTAL -> {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(22.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = null,
                                                    tint = goldAccent
                                                )
                                                Text(
                                                    text = if (adminExists) strings.adminPortal else strings.claimAdminSetup,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = navyDeep
                                                )
                                            }
                                            if (!adminExists) {
                                                Text(
                                                    text = "First-time setup: claim the private Super Admin account. Once claimed, this portal locks to Super Admin sign-in only.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                OutlinedTextField(
                                                    value = adminFullName,
                                                    onValueChange = { adminFullName = it },
                                                    label = { Text("Admin Full Name") },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("admin_setup_name")
                                                )
                                                OutlinedTextField(
                                                    value = adminEmail,
                                                    onValueChange = { adminEmail = it },
                                                    label = { Text("Admin Email") },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("admin_setup_email")
                                                )
                                                OutlinedTextField(
                                                    value = adminPassword,
                                                    onValueChange = { adminPassword = it },
                                                    label = { Text("Admin Password (min 6 chars)") },
                                                    visualTransformation = if (adminPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                                    trailingIcon = {
                                                        IconButton(onClick = { adminPasswordVisible = !adminPasswordVisible }) {
                                                            Icon(
                                                                if (adminPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                                contentDescription = "Toggle password"
                                                            )
                                                        }
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("admin_setup_password")
                                                )
                                                OutlinedTextField(
                                                    value = adminRecoverySecret,
                                                    onValueChange = { adminRecoverySecret = it },
                                                    label = { Text("Admin Recovery Secret") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Button(
                                                    onClick = {
                                                        feedbackError = null
                                                        viewModel.registerUser(
                                                            fullName = adminFullName,
                                                            email = adminEmail,
                                                            phone = null,
                                                            password = adminPassword,
                                                            recoveryQuestion = "Admin Recovery Secret",
                                                            recoveryAnswer = adminRecoverySecret,
                                                            role = UserRole.SUPER_ADMIN,
                                                            courseId = defaultCourseId,
                                                            universityId = resolvedUnivId,
                                                            semesterId = selectedSemId,
                                                            language = currentLanguage
                                                        ) { res ->
                                                            if (res.isFailure) feedbackError = res.exceptionOrNull()?.message
                                                        }
                                                    },
                                                    enabled = !isBusy,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(50.dp)
                                                        .testTag("claim_admin_button")
                                                ) {
                                                    Text(strings.claimAdminSetup)
                                                }
                                            } else {
                                                Text(
                                                    text = "Authorized Super Admin sign-in required. Student accounts are blocked from this portal.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                OutlinedTextField(
                                                    value = adminIdentifier,
                                                    onValueChange = { adminIdentifier = it },
                                                    label = { Text(strings.gmailOrMobile) },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("admin_login_identifier")
                                                )
                                                OutlinedTextField(
                                                    value = adminPassword,
                                                    onValueChange = { adminPassword = it },
                                                    label = { Text(strings.password) },
                                                    visualTransformation = if (adminPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                                    trailingIcon = {
                                                        IconButton(onClick = { adminPasswordVisible = !adminPasswordVisible }) {
                                                            Icon(
                                                                if (adminPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                                contentDescription = "Toggle password"
                                                            )
                                                        }
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("admin_login_password")
                                                )
                                                Button(
                                                    onClick = {
                                                        feedbackError = null
                                                        viewModel.login(adminIdentifier, adminPassword, UserRole.SUPER_ADMIN) { res ->
                                                            if (res.isFailure) feedbackError = res.exceptionOrNull()?.message
                                                        }
                                                    },
                                                    enabled = !isBusy,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(50.dp)
                                                        .testTag("admin_login_button")
                                                ) {
                                                    Text("Sign In as Super Admin")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Footer Motto Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(navyDeep, navyMid, navyDeep)
                            ),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            color = goldAccent.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "—  ${BrandConstants.PLATFORM_SUBTITLE}  —",
                        style = MaterialTheme.typography.titleMedium,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        color = goldAccent,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showDobPicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val datePickerState = rememberDatePickerState(
            yearRange = (currentYear - 100)..(currentYear - 12)
        )
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            val formatted = fmt.format(Date(millis))
                            regDob = TextFieldValue(formatted, TextRange(formatted.length))
                            regDobGuard.reset()
                            feedbackError = null
                        }
                        showDobPicker = false
                    }
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun RomanticAuthSegmentedBar(
    isRegisterSelected: Boolean,
    registerLabel: String,
    loginLabel: String,
    sparkleTick: Int,
    onSelectRegister: () -> Unit,
    onSelectLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "seg_bar_glow")
    val borderGlow by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "seg_border_glow"
    )
    var showSparkle by remember { mutableStateOf(false) }
    LaunchedEffect(sparkleTick) {
        if (sparkleTick > 0) {
            showSparkle = true
            delay(480)
            showSparkle = false
        }
    }
    val sparkleScale by animateFloatAsState(
        targetValue = if (showSparkle) 1.25f else 0.7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tab_sparkle_scale"
    )

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.White.copy(alpha = 0.94f),
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        NeonBlue.copy(alpha = 0.85f * borderGlow),
                        NeonPurple.copy(alpha = 0.7f * borderGlow),
                        NeonBlue.copy(alpha = 0.85f * borderGlow)
                    )
                )
            ),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Tab: Student Registration
                val regBg = if (isRegisterSelected) {
                    Brush.horizontalGradient(listOf(Color(0xFF0A43B5), Color(0xFF0072E5), Color(0xFF082E8A)))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(regBg)
                        .clickable(onClick = onSelectRegister)
                        .testTag("switch_to_register_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AnimatedGraduationCapIcon(
                            isActive = isRegisterSelected,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = registerLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isRegisterSelected) Color.White else Color(0xFF0A2E8A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Tab: Welcome Back!
                val loginBg = if (!isRegisterSelected) {
                    Brush.horizontalGradient(listOf(Color(0xFF0A43B5), Color(0xFF0072E5), Color(0xFF082E8A)))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(loginBg)
                        .clickable(onClick = onSelectLogin)
                        .testTag("switch_to_login_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (!isRegisterSelected) Color.White else Color(0xFF0A2E8A),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = loginLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!isRegisterSelected) Color.White else Color(0xFF0A2E8A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (showSparkle) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = NeonGold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-8).dp)
                    .size(20.dp)
                    .scale(sparkleScale)
            )
        }
    }
}

@Composable
private fun RomanticWelcomeHeaderBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(title) {
        appeared = true
    }
    val entranceScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "welcome_banner_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(entranceScale)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(
                1.2.dp,
                Brush.horizontalGradient(
                    listOf(
                        NeonPink.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.85f),
                        NeonPurple.copy(alpha = 0.48f)
                    )
                )
            ),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xDBF5D8FF),
                                Color(0xEBFFFFFF),
                                Color(0xDCFCD5EB)
                            )
                        )
                    )
            ) {
                RomanticRoseCornerDecoration(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (-10).dp, y = 4.dp)
                        .size(72.dp)
                )

                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = NeonPink,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 12.dp)
                        .size(22.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 46.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AnimatedWavingHandIcon(modifier = Modifier.size(30.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color(0xFF0A2E8A),
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color(0xFF1F3066),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun OtpVerificationCard(
    otpDispatch: OtpDispatch,
    otpTarget: OtpFlowTarget,
    otpValue: TextFieldValue,
    shakeTrigger: Int,
    isVerifiedSuccess: Boolean,
    onOtpChange: (TextFieldValue) -> Unit,
    isBusy: Boolean,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onChangeDetails: () -> Unit
) {
    val authStrings = LocalAuthStrings.current
    val navyMid = Color(0xFF10358B)

    // Live countdown synced from otpDispatch.expiresAt
    var remainingSeconds by remember(otpDispatch.challengeId, otpDispatch.expiresAt) {
        mutableLongStateOf(((otpDispatch.expiresAt - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L))
    }
    LaunchedEffect(otpDispatch.challengeId, otpDispatch.expiresAt) {
        while (true) {
            val left = ((otpDispatch.expiresAt - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
            remainingSeconds = left
            if (left <= 0L) break
            delay(1000L)
        }
    }
    val countdownFormatted = remember(remainingSeconds) {
        val mins = remainingSeconds / 60L
        val secs = remainingSeconds % 60L
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    // Horizontal shake on invalid OTP error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val keyframes = listOf(-14f, 14f, -10f, 10f, -6f, 6f, 0f)
            keyframes.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 48))
            }
        }
    }

    val infiniteAnim = rememberInfiniteTransition(label = "otp_card_effects")
    val shimmerSweep by infiniteAnim.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "otp_shimmer_sweep"
    )
    val blueBorderPulse by infiniteAnim.animateFloat(
        initialValue = 0.68f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "otp_blue_border"
    )
    val arrowSlide by infiniteAnim.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "back_arrow_slide"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("otp_verification_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RomanticWelcomeHeaderBanner(
            title = if (otpTarget == OtpFlowTarget.REGISTER) authStrings.registrationBadgeTitle else authStrings.welcomeBackTitle,
            subtitle = if (otpTarget == OtpFlowTarget.REGISTER) authStrings.registrationSubtitle else authStrings.loginSubtitle
        )

        // Golden Glowing OTP Verification Code Pill
        Surface(
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(1.6.dp, Color(0xFFF59E0B)),
            shadowElevation = 6.dp,
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("local_otp_preview_banner")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFF4C4), Color(0xFFFFE58F), Color(0xFFFFD86B))
                        )
                    )
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            (shimmerSweep - 0.14f).coerceIn(0f, 1f) to Color.Transparent,
                            shimmerSweep.coerceIn(0f, 1f) to Color.White.copy(alpha = 0.45f),
                            (shimmerSweep + 0.14f).coerceIn(0f, 1f) to Color.Transparent,
                            1.0f to Color.Transparent
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AnimatedSecurityShieldLock(modifier = Modifier.size(36.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${authStrings.otpCodeHeading} :",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1D4B)
                                )
                                Text(
                                    text = otpDispatch.localVerificationCode,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp
                                    ),
                                    color = Color(0xFFD91E18)
                                )
                            }
                            Text(
                                text = if (remainingSeconds > 0L) {
                                    "${authStrings.otpExpiresInLabel} $countdownFormatted"
                                } else {
                                    authStrings.errOtpExpired
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (remainingSeconds > 0L) Color(0xFF78350F) else Color(0xFFB91C1C)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Masked Mobile Prompt
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color(0xFF102A63), fontWeight = FontWeight.SemiBold)) {
                    append("${authStrings.otpStepSubtitle} ")
                }
                withStyle(SpanStyle(color = Color(0xFFE11D74), fontWeight = FontWeight.ExtraBold)) {
                    append(otpDispatch.maskedPhone)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        // Blue-Neon-Bordered 6-Digit Animated OTP Input Container
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 2.dp,
                color = when {
                    isVerifiedSuccess -> NeonGreen
                    shakeTrigger > 0 && otpValue.text.isNotEmpty() -> Color(0xFFEF4444).copy(alpha = 0.85f)
                    else -> NeonBlue.copy(alpha = blueBorderPulse)
                }
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = shakeOffset.value }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFE6F0FF),
                    border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFF0A43B5),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                BasicTextField(
                    value = otpValue,
                    onValueChange = onOtpChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    cursorBrush = SolidColor(Color.Transparent),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("otp_code_input"),
                    decorationBox = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val digits = otpValue.text
                            val activeSlot = digits.length.coerceAtMost(5)
                            for (idx in 0 until 6) {
                                val ch = digits.getOrNull(idx)
                                val isActiveSlot = idx == activeSlot && digits.length < 6
                                val isFilled = ch != null
                                val popScale by animateFloatAsState(
                                    targetValue = if (isFilled) 1.04f else 1.0f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "otp_digit_pop_$idx"
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .scale(popScale)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isVerifiedSuccess -> Color(0xFFDCFCE7)
                                                isFilled -> Color(0xFFF0F6FF)
                                                else -> Color(0xFFF8FAFC)
                                            }
                                        )
                                        .border(
                                            width = if (isActiveSlot || isFilled) 1.5.dp else 1.dp,
                                            color = when {
                                                isVerifiedSuccess -> Color(0xFF16A34A)
                                                isActiveSlot -> Color(0xFF1D4ED8)
                                                isFilled -> NeonBlue
                                                else -> Color(0xFFD0DCF0)
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Text(
                                        text = ch?.toString() ?: "•",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isFilled) Color(0xFF061A4C) else Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }

        // 3D Blue Verify OTP & Continue Button
        VerifyOtpRomanticButton(
            text = authStrings.verifyAndContinueButton,
            isBusy = isBusy,
            isSuccess = isVerifiedSuccess,
            onClick = onVerify,
            modifier = Modifier.testTag("verify_otp_button")
        )

        // Change Mobile Number Pill Button + Resend OTP
        Surface(
            onClick = onChangeDetails,
            shape = RoundedCornerShape(26.dp),
            color = Color.White.copy(alpha = 0.94f),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    listOf(NeonBlue.copy(alpha = 0.8f), NeonPurple.copy(alpha = 0.72f))
                )
            ),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .heightIn(min = 48.dp)
                .testTag("otp_edit_details_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = Color(0xFF0A2E8A),
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { translationX = arrowSlide }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = authStrings.changeMobileButton,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A2E8A)
                )
            }
        }

        TextButton(
            onClick = onResend,
            enabled = !isBusy,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("otp_resend_button")
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = navyMid,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = authStrings.resendOtpButton,
                fontWeight = FontWeight.Bold,
                color = navyMid
            )
        }

        RomanticPrivacyNoticePill(text = authStrings.privacyNoticeAccurate)
    }
}

@Composable
private fun VerifyOtpRomanticButton(
    text: String,
    isBusy: Boolean,
    isSuccess: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "verify_btn_scale"
    )
    val transition = rememberInfiniteTransition(label = "verify_btn_shimmer")
    val sweep by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "verify_btn_sweep"
    )

    Surface(
        onClick = onClick,
        enabled = !isBusy,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.horizontalGradient(
                listOf(NeonGold.copy(alpha = 0.9f), Color.White, NeonBlue.copy(alpha = 0.85f))
            )
        ),
        shadowElevation = 8.dp,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0A47C4), Color(0xFF0077FF), Color(0xFF082E8A))
                    )
                )
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        (sweep - 0.14f).coerceIn(0f, 1f) to Color.Transparent,
                        sweep.coerceIn(0f, 1f) to Color.White.copy(alpha = 0.25f),
                        (sweep + 0.14f).coerceIn(0f, 1f) to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedGreenVerifiedShield(
                    isSuccess = isSuccess,
                    modifier = Modifier.size(34.dp)
                )

                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                if (isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(26.dp)
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF0A39A8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RomanticPrivacyNoticePill(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFFE7F2).copy(alpha = 0.90f),
        border = BorderStroke(1.2.dp, NeonPinkSoft.copy(alpha = 0.75f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            AnimatedGoldenLockBadge(modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoyalGoldButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingArrow: Boolean = false
) {
    val navyDeep = Color(0xFF061A4C)
    val navyMid = Color(0xFF1340A6)
    val goldAccent = Color(0xFFF7C331)

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.5.dp, if (enabled) goldAccent else goldAccent.copy(alpha = 0.4f)),
        shadowElevation = if (enabled) 5.dp else 0.dp,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = if (enabled) {
                            listOf(navyDeep, navyMid, navyDeep)
                        } else {
                            listOf(navyDeep.copy(alpha = 0.5f), navyMid.copy(alpha = 0.5f))
                        }
                    )
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (trailingArrow) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
