package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.PdfPagePreviewDialog
import com.example.ui.components.ResponsiveContentFrame
import com.example.ui.components.RoyalNavyCurvedTopBar
import com.example.ui.components.subjectVisualStyleFor
import com.example.util.LocalAppStrings

private enum class StudyLibraryFilter(val label: String) {
    SUBJECTS("Subjects"),
    PDF_LIBRARY("PDF Library"),
    BOOKMARKS("Bookmarks"),
    RECENT("Continue Reading"),
    MY_UPLOADS("My Uploads")
}

private data class SubjectPdfEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val pdfPath: String,
    val fileName: String,
    val chapter: ChapterEntity?
)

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
    onOpenPyqPapers: () -> Unit = {},
    onBackToHome: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val pdfValidation by viewModel.latestPdfValidation.collectAsState()
    val appPrefs by viewModel.preferences.collectAsState()

    var searchQuery by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery) }
    var showFilterStrip by remember(
        initialLibraryFilterBookmarks,
        initialLibraryFilterUploads
    ) { mutableStateOf(initialLibraryFilterBookmarks || initialLibraryFilterUploads) }
    var libraryFilter by remember(initialLibraryFilterBookmarks, initialLibraryFilterUploads) {
        mutableStateOf(
            when {
                initialLibraryFilterBookmarks -> StudyLibraryFilter.BOOKMARKS
                initialLibraryFilterUploads -> StudyLibraryFilter.MY_UPLOADS
                else -> StudyLibraryFilter.SUBJECTS
            }
        )
    }

    // Cascading Hierarchy: Course -> University -> Semester -> Subject -> Chapter
    var selectedCourseId by remember(user.courseId, catalog.courses) {
        mutableStateOf(
            user.courseId.takeIf { id -> catalog.courses.any { it.id == id } }
                ?: catalog.courses.firstOrNull()?.id.orEmpty()
        )
    }
    val universitiesForCourse = remember(catalog.universities, selectedCourseId) {
        catalog.universities.filter { it.courseId == selectedCourseId }.ifEmpty { catalog.universities }
    }
    var selectedUniversityId by remember(universitiesForCourse, user.universityId) {
        mutableStateOf(
            user.universityId.takeIf { id -> universitiesForCourse.any { it.id == id } }
                ?: universitiesForCourse.firstOrNull()?.id.orEmpty()
        )
    }
    val semestersForUniversity = remember(catalog.semesters, selectedUniversityId) {
        catalog.semesters.filter { it.universityId == selectedUniversityId }.ifEmpty { catalog.semesters }
    }
    var selectedSemesterId by remember(semestersForUniversity, user.semesterId) {
        mutableStateOf(
            user.semesterId.takeIf { id -> semestersForUniversity.any { it.id == id } }
                ?: semestersForUniversity.firstOrNull()?.id.orEmpty()
        )
    }
    val subjectsForSemester = remember(catalog.subjects, selectedSemesterId, searchQuery) {
        val base = catalog.subjects.filter { it.semesterId == selectedSemesterId }.ifEmpty { catalog.subjects }
        if (searchQuery.isBlank()) base
        else base.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.code.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }
    var selectedSubjectId by remember(subjectsForSemester, initialSubjectId) {
        mutableStateOf(
            initialSubjectId?.takeIf { id -> catalog.subjects.any { it.id == id } }
                ?: subjectsForSemester.firstOrNull()?.id
                ?: catalog.subjects.firstOrNull()?.id.orEmpty()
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

    val subjectPdfsBySubjectId = remember(
        catalog.subjects,
        catalog.approvedChapters,
        catalog.approvedMaterials,
        catalog.previousYearPapers
    ) {
        catalog.subjects.associate { sub ->
            val chMap = catalog.approvedChapters.filter { it.subjectId == sub.id }.associateBy { it.id }
            val matPdfs = catalog.approvedMaterials
                .filter { mat -> mat.chapterId in chMap.keys && !mat.sourcePdfPath.isNullOrBlank() }
                .map { mat ->
                    val ch = chMap[mat.chapterId]
                    SubjectPdfEntry(
                        id = "matpdf_${mat.id}",
                        title = mat.title,
                        subtitle = ch?.let { "Chapter ${it.number}: ${it.title}" } ?: sub.name,
                        pdfPath = mat.sourcePdfPath.orEmpty(),
                        fileName = mat.sourcePdfName ?: "${mat.title}.pdf",
                        chapter = ch
                    )
                }
            val pyqPdfs = catalog.previousYearPapers
                .filter { it.subjectId == sub.id && !it.pdfPath.isNullOrBlank() }
                .map { pyq ->
                    SubjectPdfEntry(
                        id = "pyqpdf_${pyq.id}",
                        title = pyq.title,
                        subtitle = "${pyq.year} • ${pyq.examType.replace('_', ' ')}",
                        pdfPath = pyq.pdfPath.orEmpty(),
                        fileName = pyq.pdfFileName ?: "${pyq.title}.pdf",
                        chapter = null
                    )
                }
            sub.id to (matPdfs + pyqPdfs)
        }
    }

    val currentSubjectPdfs = remember(subjectPdfsBySubjectId, selectedSubjectId, searchQuery) {
        val list = subjectPdfsBySubjectId[selectedSubjectId].orEmpty()
        if (searchQuery.isBlank()) list
        else list.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.fileName.contains(searchQuery, ignoreCase = true)
        }
    }

    var previewPdfEntry by remember { mutableStateOf<SubjectPdfEntry?>(null) }
    var showSelectorDialog by remember { mutableStateOf(false) }
    var showRevisionSheet by remember { mutableStateOf(false) }
    var showUploadDialog by remember { mutableStateOf(false) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.validateAndPickPdf(context, uri)
        }
    }

    // Dedicated Chapter Reading Screen when a chapter is opened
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
            onPreviewPdf = { p, n ->
                previewPdfEntry = SubjectPdfEntry(
                    id = "ch_${openedChapter.id}",
                    title = n,
                    subtitle = "Chapter ${openedChapter.number}: ${openedChapter.title}",
                    pdfPath = p,
                    fileName = n,
                    chapter = openedChapter
                )
            },
            onBack = { openedChapterId = null }
        )

        previewPdfEntry?.let { entry ->
            val savedPage = entry.chapter?.let { ch ->
                student.readingProgress.find { it.chapterId == ch.id }?.lastSectionIndex
            } ?: 0
            PdfPagePreviewDialog(
                pdfPath = entry.pdfPath,
                fileName = entry.fileName,
                allowDownload = appPrefs.allowPdfDownloads,
                initialPage = savedPage,
                onPageChanged = { pageIdx ->
                    entry.chapter?.let { ch ->
                        val sub = catalog.subjects.find { it.id == ch.subjectId }
                        viewModel.saveReadingPosition(ch, sub, pageIdx, ((pageIdx + 1) * 15).coerceIn(15, 100))
                    }
                },
                onDismiss = { previewPdfEntry = null }
            )
        }
        return
    }

    val canvasBg = EnvsBrandPalette.pageCanvas()
    val headlineColor = EnvsBrandPalette.headlineOnSurface()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        RoyalNavyCurvedTopBar(
            title = "Study Library",
            titleIcon = Icons.AutoMirrored.Filled.MenuBook,
            onBack = onBackToHome,
            backTestTag = "study_back_button"
        ) {
            if (appPrefs.allowStudentUploads) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = { showUploadDialog = true },
                        modifier = Modifier.testTag("student_upload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = strings.uploadNotesPdf,
                            tint = Color.White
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
            // Search Subject field + Filter button
            item {
                ResponsiveContentFrame {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search subject, PDF, or topic...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EnvsBrandPalette.NavyMid) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(26.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = EnvsBrandPalette.NavyMid,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("study_search_input")
                        )

                        Surface(
                            color = if (showFilterStrip) EnvsBrandPalette.GoldBright else EnvsBrandPalette.NavyDeep,
                            shape = CircleShape,
                            border = BorderStroke(1.4.dp, EnvsBrandPalette.GoldBright),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { showFilterStrip = !showFilterStrip },
                                modifier = Modifier.testTag("study_filter_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Toggle Study Filters",
                                    tint = if (showFilterStrip) EnvsBrandPalette.NavyDeep else Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Expandable Filter Pills Row (Subjects / PDF Library / Bookmarks / Continue Reading / My Uploads)
            item {
                AnimatedVisibility(visible = showFilterStrip || libraryFilter != StudyLibraryFilter.SUBJECTS) {
                    ResponsiveContentFrame {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StudyLibraryFilter.entries.forEach { tab ->
                                FilterChip(
                                    selected = libraryFilter == tab,
                                    onClick = { libraryFilter = tab },
                                    label = { Text(tab.label, maxLines = 1) },
                                    leadingIcon = {
                                        val icon = when (tab) {
                                            StudyLibraryFilter.SUBJECTS -> Icons.AutoMirrored.Filled.MenuBook
                                            StudyLibraryFilter.PDF_LIBRARY -> Icons.Default.PictureAsPdf
                                            StudyLibraryFilter.BOOKMARKS -> Icons.Default.Bookmark
                                            StudyLibraryFilter.RECENT -> Icons.Default.PlayCircle
                                            StudyLibraryFilter.MY_UPLOADS -> Icons.Default.UploadFile
                                        }
                                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    modifier = Modifier.testTag("study_filter_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Course & Semester Selector Pill
            item {
                ResponsiveContentFrame {
                    Surface(
                        onClick = { showSelectorDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .testTag("study_course_semester_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = Color(0xFFE5F0FF),
                                shape = CircleShape,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = EnvsBrandPalette.NavyMid,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedCourse?.let { "${it.code} (${it.name})" } ?: strings.selectCourse,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = headlineColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOfNotNull(selectedSemester?.title, selectedUniversity?.shortCode).joinToString(" • ").ifBlank { strings.selectSemester },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Change Course and Semester",
                                tint = EnvsBrandPalette.NavyMid
                            )
                        }
                    }
                }
            }

            when (libraryFilter) {
                StudyLibraryFilter.BOOKMARKS -> {
                    item {
                        ResponsiveContentFrame {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Saved Bookmarks (${student.bookmarks.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = headlineColor
                                )
                                if (student.bookmarks.isEmpty()) {
                                    EmptyIllustrationCard(strings.noBookmarksYet)
                                } else {
                                    student.bookmarks.forEach { bm ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    openedChapterId = bm.chapterId
                                                    requestedReaderTab = ChapterReaderTab.ALL
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = EnvsBrandPalette.GoldRich)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(bm.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
                            }
                        }
                    }
                }

                StudyLibraryFilter.RECENT -> {
                    item {
                        ResponsiveContentFrame {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Continue Reading (${student.readingProgress.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = headlineColor
                                )
                                if (student.readingProgress.isEmpty()) {
                                    EmptyIllustrationCard(strings.noHistoryYet)
                                } else {
                                    student.readingProgress.forEach { prog ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    openedChapterId = prog.chapterId
                                                    requestedReaderTab = ChapterReaderTab.ALL
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(prog.chapterTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        "${prog.subjectName} • ${prog.progressPercent}% read • Section ${prog.lastSectionIndex + 1}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    LinearProgressIndicator(
                                                        progress = { (prog.progressPercent / 100f).coerceIn(0f, 1f) },
                                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                                                    )
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Button(onClick = {
                                                    openedChapterId = prog.chapterId
                                                    requestedReaderTab = ChapterReaderTab.ALL
                                                }) {
                                                    Text("Resume")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                StudyLibraryFilter.MY_UPLOADS -> {
                    item {
                        ResponsiveContentFrame {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (appPrefs.allowStudentUploads) {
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
                                    EmptyIllustrationCard("You have not uploaded personal PDFs or notes yet. Your uploads remain private unless you request public Admin approval.")
                                } else {
                                    student.myUploads.forEach { upl ->
                                        UploadCard(
                                            upload = upl,
                                            onPreviewPdf = { p, n ->
                                                previewPdfEntry = SubjectPdfEntry(
                                                    id = "upl_${upl.id}",
                                                    title = upl.title,
                                                    subtitle = "Private Upload (${upl.approvalStatus})",
                                                    pdfPath = p,
                                                    fileName = n,
                                                    chapter = null
                                                )
                                            }
                                        )
                                    }
                                }
                                if (student.publicUploads.isNotEmpty()) {
                                    Text(
                                        "Approved Peer Uploads",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = headlineColor
                                    )
                                    student.publicUploads.forEach { pub ->
                                        UploadCard(
                                            upload = pub,
                                            onPreviewPdf = { p, n ->
                                                previewPdfEntry = SubjectPdfEntry(
                                                    id = "pub_${pub.id}",
                                                    title = pub.title,
                                                    subtitle = "Peer Approved Upload",
                                                    pdfPath = p,
                                                    fileName = n,
                                                    chapter = null
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                StudyLibraryFilter.PDF_LIBRARY, StudyLibraryFilter.SUBJECTS -> {
                    // Subjects Colorful Card Strip (Mockup)
                    item {
                        ResponsiveContentFrame {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Subjects",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = headlineColor
                                    )
                                    Text(
                                        text = "${subjectsForSemester.size} subjects",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (subjectsForSemester.isEmpty()) {
                                    Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                        EmptyIllustrationCard("No subjects match your search in this semester.")
                                    }
                                } else {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        itemsIndexed(subjectsForSemester, key = { _, s -> s.id }) { idx, subject ->
                                            val pdfCount = subjectPdfsBySubjectId[subject.id]?.size ?: 0
                                            val style = subjectVisualStyleFor(subject.code, subject.name, idx)
                                            val isSelected = subject.id == selectedSubjectId
                                            VibrantSubjectCard(
                                                subject = subject,
                                                pdfCount = pdfCount,
                                                gradient = style.gradient,
                                                icon = style.icon,
                                                isSelected = isSelected,
                                                onClick = { selectedSubjectId = subject.id }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quick Access 2x2 Grid (Chapter-Wise Notes, Important Questions, MCQ Practice, Revision Notes)
                    if (libraryFilter == StudyLibraryFilter.SUBJECTS) {
                        item {
                            ResponsiveContentFrame {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val firstChapterId = chaptersForSubject.firstOrNull()?.id
                                    Text(
                                        text = "Quick Access",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = headlineColor
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StudyQuickAccessCard(
                                            title = "Chapter-Wise\nNotes",
                                            icon = Icons.Default.Description,
                                            iconBg = Color(0xFFE3EEFF),
                                            iconTint = Color(0xFF1A6AF0),
                                            headlineColor = headlineColor,
                                            modifier = Modifier.weight(1f).testTag("study_qa_notes"),
                                            onClick = {
                                                if (firstChapterId != null) {
                                                    requestedReaderTab = ChapterReaderTab.NOTES
                                                    openedChapterId = firstChapterId
                                                }
                                            }
                                        )
                                        StudyQuickAccessCard(
                                            title = "Important\nQuestions",
                                            icon = Icons.Default.Star,
                                            iconBg = Color(0xFFFFF3D1),
                                            iconTint = EnvsBrandPalette.GoldRich,
                                            headlineColor = headlineColor,
                                            modifier = Modifier.weight(1f).testTag("study_qa_important"),
                                            onClick = {
                                                if (firstChapterId != null) {
                                                    requestedReaderTab = ChapterReaderTab.IMPORTANT
                                                    openedChapterId = firstChapterId
                                                }
                                            }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StudyQuickAccessCard(
                                            title = "MCQ\nPractice",
                                            icon = Icons.Default.CheckCircle,
                                            iconBg = Color(0xFFDCF6E8),
                                            iconTint = Color(0xFF0E8A4B),
                                            headlineColor = headlineColor,
                                            modifier = Modifier.weight(1f).testTag("study_qa_mcq"),
                                            onClick = {
                                                if (firstChapterId != null) {
                                                    requestedReaderTab = ChapterReaderTab.MCQ
                                                    openedChapterId = firstChapterId
                                                }
                                            }
                                        )
                                        StudyQuickAccessCard(
                                            title = "Revision\nNotes",
                                            icon = Icons.Default.Lightbulb,
                                            iconBg = Color(0xFFFFF4DC),
                                            iconTint = Color(0xFFE07A00),
                                            headlineColor = headlineColor,
                                            modifier = Modifier.weight(1f).testTag("study_qa_revision"),
                                            onClick = { showRevisionSheet = true }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Continue Reading Card for selected subject / latest chapter
                    val subjectResume = student.readingProgress.firstOrNull { prog ->
                        chaptersForSubject.any { it.id == prog.chapterId }
                    } ?: student.readingProgress.firstOrNull()
                    if (subjectResume != null && libraryFilter == StudyLibraryFilter.SUBJECTS) {
                        item {
                            ResponsiveContentFrame {
                                Surface(
                                    onClick = {
                                        requestedReaderTab = ChapterReaderTab.ALL
                                        openedChapterId = subjectResume.chapterId
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .background(Brush.horizontalGradient(listOf(EnvsBrandPalette.NavyDeep, EnvsBrandPalette.NavyMid)))
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = strings.continueLearning,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EnvsBrandPalette.GoldBright,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = subjectResume.chapterTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${subjectResume.subjectName} • ${subjectResume.progressPercent}% completed",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFD6E4FF)
                                            )
                                        }
                                        Surface(
                                            color = EnvsBrandPalette.GoldBright,
                                            shape = RoundedCornerShape(18.dp)
                                        ) {
                                            Text(
                                                text = "Resume →",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = EnvsBrandPalette.NavyDeep,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Subject PDF Library
                    if (currentSubjectPdfs.isNotEmpty() || libraryFilter == StudyLibraryFilter.PDF_LIBRARY) {
                        item {
                            ResponsiveContentFrame {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "PDF Library • ${selectedSubject?.code ?: "All"}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = headlineColor
                                        )
                                        Text(
                                            text = "${currentSubjectPdfs.size} PDFs",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (currentSubjectPdfs.isEmpty()) {
                                        EmptyIllustrationCard("No approved PDFs published for ${selectedSubject?.name ?: "this subject"} yet.")
                                    } else {
                                        currentSubjectPdfs.forEach { pdf ->
                                            val isPdfBookmarked = student.bookmarks.any { it.targetId == pdf.id }
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { previewPdfEntry = pdf }
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Surface(
                                                        color = Color(0xFFFFEAE8),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.size(42.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.PictureAsPdf,
                                                                contentDescription = null,
                                                                tint = Color(0xFFD93025)
                                                            )
                                                        }
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = pdf.title,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = headlineColor,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = pdf.subtitle,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    if (pdf.chapter != null) {
                                                        IconButton(
                                                            onClick = {
                                                                viewModel.toggleBookmark(
                                                                    targetType = "MATERIAL",
                                                                    targetId = pdf.id,
                                                                    title = pdf.title,
                                                                    subtitle = pdf.subtitle,
                                                                    chapterId = pdf.chapter.id,
                                                                    subjectId = pdf.chapter.subjectId,
                                                                    subjectName = selectedSubject?.name.orEmpty(),
                                                                    chapterTitle = pdf.chapter.title
                                                                )
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = if (isPdfBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                                contentDescription = "Bookmark PDF",
                                                                tint = EnvsBrandPalette.GoldRich
                                                            )
                                                        }
                                                    }
                                                    Surface(
                                                        color = EnvsBrandPalette.NavyDeep,
                                                        shape = RoundedCornerShape(14.dp)
                                                    ) {
                                                        Text(
                                                            text = "Open",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

                    // Chapters in selected Subject
                    if (libraryFilter == StudyLibraryFilter.SUBJECTS) {
                        item {
                            ResponsiveContentFrame {
                                Surface(
                                    color = EnvsBrandPalette.NavyDeep,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${selectedSubject?.name ?: "Chapters"} (${chaptersForSubject.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = selectedSubject?.code.orEmpty(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EnvsBrandPalette.GoldBright
                                        )
                                    }
                                }
                            }
                        }

                        if (chaptersForSubject.isEmpty()) {
                            item {
                                ResponsiveContentFrame {
                                    Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                        EmptyIllustrationCard("No approved chapters match this selection yet.")
                                    }
                                }
                            }
                        } else {
                            items(chaptersForSubject, key = { it.id }) { ch ->
                                val isDone = student.completions.any { it.chapterId == ch.id }
                                val chProgress = student.readingProgress.find { it.chapterId == ch.id }
                                ResponsiveContentFrame {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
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
                                                color = if (isDone) Color(0xFFDCF6E8) else Color(0xFFDCEBFF),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.size(42.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                                                        contentDescription = null,
                                                        tint = if (isDone) Color(0xFF0E8A4B) else EnvsBrandPalette.NavyMid
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "Chapter ${ch.number}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EnvsBrandPalette.NavyMid
                                                )
                                                Text(
                                                    text = ch.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = headlineColor
                                                )
                                                if (chProgress != null) {
                                                    Text(
                                                        text = "Read ${chProgress.progressPercent}% • Section ${chProgress.lastSectionIndex + 1}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open chapter")
                                        }
                                    }
                                }
                            }
                        }

                        // PYQ Card
                        item {
                            ResponsiveContentFrame {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                        .clickable(onClick = onOpenPyqPapers)
                                        .testTag("study_open_pyq_card")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            color = Color(0xFFFFF4D6),
                                            shape = CircleShape,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = EnvsBrandPalette.GoldRich)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Previous Year Question Papers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = headlineColor)
                                            Text("Exam papers, answers & Audio Learning (${catalog.previousYearPapers.size})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open Previous Year Papers")
                                    }
                                }
                            }
                        }

                        // Mockup Footer Banner ("Study Today... Achieve Tomorrow...")
                        item {
                            ResponsiveContentFrame {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF0A2463), Color(0xFF1543A8))))
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.16f),
                                            shape = CircleShape,
                                            border = BorderStroke(1.2.dp, EnvsBrandPalette.GoldBright),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = EnvsBrandPalette.GoldBright)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Study Today...",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontStyle = FontStyle.Italic,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "Achieve Tomorrow...",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontStyle = FontStyle.Italic,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = EnvsBrandPalette.GoldBright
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

    previewPdfEntry?.let { entry ->
        val savedPage = entry.chapter?.let { ch ->
            student.readingProgress.find { it.chapterId == ch.id }?.lastSectionIndex
        } ?: 0
        PdfPagePreviewDialog(
            pdfPath = entry.pdfPath,
            fileName = entry.fileName,
            allowDownload = appPrefs.allowPdfDownloads,
            initialPage = savedPage,
            onPageChanged = { pageIdx ->
                entry.chapter?.let { ch ->
                    val sub = catalog.subjects.find { it.id == ch.subjectId }
                    viewModel.saveReadingPosition(ch, sub, pageIdx, ((pageIdx + 1) * 15).coerceIn(15, 100))
                }
            },
            onDismiss = { previewPdfEntry = null }
        )
    }

    if (showSelectorDialog) {
        CourseUniversitySemesterSelectorDialog(
            catalog = catalog,
            selectedCourseId = selectedCourseId,
            selectedUniversityId = selectedUniversityId,
            selectedSemesterId = selectedSemesterId,
            onCourseSelected = { selectedCourseId = it },
            onUniversitySelected = { selectedUniversityId = it },
            onSemesterSelected = { selectedSemesterId = it },
            onDismiss = { showSelectorDialog = false }
        )
    }

    if (showRevisionSheet) {
        val revisionMaterials = remember(catalog.approvedMaterials, chaptersForSubject) {
            val chIds = chaptersForSubject.map { it.id }.toSet()
            catalog.approvedMaterials.filter { it.chapterId in chIds && it.revisionSummary.isNotBlank() }
        }
        AlertDialog(
            onDismissRequest = { showRevisionSheet = false },
            title = {
                Text(
                    text = "Revision Notes • ${selectedSubject?.name ?: "Subject"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (revisionMaterials.isEmpty()) {
                        Text("No quick revision summaries published for this subject yet. Open any chapter to study its notes.")
                    } else {
                        revisionMaterials.forEach { mat ->
                            val ch = chaptersForSubject.find { it.id == mat.chapterId }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (ch != null) {
                                            showRevisionSheet = false
                                            requestedReaderTab = ChapterReaderTab.NOTES
                                            openedChapterId = ch.id
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = ch?.let { "Ch ${it.number}: ${mat.title}" } ?: mat.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(mat.revisionSummary, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRevisionSheet = false }) { Text("Close") }
            }
        )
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
private fun VibrantSubjectCard(
    subject: SubjectEntity,
    pdfCount: Int,
    gradient: List<Color>,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = if (isSelected) BorderStroke(2.5.dp, EnvsBrandPalette.GoldBright) else BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        shadowElevation = if (isSelected) 7.dp else 3.dp,
        color = Color.Transparent,
        modifier = Modifier
            .width(142.dp)
            .height(176.dp)
            .testTag("subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradient))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(56.dp).align(Alignment.CenterHorizontally)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = subject.name,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subject.code.isNotBlank()) {
                    Text(
                        text = "(${subject.code})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEFF5FF),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$pdfCount PDFs",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open ${subject.name}",
                            tint = gradient.last(),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyQuickAccessCard(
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
        modifier = modifier.defaultMinSize(minHeight = 68.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = iconBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = headlineColor,
                lineHeight = 16.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun CourseUniversitySemesterSelectorDialog(
    catalog: AcademicCatalogState,
    selectedCourseId: String,
    selectedUniversityId: String,
    selectedSemesterId: String,
    onCourseSelected: (String) -> Unit,
    onUniversitySelected: (String) -> Unit,
    onSemesterSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val universities = remember(catalog.universities, selectedCourseId) {
        catalog.universities.filter { it.courseId == selectedCourseId }.ifEmpty { catalog.universities }
    }
    val semesters = remember(catalog.semesters, selectedUniversityId) {
        catalog.semesters.filter { it.universityId == selectedUniversityId }.ifEmpty { catalog.semesters }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Course & Semester", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Course", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    catalog.courses.forEach { c ->
                        FilterChip(
                            selected = c.id == selectedCourseId,
                            onClick = { onCourseSelected(c.id) },
                            label = { Text("${c.code} (${c.name})") }
                        )
                    }
                }
                Text("University", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    universities.forEach { u ->
                        FilterChip(
                            selected = u.id == selectedUniversityId,
                            onClick = { onUniversitySelected(u.id) },
                            label = { Text("${u.name} (${u.city})") }
                        )
                    }
                }
                Text("Semester", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    semesters.forEach { s ->
                        FilterChip(
                            selected = s.id == selectedSemesterId,
                            onClick = { onSemesterSelected(s.id) },
                            label = { Text(s.title) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun UploadCard(
    upload: StudentUploadEntity,
    onPreviewPdf: (String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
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
