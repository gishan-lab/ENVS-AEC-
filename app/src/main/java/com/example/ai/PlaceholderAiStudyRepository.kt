package com.example.ai

import com.example.data.local.QuestionEntity
import com.example.data.local.StudyMaterialEntity
import com.example.util.ValidatedPdfResult
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Always produces clearly labeled sample responses and sets approvalStatus = "PENDING"
 * so no unapproved AI content ever appears to students before Super Admin approval.
 */
class PlaceholderAiStudyRepository : AiStudyRepository {
    override val isLiveAiConnected: Boolean = false
    override val statusNotice: String =
        "AI features require Firebase AI Logic. Currently displaying clearly labeled sample AI study materials — enable Firebase to connect live Gemini generation."

    override suspend fun convertPdfToStudyMaterial(
        pdfResult: ValidatedPdfResult,
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        chapterTitle: String,
        adminUserId: String
    ): Result<AiConversionResult> {
        delay(500)
        val snippetPreview = pdfResult.extractedSnippet.ifBlank {
            "Extracted visual layout from ${pdfResult.pageCount} PDF page(s) of ${pdfResult.displayName}."
        }
        return buildSampleResult(
            chapterId = chapterId,
            subjectId = subjectId,
            semesterId = semesterId,
            courseId = courseId,
            title = "[Sample AI PDF Digest] $chapterTitle",
            sourceText = snippetPreview,
            needsReview = pdfResult.hasUnreadableWarning || pdfResult.extractedSnippet.length < 40,
            reviewNote = pdfResult.warningReason.ifBlank {
                "Sample AI conversion — Admin verification required before student publishing."
            },
            sourcePdfPath = pdfResult.localPath,
            sourcePdfName = pdfResult.displayName,
            adminUserId = adminUserId
        )
    }

    override suspend fun generateChapterStudyPack(
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        chapterTitle: String,
        sourceNotes: String,
        adminUserId: String
    ): Result<AiConversionResult> {
        delay(450)
        val trimmed = sourceNotes.trim()
        val incompleteSource = trimmed.length < 50
        val reviewReason = if (incompleteSource) {
            "Source material is brief/incomplete (${trimmed.length} chars). Flagged for Admin verification — AI never invents unverified facts."
        } else {
            "Generated from approved syllabus notes. Pending Super Admin review before publishing."
        }
        return buildSampleResult(
            chapterId = chapterId,
            subjectId = subjectId,
            semesterId = semesterId,
            courseId = courseId,
            title = "[Sample AI Notes] $chapterTitle",
            sourceText = trimmed.ifBlank { "No source text supplied; awaiting complete syllabus excerpt." },
            needsReview = incompleteSource,
            reviewNote = reviewReason,
            sourcePdfPath = null,
            sourcePdfName = null,
            adminUserId = adminUserId
        )
    }

    private fun buildSampleResult(
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        title: String,
        sourceText: String,
        needsReview: Boolean,
        reviewNote: String,
        sourcePdfPath: String?,
        sourcePdfName: String?,
        adminUserId: String
    ): Result<AiConversionResult> {
        val sections = JSONArray().apply {
            put(JSONObject().apply {
                put("heading", "1. Core Concept Overview (Sample AI Preview)")
                put("subheading", "Structured from Submitted Source")
                put("body", "Note: Connect Firebase AI Logic for live Gemini synthesis. Based on your submitted source: \"${sourceText.take(260)}\" — key principles are organized here for clear university exam reading.")
            })
            put(JSONObject().apply {
                put("heading", "2. Analytical Framework & Exam Relevance")
                put("subheading", "Preserving Factual Accuracy")
                put("body", "All factual claims remain anchored to the uploaded source material. Unclear or missing sections are explicitly flagged rather than fabricated.")
            })
        }

        val definitions = JSONArray().apply {
            put(JSONObject().apply {
                put("term", "Primary Principle (Sample)")
                put("definition", "Core definition extracted from $title; verify exact phrasing against prescribed university syllabus.")
            })
            put(JSONObject().apply {
                put("term", "Verification Flag")
                put("definition", if (needsReview) "Marked for manual Admin review due to OCR/source uncertainty." else "Source text readable; awaiting Admin approval.")
            })
        }

        val table = JSONObject().apply {
            put("headers", JSONArray(listOf("Dimension", "Exam Focus", "Verification")))
            put("rows", JSONArray().apply {
                put(JSONArray(listOf("Concept Clarity", "High Priority", if (needsReview) "Needs Review" else "Ready")))
                put(JSONArray(listOf("Source Integrity", "Preserved", "Admin Queue")))
            })
        }

        val keyPoints = JSONArray(
            listOf(
                "Sample AI output — enable Firebase AI Logic for live Gemini extraction.",
                "Placed in Pending Approval queue until Super Admin approves.",
                "Review highlighted definitions and comparison matrix before publishing."
            )
        )

        val materialId = "mat_ai_${UUID.randomUUID().toString().take(8)}"
        val material = StudyMaterialEntity(
            id = materialId,
            chapterId = chapterId,
            title = title,
            type = if (sourcePdfPath != null) "PDF_DIGEST" else "DETAILED_NOTES",
            originalLanguage = "en",
            summary = "[Sample AI Preview] Structured study digest for $title. $reviewNote",
            sectionsJson = sections.toString(),
            definitionsJson = definitions.toString(),
            comparisonTableJson = table.toString(),
            keyPointsJson = keyPoints.toString(),
            revisionSummary = "[Sample AI Revision] Focus on core definitions, analytical comparison, and flagged syllabus topics.",
            needsAdminReview = needsReview,
            reviewNote = reviewNote,
            isAiGenerated = true,
            approvalStatus = "PENDING",
            sourcePdfPath = sourcePdfPath,
            sourcePdfName = sourcePdfName,
            createdByUserId = adminUserId
        )

        val questions = listOf(
            QuestionEntity(
                id = "q_ai_short_${UUID.randomUUID().toString().take(6)}",
                chapterId = chapterId,
                subjectId = subjectId,
                semesterId = semesterId,
                courseId = courseId,
                questionText = "[Sample AI Short Q] Summarize the central principle introduced in $title.",
                answerText = "Sample answer anchored to uploaded material: ${sourceText.take(180)}. (Verify with Admin before publishing.)",
                explanation = "Enable Firebase AI Logic to generate deep syllabus-specific answers from Gemini.",
                type = "SHORT",
                isImportant = true,
                isAiGenerated = true,
                approvalStatus = "PENDING",
                needsReview = needsReview
            ),
            QuestionEntity(
                id = "q_ai_mcq_${UUID.randomUUID().toString().take(6)}",
                chapterId = chapterId,
                subjectId = subjectId,
                semesterId = semesterId,
                courseId = "course_ba".takeIf { courseId.isBlank() } ?: courseId,
                questionText = "[Sample AI MCQ] Which workflow ensures AI-generated study notes remain accurate before students read them?",
                answerText = "Super Admin review and approval in the Pending Approval queue.",
                explanation = "AI-generated materials stay hidden from students until approved by an authorized Super Admin.",
                type = "MCQ",
                optionsJson = """["Super Admin review & approval","Direct unverified publishing","Auto-skipping OCR flags","Deleting source citations"]""",
                correctOptionIndex = 0,
                isImportant = false,
                isAiGenerated = true,
                approvalStatus = "PENDING",
                needsReview = needsReview
            )
        )

        return Result.success(
            AiConversionResult(
                material = material,
                generatedQuestions = questions,
                isSamplePlaceholder = true,
                noticeBanner = statusNotice
            )
        )
    }
}
