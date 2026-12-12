package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HistoryEventEntity
import com.example.data.model.ActivityActionType
import com.example.ui.AcademicCatalogState
import com.example.ui.StudentPrivateState
import com.example.util.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.*

private enum class HistorySegment(val label: String) {
    ALL("All"),
    STUDY("Study"),
    TEST("Test")
}

private enum class DateFilter(val label: String) {
    ALL("All Dates"),
    TODAY("Today"),
    LAST_7_DAYS("Last 7 Days")
}

@Composable
fun HistoryScreen(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    onResumeChapter: (chapterId: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedSegment by remember { mutableStateOf(HistorySegment.ALL) }
    var showExtraFilters by remember { mutableStateOf(false) }
    var dateFilter by remember { mutableStateOf(DateFilter.ALL) }
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }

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

    val filteredHistory = remember(student.history, selectedSegment, dateFilter, selectedSubjectId) {
        student.history.filter { ev ->
            val matchesSegment = when (selectedSegment) {
                HistorySegment.ALL -> true
                HistorySegment.STUDY -> ev.actionType != ActivityActionType.STARTED_TEST.name &&
                    ev.actionType != ActivityActionType.COMPLETED_TEST.name
                HistorySegment.TEST -> ev.actionType == ActivityActionType.STARTED_TEST.name ||
                    ev.actionType == ActivityActionType.COMPLETED_TEST.name
            }
            val matchesDate = when (dateFilter) {
                DateFilter.ALL -> true
                DateFilter.TODAY -> ev.timestamp >= startOfToday
                DateFilter.LAST_7_DAYS -> ev.timestamp >= sevenDaysAgo
            }
            val matchesSubject = selectedSubjectId == null || ev.subjectId == selectedSubjectId
            matchesSegment && matchesDate && matchesSubject
        }
    }

    val groupedByDay = remember(filteredHistory, startOfToday) {
        val dayKeyFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        filteredHistory.groupBy { ev ->
            val dayLabel = dayKeyFormatter.format(Date(ev.timestamp))
            if (ev.timestamp >= startOfToday) "Today, $dayLabel" else dayLabel
        }
    }

    val latestProgress = student.readingProgress.firstOrNull()
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen 7 Header with Calendar Filter Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.navHistory, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${filteredHistory.size} recorded activities",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalIconButton(
                    onClick = { showExtraFilters = !showExtraFilters },
                    modifier = Modifier.testTag("history_filter_toggle")
                ) {
                    Icon(
                        imageVector = if (showExtraFilters) Icons.Default.FilterAltOff else Icons.Default.DateRange,
                        contentDescription = "Filter by date and subject"
                    )
                }
            }
        }

        // Screen 7 Segmented Filter Pills (All | Study | Test)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                tonalElevation = 1.dp,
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
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { selectedSegment = seg }
                                .testTag("history_segment_${seg.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = seg.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable Date & Subject Filters
        item {
            AnimatedVisibility(visible = showExtraFilters) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DateFilter.entries.forEach { df ->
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
                                label = { Text(sub.code) }
                            )
                        }
                    }
                }
            }
        }

        // Offline Database Notice
        item {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                    Text(strings.savedLocallyNotice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
        }

        // Continue Learning Resume Card
        if (latestProgress != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.continueLearning, style = MaterialTheme.typography.labelLarge)
                            Text(latestProgress.chapterTitle, style = MaterialTheme.typography.titleMedium)
                            Text("${latestProgress.subjectName} • ${latestProgress.progressPercent}% read", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { onResumeChapter(latestProgress.chapterId) },
                            modifier = Modifier.testTag("history_resume_button")
                        ) {
                            Text("Resume")
                        }
                    }
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            item {
                EmptyIllustrationCard(strings.noHistoryYet)
            }
        } else {
            groupedByDay.forEach { (dateHeader, dayEvents) ->
                item(key = "header_$dateHeader") {
                    Text(
                        text = dateHeader,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(dayEvents, key = { it.id }) { event ->
                    HistoryTimelineCard(
                        event = event,
                        formattedTime = timeFormatter.format(Date(event.timestamp)),
                        onClick = {
                            if (event.chapterId.startsWith("ch_")) {
                                onResumeChapter(event.chapterId)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryTimelineCard(
    event: HistoryEventEntity,
    formattedTime: String,
    onClick: () -> Unit
) {
    val (icon, tint, containerBg) = when (event.actionType) {
        ActivityActionType.COMPLETED_TEST.name -> Triple(Icons.Default.CheckBox, Color(0xFF0E7C5B), Color(0xFFDCF6E8))
        ActivityActionType.STARTED_TEST.name -> Triple(Icons.Default.Timer, Color(0xFF0E7C5B), Color(0xFFDCF6E8))
        ActivityActionType.BOOKMARKED.name -> Triple(Icons.Default.Star, Color(0xFF5634A8), Color(0xFFEDE4FF))
        ActivityActionType.COMPLETED_CHAPTER.name -> Triple(Icons.Default.TaskAlt, Color(0xFF0E7C5B), Color(0xFFDCF6E8))
        ActivityActionType.VIEWED_ANSWER.name,
        ActivityActionType.VIEWED_QUESTION.name -> Triple(Icons.Default.QuestionAnswer, Color(0xFFB56E00), Color(0xFFFFF0D2))
        else -> Triple(Icons.AutoMirrored.Filled.MenuBook, Color(0xFF0A2E73), Color(0xFFDCEBFF))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = containerBg,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(event.detailTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${event.subjectName} • ${event.chapterTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    "• $formattedTime",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
