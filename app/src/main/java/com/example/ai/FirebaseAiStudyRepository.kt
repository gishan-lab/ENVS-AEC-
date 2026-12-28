package com.example.ai

import android.util.Log
import com.example.data.local.QuestionEntity
import com.example.data.local.StudyMaterialEntity
import com.example.util.ValidatedPdfResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "FirebaseAiStudyRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

private val AGENT_SYSTEM_PROMPT = content {
    text(
        """
        You are the 24×7 AI Human study companion inside the ENVS / AEC® learning app.
        Answer ANY question the user asks — academic subjects (ENVS, AEC1 English, Bengali, History,
        Education, Philosophy, Political Science), exam prep, MCQs, essay outlines, grammar, math,
        coding, general knowledge, or everyday questions — clearly, accurately, and warmly.
        Match the user's language naturally: if they write in Bengali, reply in clear Bengali;
        if in Banglish (Bengali in Roman script), reply in friendly Bengali (or easy Banglish if helpful);
        if in English, reply in clear English.
        When saved app note excerpts are provided in the prompt, prioritize and cite them accurately,
        while also freely expanding to answer the full question completely.
        Keep formatting clean without raw markdown clutter.
        """.trimIndent()
    )
}

/**
 * Live Gemini AI repository backed by Firebase AI Logic (`Firebase.ai`) and App Check.
 * Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) as primary with automatic split-timeout
 * failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) on transient errors only.
 */
class FirebaseAiStudyRepository : AiStudyRepository {
    override val isLiveAiConnected: Boolean = true
    override val statusNotice: String = "Live Gemini AI Connected • 24×7 via Firebase AI Logic"

