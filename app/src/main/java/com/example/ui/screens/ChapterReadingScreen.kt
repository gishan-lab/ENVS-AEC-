package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.audio.AudioLearningPlayerBar
import com.example.audio.AudioSegment
import com.example.audio.rememberAudioLearningManager
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.ui.ScholarViewModel
import com.example.ui.components.CollegeCrestLogo
import com.example.data.local.IndianConstitutionSeedData
import com.example.ui.components.ConstitutionHeroCard
import com.example.ui.components.NewAddedBadge
import com.example.ui.components.isNewAddedPdf
import com.example.ui.StudentPrivateState
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.StudyMaterialRichReader
import com.example.ui.components.parseDefinitions
import com.example.ui.components.parseSections
import com.example.util.LocalAppStrings
import org.json.JSONArray

enum class ChapterReaderTab(val label: String) {
    ALL("All"),
    NOTES("Notes"),
    IMPORTANT("Important Qs"),
    SHORT_Q("Short Qs"),
    LONG_Q("Long Qs"),
    MCQ("MCQ")
}

@Composable
fun ChapterReadingScreen(
    chapter: ChapterEntity,
    subject: SubjectEntity?,
    chaptersInSubject: List<ChapterEntity>,
    materials: List<StudyMaterialEntity>,
    questions: List<QuestionEntity>,
    student: StudentPrivateState,
    branding: BrandingSettingsEntity,
    currentLanguage: AppLanguage,
    initialFilter: ChapterReaderTab = ChapterReaderTab.ALL,
    viewModel: ScholarViewModel,
    onSelectChapter: (ChapterEntity) -> Unit,
    onPreviewPdf: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioManager = rememberAudioLearningManager()
    var readerFilter by remember(chapter.id, initialFilter) { mutableStateOf(initialFilter) }

    val audioSegments = remember(chapter, materials, currentLanguage) {
        val list = mutableListOf<AudioSegment>()
        list.add(AudioSegment("Chapter ${chapter.number}: ${chapter.title}", "${chapter.title}. ${chapter.overview}"))
        materials.forEach { mat ->
            val localizedOverride = when (currentLanguage) {
                AppLanguage.BENGALI -> mat.bnTranslation?.takeIf { it.isNotBlank() }
                AppLanguage.HINDI -> mat.hiTranslation?.takeIf { it.isNotBlank() }
                AppLanguage.ENGLISH -> null
            }
            if (localizedOverride != null) {
                list.add(AudioSegment(mat.title, localizedOverride))
            } else {
                list.add(AudioSegment(mat.title, mat.summary))
                parseSections(mat.sectionsJson).forEach { sec ->
                    list.add(AudioSegment(sec.heading, "${sec.heading}. ${sec.subheading}. ${sec.body}"))
                }
                val defs = parseDefinitions(mat.definitionsJson)
                if (defs.isNotEmpty()) {
                    list.add(AudioSegment("Key Definitions", defs.joinToString(". ") { "${it.term}: ${it.definition}" }))
                }
                if (mat.revisionSummary.isNotBlank()) {
                    list.add(AudioSegment("Revision Summary", mat.revisionSummary))
                }
            }
        }
        list
    }
    val hasCourseCert = remember(student.certificates, chapter.subjectId) {
        student.certificates.any { it.referenceId == chapter.subjectId }
    }

    BackHandler {
        audioManager.stop()
        onBack()
    }

    LaunchedEffect(chapter.id) {
        audioManager.stop()
        viewModel.recordChapterOpened(chapter, subject)
    }

    val currentIndex = chaptersInSubject.indexOfFirst { it.id == chapter.id }.coerceAtLeast(0)
    val prevChapter = chaptersInSubject.getOrNull(currentIndex - 1)
    val nextChapter = chaptersInSubject.getOrNull(currentIndex + 1)
    val isBookmarked = student.bookmarks.any { it.targetId == chapter.id }
    val isCompleted = student.completions.any { it.chapterId == chapter.id }
    val savedProgress = student.readingProgress.find { it.chapterId == chapter.id }
    val progressPercent = if (isCompleted) 100 else (savedProgress?.progressPercent ?: 33)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Screen 4 Royal Navy Header Bar
        Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    audioManager.stop()
                    onBack()
                }, modifier = Modifier.testTag("chapter_reading_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = null,
                        size = 30.dp,
                        showGoldRing = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chapter Reading", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        if (subject != null) {
                            Text(subject.name, style = MaterialTheme.typography.labelSmall, color = Color(0xFFF7C331))
                        }
                    }
                }
                IconButton(
                    onClick = {
                        viewModel.toggleBookmark(
                            targetType = "CHAPTER",
                            targetId = chapter.id,
                            title = chapter.title,
                            subtitle = subject?.name ?: "Chapter",
                            chapterId = chapter.id,
                            subjectId = chapter.subjectId,
                            subjectName = subject?.name ?: "Subject",
                            chapterTitle = chapter.title
                        )
                    },
                    modifier = Modifier.testTag("bookmark_chapter_button")
                ) {
                    Icon(
                        if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark chapter",
                        tint = Color(0xFFF7C331)
                    )
                }
            }
        }

        // Scrollable Chapter Content
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Chapter Visual Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    CollegeBannerImage(
                        bannerPath = branding.bannerImagePath,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x88061539), Color(0xEB081B4B))
                                )
                            )
                            .padding(14.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = Color(0xFFF7C331),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "Chapter ${chapter.number}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF081B4B),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Chapter ${chapter.number} : ${chapter.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Overview + Language Selector + Completion Action
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(chapter.overview, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = currentLanguage == lang,
                                    onClick = { viewModel.setLanguage(lang) },
                                    label = { Text(lang.nativeLabel) }
                                )
                            }
                        }
                        Button(
                            onClick = { viewModel.toggleChapterCompleted(chapter, subject) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("complete_chapter_button")
                        ) {
                            Icon(if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isCompleted) strings.completedBadge else strings.markCompleted)
                        }
                        if (chapter.subjectId == IndianConstitutionSeedData.SUBJECT_ID) {
                            val subtitle = if (chapter.id == IndianConstitutionSeedData.CHAPTER_1_ID) {
                                "প্রশ্নোত্তর ১–৫০ • মৌলিক ধারণা, প্রস্তাবনা, অধিকার, কেন্দ্র ও রাজ্য • ৫ পৃষ্ঠা"
                            } else {
                                "প্রশ্নোত্তর ৫১–১০০ • উৎস, নাগরিকত্ব, সংসদ, বিচারব্যবস্থা ও সংশোধনী • ৫ পৃষ্ঠা"
                            }
                            ConstitutionHeroCard(subtitle = subtitle)
                        }
                        val chapterPdfMat = materials.firstOrNull { !it.sourcePdfPath.isNullOrBlank() }
                        if (chapterPdfMat?.sourcePdfPath != null) {
                            val pdfName = chapterPdfMat.sourcePdfName ?: chapter.sourcePdfName ?: "${chapter.title}.pdf"
                            var isChapterPdfDownloading by remember(chapterPdfMat.sourcePdfPath) { mutableStateOf(false) }
                            var isChapterPdfSaved by remember(chapterPdfMat.sourcePdfPath) { mutableStateOf(false) }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { onPreviewPdf(chapterPdfMat.sourcePdfPath, pdfName) },
                                    color = Color(0xFFFFF1F0),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.weight(1f).testTag("chapter_open_original_pdf")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF File", tint = Color(0xFFD93025), modifier = Modifier.size(20.dp))
                                        Text("PDF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFD93025))
                                        if (isNewAddedPdf(chapterPdfMat.id, chapterPdfMat.createdAt) || isNewAddedPdf(chapter.id, chapter.createdAt)) {
                                            NewAddedBadge()
                                        }
                                        Text(pdfName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Text("Open", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                FilledTonalIconButton(
                                    enabled = !isChapterPdfDownloading,
                                    onClick = {
                                        isChapterPdfDownloading = true
                                        scope.launch {
                                            val res = com.example.util.PdfUtils.savePdfToDownloads(
                                                context = context,
                                                sourcePath = chapterPdfMat.sourcePdfPath,
                                                fileName = pdfName
                                            )
                                            isChapterPdfDownloading = false
                                            val msg = res.fold(
                                                onSuccess = { saved ->
                                                    isChapterPdfSaved = true
                                                    "Saved: ${saved.locationLabel}/${saved.displayName}"
                                                },
                                                onFailure = { it.message ?: "Download failed." }
                                            )
                                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.testTag("chapter_download_original_pdf")
                                ) {
                                    if (isChapterPdfDownloading) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(
                                            imageVector = if (isChapterPdfSaved) Icons.Default.CheckCircle else Icons.Default.Download,
                                            contentDescription = "Download PDF",
                                            tint = if (isChapterPdfSaved) Color(0xFF0E8A4B) else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        if (hasCourseCert) {
                            Surface(
                                color = Color(0xFFFFF6D6),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD99800))
                                    Text(
                                        text = "Course Completion Certificate unlocked! View & download it from Profile → Achievements & Certificates.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF4D3400)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Audio Learning (Text-to-Speech) Player Bar
            item {
                AudioLearningPlayerBar(
                    title = "Audio Learning: Chapter ${chapter.number}",
                    segments = audioSegments,
                    language = currentLanguage,
                    manager = audioManager,
                    onPlaybackStarted = { viewModel.recordAudioSessionStarted() }
                )
            }

            // Filter Pills inside Chapter Reader
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChapterReaderTab.entries.forEach { tab ->
                        FilterChip(
                            selected = readerFilter == tab,
                            onClick = { readerFilter = tab },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }

            // Study Materials (Notes, Definitions, Key Points, Tables, Diagrams)
            if (readerFilter == ChapterReaderTab.ALL || readerFilter == ChapterReaderTab.NOTES) {
                if (materials.any { it.isAiGenerated }) {
                    item { FirebaseAiNoticeBanner(noticeText = viewModel.aiRepository.statusNotice) }
                }
                if (materials.isEmpty()) {
                    item {
                        EmptyIllustrationCard("No structured notes published for this chapter yet.")
                    }
                } else {
                    items(materials, key = { it.id }) { mat ->
                        LaunchedEffect(mat.id) {
                            viewModel.recordMaterialOpened(mat, chapter, subject)
                        }
                        StudyMaterialRichReader(
                            material = mat,
                            initialSectionIndex = savedProgress?.lastSectionIndex ?: 0,
                            onSectionVisited = { idx, pct ->
                                viewModel.saveReadingPosition(chapter, subject, idx, pct)
                            },
                            onPreviewPdf = onPreviewPdf
                        )
                    }
                }
            }

            // Questions & Answers
            val filteredQuestions = questions.filter { q ->
                when (readerFilter) {
                    ChapterReaderTab.ALL -> true
                    ChapterReaderTab.IMPORTANT -> q.isImportant || q.type == "IMPORTANT"
                    ChapterReaderTab.SHORT_Q -> q.type == "SHORT"
                    ChapterReaderTab.LONG_Q -> q.type == "LONG"
                    ChapterReaderTab.MCQ -> q.type == "MCQ"
                    ChapterReaderTab.NOTES -> false
                }
            }

            if (filteredQuestions.isNotEmpty()) {
                item {
                    Text(
                        "Questions & Answers (${filteredQuestions.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(filteredQuestions, key = { it.id }) { question ->
                    val isQBookmarked = student.bookmarks.any { it.targetId == question.id }
                    ChapterQuestionCard(
                        question = question,
                        isBookmarked = isQBookmarked,
                        preferredLanguage = currentLanguage,
                        onExpand = { viewedAns ->
                            viewModel.recordQuestionOrAnswerViewed(
                                question, chapter.title, subject?.name ?: "Subject", viewedAns
                            )
                        },
                        onToggleBookmark = {
                            viewModel.toggleBookmark(
                                targetType = "QUESTION",
                                targetId = question.id,
                                title = question.questionText.take(65),
                                subtitle = "${question.type} • ${chapter.title}",
                                chapterId = chapter.id,
                                subjectId = question.subjectId,
                                subjectName = subject?.name ?: "Subject",
                                chapterTitle = chapter.title
                            )
                        }
                    )
                }
            }
        }

        // Bottom Prev/Next Chapter & Live Reading Progress Bar (Screen 4 Mockup)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { prevChapter?.let(onSelectChapter) },
                        enabled = prevChapter != null,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous chapter")
                        Text("Prev")
                    }
                    Text(
                        text = "${currentIndex + 1} / ${chaptersInSubject.size.coerceAtLeast(1)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { nextChapter?.let(onSelectChapter) },
                        enabled = nextChapter != null,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Next")
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next chapter")
                    }
                }
                LinearProgressIndicator(
                    progress = { progressPercent / 100f },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                )
                Text(
                    text = "Reading Progress: $progressPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun ChapterQuestionCard(
    question: QuestionEntity,
    isBookmarked: Boolean,
    preferredLanguage: AppLanguage,
    onExpand: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit
) {
    var expanded by remember(question.id) { mutableStateOf(false) }
    var translation by remember(question.id, preferredLanguage) {
        mutableStateOf(
            when (preferredLanguage) {
                AppLanguage.BENGALI -> if (!question.bnQuestion.isNullOrBlank()) "BN" else "ORIGINAL"
                AppLanguage.HINDI -> if (!question.hiQuestion.isNullOrBlank()) "HI" else "ORIGINAL"
                AppLanguage.ENGLISH -> "ORIGINAL"
            }
        )
    }
    val options = remember(question.optionsJson) {
        try {
            val arr = JSONArray(question.optionsJson)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, label = { Text(question.type, style = MaterialTheme.typography.labelSmall) })
                    if (question.isImportant) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Important", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark question",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            val qText = when (translation) {
                "BN" -> question.bnQuestion ?: question.questionText
                "HI" -> question.hiQuestion ?: question.questionText
                else -> question.questionText
            }
            Text(qText, style = MaterialTheme.typography.titleMedium)

            if (options.isNotEmpty()) {
                options.forEachIndexed { idx, opt ->
                    Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (!question.bnQuestion.isNullOrBlank() || !question.hiQuestion.isNullOrBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = translation == "ORIGINAL", onClick = { translation = "ORIGINAL" }, label = { Text("Original") })
                    if (!question.bnQuestion.isNullOrBlank()) {
                        FilterChip(selected = translation == "BN", onClick = { translation = "BN" }, label = { Text("বাংলা") })
                    }
                    if (!question.hiQuestion.isNullOrBlank()) {
                        FilterChip(selected = translation == "HI", onClick = { translation = "HI" }, label = { Text("हिन्दी") })
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    expanded = !expanded
                    onExpand(expanded)
                }
            ) {
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (expanded) "Hide Answer" else "View Answer & Explanation")
            }

            if (expanded) {
                val ansText = when (translation) {
                    "BN" -> question.bnAnswer ?: question.answerText
                    "HI" -> question.hiAnswer ?: question.answerText
                    else -> question.answerText
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Answer:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(ansText, style = MaterialTheme.typography.bodyMedium)
                        if (question.explanation.isNotBlank()) {
                            Text("Explanation: ${question.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
