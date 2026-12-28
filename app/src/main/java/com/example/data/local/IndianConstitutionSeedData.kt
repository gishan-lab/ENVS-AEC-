package com.example.data.local

import kotlinx.coroutines.flow.first

internal data class ConstitutionQaItem(
    val num: Int,
    val section: String,
    val page: Int,
    val question: String,
    val answer: String
)

/**
 * Verbatim CVAC 1,2 Constitution (Indian Constitution) Bengali Q&A Guide:
 * Part 1: indian_constitution_qa_1_to_50.pdf (Questions 1–50, 5 pages)
 * Part 2: indian_constitution_qa_51_to_100.pdf (Questions 51–100, 5 pages)
 */
object IndianConstitutionSeedData {

    const val SUBJECT_ID = "sub_cvac_const"
    const val SEMESTER_ID = "sem_cu_ba_1"
    const val COURSE_ID = "course_ba"

    const val CHAPTER_1_ID = "ch_cvac_const_1_50"
    const val MATERIAL_1_ID = "mat_cvac_const_1_50"
    const val PDF_1_URI = "asset://indian_constitution_qa_1_to_50.pdf"
    const val PDF_1_NAME = "indian_constitution_qa_1_to_50.pdf"

    const val CHAPTER_2_ID = "ch_cvac_const_51_100"
    const val MATERIAL_2_ID = "mat_cvac_const_51_100"
    const val PDF_2_URI = "asset://indian_constitution_qa_51_to_100.pdf"
    const val PDF_2_NAME = "indian_constitution_qa_51_to_100.pdf"

    private val subject = SubjectEntity(
        id = SUBJECT_ID,
        semesterId = SEMESTER_ID,
        code = "CVAC 1,2",
        name = "Indian Constitution (CVAC 1,2)",
        description = "ভারতের সংবিধান • ১ থেকে ১০০ পর্যন্ত গুরুত্বপূর্ণ প্রশ্নোত্তর সংকলন • পরীক্ষার প্রস্তুতি গাইড (CVAC 1,2 Constitution)।"
    )

    private fun jsonEscape(text: String): String =
        text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private fun buildSectionsJson(items: List<ConstitutionQaItem>): String =
        "[" + items.joinToString(",") { item ->
            """{"heading":"${jsonEscape(item.question)}","subheading":"পৃষ্ঠা ${item.page} • ${jsonEscape(item.section)}","body":"উত্তর: ${jsonEscape(item.answer)}"}"""
        } + "]"

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existingSubjects = dao.observeSubjects().first()
        if (existingSubjects.none { it.id == SUBJECT_ID }) {
            dao.insertSubject(subject)
        }

        val now = System.currentTimeMillis()
        val existingChapters = dao.observeAllChapters().first()
        val existingMaterials = dao.observeAllMaterials().first()
        val existingQuestions = dao.observeAllQuestions().first().map { it.id }.toSet()

        if (existingChapters.none { it.id == CHAPTER_1_ID }) {
            dao.insertChapter(
                ChapterEntity(
                    id = CHAPTER_1_ID,
                    subjectId = SUBJECT_ID,
                    number = 1,
                    title = "ভারতের সংবিধান (Indian Constitution) — প্রশ্নোত্তর ১–৫০",
                    overview = "১ থেকে ৫০ নম্বর পর্যন্ত গুরুত্বপূর্ণ প্রশ্নোত্তর সংকলন • পরীক্ষার প্রস্তুতি গাইড (৫ পৃষ্ঠা) • PDF File: $PDF_1_NAME",
                    sourcePdfName = PDF_1_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = now
                )
            )
        }
        if (existingChapters.none { it.id == CHAPTER_2_ID }) {
            dao.insertChapter(
                ChapterEntity(
                    id = CHAPTER_2_ID,
                    subjectId = SUBJECT_ID,
                    number = 2,
                    title = "ভারতের সংবিধান (Indian Constitution) — প্রশ্নোত্তর ৫১–১০০",
                    overview = "৫১ থেকে ১০০ নম্বর পর্যন্ত গুরুত্বপূর্ণ প্রশ্নোত্তর সংকলন • পরীক্ষার প্রস্তুতি গাইড (৫ পৃষ্ঠা) • PDF File: $PDF_2_NAME",
                    sourcePdfName = PDF_2_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = now
                )
            )
        }

