package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.MockTestEntity
import com.example.data.local.QuestionEntity
import com.example.data.model.TestMode
import com.example.data.model.TestScope
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.util.LocalAppStrings
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MockTestScreen(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    viewModel: ScholarViewModel,
    initialShowAttempts: Boolean = false,
    onOpenCertificates: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var selectedScope by remember { mutableStateOf<TestScope?>(null) }
    var activeTest by remember { mutableStateOf<MockTestEntity?>(null) }
    var activeMode by remember { mutableStateOf(TestMode.PRACTICE) }
    var activeQuestions by remember { mutableStateOf<List<QuestionEntity>>(emptyList()) }
    var reviewAttempt by remember { mutableStateOf<MockTestAttemptEntity?>(null) }
    var showPastAttempts by remember(initialShowAttempts) { mutableStateOf(initialShowAttempts) }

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
            minPassPercentage = certSettings.minPassPercentage,
            onOpenCertificates = onOpenCertificates,
            onBack = { reviewAttempt = null }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.navMockTest, style = MaterialTheme.typography.headlineMedium)
                FilterChip(
                    selected = showPastAttempts,
                    onClick = { showPastAttempts = !showPastAttempts },
                    label = { Text("History (${student.attempts.size})") },
                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("toggle_test_attempts_button")
                )
            }
        }

        if (showPastAttempts) {
            if (student.attempts.isEmpty()) {
                item {
                    EmptyIllustrationCard("No completed mock tests yet. Take a Practice or Timed Exam to view your score breakdown.")
                }
            } else {
                items(student.attempts, key = { it.id }) { attempt ->
                    val pct = if (attempt.totalMarks > 0) (attempt.score * 100) / attempt.totalMarks else 0
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().clickable { reviewAttempt = attempt }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(attempt.testTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${attempt.mode} • ${attempt.correctCount}/${attempt.totalQuestions} correct • ${
                                        SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(attempt.completedAt))
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (pct >= 60) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    "${attempt.score}/${attempt.totalMarks}",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedScope == null,
                        onClick = { selectedScope = null },
                        label = { Text("All Tests") }
                    )
                    TestScope.entries.forEach { scope ->
                        FilterChip(
                            selected = selectedScope == scope,
                            onClick = { selectedScope = scope },
                            label = { Text(scope.label) }
                        )
                    }
                }
            }

            val tests = catalog.publishedMockTests.filter {
                selectedScope == null || it.scope == selectedScope!!.name
            }

            if (tests.isEmpty()) {
                item {
                    EmptyIllustrationCard("No mock tests match this filter yet.")
                }
            } else {
                items(tests, key = { it.id }) { test ->
                    val qIds = remember(test.questionIdsJson) {
                        try {
                            val arr = JSONArray(test.questionIdsJson)
                            (0 until arr.length()).map { arr.getString(it) }
                        } catch (_: Exception) {
                            emptyList()
                        }
                    }
                    val testQuestions = remember(catalog.approvedQuestions, qIds) {
                        val matched = catalog.approvedQuestions.filter { it.id in qIds }
                        matched.ifEmpty { catalog.approvedQuestions.filter { it.type == "MCQ" }.take(4) }
                    }
                    val subjectName = catalog.subjects.find { it.id == test.subjectId }?.name ?: "General"

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssistChip(onClick = {}, label = { Text(test.scope.replace('_', ' '), style = MaterialTheme.typography.labelSmall) })
                                Text(
                                    "${testQuestions.size} MCQs • ${test.durationMinutes} min • ${test.totalMarks} marks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(test.title, style = MaterialTheme.typography.titleLarge)
                            Text(test.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        activeQuestions = testQuestions
                                        activeMode = TestMode.PRACTICE
                                        activeTest = test
                                        viewModel.recordTestStarted(test, subjectName)
                                    },
                                    enabled = testQuestions.isNotEmpty(),
                                    modifier = Modifier.weight(1f).testTag("start_practice_${test.id}")
                                ) {
                                    Text(strings.startPractice)
                                }
                                Button(
                                    onClick = {
                                        activeQuestions = testQuestions
                                        activeMode = TestMode.TIMED_EXAM
                                        activeTest = test
                                        viewModel.recordTestStarted(test, subjectName)
                                    },
                                    enabled = testQuestions.isNotEmpty(),
                                    modifier = Modifier.weight(1f).testTag("start_timed_${test.id}")
                                ) {
                                    Text(strings.startTimedExam)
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
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen 5 Timer Card + Question Counter
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onCancel, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit test")
                    }
                    Surface(
                        color = if (mode == TestMode.TIMED_EXAM && remainingSeconds < 60)
                            MaterialTheme.colorScheme.errorContainer
                        else Color(0xFFDCEBFF),
                        shape = MaterialTheme.shapes.small
                    ) {
                        val secs = if (mode == TestMode.TIMED_EXAM) remainingSeconds else elapsedSeconds
                        val mm = secs / 60
                        val ss = secs % 60
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF0A2E73), modifier = Modifier.size(18.dp))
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
                                    color = Color(0xFF0A2E73)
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
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(subjectName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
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

        // Clear + Next / Submit Action Buttons (Screen 5 Mockup)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { selectedAnswers.remove(currentQ.id) },
                enabled = selectedAnswers.containsKey(currentQ.id),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Clear")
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

        // Circular Numbered Question Navigation Palette (Screen 5 Mockup)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            questions.forEachIndexed { idx, q ->
                val isCurrent = idx == currentIndex
                val isAnswered = selectedAnswers.containsKey(q.id)
                Surface(
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isAnswered -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    },
                    shape = CircleShape,
                    border = BorderStroke(
                        1.dp,
                        if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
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
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Mock Test?") },
            text = {
                Text("You have answered $answeredCount out of ${questions.size} questions. Once submitted, your score and explanations will be calculated and saved.")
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
    val pct = if (attempt.totalMarks > 0) (attempt.score * 100) / attempt.totalMarks else 0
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text("Test Result & Answer Review", style = MaterialTheme.typography.titleLarge)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(attempt.testTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Score: ${attempt.score} / ${attempt.totalMarks} ($pct%)",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Correct: ${attempt.correctCount}/${attempt.totalQuestions} • Time: ${attempt.durationSeconds}s • ${attempt.mode}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (pct >= minPassPercentage) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6D6)),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, Color(0xFFF7C331))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFD99800),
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
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF071D4E))
                        Text(
                            text = "Certificate Locked – Score $minPassPercentage%+ in this examination to unlock your certificate (current: $pct%).",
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isRight) "Correct ✓" else "Incorrect ✗", color = if (isRight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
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
