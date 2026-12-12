package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.LeaderboardEntry
import java.text.SimpleDateFormat
import java.util.*

data class MonthlyStreakStats(
    val monthTitle: String,
    val daysInMonth: Int,
    val firstDayOffset: Int,
    val activeDaysThisMonth: Set<Int>,
    val currentStreak: Int
)

fun computeMonthlyStreakStats(timestamps: List<Long>): MonthlyStreakStats {
    val now = Calendar.getInstance()
    val curYear = now.get(Calendar.YEAR)
    val curMonth = now.get(Calendar.MONTH)
    val daysInMonth = now.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthStart = (now.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    val firstDayOffset = (monthStart.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now.time)

    val activeMonthDays = mutableSetOf<Int>()
    val allDayKeys = mutableSetOf<Long>()
    val cal = Calendar.getInstance()
    timestamps.forEach { ts ->
        cal.timeInMillis = ts
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        if (y == curYear && m == curMonth) activeMonthDays.add(d)
        allDayKeys.add(y * 1000L + cal.get(Calendar.DAY_OF_YEAR))
    }

    var streak = 0
    val probe = Calendar.getInstance()
    for (i in 0 until 60) {
        val key = probe.get(Calendar.YEAR) * 1000L + probe.get(Calendar.DAY_OF_YEAR)
        if (key in allDayKeys) {
            streak++
            probe.add(Calendar.DAY_OF_YEAR, -1)
        } else if (i == 0) {
            probe.add(Calendar.DAY_OF_YEAR, -1)
            val yKey = probe.get(Calendar.YEAR) * 1000L + probe.get(Calendar.DAY_OF_YEAR)
            if (yKey !in allDayKeys) break
        } else {
            break
        }
    }

    return MonthlyStreakStats(monthTitle, daysInMonth, firstDayOffset, activeMonthDays, streak)
}

@Composable
fun HeroMetricColumn(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFD6E4FF))
    }
}

@Composable
fun MonthlyStreakCalendarCard(streakStats: MonthlyStreakStats) {
    val weekHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
    val totalCells = streakStats.firstDayOffset + streakStats.daysInMonth
    val rows = (totalCells + 6) / 7

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Study Streak Calendar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(streakStats.monthTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                weekHeaders.forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - streakStats.firstDayOffset + 1
                        Box(
                            modifier = Modifier.weight(1f).padding(vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNum in 1..streakStats.daysInMonth) {
                                val isActive = dayNum in streakStats.activeDaysThisMonth
                                Surface(
                                    color = if (isActive) Color(0xFF0E7C5B) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardCard(leaderboard: List<LeaderboardEntry>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("leaderboard_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Student Leaderboard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                AssistChip(onClick = {}, label = { Text("Mock Test Rankings") })
            }

            if (leaderboard.isEmpty()) {
                Text(
                    "Take a Mock Test to appear on the Student Leaderboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                leaderboard.take(10).forEachIndexed { idx, entry ->
                    val rank = idx + 1
                    val rowBg = when {
                        entry.isCurrentUser -> Color(0xFFDCEBFF)
                        rank == 1 -> Color(0xFFFFF6D6)
                        rank == 2 -> Color(0xFFF1F3F6)
                        rank == 3 -> Color(0xFFFFEDE0)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }
                    Surface(
                        color = rowBg,
                        shape = MaterialTheme.shapes.medium,
                        border = if (entry.isCurrentUser) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = when (rank) {
                                    1 -> "🥇"
                                    2 -> "🥈"
                                    3 -> "🥉"
                                    else -> "#$rank"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0A2463),
                                modifier = Modifier.width(30.dp)
                            )
                            Surface(
                                color = Color(0xFF0A2463),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = entry.displayName.take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0B1528))
                                Text("${entry.questionsAnswered} questions", style = MaterialTheme.typography.labelSmall, color = Color(0xFF44526D))
                            }
                            Text(
                                text = entry.score.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0A2463)
                            )
                            Surface(
                                color = Color(0xFFDCF6E8),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "${entry.accuracyPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0E7C5B),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
