package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.ActivityActionType
import com.example.data.model.AppLanguage
import com.example.domain.CertificateEngine
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.ResponsiveContentFrame
import com.example.ui.components.RoyalNavyCurvedTopBar
import com.example.util.LocalAppStrings
import com.example.util.privacyStringsFor
import java.text.SimpleDateFormat
import java.util.*

enum class HistorySegment(val label: String) {
    ALL("All"),
    STUDY("Study"),
    TEST("Test"),
    CERTIFICATE("Certificate")
}

enum class HistoryDateFilter(val label: String) {
    ALL("All Dates"),
    TODAY("Today"),
    LAST_7_DAYS("Last 7 Days")
}

enum class UnifiedHistoryKind {
    STUDY,
    TEST,
    CERTIFICATE
}

data class UnifiedHistoryItem(
    val key: String,
    val kind: UnifiedHistoryKind,
    val title: String,
    val subtitle: String,
    val metaLine: String,
    val subjectId: String,
    val subjectName: String,
    val chapterId: String? = null,
    val attemptId: String? = null,
    val certificateId: String? = null,
    val progressPercent: Int? = null,
    val scoreSummary: String? = null,
    val rank: Int? = null,
    val isCertificateValid: Boolean = false,
    val statusBadge: String? = null,
    val timestamp: Long
)

fun buildUnifiedHistoryItems(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    allVerifiedAttempts: List<MockTestAttemptEntity>,
    nowMillis: Long = System.currentTimeMillis()
): List<UnifiedHistoryItem> {
    val progressByChapter = student.readingProgress.associateBy { it.chapterId }
    val subjectsById = catalog.subjects.associateBy { it.id }

    // 1. Study events (reading chapters, bookmarks, AI notes, revision)
    val studyItems = student.history
        .filter { ev ->
            ev.actionType != ActivityActionType.STARTED_TEST.name &&
                ev.actionType != ActivityActionType.COMPLETED_TEST.name
        }
        .map { ev ->
            val progress = progressByChapter[ev.chapterId]
            val title = if (ev.chapterTitle.isNotBlank() && ev.chapterTitle != ev.detailTitle) {
                ev.detailTitle.ifBlank { ev.chapterTitle }
            } else {
                ev.detailTitle.ifBlank { ev.subjectName }
            }
            val pct = progress?.progressPercent
            val meta = buildString {
                append(formatRelativeTimestamp(ev.timestamp, nowMillis))
                if (pct != null && pct > 0) {
                    append(" • ")
                    append(if (pct >= 100) "Completed (100%)" else "$pct% read")
                }
            }
            UnifiedHistoryItem(
                key = "study_${ev.id}",
                kind = UnifiedHistoryKind.STUDY,
                title = title,
                subtitle = listOf(ev.subjectName, ev.chapterTitle)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(" - "),
                metaLine = meta,
                subjectId = ev.subjectId,
                subjectName = ev.subjectName,
                chapterId = ev.chapterId.takeIf { it.isNotBlank() },
                progressPercent = pct,
                timestamp = ev.timestamp
            )
        }

    // 2. Real Test attempts with live rank from CertificateEngine
    val attemptsSourceForRank = (allVerifiedAttempts + student.attempts).distinctBy { it.id }
    val rankLookupByTest = attemptsSourceForRank
        .groupBy { it.testId }
        .mapValues { (_, list) -> CertificateEngine.computeRanksByBestScore(list) }

    val testItems = student.attempts.map { att ->
        val pct = CertificateEngine.calculatePercentage(att.score, att.totalMarks)
        val liveRank = rankLookupByTest[att.testId]?.get(att.userId)
        val subjectName = subjectsById[att.subjectId]?.name ?: "Mixed Subjects"
        val meta = buildString {
            append("Score: ${att.score}/${att.totalMarks} ($pct%)")
            if (liveRank != null) append(" • Rank: #$liveRank")
            append(" • ")
            append(formatRelativeTimestamp(att.completedAt, nowMillis))
        }
        UnifiedHistoryItem(
            key = "test_${att.id}",
            kind = UnifiedHistoryKind.TEST,
            title = "Mock Test - ${att.testTitle}",
            subtitle = "$subjectName • ${att.correctCount}/${att.totalQuestions} correct",
            metaLine = meta,
            subjectId = att.subjectId,
            subjectName = subjectName,
            attemptId = att.id,
            scoreSummary = "$pct%",
            rank = liveRank,
            statusBadge = if (att.isVerified) "Verified" else "Pending Review",
            timestamp = att.completedAt
        )
    }

    // Include started-but-unsubmitted tests if any
    val completedTestIds = student.attempts.map { it.testId }.toSet()
    val startedOnlyTestEvents = student.history
        .filter { it.actionType == ActivityActionType.STARTED_TEST.name && it.chapterId !in completedTestIds }
        .map { ev ->
            UnifiedHistoryItem(
                key = "started_${ev.id}",
                kind = UnifiedHistoryKind.TEST,
                title = ev.detailTitle.ifBlank { "Started Test" },
                subtitle = ev.subjectName.ifBlank { "Mock Test" },
                metaLine = "In Progress • ${formatRelativeTimestamp(ev.timestamp, nowMillis)}",
                subjectId = ev.subjectId,
                subjectName = ev.subjectName,
                statusBadge = "In Progress",
                timestamp = ev.timestamp
            )
        }

    // 3. Certificate history (strictly from real earned/revoked records)
    val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val certItems = student.certificates.map { cert ->
        val isValid = cert.status == "VALID"
        val subjectName = cert.subjectName.ifBlank { "Academic Achievement" }
        val matchingSubjectId = catalog.subjects.find {
            it.name.equals(subjectName, ignoreCase = true)
        }?.id.orEmpty()
        UnifiedHistoryItem(
            key = "cert_${cert.id}",
            kind = UnifiedHistoryKind.CERTIFICATE,
            title = if (isValid) "Certificate Earned" else "Certificate Revoked",
            subtitle = "${cert.title} • ID: ${cert.id}",
            metaLine = buildString {
                if (cert.scoreSummary.isNotBlank()) {
                    append(cert.scoreSummary)
                    append(" • ")
                }
                append("Issued ${dateFmt.format(Date(cert.issuedAt))}")
            },
            subjectId = matchingSubjectId,
            subjectName = subjectName,
            certificateId = cert.id,
            isCertificateValid = isValid,
            statusBadge = cert.status,
            timestamp = cert.issuedAt
        )
    }

    return (studyItems + testItems + startedOnlyTestEvents + certItems)
        .sortedByDescending { it.timestamp }
}

