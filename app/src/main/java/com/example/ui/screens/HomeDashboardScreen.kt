package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.ChapterCompletionEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.CollegeNoticeEntity
import com.example.data.local.HistoryEventEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.UserEntity
import com.example.data.model.AppLanguage
import com.example.domain.AcademicScopeHelper
import com.example.domain.CertificateEngine
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.AnimatedDashboardHeader
import com.example.ui.components.ContinueLearningBanner
import com.example.ui.components.DashboardFeatureGrid
import com.example.ui.components.DashboardSkeletonPlaceholder
import com.example.ui.components.DashboardStatsRow
import com.example.ui.components.FloatingAmbientSparkles
import com.example.ui.components.HomeRecentActivityItem
import com.example.ui.components.LatestNoticesAndPerformanceRow
import com.example.ui.components.LiveStudyMomentumCard
import com.example.ui.components.RomanticAmbientBackground
import com.example.ui.components.RomanticRoseCornerDecoration
import com.example.ui.components.RomanticStudentProfileCard
import com.example.ui.components.computeDashboardPerformance
import com.example.ui.components.computeLast7DayActivityLevels
import com.example.ui.components.computeMonthlyStreakStats
import com.example.util.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class ChapterCompletionSummary(
    val completedChapters: Int,
    val totalChapters: Int,
    val completionPercent: Int
)

internal fun computeChapterCompletionSummary(
    approvedChapters: List<ChapterEntity>,
    completions: List<ChapterCompletionEntity>
): ChapterCompletionSummary {
    val totalChapters = approvedChapters.size
    if (totalChapters == 0) {
        return ChapterCompletionSummary(
            completedChapters = 0,
            totalChapters = 0,
            completionPercent = 0
        )
    }
    val approvedIds = approvedChapters.map { it.id }.toSet()
    val completedChapters = completions
        .map { it.chapterId }
        .distinct()
        .count { it in approvedIds }
        .coerceAtMost(totalChapters)
    val percent = ((completedChapters.toFloat() / totalChapters) * 100f).toInt().coerceIn(0, 100)
    return ChapterCompletionSummary(
        completedChapters = completedChapters,
        totalChapters = totalChapters,
        completionPercent = percent
    )
}

internal fun formatRelativeActivityTime(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${(diff / 60_000L).coerceAtLeast(1)}m ago"
        diff < 86_400_000L -> {
            val hours = (diff / 3_600_000L).coerceAtLeast(1)
            if (hours == 1L) "1 hour ago" else "$hours hours ago"
        }
        diff < 7L * 86_400_000L -> {
            val days = (diff / 86_400_000L).coerceAtLeast(1)
            if (days == 1L) "1 day ago" else "$days days ago"
        }
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestampMillis))
    }
}

internal fun formatCompactNoticeTime(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${(diff / 60_000L).coerceAtLeast(1)}m ago"
        diff < 86_400_000L -> "${(diff / 3_600_000L).coerceAtLeast(1)}h ago"
        diff < 7L * 86_400_000L -> "${(diff / 86_400_000L).coerceAtLeast(1)}d ago"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestampMillis))
    }
}

internal fun selectLatestHomeNotice(notices: List<CollegeNoticeEntity>): CollegeNoticeEntity? =
    notices
        .sortedWith(
            compareByDescending<CollegeNoticeEntity> { it.isPinned }
                .thenByDescending { it.publishedAt }
        )
        .firstOrNull()

internal fun buildHomeRecentActivities(
    userId: String,
    history: List<HistoryEventEntity>,
    attempts: List<MockTestAttemptEntity>,
    allVerifiedAttempts: List<MockTestAttemptEntity>,
    nowMillis: Long = System.currentTimeMillis()
): List<HomeRecentActivityItem> {
    data class TimedActivity(val timestamp: Long, val item: HomeRecentActivityItem)

    val ranksByTestId = allVerifiedAttempts
        .filter { it.isVerified && it.totalMarks > 0 }
        .groupBy { it.testId }
        .mapValues { (_, list) -> CertificateEngine.computeRanksByBestScore(list) }

    val attemptItems = attempts
        .filter { it.totalMarks > 0 }
        .map { attempt ->
            val pct = CertificateEngine.calculatePercentage(attempt.score, attempt.totalMarks)
            val rank = ranksByTestId[attempt.testId]?.get(userId)
            val subtitle = if (rank != null) "Score: $pct% • Rank: $rank" else "Score: $pct%"
            TimedActivity(
                timestamp = attempt.completedAt,
                item = HomeRecentActivityItem(
                    id = "attempt_${attempt.id}",
                    title = attempt.testTitle.ifBlank { "Mock Test Completed" },
                    subtitle = subtitle,
                    timeLabel = formatRelativeActivityTime(attempt.completedAt, nowMillis),
                    isTestAttempt = true,
                    chapterId = null
                )
            )
        }

    val filteredHistory = if (attemptItems.isNotEmpty()) {
        history.filterNot { it.actionType == "MOCK_TEST" }
    } else {
        history
    }

    val historyItems = filteredHistory.map { event ->
        TimedActivity(
            timestamp = event.timestamp,
            item = HomeRecentActivityItem(
                id = "hist_${event.id}",
                title = event.detailTitle.ifBlank { event.chapterTitle.ifBlank { "Study Activity" } },
                subtitle = event.subjectName.ifBlank { "Study Material" },
                timeLabel = formatRelativeActivityTime(event.timestamp, nowMillis),
                isTestAttempt = event.actionType == "MOCK_TEST",
                chapterId = event.chapterId.takeIf { it.isNotBlank() }
            )
        )
    }

    return (attemptItems + historyItems)
        .sortedByDescending { it.timestamp }
        .map { it.item }
}

