package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel

@Composable
fun AdminNoticesPyqTab(
    catalog: AcademicCatalogState,
    viewModel: ScholarViewModel
) {
    val context = LocalContext.current
    val pdfValidation by viewModel.latestPdfValidation.collectAsState()

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.validateAndPickPdf(context, uri)
        }
    }

    // Notice Form State
    var noticeTitle by remember { mutableStateOf("") }
    var noticeCategory by remember { mutableStateOf("EXAM_ROUTINE") }
    var noticeSummary by remember { mutableStateOf("") }
    var noticeBody by remember { mutableStateOf("") }
    var noticePinned by remember { mutableStateOf(true) }
    var attachPdfToNotice by remember { mutableStateOf(false) }

    // PYQ Form State
    var selectedSubjectId by remember(catalog.subjects) { mutableStateOf(catalog.subjects.firstOrNull()?.id.orEmpty()) }
    var pyqYear by remember { mutableStateOf("2025") }
    var pyqTitle by remember { mutableStateOf("") }
    var pyqLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var pyqDuration by remember { mutableStateOf("2 Hours") }
    var pyqMarks by remember { mutableStateOf("50") }
    var pyqQuestionsText by remember { mutableStateOf("") }
    var pyqAnswersText by remember { mutableStateOf("") }
    var pyqImportantQs by remember { mutableStateOf("") }
    var attachPdfToPyq by remember { mutableStateOf(false) }

    val noticeCategories = listOf(
        "EXAM_ROUTINE" to "Exam Routine",
        "HOLIDAY" to "Holiday",
        "ANNOUNCEMENT" to "Announcement",
        "PDF_NOTICE" to "PDF Notice"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Publish College Notice Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Publish College Notice", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        noticeCategories.forEach { (key, label) ->
                            FilterChip(
                                selected = noticeCategory == key,
                                onClick = { noticeCategory = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noticeTitle,
                        onValueChange = { noticeTitle = it },
                        label = { Text("Notice Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_notice_title_input")
                    )
                    OutlinedTextField(
                        value = noticeSummary,
                        onValueChange = { noticeSummary = it },
                        label = { Text("Short Summary (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noticeBody,
                        onValueChange = { noticeBody = it },
                        label = { Text("Full Notice Details") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("admin_notice_body_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pin Notice at Top", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = noticePinned, onCheckedChange = { noticePinned = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = {
                            attachPdfToNotice = true
                            attachPdfToPyq = false
                            pdfPickerLauncher.launch(arrayOf("application/pdf"))
                        }) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (attachPdfToNotice && pdfValidation != null) pdfValidation!!.displayName else "Attach PDF Circular")
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.adminPublishNotice(
                                title = noticeTitle,
                                category = noticeCategory,
                                summary = noticeSummary,
                                body = noticeBody,
                                courseId = "ALL",
                                semesterId = "ALL",
                                isPinned = noticePinned,
                                attachLatestPdf = attachPdfToNotice
                            )
                            noticeTitle = ""
                            noticeSummary = ""
                            noticeBody = ""
                            attachPdfToNotice = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_publish_notice_button")
                    ) {
                        Text("Publish Notice to Students")
                    }
                }
            }
        }

        // Publish Previous Year Question Paper Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Publish Previous Year Paper (PYQ)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Text("Subject", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        catalog.subjects.forEach { sub ->
                            FilterChip(
                                selected = selectedSubjectId == sub.id,
                                onClick = { selectedSubjectId = sub.id },
                                label = { Text(sub.code) }
                            )
                        }
                    }
                    Text("Language", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = pyqLanguage == lang,
                                onClick = { pyqLanguage = lang },
                                label = { Text(lang.nativeLabel) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = pyqTitle,
                        onValueChange = { pyqTitle = it },
                        label = { Text("Question Paper Title (e.g. ENVS Semester-1 2025)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pyq_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pyqYear,
                            onValueChange = { pyqYear = it.filter(Char::isDigit).take(4) },
                            label = { Text("Year") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pyqMarks,
                            onValueChange = { pyqMarks = it.filter(Char::isDigit).take(3) },
                            label = { Text("Marks") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pyqDuration,
                            onValueChange = { pyqDuration = it },
                            label = { Text("Duration") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = pyqQuestionsText,
                        onValueChange = { pyqQuestionsText = it },
                        label = { Text("Question Paper Content") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pyqAnswersText,
                        onValueChange = { pyqAnswersText = it },
                        label = { Text("Answers & Solutions") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pyqImportantQs,
                        onValueChange = { pyqImportantQs = it },
                        label = { Text("Important Exam Questions (one per line)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = {
                        attachPdfToPyq = true
                        attachPdfToNotice = false
                        pdfPickerLauncher.launch(arrayOf("application/pdf"))
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (attachPdfToPyq && pdfValidation != null) pdfValidation!!.displayName else "Attach Question Paper PDF")
                    }
                    Button(
                        onClick = {
                            val sub = catalog.subjects.find { it.id == selectedSubjectId }
                            val sem = catalog.semesters.find { it.id == sub?.semesterId }
                            val univ = catalog.universities.find { it.id == sem?.universityId }
                            viewModel.adminPublishPyqPaper(
                                courseId = univ?.courseId ?: "course_ba",
                                semesterId = sub?.semesterId ?: "sem_cu_ba_1",
                                subjectId = selectedSubjectId,
                                year = pyqYear.toIntOrNull() ?: 2025,
                                title = pyqTitle,
                                examType = "SEMESTER_EXAM",
                                languageCode = pyqLanguage.code,
                                durationLabel = pyqDuration,
                                totalMarks = pyqMarks.toIntOrNull() ?: 50,
                                questionPaperText = pyqQuestionsText,
                                answerKeyText = pyqAnswersText,
                                importantQsRaw = pyqImportantQs,
                                attachLatestPdf = attachPdfToPyq
                            )
                            pyqTitle = ""
                            pyqQuestionsText = ""
                            pyqAnswersText = ""
                            pyqImportantQs = ""
                            attachPdfToPyq = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_publish_pyq_button")
                    ) {
                        Text("Publish PYQ Paper")
                    }
                }
            }
        }

        // Existing Notices List
        item {
            Text("Published Notices (${catalog.collegeNotices.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(catalog.collegeNotices, key = { it.id }) { notice ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.medium) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(notice.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${notice.category.replace('_', ' ')} • ${notice.publishedBy}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { viewModel.adminDeleteNotice(notice.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete notice", tint = Color(0xFFD93025))
                    }
                }
            }
        }
    }
}
