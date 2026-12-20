package com.example.data.local

import kotlinx.coroutines.flow.first

/**
 * Verbatim CVAC ENVS01 Bengali Q&A Guide:
 * "পরিবেশ বিদ্যার মৌলিক বিষয়সমূহ (CVAC ENVS01)"
 * 5 Units • 19 five-mark essay Q&As + 175 MCQs = 194 total Q&As.
 * Source PDF preserved byte-identically in assets/cvac_envs01_bengali_qa_guide.pdf.
 */
internal data class EnvsEssayItem(
    val unit: Int,
    val page: Int,
    val num: Int,
    val question: String,
    val answer: String
)

internal data class EnvsMcqItem(
    val unit: Int,
    val page: Int,
    val num: Int,
    val question: String,
    val answer: String
)

object EnvsCvac01SeedData {

    const val SUBJECT_ID = "sub_envs_101"
    const val SEMESTER_ID = "sem_cu_ba_1"
    const val COURSE_ID = "course_ba"
    const val CHAPTER_ID = "ch_envs_cvac01_pdf"
    const val MATERIAL_ID = "mat_envs_cvac01_pdf"
    const val PDF_ASSET_URI = "asset://cvac_envs01_bengali_qa_guide.pdf"
    const val PDF_DISPLAY_NAME = "CVAC_ENVS01_Bengali_QA_Guide.pdf"

    private val unitTitles = mapOf(
        1 to "ইউনিট ১: পরিবেশ বিদ্যার ভূমিকা",
        2 to "ইউনিট ২: বাস্তুবিদ্যা এবং বাস্তুতন্ত্র",
        3 to "ইউনিট ৩: প্রাকৃতিক সম্পদ",
        4 to "ইউনিট ৪: জীববৈচিত্র্য এবং সংরক্ষণ",
        5 to "ইউনিট ৫: পরিবেশ দূষণ"
    )

    private fun jsonEscape(text: String): String =
        text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private fun allEssays(): List<EnvsEssayItem> =
        EnvsCvac01Units1To3.essays + EnvsCvac01Units4To5.essays

    private fun allMcqs(): List<EnvsMcqItem> =
        EnvsCvac01Units1To3.mcqs + EnvsCvac01Units4To5.mcqs

    private fun buildSectionsJson(): String {
        val sections = mutableListOf<String>()
        for (unit in 1..5) {
            val uTitle = unitTitles[unit].orEmpty()
            val unitEssays = allEssays().filter { it.unit == unit }
            val unitMcqs = allMcqs().filter { it.unit == unit }
            for (e in unitEssays) {
                val heading = "$uTitle — প্রশ্ন ${toBengaliDigits(e.num)}: ${e.question}"
                val sub = "পৃষ্ঠা ${toBengaliDigits(e.page)} • ৫ নম্বরের রচনাধর্মী প্রশ্নোত্তর"
                sections.add(
                    """{"heading":"${jsonEscape(heading)}","subheading":"${jsonEscape(sub)}","body":"${jsonEscape(e.answer)}"}"""
                )
            }
            if (unitMcqs.isNotEmpty()) {
                val mcqBody = unitMcqs.joinToString("\n\n") { m ->
                    "${toBengaliDigits(m.num)}. ${m.question} — উত্তর: ${m.answer}"
                }
                val startPage = unitMcqs.minOf { it.page }
                val endPage = unitMcqs.maxOf { it.page }
                val pageLabel = if (startPage == endPage) {
                    "পৃষ্ঠা ${toBengaliDigits(startPage)}"
                } else {
                    "পৃষ্ঠা ${toBengaliDigits(startPage)}–${toBengaliDigits(endPage)}"
                }
                sections.add(
                    """{"heading":"${jsonEscape("$uTitle — বহুনির্বাচনী প্রশ্নোত্তর (১ থেকে ৩৫)")}","subheading":"${jsonEscape("$pageLabel • ৩৫টি MCQ প্রশ্নোত্তর")}","body":"${jsonEscape(mcqBody)}"}"""
                )
            }
        }
        return "[" + sections.joinToString(",") + "]"
    }

