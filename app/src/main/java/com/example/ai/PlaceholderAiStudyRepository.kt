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

    override suspend fun askAgent(
        question: String,
        history: List<AiChatTurn>,
        language: String,
        localKnowledgeSnippets: List<Pair<String, String>>
    ): Result<AiAgentReply> {
        delay(420)
        val trimmed = question.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a question."))
        }
        val prefersBengali = language == "bn" || trimmed.any { it in '\u0980'..'\u09FF' }
        val sources = localKnowledgeSnippets.map { it.first }.distinct().take(3)
        val notice = if (prefersBengali) {
            "স্যাম্পল মোড: লাইভ Gemini AI উত্তর পেতে Firebase চালু করতে হবে। এখন আপনার অ্যাপের সংরক্ষিত নোট ও নমুনা উত্তর দেখানো হচ্ছে।"
        } else {
            "Sample Mode: Live Gemini AI answers require Firebase AI Logic. Showing clearly labeled sample guidance & matched notes from your app."
        }

        val answer = buildString {
            if (localKnowledgeSnippets.isNotEmpty()) {
                if (prefersBengali) {
                    append("[নমুনা AI উত্তর • আপনার অ্যাপের নোট থেকে প্রাপ্ত]\n\n")
                    append("আপনার প্রশ্ন: \"$trimmed\"\n\n")
                    localKnowledgeSnippets.take(3).forEachIndexed { idx, (title, snippet) ->
                        append("${idx + 1}. $title\n${snippet.trim()}\n\n")
                    }
                    append("টিপস: আরও গভীর ও সব ধরনের রিয়েল-টাইম প্রশ্নের লাইভ AI উত্তর পেতে Firebase AI Logic চালু করুন।")
                } else {
                    append("[Sample AI Response • Matched From Your App Notes]\n\n")
                    append("Your question: \"$trimmed\"\n\n")
                    localKnowledgeSnippets.take(3).forEachIndexed { idx, (title, snippet) ->
                        append("${idx + 1}. $title\n${snippet.trim()}\n\n")
                    }
                    append("Tip: Enable Firebase AI Logic to unlock live Gemini answers for every open-ended question 24×7.")
                }
            } else {
                val lower = trimmed.lowercase()
                if (prefersBengali) {
                    append("[নমুনা AI উত্তর • Firebase ছাড়া সীমিত প্রিভিউ]\n\n")
                    when {
                        "envs" in lower || "পরিবেশ" in lower || "বাস্তু" in lower || "দূষণ" in lower -> {
                            append("আপনি ENVS (পরিবেশ বিদ্যা) নিয়ে জানতে চেয়েছেন। অ্যাপের Study → ENVS সেকশনে নতুন **CVAC ENVS01** PDF-এর ৫টি ইউনিট, ১৯টি ৫ নম্বরের রচনাধর্মী প্রশ্ন ও ১৭৫টি MCQ সংরক্ষিত আছে।")
                        }
                        "aec" in lower || "break" in lower || "english" in lower || "tennyson" in lower -> {
                            append("আপনি AEC1 (English) নিয়ে জানতে চেয়েছেন। Study → AEC1 সেকশনে **Break, Break, Break** কবিতার ৫০টি MCQ ও পূর্ণ উত্তরপত্র এবং অন্যান্য চ্যাপ্টার রয়েছে।")
                        }
                        "philosophy" in lower || "দর্শন" in lower -> {
                            append("Study → Philosophy সেকশনে দর্শন Minor ও CC-1-এর সম্পূর্ণ বাংলা নোটস ও PDF সংযুক্ত আছে।")
                        }
                        "political" in lower || "রাষ্ট্রবিজ্ঞান" in lower -> {
                            append("Study → Political Science সেকশনে Honours, Minor M-2 এবং CC/SEC প্রশ্নোত্তরের ৩টি PDF যুক্ত করা আছে।")
                        }
                        else -> {
                            append("আমি আপনার ২৪×৭ AI Human রোবট! \"$trimmed\" — এই প্রশ্নটি লাইভ Gemini AI ছাড়া সম্পূর্ণভাবে উত্তর দেওয়া যাচ্ছে না (Firebase Setup বর্তমানে বন্ধ আছে)। তবে আপনি ENVS, AEC1, Philosophy, Political Science বা আপনার সংরক্ষিত PDF-এর যেকোনো বিষয় লিখে সার্চ করলে আমি সাথে সাথে নোট খুঁজে দেখাতে পারি।")
                        }
                    }
                    append("\n\n(নোট: সব ধরনের প্রশ্নের লাইভ AI উত্তর পেতে Firebase AI Logic চালু করুন।)")
                } else {
                    append("[Sample AI Response • Preview Mode Without Firebase]\n\n")
                    when {
                        "envs" in lower || "ecosystem" in lower || "biodiversity" in lower || "pollution" in lower -> {
                            append("For **ENVS (Environmental Studies)**, open Study → ENVS to explore the newly added **CVAC ENVS01** Bengali Q&A guide (5 units, 19 five-mark essays, and 175 MCQs).")
                        }
                        "aec" in lower || "break" in lower || "tennyson" in lower || "english" in lower -> {
                            append("For **AEC1 (English)**, open Study → AEC1 for the newly added **Break, Break, Break** 50-MCQ practice paper with answer key plus all grammar & writing chapters.")
                        }
                        "philosophy" in lower || "logic" in lower || "ethics" in lower -> {
                            append("Open Study → Philosophy to read the Philosophy Minor & CC-1 Bengali notes and PDFs.")
                        }
                        "political" in lower || "constitution" in lower || "sovereignty" in lower -> {
                            append("Open Study → Political Science to read all 3 attached Bengali Q&A PDFs (Honours, Minor M-2, and CC/SEC).")
                        }
                        else -> {
                            append("Hi! I'm your 24×7 AI Human companion. Because Firebase setup is currently turned off, live Gemini answers for general question \"$trimmed\" aren't active yet. Try asking about **ENVS**, **AEC1**, **Philosophy**, **Political Science**, or **Break, Break, Break** to pull instant excerpts from your saved library.")
                        }
                    }
                    append("\n\n(Note: Enable Firebase AI Logic to connect live Gemini for unlimited 24×7 answers.)")
                }
            }
        }

        return Result.success(
            AiAgentReply(
                answerText = answer,
                matchedSourceTitles = sources,
                isSamplePlaceholder = true,
                noticeBanner = notice
            )
        )
    }
}

