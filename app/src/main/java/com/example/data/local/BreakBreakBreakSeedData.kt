package com.example.data.local

import kotlinx.coroutines.flow.first

/**
 * Original AEC-1 (English) PDF Practice Paper:
 * "Break, Break, Break" — Alfred Lord Tennyson (50 MCQs + Full Answer Key)
 * Source PDF preserved verbatim in assets/break_break_break_mcqs.pdf.
 */
object BreakBreakBreakSeedData {

    const val SUBJECT_ID = EnglishAec1SeedData.SUBJECT_ID // "sub_eng_aec1"
    const val SEMESTER_ID = EnglishAec1SeedData.SEMESTER_ID
    const val COURSE_ID = EnglishAec1SeedData.COURSE_ID
    const val CHAPTER_ID = "ch_aec1_6_break"
    const val MATERIAL_ID = "mat_aec1_break_pdf"
    const val MOCK_TEST_ID = "test_aec1_bbb_50"
    const val PDF_ASSET_URI = "asset://break_break_break_mcqs.pdf"
    const val PDF_DISPLAY_NAME = "Break_Break_Break_MCQs_with_Answers.pdf"

    private data class McqItem(
        val num: Int,
        val question: String,
        val options: List<String>,
        val correctIndex: Int // 0=A, 1=B, 2=C, 3=D
    )

