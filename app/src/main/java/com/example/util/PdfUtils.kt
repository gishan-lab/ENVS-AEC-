package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.security.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ValidatedPdfResult(
    val localPath: String,
    val displayName: String,
    val sizeBytes: Long,
    val pageCount: Int,
    val extractedSnippet: String,
    val hasUnreadableWarning: Boolean,
    val warningReason: String
)

data class SavedPdfResult(
    val uri: Uri,
    val displayName: String,
    val locationLabel: String
)

data class BatchPdfDownloadResult(
    val successCount: Int,
    val failedCount: Int,
    val locationLabel: String
)

object PdfUtils {
    private const val MAX_PDF_BYTES = 20L * 1024L * 1024L // 20 MB limit

    suspend fun importAndValidatePdf(
        context: Context,
        uri: Uri
    ): Result<ValidatedPdfResult> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            var displayName = "document.pdf"
            var reportedSize = -1L
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                    if (sizeIdx >= 0) reportedSize = cursor.getLong(sizeIdx)
                }
            }

            if (reportedSize > MAX_PDF_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException("PDF file exceeds the 20 MB security limit.")
                )
            }

            val safeDir = File(context.filesDir, "pdfs").apply { mkdirs() }
            val safeName = "${UUID.randomUUID()}_${SecurityUtils.sanitizeFileName(displayName)}"
            val targetFile = File(safeDir, safeName)
            val canonicalBase = safeDir.canonicalPath + File.separator
            if (!targetFile.canonicalPath.startsWith(canonicalBase)) {
                return@withContext Result.failure(SecurityException("Invalid target file path."))
            }

            var totalBytes = 0L
            val header = ByteArray(5)
            var headerRead = 0
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        if (headerRead < 5) {
                            val toCopy = minOf(read, 5 - headerRead)
                            System.arraycopy(buffer, 0, header, headerRead, toCopy)
                            headerRead += toCopy
                        }
                        totalBytes += read
                        if (totalBytes > MAX_PDF_BYTES) {
                            targetFile.delete()
                            return@withContext Result.failure(
                                IllegalArgumentException("PDF file exceeds the 20 MB limit.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file."))

            val headerStr = String(header, 0, headerRead, Charsets.US_ASCII)
            if (!headerStr.startsWith("%PDF-")) {
                targetFile.delete()
                return@withContext Result.failure(
                    IllegalArgumentException("Invalid file format: selected file is not a valid PDF (%PDF- header missing).")
                )
            }

            var pageCount = 0
            ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    pageCount = renderer.pageCount
                }
            }

            if (pageCount <= 0) {
                targetFile.delete()
                return@withContext Result.failure(
                    IllegalArgumentException("The PDF contains 0 readable pages.")
                )
            }

            val rawText = extractAsciiTextFromPdf(targetFile)
            val hasWarning = rawText.length < 40 || pageCount > 30
            val warningReason = when {
                rawText.length < 40 ->
                    "Low extractable text detected (likely scanned image PDF). Flagged for Admin OCR verification."
                pageCount > 30 ->
                    "Large document ($pageCount pages). Verify all pages and diagrams before publishing."
                else -> ""
            }

            Result.success(
                ValidatedPdfResult(
                    localPath = targetFile.absolutePath,
                    displayName = displayName,
                    sizeBytes = totalBytes,
                    pageCount = pageCount,
                    extractedSnippet = rawText.take(1500),
                    hasUnreadableWarning = hasWarning,
                    warningReason = warningReason
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun renderPdfPage(
        localPath: String,
        pageIndex: Int,
        context: Context? = null
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val file = if (localPath.startsWith("asset://") && context != null) {
                val assetName = localPath.removePrefix("asset://").substringAfterLast('/')
                val cacheDir = File(context.cacheDir, "asset_pdfs").apply { mkdirs() }
                val cachedFile = File(cacheDir, assetName)
                if (!cachedFile.exists() || cachedFile.length() == 0L) {
                    context.assets.open(localPath.removePrefix("asset://")).use { input ->
                        FileOutputStream(cachedFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                cachedFile
            } else {
                File(localPath)
            }
            if (!file.exists()) return@withContext null
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withContext null
                    renderer.openPage(pageIndex).use { page ->
                        val width = (page.width * 1.5f).toInt().coerceIn(480, 1400)
                        val height = (page.height * 1.5f).toInt().coerceIn(640, 1900)
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bitmap)
                        canvas.drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun exportPdfToUri(
        context: Context,
        sourcePath: String,
        destinationUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val inputStream = if (sourcePath.startsWith("asset://")) {
                context.assets.open(sourcePath.removePrefix("asset://"))
            } else {
                val file = File(sourcePath)
                if (!file.exists()) {
                    return@withContext Result.failure(IllegalStateException("Source PDF file not found."))
                }
                file.inputStream()
            }
            inputStream.use { input ->
                context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                    input.copyTo(output)
                } ?: return@withContext Result.failure(IllegalStateException("Unable to open destination file."))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun sanitizePdfFileName(rawName: String): String {
        val base = SecurityUtils.sanitizeFileName(rawName.trim().ifBlank { "EduNova_Document.pdf" })
        val withoutDuplicateExt = if (base.lowercase().endsWith(".pdf")) base else "$base.pdf"
        return withoutDuplicateExt.replace(Regex("\\.pdf\\.pdf$", RegexOption.IGNORE_CASE), ".pdf")
    }

    fun listBundledAssetPdfs(context: Context): List<String> {
        return try {
            context.assets.list("")
                ?.filter { it.lowercase().endsWith(".pdf") }
                ?.sorted()
                ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun savePdfToDownloads(
        context: Context,
        sourcePath: String,
        fileName: String
    ): Result<SavedPdfResult> = withContext(Dispatchers.IO) {
        val safeName = sanitizePdfFileName(fileName)
        try {
            val openSource = {
                if (sourcePath.startsWith("asset://")) {
                    context.assets.open(sourcePath.removePrefix("asset://"))
                } else {
                    val file = File(sourcePath)
                    if (!file.exists()) {
                        throw IllegalStateException("Source PDF file not found.")
                    }
                    file.inputStream()
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/EduNova")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(IllegalStateException("Unable to create file in Downloads."))

                try {
                    openSource().use { input ->
                        resolver.openOutputStream(itemUri)?.use { output ->
                            input.copyTo(output)
                        } ?: throw IllegalStateException("Unable to open Downloads output stream.")
                    }
                    val finishValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    resolver.update(itemUri, finishValues, null, null)
                } catch (copyErr: Exception) {
                    runCatching { resolver.delete(itemUri, null, null) }
                    return@withContext Result.failure(copyErr)
                }

                Result.success(
                    SavedPdfResult(
                        uri = itemUri,
                        displayName = safeName,
                        locationLabel = "Downloads/EduNova"
                    )
                )
            } else {
                val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: File(context.filesDir, "downloads")
                val targetDir = File(baseDir, "EduNova").apply { mkdirs() }
                var destFile = File(targetDir, safeName)
                if (destFile.exists()) {
                    val stem = safeName.removeSuffix(".pdf")
                    var suffix = 1
                    while (destFile.exists() && suffix < 1000) {
                        destFile = File(targetDir, "${stem}_$suffix.pdf")
                        suffix++
                    }
                }
                openSource().use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Result.success(
                    SavedPdfResult(
                        uri = Uri.fromFile(destFile),
                        displayName = destFile.name,
                        locationLabel = "App Downloads/EduNova"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePdfBatchToDownloads(
        context: Context,
        items: List<Pair<String, String>>
    ): BatchPdfDownloadResult = withContext(Dispatchers.IO) {
        var successCount = 0
        var failedCount = 0
        var locationLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "Downloads/EduNova"
        } else {
            "App Downloads/EduNova"
        }
        for ((sourcePath, fileName) in items) {
            val res = savePdfToDownloads(context, sourcePath, fileName)
            res.fold(
                onSuccess = { saved ->
                    successCount++
                    locationLabel = saved.locationLabel
                },
                onFailure = {
                    failedCount++
                }
            )
        }
        BatchPdfDownloadResult(
            successCount = successCount,
            failedCount = failedCount,
            locationLabel = locationLabel
        )
    }

    private fun extractAsciiTextFromPdf(file: File): String {
        return try {
            val bytes = file.readBytes().take(180_000).toByteArray()
            val raw = String(bytes, Charsets.ISO_8859_1)
            val matches = Regex("\\(([^()]{3,120})\\)").findAll(raw)
                .map { it.groupValues[1].replace(Regex("[^\\x20-\\x7E]"), " ").trim() }
                .filter { it.any(Char::isLetter) }
                .take(80)
                .joinToString(" ")
            matches
        } catch (_: Exception) {
            ""
        }
    }
}
