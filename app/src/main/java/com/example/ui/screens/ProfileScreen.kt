package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.repository.OtpDispatch
import com.example.security.SecurityUtils
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.CloudSyncCard
import com.example.ui.components.BrandAboutCard
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.ResponsiveContentFrame
import com.example.ui.components.RoyalNavyCurvedTopBar
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.util.BrandConstants
import com.example.util.ImageBrandingUtils
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
import com.example.util.NumericInputGuard
import com.example.util.privacyStringsFor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ProfileScreen(
    user: UserEntity,
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    branding: BrandingSettingsEntity,
    currentLanguage: AppLanguage,
    isDarkMode: Boolean,
    viewModel: ScholarViewModel,
    preferences: AppPreferences = AppPreferences(),
    creatorProfile: CreatorProfileEntity = CreatorProfileEntity(),
    onNavigateToBookmarks: () -> Unit,
    onNavigateToResults: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onOpenAboutCreator: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAchievements: () -> Unit = {},
    onOpenNoticeBoard: () -> Unit = {},
    onOpenPyqPapers: () -> Unit = {},
    onOpenVerifyCertificate: () -> Unit = {},
    onOpenCloudAdmin: (() -> Unit)? = null,
    onBackToHome: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val authStrings = LocalAuthStrings.current
    val pStrings = remember(currentLanguage) { privacyStringsFor(currentLanguage) }
    val context = LocalContext.current

    var showProfileEditDialog by remember { mutableStateOf(false) }
    var showAcademicEditorDialog by remember { mutableStateOf(false) }
    var showAccountSecurityDialog by remember { mutableStateOf(false) }
    var showAboutEnvsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showLanguageSelector by remember { mutableStateOf(false) }
    var showChangeHistoryDialog by remember { mutableStateOf(false) }
    var pendingAvatarUri by remember { mutableStateOf<Uri?>(null) }
    var revealDob by remember(user.id) { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingAvatarUri = uri
        }
    }

    val userState = catalog.states.find { it.id == user.stateId }
    val userCourse = catalog.courses.find { it.id == user.courseId }
    val userUniversity = catalog.universities.find { it.id == user.universityId }
    val userCollege = catalog.colleges.find { it.id == user.collegeId }
    val userSession = catalog.academicSessions.find { it.id == user.academicSessionId }
    val userSemester = catalog.semesters.find { it.id == user.semesterId }
    val totalChapters = catalog.approvedChapters.size.coerceAtLeast(1)
    val progressPct = ((student.completions.size.toFloat() / totalChapters) * 100f).toInt().coerceIn(0, 100)
    val validCertCount = remember(student.certificates) { student.certificates.count { it.status == "VALID" } }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val regDateText = remember(user.registrationDate, user.createdAt) {
        val ts = if (user.registrationDate > 0L) user.registrationDate else user.createdAt
        dateFormatter.format(Date(ts))
    }
    val lastLoginText = remember(user.lastLoginDate, user.createdAt) {
        val ts = if (user.lastLoginDate > 0L) user.lastLoginDate else user.createdAt
        dateFormatter.format(Date(ts))
    }
    val displayStudentId = user.studentId.ifBlank { user.id.uppercase() }
    val academicLine = listOfNotNull(userCourse?.code, userSemester?.title, userSession?.label)
        .joinToString(" • ")
        .ifBlank { "Student Curriculum" }
    val subjectLine = listOfNotNull(
        user.subjectName.takeIf { it.isNotBlank() },
        user.subjectCode.takeIf { it.isNotBlank() }?.let { "Code: $it" }
    ).joinToString(" • ")
    val pendingProfileRequests = remember(student.profileChangeRequests) {
        student.profileChangeRequests.filter { it.status == "PENDING" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EnvsBrandPalette.pageCanvas())
    ) {
        RoyalNavyCurvedTopBar(
            title = "My Profile",
            titleIcon = Icons.Default.AccountCircle,
            onBack = onBackToHome,
            backTestTag = "profile_back_button"
        ) {
            if (branding.showOnProfile) {
                CollegeCrestLogo(
                    logoPath = branding.activeLogoPath,
                    size = 34.dp,
                    showGoldRing = true,
                    modifier = Modifier.testTag("profile_branding_icon")
                )
            }
            val reducedMotion = rememberPrefersReducedMotion()
            val gearAngle = if (reducedMotion) 0f else {
                val gearInf = rememberInfiniteTransition(label = "profile_gear_inf")
                gearInf.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 12000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "profile_gear_angle"
                ).value
            }
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = CircleShape,
                border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.65f)),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = { showNotificationsDialog = true },
                    modifier = Modifier.testTag("profile_settings_gear")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Notification and app settings",
                        tint = Color(0xFFFFF4C2),
                        modifier = Modifier.graphicsLayer { rotationZ = gearAngle }
                    )
                }
            }
        }

        ResponsiveContentFrame(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Identity Card (Mockup: Circular Editable Avatar + Verified Check + Campus Backdrop)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_identity_card")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 128.dp)
                        ) {
                            // Subtle right-aligned campus backdrop matching mockup
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            ) {
                                CollegeBannerImage(
                                    bannerPath = branding.bannerImagePath,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.55f)
                                        .align(Alignment.CenterEnd)
                                        .alpha(0.24f)
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.surface,
                                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.BottomEnd,
                                    modifier = Modifier
                                        .clickable {
                                            avatarPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                ) {
                                    UserAvatarBadge(
                                        avatarPath = user.avatarPath,
                                        fallbackText = user.fullName,
                                        size = 86.dp
                                    )
                                    Surface(
                                        color = EnvsBrandPalette.NavyMid,
                                        contentColor = Color.White,
                                        shape = CircleShape,
                                        border = BorderStroke(1.5.dp, EnvsBrandPalette.GoldBright),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(32.dp)
                                            .clickable {
                                                avatarPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("profile_edit_avatar_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.CameraAlt,
                                                contentDescription = "Change profile photo",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = user.fullName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EnvsBrandPalette.headlineOnSurface(),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f, fill = false)
                                                .testTag("profile_student_name")
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Verified student profile",
                                            tint = Color(0xFF1A73E8),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Surface(
                                        color = EnvsBrandPalette.NavyDeep,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.75f)),
                                        modifier = Modifier.clickable { showProfileEditDialog = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Badge,
                                                contentDescription = null,
                                                tint = EnvsBrandPalette.GoldBright,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${authStrings.studentIdLabel}: $displayStudentId",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.testTag("profile_student_id_badge")
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color(0xFFEFF6FF),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                                        modifier = Modifier.clickable { showProfileEditDialog = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Tag,
                                                contentDescription = null,
                                                tint = Color(0xFF1D4ED8),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (user.subjectCode.isNotBlank()) "Subject Code: ${user.subjectCode}" else "+ Add Subject Code",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF1E3A8A),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.testTag("profile_subject_code_badge")
                                            )
                                        }
                                    }

                                    Text(
                                        text = academicLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (subjectLine.isNotBlank()) {
                                        Text(
                                            text = subjectLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EnvsBrandPalette.NavyMid,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("profile_subject_badge")
                                        )
                                    }
                                    if (userCollege != null) {
                                        Text(
                                            text = userCollege.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val univStateLine = listOfNotNull(
                                        userUniversity?.name?.takeIf { it.isNotBlank() },
                                        userState?.name?.takeIf { it.isNotBlank() }
                                    ).joinToString(" • ")
                                    if (univStateLine.isNotBlank()) {
                                        Text(
                                            text = univStateLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (user.institutionStatus == "PENDING_VERIFICATION") {
                                        Surface(
                                            color = Color(0xFFFFFBEB),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Color(0xFFFCD34D))
                                        ) {
                                            Text(
                                                text = "Pending Verification",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF92400E),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { showAcademicEditorDialog = true },
                                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_edit_academic_button")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit Academic Details", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        if (pendingProfileRequests.isNotEmpty()) {
                            Surface(
                                color = Color(0xFFFFF8E1),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .testTag("profile_pending_approval_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.HourglassTop,
                                        contentDescription = null,
                                        tint = Color(0xFFB56E00),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    val latestReq = pendingProfileRequests.first()
                                    Text(
                                        text = "Pending Super Admin Verification: ID ${latestReq.requestedStudentId}" +
                                            if (latestReq.requestedSubjectCode.isNotBlank()) " • ${latestReq.requestedSubjectCode}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF5D3A00),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                        // Account dates & status summary row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    authStrings.registrationDateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(regDateText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    authStrings.lastLoginDateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(lastLoginText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    authStrings.accountStatusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (user.isActive && user.accountStatus == "ACTIVE") {
                                        authStrings.accountActiveStatus
                                    } else {
                                        user.accountStatus
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0E7C5B)
                                )
                            }
                        }
                    }
                }

                // Mockup Side-by-Side Contact & Private DOB Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Verified Mobile Number Pill
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color(0xFFE8F0FE),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Call,
                                        contentDescription = authStrings.mobileNumberLabel,
                                        tint = EnvsBrandPalette.NavyMid,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Mobile",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (user.isPhoneVerified) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = authStrings.phoneVerifiedBadge,
                                            tint = Color(0xFF0E7C5B),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = user.phone ?: user.email ?: "Not set",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("profile_mobile_value")
                                )
                            }
                        }
                    }

                    // Private DOB Pill (Masked by default)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { revealDob = !revealDob }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = Color(0xFFFFF4D6),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = authStrings.dobLabel,
                                        tint = EnvsBrandPalette.GoldRich,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${authStrings.dobLabel} (${authStrings.dobPrivateBadge})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (revealDob) {
                                        user.dateOfBirth.ifBlank { "Not set" }
                                    } else {
                                        SecurityUtils.maskDob(user.dateOfBirth)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("profile_dob_value")
                                )
                            }
                            IconButton(
                                onClick = { revealDob = !revealDob },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("toggle_dob_visibility")
                            ) {
                                Icon(
                                    imageVector = if (revealDob) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (revealDob) authStrings.hideDobAction else authStrings.showDobAction,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Real Learning Progress & Activity Stats Strip
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            iconTint = EnvsBrandPalette.NavyMid,
                            value = student.completions.size.toString(),
                            label = "Chapters",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatItem(
                            icon = Icons.Default.Assessment,
                            iconTint = Color(0xFF0E7C5B),
                            value = student.attempts.size.toString(),
                            label = "Tests",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatItem(
                            icon = Icons.Default.CheckCircle,
                            iconTint = Color(0xFF1E8E3E),
                            value = "$progressPct%",
                            label = "Progress",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatItem(
                            icon = Icons.Default.WorkspacePremium,
                            iconTint = EnvsBrandPalette.GoldRich,
                            value = validCertCount.toString(),
                            label = "Certificates",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (onOpenCloudAdmin != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF071D4E)),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, EnvsBrandPalette.GoldBright),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCloudAdmin() }
                            .testTag("profile_open_cloud_admin_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EnvsBrandPalette.GoldBright,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Open Admin Dashboard",
                                        tint = Color(0xFF071D4E),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (currentLanguage.code == "bn") "অ্যাডমিন ড্যাশবোর্ড (সব ইউজার ও ₹20 ফি)" else "Admin Dashboard (All Users & ₹20 Fees)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (currentLanguage.code == "bn") "ইউজার ডিটেইলস, UTR ও ৬ সংখ্যার কোড পাঠান" else "View live users, UTR proofs & send 6-digit codes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFF4C2)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = EnvsBrandPalette.GoldBright
                            )
                        }
                    }
                }

                CloudSyncCard(
                    localUser = user,
                    bookmarks = student.bookmarks,
                    courseCode = userCourse?.code ?: "",
                    semesterTitle = userSemester?.title ?: "",
                    languageCode = currentLanguage.code
                )

                // Mockup Primary Account & Settings Menu (Covers all 9 required options cleanly)
                val reducedMotionSettings = rememberPrefersReducedMotion()
                val settingsHdrSpin = if (reducedMotionSettings) 0f else {
                    val settingsHdrInf = rememberInfiniteTransition(label = "settings_hdr_inf")
                    settingsHdrInf.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 9000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "settings_hdr_spin"
                    ).value
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(
                            listOf(
                                EnvsBrandPalette.GoldBright.copy(alpha = 0.72f),
                                Color(0xFFFF7EC3).copy(alpha = 0.55f),
                                Color(0xFF60A5FA).copy(alpha = 0.55f)
                            )
                        )
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0x33FFE57F),
                                            Color(0x2BFF9BD2),
                                            Color(0x2993C5FD)
                                        )
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EnvsBrandPalette.GoldBright,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = EnvsBrandPalette.NavyDeep,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer { rotationZ = settingsHdrSpin }
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Settings & Account",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Customize profile, theme, language & alerts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFEC4899),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        HorizontalDivider(color = EnvsBrandPalette.GoldBright.copy(alpha = 0.28f))
                        ProfileMenuRow(
                            icon = Icons.Default.CameraAlt,
                            iconTint = Color(0xFFEC4899),
                            title = "Change Profile Photo (DP)",
                            subtitle = "Upload, crop & update your own profile picture",
                            onClick = {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("profile_change_dp_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.ManageAccounts,
                            iconTint = Color(0xFF1967D2),
                            title = authStrings.editProfileOption,
                            subtitle = "Add or edit name, Student ID, Subject Code, course, semester & details",
                            onClick = { showProfileEditDialog = true },
                            modifier = Modifier.testTag("profile_edit_button")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.ManageHistory,
                            iconTint = Color(0xFF0E7C5B),
                            title = "Profile Change History (${student.profileChangeLogs.size})",
                            subtitle = if (pendingProfileRequests.isNotEmpty()) {
                                "${pendingProfileRequests.size} verification request pending Super Admin review"
                            } else {
                                "Audit log of profile & verification updates"
                            },
                            onClick = { showChangeHistoryDialog = true },
                            modifier = Modifier.testTag("profile_change_history_button")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.Security,
                            iconTint = Color(0xFF0A2E73),
                            title = authStrings.accountSecurityOption,
                            subtitle = "Session protection, DOB privacy & security alerts",
                            onClick = { showAccountSecurityDialog = true },
                            modifier = Modifier.testTag("profile_account_security_button")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.EmojiEvents,
                            iconTint = EnvsBrandPalette.GoldRich,
                            title = "My Certificates ($validCertCount)",
                            subtitle = "Verified academic certificates & XP",
                            onClick = onOpenAchievements,
                            modifier = Modifier.testTag("profile_achievements_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.Info,
                            iconTint = Color(0xFF1967D2),
                            title = "About ${BrandConstants.PLATFORM_TITLE}",
                            subtitle = "${BrandConstants.COLLEGE_NAME} • Creator & Mission",
                            onClick = { showAboutEnvsDialog = true },
                            modifier = Modifier.testTag("profile_about_envs_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.VerifiedUser,
                            iconTint = Color(0xFF0E7C5B),
                            title = pStrings.pageTitle,
                            subtitle = "Data protection, uploads privacy & deletion controls",
                            onClick = onOpenPrivacy,
                            modifier = Modifier.testTag("profile_privacy_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            iconTint = Color(0xFF5634A8),
                            title = "Help & Support",
                            subtitle = "Contact college study team or report an issue",
                            onClick = { showSupportDialog = true },
                            modifier = Modifier.testTag("profile_help_support_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        // Language Settings Row + Expandable Native Selector
                        ProfileMenuRow(
                            icon = Icons.Default.Language,
                            iconTint = Color(0xFF0A2E73),
                            title = strings.languageLabel,
                            subtitle = "Current: ${currentLanguage.nativeLabel}",
                            onClick = { showLanguageSelector = !showLanguageSelector },
                            modifier = Modifier.testTag("profile_language_row")
                        )
                        AnimatedVisibility(visible = showLanguageSelector) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 52.dp, end = 16.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = currentLanguage == lang,
                                        onClick = { viewModel.setLanguage(lang) },
                                        label = { Text(lang.nativeLabel) },
                                        modifier = Modifier.testTag("profile_lang_${lang.code}")
                                    )
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        ProfileMenuRow(
                            icon = Icons.Default.NotificationsActive,
                            iconTint = Color(0xFFD96B00),
                            title = "Notification Settings",
                            subtitle = "Study alerts, test reminders & upload approvals",
                            onClick = { showNotificationsDialog = true },
                            modifier = Modifier.testTag("profile_notifications_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        // Dark Mode Switch Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.DarkMode,
                                contentDescription = strings.darkMode,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.darkMode, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    if (isDarkMode) "Dark theme enabled" else "Light theme enabled",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isDarkMode,
                                onCheckedChange = { viewModel.setDarkMode(it) },
                                modifier = Modifier.testTag("dark_mode_switch")
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        // Logout Row inside menu matching mockup
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.logout() }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("logout_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = strings.logout,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = strings.logout,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Quick Academic Access Card (Bookmarks, Results, History, PYQs, Notices, Verify Cert)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Default.Bookmark,
                            iconTint = Color(0xFFD99800),
                            title = "My Bookmarks (${student.bookmarks.size})",
                            onClick = onNavigateToBookmarks,
                            modifier = Modifier.testTag("profile_bookmarks_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileMenuRow(
                            icon = Icons.Default.FactCheck,
                            iconTint = Color(0xFF0E7C5B),
                            title = "My Results (${student.attempts.size})",
                            onClick = onNavigateToResults,
                            modifier = Modifier.testTag("profile_results_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileMenuRow(
                            icon = Icons.Default.History,
                            iconTint = Color(0xFF1967D2),
                            title = "My History (${student.history.size})",
                            onClick = onNavigateToHistory,
                            modifier = Modifier.testTag("profile_history_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileMenuRow(
                            icon = Icons.Default.HistoryEdu,
                            iconTint = Color(0xFF0A2E73),
                            title = "Previous Year Question Papers (${catalog.previousYearPapers.size})",
                            onClick = onOpenPyqPapers,
                            modifier = Modifier.testTag("profile_pyq_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileMenuRow(
                            icon = Icons.Default.Campaign,
                            iconTint = Color(0xFFD93025),
                            title = "College Notice Board (${catalog.collegeNotices.size})",
                            onClick = onOpenNoticeBoard,
                            modifier = Modifier.testTag("profile_notices_row")
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileMenuRow(
                            icon = Icons.Default.QrCodeScanner,
                            iconTint = Color(0xFF0E7C5B),
                            title = "Verify Certificate Authenticity",
                            onClick = onOpenVerifyCertificate,
                            modifier = Modifier.testTag("profile_verify_cert_row")
                        )
                    }
                }

                // Official Brand & Non-Endorsement Notice Card
                BrandAboutCard(branding = branding)
            }
        }
    }

    if (showAcademicEditorDialog) {
        com.example.ui.components.StudentAcademicDetailsEditorDialog(
            user = user,
            catalog = catalog,
            currentLanguage = currentLanguage,
            onDismiss = { showAcademicEditorDialog = false },
            onSave = { stId, uId, cId, crId, sessId, semId, subIds, subSummary, lang ->
                viewModel.updateStudentAcademicDetails(
                    stateId = stId,
                    universityId = uId,
                    collegeId = cId,
                    courseId = crId,
                    academicSessionId = sessId,
                    semesterId = semId,
                    selectedSubjectIds = subIds,
                    subjectSummaryName = subSummary,
                    preferredLanguage = lang
                ) {
                    showAcademicEditorDialog = false
                }
            }
        )
    }

    if (showProfileEditDialog) {
        SecureProfileEditDialog(
            user = user,
            catalog = catalog,
            currentLanguage = currentLanguage,
            viewModel = viewModel,
            onLaunchPhotoPicker = {
                avatarPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { showProfileEditDialog = false }
        )
    }

    pendingAvatarUri?.let { pickedUri ->
        AvatarCropRepositionDialog(
            imageUri = pickedUri,
            onSaveCropped = { zoom, offsetXFraction, offsetYFraction ->
                viewModel.cropAndSaveStudentAvatar(
                    context = context,
                    uri = pickedUri,
                    zoom = zoom,
                    offsetXFraction = offsetXFraction,
                    offsetYFraction = offsetYFraction
                ) { ok ->
                    if (ok) pendingAvatarUri = null
                }
            },
            onDismiss = { pendingAvatarUri = null }
        )
    }

    if (showChangeHistoryDialog) {
        ProfileChangeHistoryDialog(
            requests = student.profileChangeRequests,
            logs = student.profileChangeLogs,
            dateFormatter = dateFormatter,
            onDismiss = { showChangeHistoryDialog = false }
        )
    }

    if (showAccountSecurityDialog) {
        AccountSecurityDialog(
            user = user,
            pStrings = pStrings,
            currentLanguage = currentLanguage,
            viewModel = viewModel,
            onLoggedOut = {},
            onDismiss = { showAccountSecurityDialog = false }
        )
    }

    if (showNotificationsDialog) {
        NotificationPrefsDialog(
            preferences = preferences,
            pStrings = pStrings,
            viewModel = viewModel,
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showSupportDialog) {
        ContactSupportDialog(
            creator = creatorProfile,
            pStrings = pStrings,
            viewModel = viewModel,
            onDismiss = { showSupportDialog = false }
        )
    }

    if (showAboutEnvsDialog) {
        AlertDialog(
            onDismissRequest = { showAboutEnvsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 38.dp,
                        showGoldRing = true
                    )
                    Column {
                        Text(BrandConstants.PLATFORM_TITLE, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(BrandConstants.COLLEGE_NAME, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = creatorProfile.aboutText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = BrandConstants.DISCLAIMER_TEXT,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showAboutEnvsDialog = false
                            onOpenAboutCreator()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("About the Creator & Mission")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showAboutEnvsDialog = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecureProfileEditDialog(
    user: UserEntity,
    catalog: AcademicCatalogState,
    currentLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    onLaunchPhotoPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val authStrings = LocalAuthStrings.current

    var fullName by remember(user.id) { mutableStateOf(TextFieldValue(user.fullName, TextRange(user.fullName.length))) }
    var studentIdInput by remember(user.id) {
        val initId = user.studentId
        mutableStateOf(TextFieldValue(initId, TextRange(initId.length)))
    }
    var subjectName by remember(user.id) {
        mutableStateOf(TextFieldValue(user.subjectName, TextRange(user.subjectName.length)))
    }
    var subjectCode by remember(user.id) {
        mutableStateOf(TextFieldValue(user.subjectCode, TextRange(user.subjectCode.length)))
    }
    var phone by remember(user.id) {
        val initialPhone = user.phone.orEmpty()
        mutableStateOf(TextFieldValue(initialPhone, TextRange(initialPhone.length)))
    }
    var dob by remember(user.id) { mutableStateOf(TextFieldValue(user.dateOfBirth, TextRange(user.dateOfBirth.length))) }
    var dobPrivate by remember(user.id) { mutableStateOf(user.dobPrivate) }
    var verificationReason by remember { mutableStateOf("") }

    val phoneGuard = remember(user.id) { NumericInputGuard(maxLength = 15) }
    val dobGuard = remember(user.id) { NumericInputGuard(maxLength = 10, allowDateSeparators = true) }
    val otpGuard = remember(user.id) { NumericInputGuard(maxLength = 6) }

    var selectedCourseId by remember(user.id) { mutableStateOf(user.courseId) }
    val universities = remember(catalog.universities, selectedCourseId) {
        catalog.universities.filter { it.courseId == selectedCourseId }.ifEmpty { catalog.universities }
    }
    var selectedUniversityId by remember(user.id, universities) {
        mutableStateOf(user.universityId.takeIf { id -> universities.any { it.id == id } } ?: universities.firstOrNull()?.id.orEmpty())
    }
    val semesters = remember(catalog.semesters, selectedUniversityId) {
        catalog.semesters.filter { it.universityId == selectedUniversityId }.ifEmpty { catalog.semesters }
    }
    var selectedSemesterId by remember(user.id, semesters) {
        mutableStateOf(user.semesterId.takeIf { id -> semesters.any { it.id == id } } ?: semesters.firstOrNull()?.id.orEmpty())
    }

    var pendingOtp by remember { mutableStateOf<OtpDispatch?>(null) }
    var otpInput by remember { mutableStateOf(TextFieldValue("")) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showDobPicker by remember { mutableStateOf(false) }

    val currentPhoneNorm = SecurityUtils.normalizePhone(user.phone.orEmpty())
    val requestedPhoneNorm = SecurityUtils.normalizePhone(phone.text)
    val mobileChanged = requestedPhoneNorm != currentPhoneNorm
    val protectedChanged =
        studentIdInput.text.trim().uppercase() != user.studentId.trim().uppercase() ||
            subjectCode.text.trim().uppercase() != user.subjectCode.trim().uppercase() ||
            selectedCourseId != user.courseId ||
            selectedSemesterId != user.semesterId

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.ManageAccounts, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(authStrings.secureProfileEditTitle)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(visible = errorMsg != null) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (pendingOtp == null) {
                    // Profile Photo / DP row
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                UserAvatarBadge(
                                    avatarPath = user.avatarPath,
                                    fallbackText = user.fullName,
                                    size = 52.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Profile Photo / DP", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text("Upload, crop & reposition your DP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onLaunchPhotoPicker,
                                    modifier = Modifier.weight(1f).testTag("edit_profile_photo_btn")
                                ) {
                                    Text("Change DP")
                                }
                                if (!user.avatarPath.isNullOrBlank()) {
                                    TextButton(
                                        onClick = { viewModel.removeStudentAvatar() },
                                        modifier = Modifier.testTag("remove_profile_photo_btn")
                                    ) {
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMsg = null },
                        label = { Text(strings.fullName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name")
                    )

                    OutlinedTextField(
                        value = studentIdInput,
                        onValueChange = { studentIdInput = it; errorMsg = null },
                        label = { Text(authStrings.studentIdLabel) },
                        placeholder = { Text("e.g., ENVS-2026-001") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_student_id")
                    )

                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it; errorMsg = null },
                        label = { Text("Subject Name") },
                        placeholder = { Text("e.g., Philosophy / Political Science / AEC English") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_subject_name")
                    )

                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it; errorMsg = null },
                        label = { Text("Subject Code") },
                        placeholder = { Text("e.g., CC-1 / Minor M-2 / SEC / IDC-1") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_subject_code")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { incoming ->
                            phone = phoneGuard.sanitize(phone, incoming)
                            errorMsg = null
                        },
                        label = {
                            Text(
                                if (mobileChanged) "${authStrings.mobileNumberLabel} (OTP Required)"
                                else authStrings.mobileNumberLabel
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone")
                    )

                    OutlinedTextField(
                        value = dob,
                        onValueChange = { incoming ->
                            dob = dobGuard.sanitize(dob, incoming)
                            errorMsg = null
                        },
                        label = { Text(authStrings.dobLabel) },
                        placeholder = { Text("DD/MM/YYYY") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = {
                            IconButton(onClick = { showDobPicker = true }) {
                                Icon(Icons.Default.DateRange, contentDescription = authStrings.selectDobHint)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_dob")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Keep Date of Birth Private", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("Masked on Profile screen by default", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = dobPrivate,
                            onCheckedChange = {
                                dobPrivate = it
                                viewModel.setDobPrivacy(it)
                            },
                            modifier = Modifier.testTag("edit_profile_dob_privacy_switch")
                        )
                    }

                    Text(strings.selectCourse, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        catalog.courses.forEach { c ->
                            FilterChip(
                                selected = selectedCourseId == c.id,
                                onClick = { selectedCourseId = c.id },
                                label = { Text(c.code) },
                                modifier = Modifier.testTag("edit_course_${c.id}")
                            )
                        }
                    }
                    Text(strings.selectUniversity, style = MaterialTheme.typography.labelMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        universities.forEach { u ->
                            FilterChip(
                                selected = selectedUniversityId == u.id,
                                onClick = { selectedUniversityId = u.id },
                                label = { Text(u.name) }
                            )
                        }
                    }
                    Text(strings.selectSemester, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        semesters.forEach { s ->
                            FilterChip(
                                selected = selectedSemesterId == s.id,
                                onClick = { selectedSemesterId = s.id },
                                label = { Text(s.title) },
                                modifier = Modifier.testTag("edit_semester_${s.id}")
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF6EE7B7))
                    ) {
                        Text(
                            text = "All your details (DP, Student ID, Subject Code, Course & Semester) save immediately.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF065F46),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    val otp = pendingOtp!!
                    Surface(
                        color = Color(0xFFFFF8E1),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFF7C331))
                    ) {
                        Text(
                            text = "${authStrings.localOtpBannerPrefix}: ${otp.localVerificationCode}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = "${authStrings.otpStepSubtitle} ${otp.maskedPhone}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { incoming ->
                            otpInput = otpGuard.sanitize(otpInput, incoming)
                            errorMsg = null
                        },
                        label = { Text(authStrings.enterOtpHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_otp_input")
                    )
                }
            }
        },
        confirmButton = {
            if (pendingOtp == null) {
                Button(
                    onClick = {
                        errorMsg = null
                        if (mobileChanged) {
                            viewModel.requestMobileChangeOtp(user.id, phone.text, currentLanguage) { res ->
                                res.onSuccess { dispatch ->
                                    pendingOtp = dispatch
                                    otpInput = TextFieldValue("")
                                    otpGuard.reset()
                                }.onFailure { errorMsg = it.message }
                            }
                        } else {
                            viewModel.applyStudentProfileChanges(
                                targetUserId = user.id,
                                newFullName = fullName.text,
                                newDob = dob.text,
                                newPhone = phone.text,
                                newSubjectName = subjectName.text,
                                newStudentId = studentIdInput.text,
                                newSubjectCode = subjectCode.text,
                                newCourseId = selectedCourseId,
                                newUniversityId = selectedUniversityId,
                                newSemesterId = selectedSemesterId,
                                reasonForProtectedChanges = verificationReason,
                                language = currentLanguage
                            ) { res ->
                                res.onSuccess { onDismiss() }
                                    .onFailure { errorMsg = it.message }
                            }
                        }
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text(
                        if (mobileChanged) authStrings.sendVerificationOtp else "Save Changes"
                    )
                }
            } else {
                Button(
                    onClick = {
                        val otp = pendingOtp ?: return@Button
                        viewModel.applyStudentProfileChanges(
                            targetUserId = user.id,
                            newFullName = fullName.text,
                            newDob = dob.text,
                            newPhone = phone.text,
                            newSubjectName = subjectName.text,
                            newStudentId = studentIdInput.text,
                            newSubjectCode = subjectCode.text,
                            newCourseId = selectedCourseId,
                            newUniversityId = selectedUniversityId,
                            newSemesterId = selectedSemesterId,
                            reasonForProtectedChanges = verificationReason,
                            mobileOtpChallengeId = otp.challengeId,
                            mobileOtpCode = otpInput.text,
                            language = currentLanguage
                        ) { res ->
                            res.onSuccess { onDismiss() }
                                .onFailure { errorMsg = it.message }
                        }
                    },
                    enabled = otpInput.text.length == 6,
                    modifier = Modifier.testTag("verify_save_profile_button")
                ) {
                    Text(authStrings.verifyAndSaveProfile)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (pendingOtp != null) {
                        pendingOtp = null
                        errorMsg = null
                    } else {
                        onDismiss()
                    }
                }
            ) { Text(if (pendingOtp != null) "Back" else "Cancel") }
        }
    )

    if (showDobPicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val datePickerState = rememberDatePickerState(yearRange = (currentYear - 100)..(currentYear - 12))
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
                            dob = TextFieldValue(formatted, TextRange(formatted.length))
                            dobGuard.reset()
                        }
                        showDobPicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDobPicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun AvatarCropRepositionDialog(
    imageUri: Uri,
    onSaveCropped: (zoom: Float, offsetXFraction: Float, offsetYFraction: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var previewBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var imageBitmap by remember(imageUri) { mutableStateOf<ImageBitmap?>(null) }
    var loadError by remember(imageUri) { mutableStateOf<String?>(null) }
    var zoom by remember(imageUri) { mutableFloatStateOf(1.1f) }
    var offsetXFraction by remember(imageUri) { mutableFloatStateOf(0f) }
    var offsetYFraction by remember(imageUri) { mutableFloatStateOf(0f) }
    var boxSize by remember { mutableStateOf(IntSize(1, 1)) }

    LaunchedEffect(imageUri) {
        loadError = null
        val res = ImageBrandingUtils.decodePreviewBitmap(context, imageUri, maxEdge = 1080)
        res.onSuccess { bmp ->
            previewBitmap = bmp
            imageBitmap = bmp.asImageBitmap()
        }.onFailure { err ->
            loadError = err.message ?: "Unable to preview selected photo."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Crop, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Preview & Crop Photo")
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Drag to reposition and use the slider to zoom your profile photo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0A1428))
                        .onSizeChanged { boxSize = it }
                        .pointerInput(imageUri, zoom) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val w = boxSize.width.coerceAtLeast(1).toFloat()
                                val h = boxSize.height.coerceAtLeast(1).toFloat()
                                offsetXFraction = (offsetXFraction + (dragAmount.x / (w * 0.45f))).coerceIn(-1f, 1f)
                                offsetYFraction = (offsetYFraction + (dragAmount.y / (h * 0.45f))).coerceIn(-1f, 1f)
                            }
                        }
                        .testTag("avatar_crop_viewport"),
                    contentAlignment = Alignment.Center
                ) {
                    val img = imageBitmap
                    val bmp = previewBitmap
                    if (loadError != null) {
                        Text(loadError.orEmpty(), color = Color.White, style = MaterialTheme.typography.bodySmall)
                    } else if (img == null || bmp == null) {
                        CircularProgressIndicator(color = EnvsBrandPalette.GoldBright)
                    } else {
                        val srcW = bmp.width.toFloat().coerceAtLeast(1f)
                        val srcH = bmp.height.toFloat().coerceAtLeast(1f)
                        val boxPx = boxSize.width.toFloat().coerceAtLeast(200f)
                        val baseScale = maxOf(boxPx / srcW, boxPx / srcH)
                        val drawnW = srcW * baseScale * zoom
                        val drawnH = srcH * baseScale * zoom
                        val maxShiftX = ((drawnW - boxPx) / 2f).coerceAtLeast(0f)
                        val maxShiftY = ((drawnH - boxPx) / 2f).coerceAtLeast(0f)

                        Image(
                            bitmap = img,
                            contentDescription = "Crop preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = offsetXFraction * maxShiftX
                                    translationY = offsetYFraction * maxShiftY
                                }
                        )
                    }

                    // Circular gold crop guide overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = EnvsBrandPalette.GoldBright,
                            radius = size.minDimension / 2f - 4.dp.toPx(),
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ZoomOut, contentDescription = null, modifier = Modifier.size(18.dp))
                    Slider(
                        value = zoom,
                        onValueChange = { zoom = it },
                        valueRange = 1f..3.5f,
                        modifier = Modifier.weight(1f).testTag("avatar_crop_zoom_slider")
                    )
                    Icon(Icons.Default.ZoomIn, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                TextButton(
                    onClick = {
                        zoom = 1.1f
                        offsetXFraction = 0f
                        offsetYFraction = 0f
                    }
                ) {
                    Text("Reset Position")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveCropped(zoom, offsetXFraction, offsetYFraction) },
                enabled = imageBitmap != null,
                modifier = Modifier.testTag("avatar_crop_save_button")
            ) {
                Text("Save Photo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ProfileChangeHistoryDialog(
    requests: List<ProfileChangeRequestEntity>,
    logs: List<ProfileChangeLogEntity>,
    dateFormatter: SimpleDateFormat,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.ManageHistory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Profile Change History")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (requests.isNotEmpty()) {
                    Text("Verification Requests", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    requests.forEach { req ->
                        val statusColor = when (req.status) {
                            "APPROVED" -> Color(0xFF0E7C5B)
                            "REJECTED" -> MaterialTheme.colorScheme.error
                            else -> Color(0xFFB56E00)
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(req.status, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = statusColor)
                                    Text(dateFormatter.format(Date(req.createdAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "ID: ${req.currentStudentId} -> ${req.requestedStudentId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (req.requestedSubjectCode != req.currentSubjectCode) {
                                    Text(
                                        text = "Subject Code: ${req.currentSubjectCode.ifBlank { "Unset" }} -> ${req.requestedSubjectCode}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (req.adminNote.isNotBlank()) {
                                    Text("Admin Note: ${req.adminNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                Text("Audit Log", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                if (logs.isEmpty()) {
                    Text(
                        "No profile changes recorded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    logs.forEach { entry ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(entry.changedField, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(entry.verificationType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(
                                    text = "${entry.oldValue} -> ${entry.newValue}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = dateFormatter.format(Date(entry.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun ProfileStatItem(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotionRow = rememberPrefersReducedMotion()
    val chevOffset = if (reducedMotionRow) 0f else {
        val chevronInf = rememberInfiniteTransition(label = "menu_chev_$title")
        chevronInf.animateFloat(
            initialValue = 0f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "menu_chev_off_$title"
        ).value
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = iconTint.copy(alpha = 0.14f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, iconTint.copy(alpha = 0.30f)),
            shadowElevation = 2.dp,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = iconTint.copy(alpha = 0.85f),
            modifier = Modifier.graphicsLayer { translationX = chevOffset }
        )
    }
}
