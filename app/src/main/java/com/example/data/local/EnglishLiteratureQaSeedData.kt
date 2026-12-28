package com.example.data.local

import kotlinx.coroutines.flow.first

/**
 * Original AEC-1 (English) PDF Q&A Study Guide:
 * "English Literature Q&A Study Guide" — Out of Business • The Child • I Have a Dream (Questions 1–60)
 * Source PDF preserved verbatim in assets/english_literature_qa_guide.pdf.
 */
object EnglishLiteratureQaSeedData {

    const val SUBJECT_ID = EnglishAec1SeedData.SUBJECT_ID // "sub_eng_aec1"
    const val SEMESTER_ID = EnglishAec1SeedData.SEMESTER_ID
    const val COURSE_ID = EnglishAec1SeedData.COURSE_ID
    const val CHAPTER_ID = "ch_aec1_7_eng_lit_qa"
    const val MATERIAL_ID = "mat_aec1_eng_lit_qa_pdf"
    const val PDF_ASSET_URI = "asset://english_literature_qa_guide.pdf"
    const val PDF_DISPLAY_NAME = "English_Literature_QA_Guide.pdf"

    private data class QaItem(
        val num: Int,
        val section: String,
        val page: Int,
        val question: String,
        val answer: String
    )

    private val qas: List<QaItem> = listOf(
        // Section I: Out of Business — by R. K. Narayan
        QaItem(1, "Section I: Out of Business — by R. K. Narayan", 1, "Who is the protagonist of the short story Out of Business?", "Rama Rao."),
        QaItem(2, "Section I: Out of Business — by R. K. Narayan", 1, "Rama Rao was the Malgudi agent of which company?", "A gramophone company."),
        QaItem(3, "Section I: Out of Business — by R. K. Narayan", 1, "Where did the gramophone company have its factory?", "Northern India."),
        QaItem(4, "Section I: Out of Business — by R. K. Narayan", 1, "What led to the crash of the bank in Lahore?", "Death of a Bombay financier."),
        QaItem(5, "Section I: Out of Business — by R. K. Narayan", 1, "What ultimately caused the gramophone company to fail?", "Death of a financier and ensuing bank crashes."),
        QaItem(6, "Section I: Out of Business — by R. K. Narayan", 1, "With whom did the Bombay financier's wife elope?", "The Bombay financier's cashier."),
        QaItem(7, "Section I: Out of Business — by R. K. Narayan", 1, "Where did Rama Rao shift with his family during the period of financial crisis?", "To a very small house behind the market."),
        QaItem(8, "Section I: Out of Business — by R. K. Narayan", 1, "What was their only source of income during the period of crisis?", "Rent from their bungalow."),
        QaItem(9, "Section I: Out of Business — by R. K. Narayan", 1, "Name the journal that consisted of crossword puzzles.", "The Captain."),
        QaItem(10, "Section I: Out of Business — by R. K. Narayan", 1, "Where did Rama Rao come across the journal?", "In the Jubilee Reading Room."),
        QaItem(11, "Section I: Out of Business — by R. K. Narayan", 1, "How did Mrs. Rao behave in difficult circumstances?", "Patient and economical."),
        QaItem(12, "Section I: Out of Business — by R. K. Narayan", 1, "What was the special offer the journal announced?", "18,000 rupees."),
        QaItem(13, "Section I: Out of Business — by R. K. Narayan", 1, "What did Rama Rao decide to do when he realized that he did not win?", "Committed suicide."),
        QaItem(14, "Section I: Out of Business — by R. K. Narayan", 2, "For which train did Rama Rao wait as he lay across the railway track?", "Train from Tiruchirappalli."),
        QaItem(15, "Section I: Out of Business — by R. K. Narayan", 2, "What did Rama Rao's wife inform him as he sat down to eat?", "Their tenants offered to buy their bungalow."),
        QaItem(16, "Section I: Out of Business — by R. K. Narayan", 2, "What measure of economy did Rama Rao's wife try first?", "Sent away the cook and the servant."),
        QaItem(17, "Section I: Out of Business — by R. K. Narayan", 2, "Where did Rama Rao's wife send the children for schooling after the crash?", "A free primary school."),
        QaItem(18, "Section I: Out of Business — by R. K. Narayan", 2, "Where did Rama Rao plan to go to seek his fortune with his 500 rupees?", "Madras."),
        QaItem(19, "Section I: Out of Business — by R. K. Narayan", 2, "Who wrote Out of Business?", "R. K. Narayan."),
        QaItem(20, "Section I: Out of Business — by R. K. Narayan", 2, "What kind of puzzle did Rama Rao attempt?", "Crossword puzzle."),
        // Section II: The Child — by Munshi Premchand
        QaItem(21, "Section II: The Child — by Munshi Premchand", 2, "Who is the protagonist of the short story The Child?", "Gangu."),
        QaItem(22, "Section II: The Child — by Munshi Premchand", 2, "Who wrote the short story The Child?", "Munshi Premchand."),
        QaItem(23, "Section II: The Child — by Munshi Premchand", 2, "Who is Gangu?", "A servant in the narrator's house."),
        QaItem(24, "Section II: The Child — by Munshi Premchand", 2, "What was Gangu's caste?", "Brahmin."),
        QaItem(25, "Section II: The Child — by Munshi Premchand", 2, "In which languages is Premchand best known for writing?", "Hindi and Urdu."),
        QaItem(26, "Section II: The Child — by Munshi Premchand", 2, "What does syce mean in the story?", "A person in charge of horses."),
        QaItem(27, "Section II: The Child — by Munshi Premchand", 2, "What was the reason for Gangu's unsolicited visit to his master?", "He wanted to leave his work."),
        QaItem(28, "Section II: The Child — by Munshi Premchand", 3, "Why did Gangu want to leave his work in the master's house?", "He did not want people to raise their finger at his master on his account."),
        QaItem(29, "Section II: The Child — by Munshi Premchand", 3, "Whom did Gangu decide to marry?", "Gomti Devi."),
        QaItem(30, "Section II: The Child — by Munshi Premchand", 3, "Who was expelled from the widow's home?", "Gomti Devi."),
        QaItem(31, "Section II: The Child — by Munshi Premchand", 3, "How did Gangu earn his living after leaving the narrator's house?", "As a hawker."),
        QaItem(32, "Section II: The Child — by Munshi Premchand", 3, "Why did Gomti leave Gangu?", "She feared social judgment about her pregnancy."),
        QaItem(33, "Section II: The Child — by Munshi Premchand", 3, "Where did the narrator go for a month on business after his meeting with Gangu?", "Nainital."),
        QaItem(34, "Section II: The Child — by Munshi Premchand", 3, "From which city did Gangu return with the baby?", "Lucknow."),
        QaItem(35, "Section II: The Child — by Munshi Premchand", 3, "Where did Gangu find Gomti?", "In a women's hospital in Lucknow."),
        QaItem(36, "Section II: The Child — by Munshi Premchand", 3, "How many months after Gangu's marriage was the child born approximately?", "Approximately six months."),
        QaItem(37, "Section II: The Child — by Munshi Premchand", 3, "Whom did Gangu regard as God's gift?", "The child."),
        QaItem(38, "Section II: The Child — by Munshi Premchand", 3, "What does the narrator's affectionate embrace of the baby reveal?", "His moral transformation and respect for Gangu."),
        QaItem(39, "Section II: The Child — by Munshi Premchand", 3, "What happened after the widow's home arranged Gomti's marriage twice?", "She returned after about a week each time."),
        QaItem(40, "Section II: The Child — by Munshi Premchand", 3, "Where had Gomti taken a room after being expelled from the widow's home?", "In a small mohalla."),
        // Section III: I Have a Dream — by Martin Luther King Jr.
        QaItem(41, "Section III: I Have a Dream — by Martin Luther King Jr.", 3, "Who delivered the speech I Have a Dream?", "Martin Luther King Jr."),
        QaItem(42, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "When did King deliver the speech I Have a Dream?", "August 28, 1963."),
        QaItem(43, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "Who is referred to as a great American in the speech?", "Abraham Lincoln."),
        QaItem(44, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "From where did King deliver the speech?", "Steps of the Lincoln Memorial in Washington, D.C."),
        QaItem(45, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "In what condition did the Negro live when King delivered the speech?", "Poverty and exile."),
        QaItem(46, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "America has given the Negro people a bad check which has come back marked...", "Insufficient funds."),
        QaItem(47, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "What does momentous mean in the speech?", "Of great significance."),
        QaItem(48, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "What is the principal demand of the speech?", "Racial equality and civil rights."),
        QaItem(49, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "Which method of protest does King recommend for the civil rights movement?", "Non-violent protest."),
        QaItem(50, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "During which event was the speech delivered?", "March on Washington."),
        QaItem(51, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "According to King, the protesting Americans have been veterans of...", "Creative suffering."),
        QaItem(52, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "Which phrase does King repeat in the speech?", "I have a dream."),
        QaItem(53, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "How does King dream his children to be judged?", "The content of their character."),
        QaItem(54, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "Who issued the Emancipation Proclamation?", "Abraham Lincoln."),
        QaItem(55, "Section III: I Have a Dream — by Martin Luther King Jr.", 4, "King says we refuse to believe that the bank of justice is...", "Bankrupt."),
        QaItem(56, "Section III: I Have a Dream — by Martin Luther King Jr.", 5, "How should the struggle be conducted according to King?", "High plane of dignity and discipline."),
        QaItem(57, "Section III: I Have a Dream — by Martin Luther King Jr.", 5, "What is meant by let freedom ring?", "Spread freedom throughout America."),
        QaItem(58, "Section III: I Have a Dream — by Martin Luther King Jr.", 5, "King dreams that sons of former slaves and slave owners will sit together at...", "The table of brotherhood."),
        QaItem(59, "Section III: I Have a Dream — by Martin Luther King Jr.", 5, "What does King want to hew out of the mountain of despair?", "Stone of hope."),
        QaItem(60, "Section III: I Have a Dream — by Martin Luther King Jr.", 5, "What are the words of the Negro spiritual at the end of the speech?", "Free at last, free at last, thank God Almighty, we are free at last.")
    )

