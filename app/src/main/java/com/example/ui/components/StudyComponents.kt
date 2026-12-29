package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudyMaterialEntity
import com.example.data.model.AppLanguage
import com.example.util.LocalAppStrings
import com.example.util.PdfUtils
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun FirebaseAiNoticeBanner(
    noticeText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Sample AI Mode (Firebase Required)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = noticeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun PdfPagePreviewDialog(
    pdfPath: String,
    fileName: String,
    allowDownload: Boolean = true,
    initialPage: Int = 0,
    onPageChanged: ((Int) -> Unit)? = null,
    onDownloadStatus: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var currentPage by remember(pdfPath) { mutableIntStateOf(initialPage.coerceAtLeast(0)) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(true) }
    var isDownloading by remember { mutableStateOf(false) }
    var isDownloaded by remember(pdfPath) { mutableStateOf(false) }
    var exportStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pdfPath, currentPage) {
        loading = true
        bitmap = PdfUtils.renderPdfPage(pdfPath, currentPage, context)
        loading = false
        onPageChanged?.invoke(currentPage)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = fileName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    text = if (allowDownload) "Tap Download to save directly to Downloads/EduNova" else "View-only mode",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        loading -> CircularProgressIndicator()
                        bitmap != null -> Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = "PDF page ${currentPage + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        else -> Text("End of PDF preview or unreadable page.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentPage > 0) currentPage-- },
                        enabled = currentPage > 0
                    ) {
                        Text("Prev")
                    }
                    Text("Page ${currentPage + 1}", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(
                        onClick = { currentPage++ },
                        enabled = bitmap != null
                    ) {
                        Text("Next")
                    }
                }
                if (exportStatus != null) {
                    Text(
                        text = exportStatus.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (allowDownload) {
                    FilledTonalButton(
                        enabled = !isDownloading,
                        onClick = {
                            isDownloading = true
                            scope.launch {
                                val res = PdfUtils.savePdfToDownloads(
                                    context = context,
                                    sourcePath = pdfPath,
                                    fileName = fileName.ifBlank { "study_material.pdf" }
                                )
                                isDownloading = false
                                val msg = res.fold(
                                    onSuccess = { saved ->
                                        isDownloaded = true
                                        "Saved: ${saved.locationLabel}/${saved.displayName}"
                                    },
                                    onFailure = { err ->
                                        err.message ?: "Download failed."
                                    }
                                )
                                exportStatus = msg
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                onDownloadStatus?.invoke(msg)
                            }
                        },
                        modifier = Modifier.testTag("download_pdf_button")
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(if (isDownloaded) "Saved" else "Download")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

data class ParsedSection(val heading: String, val subheading: String, val body: String)
data class ParsedDefinition(val term: String, val definition: String)
data class ParsedTable(val headers: List<String>, val rows: List<List<String>>)

fun parseSections(json: String): List<ParsedSection> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { i ->
        val obj = arr.getJSONObject(i)
        ParsedSection(
            heading = obj.optString("heading"),
            subheading = obj.optString("subheading"),
            body = obj.optString("body")
        )
    }
} catch (_: Exception) {
    emptyList()
}

fun parseDefinitions(json: String): List<ParsedDefinition> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { i ->
        val obj = arr.getJSONObject(i)
        ParsedDefinition(obj.optString("term"), obj.optString("definition"))
    }
} catch (_: Exception) {
    emptyList()
}

fun parseTable(json: String): ParsedTable? = try {
    val obj = JSONObject(json)
    val hArr = obj.optJSONArray("headers") ?: JSONArray()
    val headers = (0 until hArr.length()).map { hArr.getString(it) }
    val rArr = obj.optJSONArray("rows") ?: JSONArray()
    val rows = (0 until rArr.length()).map { r ->
        val row = rArr.getJSONArray(r)
        (0 until row.length()).map { c -> row.getString(c) }
    }
    if (headers.isEmpty()) null else ParsedTable(headers, rows)
} catch (_: Exception) {
    null
}

fun parseStringList(json: String): List<String> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { arr.getString(it) }
} catch (_: Exception) {
    emptyList()
}

@Composable
fun StudyMaterialRichReader(
    material: StudyMaterialEntity,
    initialSectionIndex: Int = 0,
    onSectionVisited: (sectionIndex: Int, progressPercent: Int) -> Unit,
    onPreviewPdf: ((String, String) -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val sections = remember(material.sectionsJson) { parseSections(material.sectionsJson) }
    val definitions = remember(material.definitionsJson) { parseDefinitions(material.definitionsJson) }
    val table = remember(material.comparisonTableJson) { parseTable(material.comparisonTableJson) }
    val keyPoints = remember(material.keyPointsJson) { parseStringList(material.keyPointsJson) }

    var activeSectionIndex by remember(material.id) { mutableIntStateOf(initialSectionIndex.coerceIn(0, (sections.size - 1).coerceAtLeast(0))) }
    var translationMode by remember(material.id) { mutableStateOf("ORIGINAL") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                if (material.isAiGenerated) "AI Assisted • ${material.type}" else material.type,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                    if (material.sourcePdfPath != null && onPreviewPdf != null) {
                        FilledTonalButton(
                            onClick = { onPreviewPdf(material.sourcePdfPath, material.sourcePdfName ?: "Document.pdf") }
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View PDF")
                        }
                    }
                }

                Text(material.title, style = MaterialTheme.typography.headlineMedium)
                Text(material.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (material.sourcePdfPath != null && onPreviewPdf != null) {
                    val exactPdfName = material.sourcePdfName ?: "${material.title}.pdf"
                    Surface(
                        onClick = { onPreviewPdf(material.sourcePdfPath, exactPdfName) },
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF File",
                                tint = androidx.compose.ui.graphics.Color(0xFFD93025),
                                modifier = Modifier.size(20.dp)
                            )
                            Surface(
                                color = androidx.compose.ui.graphics.Color(0xFFFFEAE8),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "PDF File",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = androidx.compose.ui.graphics.Color(0xFFD93025),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = exactPdfName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Open",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (material.needsAdminReview) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                material.reviewNote.ifBlank { "OCR/source warning flagged for Admin review." },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Translation Selector (keeps original by default unless student picks available translation)
                if (!material.bnTranslation.isNullOrBlank() || !material.hiTranslation.isNullOrBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = translationMode == "ORIGINAL",
                            onClick = { translationMode = "ORIGINAL" },
                            label = { Text(strings.originalContent) }
                        )
                        if (!material.bnTranslation.isNullOrBlank()) {
                            FilterChip(
                                selected = translationMode == "BN",
                                onClick = { translationMode = "BN" },
                                label = { Text("${strings.viewTranslation}: বাংলা") }
                            )
                        }
                        if (!material.hiTranslation.isNullOrBlank()) {
                            FilterChip(
                                selected = translationMode == "HI",
                                onClick = { translationMode = "HI" },
                                label = { Text("${strings.viewTranslation}: हिन्दी") }
                            )
                        }
                    }
                }

                if (translationMode == "BN" && !material.bnTranslation.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = material.bnTranslation,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (translationMode == "HI" && !material.hiTranslation.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = material.hiTranslation,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Visual Concept Flow Diagram (Canvas) + Topic Navigation Pills
        if (sections.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Topic Navigation & Concept Map", style = MaterialTheme.typography.titleMedium)
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val accentColor = MaterialTheme.colorScheme.secondary
                    val outlineColor = MaterialTheme.colorScheme.outline
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        val count = sections.size.coerceAtLeast(1)
                        val stepX = if (count == 1) size.width / 2f else (size.width - 48f) / (count - 1)
                        val cy = size.height / 2f
                        if (count > 1) {
                            drawLine(
                                color = outlineColor,
                                start = Offset(24f, cy),
                                end = Offset(size.width - 24f, cy),
                                strokeWidth = 4f
                            )
                        }
                        for (i in 0 until count) {
                            val cx = if (count == 1) size.width / 2f else 24f + i * stepX
                            drawCircle(
                                color = if (i <= activeSectionIndex) primaryColor else outlineColor,
                                radius = if (i == activeSectionIndex) 13f else 9f,
                                center = Offset(cx, cy)
                            )
                            if (i == activeSectionIndex) {
                                drawCircle(
                                    color = accentColor,
                                    radius = 5f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sections.forEachIndexed { idx, sec ->
                            FilterChip(
                                selected = activeSectionIndex == idx,
                                onClick = {
                                    activeSectionIndex = idx
                                    val pct = (((idx + 1).toFloat() / sections.size.coerceAtLeast(1)) * 100).toInt()
                                    onSectionVisited(idx, pct)
                                },
                                label = { Text("Topic ${idx + 1}: ${sec.heading.take(20)}") },
                                modifier = Modifier.testTag("topic_chip_$idx")
                            )
                        }
                    }
                }
            }

            // Structured Study Sections with Royal Navy Topic Pill Header
            sections.forEachIndexed { idx, sec ->
                val isFocused = idx == activeSectionIndex
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFocused)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeSectionIndex = idx
                            val pct = (((idx + 1).toFloat() / sections.size.coerceAtLeast(1)) * 100).toInt()
                            onSectionVisited(idx, pct)
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = sec.heading,
                                style = MaterialTheme.typography.labelLarge,
                                color = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        if (sec.subheading.isNotBlank()) {
                            Text(sec.subheading, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(sec.body, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        // Highlighted Definitions / Golden Key Points (Screen 4 Mockup)
        if (definitions.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFFFF6D6)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFFD99800))
                        Text(
                            "Key Points & Definitions",
                            style = MaterialTheme.typography.titleMedium,
                            color = androidx.compose.ui.graphics.Color(0xFF3E2900)
                        )
                    }
                    definitions.forEach { def ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(def.term, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(2.dp))
                                Text(def.definition, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Comparison Table
        if (table != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comparison Matrix", style = MaterialTheme.typography.titleMedium)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(10.dp)
                        ) {
                            table.headers.forEach { header ->
                                Text(
                                    text = header,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.width(120.dp).padding(end = 8.dp)
                                )
                            }
                        }
                        table.rows.forEachIndexed { idx, row ->
                            Row(
                                modifier = Modifier
                                    .background(
                                        if (idx % 2 == 0) MaterialTheme.colorScheme.surface
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .padding(10.dp)
                            ) {
                                row.forEach { cell ->
                                    Text(
                                        text = cell,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.width(120.dp).padding(end = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Key-Point Highlights with Checkmarks & Revision Summary
        if (keyPoints.isNotEmpty() || material.revisionSummary.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text("Key Highlights & Revision Summary", style = MaterialTheme.typography.titleMedium)
                    }
                    keyPoints.forEach { pt ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp).padding(top = 2.dp)
                            )
                            Text(pt, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (material.revisionSummary.isNotBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Exam Revision Takeaway: ${material.revisionSummary}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
