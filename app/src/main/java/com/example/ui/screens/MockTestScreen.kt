package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.MockTestEntity
import com.example.data.local.QuestionEntity
import com.example.data.model.TestMode
import com.example.data.model.TestScope
import com.example.domain.CertificateEngine
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.ResponsiveContentFrame
import com.example.ui.components.RoyalNavyCurvedTopBar
import com.example.ui.components.subjectVisualStyleFor
import com.example.util.LocalAppStrings
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

private enum class MockTestCategoryTab(val label: String) {
    ALL_TESTS("All Tests"),
    SUBJECT_WISE("Subject Wise"),
    PREVIOUS_YEAR("Previous Year")
}

@Composable
fun MockTestScreen(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    viewModel: ScholarViewModel,
    allVerifiedAttempts: List<MockTestAttemptEntity> = emptyList(),
    initialShowAttempts: Boolean = false,
    initialAttemptId: String? = null,
    onOpenPyqPapers: () -> Unit = {},
    onOpenCertificates: () -> Unit = {},
    onBackToHome: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf(MockTestCategoryTab.ALL_TESTS) }
    var selectedSubjectFilterId by remember { mutableStateOf<String?>(null) }
    var activeTest by remember { mutableStateOf<MockTestEntity?>(null) }
    var activeMode by remember { mutableStateOf(TestMode.TIMED_EXAM) }
    var activeQuestions by remember { mutableStateOf<List<QuestionEntity>>(emptyList()) }
    var reviewAttempt by remember(initialAttemptId) {
        mutableStateOf(
            initialAttemptId?.let { id -> student.attempts.find { it.id == id } }
        )
    }
    var showPastAttempts by remember(initialShowAttempts) { mutableStateOf(initialShowAttempts) }
    var pendingModeChooserTest by remember { mutableStateOf<Triple<MockTestEntity, List<QuestionEntity>, String>?>(null) }

    fun resolveQuestionsForTest(test: MockTestEntity): List<QuestionEntity> {
        val qIds = try {
            val arr = JSONArray(test.questionIdsJson)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
        val matched = catalog.approvedQuestions.filter { it.id in qIds }
        return matched.ifEmpty {
            catalog.approvedQuestions.filter {
                it.type == "MCQ" && (test.subjectId.isBlank() || it.subjectId == test.subjectId)
            }.ifEmpty {
                catalog.approvedQuestions.filter { it.type == "MCQ" }.take(5)
            }
        }
    }

    if (activeTest != null) {
        BackHandler { activeTest = null }
        ActiveMockTestRunner(
            test = activeTest!!,
            questions = activeQuestions,
            mode = activeMode,
            subjectName = catalog.subjects.find { it.id == activeTest!!.subjectId }?.name ?: "Mixed Subjects",
            onCancel = { activeTest = null },
            onCompleted = { answers, durationSec, startedAt ->
                viewModel.submitMockTestAttempt(
                    test = activeTest!!,
                    questions = activeQuestions,
                    selectedAnswers = answers,
                    mode = activeMode,
                    durationSeconds = durationSec,
                    startedAt = startedAt,
                    subjectName = catalog.subjects.find { it.id == activeTest!!.subjectId }?.name ?: "Mixed Subjects"
                ) { savedAttempt ->
                    activeTest = null
                    reviewAttempt = savedAttempt
                }
            }
        )
        return
    }

    if (reviewAttempt != null) {
        val certSettings by viewModel.certificateSettings.collectAsState()
        BackHandler { reviewAttempt = null }
        AttemptReviewPage(
            attempt = reviewAttempt!!,
            allQuestions = catalog.approvedQuestions,
            mockTests = catalog.publishedMockTests,
            allVerifiedAttempts = allVerifiedAttempts,
            minPassPercentage = certSettings.minPassPercentage,
            onOpenCertificates = onOpenCertificates,
            onBack = { reviewAttempt = null }
        )
        return
    }

    val canvasBg = EnvsBrandPalette.pageCanvas()
    val headlineColor = EnvsBrandPalette.headlineOnSurface()

    val ranksByTestId = remember(allVerifiedAttempts) {
        allVerifiedAttempts
            .filter { it.isVerified && it.totalMarks > 0 }
            .groupBy { it.testId }
            .mapValues { (_, list) -> CertificateEngine.computeRanksByBestScore(list) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        RoyalNavyCurvedTopBar(
            title = "Mock Test",
            titleIcon = Icons.Default.EmojiEvents,
            onBack = onBackToHome,
            backTestTag = "mock_test_back_button"
        ) {
            BadgedBox(
                badge = {
                    if (student.attempts.isNotEmpty()) {
                        Badge(containerColor = EnvsBrandPalette.GoldBright, contentColor = EnvsBrandPalette.NavyDeep) {
                            Text(student.attempts.size.coerceAtMost(99).toString())
                        }
                    }
                }
            ) {
                Surface(
                    color = if (showPastAttempts) EnvsBrandPalette.GoldBright else Color.White.copy(alpha = 0.16f),
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = { showPastAttempts = !showPastAttempts },
                        modifier = Modifier.testTag("toggle_test_attempts_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Performance and Past Attempts",
                            tint = if (showPastAttempts) EnvsBrandPalette.NavyDeep else Color.White
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Trophy Hero Banner ("Be the Best / Take Test & Grow / Start a Test ->")
            item {
                ResponsiveContentFrame {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.2.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.7f)),
                        shadowElevation = 5.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            EnvsBrandPalette.NavyDeep,
                                            EnvsBrandPalette.NavyMid,
                                            Color(0xFF0A2463)
                                        )
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(
                                        Brush.radialGradient(listOf(Color(0x99F7C331), Color(0x00F7C331))),
                                        shape = CircleShape
                                    )
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.5.dp, EnvsBrandPalette.GoldBright),
                                    modifier = Modifier.size(58.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = "Mock Test Trophy",
                                            tint = EnvsBrandPalette.GoldBright,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Be the Best",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EnvsBrandPalette.GoldBright
                                )
                                Text(
                                    text = "Take Test & Grow",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    onClick = {
                                        showPastAttempts = false
                                        val firstTest = catalog.publishedMockTests.firstOrNull()
                                        if (firstTest != null) {
                                            val qs = resolveQuestionsForTest(firstTest)
                                            val subName = catalog.subjects.find { it.id == firstTest.subjectId }?.name ?: "Mixed Subjects"
                                            pendingModeChooserTest = Triple(firstTest, qs, subName)
                                        }
                                    },
                                    enabled = catalog.publishedMockTests.isNotEmpty(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = EnvsBrandPalette.GoldBright,
                                    modifier = Modifier.testTag("mock_test_hero_start")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Start a Test",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EnvsBrandPalette.NavyDeep
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = EnvsBrandPalette.NavyDeep,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showPastAttempts) {
                item {
                    ResponsiveContentFrame {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Performance & Previous Attempts (${student.attempts.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = headlineColor
                            )
                            TextButton(onClick = { showPastAttempts = false }) {
                                Text("Back to Tests")
                            }
                        }
                    }
                }

                if (student.attempts.isEmpty()) {
                    item {
                        ResponsiveContentFrame {
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                EmptyIllustrationCard("No completed mock tests yet. Take a Practice or Timed Exam to view your real score breakdown and rank.")
                            }
                        }
                    }
                } else {
                    items(student.attempts, key = { it.id }) { attempt ->
                        val pct = CertificateEngine.calculatePercentage(attempt.score, attempt.totalMarks)
                        val rank = ranksByTestId[attempt.testId]?.get(attempt.userId)
                        ResponsiveContentFrame {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .clickable { reviewAttempt = attempt }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = attempt.testTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = headlineColor
                                        )
                                        Text(
                                            text = buildString {
                                                append("Score: $pct% (${attempt.score}/${attempt.totalMarks})")
                                                if (rank != null) append(" • Rank: $rank")
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${attempt.mode} • ${attempt.correctCount}/${attempt.totalQuestions} correct • ${
                                                SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(attempt.completedAt))
                                            }",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "View Result")
                                }
                            }
                        }
                    }
                }
            } else {
                // Category Segmented Bar (All Tests | Subject Wise | Previous Year)
                item {
                    ResponsiveContentFrame {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MockTestCategoryTab.entries.forEach { tab ->
                                    val selected = selectedCategory == tab
                                    Surface(
                                        color = if (selected) EnvsBrandPalette.NavyMid else Color.Transparent,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { selectedCategory = tab }
                                            .testTag("mock_test_tab_${tab.name.lowercase()}")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
                                        ) {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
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
                }

                if (selectedCategory == MockTestCategoryTab.SUBJECT_WISE && catalog.subjects.isNotEmpty()) {
                    item {
                        ResponsiveContentFrame {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedSubjectFilterId == null,
                                    onClick = { selectedSubjectFilterId = null },
                                    label = { Text("All Subjects") }
                                )
                                catalog.subjects.forEach { sub ->
                                    FilterChip(
                                        selected = selectedSubjectFilterId == sub.id,
                                        onClick = { selectedSubjectFilterId = sub.id },
                                        label = { Text("${sub.name} (${sub.code})") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedCategory == MockTestCategoryTab.PREVIOUS_YEAR) {
                    if (catalog.previousYearPapers.isEmpty()) {
                        item {
                            ResponsiveContentFrame {
                                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                    EmptyIllustrationCard("No previous year papers published yet.")
                                }
                            }
                        }
                    } else {
                        items(catalog.previousYearPapers, key = { it.id }) { pyq ->
                            val subName = catalog.subjects.find { it.id == pyq.subjectId }?.name ?: "General"
                            ResponsiveContentFrame {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            color = Color(0xFFFFF3D1),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.size(52.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = EnvsBrandPalette.GoldRich, modifier = Modifier.size(28.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(pyq.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = headlineColor)
                                            Text("$subName • ${pyq.year} • ${pyq.totalMarks} Marks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Button(
                                            onClick = onOpenPyqPapers,
                                            shape = RoundedCornerShape(18.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EnvsBrandPalette.NavyMid)
                                        ) {
                                            Text("Open")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val tests = catalog.publishedMockTests.filter { test ->
                        when (selectedCategory) {
                            MockTestCategoryTab.ALL_TESTS -> true
                            MockTestCategoryTab.SUBJECT_WISE ->
                                selectedSubjectFilterId == null || test.subjectId == selectedSubjectFilterId
                            MockTestCategoryTab.PREVIOUS_YEAR -> true
                        }
                    }

                    if (tests.isEmpty()) {
                        item {
                            ResponsiveContentFrame {
                                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                    EmptyIllustrationCard("No mock tests match this filter yet.")
                                }
                            }
                        }
                    } else {
                        itemsIndexed(tests, key = { _, t -> t.id }) { idx, test ->
                            val testQuestions = remember(catalog.approvedQuestions, test) { resolveQuestionsForTest(test) }
                            val subObj = catalog.subjects.find { it.id == test.subjectId }
                            val subjectName = subObj?.name ?: "Mixed Subjects"
                            val style = subjectVisualStyleFor(subObj?.code ?: "", subjectName, idx)

                            ResponsiveContentFrame {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Brush.verticalGradient(style.gradient))
                                        ) {
                                            Icon(
                                                imageVector = if (test.scope == TestScope.SEMESTER.name) Icons.Default.Star else style.icon,
                                                contentDescription = subjectName,
                                                tint = Color.White,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = test.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = headlineColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$subjectName • ${test.scope.replace('_', ' ')}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Schedule,
                                                    contentDescription = null,
                                                    tint = EnvsBrandPalette.NavyMid,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "${test.durationMinutes} Min • ${testQuestions.size} Questions",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EnvsBrandPalette.NavyMid,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    pendingModeChooserTest = Triple(test, testQuestions, subjectName)
                                                },
                                                enabled = testQuestions.isNotEmpty(),
                                                shape = RoundedCornerShape(18.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EnvsBrandPalette.NavyMid),
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 40.dp)
                                                    .testTag("start_timed_${test.id}")
                                            ) {
                                                Text("Start", fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                text = strings.startPractice,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable(enabled = testQuestions.isNotEmpty()) {
                                                        activeQuestions = testQuestions
                                                        activeMode = TestMode.PRACTICE
                                                        activeTest = test
                                                        viewModel.recordTestStarted(test, subjectName)
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    .testTag("start_practice_${test.id}")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom "Test Features" 3-card row (Instant Result, Detailed Solution, Performance Report)
                item {
                    ResponsiveContentFrame {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Test Features",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = headlineColor
                            )
                            val latestAttempt = student.attempts.firstOrNull()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TestFeatureCard(
                                    title = "Instant\nResult",
                                    icon = Icons.Default.Assessment,
                                    iconBg = Color(0xFFDCF6E8),
                                    iconTint = Color(0xFF0E8A4B),
                                    headlineColor = headlineColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (latestAttempt != null) reviewAttempt = latestAttempt
                                        else showPastAttempts = true
                                    }
                                )
                                TestFeatureCard(
                                    title = "Detailed\nSolution",
                                    icon = Icons.Default.FactCheck,
                                    iconBg = Color(0xFFFFF4D6),
                                    iconTint = EnvsBrandPalette.GoldRich,
                                    headlineColor = headlineColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (latestAttempt != null) reviewAttempt = latestAttempt
                                        else showPastAttempts = true
                                    }
                                )
                                TestFeatureCard(
                                    title = "Performance\nReport",
                                    icon = Icons.Default.Insights,
                                    iconBg = Color(0xFFEDE4FF),
                                    iconTint = Color(0xFF6B2AD6),
                                    headlineColor = headlineColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = { showPastAttempts = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingModeChooserTest?.let { (test, qs, subName) ->
        AlertDialog(
            onDismissRequest = { pendingModeChooserTest = null },
            title = { Text(test.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "$subName • ${qs.size} MCQs • ${test.durationMinutes} Minutes • ${test.totalMarks} Marks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Choose Timed Exam for official ranking and certificate eligibility, or Practice Mode for instant explanations per question.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingModeChooserTest = null
                        activeQuestions = qs
                        activeMode = TestMode.TIMED_EXAM
                        activeTest = test
                        viewModel.recordTestStarted(test, subName)
                    },
                    modifier = Modifier.testTag("confirm_start_timed_exam")
                ) {
                    Text(strings.startTimedExam)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        pendingModeChooserTest = null
                        activeQuestions = qs
                        activeMode = TestMode.PRACTICE
                        activeTest = test
                        viewModel.recordTestStarted(test, subName)
                    }
                ) {
                    Text(strings.startPractice)
                }
            }
        )
    }
}

@Composable
private fun TestFeatureCard(
    title: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    headlineColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = iconBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = headlineColor,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ActiveMockTestRunner(
    test: MockTestEntity,
    questions: List<QuestionEntity>,
    mode: TestMode,
    subjectName: String,
    onCancel: () -> Unit,
    onCompleted: (answers: Map<String, Int>, durationSeconds: Int, startedAt: Long) -> Unit
) {
    val strings = LocalAppStrings.current
    val startedAt = remember { System.currentTimeMillis() }
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    val markedForReview = remember { mutableStateMapOf<String, Boolean>() }
    val totalAllowedSeconds = (test.durationMinutes * 60).coerceAtLeast(60)
    var remainingSeconds by remember(test.id) { mutableIntStateOf(totalAllowedSeconds) }
    var elapsedSeconds by remember(test.id) { mutableIntStateOf(0) }

    LaunchedEffect(test.id, mode) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
            if (mode == TestMode.TIMED_EXAM) {
                if (remainingSeconds > 0) {
                    remainingSeconds--
                }
                if (remainingSeconds <= 0) {
                    onCompleted(selectedAnswers.toMap(), elapsedSeconds, startedAt)
                    break
                }
            }
        }
    }

    val currentQ = questions.getOrNull(currentIndex) ?: return
    var showSubmitConfirm by remember { mutableStateOf(false) }
    val options = remember(currentQ.id) {
        try {
            val arr = JSONArray(currentQ.optionsJson)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EnvsBrandPalette.pageCanvas())
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timer Card + Question Counter
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onCancel, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit test")
                    }
                    Surface(
                        color = if (mode == TestMode.TIMED_EXAM && remainingSeconds < 60)
                            MaterialTheme.colorScheme.errorContainer
                        else Color(0xFFDCEBFF),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        val secs = if (mode == TestMode.TIMED_EXAM) remainingSeconds else elapsedSeconds
                        val mm = secs / 60
                        val ss = secs % 60
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = EnvsBrandPalette.NavyDeep, modifier = Modifier.size(18.dp))
                            Column {
                                Text(
                                    text = if (mode == TestMode.TIMED_EXAM) "Time Left" else "Elapsed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4D5B78)
                                )
                                Text(
                                    text = String.format(Locale.US, "%02d:%02d", mm, ss),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EnvsBrandPalette.NavyDeep
                                )
                            }
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${currentIndex + 1} / ${questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(mode.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(subjectName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        val isMarked = markedForReview[currentQ.id] == true
                        FilterChip(
                            selected = isMarked,
                            onClick = { markedForReview[currentQ.id] = !isMarked },
                            label = { Text(if (isMarked) "Marked for Review" else "Mark for Review") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isMarked) Icons.Default.Flag else Icons.Default.OutlinedFlag,
                                    contentDescription = "Mark for review",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("mark_review_chip")
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${currentIndex + 1}. ${currentQ.questionText}", style = MaterialTheme.typography.titleLarge)
                }

                items(options.size) { optIdx ->
                    val chosen = selectedAnswers[currentQ.id]
                    val isSelected = chosen == optIdx
                    val isCorrect = optIdx == currentQ.correctOptionIndex
                    val showPracticeFeedback = mode == TestMode.PRACTICE && chosen != null

                    val containerColor = when {
                        showPracticeFeedback && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                        showPracticeFeedback && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        isSelected -> Color(0xFFDCEBFF)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

                    Surface(
                        color = containerColor,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAnswers[currentQ.id] = optIdx }
                            .testTag("mcq_option_$optIdx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedAnswers[currentQ.id] = optIdx }
                            )
                            Text("${('A' + optIdx)}. ${options[optIdx]}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                if (mode == TestMode.PRACTICE && selectedAnswers.containsKey(currentQ.id)) {
                    item {
                        val isRight = selectedAnswers[currentQ.id] == currentQ.correctOptionIndex
                        Surface(
                            color = if (isRight) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    if (isRight) "Correct Answer!" else "Incorrect — Correct Answer: ${currentQ.answerText}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (currentQ.explanation.isNotBlank()) {
                                    Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clear + Prev/Next/Submit Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { selectedAnswers.remove(currentQ.id) },
                enabled = selectedAnswers.containsKey(currentQ.id),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Clear")
            }
            if (currentIndex > 0) {
                OutlinedButton(
                    onClick = { currentIndex-- },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("← Prev")
                }
            }
            if (currentIndex < questions.lastIndex) {
                Button(
                    onClick = { currentIndex++ },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Next →")
                }
            } else {
                Button(
                    onClick = { showSubmitConfirm = true },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("submit_mock_test_button")
                ) {
                    Text(strings.submitExam)
                }
            }
        }

        // Circular Numbered Question Navigation Palette (shows Answered & Marked for Review)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            questions.forEachIndexed { idx, q ->
                val isCurrent = idx == currentIndex
                val isAnswered = selectedAnswers.containsKey(q.id)
                val isReview = markedForReview[q.id] == true
                Surface(
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isReview -> Color(0xFFFFF0C4)
                        isAnswered -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    },
                    shape = CircleShape,
                    border = BorderStroke(
                        if (isReview) 1.5.dp else 1.dp,
                        when {
                            isCurrent -> MaterialTheme.colorScheme.primary
                            isReview -> EnvsBrandPalette.GoldRich
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { currentIndex = idx }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                isCurrent -> Color.White
                                isReview -> Color(0xFF4D3400)
                                isAnswered -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSubmitConfirm) {
        val answeredCount = questions.count { selectedAnswers.containsKey(it.id) }
        val reviewCount = questions.count { markedForReview[it.id] == true }
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Mock Test?") },
            text = {
                Text(
                    buildString {
                        append("You have answered $answeredCount out of ${questions.size} questions.")
                        if (reviewCount > 0) append(" ($reviewCount marked for review)")
                        append(" Once submitted, your score, rank, and detailed explanations will be calculated and saved.")
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onCompleted(selectedAnswers.toMap(), elapsedSeconds, startedAt)
                    }
                ) {
                    Text(strings.submitExam)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("Review")
                }
            }
        )
    }
}

@Composable
private fun AttemptReviewPage(
    attempt: MockTestAttemptEntity,
    allQuestions: List<QuestionEntity>,
    mockTests: List<MockTestEntity>,
    allVerifiedAttempts: List<MockTestAttemptEntity>,
    minPassPercentage: Int,
    onOpenCertificates: () -> Unit,
    onBack: () -> Unit
) {
    val answersMap = remember(attempt.answersJson) {
        try {
            val obj = JSONObject(attempt.answersJson)
            obj.keys().asSequence().associateWith { obj.getInt(it) }
        } catch (_: Exception) {
            emptyMap()
        }
    }
    val pct = CertificateEngine.calculatePercentage(attempt.score, attempt.totalMarks)
    val liveRank = remember(attempt, allVerifiedAttempts) {
        val forTest = allVerifiedAttempts.filter { it.testId == attempt.testId }
        CertificateEngine.computeRanksByBestScore(forTest)[attempt.userId]
    }
    val testObj = mockTests.find { it.id == attempt.testId }
    val qIds = remember(testObj, answersMap) {
        if (testObj != null) {
            try {
                val arr = JSONArray(testObj.questionIdsJson)
                (0 until arr.length()).map { arr.getString(it) }
            } catch (_: Exception) {
                answersMap.keys.toList()
            }
        } else answersMap.keys.toList()
    }
    val reviewedQuestions = remember(allQuestions, qIds) {
        allQuestions.filter { it.id in qIds }.ifEmpty { allQuestions.filter { it.id in answersMap.keys } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EnvsBrandPalette.pageCanvas())
    ) {
        RoyalNavyCurvedTopBar(
            title = "Test Result & Review",
            titleIcon = Icons.Default.FactCheck,
            onBack = onBack,
            backTestTag = "attempt_review_back"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(attempt.testTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Score: ${attempt.score} / ${attempt.totalMarks} ($pct%)",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            buildString {
                                append("Correct: ${attempt.correctCount}/${attempt.totalQuestions} • Time: ${attempt.durationSeconds}s • ${attempt.mode}")
                                if (liveRank != null) append(" • Verified Rank: #$liveRank")
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (pct >= minPassPercentage && attempt.isVerified) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6D6)),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = EnvsBrandPalette.GoldRich,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Congratulations! Certificate Unlocked",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2900)
                                )
                                Text(
                                    text = "You scored $pct%. Marks, automatic rank, and PDF certificate are ready.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF5D4000)
                                )
                            }
                            Button(
                                onClick = onOpenCertificates,
                                modifier = Modifier.testTag("mock_test_get_certificate_button")
                            ) {
                                Text("View Certificate")
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = EnvsBrandPalette.NavyDeep)
                            Text(
                                text = "Certificate Locked – Score $minPassPercentage%+ in this verified examination to unlock your certificate (current: $pct%).",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            items(reviewedQuestions, key = { it.id }) { q ->
                val chosen = answersMap[q.id] ?: -1
                val isRight = chosen == q.correctOptionIndex
                val opts = try {
                    val arr = JSONArray(q.optionsJson)
                    (0 until arr.length()).map { arr.getString(it) }
                } catch (_: Exception) {
                    emptyList()
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isRight) "Correct ✓" else "Incorrect ✗",
                            color = if (isRight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                        Text(q.questionText, style = MaterialTheme.typography.titleMedium)
                        Text("Your Answer: ${opts.getOrNull(chosen) ?: "Not answered"}", style = MaterialTheme.typography.bodyMedium)
                        Text("Correct Answer: ${opts.getOrNull(q.correctOptionIndex) ?: q.answerText}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                        if (q.explanation.isNotBlank()) {
                            Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
