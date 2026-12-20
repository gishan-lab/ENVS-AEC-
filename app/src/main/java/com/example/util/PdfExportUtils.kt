package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.StaticLayout
import android.text.TextPaint
import com.example.R
import com.example.data.local.CertificateSettingsEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.StudentCertificateEntity
import com.example.domain.CertificateEngine
import com.example.security.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfExportUtils {

    suspend fun generateCertificatePdfFile(
        context: Context,
        cert: StudentCertificateEntity,
        settings: CertificateSettingsEntity = CertificateSettingsEntity()
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val outDir = File(context.filesDir, "exports").apply { mkdirs() }
            val outFile = File(outDir, "cert_${SecurityUtils.sanitizeFileName(cert.id)}.pdf")
            val doc = PdfDocument()
            // Landscape academic certificate (842 x 595 points)
            val width = 842
            val height = 595
            val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
            val page = doc.startPage(pageInfo)
            drawCertificatePage(context, page.canvas, width, height, cert, settings)
            doc.finishPage(page)

            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun writeCertificateToUri(
        context: Context,
        uri: Uri,
        cert: StudentCertificateEntity,
        settings: CertificateSettingsEntity = CertificateSettingsEntity()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create()
            val page = doc.startPage(pageInfo)
            drawCertificatePage(context, page.canvas, 842, 595, cert, settings)
            doc.finishPage(page)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                doc.writeTo(out)
            } ?: run {
                doc.close()
                return@withContext Result.failure(IllegalStateException("Unable to open destination file."))
            }
            doc.close()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun writeAdminCertificateReportToUri(
        context: Context,
        uri: Uri,
        certificates: List<StudentCertificateEntity>,
        attempts: List<MockTestAttemptEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val body = buildString {
                appendLine("OFFICIAL EXAMINATION RESULTS & CERTIFICATE REGISTRY REPORT")
                appendLine("Generated: ${CertificateEngine.formatCertificateDate(System.currentTimeMillis())}")
                appendLine("Total Verified Submissions: ${attempts.count { it.isVerified }}")
                appendLine("Issued Certificates: ${certificates.size} (Valid: ${certificates.count { it.status == "VALID" }}, Revoked: ${certificates.count { it.status == "REVOKED" }})")
                appendLine()
                appendLine("ISSUED CERTIFICATES & AUTOMATIC RANKINGS")
                appendLine("------------------------------------------------------------")
                if (certificates.isEmpty()) {
                    appendLine("No certificates issued yet.")
                } else {
                    certificates
                        .sortedWith(compareBy<StudentCertificateEntity> { it.examTitle.ifBlank { it.title } }.thenBy { it.rank })
                        .forEach { cert ->
                            val examName = cert.examTitle.ifBlank { cert.title }
                            val dateStr = CertificateEngine.formatCertificateDate(cert.issuedAt)
                            appendLine(
                                "ID: ${cert.id} | Status: ${cert.status} | Rank: #${cert.rank} | " +
                                    "Student: ${cert.studentName} | Exam: $examName | " +
                                    "Marks: ${cert.marksObtained}/${cert.totalMarks} (${cert.percentage}%) | Issued: $dateStr"
                            )
                            if (!cert.revokedReason.isNullOrBlank()) {
                                appendLine("   Revocation Reason: ${cert.revokedReason}")
                            }
                        }
                }
            }
            val fileRes = generateFormattedDocumentPdfFile(
                context = context,
                fileNamePrefix = "Admin_Certificate_Report",
                heading = "Super Admin Certificate & Ranking Report",
                subtitle = "${BrandConstants.COLLEGE_NAME} • ${BrandConstants.PLATFORM_TITLE}",
                body = body
            )
            val file = fileRes.getOrElse { return@withContext Result.failure(it) }
            copyFileToUri(context, file, uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateFormattedDocumentPdfFile(
        context: Context,
        fileNamePrefix: String,
        heading: String,
        subtitle: String,
        body: String
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val outDir = File(context.filesDir, "exports").apply { mkdirs() }
            val safeName = SecurityUtils.sanitizeFileName("${fileNamePrefix}.pdf")
            val outFile = File(outDir, safeName)

            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 44f
            val contentWidth = (pageWidth - margin * 2).toInt()

            val headerPaint = Paint().apply {
                color = Color.rgb(7, 29, 78)
                style = Paint.Style.FILL
            }
            val goldPaint = Paint().apply {
                color = Color.rgb(247, 195, 49)
                style = Paint.Style.FILL
            }
            val titlePaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subHeaderPaint = TextPaint().apply {
                color = Color.rgb(247, 195, 49)
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val headingPaint = TextPaint().apply {
                color = Color.rgb(7, 29, 78)
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subtitlePaint = TextPaint().apply {
                color = Color.rgb(90, 102, 125)
                textSize = 11f
                isAntiAlias = true
            }
            val bodyPaint = TextPaint().apply {
                color = Color.rgb(28, 34, 46)
                textSize = 11.5f
                isAntiAlias = true
            }

            val bodyLayout = StaticLayout.Builder
                .obtain(body, 0, body.length, bodyPaint, contentWidth)
                .setLineSpacing(4f, 1.15f)
                .build()

            var currentLine = 0
            var pageNum = 1
            while (currentLine < bodyLayout.lineCount || pageNum == 1) {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 66f, headerPaint)
                canvas.drawRect(0f, 66f, pageWidth.toFloat(), 70f, goldPaint)
                canvas.drawText(BrandConstants.COLLEGE_NAME, margin, 26f, subHeaderPaint)
                canvas.drawText("${BrandConstants.PLATFORM_TITLE} • Academic Document", margin, 48f, titlePaint)

                var cursorY = 92f
                if (pageNum == 1) {
                    val headLayout = StaticLayout.Builder
                        .obtain(heading, 0, heading.length, headingPaint, contentWidth)
                        .build()
                    canvas.save()
                    canvas.translate(margin, cursorY)
                    headLayout.draw(canvas)
                    canvas.restore()
                    cursorY += headLayout.height + 6f

                    if (subtitle.isNotBlank()) {
                        val subLayout = StaticLayout.Builder
                            .obtain(subtitle, 0, subtitle.length, subtitlePaint, contentWidth)
                            .build()
                        canvas.save()
                        canvas.translate(margin, cursorY)
                        subLayout.draw(canvas)
                        canvas.restore()
                        cursorY += subLayout.height + 14f
                    }
                }

                val maxBodyBottom = pageHeight - 44f
                while (currentLine < bodyLayout.lineCount) {
                    val lineTop = bodyLayout.getLineTop(currentLine)
                    val lineBottom = bodyLayout.getLineBottom(currentLine)
                    val lineHeight = lineBottom - lineTop
                    if (cursorY + lineHeight > maxBodyBottom) break
                    val startIdx = bodyLayout.getLineStart(currentLine)
                    val endIdx = bodyLayout.getLineEnd(currentLine)
                    val lineText = body.substring(startIdx, endIdx).trimEnd('\n')
                    canvas.drawText(lineText, margin, cursorY - bodyLayout.getLineAscent(currentLine), bodyPaint)
                    cursorY += lineHeight
                    currentLine++
                }

                canvas.drawText("Page $pageNum", pageWidth - margin - 42f, pageHeight - 18f, subtitlePaint)
                doc.finishPage(page)
                pageNum++
                if (currentLine >= bodyLayout.lineCount) break
            }

            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun copyFileToUri(
        context: Context,
        sourceFile: File,
        destinationUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            sourceFile.inputStream().use { input ->
                context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                    input.copyTo(output)
                } ?: return@withContext Result.failure(IllegalStateException("Could not open target URI."))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawCertificatePage(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        cert: StudentCertificateEntity,
        settings: CertificateSettingsEntity
    ) {
        // Pure clean white academic certificate paper
        canvas.drawColor(Color.WHITE)

        val isClassicCrest = settings.designTheme == "CLASSIC_CREST"
        val primaryRgb = Color.rgb(7, 29, 78)
        val goldRgb = Color.rgb(247, 195, 49)
        val accentGoldDark = Color.rgb(201, 146, 16)

        val outerBorder = Paint().apply {
            color = primaryRgb
            style = Paint.Style.STROKE
            strokeWidth = 14f
            isAntiAlias = true
        }
        val innerBorder = Paint().apply {
            color = goldRgb
            style = Paint.Style.STROKE
            strokeWidth = if (isClassicCrest) 6f else 4f
            isAntiAlias = true
        }
        val thinRule = Paint().apply {
            color = Color.rgb(212, 221, 238)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }
        val navyFill = Paint().apply {
            color = primaryRgb
            style = Paint.Style.FILL
        }
        val goldFill = Paint().apply {
            color = goldRgb
            style = Paint.Style.FILL
        }
        val tintPill = Paint().apply {
            color = Color.rgb(241, 246, 255)
            style = Paint.Style.FILL
        }

        // Outer & Inner Borders
        canvas.drawRect(22f, 22f, width - 22f, height - 22f, outerBorder)
        canvas.drawRect(36f, 36f, width - 36f, height - 36f, innerBorder)
        if (isClassicCrest) {
            canvas.drawRect(44f, 44f, width - 44f, height - 44f, thinRule)
        }

        // Top Navy Header Banner
        val headerRect = RectF(58f, 52f, width - 58f, 128f)
        canvas.drawRoundRect(headerRect, 14f, 14f, navyFill)

        // Draw official ENVS / AEC® logo inside left of header preserving exact proportions
        val crestBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_envs_aec_logo_full)
        }.getOrNull()
        if (crestBitmap != null) {
            drawBitmapFit(canvas, crestBitmap, RectF(72f, 58f, 134f, 120f))
        }

        val centerAlignPaint = Paint().apply {
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        centerAlignPaint.apply {
            color = goldRgb
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(BrandConstants.COLLEGE_NAME, width / 2f + 16f, 82f, centerAlignPaint)

        centerAlignPaint.apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("${BrandConstants.PLATFORM_TITLE} • ${BrandConstants.PLATFORM_SUBTITLE}", width / 2f + 16f, 110f, centerAlignPaint)

        // Certificate Heading
        centerAlignPaint.apply {
            color = primaryRgb
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("CERTIFICATE OF ACHIEVEMENT", width / 2f, 174f, centerAlignPaint)
        canvas.drawRect(210f, 186f, width - 210f, 190f, goldFill)

        // Recipient
        centerAlignPaint.apply {
            color = Color.rgb(90, 102, 125)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("THIS CERTIFICATE IS PROUDLY AWARDED TO", width / 2f, 218f, centerAlignPaint)

        centerAlignPaint.apply {
            color = Color.rgb(10, 36, 99)
            textSize = 33f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
        canvas.drawText(cert.studentName, width / 2f, 260f, centerAlignPaint)

        // Academic Details Line (Course, University, Semester, Subject)
        val acadParts = listOfNotNull(
            cert.courseName.takeIf { it.isNotBlank() },
            cert.universityName.takeIf { it.isNotBlank() },
            cert.semesterTitle.takeIf { it.isNotBlank() },
            cert.subjectName.takeIf { it.isNotBlank() }
        )
        val acadLine = if (acadParts.isNotEmpty()) {
            acadParts.joinToString("  •  ")
        } else {
            "${BrandConstants.PLATFORM_TITLE} • ${BrandConstants.ALL_COLLEGE_TITLE}"
        }

        centerAlignPaint.apply {
            color = Color.rgb(55, 65, 81)
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText(acadLine, width / 2f, 288f, centerAlignPaint)

        centerAlignPaint.apply {
            color = Color.rgb(70, 82, 102)
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("for verified completion and merit performance in the examination", width / 2f, 314f, centerAlignPaint)

        val examTitle = cert.examTitle.ifBlank { cert.title }
        centerAlignPaint.apply {
            color = primaryRgb
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(examTitle, width / 2f, 344f, centerAlignPaint)

        // Verified Marks, Percentage & Automatic Rank Pill Strip
        val pillRect = RectF(110f, 362f, width - 110f, 404f)
        canvas.drawRoundRect(pillRect, 10f, 10f, tintPill)
        canvas.drawRoundRect(pillRect, 10f, 10f, thinRule)

        val marksText = if (cert.totalMarks > 0) {
            "Marks: ${cert.marksObtained} / ${cert.totalMarks} (${cert.percentage}%)"
        } else {
            "Result: ${cert.scoreSummary}"
        }
        val rankText = if (cert.rank > 0) "Rank: #${cert.rank}" else "Verified Merit"

        centerAlignPaint.apply {
            color = Color.rgb(14, 124, 91)
            textSize = 15.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("$marksText    |    $rankText", width / 2f, 389f, centerAlignPaint)

        // Bottom Left: Verification QR Code + Readable Date + Certificate ID
        val qrPayload = cert.verificationUrl.ifBlank { CertificateEngine.buildVerificationUrl(cert.id) }
        QrCodeGenerator.drawVerificationMatrix(canvas, 68f, height - 156f, 82f, qrPayload)

        val metaPaint = Paint().apply {
            color = Color.rgb(55, 65, 81)
            textSize = 11.5f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val boldMetaPaint = Paint().apply {
            color = primaryRgb
            textSize = 12f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val issueDateStr = CertificateEngine.formatCertificateDate(cert.issuedAt)
        canvas.drawText("Certificate ID: ${cert.id}", 164f, height - 134f, boldMetaPaint)
        canvas.drawText("Date of Issue: $issueDateStr", 164f, height - 114f, metaPaint)
        canvas.drawText("Status: ${cert.status}", 164f, height - 96f, metaPaint)
        canvas.drawText("Verify: $qrPayload", 164f, height - 78f, metaPaint.apply { textSize = 10f })

        // Bottom Right: Uploaded HD Signature preserving natural proportions + Authorized Signatory
        val sigBitmap = loadSignatureBitmap(context, settings.customSignaturePath)
        val sigBox = RectF(width - 270f, height - 168f, width - 74f, height - 102f)
        if (sigBitmap != null) {
            drawBitmapFit(canvas, sigBitmap, sigBox)
        }

        val sigLinePaint = Paint().apply {
            color = accentGoldDark
            strokeWidth = 1.5f
        }
        canvas.drawLine(width - 270f, height - 98f, width - 74f, height - 98f, sigLinePaint)

        val sigAlignPaint = Paint().apply {
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            color = primaryRgb
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sigCenterX = (width - 270f + width - 74f) / 2f
        canvas.drawText(settings.signatureLabel, sigCenterX, height - 82f, sigAlignPaint)
        sigAlignPaint.apply {
            color = Color.rgb(85, 95, 115)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(settings.signatoryOrg, sigCenterX, height - 67f, sigAlignPaint)

        // Concise non-endorsement footer note
        centerAlignPaint.apply {
            color = Color.rgb(120, 130, 150)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText(
            "Digital platform merit certificate issued for ENVS / AEC® coursework. Does not constitute an official university degree transcript.",
            width / 2f,
            height - 46f,
            centerAlignPaint
        )
    }

    private fun loadSignatureBitmap(context: Context, customPath: String?): Bitmap? {
        if (!customPath.isNullOrBlank()) {
            val file = File(customPath)
            if (file.exists()) {
                val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                if (decoded != null) return decoded
            }
        }
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_authorized_signature)
        }.getOrNull()
    }

    private fun drawBitmapFit(canvas: Canvas, bitmap: Bitmap, target: RectF) {
        if (bitmap.width <= 0 || bitmap.height <= 0) return
        val scale = minOf(target.width() / bitmap.width.toFloat(), target.height() / bitmap.height.toFloat())
        val drawW = bitmap.width * scale
        val drawH = bitmap.height * scale
        val left = target.left + (target.width() - drawW) / 2f
        val top = target.top + (target.height() - drawH) / 2f
        val destRect = RectF(left, top, left + drawW, top + drawH)
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, null, destRect, bitmapPaint)
    }
}
