package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.repository.OtpDispatch
import com.example.security.SecurityUtils
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.BrandAboutCard
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.ResponsiveContentFrame
import com.example.ui.components.RoyalNavyCurvedTopBar
import com.example.ui.components.UserAvatarBadge
import com.example.util.BrandConstants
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
    onBackToHome: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val authStrings = LocalAuthStrings.current
    val pStrings = remember(currentLanguage) { privacyStringsFor(currentLanguage) }
    val context = LocalContext.current

    var showProfileEditDialog by remember { mutableStateOf(false) }
    var showAccountSecurityDialog by remember { mutableStateOf(false) }
    var showAboutEnvsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showLanguageSelector by remember { mutableStateOf(false) }
    var revealDob by remember(user.id) { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateStudentAvatar(context, uri)
        }
    }

    val userCourse = catalog.courses.find { it.id == user.courseId }
    val userUniversity = catalog.universities.find { it.id == user.universityId }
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
    val academicLine = listOfNotNull(userCourse?.code, userSemester?.title)
        .joinToString(" • ")
        .ifBlank { "Student Curriculum" }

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
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = { showNotificationsDialog = true },
                    modifier = Modifier.testTag("profile_settings_gear")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Notification and app settings",
                        tint = Color.White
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
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    UserAvatarBadge(
                                        avatarPath = user.avatarPath,
                                        fallbackText = user.fullName,
                                        size = 86.dp
                                    )
                                    SmallFloatingActionButton(
                                        onClick = {
                                            avatarPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        containerColor = EnvsBrandPalette.NavyMid,
                                        contentColor = Color.White,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .testTag("profile_edit_avatar_button")
                                    ) {
                                        Icon(
                                            Icons.Default.CameraAlt,
                                            contentDescription = "Change profile photo",
                                            modifier = Modifier.size(15.dp)
                                        )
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
                                        border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.75f))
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

                                    Text(
                                        text = academicLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!userUniversity?.name.isNullOrBlank()) {
                                        Text(
                                            text = userUniversity!!.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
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

                // Mockup Primary Account & Settings Menu (Covers all 9 required options cleanly)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Default.ManageAccounts,
                            iconTint = Color(0xFF1967D2),
                            title = authStrings.editProfileOption,
                            subtitle = "Update name, course, semester or mobile",
                            onClick = { showProfileEditDialog = true },
                            modifier = Modifier.testTag("profile_edit_button")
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

    if (showProfileEditDialog) {
        SecureProfileEditDialog(
            user = user,
            catalog = catalog,
            currentLanguage = currentLanguage,
            viewModel = viewModel,
            onDismiss = { showProfileEditDialog = false }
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
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val authStrings = LocalAuthStrings.current

    var fullName by remember(user.id) { mutableStateOf(TextFieldValue(user.fullName, TextRange(user.fullName.length))) }
    var phone by remember(user.id) {
        val initialPhone = user.phone.orEmpty()
        mutableStateOf(TextFieldValue(initialPhone, TextRange(initialPhone.length)))
    }
    var dob by remember(user.id) { mutableStateOf(TextFieldValue(user.dateOfBirth, TextRange(user.dateOfBirth.length))) }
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

    val identityChanged = fullName.text.trim() != user.fullName ||
        SecurityUtils.normalizePhone(phone.text) != SecurityUtils.normalizePhone(user.phone.orEmpty()) ||
        dob.text.trim() != user.dateOfBirth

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
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMsg = null },
                        label = { Text(strings.fullName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { incoming ->
                            phone = phoneGuard.sanitize(phone, incoming)
                            errorMsg = null
                        },
                        label = { Text(authStrings.mobileNumberLabel) },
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

                    Text(strings.selectCourse, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        catalog.courses.forEach { c ->
                            FilterChip(
                                selected = selectedCourseId == c.id,
                                onClick = { selectedCourseId = c.id },
                                label = { Text(c.code) }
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
                                label = { Text(s.title) }
                            )
                        }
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
                        if (!identityChanged) {
                            viewModel.updateProfile(fullName.text, selectedCourseId, selectedUniversityId, selectedSemesterId, currentLanguage)
                            onDismiss()
                        } else {
                            viewModel.requestProfileUpdateOtp(fullName.text, phone.text, dob.text, currentLanguage) { res ->
                                res.onSuccess { dispatch ->
                                    pendingOtp = dispatch
                                    otpInput = TextFieldValue("")
                                    otpGuard.reset()
                                }.onFailure { errorMsg = it.message }
                            }
                        }
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text(if (identityChanged) authStrings.sendVerificationOtp else "Save Academic Profile")
                }
            } else {
                Button(
                    onClick = {
                        val otp = pendingOtp ?: return@Button
                        viewModel.verifyAndApplyProfileUpdate(
                            challengeId = otp.challengeId,
                            otp = otpInput.text,
                            newFullName = fullName.text,
                            newPhone = phone.text,
                            newDob = dob.text,
                            courseId = selectedCourseId,
                            universityId = selectedUniversityId,
                            semesterId = selectedSemesterId,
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
            TextButton(onClick = onDismiss) { Text("Cancel") }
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = iconTint.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(36.dp)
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
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