    private fun toBengaliDigits(n: Int): String {
        val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return n.toString().map { if (it in '0'..'9') map[it - '0'] else it }.joinToString("")
    }

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existingChapters = dao.observeAllChapters().first()
        val now = System.currentTimeMillis()
        if (existingChapters.none { it.id == CHAPTER_ID }) {
            dao.insertChapter(
                ChapterEntity(
                    id = CHAPTER_ID,
                    subjectId = SUBJECT_ID,
                    number = 3,
                    title = "পরিবেশ বিদ্যার মৌলিক বিষয়সমূহ (CVAC ENVS01)",
                    overview = "সম্পূর্ণ বাংলায় প্রশ্নোত্তর সংকলন • ৫টি ইউনিটের ১৯টি রচনাধর্মী প্রশ্ন ও ১৭৫টি বহুনির্বাচনী প্রশ্নোত্তর • PDF: $PDF_DISPLAY_NAME",
                    sourcePdfName = PDF_DISPLAY_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = now
                )
            )
        }

        val existingMaterials = dao.observeAllMaterials().first()
        if (existingMaterials.none { it.id == MATERIAL_ID }) {
            dao.insertStudyMaterial(
                StudyMaterialEntity(
                    id = MATERIAL_ID,
                    chapterId = CHAPTER_ID,
                    title = "পরিবেশ বিদ্যার মৌলিক বিষয়সমূহ (CVAC ENVS01) — সম্পূর্ণ বাংলা গাইড",
                    type = "DETAILED_NOTES",
                    originalLanguage = "bn",
                    summary = "New added PDF • CVAC ENVS01 • ১১ পৃষ্ঠার সম্পূর্ণ বাংলায় প্রশ্নোত্তর সংকলন: ৫টি ইউনিটের ১৯টি ৫ নম্বরের রচনাধর্মী প্রশ্ন ও ১৭৫টি বহুনির্বাচনী প্রশ্নোত্তর (MCQ)।",
                    sectionsJson = buildSectionsJson(),
                    definitionsJson = """[
                        {"term":"স্থিতিশীল উন্নয়ন","definition":"ভবিষ্যৎ প্রজন্মের নিজস্ব চাহিদা পূরণের সক্ষমতাকে ক্ষুণ্ণ না করে বর্তমান প্রজন্মের চাহিদা পূরণের প্রক্রিয়া।"},
                        {"term":"বাস্তুতন্ত্র (Ecosystem)","definition":"কোনো নির্দিষ্ট অঞ্চলে বসবাসকারী সমস্ত সজীব সম্প্রদায় এবং সেখানকার ভৌত বা জড় পরিবেশের মধ্যে পদার্থের আদান-প্রদান ও শক্তির প্রবাহের মাধ্যমে গড়ে ওঠা স্বয়ংসম্পূর্ণ কার্যকরী একক।"},
                        {"term":"জীববৈচিত্র্য হটস্পট","definition":"যে সমস্ত ভৌগোলিক অঞ্চলে প্রচুর পরিমাণে স্থানিক প্রজাতি বসবাস করে কিন্তু মানুষের কার্যকলাপে সেগুলি চরম বিপন্ন (অন্তত ১,৫০০টি স্থানিক উদ্ভিদ ও ৭০% আবাসস্থল ধ্বংস)।"},
                        {"term":"অম্লবৃষ্টি","definition":"সালফার ডাই-অক্সাইড ও নাইট্রোজেন অক্সাইড বায়ুমণ্ডলের জলীয় বাষ্পের সাথে বিক্রিয়া করে সালফিউরিক ও নাইট্রিক অ্যাসিড গঠন করে বৃষ্টির জলের সাথে ভূপৃষ্ঠে নেমে আসা।"}
                    ]""",
                    comparisonTableJson = "",
                    keyPointsJson = """[
                        "ইউনিট ১: পরিবেশ বিদ্যার ভূমিকা (৩টি রচনাধর্মী + ৩৫টি MCQ)",
                        "ইউনিট ২: বাস্তুবিদ্যা এবং বাস্তুতন্ত্র (৪টি রচনাধর্মী + ৩৫টি MCQ)",
                        "ইউনিট ৩: প্রাকৃতিক সম্পদ (৪টি রচনাধর্মী + ৩৫টি MCQ)",
                        "ইউনিট ৪: জীববৈচিত্র্য এবং সংরক্ষণ (৪টি রচনাধর্মী + ৩৫টি MCQ)",
                        "ইউনিট ৫: পরিবেশ দূষণ (৪টি রচনাধর্মী + ৩৫টি MCQ)",
                        "PDF File: CVAC_ENVS01_Bengali_QA_Guide.pdf (মোট ১৯৪টি প্রশ্নোত্তর, ১১ পৃষ্ঠা)"
                    ]""",
                    revisionSummary = "PDF File: $PDF_DISPLAY_NAME — সম্পূর্ণ ৫টি ইউনিট, ১৯টি ৫ নম্বরের রচনাধর্মী প্রশ্ন ও ১৭৫টি বহুনির্বাচনী প্রশ্নোত্তর।",
                    sourcePdfPath = PDF_ASSET_URI,
                    sourcePdfName = PDF_DISPLAY_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = now
                )
            )
        }

