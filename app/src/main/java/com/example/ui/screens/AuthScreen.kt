package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BrandingSettingsEntity
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.data.repository.OtpDispatch
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.CollegeCrestLogo
import com.example.util.BrandConstants
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
import com.example.util.NumericInputGuard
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
    var regFullName by remember { mutableStateOf(TextFieldValue("")) }
    var regMobile by remember { mutableStateOf(TextFieldValue("")) }
    var regDob by remember { mutableStateOf(TextFieldValue("")) }

    val loginMobileGuard = remember { NumericInputGuard(maxLength = 15) }
    val regMobileGuard = remember { NumericInputGuard(maxLength = 15) }
    val regDobGuard = remember { NumericInputGuard(maxLength = 10, allowDateSeparators = true) }
    val otpGuard = remember { NumericInputGuard(maxLength = 6) }

    // Default academic assignment (customizable anytime inside Profile Settings)
    val defaultCourseId = catalog.courses.firstOrNull()?.id ?: "course_ba"
    val defaultUnivId = catalog.universities.firstOrNull { it.courseId == defaultCourseId }?.id
        ?: catalog.universities.firstOrNull()?.id ?: "univ_cu_ba"
    val defaultSemId = catalog.semesters.firstOrNull { it.universityId == defaultUnivId }?.id
        ?: catalog.semesters.firstOrNull()?.id ?: "sem_cu_ba_1"

    // OTP challenge state
    var pendingOtp by remember { mutableStateOf<OtpDispatch?>(null) }
    var otpTarget by remember { mutableStateOf<OtpFlowTarget?>(null) }
    var otpInput by remember { mutableStateOf(TextFieldValue("")) }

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
    val softIceSurface = Color(0xFFF2F7FF)
    val inputBorder = Color(0xFFC8DBF6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FF))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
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
                // Top Campus Hero Header + Overlapping Crest Logo + Language Selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                ) {
                    // Campus Hero Photo with bright academic blue-sky gradient
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    ) {
                        CollegeBannerImage(
                            bannerPath = branding.bannerImagePath,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x880B3B8C),
                                            Color(0x551256B8),
                                            Color(0xCC061A4C)
                                        )
                                    )
                                )
                        )
                    }

                    // Top Navigation Row (Back button on Register/Admin + Language Dropdown Pill)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (mode != AuthScreenMode.STUDENT_LOGIN || pendingOtp != null) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.94f),
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(42.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (pendingOtp != null) {
                                            pendingOtp = null
                                            otpTarget = null
                                            otpInput = TextFieldValue("")
                                            otpGuard.reset()
                                            feedbackError = null
                                        } else {
                                            mode = AuthScreenMode.STUDENT_LOGIN
                                            feedbackError = null
                                            feedbackSuccess = null
                                        }
                                    },
                                    modifier = Modifier.testTag("auth_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = navyDeep
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.size(42.dp))
                        }

                        // Top-right Language Selector Pill (EN / বাং / हिं)
                        Box {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White.copy(alpha = 0.95f),
                                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.8f)),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .clickable { showLanguageMenu = true }
                                    .testTag("auth_language_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = strings.languageLabel,
                                        tint = navyDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = when (currentLanguage) {
                                            AppLanguage.ENGLISH -> "EN"
                                            AppLanguage.BENGALI -> "বাংলা"
                                            AppLanguage.HINDI -> "हिन्दी"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = navyDeep
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = navyDeep,
                                        modifier = Modifier.size(18.dp)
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

                    // Curved White Transition Arch behind Crest
                    Surface(
                        color = Color(0xFFF5F8FF),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .align(Alignment.BottomCenter)
                    ) {}

                    // Centered College Crest Logo overlapping Hero & Curved Card
                    if (branding.showOnAuth) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .shadow(10.dp, CircleShape)
                        ) {
                            CollegeCrestLogo(
                                logoPath = branding.activeLogoPath,
                                size = 112.dp,
                                showGoldRing = true,
                                modifier = Modifier.testTag(
                                    if (mode == AuthScreenMode.STUDENT_REGISTER) "register_logo" else "login_logo"
                                )
                            )
                        }
                    }
                }

                // College Title & Royal Navy ENVS / AEC® Gold-Trimmed Pill Banner
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = BrandConstants.COLLEGE_NAME,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = navyDeep,
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.5.dp, goldAccent),
                        shadowElevation = 4.dp,
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth(0.92f)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(navyDeep, navyMid, navyDeep)
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = BrandConstants.PLATFORM_TITLE,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = goldAccent,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "— ${BrandConstants.MOTTO} —",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Content Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Friendly Error / Success Banners
                    AnimatedVisibility(visible = feedbackError != null) {
                        Surface(
                            color = Color(0xFFFFEFEF),
                            border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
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
                            border = BorderStroke(1.dp, Color(0xFF0E7C5B).copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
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
                        // OTP VERIFICATION STEP
                        OtpVerificationCard(
                            otpDispatch = activeOtp,
                            otpValue = otpInput,
                            onOtpChange = { updated ->
                                otpInput = otpGuard.sanitize(otpInput, updated)
                                feedbackError = null
                            },
                            isBusy = isBusy,
                            onVerify = {
                                feedbackError = null
                                when (activeTarget) {
                                    OtpFlowTarget.LOGIN -> {
                                        viewModel.verifyStudentLoginOtp(
                                            challengeId = activeOtp.challengeId,
                                            otp = otpInput.text,
                                            mobileNumber = loginMobile.text,
                                            language = currentLanguage
                                        ) { res ->
                                            if (res.isFailure) {
                                                feedbackError = res.exceptionOrNull()?.message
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
                                            courseId = defaultCourseId,
                                            universityId = defaultUnivId,
                                            semesterId = defaultSemId,
                                            language = currentLanguage
                                        ) { res ->
                                            if (res.isFailure) {
                                                feedbackError = res.exceptionOrNull()?.message
                                            }
                                        }
                                    }
                                }
                            },
                            onResend = {
                                feedbackError = null
                                otpInput = TextFieldValue("")
                                otpGuard.reset()
                                when (activeTarget) {
                                    OtpFlowTarget.LOGIN -> {
                                        viewModel.requestStudentLoginOtp(loginMobile.text, currentLanguage) { res ->
                                            res.onSuccess { pendingOtp = it }
                                                .onFailure { feedbackError = it.message }
                                        }
                                    }
                                    OtpFlowTarget.REGISTER -> {
                                        viewModel.requestStudentRegistrationOtp(regFullName.text, regMobile.text, regDob.text, currentLanguage) { res ->
                                            res.onSuccess { pendingOtp = it }
                                                .onFailure { feedbackError = it.message }
                                        }
                                    }
                                }
                            },
                            onChangeDetails = {
                                pendingOtp = null
                                otpTarget = null
                                otpInput = TextFieldValue("")
                                otpGuard.reset()
                                feedbackError = null
                            }
                        )
                    } else {
                        AnimatedContent(targetState = mode, label = "auth_mode_transition") { currentMode ->
                            when (currentMode) {
                                AuthScreenMode.STUDENT_LOGIN -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = authStrings.welcomeBackTitle,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = navyDeep,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = authStrings.loginSubtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF284273),
                                            textAlign = TextAlign.Center
                                        )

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
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = Color.White,
                                                focusedBorderColor = navyMid,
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
                                                    }.onFailure { err ->
                                                        feedbackError = err.message
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag("login_submit_button")
                                        )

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

                                        // New Student? Register Now ->
                                        Surface(
                                            color = Color(0xFFE9F1FF),
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, inputBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable {
                                                    mode = AuthScreenMode.STUDENT_REGISTER
                                                    feedbackError = null
                                                    feedbackSuccess = null
                                                }
                                                .testTag("switch_to_register_button")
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

                                        TextButton(
                                            onClick = {
                                                mode = AuthScreenMode.ADMIN_PORTAL
                                                feedbackError = null
                                                feedbackSuccess = null
                                            },
                                            modifier = Modifier.testTag("open_admin_portal_button")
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
                                        // Navy & Gold Pill Header: Student Registration
                                        Surface(
                                            shape = RoundedCornerShape(24.dp),
                                            border = BorderStroke(1.5.dp, goldAccent),
                                            shadowElevation = 3.dp,
                                            color = Color.Transparent
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            colors = listOf(navyDeep, navyMid)
                                                        )
                                                    )
                                                    .padding(horizontal = 22.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PersonAdd,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = authStrings.registrationBadgeTitle,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }

                                        Text(
                                            text = authStrings.registrationSubtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF284273),
                                            fontWeight = FontWeight.Medium
                                        )

                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color.White),
                                            shape = RoundedCornerShape(22.dp),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                            border = BorderStroke(1.dp, inputBorder.copy(alpha = 0.7f)),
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
                                                            }.onFailure { err ->
                                                                feedbackError = err.message
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("register_submit_button")
                                                )
                                            }
                                        }

                                        // Trust & Privacy Card
                                        Surface(
                                            color = Color(0xFFE9F1FF),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, inputBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    color = Color(0xFF1A56DB),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Default.VerifiedUser,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                                Column {
                                                    Text(
                                                        text = authStrings.trustNoticeLine1,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = navyDeep
                                                    )
                                                    Text(
                                                        text = authStrings.trustNoticeLine2,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color(0xFF334E7B)
                                                    )
                                                }
                                            }
                                        }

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
                                                    mode = AuthScreenMode.STUDENT_LOGIN
                                                    feedbackError = null
                                                    feedbackSuccess = null
                                                },
                                                modifier = Modifier.testTag("switch_to_login_button")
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
                                                    modifier = Modifier.fillMaxWidth().testTag("admin_setup_name")
                                                )
                                                OutlinedTextField(
                                                    value = adminEmail,
                                                    onValueChange = { adminEmail = it },
                                                    label = { Text("Admin Email") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth().testTag("admin_setup_email")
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
                                                    modifier = Modifier.fillMaxWidth().testTag("admin_setup_password")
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
                                                            universityId = defaultUnivId,
                                                            semesterId = defaultSemId,
                                                            language = currentLanguage
                                                        ) { res ->
                                                            if (res.isFailure) feedbackError = res.exceptionOrNull()?.message
                                                        }
                                                    },
                                                    enabled = !isBusy,
                                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("claim_admin_button")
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
                                                    modifier = Modifier.fillMaxWidth().testTag("admin_login_identifier")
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
                                                    modifier = Modifier.fillMaxWidth().testTag("admin_login_password")
                                                )
                                                Button(
                                                    onClick = {
                                                        feedbackError = null
                                                        viewModel.login(adminIdentifier, adminPassword, UserRole.SUPER_ADMIN) { res ->
                                                            if (res.isFailure) feedbackError = res.exceptionOrNull()?.message
                                                        }
                                                    },
                                                    enabled = !isBusy,
                                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_login_button")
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

                // Bottom Curved Royal Navy & Gold Footer Banner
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
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (mode == AuthScreenMode.STUDENT_REGISTER) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "— ${BrandConstants.COLLEGE_NAME} —",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = BrandConstants.PLATFORM_TITLE,
                                style = MaterialTheme.typography.titleMedium,
                                color = goldAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = BrandConstants.MOTTO,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDCEBFF)
                            )
                        }
                    } else {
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
private fun OtpVerificationCard(
    otpDispatch: OtpDispatch,
    otpValue: TextFieldValue,
    onOtpChange: (TextFieldValue) -> Unit,
    isBusy: Boolean,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onChangeDetails: () -> Unit
) {
    val authStrings = LocalAuthStrings.current
    val navyDeep = Color(0xFF061A4C)
    val navyMid = Color(0xFF10358B)
    val goldAccent = Color(0xFFF7C331)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth().testTag("otp_verification_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = Color(0xFFEAF2FF),
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Sms,
                        contentDescription = null,
                        tint = navyMid,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Text(
                text = authStrings.otpStepTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = navyDeep,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${authStrings.otpStepSubtitle} ${otpDispatch.maskedPhone}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF334E7B),
                textAlign = TextAlign.Center
            )

            // Local device OTP delivery banner (used when offline / no external SMS gateway)
            Surface(
                color = Color(0xFFFFF8E1),
                border = BorderStroke(1.dp, goldAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("local_otp_preview_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MarkEmailRead,
                        contentDescription = null,
                        tint = navyDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${authStrings.localOtpBannerPrefix}: ${otpDispatch.localVerificationCode}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = navyDeep
                    )
                }
            }

            OutlinedTextField(
                value = otpValue,
                onValueChange = onOtpChange,
                label = { Text(authStrings.enterOtpHint) },
                leadingIcon = {
                    Icon(Icons.Default.Pin, contentDescription = null, tint = navyMid)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("otp_code_input")
            )

            RoyalGoldButton(
                text = authStrings.verifyAndContinueButton,
                icon = Icons.Default.VerifiedUser,
                enabled = !isBusy && otpValue.text.length == 6,
                onClick = onVerify,
                modifier = Modifier.testTag("verify_otp_button")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = onChangeDetails,
                    modifier = Modifier.testTag("otp_edit_details_button")
                ) {
                    Text(authStrings.changeDetailsButton, color = Color(0xFF334E7B))
                }
                TextButton(
                    onClick = onResend,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("otp_resend_button")
                ) {
                    Text(authStrings.resendOtpButton, fontWeight = FontWeight.Bold, color = navyMid)
                }
            }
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