        if (existingMaterials.none { it.id == MATERIAL_1_ID }) {
            dao.insertStudyMaterial(
                StudyMaterialEntity(
                    id = MATERIAL_1_ID,
                    chapterId = CHAPTER_1_ID,
                    title = "ভারতের সংবিধান — প্রশ্নোত্তর ১–৫০",
                    type = "DETAILED_NOTES",
                    originalLanguage = "bn",
                    summary = "New added PDF • CVAC 1,2 Constitution • ১ থেকে ৫০ নম্বর পর্যন্ত গুরুত্বপূর্ণ প্রশ্নোত্তর সংকলন (৫ পৃষ্ঠা)।",
                    sectionsJson = buildSectionsJson(IndianConstitutionPart1.items),
                    definitionsJson = "",
                    comparisonTableJson = "",
                    keyPointsJson = """[
                        "মৌলিক ধারণা ও প্রস্তাবনা (১–২০)।",
                        "সংবিধানের গঠন, উৎস ও তফসিল (২১–২৭)।",
                        "মৌলিক অধিকার (১২–৩৫ ধারা) ও নির্দেশমূলক নীতি (২৮–৩২)।",
                        "কেন্দ্র ও রাজ্য শাসনব্যবস্থা (৩৩–৩৮) ও বিচারব্যবস্থা, যুক্তরাষ্ট্রীয় সম্পর্ক ও বিশেষ ধারা (৩৯–৫০)।"
                    ]""",
                    revisionSummary = "PDF File: $PDF_1_NAME — ভারতের সংবিধান প্রশ্নোত্তর ১ থেকে ৫০।",
                    sourcePdfPath = PDF_1_URI,
                    sourcePdfName = PDF_1_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = now
                )
            )
        }
        if (existingMaterials.none { it.id == MATERIAL_2_ID }) {
            dao.insertStudyMaterial(
                StudyMaterialEntity(
                    id = MATERIAL_2_ID,
                    chapterId = CHAPTER_2_ID,
                    title = "ভারতের সংবিধান — প্রশ্নোত্তর ৫১–১০০",
                    type = "DETAILED_NOTES",
                    originalLanguage = "bn",
                    summary = "New added PDF • CVAC 1,2 Constitution • ৫১ থেকে ১০০ নম্বর পর্যন্ত গুরুত্বপূর্ণ প্রশ্নোত্তর সংকলন (৫ পৃষ্ঠা)।",
                    sectionsJson = buildSectionsJson(IndianConstitutionPart2.items),
                    definitionsJson = "",
                    comparisonTableJson = "",
                    keyPointsJson = """[
                        "সংবিধানের উৎস, নাগরিকত্ব ও মৌলিক অধিকার (৫১–৬৫)।",
                        "কেন্দ্র, সংসদ ও সাংবিধানিক পদাধিকারী (৬৬–৮২)।",
                        "বিচারব্যবস্থা, কমিশন ও গুরুত্বপূর্ণ সংশোধনী (৮৩–১০০)।"
                    ]""",
                    revisionSummary = "PDF File: $PDF_2_NAME — ভারতের সংবিধান প্রশ্নোত্তর ৫১ থেকে ১০০।",
                    sourcePdfPath = PDF_2_URI,
                    sourcePdfName = PDF_2_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = now
                )
            )
        }

        val toInsert = mutableListOf<QuestionEntity>()
        IndianConstitutionPart1.items.forEach { item ->
            val id = "q_cvac_const_${item.num}"
            if (id !in existingQuestions) {
                toInsert.add(
                    QuestionEntity(
                        id = id,
                        chapterId = CHAPTER_1_ID,
                        subjectId = SUBJECT_ID,
                        semesterId = SEMESTER_ID,
                        courseId = COURSE_ID,
                        questionText = item.question,
                        answerText = item.answer,
                        explanation = "ভারতের সংবিধান (১–৫০) • ${item.section} (পৃষ্ঠা ${item.page})",
                        type = "SHORT_ANSWER",
                        optionsJson = "[]",
                        correctOptionIndex = -1,
                        isImportant = true,
                        originalLanguage = "bn",
                        approvalStatus = "APPROVED",
                        createdAt = now - (item.num * 1000L)
                    )
                )
            }
        }
        IndianConstitutionPart2.items.forEach { item ->
            val id = "q_cvac_const_${item.num}"
            if (id !in existingQuestions) {
                toInsert.add(
                    QuestionEntity(
                        id = id,
                        chapterId = CHAPTER_2_ID,
                        subjectId = SUBJECT_ID,
                        semesterId = SEMESTER_ID,
                        courseId = COURSE_ID,
                        questionText = item.question,
                        answerText = item.answer,
                        explanation = "ভারতের সংবিধান (৫১–১০০) • ${item.section} (পৃষ্ঠা ${item.page})",
                        type = "SHORT_ANSWER",
                        optionsJson = "[]",
                        correctOptionIndex = -1,
                        isImportant = true,
                        originalLanguage = "bn",
                        approvalStatus = "APPROVED",
                        createdAt = now - (item.num * 1000L)
                    )
                )
            }
        }
        if (toInsert.isNotEmpty()) {
            dao.insertQuestions(toInsert)
        }
    }
}
