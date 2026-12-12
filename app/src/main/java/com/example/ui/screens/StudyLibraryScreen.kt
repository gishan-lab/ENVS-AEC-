package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.PdfPagePreviewDialog
import com.example.util.LocalAppStrings

private enum class StudyLibraryFilter(val label: String) {
    CHAPTERS("Chapters"),
    BOOKMARKS("Bookmarks"),
    RECENT("Recent"),
    MY_UPLOADS("My Uploads")
}

@Composable
fun StudyLibraryScreen(
    user: UserEntity,
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    branding: BrandingSettingsEntity,
    currentLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    initialChapterId: String? = null,
    initialSubjectId: String? = null,
    initialSearchQuery: String = "",
    initialReaderTab: ChapterReaderTab = ChapterReaderTab.ALL,
    initialLibraryFilterBookmarks: Boolean = false,
    initialLibraryFilterUploads: Boolean = false,
    onOpenPyqPapers: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val pdfValidation by viewModel.latestPdfValidation.collectAsState()
    val appPrefs by viewModel.preferences.collectAsState()

    var searchQuery by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery) }
    var showSearchBar by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery.isNotBlank()) }
    var libraryFilter by remember(initialLibraryFilterBookmarks, initialLibraryFilterUploads) {
        mutableStateOf(
            when {
                initialLibraryFilterBookmarks -> StudyLibraryFilter.BOOKMARKS
                initialLibraryFilterUploads -> StudyLibraryFilter.MY_UPLOADS
                else -> StudyLibraryFilter.CHAPTERS
            }
        )
    }

    // Cascading Hierarchy: Course -> University -> Semester -> Subject -> Chapter
    var selectedCourseId by remember(user.courseId, catalog.courses) {
        mutableStateOf(user.courseId.takeIf { id -> catalog.courses.any { it.id == id } } ?: catalog.courses.firstOrNull()?.id.orEmpty())
    }
    val universitiesForCourse = remember(catalog.universities, selectedCourseId) {
        catalog.universities.filter { it.courseId == selectedCourseId }.ifEmpty { catalog.universities }
    }
    var selectedUniversityId by remember(universitiesForCourse, user.universityId) {
        mutableStateOf(user.universityId.takeIf { id -> universitiesForCourse.any { it.id == id } } ?: universitiesForCourse.firstOrNull()?.id.orEmpty())
    }
    val semestersForUniversity = remember(catalog.semesters, selectedUniversityId) {
        catalog.semesters.filter { it.universityId == selectedUniversityId }.ifEmpty { catalog.semesters }
    }
    var selectedSemesterId by remember(semestersForUniversity, user.semesterId) {
        mutableStateOf(user.semesterId.takeIf { id -> semestersForUniversity.any { it.id == id } } ?: semestersForUniversity.firstOrNull()?.id.orEmpty())
    }
    val subjectsForSemester = remember(catalog.subjects, selectedSemesterId) {
        catalog.subjects.filter { it.semesterId == selectedSemesterId }.ifEmpty { catalog.subjects }
    }
    var selectedSubjectId by remember(subjectsForSemester, initialSubjectId) {
        mutableStateOf(
            initialSubjectId?.takeIf { id -> catalog.subjects.any { it.id == id } }
                ?: subjectsForSemester.firstOrNull()?.id.orEmpty()
        )
    }

    var openedChapterId by remember(initialChapterId) { mutableStateOf(initialChapterId) }
    var requestedReaderTab by remember(initialReaderTab) { mutableStateOf(initialReaderTab) }

    val selectedCourse = catalog.courses.find { it.id == selectedCourseId }
    val selectedUniversity = universitiesForCourse.find { it.id == selectedUniversityId }
    val selectedSemester = semestersForUniversity.find { it.id == selectedSemesterId }
    val selectedSubject = subjectsForSemester.find { it.id == selectedSubjectId }
        ?: catalog.subjects.find { it.id == selectedSubjectId }

    val chaptersForSubject = remember(catalog.approvedChapters, selectedSubjectId, searchQuery) {
        catalog.approvedChapters.filter { ch ->
            val matchesSub = selectedSubjectId.isBlank() || ch.subjectId == selectedSubjectId
            val matchesSearch = searchQuery.isBlank() ||
                ch.title.contains(searchQuery, ignoreCase = true) ||
                ch.overview.contains(searchQuery, ignoreCase = true)
            if (searchQuery.isNotBlank()) matchesSearch else matchesSub
        }
    }

    var previewPdfPair by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showUploadDialog by remember { mutableStateOf(false) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.validateAndPickPdf(context, uri)
        }
    }

    // Screen 4: Dedicated Chapter Reading Screen when a chapter is opened
    val openedChapter = remember(catalog.approvedChapters, openedChapterId) {
        openedChapterId?.let { id -> catalog.approvedChapters.find { it.id == id } }
    }
    if (openedChapter != null) {
        val readerSubject = catalog.subjects.find { it.id == openedChapter.subjectId }
        val siblingChapters = catalog.approvedChapters.filter { it.subjectId == openedChapter.subjectId }
        val materials = catalog.approvedMaterials.filter { it.chapterId == openedChapter.id }
        val questions = catalog.approvedQuestions.filter { it.chapterId == openedChapter.id }

        ChapterReadingScreen(
            chapter = openedChapter,
            subject = readerSubject,
            chaptersInSubject = siblingChapters,
            materials = materials,
            questions = questions,
            student = student,
            branding = branding,
            currentLanguage = currentLanguage,
            initialFilter = requestedReaderTab,
            viewModel = viewModel,
            onSelectChapter = { next -> openedChapterId = next.id },
            onPreviewPdf = { p, n -> previewPdfPair = p to n },
            onBack = { openedChapterId = null }
        )

        previewPdfPair?.let { (path, name) ->
            PdfPagePreviewDialog(pdfPath = path, fileName = name, onDismiss = { previewPdfPair = null })
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen 3 Top Action Strip: Scope Pills + Search/Upload toggles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudyLibraryFilter.entries.forEach { tab ->
                        FilterChip(
                            selected = libraryFilter == tab,
                            onClick = { libraryFilter = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("study_filter_${tab.name.lowercase()}")
                        )
                    }
                }
                IconButton(onClick = { showSearchBar = !showSearchBar }) {
                    Icon(Icons.Default.FilterList, contentDescription = "Toggle search and filter")
                }
                IconButton(
                    onClick = { showUploadDialog = true },
                    modifier = Modifier.testTag("student_upload_button")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = strings.uploadNotesPdf)
                }
            }
        }

        if (showSearchBar) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("study_search_input")
                )
            }
        }

        if (libraryFilter == StudyLibraryFilter.BOOKMARKS) {
            if (student.bookmarks.isEmpty()) {
                item { EmptyIllustrationCard(strings.noBookmarksYet) }
            } else {
                items(student.bookmarks, key = { it.id }) { bm ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().clickable {
                            openedChapterId = bm.chapterId
                            requestedReaderTab = ChapterReaderTab.ALL
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bm.title, style = MaterialTheme.typography.titleMedium)
                                Text(bm.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                viewModel.toggleBookmark(
                                    bm.targetType, bm.targetId, bm.title, bm.subtitle,
                                    bm.chapterId, selectedSubjectId, selectedSubject?.name.orEmpty(), bm.title
                                )
                            }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove bookmark")
                            }
                        }
                    }
                }
            }
        } else if (libraryFilter == StudyLibraryFilter.RECENT) {
            if (student.readingProgress.isEmpty()) {
                item { EmptyIllustrationCard(strings.noHistoryYet) }
            } else {
                items(student.readingProgress, key = { it.id }) { prog ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().clickable {
                            openedChapterId = prog.chapterId
                            requestedReaderTab = ChapterReaderTab.ALL
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prog.chapterTitle, style = MaterialTheme.typography.titleMedium)
                                Text("${prog.subjectName} • ${prog.progressPercent}% read", style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }
        } else if (libraryFilter == StudyLibraryFilter.MY_UPLOADS) {
            item {
                Button(
                    onClick = { showUploadDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.uploadNotesPdf)
                }
            }
            if (student.myUploads.isEmpty()) {
                item { EmptyIllustrationCard("You have not uploaded personal PDFs or notes yet. Your uploads remain private unless you request public Admin approval.") }
            } else {
                items(student.myUploads, key = { it.id }) { upl ->
                    UploadCard(upload = upl, onPreviewPdf = { p, n -> previewPdfPair = p to n })
                }
            }
            if (student.publicUploads.isNotEmpty()) {
                item { Text("Approved Peer Uploads", style = MaterialTheme.typography.titleMedium) }
                items(student.publicUploads, key = { it.id }) { pub ->
                    UploadCard(upload = pub, onPreviewPdf = { p, n -> previewPdfPair = p to n })
                }
            }
        } else {
            // Cascading Hierarchy Dropdown Rows (Course -> University -> Semester -> Subject)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HierarchyDropdownRow(
                        icon = Icons.Default.School,
                        label = selectedCourse?.let { "${it.code} • ${it.name}" } ?: strings.selectCourse,
                        items = catalog.courses,
                        itemLabel = { "${it.code} — ${it.name}" },
                        onSelect = { selectedCourseId = it.id }
                    )
                    HierarchyDropdownRow(
                        icon = Icons.Default.AccountBalance,
                        label = selectedUniversity?.name ?: strings.selectUniversity,
                        items = universitiesForCourse,
                        itemLabel = { "${it.name} (${it.city})" },
                        onSelect = { selectedUniversityId = it.id }
                    )
                    HierarchyDropdownRow(
                        icon = Icons.Default.CalendarMonth,
                        label = selectedSemester?.title ?: strings.selectSemester,
                        items = semestersForUniversity,
                        itemLabel = { it.title },
                        onSelect = { selectedSemesterId = it.id }
                    )
                    HierarchyDropdownRow(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = selectedSubject?.let { "${it.code} — ${it.name}" } ?: strings.selectSubject,
                        items = subjectsForSemester,
                        itemLabel = { "${it.code} — ${it.name}" },
                        onSelect = { selectedSubjectId = it.id }
                    )
                }
            }

            // Royal Navy Chapters Banner Header
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Chapters (${chaptersForSubject.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = selectedSubject?.code.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF7C331)
                        )
                    }
                }
            }

            if (chaptersForSubject.isEmpty()) {
                item {
                    EmptyIllustrationCard("No approved chapters match this selection yet.")
                }
            } else {
                items(chaptersForSubject, key = { it.id }) { ch ->
                    val isDone = student.completions.any { it.chapterId == ch.id }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                requestedReaderTab = ChapterReaderTab.ALL
                                openedChapterId = ch.id
                            }
                            .testTag("chapter_card_${ch.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = Color(0xFFDCEBFF),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isDone) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = if (isDone) MaterialTheme.colorScheme.tertiary else Color(0xFF0A2E73)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Chapter ${ch.number}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(ch.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open chapter")
                        }
                    }
                }
            }

            // Quick Access Bottom Strip (Important Qs, Short Notes, MCQ)
            item {
                Text("Quick Access", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                val firstChapterId = chaptersForSubject.firstOrNull()?.id
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAccessTile(
                        title = "Important Qs",
                        icon = Icons.Default.Star,
                        iconTint = Color(0xFFD99800),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (firstChapterId != null) {
                            requestedReaderTab = ChapterReaderTab.IMPORTANT
                            openedChapterId = firstChapterId
                        }
                    }
                    QuickAccessTile(
                        title = "Short Notes",
                        icon = Icons.Default.Description,
                        iconTint = Color(0xFF1967D2),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (firstChapterId != null) {
                            requestedReaderTab = ChapterReaderTab.NOTES
                            openedChapterId = firstChapterId
                        }
                    }
                    QuickAccessTile(
                        title = "MCQ",
                        icon = Icons.Default.GridView,
                        iconTint = Color(0xFF0E7C5B),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (firstChapterId != null) {
                            requestedReaderTab = ChapterReaderTab.MCQ
                            openedChapterId = firstChapterId
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenPyqPapers).testTag("study_open_pyq_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Previous Year Question Papers (PYQs)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Exam papers, answers & Audio Learning (${catalog.previousYearPapers.size})", style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open Previous Year Papers")
                    }
                }
            }
        }
    }

    previewPdfPair?.let { (path, name) ->
        PdfPagePreviewDialog(pdfPath = path, fileName = name, onDismiss = { previewPdfPair = null })
    }

    if (showUploadDialog) {
        var uploadTitle by remember { mutableStateOf("") }
        var uploadNotes by remember { mutableStateOf("") }
        var requestPublic by remember(appPrefs.privateUploadsByDefault) { mutableStateOf(!appPrefs.privateUploadsByDefault) }

        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text(strings.uploadNotesPdf) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Uploads stay private to your account by default. Toggle below only if you want Super Admin review for public sharing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = uploadTitle,
                        onValueChange = { uploadTitle = it },
                        label = { Text("Note / PDF Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uploadNotes,
                        onValueChange = { uploadNotes = it },
                        label = { Text("Study Notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(pdfValidation?.displayName ?: "Attach PDF File")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = requestPublic, onCheckedChange = { requestPublic = it })
                        Text("Submit for Super Admin public approval", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitStudentUpload(
                            chapterId = chaptersForSubject.firstOrNull()?.id.orEmpty(),
                            subjectId = selectedSubjectId,
                            title = uploadTitle,
                            notesText = uploadNotes,
                            requestPublic = requestPublic
                        ) { ok ->
                            if (ok) showUploadDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun <T> HierarchyDropdownRow(
    icon: ImageVector,
    label: String,
    items: List<T>,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select")
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(itemLabel(entry)) },
                    onClick = {
                        onSelect(entry)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = iconTint.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = iconTint)
                }
            }
            Text(title, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun UploadCard(
    upload: StudentUploadEntity,
    onPreviewPdf: (String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(upload.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(upload.approvalStatus, style = MaterialTheme.typography.labelSmall) })
            }
            if (upload.notesText.isNotBlank()) {
                Text(upload.notesText, style = MaterialTheme.typography.bodyMedium)
            }
            if (upload.adminFeedback.isNotBlank()) {
                Text("Admin Feedback: ${upload.adminFeedback}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
            if (upload.pdfPath != null) {
                FilledTonalButton(onClick = { onPreviewPdf(upload.pdfPath, upload.pdfFileName ?: "Upload.pdf") }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Preview ${upload.pdfFileName ?: "PDF"}")
                }
            }
        }
    }
}

@Composable
fun EmptyIllustrationCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_study),
                contentDescription = "Empty study state illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.height(140.dp).fillMaxWidth().clip(MaterialTheme.shapes.medium)
            )
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
