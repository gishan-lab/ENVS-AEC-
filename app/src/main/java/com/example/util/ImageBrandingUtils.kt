package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.example.security.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ValidatedBrandImage(
    val localPath: String,
    val displayName: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

object ImageBrandingUtils {
    private const val MAX_IMAGE_BYTES = 10L * 1024L * 1024L // 10 MB limit

    suspend fun importAndValidateImage(
        context: Context,
        uri: Uri,
        prefix: String
    ): Result<ValidatedBrandImage> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            var displayName = "${prefix}.png"
            var reportedSize = -1L
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                    if (sizeIdx >= 0) reportedSize = cursor.getLong(sizeIdx)
                }
            }

            if (reportedSize > MAX_IMAGE_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException("Image exceeds 10 MB size limit.")
                )
            }

            val safeDir = File(context.filesDir, "branding").apply { mkdirs() }
            val safeName = "${prefix}_${UUID.randomUUID().toString().take(8)}_${SecurityUtils.sanitizeFileName(displayName)}"
            val targetFile = File(safeDir, safeName)
            val canonicalBase = safeDir.canonicalPath + File.separator
            if (!targetFile.canonicalPath.startsWith(canonicalBase)) {
                return@withContext Result.failure(SecurityException("Invalid branding file path."))
            }

            var totalBytes = 0L
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_IMAGE_BYTES) {
                            targetFile.delete()
                            return@withContext Result.failure(
                                IllegalArgumentException("Image exceeds 10 MB size limit.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image."))

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(targetFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                targetFile.delete()
                return@withContext Result.failure(
                    IllegalArgumentException("Selected file is not a valid PNG, JPEG, or WebP image.")
                )
            }

            Result.success(
                ValidatedBrandImage(
                    localPath = targetFile.absolutePath,
                    displayName = displayName,
                    width = bounds.outWidth,
                    height = bounds.outHeight,
                    sizeBytes = totalBytes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