    // Verbatim 50 MCQs and verified Page-7 Answer Key
    private val mcqs: List<McqItem> = listOf(
        McqItem(1, "Who wrote the poem “Break, Break, Break”?", listOf("William Wordsworth", "Alfred Lord Tennyson", "S. T. Coleridge", "John Keats"), 1),
        McqItem(2, "In which year was the poem first published?", listOf("1834", "1842", "1850", "1865"), 1),
        McqItem(3, "What is the central theme of the poem?", listOf("Love and romance", "Grief and loss", "Nature's beauty", "Heroic deeds"), 1),
        McqItem(4, "To whom is the poem dedicated?", listOf("Tennyson's father", "Arthur Hallam", "Emily Sellwood", "Robert Browning"), 1),
        McqItem(5, "Which event deeply influenced the poem?", listOf("The Napoleonic Wars", "The Industrial Revolution", "The death of Arthur Hallam", "The Crimean War"), 2),
        McqItem(6, "In which collection did the poem first appear?", listOf("Poems by Two Brothers", "Poems, Chiefly Lyrical", "Poems (1842)", "In Memoriam A.H.H."), 2),
        McqItem(7, "What is the best description of the poem's form?", listOf("Sonnet", "Ballad", "Epic", "Lyric poem"), 3),
        McqItem(8, "How many stanzas are there in the poem?", listOf("Two", "Three", "Four", "Five"), 2),
        McqItem(9, "What is the rhyme scheme of each stanza?", listOf("ABAB", "ABCB", "AABB", "ABBA"), 1),
        McqItem(10, "Which personal loss is reflected in Tennyson's poem?", listOf("His illness", "The death of Arthur Hallam", "His marriage", "His travels"), 1),
        McqItem(11, "What kind of imagery is most prominent in the poem?", listOf("Urban imagery", "Natural imagery", "Religious imagery", "Mythological imagery"), 1),
        McqItem(12, "Which body of water is addressed in the poem?", listOf("The River Thames", "The North Sea", "The Sea of Galilee", "The English Channel"), 1),
        McqItem(13, "Which poet is identified in the source material as a major influence on Tennyson?", listOf("Percy Bysshe Shelley", "John Keats", "Lord Byron", "William Wordsworth"), 3),
        McqItem(14, "In which year did Arthur Hallam die?", listOf("1831", "1832", "1833", "1834"), 2),
        McqItem(15, "What do the fisherman's boy and the sailor lad represent?", listOf("Wealth and prosperity", "The innocence and carefree happiness of youth", "Tennyson's childhood friends", "The passing of time"), 1),
        McqItem(16, "To which literary period did Alfred Lord Tennyson belong?", listOf("Romantic", "Victorian", "Modernist", "Elizabethan"), 1),
        McqItem(17, "What is the dominant tone of the poem?", listOf("Joyful", "Nostalgic", "Melancholic", "Angry"), 2),
        McqItem(18, "Where is the poem mainly set?", listOf("A bustling city", "A quiet village", "A seashore", "A dense forest"), 2),
        McqItem(19, "Which relationship deeply affected Tennyson's writing of the poem?", listOf("His relationship with his brother", "His friendship with Arthur Hallam", "His marriage", "His rivalry with other poets"), 1),
        McqItem(20, "What emotional experience does the poem express?", listOf("Falling in love", "The joy of nature", "The sorrow of loss", "The thrill of adventure"), 2),
        McqItem(21, "What is the setting in the opening lines?", listOf("A forest", "A riverbank", "The sea", "A mountain peak"), 2),
        McqItem(22, "Whom does the speaker address?", listOf("The sky", "The sea", "The moon", "The sun"), 1),
        McqItem(23, "What feeling does the speaker express when he says his tongue cannot utter his thoughts?", listOf("Happiness", "Frustration", "Excitement", "Indifference"), 1),
        McqItem(24, "Who plays with his sister?", listOf("The poet's brother", "The fisherman's boy", "The sailor's son", "The shepherd's child"), 1),
        McqItem(25, "What is the sailor lad doing?", listOf("Swimming", "Sailing", "Singing in his boat", "Fishing"), 2),
        McqItem(26, "Which device is created by the repeated word “break”?", listOf("Simile", "Metaphor", "Alliteration", "Repetition"), 3),
        McqItem(27, "What does the repetition of “break” mainly suggest?", listOf("The beauty of nature", "The poet's inner turmoil and grief", "The excitement of the sea", "The calmness of the beach"), 1),
        McqItem(28, "How does the imagery contribute to the poem's mood?", listOf("It creates a joyful atmosphere", "It evokes melancholy", "It creates excitement", "It produces indifference"), 1),
        McqItem(29, "What does the poet envy in the fisherman's boy and sailor lad?", listOf("Their wealth", "Their carefree happiness", "Their wisdom", "Their courage"), 1),
        McqItem(30, "What does the coldness of the stones suggest?", listOf("The poet's sense of loss and grief", "Warm human relationships", "The excitement of life", "The passage of time"), 0),
        McqItem(31, "Which figure of speech is commonly identified in “On thy cold gray stones, O Sea!”?", listOf("Simile", "Personification", "Hyperbole", "Onomatopoeia"), 1),
        McqItem(32, "What contrast is created by the fisherman's boy and sailor lad?", listOf("Happiness and carefree life versus the poet's grief", "Anger versus frustration", "Silence versus stillness", "Wealth versus power"), 0),
        McqItem(33, "What does the poet struggle to do?", listOf("Play with the fisherman's boy", "Sing like the sailor lad", "Express his thoughts", "Climb the rocks"), 2),
        McqItem(34, "What natural feature is prominent throughout the poem?", listOf("A mountain", "A river", "The sea", "A forest"), 2),
        McqItem(35, "Which line most clearly expresses the speaker's longing?", listOf("\"Break, break, break\"", "\"On thy cold gray stones, O Sea!\"", "\"And I would that my tongue could utter\"", "\"O, well for the fisherman's boy\""), 2),
        McqItem(36, "What is the primary mood of the poem?", listOf("Joyful", "Mournful", "Angry", "Indifferent"), 1),
        McqItem(37, "What does the sea symbolize in the poem?", listOf("The poet's anger", "The poet's grief", "The poet's joy", "The poet's love"), 1),
        McqItem(38, "How does the poet feel about the passing of time?", listOf("Indifferent", "Angry", "Melancholic", "Excited"), 2),
        McqItem(39, "What is the effect of repeating “break”?", listOf("It creates joy", "It emphasizes the poet's despair", "It makes the poem confusing", "It highlights natural beauty"), 1),
        McqItem(40, "What is the main contrast in the poem?", listOf("The poet's sadness and the carefree life of others", "The poet's joy and the sea's violence", "The poet's anger and children's happiness", "Nature's beauty and human ugliness"), 0),
        McqItem(41, "What does the poet wish he could do?", listOf("Become wealthy", "Express his thoughts", "Travel the world", "Climb mountains"), 1),
        McqItem(42, "What does “crags” mean?", listOf("Small stones", "Steep, rugged cliffs", "Calm waves", "Sandy beaches"), 1),
        McqItem(43, "What does “haven” mean?", listOf("A storm", "A safe place or harbour", "A mountain", "A ship"), 1),
        McqItem(44, "What does “stately” mean?", listOf("Ordinary", "Majestic or impressive", "Related to government", "Small"), 1),
        McqItem(45, "Where are the stately ships going?", listOf("To their haven under the hill", "To the top of the crags", "Across the hill", "Into a forest"), 0),
        McqItem(46, "What does “vanish'd hand” refer to?", listOf("A ghost", "The hand of a lost loved one", "The poet's imagination", "A fleeting moment"), 1),
        McqItem(47, "Whose voice is described as “still”?", listOf("The fisherman's boy's voice", "The voice of the poet's dead friend", "The sailor lad's voice", "The poet's mother's voice"), 1),
        McqItem(48, "What does “still” mean in “the sound of a voice that is still”?", listOf("Quiet or silent", "Continuing", "Moving", "Restless"), 0),
        McqItem(49, "What does the phrase “the tender grace of a day that is dead” suggest?", listOf("The gentle beauty of a lost moment in time", "The harshness of the sea", "The power of nature", "The coming of a new day"), 0),
        McqItem(50, "What is the final message of the poem?", listOf("Nature always brings joy", "The past can never be brought back", "The sea is dangerous", "Youth lasts forever"), 1)
    )

