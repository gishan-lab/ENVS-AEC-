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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.repository.OtpDispatch
import com.example.security.SecurityUtils
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.BrandAboutCard
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.UserAvatarBadge
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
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
    onNavigateToBookmarks: () -> Unit,
    onNavigateToResults: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onOpenAboutCreator: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAchievements: () -> Unit = {},
    onOpenNoticeBoard: () -> Unit = {},
    onOpenPyqPapers: () -> Unit = {},
    onOpenVerifyCertificate: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val authStrings = LocalAuthStrings.current
    val pStrings = remember(currentLanguage) { privacyStringsFor(currentLanguage) }
    val context = LocalContext.current

    var showProfileEditDialog by remember { mutableStateOf(false) }
    var showAccountSecurityDialog by remember { mutableStateOf(false) }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Royal Navy Curved Header + Centered Editable Avatar
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF071D4E), Color(0xFF143B8F))
                        ),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (branding.showOnProfile) {
                        CollegeCrestLogo(
                            logoPath = branding.activeLogoPath,
                            size = 34.dp,
                            showGoldRing = true,
                            modifier = Modifier.testTag("profile_branding_icon")
                        )
                    } else {
                        Spacer(Modifier.size(34.dp))
                    }
                    Text(
                        text = strings.navProfile,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { showProfileEditDialog = true },
                        modifier = Modifier.testTag("profile_settings_gear")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = authStrings.editProfileOption, tint = Color.White)
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 74.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    UserAvatarBadge(
                        avatarPath = user.avatarPath,
                        fallbackText = user.fullName,
                        size = 98.dp
                    )
                    SmallFloatingActionButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("profile_edit_avatar_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Change profile photo", modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("profile_student_name")
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = Color(0xFF0A2463),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFF7C331))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = Color(0xFFF7C331),
                            modifier = Modifier.size(14.dp)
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
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Verified Student Identity & Privacy Card (Name, Mobile, Student ID, DOB Private by Default, Edit & Security)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth().testTag("profile_identity_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = authStrings.studentIdLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = displayStudentId,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = authStrings.mobileNumberLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = user.phone ?: user.email ?: "Not set",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("profile_mobile_value")
                            )
                            if (user.isPhoneVerified) {
                                Surface(
                                    color = Color(0xFFE6F6EE),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = authStrings.phoneVerifiedBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF0E7C5B),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Date of Birth (Private by default!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = authStrings.dobPrivateBadge,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${authStrings.dobLabel} (${authStrings.dobPrivateBadge})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (revealDob) {
                                    user.dateOfBirth.ifBlank { "Not set" }
                                } else {
                                    SecurityUtils.maskDob(user.dateOfBirth)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("profile_dob_value")
                            )
                            TextButton(
                                onClick = { revealDob = !revealDob },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("toggle_dob_visibility")
                            ) {
                                Text(
                                    text = if (revealDob) authStrings.hideDobAction else authStrings.showDobAction,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(authStrings.registrationDateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(regDateText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(authStrings.lastLoginDateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(lastLoginText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(authStrings.accountStatusLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (user.isActive && user.accountStatus == "ACTIVE") authStrings.accountActiveStatus else user.accountStatus,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0E7C5B)
                            )
                        }
                    }

                    // Profile Edit + Account Security Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showProfileEditDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_edit_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(authStrings.editProfileOption, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAccountSecurityDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_account_security_button")
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(authStrings.accountSecurityOption, maxLines = 1)
                        }
                    }
                }
            }

            // Academic Course Pill
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = listOfNotNull(userCourse?.code, userSemester?.title).joinToString(" • ").ifBlank { "Student Curriculum" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = userUniversity?.name ?: "Bankim Sardar College",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.DarkMode, contentDescription = strings.darkMode, modifier = Modifier.size(18.dp))
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.setDarkMode(it) },
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }
                }
            }

            // Language Switcher Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            }

            // 3-Column Learning Statistics Strip
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatItem(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconTint = Color(0xFF0A2E73),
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
                }
            }

            // Action Menu Rows
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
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
                        icon = Icons.Default.EmojiEvents,
                        iconTint = Color(0xFFD99800),
                        title = "My Certificates & XP (${student.certificates.count { it.status == "VALID" }})",
                        onClick = onOpenAchievements,
                        modifier = Modifier.testTag("profile_achievements_row")
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Default.VerifiedUser,
                        iconTint = Color(0xFF0E7C5B),
                        title = "Verify Certificate Authenticity",
                        onClick = onOpenVerifyCertificate,
                        modifier = Modifier.testTag("profile_verify_cert_row")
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
                        icon = Icons.Default.PersonSearch,
                        iconTint = Color(0xFF5634A8),
                        title = "About the Creator",
                        onClick = onOpenAboutCreator,
                        modifier = Modifier.testTag("profile_about_creator_row")
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Default.VerifiedUser,
                        iconTint = Color(0xFF0A2E73),
                        title = pStrings.pageTitle,
                        onClick = onOpenPrivacy,
                        modifier = Modifier.testTag("profile_privacy_row")
                    )
                }
            }

            // About Section with Larger Crest Logo & Non-Endorsement Notice
            BrandAboutCard(branding = branding)

            OutlinedButton(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.logout, fontWeight = FontWeight.Bold)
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

    var fullName by remember(user.id) { mutableStateOf(user.fullName) }
    var phone by remember(user.id) { mutableStateOf(user.phone.orEmpty()) }
    var dob by remember(user.id) { mutableStateOf(user.dateOfBirth) }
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
    var otpInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showDobPicker by remember { mutableStateOf(false) }

    val identityChanged = fullName.trim() != user.fullName ||
        SecurityUtils.normalizePhone(phone) != SecurityUtils.normalizePhone(user.phone.orEmpty()) ||
        dob.trim() != user.dateOfBirth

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
                        onValueChange = { phone = it; errorMsg = null },
                        label = { Text(authStrings.mobileNumberLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone")
                    )
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it; errorMsg = null },
                        label = { Text(authStrings.dobLabel) },
                        placeholder = { Text("DD/MM/YYYY") },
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
                        onValueChange = { otpInput = it.filter { ch -> ch.isDigit() }.take(6); errorMsg = null },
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
                            viewModel.updateProfile(fullName, selectedCourseId, selectedUniversityId, selectedSemesterId, currentLanguage)
                            onDismiss()
                        } else {
                            viewModel.requestProfileUpdateOtp(fullName, phone, dob, currentLanguage) { res ->
                                res.onSuccess { dispatch ->
                                    pendingOtp = dispatch
                                    otpInput = ""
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
                            otp = otpInput,
                            newFullName = fullName,
                            newPhone = phone,
                            newDob = dob,
                            courseId = selectedCourseId,
                            universityId = selectedUniversityId,
                            semesterId = selectedSemesterId,
                            language = currentLanguage
                        ) { res ->
                            res.onSuccess { onDismiss() }
                                .onFailure { errorMsg = it.message }
                        }
                    },
                    enabled = otpInput.length == 6,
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
                            dob = fmt.format(Date(millis))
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
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