    private fun jsonEscape(text: String): String =
        text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private fun buildSectionsJson(): String =
        "[" + qas.joinToString(",") { item ->
            """{"heading":"${item.num}. ${jsonEscape(item.question)}","subheading":"Page ${item.page} • ${jsonEscape(item.section)}","body":"Answer: ${jsonEscape(item.answer)}"}"""
        } + "]"

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existingChapters = dao.observeAllChapters().first()
        if (existingChapters.none { it.id == CHAPTER_ID }) {
            dao.insertChapter(
                ChapterEntity(
                    id = CHAPTER_ID,
                    subjectId = SUBJECT_ID,
                    number = 7,
                    title = "English Literature Q&A Study Guide (60 Q&As PDF)",
                    overview = "Out of Business (R. K. Narayan) • The Child (Munshi Premchand) • I Have a Dream (Martin Luther King Jr.) • Questions 1–60 • PDF File: $PDF_DISPLAY_NAME",
                    sourcePdfName = PDF_DISPLAY_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val existingMaterials = dao.observeAllMaterials().first()
        if (existingMaterials.none { it.id == MATERIAL_ID }) {
            dao.insertStudyMaterial(
                StudyMaterialEntity(
                    id = MATERIAL_ID,
                    chapterId = CHAPTER_ID,
                    title = "English Literature Q&A Study Guide",
                    type = "DETAILED_NOTES",
                    originalLanguage = "en",
                    summary = "New added PDF • AEC1 (English) • 60 Questions & Answers (5 pages) covering Out of Business, The Child, and I Have a Dream.",
                    sectionsJson = buildSectionsJson(),
                    definitionsJson = "",
                    comparisonTableJson = "",
                    keyPointsJson = """[
                        "Section I: Out of Business by R. K. Narayan (Questions 1–20).",
                        "Section II: The Child by Munshi Premchand (Questions 21–40).",
                        "Section III: I Have a Dream by Martin Luther King Jr. (Questions 41–60).",
                        "PDF File: English_Literature_QA_Guide.pdf (5 pages, 60 Q&As)."
                    ]""",
                    revisionSummary = "PDF File: $PDF_DISPLAY_NAME — Complete 5-page Q&A study guide (Questions 1–60).",
                    sourcePdfPath = PDF_ASSET_URI,
                    sourcePdfName = PDF_DISPLAY_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val existingQuestions = dao.observeAllQuestions().first().map { it.id }.toSet()
        val now = System.currentTimeMillis()
        val missingQuestions = qas.filter { "q_aec1_elqa_${it.num}" !in existingQuestions }.map { item ->
            QuestionEntity(
                id = "q_aec1_elqa_${item.num}",
                chapterId = CHAPTER_ID,
                subjectId = SUBJECT_ID,
                semesterId = SEMESTER_ID,
                courseId = COURSE_ID,
                questionText = "${item.num}. ${item.question}",
                answerText = item.answer,
                explanation = "Source: English Literature Q&A Study Guide — ${item.section} (Page ${item.page})",
                type = "SHORT_ANSWER",
                optionsJson = "[]",
                correctOptionIndex = -1,
                isImportant = true,
                originalLanguage = "en",
                approvalStatus = "APPROVED",
                createdAt = now - (item.num * 1000L)
            )
        }
        if (missingQuestions.isNotEmpty()) {
            dao.insertQuestions(missingQuestions)
        }
    }
}
