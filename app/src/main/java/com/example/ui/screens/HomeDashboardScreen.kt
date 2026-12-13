package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.domain.CertificateEngine
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.DreamBigHeroBanner
import com.example.ui.components.HomeMockupTopHeader
import com.example.ui.components.HomeRecentActivityItem
import com.example.ui.components.ProgressAndStreakRow
import com.example.ui.components.RecentActivityAndNoticeRow
import com.example.ui.components.VibrantQuickActionRow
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
    val userCourse = remember(catalog.courses, user.courseId) {
        catalog.courses.find { it.id == user.courseId }
    }
    val userSemester = remember(catalog.semesters, user.semesterId) {
        catalog.semesters.find { it.id == user.semesterId }
    }

    val latestProgress = student.readingProgress.firstOrNull()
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

    val recentItems = remember(
        user.id,
        student.history,
        student.attempts,
        allVerifiedAttempts
    ) {
        buildHomeRecentActivities(
            userId = user.id,
            history = student.history,
            attempts = student.attempts,
            allVerifiedAttempts = allVerifiedAttempts
        )
    }

    val latestNotice = remember(catalog.collegeNotices) {
        selectLatestHomeNotice(catalog.collegeNotices)
    }
    val hasValidCertificate = remember(student.certificates) {
        student.certificates.any { it.status == "VALID" }
    }
    val hasAchievementCrown = remember(student.achievements, hasValidCertificate) {
        student.achievements.isNotEmpty() || hasValidCertificate
    }

    // Light mockup canvas background (#F3F7FF) in light mode; clean dark surface in dark mode
    val pageBackground = if (appPrefs.isDarkMode) {
        MaterialTheme.colorScheme.background
    } else {
        Color(0xFFF3F7FF)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1-4. College Logo + Branding Header + Welcome + Student Name & ID + Semester Card
        item(key = "home_header") {
            HomeMockupTopHeader(
                user = user,
                branding = branding,
                course = userCourse,
                semester = userSemester,
                unreadCount = unreadCount,
                welcomePrefix = strings.welcomeBack,
                hasAchievementCrown = hasAchievementCrown,
                onNotificationsClick = { showNotifications = true },
                onSettingsClick = onNavigateToProfile,
                onSemesterClick = onNavigateToStudy
            )
        }

        // 5. Dream Big – Study Smart Hero Banner
        item(key = "home_hero_banner") {
            ResponsiveHomeSectionContainer {
                DreamBigHeroBanner(
                    hasProgressToResume = latestProgress != null,
                    onStartLearning = {
                        val resumeId = latestProgress?.chapterId
                            ?.takeIf { id -> catalog.approvedChapters.any { it.id == id } }
                        if (resumeId != null) {
                            onResumeChapter(resumeId)
                        } else {
                            onNavigateToStudy()
                        }
                    },
                    onOpenMockTests = onNavigateToMockTests,
                    onOpenCertificates = onOpenAchievements,
                    onOpenNotices = onOpenNoticeBoard
                )
            }
        }

        // 6-10. Quick Action Cards: My Courses, AI Study, Mock Test, My History, Certificates
        item(key = "home_quick_actions") {
            ResponsiveHomeSectionContainer {
                VibrantQuickActionRow(
                    onOpenCourses = onNavigateToStudy,
                    onOpenAiStudy = onNavigateToAiStudy,
                    onOpenMockTest = onNavigateToMockTests,
                    onOpenHistory = onNavigateToHistory,
                    onOpenCertificates = onOpenAchievements
                )
            }
        }

        // 11-12. Learning Progress Ring & Study Streak Card
        item(key = "home_progress_streak") {
            ResponsiveHomeSectionContainer {
                ProgressAndStreakRow(
                    completedChapters = progressSummary.completedChapters,
                    totalChapters = progressSummary.totalChapters,
                    completionPercent = progressSummary.completionPercent,
                    streakDays = streakStats.currentStreak,
                    onSeeProgressDetails = onNavigateToStudy,
                    onOpenStreakDetails = onOpenAchievements
                )
            }
        }

        // 13-14. Recent Activity & College Notice Board Cards
        item(key = "home_activity_notices") {
            ResponsiveHomeSectionContainer {
                RecentActivityAndNoticeRow(
                    recentItems = recentItems,
                    latestNotice = latestNotice,
                    hasEarnedCertificate = hasValidCertificate,
                    onSeeAllHistory = onNavigateToHistory,
                    onSeeAllNotices = onOpenNoticeBoard,
                    onOpenActivityItem = { item ->
                        when {
                            item.isTestAttempt -> onNavigateToMockTests()
                            item.chapterId != null && catalog.approvedChapters.any { it.id == item.chapterId } ->
                                onResumeChapter(item.chapterId)
                            else -> onNavigateToHistory()
                        }
                    },
                    onOpenCertificateOrExam = onOpenAchievements
                )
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
                                color = if (notif.isRead) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.markNotificationRead(notif.id) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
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
