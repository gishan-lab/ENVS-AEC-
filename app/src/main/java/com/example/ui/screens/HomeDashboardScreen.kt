package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.UserEntity
import com.example.data.model.AppLanguage
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.UserAvatarBadge
import com.example.util.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeDashboardScreen(
    user: UserEntity,
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    branding: BrandingSettingsEntity,
    currentLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    onOpenSubject: (SubjectEntity) -> Unit,
    onResumeChapter: (chapterId: String) -> Unit,
    onSearchStudy: (query: String) -> Unit,
    onNavigateToStudy: () -> Unit,
    onNavigateToAiStudy: () -> Unit,
    onNavigateToMockTests: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onOpenPyqPapers: () -> Unit = {},
    onOpenNoticeBoard: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenVerifyCertificate: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val appPrefs by viewModel.preferences.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showNotifications by remember { mutableStateOf(false) }

    val visibleNotifications = remember(student.notifications, appPrefs) {
        student.notifications.filter { n ->
            when (n.type) {
                "NEW_CONTENT" -> appPrefs.notifyStudyUpdates
                "TEST_REMINDER" -> appPrefs.notifyTestReminders
                "APPROVAL" -> appPrefs.notifyUploadApprovals
                else -> true
            }
        }
    }
    val unreadCount = visibleNotifications.count { !it.isRead }
    val userCourse = catalog.courses.find { it.id == user.courseId }
    val userUniversity = catalog.universities.find { it.id == user.universityId }
    val userSemester = catalog.semesters.find { it.id == user.semesterId }

    val mySubjects = remember(catalog.subjects, user.semesterId) {
        catalog.subjects.filter { it.semesterId == user.semesterId }.ifEmpty { catalog.subjects }
    }
    val latestProgress = student.readingProgress.firstOrNull()
    val totalApprovedChapters = catalog.approvedChapters.size.coerceAtLeast(1)
    val completionPercent = ((student.completions.size.toFloat() / totalApprovedChapters) * 100f).toInt().coerceIn(0, 100)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Campus Hero Photo + Overlapping Welcome Card (Screen 2 Mockup)
        item {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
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
                                        Color(0x22061539),
                                        Color(0xBB061539)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        // Notification action pill
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.toString()) }
                                }
                            },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            IconButton(
                                onClick = { showNotifications = true },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xAA081B4B))
                                    .testTag("notifications_button")
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = strings.notifications,
                                    tint = Color.White
                                )
                            }
                        }

                        Text(
                            text = "Knowledge is Power",
                            style = MaterialTheme.typography.titleLarge,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF7C331),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-12).dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatarBadge(
                                avatarPath = user.avatarPath,
                                fallbackText = user.fullName,
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.welcomeBack} ${user.fullName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Keep Learning, Keep Growing!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = listOfNotNull(
                                        userCourse?.code,
                                        userUniversity?.shortCode,
                                        userSemester?.title
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = currentLanguage == lang,
                                    onClick = { viewModel.setLanguage(lang) },
                                    label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Study Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchStudy(searchQuery) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Search")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchStudy(searchQuery) }),
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_input")
            )
        }

        // 2x2 Pastel Quick Action Grid (My Courses, AI Study, Mock Test, My History)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardTile(
                        title = strings.myCourses,
                        subtitle = "Explore now",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        containerColor = Color(0xFFDCEBFF),
                        iconTint = Color(0xFF0A2E73),
                        modifier = Modifier.weight(1f).testTag("home_tile_courses"),
                        onClick = onNavigateToStudy
                    )
                    DashboardTile(
                        title = "AI Study",
                        subtitle = "Smart Learning",
                        icon = Icons.Default.Psychology,
                        containerColor = Color(0xFFEDE4FF),
                        iconTint = Color(0xFF5634A8),
                        modifier = Modifier.weight(1f).testTag("home_tile_ai_study"),
                        onClick = onNavigateToAiStudy
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardTile(
                        title = "Mock Test",
                        subtitle = "Test Yourself",
                        icon = Icons.Default.FactCheck,
                        containerColor = Color(0xFFDCF6E8),
                        iconTint = Color(0xFF0E7C5B),
                        modifier = Modifier.weight(1f).testTag("home_tile_mock_test"),
                        onClick = onNavigateToMockTests
                    )
                    DashboardTile(
                        title = strings.navHistory,
                        subtitle = "View Record",
                        icon = Icons.Default.History,
                        containerColor = Color(0xFFFFF0D2),
                        iconTint = Color(0xFFB56E00),
                        modifier = Modifier.weight(1f).testTag("home_tile_history"),
                        onClick = onNavigateToHistory
                    )
                }
            }
        }

        // Campus Hub Quick Strip: Previous Year Papers, College Notice Board, Certificates
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Campus & Exam Hub", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampusHubTile(
                        title = "PYQ Papers",
                        badge = "${catalog.previousYearPapers.size}",
                        icon = Icons.Default.HistoryEdu,
                        accentColor = Color(0xFF0A2E73),
                        modifier = Modifier.weight(1f).testTag("home_tile_pyq"),
                        onClick = onOpenPyqPapers
                    )
                    CampusHubTile(
                        title = "Notices",
                        badge = "${catalog.collegeNotices.size}",
                        icon = Icons.Default.Campaign,
                        accentColor = Color(0xFFD93025),
                        modifier = Modifier.weight(1f).testTag("home_tile_notices"),
                        onClick = onOpenNoticeBoard
                    )
                    CampusHubTile(
                        title = "Certificates",
                        badge = "${student.certificates.count { it.status == "VALID" }}",
                        icon = Icons.Default.WorkspacePremium,
                        accentColor = Color(0xFFD99800),
                        modifier = Modifier.weight(1f).testTag("home_tile_certificates"),
                        onClick = onOpenAchievements
                    )
                }

                OutlinedButton(
                    onClick = onOpenVerifyCertificate,
                    modifier = Modifier.fillMaxWidth().testTag("home_verify_certificate_button")
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Verify Any Certificate ID")
                }

                catalog.collegeNotices.firstOrNull { it.isPinned }?.let { pinnedNotice ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenNoticeBoard)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.PushPin, contentDescription = null, tint = Color(0xFFD99800), modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "College Notice: ${pinnedNotice.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4D3400),
                                    maxLines = 1
                                )
                                Text(
                                    text = pinnedNotice.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6B4E00),
                                    maxLines = 1
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Notice Board", tint = Color(0xFF4D3400), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Your Learning Progress Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Your Learning Progress", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$completionPercent%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { completionPercent / 100f },
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape)
                        )
                        Text(
                            "${student.completions.size} of ${catalog.approvedChapters.size} chapters completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = Color(0xFFFFF0C4),
                        shape = CircleShape,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD99800))
                        }
                    }
                }
            }
        }

        // Continue Learning Card (if reading progress exists)
        if (latestProgress != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.continueLearning, style = MaterialTheme.typography.labelLarge)
                            Text(latestProgress.chapterTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${latestProgress.subjectName} • ${latestProgress.progressPercent}% read",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = { onResumeChapter(latestProgress.chapterId) },
                            modifier = Modifier.testTag("continue_learning_button")
                        ) {
                            Text("Resume")
                        }
                    }
                }
            }
        }

        // My Subjects Horizontal/Vertical Strip
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(strings.mySubjects, style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(mySubjects, key = { it.id }) { subject ->
                        val chaptersInSub = catalog.approvedChapters.filter { it.subjectId == subject.id }
                        val doneCount = chaptersInSub.count { ch -> student.completions.any { it.chapterId == ch.id } }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.width(210.dp).clickable { onOpenSubject(subject) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(subject.code, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(subject.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    "$doneCount/${chaptersInSub.size} chapters done",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.recentHistory, style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onNavigateToHistory) {
                        Text("View All →")
                    }
                }
                if (student.history.isEmpty()) {
                    Text(
                        strings.noHistoryYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    student.history.take(3).forEach { event ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (event.chapterId.startsWith("ch_")) onResumeChapter(event.chapterId)
                                else onNavigateToHistory()
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0xFFDCEBFF),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color(0xFF0A2E73))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(event.detailTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(
                                        "${event.subjectName} • ${SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(event.timestamp))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text(strings.notifications) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (visibleNotifications.isEmpty()) {
                        Text("No notifications matching your current preferences.")
                    } else {
                        visibleNotifications.take(8).forEach { notif ->
                            Surface(
                                color = if (notif.isRead) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable { viewModel.markNotificationRead(notif.id) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(notif.body, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun DashboardTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B1528),
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF44526D),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CampusHubTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.12f),
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(20.dp))
                }
            }
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("$badge items", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
