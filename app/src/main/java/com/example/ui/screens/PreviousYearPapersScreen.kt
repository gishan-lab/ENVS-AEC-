package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioLearningPlayerBar
import com.example.audio.AudioSegment
import com.example.audio.rememberAudioLearningManager
import com.example.data.local.PreviousYearPaperEntity
import com.example.data.model.AppLanguage
import com.example.ui.AcademicCatalogState
import com.example.ui.ScholarViewModel
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.StudentPrivateState
import com.example.ui.components.PdfPagePreviewDialog
import com.example.ui.components.parseStringList
import com.example.util.PdfExportUtils
import kotlinx.coroutines.launch
import java.io.File

private enum class PyqViewerTab(val label: String) {
    QUESTION_PAPER("Question Paper"),
    ANSWERS("Answers & Solutions"),
    IMPORTANT_QS("Important Qs")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviousYearPapersScreen(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    currentLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    onBack: () -> Unit
) {
    var selectedLangFilter by remember { mutableStateOf("ALL") }
    var selectedSubjectId by remember { mutableStateOf("ALL") }
    var selectedPaper by remember { mutableStateOf<PreviousYearPaperEntity?>(null) }

    BackHandler {
        if (selectedPaper != null) {
            selectedPaper = null
        } else {
            onBack()
        }
    }

    if (selectedPaper != null) {
        val paper = selectedPaper!!
        val subjectName = catalog.subjects.find { it.id == paper.subjectId }?.name ?: "Academic Subject"
        PyqPaperDetailView(
            paper = paper,
            subjectName = subjectName,
            fallbackLanguage = currentLanguage,
            viewModel = viewModel,
            onBack = { selectedPaper = null }
        )
        return
    }

    val filteredPapers = remember(catalog.previousYearPapers, selectedLangFilter, selectedSubjectId) {
        catalog.previousYearPapers.filter { paper ->
            val matchLang = selectedLangFilter == "ALL" || paper.language.equals(selectedLangFilter, ignoreCase = true)
            val matchSub = selectedSubjectId == "ALL" || paper.subjectId == selectedSubjectId
            matchLang && matchSub
        }
    }
    val papersByYear = remember(filteredPapers) {
        filteredPapers.groupBy { it.year }.toSortedMap(compareByDescending { it })
    }
    val expandedYears = remember(papersByYear.keys) {
        mutableStateMapOf<Int, Boolean>().apply {
            papersByYear.keys.firstOrNull()?.let { this[it] = true }
        }
    }
    val totalXp = student.achievements.sumOf { it.xpPoints }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF071D4E),
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            ),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("pyq_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = null,
                        size = 32.dp,
                        showGoldRing = true
                    )
                    Column {
                        Text("Previous Year Papers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Question Papers, Answers & Important Qs",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF7C331)
                        )
                    }
                }
            },
            actions = {
                Surface(
                    color = Color(0xFF143B8F),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFF7C331), modifier = Modifier.size(16.dp))
                        Text("$totalXp XP", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language filter chips (All, English, বাংলা, हिन्दी)
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedLangFilter == "ALL",
                        onClick = { selectedLangFilter = "ALL" },
                        label = { Text("All") }
                    )
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedLangFilter == lang.code,
                            onClick = { selectedLangFilter = lang.code },
                            label = { Text(lang.nativeLabel) }
                        )
                    }
                }
            }

            // Subject filter row
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSubjectId == "ALL",
                        onClick = { selectedSubjectId = "ALL" },
                        label = { Text("All Subjects") }
                    )
                    catalog.subjects.forEach { sub ->
                        FilterChip(
                            selected = selectedSubjectId == sub.id,
                            onClick = { selectedSubjectId = sub.id },
                            label = { Text(sub.code) }
                        )
                    }
                }
            }

            if (papersByYear.isEmpty()) {
                item {
                    EmptyIllustrationCard("No Previous Year Question Papers match the selected filters.")
                }
            } else {
                papersByYear.forEach { (year, papersInYear) ->
                    item(key = "year_header_$year") {
                        val isOpen = expandedYears[year] ?: false
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = year.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedYears[year] = !isOpen }
                                    .testTag("pyq_year_folder_$year")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = Color(0xFFDCEBFF),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0A2E73)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "$year University Exam Archive",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${papersInYear.size} question paper(s) with solutions",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isOpen) "Collapse" else "Expand"
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isOpen) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    papersInYear.forEach { paper ->
                                        val subName = catalog.subjects.find { it.id == paper.subjectId }?.code ?: "PYQ"
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedPaper = paper }
                                                .testTag("pyq_item_${paper.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    color = Color(0xFFFFECEA),
                                                    shape = MaterialTheme.shapes.small,
                                                    modifier = Modifier.size(40.dp)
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
                                                        text = paper.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "$subName • ${paper.totalMarks} Marks • ${paper.durationLabel} • ${AppLanguage.fromCode(paper.language).nativeLabel}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Default.ChevronRight,
                                                    contentDescription = "Open paper"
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PyqPaperDetailView(
    paper: PreviousYearPaperEntity,
    subjectName: String,
    fallbackLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioManager = rememberAudioLearningManager()

    var activeTab by remember(paper.id) { mutableStateOf(PyqViewerTab.QUESTION_PAPER) }
    var previewPdfPair by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val src = pendingSaveFile
        if (uri != null && src != null) {
            scope.launch {
                val res = PdfExportUtils.copyFileToUri(context, src, uri)
                Toast.makeText(
                    context,
                    if (res.isSuccess) "Question paper PDF saved." else "Failed saving PDF.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val importantList = remember(paper.importantQuestionsJson) {
        parseStringList(paper.importantQuestionsJson)
    }

    val audioSegments = remember(paper, activeTab) {
        when (activeTab) {
            PyqViewerTab.QUESTION_PAPER -> listOf(
                AudioSegment(paper.title, "${paper.title}. $subjectName. ${paper.questionPaperText}")
            )
            PyqViewerTab.ANSWERS -> listOf(
                AudioSegment("Model Answers & Solutions", paper.answerKeyText)
            )
            PyqViewerTab.IMPORTANT_QS -> if (importantList.isEmpty()) {
                listOf(AudioSegment("Important Questions", paper.questionPaperText))
            } else {
                importantList.mapIndexed { idx, q -> AudioSegment("Important Question ${idx + 1}", q) }
            }
        }
    }

    val paperLanguage = remember(paper.language, fallbackLanguage) {
        AppLanguage.fromCode(paper.language)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF071D4E),
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White,
                actionIconContentColor = Color.White
            ),
            navigationIcon = {
                IconButton(onClick = {
                    audioManager.stop()
                    onBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            title = {
                Column {
                    Text(paper.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "$subjectName • ${paper.year} • ${paper.totalMarks} Marks",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF7C331)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Audio Learning TTS Player Bar
            item {
                AudioLearningPlayerBar(
                    title = "Listen to ${activeTab.label}",
                    segments = audioSegments,
                    language = paperLanguage,
                    manager = audioManager,
                    onPlaybackStarted = { viewModel.recordAudioSessionStarted() }
                )
            }

            // 3 Paper Tabs (Question Paper, Answers & Solutions, Important Qs)
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PyqViewerTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = {
                                audioManager.stop()
                                activeTab = tab
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("pyq_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            // PDF Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (!paper.pdfPath.isNullOrBlank() && File(paper.pdfPath).exists()) {
                                previewPdfPair = paper.pdfPath to (paper.pdfFileName ?: "${paper.title}.pdf")
                            } else {
                                scope.launch {
                                    val fullText = buildString {
                                        appendLine("QUESTION PAPER (${paper.durationLabel} • ${paper.totalMarks} Marks)")
                                        appendLine()
                                        appendLine(paper.questionPaperText)
                                        appendLine()
                                        appendLine("ANSWERS & SOLUTIONS")
                                        appendLine(paper.answerKeyText)
                                        if (importantList.isNotEmpty()) {
                                            appendLine()
                                            appendLine("IMPORTANT EXAM QUESTIONS")
                                            importantList.forEachIndexed { idx, q -> appendLine("${idx + 1}. $q") }
                                        }
                                    }
                                    val res = PdfExportUtils.generateFormattedDocumentPdfFile(
                                        context = context,
                                        fileNamePrefix = "pyq_${paper.id}",
                                        heading = paper.title,
                                        subtitle = "$subjectName • Year ${paper.year} • ${paper.totalMarks} Marks",
                                        body = fullText
                                    )
                                    res.getOrNull()?.let { f ->
                                        previewPdfPair = f.absolutePath to "${paper.title}.pdf"
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("pyq_view_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("View PDF")
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                val existing = paper.pdfPath?.let(::File)?.takeIf { it.exists() }
                                val file = existing ?: PdfExportUtils.generateFormattedDocumentPdfFile(
                                    context = context,
                                    fileNamePrefix = "pyq_${paper.id}",
                                    heading = paper.title,
                                    subtitle = "$subjectName • Year ${paper.year} • ${paper.totalMarks} Marks",
                                    body = "${paper.questionPaperText}\n\nANSWERS & SOLUTIONS\n${paper.answerKeyText}"
                                ).getOrNull()
                                if (file != null) {
                                    pendingSaveFile = file
                                    savePdfLauncher.launch("ENVS_AEC_${paper.year}_Paper.pdf")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("pyq_save_pdf_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save PDF")
                    }
                }
            }

            // Tab Content Card
            when (activeTab) {
                PyqViewerTab.QUESTION_PAPER -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Exam Question Paper", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                HorizontalDivider()
                                Text(paper.questionPaperText, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                PyqViewerTab.ANSWERS -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF0E7C5B))
                                    Text("Model Answers & Solutions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0E7C5B))
                                }
                                HorizontalDivider()
                                Text(paper.answerKeyText, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                PyqViewerTab.IMPORTANT_QS -> {
                    if (importantList.isEmpty()) {
                        item { EmptyIllustrationCard("No separate important questions listed for this paper yet.") }
                    } else {
                        items(importantList.indices.toList()) { idx ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFD99800))
                                    Column {
                                        Text("Important Exam Question ${idx + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF5D4000))
                                        Spacer(Modifier.height(4.dp))
                                        Text(importantList[idx], style = MaterialTheme.typography.bodyLarge, color = Color(0xFF2B2100))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewPdfPair?.let { (path, name) ->
        PdfPagePreviewDialog(pdfPath = path, fileName = name, onDismiss = { previewPdfPair = null })
    }
}
