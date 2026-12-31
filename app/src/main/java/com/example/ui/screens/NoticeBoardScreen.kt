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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.CollegeNoticeEntity
import com.example.ui.AcademicCatalogState
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.PdfPagePreviewDialog
import com.example.util.PdfExportUtils
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private enum class NoticeCategoryFilter(val key: String, val label: String) {
    ALL("ALL", "All"),
    EXAM_ROUTINE("EXAM_ROUTINE", "Exam Routine"),
    HOLIDAY("HOLIDAY", "Holiday"),
    ANNOUNCEMENT("ANNOUNCEMENT", "Announcements"),
    PDF_NOTICE("PDF_NOTICE", "PDF Notice")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeBoardScreen(
    catalog: AcademicCatalogState,
    branding: BrandingSettingsEntity,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedFilter by remember { mutableStateOf(NoticeCategoryFilter.ALL) }
    var expandedNoticeId by remember { mutableStateOf<String?>(null) }
    var previewPdfPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    BackHandler { onBack() }

    val visibleNotices = remember(catalog.collegeNotices, selectedFilter) {
        catalog.collegeNotices
            .filter { notice ->
                selectedFilter == NoticeCategoryFilter.ALL || notice.category == selectedFilter.key
            }
            .sortedWith(
                compareByDescending<CollegeNoticeEntity> { it.id == com.example.data.local.CuExamRoutine2026SeedData.NOTICE_ID }
                    .thenByDescending { it.isPinned }
                    .thenByDescending { it.publishedAt }
            )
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
                navigationIconContentColor = Color.White
            ),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("notice_board_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            title = {
                Column {
                    Text("College Notice Board", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Exam Routine, Holiday, Announcements & PDF Notice",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF7C331)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoticeCategoryFilter.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedFilter == cat,
                            onClick = { selectedFilter = cat },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("notice_filter_${cat.key.lowercase()}")
                        )
                    }
                }
            }

            if (selectedFilter == NoticeCategoryFilter.ALL || selectedFilter == NoticeCategoryFilter.EXAM_ROUTINE) {
                item(key = "cu_exam_routine_2026_bn_card") {
                    com.example.ui.components.CuExamRoutineBengaliCard(
                        onViewPdf = {
                            previewPdfPair = com.example.data.local.CuExamRoutine2026SeedData.ASSET_PDF_PATH to
                                com.example.data.local.CuExamRoutine2026SeedData.PDF_FILE_NAME
                        },
                        onDownloadPdf = {
                            scope.launch {
                                val saved = com.example.util.PdfUtils.savePdfToDownloads(
                                    context = context,
                                    sourcePath = com.example.data.local.CuExamRoutine2026SeedData.ASSET_PDF_PATH,
                                    fileName = com.example.data.local.CuExamRoutine2026SeedData.PDF_FILE_NAME
                                )
                                val msg = saved.fold(
                                    onSuccess = { "সেভ হয়েছে: ${it.locationLabel}/${it.displayName}" },
                                    onFailure = { it.message ?: "ডাউনলোড ব্যর্থ হয়েছে।" }
                                )
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            if (visibleNotices.isEmpty()) {
                item {
                    EmptyIllustrationCard("No college notices published in this category yet.")
                }
            } else {
                items(visibleNotices, key = { it.id }) { notice ->
                    val isExpanded = expandedNoticeId == notice.id
                    NoticeBoardCard(
                        notice = notice,
                        branding = branding,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedNoticeId = if (isExpanded) null else notice.id
                        },
                        onViewPdf = {
                            val pdfPath = notice.pdfPath
                            if (!pdfPath.isNullOrBlank() && (pdfPath.startsWith("asset://") || File(pdfPath).exists())) {
                                previewPdfPair = pdfPath to (notice.pdfFileName ?: "${notice.title}.pdf")
                            } else {
                                scope.launch {
                                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(notice.publishedAt))
                                    val res = PdfExportUtils.generateFormattedDocumentPdfFile(
                                        context = context,
                                        fileNamePrefix = "notice_${notice.id}",
                                        heading = notice.title,
                                        subtitle = "Published by ${notice.publishedBy} • $dateStr",
                                        body = "${notice.summary}\n\n${notice.body}"
                                    )
                                    res.getOrNull()?.let { f ->
                                        previewPdfPair = f.absolutePath to "${notice.title}.pdf"
                                    }
                                }
                            }
                        },
                        onSavePdf = {
                            scope.launch {
                                val pdfPath = notice.pdfPath
                                if (!pdfPath.isNullOrBlank() && pdfPath.startsWith("asset://")) {
                                    val saved = com.example.util.PdfUtils.savePdfToDownloads(
                                        context = context,
                                        sourcePath = pdfPath,
                                        fileName = notice.pdfFileName ?: "CU_Sem1_Exam_Routine_2026_CCF.pdf"
                                    )
                                    val msg = saved.fold(
                                        onSuccess = { "সেভ হয়েছে: ${it.locationLabel}/${it.displayName}" },
                                        onFailure = { it.message ?: "Failed saving PDF." }
                                    )
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    return@launch
                                }
                                val existing = pdfPath?.let(::File)?.takeIf { it.exists() }
                                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(notice.publishedAt))
                                val file = existing ?: PdfExportUtils.generateFormattedDocumentPdfFile(
                                    context = context,
                                    fileNamePrefix = "notice_${notice.id}",
                                    heading = notice.title,
                                    subtitle = "Published by ${notice.publishedBy} • $dateStr",
                                    body = "${notice.summary}\n\n${notice.body}"
                                ).getOrNull()
                                if (file != null) {
                                    val saved = com.example.util.PdfUtils.savePdfToDownloads(
                                        context = context,
                                        sourcePath = file.absolutePath,
                                        fileName = notice.pdfFileName ?: "College_Notice_${notice.id}.pdf"
                                    )
                                    val msg = saved.fold(
                                        onSuccess = { "Saved: ${it.locationLabel}/${it.displayName}" },
                                        onFailure = { it.message ?: "Failed saving PDF." }
                                    )
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    previewPdfPair?.let { (path, name) ->
        PdfPagePreviewDialog(pdfPath = path, fileName = name, onDismiss = { previewPdfPair = null })
    }
}

@Composable
private fun NoticeBoardCard(
    notice: CollegeNoticeEntity,
    branding: BrandingSettingsEntity,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onViewPdf: () -> Unit,
    onSavePdf: () -> Unit
) {
    val dateLabel = remember(notice.publishedAt) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(notice.publishedAt))
    }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val isFeaturedCuRoutine = notice.id == com.example.data.local.CuExamRoutine2026SeedData.NOTICE_ID
    val (categoryColor, categoryBg) = when (notice.category) {
        "EXAM_ROUTINE" -> if (isDarkTheme) {
            Color(0xFF93C5FD) to Color(0xFF1E3A8A).copy(alpha = 0.55f)
        } else {
            Color(0xFF0A2E73) to Color(0xFF0A2E73).copy(alpha = 0.12f)
        }
        "HOLIDAY" -> if (isDarkTheme) {
            Color(0xFF6EE7B7) to Color(0xFF065F46).copy(alpha = 0.45f)
        } else {
            Color(0xFF0E7C5B) to Color(0xFF0E7C5B).copy(alpha = 0.12f)
        }
        "PDF_NOTICE" -> if (isDarkTheme) {
            Color(0xFFFCA5A5) to Color(0xFF7F1D1D).copy(alpha = 0.45f)
        } else {
            Color(0xFFD93025) to Color(0xFFD93025).copy(alpha = 0.12f)
        }
        else -> if (isDarkTheme) {
            Color(0xFFFCD34D) to Color(0xFF78350F).copy(alpha = 0.45f)
        } else {
            Color(0xFFB56E00) to Color(0xFFB56E00).copy(alpha = 0.12f)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        border = if (isFeaturedCuRoutine) {
            BorderStroke(1.5.dp, Color(0xFFF7C331).copy(alpha = 0.85f))
        } else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (notice.isPinned) 2.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .testTag("notice_card_${notice.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                CollegeCrestLogo(
                    logoPath = branding.activeLogoPath,
                    size = 46.dp,
                    showGoldRing = true
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = categoryBg,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = notice.category.replace('_', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = categoryColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (isFeaturedCuRoutine) {
                                Surface(
                                    color = Color(0xFFF7C331),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "NEW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF071D4E),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (notice.isPinned) {
                                Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = Color(0xFFF7C331), modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(notice.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(notice.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = if (isExpanded) "সংক্ষিপ্ত করুন" else "পুরো নোটিশ পড়ুন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF7C331) else MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = if (isDarkTheme) Color(0xFFF7C331) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider()
                    Text(notice.body, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Issued by: ${notice.publishedBy}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onViewPdf, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View PDF Notice")
                        }
                        Button(onClick = onSavePdf, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save PDF")
                        }
                    }
                }
            }
        }
    }
}