fun filterUnifiedHistoryItems(
    items: List<UnifiedHistoryItem>,
    segment: HistorySegment,
    dateFilter: HistoryDateFilter,
    selectedSubjectId: String?,
    searchQuery: String,
    startOfTodayMillis: Long,
    sevenDaysAgoMillis: Long
): List<UnifiedHistoryItem> {
    val q = searchQuery.trim()
    return items.filter { item ->
        val matchesSegment = when (segment) {
            HistorySegment.ALL -> true
            HistorySegment.STUDY -> item.kind == UnifiedHistoryKind.STUDY
            HistorySegment.TEST -> item.kind == UnifiedHistoryKind.TEST
            HistorySegment.CERTIFICATE -> item.kind == UnifiedHistoryKind.CERTIFICATE
        }
        val matchesDate = when (dateFilter) {
            HistoryDateFilter.ALL -> true
            HistoryDateFilter.TODAY -> item.timestamp >= startOfTodayMillis
            HistoryDateFilter.LAST_7_DAYS -> item.timestamp >= sevenDaysAgoMillis
        }
        val matchesSubject = selectedSubjectId == null || item.subjectId == selectedSubjectId
        val matchesSearch = q.isBlank() ||
            item.title.contains(q, ignoreCase = true) ||
            item.subtitle.contains(q, ignoreCase = true) ||
            item.subjectName.contains(q, ignoreCase = true) ||
            item.metaLine.contains(q, ignoreCase = true) ||
            (item.certificateId?.contains(q, ignoreCase = true) == true)

        matchesSegment && matchesDate && matchesSubject && matchesSearch
    }
}

private fun formatRelativeTimestamp(ts: Long, now: Long): String {
    val diff = (now - ts).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "$mins min ago"
        hours < 24 -> "$hours ${if (hours == 1L) "hour" else "hours"} ago"
        days == 1L -> "1 day ago"
        days < 7 -> "$days days ago"
        else -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))
    }
}