        val existingQuestionIds = dao.observeAllQuestions().first().map { it.id }.toSet()
        val missingQuestions = mutableListOf<QuestionEntity>()
        var idx = 0

        for (e in allEssays()) {
            val id = "q_envs01_u${e.unit}_l${e.num}"
            if (id !in existingQuestionIds) {
                missingQuestions.add(
                    QuestionEntity(
                        id = id,
                        chapterId = CHAPTER_ID,
                        subjectId = SUBJECT_ID,
                        semesterId = SEMESTER_ID,
                        courseId = COURSE_ID,
                        questionText = "${unitTitles[e.unit]} • প্রশ্ন ${toBengaliDigits(e.num)}: ${e.question}",
                        answerText = e.answer,
                        explanation = "CVAC ENVS01 PDF (পৃষ্ঠা ${toBengaliDigits(e.page)}) • ৫ নম্বরের রচনাধর্মী প্রশ্নোত্তর",
                        type = "LONG",
                        isImportant = true,
                        originalLanguage = "bn",
                        bnQuestion = "${unitTitles[e.unit]} • প্রশ্ন ${toBengaliDigits(e.num)}: ${e.question}",
                        bnAnswer = e.answer,
                        approvalStatus = "APPROVED",
                        createdAt = now - (idx * 500L)
                    )
                )
            }
            idx++
        }

        for (m in allMcqs()) {
            val id = "q_envs01_u${m.unit}_m${m.num}"
            if (id !in existingQuestionIds) {
                missingQuestions.add(
                    QuestionEntity(
                        id = id,
                        chapterId = CHAPTER_ID,
                        subjectId = SUBJECT_ID,
                        semesterId = SEMESTER_ID,
                        courseId = COURSE_ID,
                        questionText = "${unitTitles[m.unit]} • ${toBengaliDigits(m.num)}. ${m.question}",
                        answerText = "উত্তর: ${m.answer}",
                        explanation = "CVAC ENVS01 PDF (পৃষ্ঠা ${toBengaliDigits(m.page)}) • বহুনির্বাচনী প্রশ্নোত্তর",
                        type = "SHORT",
                        isImportant = m.num <= 5,
                        originalLanguage = "bn",
                        bnQuestion = "${unitTitles[m.unit]} • ${toBengaliDigits(m.num)}. ${m.question}",
                        bnAnswer = "উত্তর: ${m.answer}",
                        approvalStatus = "APPROVED",
                        createdAt = now - (idx * 500L)
                    )
                )
            }
            idx++
        }

        if (missingQuestions.isNotEmpty()) {
            dao.insertQuestions(missingQuestions)
        }
    }
}
