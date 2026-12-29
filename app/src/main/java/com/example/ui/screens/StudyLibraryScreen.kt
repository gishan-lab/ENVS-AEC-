package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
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
import com.example.ui.components.AnimatedBluePadlockIcon
import com.example.ui.components.AnimatedBookmark3DIcon
import com.example.ui.components.AnimatedFloatingHeartBadge
import com.example.ui.components.AnimatedPageTurnBookIcon
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.PdfPagePreviewDialog
import com.example.ui.components.ResponsiveContentFrame
import com.example.ui.components.Romantic3DSubjectCard
import com.example.ui.components.RomanticAmbientBackground
import com.example.ui.components.RomanticRoseCornerDecoration
import com.example.ui.components.RomanticSemesterDropdownPill
import com.example.ui.components.RomanticStudyLibraryHeader
import com.example.ui.components.RomanticSubjectDetailsPanel
import com.example.ui.components.RomanticSubjectTabPill
import com.example.ui.components.diagonalLightSweep
import com.example.ui.components.ElectromagneticEnvsAecBridge
import com.example.ui.components.NewAddedBadge
import com.example.ui.components.isNewAddedPdf
import com.example.ui.components.premiumTouchTilt
import com.example.ui.components.staggeredEntrance
import com.example.ui.components.subjectVisualStyleFor
import com.example.util.LocalAppStrings
import com.example.util.PdfUtils
import android.widget.Toast
import kotlinx.coroutines.launch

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
    val chapter: ChapterEntity?,
    val isNewAdded: Boolean = false
)