@Composable
fun HistoryScreen(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    viewModel: ScholarViewModel? = null,
    preferences: AppPreferences? = null,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    allVerifiedAttempts: List<MockTestAttemptEntity> = emptyList(),
    onResumeChapter: (chapterId: String) -> Unit,
    onOpenTestResult: (attemptId: String) -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onVerifyCertificate: (certificateId: String) -> Unit = {},
    onBackToHome: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val pStrings = remember(currentLanguage) { privacyStringsFor(currentLanguage) }
    var selectedSegment by remember { mutableStateOf(HistorySegment.ALL) }
    var showExtraFilters by remember { mutableStateOf(false) }
    var dateFilter by remember { mutableStateOf(HistoryDateFilter.ALL) }
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showManageDialog by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val startOfToday = remember(now) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val sevenDaysAgo = now - 7L * 24L * 60L * 60L * 1000L

    val allItems = remember(catalog, student, allVerifiedAttempts) {
        buildUnifiedHistoryItems(catalog, student, allVerifiedAttempts)
    }

    val filteredItems = remember(
        allItems,
        selectedSegment,
        dateFilter,
        selectedSubjectId,
        searchQuery
    ) {
        filterUnifiedHistoryItems(
            items = allItems,
            segment = selectedSegment,
            dateFilter = dateFilter,
            selectedSubjectId = selectedSubjectId,
            searchQuery = searchQuery,
            startOfTodayMillis = startOfToday,
            sevenDaysAgoMillis = sevenDaysAgo
        )
    }

    val groupedByDay = remember(filteredItems, startOfToday) {
        val dayKeyFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        filteredItems.groupBy { ev ->
            val dayLabel = dayKeyFormatter.format(Date(ev.timestamp))
            if (ev.timestamp >= startOfToday) "Today, $dayLabel" else dayLabel
        }
    }

    val latestProgress = student.readingProgress.firstOrNull()
    val studyCount = remember(allItems) { allItems.count { it.kind == UnifiedHistoryKind.STUDY } }
    val testCount = remember(allItems) { allItems.count { it.kind == UnifiedHistoryKind.TEST } }
    val certCount = remember(allItems) { allItems.count { it.kind == UnifiedHistoryKind.CERTIFICATE && it.isCertificateValid } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EnvsBrandPalette.pageCanvas())
    ) {
        RoyalNavyCurvedTopBar(
            title = strings.navHistory,
            titleIcon = Icons.Default.History,
            onBack = onBackToHome,
            backTestTag = "history_back_button"
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = { showExtraFilters = !showExtraFilters },
                    modifier = Modifier.testTag("history_filter_toggle")
                ) {
                    Icon(
                        imageVector = if (showExtraFilters) Icons.Default.FilterAltOff else Icons.Default.Tune,
                        contentDescription = "Filter history",
                        tint = Color.White
                    )
                }
            }
            if (viewModel != null) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = { showManageDialog = true },
                        modifier = Modifier.testTag("history_manage_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Manage history privacy",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        ResponsiveContentFrame(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mockup Segmented Filter Bar: All | Study | Test | Certificate
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HistorySegment.entries.forEach { seg ->
                                val selected = selectedSegment == seg
                                Surface(
                                    color = if (selected) EnvsBrandPalette.NavyMid else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { selectedSegment = seg }
                                        .testTag("history_segment_${seg.name.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .heightIn(min = 42.dp)
                                            .padding(horizontal = 4.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = seg.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Activity Summary Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HistorySummaryPill(
                            label = "Study",
                            count = studyCount,
                            accent = Color(0xFF285DF2),
                            modifier = Modifier.weight(1f)
                        )
                        HistorySummaryPill(
                            label = "Tests",
                            count = testCount,
                            accent = Color(0xFF0E7C5B),
                            modifier = Modifier.weight(1f)
                        )
                        HistorySummaryPill(
                            label = "Certificates",
                            count = certCount,
                            accent = EnvsBrandPalette.GoldRich,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Expandable Search + Date + Subject Filters
                item {
                    androidx.compose.animation.AnimatedVisibility(visible = showExtraFilters) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search chapter, test, or certificate...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (searchQuery.isNotBlank()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("history_search_input")
                                )

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HistoryDateFilter.entries.forEach { df ->
                                        FilterChip(
                                            selected = dateFilter == df,
                                            onClick = { dateFilter = df },
                                            label = { Text(df.label) },
                                            modifier = Modifier.testTag("history_date_${df.name.lowercase()}")
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedSubjectId == null,
                                        onClick = { selectedSubjectId = null },
                                        label = { Text("All Subjects") }
                                    )
                                    catalog.subjects.forEach { sub ->
                                        FilterChip(
                                            selected = selectedSubjectId == sub.id,
                                            onClick = { selectedSubjectId = sub.id },
                                            label = { Text(sub.code.ifBlank { sub.name }) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Continue Reading Card
                if (latestProgress != null && selectedSegment != HistorySegment.TEST && selectedSegment != HistorySegment.CERTIFICATE) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(EnvsBrandPalette.NavyDeep, EnvsBrandPalette.NavyMid)
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = strings.continueLearning,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EnvsBrandPalette.GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = latestProgress.chapterTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${latestProgress.subjectName} • ${latestProgress.progressPercent}% completed",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFDCEBFF)
                                        )
                                        LinearProgressIndicator(
                                            progress = { (latestProgress.progressPercent / 100f).coerceIn(0f, 1f) },
                                            color = EnvsBrandPalette.GoldBright,
                                            trackColor = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .fillMaxWidth(0.88f)
                                                .padding(top = 4.dp)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Button(
                                        onClick = { onResumeChapter(latestProgress.chapterId) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EnvsBrandPalette.GoldBright,
                                            contentColor = EnvsBrandPalette.NavyDeep
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("history_resume_button")
                                    ) {
                                        Text("Resume", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Private Student History Notice
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.savedLocallyNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (filteredItems.isEmpty()) {
                    item {
                        val emptyMsg = when (selectedSegment) {
                            HistorySegment.STUDY -> "No study reading history yet. Open a subject chapter or PDF to start tracking your progress."
                            HistorySegment.TEST -> "No mock test attempts recorded yet. Complete a test to view your marks, rank, and detailed review."
                            HistorySegment.CERTIFICATE -> "No eligible certificates earned yet. Pass an examination to unlock your verified certificate."
                            HistorySegment.ALL -> strings.noHistoryYet
                        }
                        EmptyIllustrationCard(emptyMsg)
                    }
                } else {
                    groupedByDay.forEach { (dateHeader, dayEvents) ->
                        item(key = "header_$dateHeader") {
                            Text(
                                text = dateHeader,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EnvsBrandPalette.headlineOnSurface(),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(dayEvents, key = { it.key }) { item ->
                            UnifiedHistoryCard(
                                item = item,
                                onClick = {
                                    when (item.kind) {
                                        UnifiedHistoryKind.STUDY -> {
                                            item.chapterId?.let(onResumeChapter)
                                        }
                                        UnifiedHistoryKind.TEST -> {
                                            item.attemptId?.let(onOpenTestResult)
                                        }
                                        UnifiedHistoryKind.CERTIFICATE -> {
                                            if (item.isCertificateValid && item.certificateId != null) {
                                                onVerifyCertificate(item.certificateId)
                                            } else {
                                                onOpenAchievements()
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showManageDialog && viewModel != null) {
        ManageHistoryDialog(
            student = student,
            pStrings = pStrings,
            viewModel = viewModel,
            onOpenHistory = {},
            onDismiss = { showManageDialog = false }
        )
    }
}

@Composable
private fun HistorySummaryPill(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun UnifiedHistoryCard(
    item: UnifiedHistoryItem,
    onClick: () -> Unit
) {
    val iconSpec: Triple<ImageVector, Color, Color> = when (item.kind) {
        UnifiedHistoryKind.STUDY -> Triple(
            Icons.AutoMirrored.Filled.MenuBook,
            Color(0xFF4F2EC9),
            Color(0xFFEDE6FF)
        )
        UnifiedHistoryKind.TEST -> Triple(
            Icons.Default.FactCheck,
            Color(0xFF0E7C5B),
            Color(0xFFDDF5E9)
        )
        UnifiedHistoryKind.CERTIFICATE -> if (item.isCertificateValid) {
            Triple(
                Icons.Default.WorkspacePremium,
                Color(0xFFB36B00),
                Color(0xFFFFF2CF)
            )
        } else {
            Triple(
                Icons.Default.GppBad,
                MaterialTheme.colorScheme.error,
                MaterialTheme.colorScheme.errorContainer
            )
        }
    }

    val isActionable = when (item.kind) {
        UnifiedHistoryKind.STUDY -> !item.chapterId.isNullOrBlank()
        UnifiedHistoryKind.TEST -> !item.attemptId.isNullOrBlank()
        UnifiedHistoryKind.CERTIFICATE -> item.isCertificateValid && !item.certificateId.isNullOrBlank()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isActionable || item.kind == UnifiedHistoryKind.CERTIFICATE, onClick = onClick)
            .testTag("history_item_${item.key}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = iconSpec.third,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconSpec.first,
                        contentDescription = null,
                        tint = iconSpec.second,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!item.statusBadge.isNullOrBlank()) {
                        val badgeColor = when (item.statusBadge) {
                            "VALID", "Verified" -> Color(0xFF0E7C5B)
                            "REVOKED" -> MaterialTheme.colorScheme.error
                            else -> Color(0xFFB36B00)
                        }
                        Surface(
                            color = badgeColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.statusBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (item.subtitle.isNotBlank()) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = item.metaLine,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = when (item.kind) {
                        UnifiedHistoryKind.TEST -> Color(0xFF0E7C5B)
                        UnifiedHistoryKind.CERTIFICATE -> if (item.isCertificateValid) Color(0xFFB36B00) else MaterialTheme.colorScheme.error
                        UnifiedHistoryKind.STUDY -> MaterialTheme.colorScheme.primary
                    }
                )
            }

            when {
                item.kind == UnifiedHistoryKind.TEST && !item.attemptId.isNullOrBlank() -> {
                    Surface(
                        color = Color(0xFFE6F6EE),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "View",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0E7C5B),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                item.kind == UnifiedHistoryKind.CERTIFICATE && item.isCertificateValid -> {
                    Surface(
                        color = Color(0xFFFFF2CF),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Verify",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB36B00),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                else -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
