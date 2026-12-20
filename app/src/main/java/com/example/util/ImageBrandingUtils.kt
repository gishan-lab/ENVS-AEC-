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

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF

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

    suspend fun decodePreviewBitmap(
        context: Context,
        uri: Uri,
        maxEdge: Int = 1080
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image."))

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return@withContext Result.failure(IllegalArgumentException("Selected file is not a valid image."))
            }

            var sampleSize = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > maxEdge) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = resolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, opts)
            } ?: return@withContext Result.failure(IllegalStateException("Could not decode image preview."))

            Result.success(decoded)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cropAndSaveAvatar(
        context: Context,
        uri: Uri,
        zoom: Float,
        offsetXFraction: Float,
        offsetYFraction: Float,
        userId: String
    ): Result<ValidatedBrandImage> = withContext(Dispatchers.IO) {
        try {
            val decoded = decodePreviewBitmap(context, uri, maxEdge = 1440).getOrElse {
                return@withContext Result.failure(it)
            }
            val outputSize = 512
            val outBitmap = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outBitmap)

            val srcW = decoded.width.toFloat()
            val srcH = decoded.height.toFloat()
            val baseScale = maxOf(outputSize / srcW, outputSize / srcH)
            val effectiveScale = baseScale * zoom.coerceIn(1f, 4f)

            val drawnW = srcW * effectiveScale
            val drawnH = srcH * effectiveScale
            val maxShiftX = ((drawnW - outputSize) / 2f).coerceAtLeast(0f)
            val maxShiftY = ((drawnH - outputSize) / 2f).coerceAtLeast(0f)

            val centerX = outputSize / 2f + (offsetXFraction.coerceIn(-1f, 1f) * maxShiftX)
            val centerY = outputSize / 2f + (offsetYFraction.coerceIn(-1f, 1f) * maxShiftY)

            val destRect = RectF(
                centerX - drawnW / 2f,
                centerY - drawnH / 2f,
                centerX + drawnW / 2f,
                centerY + drawnH / 2f
            )
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(decoded, Rect(0, 0, decoded.width, decoded.height), destRect, paint)
            if (!decoded.isRecycled) decoded.recycle()

            val safeDir = File(context.filesDir, "avatars").apply { mkdirs() }
            val safeName = "avatar_${SecurityUtils.sanitizeFileName(userId.take(10))}_${UUID.randomUUID().toString().take(8)}.jpg"
            val targetFile = File(safeDir, safeName)
            val canonicalBase = safeDir.canonicalPath + File.separator
            if (!targetFile.canonicalPath.startsWith(canonicalBase)) {
                outBitmap.recycle()
                return@withContext Result.failure(SecurityException("Invalid avatar file path."))
            }

            FileOutputStream(targetFile).use { out ->
                outBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            outBitmap.recycle()

            Result.success(
                ValidatedBrandImage(
                    localPath = targetFile.absolutePath,
                    displayName = safeName,
                    width = outputSize,
                    height = outputSize,
                    sizeBytes = targetFile.length()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
