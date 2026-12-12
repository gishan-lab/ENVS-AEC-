package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.PdfPagePreviewDialog
import com.example.ui.components.StudyMaterialRichReader

@Composable
fun AdminContentStudioTab(
    catalog: AcademicCatalogState,
    viewModel: ScholarViewModel,
    isBusy: Boolean
) {
    val context = LocalContext.current
    val pdfValidation by viewModel.latestPdfValidation.collectAsState()
    val aiPreview by viewModel.latestAiPreview.collectAsState()

    var selectedSubjectId by remember(catalog.subjects) {
        mutableStateOf(catalog.subjects.firstOrNull()?.id.orEmpty())
    }
    val chapters = remember(catalog.allChapters, selectedSubjectId) {
        catalog.allChapters.filter { it.subjectId == selectedSubjectId }.ifEmpty { catalog.allChapters }
    }
    var selectedChapterId by remember(chapters) {
        mutableStateOf(chapters.firstOrNull()?.id.orEmpty())
    }
    val activeChapter = chapters.find { it.id == selectedChapterId } ?: chapters.firstOrNull()
    val activeSubject = catalog.subjects.find { it.id == activeChapter?.subjectId }
    val activeSemester = catalog.semesters.find { it.id == activeSubject?.semesterId }
    val activeUniversity = catalog.universities.find { it.id == activeSemester?.universityId }

    var rawSyllabusNotes by remember { mutableStateOf("") }
    var showPdfPreview by remember { mutableStateOf(false) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.validateAndPickPdf(context, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FirebaseAiNoticeBanner(noticeText = viewModel.aiRepository.statusNotice)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Target Subject & Chapter", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        catalog.subjects.forEach { sub ->
                            FilterChip(
                                selected = selectedSubjectId == sub.id,
                                onClick = { selectedSubjectId = sub.id },
                                label = { Text("${sub.code}: ${sub.name}") }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chapters.forEach { ch ->
                            FilterChip(
                                selected = activeChapter?.id == ch.id,
                                onClick = { selectedChapterId = ch.id },
                                label = { Text("Ch ${ch.number}: ${ch.title}") }
                            )
                        }
                    }
                }
            }
        }

        // System A: Admin PDF Upload & Converter with Pre-Publish Preview
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("A. PDF-to-Study-Material Converter", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Pick a textbook or lecture PDF. ScholarHub validates the PDF header, inspects extractable text, flags OCR gaps, renders a live PDF preview, and transforms it into structured study notes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.weight(1f).testTag("admin_pick_pdf_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(pdfValidation?.displayName ?: "Select PDF")
                        }
                        if (pdfValidation != null) {
                            FilledTonalButton(onClick = { showPdfPreview = true }) {
                                Icon(Icons.Default.Visibility, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Preview (${pdfValidation!!.pageCount}p)")
                            }
                        }
                    }

                    pdfValidation?.let { pdf ->
                        if (pdf.hasUnreadableWarning) {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                                Text(
                                    pdf.warningReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (activeChapter != null) {
                                    viewModel.adminConvertPdfToStudyPack(
                                        chapter = activeChapter,
                                        subject = activeSubject,
                                        semesterId = activeSemester?.id.orEmpty(),
                                        courseId = activeUniversity?.courseId.orEmpty()
                                    )
                                }
                            },
                            enabled = !isBusy && activeChapter != null,
                            modifier = Modifier.fillMaxWidth().testTag("admin_convert_pdf_button")
                        ) {
                            if (isBusy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Text("Convert PDF to Study Material")
                        }
                    }
                }
            }
        }

        // System C: AI Content Generation from Syllabus Notes
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("C. Generate AI Chapter Study Pack", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = rawSyllabusNotes,
                        onValueChange = { rawSyllabusNotes = it },
                        label = { Text("Paste Syllabus Excerpt or Lecture Notes") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("admin_ai_source_input")
                    )
                    Button(
                        onClick = {
                            if (activeChapter != null) {
                                viewModel.adminGenerateFromNotes(
                                    chapter = activeChapter,
                                    subject = activeSubject,
                                    semesterId = activeSemester?.id.orEmpty(),
                                    courseId = activeUniversity?.courseId.orEmpty(),
                                    notes = rawSyllabusNotes
                                )
                            }
                        },
                        enabled = !isBusy && activeChapter != null,
                        modifier = Modifier.fillMaxWidth().testTag("admin_generate_ai_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Generate Notes, Summary & Q&As")
                    }
                }
            }
        }

        // Preview Generated Material Before Queuing to Pending Approval
        aiPreview?.let { preview ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pre-Queue Preview (Hidden from Students)", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { viewModel.clearPdfAndAiPreview() }) {
                                Icon(Icons.Default.Close, contentDescription = "Discard preview")
                            }
                        }
                        Button(
                            onClick = { viewModel.adminSendPreviewToPendingQueue() },
                            modifier = Modifier.fillMaxWidth().testTag("send_to_pending_queue_button")
                        ) {
                            Icon(Icons.Default.PlaylistAddCheck, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Send to Pending Approval Queue (${preview.generatedQuestions.size} Q&As)")
                        }
                    }
                }
            }
            item {
                StudyMaterialRichReader(
                    material = preview.material,
                    onSectionVisited = { _, _ -> }
                )
            }
        }
    }

    if (showPdfPreview && pdfValidation != null) {
        PdfPagePreviewDialog(
            pdfPath = pdfValidation!!.localPath,
            fileName = pdfValidation!!.displayName,
            onDismiss = { showPdfPreview = false }
        )
    }
}