@Composable
fun HomeDashboardScreen(
    user: UserEntity,
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    branding: BrandingSettingsEntity,
    currentLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    allVerifiedAttempts: List<MockTestAttemptEntity> = emptyList(),
    onResumeChapter: (chapterId: String) -> Unit,
    onNavigateToStudy: () -> Unit,
    onNavigateToAiStudy: () -> Unit,
    onNavigateToMockTests: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onOpenNoticeBoard: () -> Unit = {},
    onOpenAchievements: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val appPrefs by viewModel.preferences.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    var showNotifications by remember { mutableStateOf(false) }
    var showExamRoutineDialog by remember { mutableStateOf(false) }
    var showStudyGroupsDialog by remember { mutableStateOf(false) }
    var selectedStatIndex by remember { mutableIntStateOf(-1) }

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

    val userState = remember(catalog.states, user.stateId) {
        catalog.states.find { it.id == user.stateId }
    }
    val userUniversity = remember(catalog.universities, user.universityId) {
        catalog.universities.find { it.id == user.universityId }
    }
    val userCollege = remember(catalog.colleges, user.collegeId) {
        catalog.colleges.find { it.id == user.collegeId }
    }
    val userCourse = remember(catalog.courses, user.courseId) {
        catalog.courses.find { it.id == user.courseId }
    }
    val userSemester = remember(catalog.semesters, user.semesterId) {
        catalog.semesters.find { it.id == user.semesterId }
    }

    val universityDisplay = remember(userUniversity, user.customInstitutionNote) {
        userUniversity?.name
            ?: user.customInstitutionNote.substringBefore(" / ").takeIf { it.isNotBlank() }
            ?: "All Recognized Universities"
    }
    val collegeDisplay = remember(userCollege, user.customInstitutionNote) {
        userCollege?.name
            ?: user.customInstitutionNote.substringAfter(" / ", "").takeIf { it.isNotBlank() }
            ?: "Open College Platform"
    }
    val courseSemDisplay = remember(userCourse, userSemester) {
        "${userCourse?.code ?: "UG/PG"} • ${userSemester?.title ?: "1st Semester"}"
    }

    val progressSummary = remember(catalog.approvedChapters, student.completions) {
        computeChapterCompletionSummary(catalog.approvedChapters, student.completions)
    }
    val streakStats = remember(student.history, student.completions, student.attempts) {
        computeMonthlyStreakStats(
            student.history.map { it.timestamp } +
                student.completions.map { it.completedAt } +
                student.attempts.map { it.completedAt }
        )
    }
    val performanceStats = remember(student.attempts) {
        computeDashboardPerformance(student.attempts)
    }
    val weeklyActivityLevels = remember(student.history, student.completions, student.attempts) {
        computeLast7DayActivityLevels(
            student.history.map { it.timestamp } +
                student.completions.map { it.completedAt } +
                student.attempts.map { it.completedAt }
        )
    }

    val scopedNotices = remember(catalog.collegeNotices, user.universityId, user.collegeId) {
        catalog.collegeNotices
            .filter { notice ->
                AcademicScopeHelper.matchesInstitutionScope(
                    notice.universityId,
                    notice.collegeId,
                    user.universityId,
                    user.collegeId
                )
            }
            .sortedWith(
                compareByDescending<CollegeNoticeEntity> { it.id == com.example.data.local.CuExamRoutine2026SeedData.NOTICE_ID }
                    .thenByDescending { it.isPinned }
                    .thenByDescending { it.publishedAt }
            )
    }
    val examRoutineNotices = remember(scopedNotices) {
        scopedNotices.filter {
            it.category.contains("EXAM", ignoreCase = true) ||
                it.category.contains("ROUTINE", ignoreCase = true) ||
                it.title.contains("Exam", ignoreCase = true) ||
                it.title.contains("Routine", ignoreCase = true)
        }
    }

    val latestProgress = student.readingProgress.firstOrNull()
    val activeChapter = remember(latestProgress, catalog.approvedChapters) {
        latestProgress?.chapterId?.let { id -> catalog.approvedChapters.find { it.id == id } }
            ?: catalog.approvedChapters.firstOrNull()
    }
    val activeSubject = remember(activeChapter, catalog.subjects) {
        activeChapter?.subjectId?.let { sid -> catalog.subjects.find { it.id == sid } }
    }
    val resumePercent = remember(activeChapter, student.completions, latestProgress, progressSummary) {
        when {
            activeChapter == null -> 0
            student.completions.any { it.chapterId == activeChapter.id } -> 100
            latestProgress != null -> 50
            else -> progressSummary.completionPercent
        }
    }

    val pageBackground = if (appPrefs.isDarkMode) {
        Brush.verticalGradient(listOf(Color(0xFF07112E), Color(0xFF0B1942), Color(0xFF14102E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF3F6FF), Color(0xFFF8F2FA), Color(0xFFF1F5FF)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
    ) {
        RomanticAmbientBackground(
            isDark = appPrefs.isDarkMode,
            modifier = Modifier.fillMaxSize()
        )
        RomanticRoseCornerDecoration(
            modifier = Modifier
                .size(116.dp)
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 4.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_dashboard_list"),
            contentPadding = PaddingValues(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "home_header_and_profile") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AnimatedDashboardHeader(
                            branding = branding,
                            unreadCount = unreadCount,
                            onNotificationsClick = { showNotifications = true },
                            onSettingsClick = onNavigateToProfile
                        )
                        FloatingAmbientSparkles(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp)
                                .align(Alignment.TopCenter)
                        )
                    }
                    ResponsiveHomeSectionContainer {
                        RomanticStudentProfileCard(
                            user = user,
                            universityLabel = universityDisplay,
                            collegeLabel = collegeDisplay,
                            courseSemesterLabel = courseSemDisplay,
                            isPendingVerification = user.institutionStatus == "PENDING_VERIFICATION",
                            isDark = appPrefs.isDarkMode,
                            onProfileClick = onNavigateToProfile
                        )
                    }
                }
            }

            if (isBusy && catalog.approvedChapters.isEmpty()) {
                item(key = "home_skeleton") {
                    ResponsiveHomeSectionContainer {
                        DashboardSkeletonPlaceholder()
                    }
                }
            } else {
                item(key = "home_stats_row") {
                    ResponsiveHomeSectionContainer {
                        DashboardStatsRow(
                            completedChapters = progressSummary.completedChapters,
                            totalChapters = progressSummary.totalChapters,
                            progressPercent = progressSummary.completionPercent,
                            latestScoreLabel = performanceStats.latestScoreLabel,
                            streakDays = streakStats.currentStreak,
                            selectedIndex = selectedStatIndex,
                            onSelectStat = { idx ->
                                selectedStatIndex = if (selectedStatIndex == idx) -1 else idx
                                when (idx) {
                                    0 -> onNavigateToStudy()
                                    1 -> onNavigateToHistory()
                                    2 -> onNavigateToMockTests()
                                    3 -> onOpenAchievements()
                                }
                            },
                            modifier = Modifier.offset(y = (-8).dp)
                        )
                    }
                }

                item(key = "home_momentum_gauge") {
                    ResponsiveHomeSectionContainer {
                        LiveStudyMomentumCard(
                            completionPercent = progressSummary.completionPercent,
                            completedChapters = progressSummary.completedChapters,
                            totalChapters = progressSummary.totalChapters,
                            streakDays = streakStats.currentStreak,
                            totalAttempts = student.attempts.size,
                            weeklyActivityCounts = weeklyActivityLevels,
                            isDark = appPrefs.isDarkMode,
                            onClick = onNavigateToHistory,
                            modifier = Modifier.testTag("home_study_momentum_card")
                        )
                    }
                }

                item(key = "home_feature_grid") {
                    ResponsiveHomeSectionContainer {
                        DashboardFeatureGrid(
                            onStudyMaterials = onNavigateToStudy,
                            onAiStudy = onNavigateToAiStudy,
                            onMockTest = onNavigateToMockTests,
                            onLearningProgress = onNavigateToHistory,
                            onExamRoutine = { showExamRoutineDialog = true },
                            onNoticeBoard = onOpenNoticeBoard,
                            onStudyGroups = { showStudyGroupsDialog = true },
                            onAchievements = onOpenAchievements
                        )
                    }
                }

                item(key = "home_continue_banner") {
                    ResponsiveHomeSectionContainer {
                        ContinueLearningBanner(
                            chapterTitle = activeChapter?.title.orEmpty(),
                            subjectName = activeSubject?.name.orEmpty(),
                            progressPercent = resumePercent,
                            hasProgressToResume = latestProgress != null,
                            onResumeClick = {
                                val target = activeChapter?.id
                                if (target != null) {
                                    onResumeChapter(target)
                                } else {
                                    onNavigateToStudy()
                                }
                            }
                        )
                    }
                }

                item(key = "home_notices_performance") {
                    ResponsiveHomeSectionContainer {
                        LatestNoticesAndPerformanceRow(
                            notices = scopedNotices,
                            performance = performanceStats,
                            formatRelativeTime = { formatCompactNoticeTime(it) },
                            onViewAllNotices = onOpenNoticeBoard,
                            onOpenPerformance = onNavigateToMockTests
                        )
                    }
                }
            }
        }
    }

    if (showExamRoutineDialog) {
        AlertDialog(
            onDismissRequest = { showExamRoutineDialog = false },
            title = { Text("পরীক্ষার রুটিন (Exam Routine)") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "CU সেমিস্টার-১ পরীক্ষা ২০২৬ (সংক্ষিপ্ত বাংলা তালিকা)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("• ৫ জানু ২০২৭ (মঙ্গল) — AEC (নিজের কলেজ)", style = MaterialTheme.typography.bodySmall)
                            Text("• ৬ জানু ২০২৭ (বুধ) — ENVS (নিজের কলেজ)", style = MaterialTheme.typography.bodySmall)
                            Text("• ৭ জানু ২০২৭ (বৃহঃ) — Constitutional Values (নিজের কলেজ)", style = MaterialTheme.typography.bodySmall)
                            Text("• ৯ ও ১১ জানু ২০২৭ — DSCC-1 ও SEC-1 (অন্য কলেজ)", style = MaterialTheme.typography.bodySmall)
                            Text("• ১৮–২১ জানু ২০২৭ — 3Y Core-1 / B.Com (অন্য কলেজ)", style = MaterialTheme.typography.bodySmall)
                            Text("• ২২ ও ২৫ জানু ২০২৭ — Minor MN-1 (নিজের কলেজ)", style = MaterialTheme.typography.bodySmall)
                            Text("সময়: Morning ৯টা | Day ১টা | Evening ৬টা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (examRoutineNotices.isEmpty()) {
                        Text("No exam routine notices published for your institution yet. Check the Notice Board for future updates.")
                    } else {
                        examRoutineNotices.take(6).forEach { notice ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(notice.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(notice.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatRelativeActivityTime(notice.publishedAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExamRoutineDialog = false; onOpenNoticeBoard() }) { Text("সম্পূর্ণ রুটিন দেখুন") }
            },
            dismissButton = {
                TextButton(onClick = { showExamRoutineDialog = false }) { Text("Close") }
            }
        )
    }

    if (showStudyGroupsDialog) {
        AlertDialog(
            onDismissRequest = { showStudyGroupsDialog = false },
            title = { Text("Your Academic Study Cohort") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your study space is scoped to keep your syllabus separate and accurate:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("State: ${userState?.name ?: "All India"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("University: $universityDisplay", style = MaterialTheme.typography.bodyMedium)
                            Text("College: $collegeDisplay", style = MaterialTheme.typography.bodyMedium)
                            Text("Stream: $courseSemDisplay", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text(
                        text = "Live multi-student chat rooms connect automatically once cloud sync is enabled.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudyGroupsDialog = false; onNavigateToStudy() }) { Text("Open Study Library") }
            },
            dismissButton = {
                TextButton(onClick = { showStudyGroupsDialog = false; onNavigateToProfile() }) { Text("Edit Details") }
            }
        )
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text(strings.notifications) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (visibleNotifications.isEmpty()) {
                        Text("No notifications matching your current preferences.")
                    } else {
                        visibleNotifications.take(15).forEach { notif ->
                            val isWelcome = notif.type == "WELCOME"
                            Surface(
                                color = when {
                                    isWelcome -> Color(0xFFFFF8E1)
                                    notif.isRead -> MaterialTheme.colorScheme.surfaceVariant
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                },
                                border = if (isWelcome) BorderStroke(1.dp, Color(0xFFF7C331)) else null,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.markNotificationRead(notif.id) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isWelcome) Color(0xFF0A2E73) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        notif.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isWelcome) Color(0xFF1E293B) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
private fun ResponsiveHomeSectionContainer(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}
