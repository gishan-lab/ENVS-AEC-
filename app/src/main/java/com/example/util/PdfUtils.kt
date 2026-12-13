package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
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
