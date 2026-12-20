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
import com.example.ui.AcademicCatalogState
import com.example.ui.AdminDashboardState
import com.example.ui.ScholarViewModel
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.PdfPagePreviewDialog
import com.example.ui.components.StudyMaterialRichReader

@Composable
fun AdminContentStudioTab(
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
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

    var directTitle by remember { mutableStateOf("") }
    var directNote by remember { mutableStateOf("") }
    var publishImmediately by remember { mutableStateOf(true) }
    var rawSyllabusNotes by remember { mutableStateOf("") }
    var showPdfPreview by remember { mutableStateOf(false) }
    var previewUnassignedPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    val unassignedPdfs = remember(adminState.unassignedPdfs) {
        adminState.unassignedPdfs.filter { it.status == "UNASSIGNED" }
    }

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
                    Text("A. PDF Upload & AI Converter", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Pick a textbook or lecture PDF. Attach it verbatim below (System B), place it into Unassigned PDF if uncertain, or extract structured AI study notes.",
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
                            else Text("Convert PDF to AI Study Material")
                        }
                    }
                }
            }
        }

        // System B: Attach Original PDF Verbatim or Queue as Unassigned PDF
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color(0xFFD32F2F))
                        Text("B. Attach Original PDF Directly (Verbatim)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Preserves the exact original PDF filename, pages, and content under ${activeSubject?.name ?: "Subject"} → Chapter ${activeChapter?.number ?: "-"}. If the target Subject or Chapter is uncertain, move it to \"Unassigned PDF\" instead of guessing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pdfValidation != null) {
                        val pdf = pdfValidation!!
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(color = Color(0xFFD32F2F), shape = MaterialTheme.shapes.extraSmall) {
                                    Text(
                                        "PDF File",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    pdf.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF8E0000),
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${pdf.pageCount}p", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        OutlinedTextField(
                            value = directTitle,
                            onValueChange = { directTitle = it },
                            label = { Text("Original Display Title (optional — defaults to filename)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("admin_direct_pdf_title_input")
                        )
                        OutlinedTextField(
                            value = directNote,
                            onValueChange = { directNote = it },
                            label = { Text("Chapter Note / Description (optional)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("admin_direct_pdf_note_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Publish immediately to Study Library", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = publishImmediately,
                                onCheckedChange = { publishImmediately = it },
                                modifier = Modifier.testTag("admin_publish_pdf_immediately_switch")
                            )
                        }
                        Button(
                            onClick = {
                                activeChapter?.let { ch ->
                                    viewModel.adminAttachOriginalPdfDirect(
                                        chapter = ch,
                                        displayTitle = directTitle,
                                        summary = directNote,
                                        publishImmediately = publishImmediately
                                    )
                                    directTitle = ""
                                    directNote = ""
                                }
                            },
                            enabled = !isBusy && activeChapter != null,
                            modifier = Modifier.fillMaxWidth().testTag("admin_attach_original_pdf_button")
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Attach Original PDF to Chapter")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.adminSendLatestPdfToUnassigned(directTitle, directNote)
                                directTitle = ""
                                directNote = ""
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().testTag("admin_queue_unassigned_pdf_button")
                        ) {
                            Icon(Icons.Default.Inbox, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Move to \"Unassigned PDF\" Section")
                        }
                    } else {
                        Text(
                            "Select a PDF in Section A above to attach it verbatim or place it in Unassigned PDF.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Unassigned PDF Review Queue
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Unassigned PDF Queue (${unassignedPdfs.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (unassignedPdfs.isNotEmpty()) {
                            Surface(color = Color(0xFFFFF3E0), shape = MaterialTheme.shapes.small) {
                                Text(
                                    "Needs Placement",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE65100),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    if (unassignedPdfs.isEmpty()) {
                        Text(
                            "No unassigned PDFs waiting for Super Admin review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(unassignedPdfs, key = { it.id }) { item ->
            var targetSubId by remember(item.id, catalog.subjects) {
                mutableStateOf(catalog.subjects.firstOrNull()?.id.orEmpty())
            }
            val targetChapters = remember(catalog.allChapters, targetSubId) {
                catalog.allChapters.filter { it.subjectId == targetSubId }
            }
            var targetChId by remember(targetChapters) {
                mutableStateOf(targetChapters.firstOrNull()?.id.orEmpty())
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF File", tint = Color(0xFFD32F2F))
                        Surface(color = Color(0xFFFFEBEE), shape = MaterialTheme.shapes.extraSmall) {
                            Text(
                                "PDF File",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD32F2F),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            item.fileName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${item.pageCount}p", style = MaterialTheme.typography.labelSmall)
                    }
                    if (item.displayTitle.isNotBlank() && item.displayTitle != item.fileName) {
                        Text("Title: ${item.displayTitle}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (item.note.isNotBlank()) {
                        Text(item.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = { previewUnassignedPair = item.localPath to item.fileName }) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Preview Original PDF")
                    }
                    Text("Assign to Subject:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        catalog.subjects.forEach { sub ->
                            FilterChip(
                                selected = targetSubId == sub.id,
                                onClick = { targetSubId = sub.id },
                                label = { Text("${sub.code}: ${sub.name}") }
                            )
                        }
                    }
                    Text("Assign to Chapter:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        targetChapters.forEach { ch ->
                            FilterChip(
                                selected = targetChId == ch.id,
                                onClick = { targetChId = ch.id },
                                label = { Text("Ch ${ch.number}: ${ch.title}") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.adminDismissUnassignedPdf(item.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).testTag("admin_dismiss_unassigned_${item.id}")
                        ) {
                            Text("Dismiss")
                        }
                        Button(
                            onClick = {
                                val chosenSub = catalog.subjects.find { it.id == targetSubId }
                                val chosenCh = targetChapters.find { it.id == targetChId } ?: targetChapters.firstOrNull()
                                if (chosenSub != null && chosenCh != null) {
                                    val chosenSem = catalog.semesters.find { it.id == chosenSub.semesterId }
                                    val chosenUniv = catalog.universities.find { it.id == chosenSem?.universityId }
                                    viewModel.adminAssignUnassignedPdf(
                                        unassignedId = item.id,
                                        courseId = chosenUniv?.courseId.orEmpty(),
                                        semesterId = chosenSem?.id.orEmpty(),
                                        subject = chosenSub,
                                        chapter = chosenCh,
                                        publishNow = true
                                    )
                                }
                            },
                            enabled = !isBusy && targetChapters.isNotEmpty(),
                            modifier = Modifier.weight(1.4f).testTag("admin_assign_unassigned_${item.id}")
                        ) {
                            Text("Assign to Chapter")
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

    previewUnassignedPair?.let { (path, name) ->
        PdfPagePreviewDialog(
            pdfPath = path,
            fileName = name,
            onDismiss = { previewUnassignedPair = null }
        )
    }
}