    private val studyPackSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Clear chapter title"),
                "summary" to Schema.string(description = "Concise exam-focused summary"),
                "revisionSummary" to Schema.string(description = "Last-minute revision notes"),
                "sections" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "heading" to Schema.string(),
                            "subheading" to Schema.string(),
                            "body" to Schema.string()
                        )
                    ),
                    description = "Structured study note sections"
                ),
                "definitions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "term" to Schema.string(),
                            "definition" to Schema.string()
                        )
                    ),
                    description = "Key term definitions"
                ),
                "keyPoints" to Schema.array(
                    items = Schema.string(),
                    description = "Exam-ready bullet points"
                ),
                "shortQuestions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(),
                            "answer" to Schema.string(),
                            "explanation" to Schema.string()
                        )
                    )
                ),
                "mcqs" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(),
                            "options" to Schema.array(items = Schema.string()),
                            "correctIndex" to Schema.integer(),
                            "explanation" to Schema.string()
                        )
                    )
                )
            )
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = AGENT_SYSTEM_PROMPT
        )

    private fun createStudyPackModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = studyPackSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val primaryStudyPackModel by lazy {
        createStudyPackModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackStudyPackModel by lazy {
        createStudyPackModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildUserPrompt(
        question: String,
        language: String,
        localKnowledgeSnippets: List<Pair<String, String>>
    ): String = buildString {
        if (localKnowledgeSnippets.isNotEmpty()) {
            append("Relevant saved notes from the student's app library:\n")
            localKnowledgeSnippets.take(3).forEachIndexed { idx, (title, snippet) ->
                append("${idx + 1}. $title: ${snippet.trim()}\n")
            }
            append("\n")
        }
        append("App language preference: ${if (language == "bn") "Bengali" else language}.\n")
        append("Student question: $question")
    }

    override fun askAgentStream(
        question: String,
        history: List<AiChatTurn>,
        language: String,
        localKnowledgeSnippets: List<Pair<String, String>>
    ): Flow<String> = flow {
        val trimmed = question.trim()
        if (trimmed.isBlank()) {
            throw IllegalArgumentException("Please enter a question.")
        }

        val chatHistory = history.takeLast(8).map { turn ->
            content(role = if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }
        val prompt = buildUserPrompt(trimmed, language, localKnowledgeSnippets)

        suspend fun streamFrom(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            return accumulated.toString()
        }

        var emittedAny = false
        val finalText = try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryChatModel.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAny = true
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAny) throw e
            Log.w(TAG, "Primary chat stream timed out; falling back to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallbackChatModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAny || !isTransientAiFailure(e)) {
                Log.e(TAG, "Chat stream failed", e)
                throw e
            }
            Log.w(TAG, "Primary chat stream hit transient error; falling back to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallbackChatModel) }
        }

        if (finalText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response. Please try again.")
        }
    }

    override suspend fun askAgent(
        question: String,
        history: List<AiChatTurn>,
        language: String,
        localKnowledgeSnippets: List<Pair<String, String>>
    ): Result<AiAgentReply> {
        val trimmed = question.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a question."))
        }
        return try {
            val chatHistory = history.takeLast(8).map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }
            val prompt = buildUserPrompt(trimmed, language, localKnowledgeSnippets)
            val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
            if (replyText.isBlank()) {
                Result.failure(IllegalStateException("Gemini returned an empty response."))
            } else {
                Result.success(
                    AiAgentReply(
                        answerText = replyText,
                        matchedSourceTitles = localKnowledgeSnippets.map { it.first }.distinct().take(3),
                        isSamplePlaceholder = false,
                        noticeBanner = statusNotice
                    )
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "askAgent timed out after fallback", e)
            Result.failure(Exception("Response timed out. Please try again.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "askAgent failed", e)
            Result.failure(e)
        }
    }

    override suspend fun convertPdfToStudyMaterial(
        pdfResult: ValidatedPdfResult,
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        chapterTitle: String,
        adminUserId: String
    ): Result<AiConversionResult> {
        val sourceText = pdfResult.extractedSnippet.ifBlank {
            "PDF file: ${pdfResult.displayName} (${pdfResult.pageCount} pages)."
        }
        return generateStudyPackInternal(
            chapterId = chapterId,
            subjectId = subjectId,
            semesterId = semesterId,
            courseId = courseId,
            chapterTitle = chapterTitle,
            sourceText = sourceText,
            sourcePdfPath = pdfResult.localPath,
            sourcePdfName = pdfResult.displayName,
            needsReview = pdfResult.hasUnreadableWarning,
            reviewNote = pdfResult.warningReason.ifBlank {
                "Generated by Gemini AI — awaiting Super Admin review."
            },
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
        return generateStudyPackInternal(
            chapterId = chapterId,
            subjectId = subjectId,
            semesterId = semesterId,
            courseId = courseId,
            chapterTitle = chapterTitle,
            sourceText = sourceNotes.trim().ifBlank { chapterTitle },
            sourcePdfPath = null,
            sourcePdfName = null,
            needsReview = sourceNotes.trim().length < 50,
            reviewNote = "Generated by Gemini AI — awaiting Super Admin review.",
            adminUserId = adminUserId
        )
    }

    private suspend fun generateStudyPackInternal(
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        chapterTitle: String,
        sourceText: String,
        sourcePdfPath: String?,
        sourcePdfName: String?,
        needsReview: Boolean,
        reviewNote: String,
        adminUserId: String
    ): Result<AiConversionResult> {
        return try {
            val prompt = """
                Create an exam-ready university study pack in JSON for chapter "$chapterTitle".
                Include 2-3 detailed sections, 2-3 key definitions, 4-5 key points,
                2 short Q&As, and 3 MCQs (each with exactly 4 options and 0-based correctIndex).
                Stay strictly accurate to the source material below:
                $sourceText
            """.trimIndent()

            val jsonString = runWithFallback(primaryStudyPackModel, fallbackStudyPackModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned empty study pack JSON."))
            }

            val obj = JSONObject(jsonString)
            val title = obj.optString("title", chapterTitle).ifBlank { chapterTitle }
            val summary = obj.optString("summary", "Study notes for $chapterTitle")
            val revisionSummary = obj.optString("revisionSummary", summary)
            val sectionsJson = obj.optJSONArray("sections")?.toString() ?: "[]"
            val definitionsJson = obj.optJSONArray("definitions")?.toString() ?: "[]"
            val keyPointsJson = obj.optJSONArray("keyPoints")?.toString() ?: "[]"

            val tableJson = JSONObject().apply {
                put("headers", JSONArray(listOf("Topic", "Focus")))
                put("rows", JSONArray().apply {
                    put(JSONArray(listOf(title, "Exam Ready")))
                    put(JSONArray(listOf("Verification", "Pending Admin Approval")))
                })
            }.toString()

            val material = StudyMaterialEntity(
                id = "mat_ai_${UUID.randomUUID().toString().take(8)}",
                chapterId = chapterId,
                title = title,
                type = if (sourcePdfPath != null) "PDF_DIGEST" else "DETAILED_NOTES",
                originalLanguage = "en",
                summary = summary,
                sectionsJson = sectionsJson,
                definitionsJson = definitionsJson,
                comparisonTableJson = tableJson,
                keyPointsJson = keyPointsJson,
                revisionSummary = revisionSummary,
                needsAdminReview = needsReview,
                reviewNote = reviewNote,
                isAiGenerated = true,
                approvalStatus = "PENDING",
                sourcePdfPath = sourcePdfPath,
                sourcePdfName = sourcePdfName,
                createdByUserId = adminUserId
            )

            val generatedQuestions = mutableListOf<QuestionEntity>()
            val shortArr = obj.optJSONArray("shortQuestions") ?: JSONArray()
            for (i in 0 until shortArr.length()) {
                val item = shortArr.optJSONObject(i) ?: continue
                generatedQuestions.add(
                    QuestionEntity(
                        id = "q_ai_short_${UUID.randomUUID().toString().take(6)}",
                        chapterId = chapterId,
                        subjectId = subjectId,
                        semesterId = semesterId,
                        courseId = courseId,
                        questionText = item.optString("question"),
                        answerText = item.optString("answer"),
                        explanation = item.optString("explanation"),
                        type = "SHORT",
                        isImportant = true,
                        isAiGenerated = true,
                        approvalStatus = "PENDING",
                        needsReview = needsReview
                    )
                )
            }
            val mcqArr = obj.optJSONArray("mcqs") ?: JSONArray()
            for (i in 0 until mcqArr.length()) {
                val item = mcqArr.optJSONObject(i) ?: continue
                val opts = item.optJSONArray("options") ?: JSONArray()
                val correctIdx = item.optInt("correctIndex", 0).coerceIn(0, (opts.length() - 1).coerceAtLeast(0))
                val correctAnswer = if (opts.length() > correctIdx) opts.optString(correctIdx) else ""
                generatedQuestions.add(
                    QuestionEntity(
                        id = "q_ai_mcq_${UUID.randomUUID().toString().take(6)}",
                        chapterId = chapterId,
                        subjectId = subjectId,
                        semesterId = semesterId,
                        courseId = courseId,
                        questionText = item.optString("question"),
                        answerText = correctAnswer,
                        explanation = item.optString("explanation"),
                        type = "MCQ",
                        optionsJson = opts.toString(),
                        correctOptionIndex = correctIdx,
                        isImportant = false,
                        isAiGenerated = true,
                        approvalStatus = "PENDING",
                        needsReview = needsReview
                    )
                )
            }

            Result.success(
                AiConversionResult(
                    material = material,
                    generatedQuestions = generatedQuestions,
                    isSamplePlaceholder = false,
                    noticeBanner = statusNotice
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Study pack generation timed out after fallback", e)
            Result.failure(Exception("Study pack generation timed out. Please try again.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Study pack generation failed", e)
            Result.failure(e)
        }
    }
}