    private fun jsonEscape(text: String): String =
        text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private fun buildSectionsJson(): String {
        val letters = listOf("A", "B", "C", "D")
        val items = mcqs.map { item ->
            val optsFormatted = item.options.mapIndexed { idx, opt -> "${letters[idx]}) $opt" }.joinToString("\n")
            val ansLetter = letters[item.correctIndex]
            val ansText = item.options[item.correctIndex]
            val pageNum = when {
                item.num <= 7 -> 1
                item.num <= 16 -> 2
                item.num <= 25 -> 3
                item.num <= 34 -> 4
                item.num <= 43 -> 5
                else -> 6
            }
            val body = "$optsFormatted\n\nAnswer: $ansLetter) $ansText"
            """{"heading":"${item.num}. ${jsonEscape(item.question)}","subheading":"Page $pageNum • Section A — MCQ","body":"${jsonEscape(body)}"}"""
        }
        val answerGrid = mcqs.chunked(5).joinToString("\n") { chunk ->
            chunk.joinToString("   |   ") { "${it.num}. ${letters[it.correctIndex]}" }
        }
        val answerSection = """{"heading":"Answer Key (Break, Break, Break)","subheading":"Page 7 • Official Answer Key","body":"${jsonEscape(answerGrid)}"}"""
        return "[" + (items + answerSection).joinToString(",") + "]"
    }

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existingChapters = dao.observeAllChapters().first()
        if (existingChapters.none { it.id == CHAPTER_ID }) {
            dao.insertChapter(
                ChapterEntity(
                    id = CHAPTER_ID,
                    subjectId = SUBJECT_ID,
                    number = 6,
                    title = "Break, Break, Break — Alfred Lord Tennyson (50 MCQs PDF)",
                    overview = "Poet: Alfred Lord Tennyson • Total Questions: 50 • Full Marks: 50 • Complete MCQ Practice Paper with Answer Key • PDF File: $PDF_DISPLAY_NAME",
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
                    title = "Break, Break, Break — MCQ Question Paper with Answer Key",
                    type = "DETAILED_NOTES",
                    originalLanguage = "en",
                    summary = "New added PDF • AEC1 (English) • 50 MCQs with full verified Answer Key (7 pages) on Alfred Lord Tennyson's lyric poem “Break, Break, Break”.",
                    sectionsJson = buildSectionsJson(),
                    definitionsJson = """[
                        {"term":"Crags","definition":"Steep, rugged cliffs."},
                        {"term":"Haven","definition":"A safe place or harbour."},
                        {"term":"Stately","definition":"Majestic or impressive."},
                        {"term":"Still (in the poem)","definition":"Quiet or silent — referring to Arthur Hallam's voice."}
                    ]""",
                    comparisonTableJson = "",
                    keyPointsJson = """[
                        "Poet: Alfred Lord Tennyson (Victorian period).",
                        "First published in Poems (1842); dedicated to Arthur Hallam (died 1833).",
                        "Form: 4-stanza lyric poem with ABCB rhyme scheme.",
                        "Central theme: grief, loss, and contrast between carefree youth and sorrow.",
                        "PDF File: Break_Break_Break_MCQs_with_Answers.pdf (50 MCQs + Page 7 Answer Key)."
                    ]""",
                    revisionSummary = "PDF File: $PDF_DISPLAY_NAME — Complete 7-page MCQ paper (50 questions, 50 marks) with verified answer key.",
                    sourcePdfPath = PDF_ASSET_URI,
                    sourcePdfName = PDF_DISPLAY_NAME,
                    approvalStatus = "APPROVED",
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val existingQuestions = dao.observeAllQuestions().first().map { it.id }.toSet()
        val letters = listOf("A", "B", "C", "D")
        val now = System.currentTimeMillis()
        val missingQuestions = mcqs.filter { "q_aec1_bbb_${it.num}" !in existingQuestions }.map { item ->
            val optsJson = "[" + item.options.joinToString(",") { "\"${jsonEscape(it)}\"" } + "]"
            val ansLetter = letters[item.correctIndex]
            val ansText = item.options[item.correctIndex]
            QuestionEntity(
                id = "q_aec1_bbb_${item.num}",
                chapterId = CHAPTER_ID,
                subjectId = SUBJECT_ID,
                semesterId = SEMESTER_ID,
                courseId = COURSE_ID,
                questionText = "${item.num}. ${item.question}",
                answerText = "$ansLetter) $ansText",
                explanation = "Source: Break, Break, Break — MCQ Practice Paper (Answer Key: ${item.num}. $ansLetter)",
                type = "MCQ",
                optionsJson = optsJson,
                correctOptionIndex = item.correctIndex,
                isImportant = item.num <= 10 || item.num in listOf(14, 26, 31, 42, 43, 44, 48, 50),
                originalLanguage = "en",
                approvalStatus = "APPROVED",
                createdAt = now - (item.num * 1000L)
            )
        }
        if (missingQuestions.isNotEmpty()) {
            dao.insertQuestions(missingQuestions)
        }

        val existingTests = dao.observeAllMockTests().first()
        if (existingTests.none { it.id == MOCK_TEST_ID }) {
            val qIdsJson = "[" + mcqs.joinToString(",") { "\"q_aec1_bbb_${it.num}\"" } + "]"
            dao.insertMockTest(
                MockTestEntity(
                    id = MOCK_TEST_ID,
                    title = "AEC1: Break, Break, Break — 50 MCQ Practice Paper",
                    description = "Full Marks: 50 • Total Questions: 50 • Alfred Lord Tennyson's lyric poem practice test from Break_Break_Break_MCQs_with_Answers.pdf.",
                    scope = "CHAPTER",
                    courseId = COURSE_ID,
                    semesterId = SEMESTER_ID,
                    subjectId = SUBJECT_ID,
                    chapterId = CHAPTER_ID,
                    durationMinutes = 40,
                    totalMarks = 50,
                    questionIdsJson = qIdsJson
                )
            )
        }
    }
}
