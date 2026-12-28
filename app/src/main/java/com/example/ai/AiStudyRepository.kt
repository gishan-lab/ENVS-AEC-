package com.example.ai

import com.example.data.local.QuestionEntity
import com.example.data.local.StudyMaterialEntity
import com.example.util.ValidatedPdfResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class AiConversionResult(
    val material: StudyMaterialEntity,
    val generatedQuestions: List<QuestionEntity>,
    val isSamplePlaceholder: Boolean,
    val noticeBanner: String
)

data class AiChatTurn(
    val isUser: Boolean,
    val text: String
)

data class AiAgentReply(
    val answerText: String,
    val matchedSourceTitles: List<String>,
    val isSamplePlaceholder: Boolean,
    val noticeBanner: String
)

interface AiStudyRepository {
    val isLiveAiConnected: Boolean
    val statusNotice: String

    suspend fun convertPdfToStudyMaterial(
        pdfResult: ValidatedPdfResult,
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        chapterTitle: String,
        adminUserId: String
    ): Result<AiConversionResult>

    suspend fun generateChapterStudyPack(
        chapterId: String,
        subjectId: String,
        semesterId: String,
        courseId: String,
        chapterTitle: String,
        sourceNotes: String,
        adminUserId: String
    ): Result<AiConversionResult>

    suspend fun askAgent(
        question: String,
        history: List<AiChatTurn>,
        language: String,
        localKnowledgeSnippets: List<Pair<String, String>> = emptyList()
    ): Result<AiAgentReply>

    fun askAgentStream(
        question: String,
        history: List<AiChatTurn>,
        language: String,
        localKnowledgeSnippets: List<Pair<String, String>> = emptyList()
    ): Flow<String> = flow {
        val reply = askAgent(question, history, language, localKnowledgeSnippets).getOrThrow()
        emit(reply.answerText)
    }
}