private fun formatAssetPdfTitle(assetFileName: String): String {
    return assetFileName
        .removeSuffix(".pdf")
        .replace('_', ' ')
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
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
                .filter { mat ->
                    mat.chapterId in chMap.keys &&
                        !mat.sourcePdfPath.isNullOrBlank() &&
                        com.example.domain.AcademicScopeHelper.matchesInstitutionScope(
                            mat.universityId,
                            mat.collegeId,
                            selectedUniversityId,
                            user.collegeId
                        )
                }
                .groupBy { mat -> mat.sourcePdfPath.orEmpty() to (mat.sourcePdfName ?: "${mat.title}.pdf") }
                .values
                .map { group ->
                    val firstMat = group.first()
                    val coveredChapters = group
                        .mapNotNull { chMap[it.chapterId] }
                        .distinctBy { it.id }
                        .sortedBy { it.number }
                    val firstCh = coveredChapters.firstOrNull()
                    val exactName = firstMat.sourcePdfName ?: "${firstMat.title}.pdf"
                    val subtitle = when {
                        coveredChapters.size > 1 ->
                            "PDF File • Covers Ch ${coveredChapters.joinToString(", ") { it.number.toString() }}"
                        firstCh != null ->
                            "PDF File • Chapter ${firstCh.number}: ${firstCh.title}"
                        else -> "PDF File • ${firstMat.title}"
                    }
                    SubjectPdfEntry(
                        id = "matpdf_${firstMat.id}",
                        title = exactName,
                        subtitle = subtitle,
                        pdfPath = firstMat.sourcePdfPath.orEmpty(),
                        fileName = exactName,
                        chapter = firstCh,
                        isNewAdded = isNewAddedPdf(firstMat.id, firstMat.createdAt) ||
                            (firstCh != null && isNewAddedPdf(firstCh.id, firstCh.createdAt))
                    )
                }
            val pyqPdfs = catalog.previousYearPapers
                .filter { pyq ->
                    pyq.subjectId == sub.id &&
                        !pyq.pdfPath.isNullOrBlank() &&
                        com.example.domain.AcademicScopeHelper.matchesInstitutionScope(
                            pyq.universityId,
                            pyq.collegeId,
                            selectedUniversityId,
                            user.collegeId
                        )
                }
                .map { pyq ->
                    SubjectPdfEntry(
                        id = "pyqpdf_${pyq.id}",
                        title = pyq.pdfFileName ?: pyq.title,
                        subtitle = "PDF File • ${pyq.year} ${pyq.examType.replace('_', ' ')}",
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

    val allLibraryPdfs = remember(subjectPdfsBySubjectId, context, searchQuery) {
        val merged = linkedMapOf<String, SubjectPdfEntry>()
        subjectPdfsBySubjectId.values.flatten().forEach { entry ->
            val key = entry.pdfPath.lowercase()
            if (key.isNotBlank() && !merged.containsKey(key)) {
                merged[key] = entry
            }
        }
        PdfUtils.listBundledAssetPdfs(context).forEach { assetName ->
            val assetPath = "asset://$assetName"
            val key = assetPath.lowercase()
            if (!merged.containsKey(key)) {
                merged[key] = SubjectPdfEntry(
                    id = "asset_${assetName.removeSuffix(".pdf")}",
                    title = formatAssetPdfTitle(assetName),
                    subtitle = "Bundled PDF File • $assetName",
                    pdfPath = assetPath,
                    fileName = assetName,
                    chapter = null
                )
            }
        }
        val list = merged.values.toList()
        if (searchQuery.isBlank()) list
        else list.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.fileName.contains(searchQuery, ignoreCase = true)
        }
    }

    val scope = rememberCoroutineScope()
    var selectedPdfIds by remember { mutableStateOf(setOf<String>()) }
    var downloadingPdfIds by remember { mutableStateOf(setOf<String>()) }
    var downloadedPdfIds by remember { mutableStateOf(setOf<String>()) }
    var isBatchDownloading by remember { mutableStateOf(false) }

    val triggerSinglePdfDownload: (SubjectPdfEntry) -> Unit = { entry ->
        if (entry.id !in downloadingPdfIds) {
            downloadingPdfIds = downloadingPdfIds + entry.id
            scope.launch {
                val res = PdfUtils.savePdfToDownloads(
                    context = context,
                    sourcePath = entry.pdfPath,
                    fileName = entry.fileName
                )
                downloadingPdfIds = downloadingPdfIds - entry.id
                res.fold(
                    onSuccess = { saved ->
                        downloadedPdfIds = downloadedPdfIds + entry.id
                        Toast.makeText(
                            context,
                            "Downloaded: ${saved.locationLabel}/${saved.displayName}",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onFailure = { err ->
                        Toast.makeText(
                            context,
                            err.message ?: "Download failed.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }

    val triggerBatchPdfDownload: (List<SubjectPdfEntry>) -> Unit = { targets ->
        if (targets.isNotEmpty() && !isBatchDownloading) {
            isBatchDownloading = true
            val targetIds = targets.map { it.id }.toSet()
            downloadingPdfIds = downloadingPdfIds + targetIds
            scope.launch {
                val result = PdfUtils.savePdfBatchToDownloads(
                    context = context,
                    items = targets.map { it.pdfPath to it.fileName }
                )
                downloadingPdfIds = downloadingPdfIds - targetIds
                if (result.successCount > 0) {
                    downloadedPdfIds = downloadedPdfIds + targetIds
                }
                isBatchDownloading = false
                val msg = if (result.failedCount == 0) {
                    "${result.successCount} PDF saved to ${result.locationLabel}"
                } else {
                    "${result.successCount} saved, ${result.failedCount} failed (${result.locationLabel})"
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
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

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val headlineColor = if (isDarkTheme) Color.White else Color(0xFF0A2563)
    val romanticPageGradient = if (isDarkTheme) {
        Brush.verticalGradient(listOf(Color(0xFF0A102E), Color(0xFF1A103C), Color(0xFF0D1B3E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFDF2F8), Color(0xFFF3E8FF), Color(0xFFE0F2FE), Color(0xFFFCE7F3)))
    }

    val chapterCountBySubject = remember(catalog.approvedChapters) {
        catalog.approvedChapters.groupingBy { it.subjectId }.eachCount()
    }
    val qaCountBySubject = remember(catalog.approvedQuestions) {
        catalog.approvedQuestions.groupingBy { it.subjectId }.eachCount()
    }
    val mcqCountForSelected = remember(catalog.approvedQuestions, selectedSubjectId) {
        catalog.approvedQuestions.count {
            it.subjectId == selectedSubjectId && it.type.equals("MCQ", ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(romanticPageGradient)
    ) {
        // Non-interactive romantic ambient floating hearts & orbs behind content
        RomanticAmbientBackground(
            isDark = isDarkTheme,
            modifier = Modifier.fillMaxSize()
        )
        // Corner red roses framing lower edges
        RomanticRoseCornerDecoration(
            modifier = Modifier
                .size(104.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-18).dp, y = 12.dp)
                .graphicsLayer { alpha = if (isDarkTheme) 0.58f else 0.72f }
        )
        RomanticRoseCornerDecoration(
            modifier = Modifier
                .size(104.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 18.dp, y = 12.dp)
                .graphicsLayer {
                    scaleX = -1f
                    alpha = if (isDarkTheme) 0.58f else 0.72f
                }
        )

        Column(modifier = Modifier.fillMaxSize()) {
            RomanticStudyLibraryHeader(
                allowUploads = appPrefs.allowStudentUploads,
                uploadContentDescription = strings.uploadNotesPdf,
                onBack = onBackToHome,
                onOpenPyq = onOpenPyqPapers,
                onOpenUpload = { showUploadDialog = true },
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                showFilterStrip = showFilterStrip,
                onToggleFilterStrip = { showFilterStrip = !showFilterStrip }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Enrolled Semester Dropdown Pill
                item {
                    ResponsiveContentFrame {
                        val primarySemTitle = "My Enrolled Semester (${subjectsForSemester.size} Subjects)"
                        val secondaryContext = listOfNotNull(
                            selectedCourse?.let { "${it.code} (${it.name})" },
                            selectedSemester?.title,
                            selectedUniversity?.shortCode
                        ).joinToString(" • ")
                        RomanticSemesterDropdownPill(
                            primaryLabel = primarySemTitle,
                            secondaryLabel = secondaryContext,
                            isExpanded = showSelectorDialog,
                            onClick = { showSelectorDialog = true },
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }

                // Prominent 3 Romantic Pill Tabs (Subjects | Bookmarks | Private Notes)
                item {
                    ResponsiveContentFrame {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            RomanticSubjectTabPill(
                                label = "Subjects",
                                selected = libraryFilter == StudyLibraryFilter.SUBJECTS,
                                iconContent = { AnimatedPageTurnBookIcon(modifier = Modifier.size(18.dp)) },
                                onClick = { libraryFilter = StudyLibraryFilter.SUBJECTS },
                                testTag = "study_filter_subjects",
                                modifier = Modifier.weight(0.95f)
                            )
                            RomanticSubjectTabPill(
                                label = "Bookmarks (${student.bookmarks.size})",
                                selected = libraryFilter == StudyLibraryFilter.BOOKMARKS,
                                iconContent = { AnimatedBookmark3DIcon(modifier = Modifier.size(17.dp)) },
                                onClick = { libraryFilter = StudyLibraryFilter.BOOKMARKS },
                                testTag = "study_filter_bookmarks",
                                modifier = Modifier.weight(1.05f)
                            )
                            RomanticSubjectTabPill(
                                label = "Private Notes (${student.myUploads.size})",
                                selected = libraryFilter == StudyLibraryFilter.MY_UPLOADS,
                                iconContent = { AnimatedBluePadlockIcon(modifier = Modifier.size(17.dp)) },
                                onClick = { libraryFilter = StudyLibraryFilter.MY_UPLOADS },
                                testTag = "study_filter_my_uploads",
                                modifier = Modifier.weight(1.12f)
                            )
                        }
                    }
                }

                // Prominent 1-Tap PDF Library & Multi-Download Banner Pill
                item {
                    ResponsiveContentFrame {
                        val isPdfTabActive = libraryFilter == StudyLibraryFilter.PDF_LIBRARY
                        Surface(
                            onClick = {
                                libraryFilter = if (isPdfTabActive) StudyLibraryFilter.SUBJECTS else StudyLibraryFilter.PDF_LIBRARY
                            },
                            color = if (isPdfTabActive) EnvsBrandPalette.NavyDeep else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = 1.2.dp,
                                color = if (isPdfTabActive) EnvsBrandPalette.GoldBright else Color(0xFFD93025).copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .testTag("open_all_pdfs_download_tab")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = if (isPdfTabActive) Color.White.copy(alpha = 0.14f) else Color(0xFFFFEAE8),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = if (isPdfTabActive) EnvsBrandPalette.GoldBright else Color(0xFFD93025),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "All PDF Files (${allLibraryPdfs.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPdfTabActive) Color.White else headlineColor
                                    )
                                    Text(
                                        text = "Select & download PDFs directly to Downloads/EduNova",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPdfTabActive) Color(0xFFD6E4FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = if (isPdfTabActive) EnvsBrandPalette.GoldBright else EnvsBrandPalette.NavyDeep,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPdfTabActive) Icons.Default.Check else Icons.Default.Download,
                                            contentDescription = null,
                                            tint = if (isPdfTabActive) EnvsBrandPalette.NavyDeep else Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isPdfTabActive) "Active" else "Select",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPdfTabActive) EnvsBrandPalette.NavyDeep else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Expandable extra filter strip preserving PDF Library & Continue Reading
                item {
                    AnimatedVisibility(
                        visible = showFilterStrip ||
                            libraryFilter == StudyLibraryFilter.PDF_LIBRARY ||
                            libraryFilter == StudyLibraryFilter.RECENT
                    ) {
                        ResponsiveContentFrame {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(StudyLibraryFilter.PDF_LIBRARY, StudyLibraryFilter.RECENT).forEach { tab ->
                                    FilterChip(
                                        selected = libraryFilter == tab,
                                        onClick = { libraryFilter = tab },
                                        label = { Text(tab.label, maxLines = 1) },
                                        leadingIcon = {
                                            val icon = when (tab) {
                                                StudyLibraryFilter.PDF_LIBRARY -> Icons.Default.PictureAsPdf
                                                else -> Icons.Default.PlayCircle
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
                    // Prominent Romantic 3D Subject Cards Row
                    item {
                        ResponsiveContentFrame {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AnimatedFloatingHeartBadge(
                                        phaseOffset = 0.2f,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Subjects (${subjectsForSemester.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = headlineColor
                                    )
                                    AnimatedFloatingHeartBadge(
                                        phaseOffset = 1.6f,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                if (subjectsForSemester.isEmpty()) {
                                    Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                        EmptyIllustrationCard("No subjects match your search in this semester.")
                                    }
                                } else {
                                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                        val computedCardWidth = ((maxWidth - 38.dp) / 2).coerceIn(156.dp, 210.dp)
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            itemsIndexed(subjectsForSemester, key = { _, s -> s.id }) { idx, subject ->
                                                val pdfCount = subjectPdfsBySubjectId[subject.id]?.size ?: 0
                                                val chCount = chapterCountBySubject[subject.id] ?: 0
                                                val qCount = qaCountBySubject[subject.id] ?: 0
                                                val isSelected = subject.id == selectedSubjectId
                                                Romantic3DSubjectCard(
                                                    index = idx,
                                                    subject = subject,
                                                    chapterCount = chCount,
                                                    qaCount = qCount,
                                                    pdfCount = pdfCount,
                                                    cardWidth = computedCardWidth,
                                                    isSelected = isSelected,
                                                    onClick = { selectedSubjectId = subject.id }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Electromagnetic animated wire bridge separating ENVS & AEC
                    val hasEnvs = catalog.subjects.any { it.id == "sub_envs_101" }
                    val hasAec = catalog.subjects.any { it.id == "sub_eng_aec1" }
                    if (libraryFilter == StudyLibraryFilter.SUBJECTS && hasEnvs && hasAec) {
                        item {
                            ResponsiveContentFrame {
                                ElectromagneticEnvsAecBridge(
                                    envsSelected = selectedSubjectId == "sub_envs_101",
                                    aecSelected = selectedSubjectId == "sub_eng_aec1",
                                    onSelectEnvs = { selectedSubjectId = "sub_envs_101" },
                                    onSelectAec = { selectedSubjectId = "sub_eng_aec1" }
                                )
                            }
                        }
                    }

                    // Selected Subject Details Panel (Cradled Earth / Subject Emblem + Quote + 2x2 Action Pills)
                    if (libraryFilter == StudyLibraryFilter.SUBJECTS && selectedSubject != null) {
                        item {
                            ResponsiveContentFrame {
                                val firstChapterId = chaptersForSubject.firstOrNull()?.id
                                RomanticSubjectDetailsPanel(
                                    subject = selectedSubject,
                                    mcqCount = mcqCountForSelected,
                                    onOpenChapterNotes = {
                                        if (firstChapterId != null) {
                                            requestedReaderTab = ChapterReaderTab.NOTES
                                            openedChapterId = firstChapterId
                                        }
                                    },
                                    onOpenImportantQa = {
                                        if (firstChapterId != null) {
                                            requestedReaderTab = ChapterReaderTab.IMPORTANT
                                            openedChapterId = firstChapterId
                                        }
                                    },
                                    onOpenMcqPractice = {
                                        if (firstChapterId != null) {
                                            requestedReaderTab = ChapterReaderTab.MCQ
                                            openedChapterId = firstChapterId
                                        }
                                    },
                                    onOpenPrevYearPapers = onOpenPyqPapers,
                                    onOpenRevisionNotes = { showRevisionSheet = true }
                                )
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

                    // Subject / All PDF Library with Multi-Select & 1-Tap Direct Download
                    val displayedPdfs = if (libraryFilter == StudyLibraryFilter.PDF_LIBRARY) allLibraryPdfs else currentSubjectPdfs
                    if (displayedPdfs.isNotEmpty() || libraryFilter == StudyLibraryFilter.PDF_LIBRARY) {
                        item {
                            ResponsiveContentFrame {
                                val displayedIds = displayedPdfs.map { it.id }.toSet()
                                val selectedInView = displayedPdfs.filter { it.id in selectedPdfIds }
                                val allSelected = displayedPdfs.isNotEmpty() && selectedInView.size == displayedPdfs.size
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
                                            text = if (libraryFilter == StudyLibraryFilter.PDF_LIBRARY) {
                                                "All PDF Downloads (${displayedPdfs.size})"
                                            } else {
                                                "PDF Library • ${selectedSubject?.code ?: "All"}"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = headlineColor
                                        )
                                        Text(
                                            text = if (selectedInView.isNotEmpty()) "${selectedInView.size} selected" else "${displayedPdfs.size} PDFs",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (displayedPdfs.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FilterChip(
                                                selected = allSelected,
                                                onClick = {
                                                    selectedPdfIds = if (allSelected) {
                                                        selectedPdfIds - displayedIds
                                                    } else {
                                                        selectedPdfIds + displayedIds
                                                    }
                                                },
                                                label = { Text(if (allSelected) "Clear All" else "Select All (${displayedPdfs.size})") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = if (allSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("pdf_select_all_chip")
                                            )
                                            Button(
                                                enabled = selectedInView.isNotEmpty() && !isBatchDownloading,
                                                onClick = { triggerBatchPdfDownload(selectedInView) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("download_selected_pdfs_button")
                                            ) {
                                                if (isBatchDownloading) {
                                                    CircularProgressIndicator(
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Saving...", maxLines = 1)
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.Download,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (selectedInView.isEmpty()) "Download Selected" else "Download (${selectedInView.size})",
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (displayedPdfs.isEmpty()) {
                                        EmptyIllustrationCard("No PDFs match your search yet.")
                                    } else {
                                        displayedPdfs.forEach { pdf ->
                                            val isPdfBookmarked = student.bookmarks.any { it.targetId == pdf.id }
                                            val isChecked = pdf.id in selectedPdfIds
                                            val isRowDownloading = pdf.id in downloadingPdfIds
                                            val isRowDownloaded = pdf.id in downloadedPdfIds
                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isChecked) {
                                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                                                    } else {
                                                        MaterialTheme.colorScheme.surface
                                                    }
                                                ),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(
                                                    width = if (isChecked) 1.4.dp else 1.dp,
                                                    color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("pdf_item_card_${pdf.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { previewPdfEntry = pdf }
                                                        .padding(start = 4.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Checkbox(
                                                        checked = isChecked,
                                                        onCheckedChange = { checked ->
                                                            selectedPdfIds = if (checked) {
                                                                selectedPdfIds + pdf.id
                                                            } else {
                                                                selectedPdfIds - pdf.id
                                                            }
                                                        },
                                                        modifier = Modifier.testTag("pdf_checkbox_${pdf.id}")
                                                    )
                                                    Surface(
                                                        color = Color(0xFFFFEAE8),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.size(38.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.PictureAsPdf,
                                                                contentDescription = null,
                                                                tint = Color(0xFFD93025),
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(Modifier.width(4.dp))
                                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            if (pdf.isNewAdded) {
                                                                NewAddedBadge()
                                                            }
                                                            Text(
                                                                text = pdf.title,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = headlineColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        Text(
                                                            text = if (isRowDownloaded) "Saved to Downloads/EduNova • ${pdf.fileName}" else pdf.subtitle,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isRowDownloaded) Color(0xFF0E8A4B) else MaterialTheme.colorScheme.onSurfaceVariant,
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
                                                    FilledTonalIconButton(
                                                        enabled = !isRowDownloading,
                                                        onClick = { triggerSinglePdfDownload(pdf) },
                                                        modifier = Modifier.testTag("download_pdf_${pdf.id}")
                                                    ) {
                                                        if (isRowDownloading) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(18.dp),
                                                                strokeWidth = 2.dp
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = if (isRowDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                                                contentDescription = "Download ${pdf.fileName}",
                                                                tint = if (isRowDownloaded) Color(0xFF0E8A4B) else EnvsBrandPalette.NavyDeep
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
                                    val chapterInteraction = remember { MutableInteractionSource() }
                                    Card(
                                        onClick = {
                                            requestedReaderTab = ChapterReaderTab.ALL
                                            openedChapterId = ch.id
                                        },
                                        interactionSource = chapterInteraction,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                            .premiumTouchTilt(interactionSource = chapterInteraction, maxTiltDegrees = 4f, pressedScale = 0.985f)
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
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = "Chapter ${ch.number}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EnvsBrandPalette.NavyMid
                                                    )
                                                    if (isNewAddedPdf(ch.id, ch.createdAt)) {
                                                        NewAddedBadge()
                                                    }
                                                }
                                                Text(
                                                    text = ch.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = headlineColor
                                                )
                                                val chapterPdfMaterial = catalog.approvedMaterials.firstOrNull {
                                                    it.chapterId == ch.id && !it.sourcePdfPath.isNullOrBlank()
                                                }
                                                val displayPdfName = ch.sourcePdfName ?: chapterPdfMaterial?.sourcePdfName
                                                if (!displayPdfName.isNullOrBlank()) {
                                                    Surface(
                                                        color = Color(0xFFFFF1F0),
                                                        shape = RoundedCornerShape(8.dp),
                                                        border = BorderStroke(0.8.dp, Color(0xFFD93025).copy(alpha = 0.35f)),
                                                        modifier = Modifier
                                                            .padding(top = 3.dp)
                                                            .clickable(enabled = chapterPdfMaterial?.sourcePdfPath != null) {
                                                                val p = chapterPdfMaterial?.sourcePdfPath
                                                                if (!p.isNullOrBlank()) {
                                                                    previewPdfEntry = SubjectPdfEntry(
                                                                        id = "chap_pdf_${ch.id}",
                                                                        title = displayPdfName,
                                                                        subtitle = "Chapter ${ch.number}: ${ch.title}",
                                                                        pdfPath = p,
                                                                        fileName = displayPdfName,
                                                                        chapter = ch
                                                                    )
                                                                }
                                                            }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.PictureAsPdf,
                                                                contentDescription = "PDF File",
                                                                tint = Color(0xFFD93025),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = "PDF File",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color(0xFFD93025)
                                                            )
                                                            Text(
                                                                text = displayPdfName,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = headlineColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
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
    index: Int,
    subject: SubjectEntity,
    pdfCount: Int,
    gradient: List<Color>,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val cardMotion = rememberInfiniteTransition(label = "subject_motion_${subject.id}")
    val iconFloatY by cardMotion.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500 + (index % 5) * 260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "subj_float_${subject.id}"
    )
    val iconRock by cardMotion.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200 + (index % 4) * 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "subj_rock_${subject.id}"
    )
    val goldBorderAlpha by cardMotion.animateFloat(
        initialValue = if (isSelected) 0.72f else 0.35f,
        targetValue = if (isSelected) 1.0f else 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "subj_gold_${subject.id}"
    )
    val isEnvsOrAec = subject.code.contains("ENV", ignoreCase = true) ||
        subject.code.contains("AEC", ignoreCase = true) ||
        subject.name.contains("Environment", ignoreCase = true)
    val isPhilosophy = subject.name.contains("Philosophy", ignoreCase = true)
    val cardBorder = BorderStroke(
        width = if (isSelected) 2.5.dp else if (isEnvsOrAec || isPhilosophy) 1.6.dp else 1.2.dp,
        color = EnvsBrandPalette.GoldBright.copy(alpha = goldBorderAlpha)
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        border = cardBorder,
        shadowElevation = if (isSelected) 9.dp else 4.dp,
        color = Color.Transparent,
        modifier = Modifier
            .width(142.dp)
            .height(176.dp)
            .staggeredEntrance(index = index, stepDelayMillis = 40)
            .premiumTouchTilt(interactionSource = interactionSource, maxTiltDegrees = 8f, pressedScale = 0.96f)
            .testTag("subject_card_${subject.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradient))
                .diagonalLightSweep(
                    durationMillis = 4200 + (index % 4) * 350,
                    peakAlpha = if (isEnvsOrAec || isPhilosophy || isSelected) 0.18f else 0.12f,
                    tint = Color.White
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.White.copy(alpha = if (isSelected) 0.28f else 0.20f),
                    shape = RoundedCornerShape(14.dp),
                    border = if (isEnvsOrAec || isPhilosophy || isSelected) {
                        BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.55f))
                    } else {
                        null
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .align(Alignment.CenterHorizontally)
                        .graphicsLayer {
                            translationY = iconFloatY
                            rotationZ = if (isEnvsOrAec) iconRock else iconRock * 0.4f
                        }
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
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .premiumTouchTilt(interactionSource = interactionSource, maxTiltDegrees = 5f, pressedScale = 0.97f)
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
