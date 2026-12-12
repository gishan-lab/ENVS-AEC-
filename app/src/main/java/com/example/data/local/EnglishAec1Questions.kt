package com.example.data.local

/**
 * Complete 80 verified Questions & Answers for AEC1 (English):
 * - 25 Main Model Paper MCQs (Part 3, Section I)
 * - 25 Bonus "Trap-Buster" Corrected MCQs (Part 3, Section II)
 * - 25 Very Short Answer Questions (2 Marks each, Part 4, Section A)
 * - 5 Analytical Short Answer Questions (5 Marks each, Part 4, Section B)
 */
object EnglishAec1Questions {

    private const val SUBJECT_ID = "sub_eng_aec1"
    private const val SEMESTER_ID = "sem_cu_ba_1"
    private const val COURSE_ID = "course_ba"

    private fun q(
        id: String,
        chapterId: String,
        questionText: String,
        answerText: String,
        explanation: String,
        type: String,
        optionsJson: String = "[]",
        correctOptionIndex: Int = -1,
        isImportant: Boolean = false
    ) = QuestionEntity(
        id = id,
        chapterId = chapterId,
        subjectId = SUBJECT_ID,
        semesterId = SEMESTER_ID,
        courseId = COURSE_ID,
        questionText = questionText,
        answerText = answerText,
        explanation = explanation,
        type = type,
        optionsJson = optionsJson,
        correctOptionIndex = correctOptionIndex,
        isImportant = isImportant,
        originalLanguage = "en",
        approvalStatus = "APPROVED"
    )

    val all: List<QuestionEntity> = listOf(
        // ==================== UNIT 1A: Afterwards (Thomas Hardy) ====================
        q(
            id = "q_aec1_m_1",
            chapterId = "ch_aec1_1",
            questionText = "Q1 (Model Paper). In which volume and year was Thomas Hardy's poem \"Afterwards\" first published?",
            answerText = "(c) Moments of Vision and Miscellaneous Verses (1917)",
            explanation = "Published in November 1917 when Hardy was 77.",
            type = "MCQ",
            optionsJson = """["Wessex Poems (1898)","Satires of Circumstance (1914)","Moments of Vision and Miscellaneous Verses (1917)","Late Lyrics and Earlier (1922)"]""",
            correctOptionIndex = 2,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_2",
            chapterId = "ch_aec1_1",
            questionText = "Q2 (Model Paper). What does the word \"postern\" mean in the opening line, \"When the Present has latched its postern behind my tremulous stay\"?",
            answerText = "(a) A back door or side entrance",
            explanation = "In context, \"postern\" means a back door or side entrance closing behind the speaker's fragile life.",
            type = "MCQ",
            optionsJson = """["A back door or side entrance","A front window","A garden fence","A stone wall"]""",
            correctOptionIndex = 0
        ),
        q(
            id = "q_aec1_m_3",
            chapterId = "ch_aec1_1",
            questionText = "Q3 (Model Paper). Which nocturnal animal travels \"furtively over the lawn\" in the third stanza of \"Afterwards\"?",
            answerText = "(c) A hedgehog",
            explanation = "The hedgehog moves stealthily across the lawn during a warm, mothy night.",
            type = "MCQ",
            optionsJson = """["A dewfall-hawk","A moth","A hedgehog","A squirrel"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_m_4",
            chapterId = "ch_aec1_1",
            questionText = "Q4 (Model Paper). How does the poet wish to be remembered in the fourth stanza when his neighbours stand watching \"the full-starred heavens that winter sees\"?",
            answerText = "(d) As one who had an eye for natural mysteries",
            explanation = "\"He was one who had an eye for such mysteries\".",
            type = "MCQ",
            optionsJson = """["As a protector of small woodland creatures","As one who admired spring foliage","As a frequent churchgoer","As one who had an eye for natural mysteries"]""",
            correctOptionIndex = 3,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_5",
            chapterId = "ch_aec1_1",
            questionText = "Q5 (Model Paper). What does \"my bell of quittance\" refer to in the final stanza of \"Afterwards\"?",
            answerText = "(b) The church bell rung for a funeral",
            explanation = "\"Bell of quittance\" denotes the funeral bell signaling a person's departure from life.",
            type = "MCQ",
            optionsJson = """["A bell welcoming the new year","The church bell rung for a funeral","A clock striking midnight","A morning alarm bell"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_1",
            chapterId = "ch_aec1_1",
            questionText = "Q1 (Trap-Buster). Which season is described in the first stanza of \"Afterwards\"?",
            answerText = "(c) Spring (May)",
            explanation = "The opening stanza depicts \"the May month\" flapping its glad green leaves.",
            type = "MCQ",
            optionsJson = """["Winter","Summer","Spring (May)","Autumn"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_tb_2",
            chapterId = "ch_aec1_1",
            questionText = "Q2 (Trap-Buster). \"Like an eyelid's soundless blink\" is an example of which literary device?",
            answerText = "(b) Simile",
            explanation = "Uses \"like\" to compare the hawk's silent dusk movement to an eyelid's blink.",
            type = "MCQ",
            optionsJson = """["Metaphor","Simile","Oxymoron","Synecdoche"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_tb_3",
            chapterId = "ch_aec1_1",
            questionText = "Q3 (Trap-Buster). What does \"pass\" mean in \"If I pass during some nocturnal blackness, mothy and warm\"?",
            answerText = "(b) To die",
            explanation = "Used as a gentle euphemism for passing away.",
            type = "MCQ",
            optionsJson = """["To walk across","To die","To spend time","To forget"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_4",
            chapterId = "ch_aec1_1",
            questionText = "Q4 (Trap-Buster). Which creature appears in the second stanza, and what season is depicted in the third stanza?",
            answerText = "(b) Dewfall-hawk; summer",
            explanation = "The dewfall-hawk appears at dusk in Stanza 2, and a warm, mothy night in Stanza 3 evokes summer.",
            type = "MCQ",
            optionsJson = """["Hedgehog; winter","Dewfall-hawk; summer","Dewfall-hawk; winter","Hedgehog; spring"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_5",
            chapterId = "ch_aec1_1",
            questionText = "Q5 (Trap-Buster). What causes the funeral bell's sound to seem \"as they were a new bell's boom\"?",
            answerText = "(c) A crossing breeze cuts a pause in its outrollings before they rise again",
            explanation = "Wind interrupts and resumes the peal of the single funeral bell.",
            type = "MCQ",
            optionsJson = """["A second church bell begins ringing","The bell marks the beginning of a new year","A crossing breeze cuts a pause in its outrollings before they rise again","Neighbours ring their doorbells"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_saq_1",
            chapterId = "ch_aec1_1",
            questionText = "SAQ 1 (2 Marks). What does the opening clause \"When the Present has latched its postern behind my tremulous stay\" signify?",
            answerText = "It metaphorically denotes the speaker's death—when the Present closes its back door (\"postern\") behind his brief, fragile earthly life (\"tremulous stay\").",
            explanation = "Model Question Paper II, Section A — Unit 1A: Afterwards.",
            type = "SHORT",
            isImportant = true
        ),
        q(
            id = "q_aec1_saq_2",
            chapterId = "ch_aec1_1",
            questionText = "SAQ 2 (2 Marks). To what two things does Hardy compare the May leaves in the first stanza?",
            answerText = "He compares the glad green leaves of May to fluttering \"wings\" and to \"delicate-filmed... new-spun silk\".",
            explanation = "Model Question Paper II, Section A — Stanza 1 imagery.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_3",
            chapterId = "ch_aec1_1",
            questionText = "SAQ 3 (2 Marks). What is the \"dewfall-hawk\", and where does it alight in the second stanza?",
            answerText = "The \"dewfall-hawk\" is a night-hawk active at dusk; it silently descends to settle upon a \"wind-warped upland thorn\" bush.",
            explanation = "Model Question Paper II, Section A — Stanza 2.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_4",
            chapterId = "ch_aec1_1",
            questionText = "SAQ 4 (2 Marks). How did the speaker behave toward \"innocent creatures\" like the hedgehog during his lifetime?",
            answerText = "He strove to see that innocent creatures like the hedgehog came to no harm, though he felt he could do little for them before dying.",
            explanation = "Model Question Paper II, Section A — Stanza 3.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_5",
            chapterId = "ch_aec1_1",
            questionText = "SAQ 5 (2 Marks). Why does the funeral bell sound \"as they were a new bell's boom\" in the final stanza?",
            answerText = "A crossing breeze cuts a pause in the bell's outrollings before the sound rises again, making the resumed peal sound like a new bell's boom.",
            explanation = "Model Question Paper II, Section A — Stanza 5.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_laq_1",
            chapterId = "ch_aec1_1",
            questionText = "Analytical SAQ (5 Marks). How does Thomas Hardy use seasonal and diurnal (time-of-day) imagery across the five stanzas of \"Afterwards\" to reflect on death and remembrance?",
            answerText = "Hardy structures \"Afterwards\" around a cycle of seasons and hours—a May spring of silky green leaves, a twilight dusk with the silent dewfall-hawk, a warm, mothy night with the furtive hedgehog, a starry winter night, and a gloomy funeral hour. By imagining his death across every turn of nature's clock, Hardy contrasts human mortality (\"stilled at last\") with nature's ongoing vitality, hoping neighbours remember him not for fame, but as a gentle, attentive observer of small natural wonders.",
            explanation = "Model Question Paper II, Section B — 5 Marks Analytical Answer.",
            type = "LONG",
            isImportant = true
        ),

        // ==================== UNIT 1B: Where the Mind is Without Fear (Rabindranath Tagore) ====================
        q(
            id = "q_aec1_m_6",
            chapterId = "ch_aec1_2",
            questionText = "Q6 (Model Paper). Tagore's \"Where the Mind is Without Fear\" appeared as Poem 35 in the English Gitanjali (1912), translated from which earlier Bengali collection?",
            answerText = "(b) Naibedya (1901)",
            explanation = "Composed originally in Bengali (\"Prarthana\" / \"Chitto Jetha Bhoyshunyo\") and published in Naibedya in 1901.",
            type = "MCQ",
            optionsJson = """["Kheya (1906)","Naibedya (1901)","Gitimalya (1914)","Balaka (1916)"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_7",
            chapterId = "ch_aec1_2",
            questionText = "Q7 (Model Paper). What do \"narrow domestic walls\" represent in Tagore's poem?",
            answerText = "(c) Social divisions of caste, creed, and prejudice",
            explanation = "Sectarian barriers that divide humanity into fragments.",
            type = "MCQ",
            optionsJson = """["Physical fences around private homes","National border fortifications","Social divisions of caste, creed, and prejudice","Prison walls built by colonial rulers"]""",
            correctOptionIndex = 2,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_8",
            chapterId = "ch_aec1_2",
            questionText = "Q8 (Model Paper). Which figure of speech is used in \"Where tireless striving stretches its arms towards perfection\"?",
            answerText = "(d) Personification",
            explanation = "Abstract \"striving\" is given human arms stretching toward perfection.",
            type = "MCQ",
            optionsJson = """["Simile","Oxymoron","Irony","Personification"]""",
            correctOptionIndex = 3
        ),
        q(
            id = "q_aec1_m_9",
            chapterId = "ch_aec1_2",
            questionText = "Q9 (Model Paper). According to Tagore, what threatens to swallow \"the clear stream of reason\"?",
            answerText = "(b) The dreary desert sand of dead habit",
            explanation = "Outdated customs and blind superstitions that choke rational thought.",
            type = "MCQ",
            optionsJson = """["The ocean of ignorance","The dreary desert sand of dead habit","The whirlwinds of revolt","The shadows of fear"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_m_10",
            chapterId = "ch_aec1_2",
            questionText = "Q10 (Model Paper). To whom does Tagore refer with the words \"thee\" and \"my Father\" in the closing two lines?",
            answerText = "(a) God / the Almighty",
            explanation = "The poem is framed as a patriotic prayer addressed to God.",
            type = "MCQ",
            optionsJson = """["God / the Almighty","A political leader","His own biological father","The British monarch"]""",
            correctOptionIndex = 0
        ),
        q(
            id = "q_aec1_tb_6",
            chapterId = "ch_aec1_2",
            questionText = "Q6 (Trap-Buster). How many subordinate clauses and main clauses form \"Where the Mind is Without Fear\"?",
            answerText = "(a) Seven subordinate clauses and one main clause",
            explanation = "Seven \"Where...\" clauses lead into the single closing prayer clause.",
            type = "MCQ",
            optionsJson = """["Seven subordinate clauses and one main clause","Seven main clauses and one subordinate clause","Six subordinate clauses and two main clauses","Eight independent sentences"]""",
            correctOptionIndex = 0,
            isImportant = true
        ),
        q(
            id = "q_aec1_tb_7",
            chapterId = "ch_aec1_2",
            questionText = "Q7 (Trap-Buster). Which exact phrase in the poem describes where \"the clear stream of reason\" loses its way?",
            answerText = "(b) The dreary desert sand of dead habit",
            explanation = "Corrected from the old question bank typo \"sand of deserts\".",
            type = "MCQ",
            optionsJson = """["The rocky canyon of fear","The dreary desert sand of dead habit","The narrow domestic walls","The depths of outer darkness"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_8",
            chapterId = "ch_aec1_2",
            questionText = "Q8 (Trap-Buster). When was the original Bengali version of \"Where the Mind is Without Fear\" published in Naibedya, and when did the English Gitanjali appear?",
            answerText = "(b) 1901; 1912",
            explanation = "Naibedya was published in 1901, and the English Gitanjali appeared in 1912.",
            type = "MCQ",
            optionsJson = """["1910; 1913","1901; 1912","1905; 1910","1912; 1917"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_9",
            chapterId = "ch_aec1_2",
            questionText = "Q9 (Trap-Buster). Which line uses personification?",
            answerText = "(c) \"Where tireless striving stretches its arms towards perfection\"",
            explanation = "Human arms are attributed to \"tireless striving\" on line 5.",
            type = "MCQ",
            optionsJson = """["\"Where knowledge is free\"","\"Where words come out from the depth of truth\"","\"Where tireless striving stretches its arms towards perfection\"","\"Where the mind is without fear\""]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_tb_10",
            chapterId = "ch_aec1_2",
            questionText = "Q10 (Trap-Buster). What does \"awake\" signify in \"let my country awake\"?",
            answerText = "(b) Rise into moral, intellectual, and spiritual consciousness",
            explanation = "Awakening signifies national moral, intellectual, and spiritual enlightenment.",
            type = "MCQ",
            optionsJson = """["Wake up from physical sleep","Rise into moral, intellectual, and spiritual consciousness","Launch an armed rebellion","Isolate itself from the world"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_saq_6",
            chapterId = "ch_aec1_2",
            questionText = "SAQ 6 (2 Marks). What does Tagore mean by \"Where the mind is without fear and the head is held high\"?",
            answerText = "Tagore envisions a country where people live free from fear and hold their heads high with self-respect and dignity.",
            explanation = "Model Question Paper II, Section A — Unit 1B.",
            type = "SHORT",
            isImportant = true
        ),
        q(
            id = "q_aec1_saq_7",
            chapterId = "ch_aec1_2",
            questionText = "SAQ 7 (2 Marks). What does the poet imply by \"Where knowledge is free\"?",
            answerText = "He desires universal access to education and knowledge, free from prejudice, caste, creed, or social discrimination.",
            explanation = "Model Question Paper II, Section A — Line 2.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_8",
            chapterId = "ch_aec1_2",
            questionText = "SAQ 8 (2 Marks). Explain the metaphor \"Where words come out from the depth of truth.\"",
            answerText = "It means people speak sincerely from inner truth and conviction rather than out of fear, deceit, or flattery.",
            explanation = "Model Question Paper II, Section A — Line 4.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_9",
            chapterId = "ch_aec1_2",
            questionText = "SAQ 9 (2 Marks). What are \"dead habit\" and \"the clear stream of reason\" contrasted with in the sixth line?",
            answerText = "Progressive rational thought (\"clear stream of reason\") is contrasted with stale customs and superstitions (\"dreary desert sand of dead habit\") that can choke it.",
            explanation = "Model Question Paper II, Section A — Line 6.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_10",
            chapterId = "ch_aec1_2",
            questionText = "SAQ 10 (2 Marks). What is \"that heaven of freedom\" to which Tagore prays his country will awake?",
            answerText = "It is an ideal, enlightened India—morally, intellectually, and spiritually awakened under divine guidance rather than merely free politically.",
            explanation = "Model Question Paper II, Section A — Closing clause.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_laq_2",
            chapterId = "ch_aec1_2",
            questionText = "Analytical SAQ (5 Marks). Why does Rabindranath Tagore link political freedom with intellectual, rational, and moral awakening in \"Where the Mind is Without Fear\"?",
            answerText = "For Tagore, political independence under colonial rule means little if people remain bound by internal slavery. In his seven \"Where\" clauses, he argues that true freedom requires fearlessness, self-dignity, universal access to knowledge, unity beyond \"narrow domestic walls\" of caste and creed, truthful speech, tireless striving toward perfection, and clear reason free from \"dead habit.\" Only when minds expand into continuous thought and action under God's guidance can the country truly awake into a \"heaven of freedom.\"",
            explanation = "Model Question Paper II, Section B — 5 Marks Analytical Answer.",
            type = "LONG",
            isImportant = true
        ),

        // ==================== UNIT 2A: The Child (Munshi Premchand) ====================
        q(
            id = "q_aec1_m_11",
            chapterId = "ch_aec1_3",
            questionText = "Q11 (Model Paper). What was the original Hindi title of Munshi Premchand's short story \"The Child\"?",
            answerText = "(b) Balak",
            explanation = "\"The Child\" is an English translation of Premchand's Hindi story \"Balak\".",
            type = "MCQ",
            optionsJson = """["Idgah","Balak","Godaan","Kafan"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_12",
            chapterId = "ch_aec1_3",
            questionText = "Q12 (Model Paper). Why did Gangu ask the narrator to relieve him of his duties before marrying Gomti Devi?",
            answerText = "(c) He did not want people to raise fingers at his master on his account",
            explanation = "He wanted to protect his employer from social gossip.",
            type = "MCQ",
            optionsJson = """["He had found higher wages elsewhere","The narrator ordered him to leave","He did not want people to raise fingers at his master on his account","He planned to move immediately to Lucknow"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_m_13",
            chapterId = "ch_aec1_3",
            questionText = "Q13 (Model Paper). What livelihood did Gangu adopt after marrying Gomti and moving into a thatched hut?",
            answerText = "(a) He worked as a hawker",
            explanation = "He earned about a rupee a day and kept roughly ten annas after buying stock.",
            type = "MCQ",
            optionsJson = """["He worked as a hawker","He became a temple priest","He worked as a syce","He opened a tea stall"]""",
            correctOptionIndex = 0
        ),
        q(
            id = "q_aec1_m_14",
            chapterId = "ch_aec1_3",
            questionText = "Q14 (Model Paper). Where did Gangu find Gomti Devi and the newborn child after searching for her?",
            answerText = "(d) At the Women's Hospital in Lucknow",
            explanation = "A friend in the mohalla informed Gangu of her location.",
            type = "MCQ",
            optionsJson = """["At the Widows' Home","At a relative's house in Nainital","At a shelter in Kanpur","At the Women's Hospital in Lucknow"]""",
            correctOptionIndex = 3
        ),
        q(
            id = "q_aec1_m_15",
            chapterId = "ch_aec1_3",
            questionText = "Q15 (Model Paper). Whose \"middle-class morality stood ashamed at Gangu's courage and sincerity\" at the close of \"The Child\"?",
            answerText = "(b) The narrator's",
            explanation = "Moved by Gangu's selfless devotion, the narrator kisses the child and calls Gangu \"the embodiment of goodness\".",
            type = "MCQ",
            optionsJson = """["Gomti's","The narrator's","The other servants'","The Widows' Home authorities'"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_tb_11",
            chapterId = "ch_aec1_3",
            questionText = "Q11 (Trap-Buster). What is the narrator's occupation or social position in \"The Child\"?",
            answerText = "(c) An educated, middle-class writer/employer",
            explanation = "He spends time reading and writing and employs household servants.",
            type = "MCQ",
            optionsJson = """["A hawker","A lawyer","An educated, middle-class writer/employer","A village priest"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_tb_12",
            chapterId = "ch_aec1_3",
            questionText = "Q12 (Trap-Buster). Which statement about Gangu's resignation scene is FALSE?",
            answerText = "(c) Gangu explained his reason immediately without hesitation",
            explanation = "He hesitated and spoke haltingly before revealing his wish to marry Gomti.",
            type = "MCQ",
            optionsJson = """["Gangu arrived without being sent for","Gangu wanted to be relieved of his duties","Gangu explained his reason immediately without hesitation","Gangu had no complaint against other servants"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_tb_13",
            chapterId = "ch_aec1_3",
            questionText = "Q13 (Trap-Buster). In the narrator's view, Gangu in marrying Gomti was behaving like whom?",
            answerText = "(b) A starving man indifferent to whether bread is dry",
            explanation = "\"That the piece of bread was dry and tasteless was immaterial to him\".",
            type = "MCQ",
            optionsJson = """["A cunning merchant","A starving man indifferent to whether bread is dry","A wealthy aristocrat","An angry rebel"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_14",
            chapterId = "ch_aec1_3",
            questionText = "Q14 (Trap-Buster). How does Gangu react immediately after Gomti leaves him?",
            answerText = "(b) He blames himself and remains hopeful and loving",
            explanation = "He defends Gomti as a goddess and goes to search for her.",
            type = "MCQ",
            optionsJson = """["He becomes cynical and gives up on life","He blames himself and remains hopeful and loving","He demands his belongings back","He returns to work for the narrator"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_tb_15",
            chapterId = "ch_aec1_3",
            questionText = "Q15 (Trap-Buster). Why does the narrator perform small chores himself (getting water, putting on shoes, lighting the lamp)?",
            answerText = "(b) He prefers independence and self-reliance",
            explanation = "\"It gives me a feeling of independence and self-reliance\".",
            type = "MCQ",
            optionsJson = """["He is too poor to pay servants","He prefers independence and self-reliance","His servants refuse to work","He distrusts everyone except Gangu"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_saq_11",
            chapterId = "ch_aec1_3",
            questionText = "SAQ 11 (2 Marks). How does Gangu behave toward the narrator and other servants despite being illiterate?",
            answerText = "Proud of his Brahmin ancestry, he never bows to the narrator, avoids used utensils, refuses to sit with the syce or bearer, and acts as though fanning his master is a favour.",
            explanation = "Model Question Paper II, Section A — Unit 2A.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_12",
            chapterId = "ch_aec1_3",
            questionText = "SAQ 12 (2 Marks). Why did the Widows' Home expel Gomti Devi?",
            answerText = "The Home authorities arranged two marriages for her, she returned after about a week each time, and she was eventually expelled, afterward renting a room in the mohalla.",
            explanation = "Model Question Paper II, Section A — Unit 2A.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_13",
            chapterId = "ch_aec1_3",
            questionText = "SAQ 13 (2 Marks). How much did Gangu earn and save daily as a hawker, and what did his face show during those five months?",
            answerText = "He earned about one rupee a day and had around ten annas left after buying stock; his face shone with complete contentment and freedom from worry.",
            explanation = "Model Question Paper II, Section A — Unit 2A.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_14",
            chapterId = "ch_aec1_3",
            questionText = "SAQ 14 (2 Marks). Why did Gomti Devi run away from Gangu after five months of marriage?",
            answerText = "She feared Gangu would reject or be hurt by the baby she was about to give birth to within six months of their marriage.",
            explanation = "Model Question Paper II, Section A — Unit 2A.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_15",
            chapterId = "ch_aec1_3",
            questionText = "SAQ 15 (2 Marks). How does Gangu justify accepting the newborn baby with the analogy of a \"harvested field\"?",
            answerText = "He compares the situation to taking a harvested field and not refusing the crop merely because someone else grew it, accepting the child with unconditional love as his own.",
            explanation = "Model Question Paper II, Section A — Unit 2A.",
            type = "SHORT",
            isImportant = true
        ),
        q(
            id = "q_aec1_laq_3",
            chapterId = "ch_aec1_3",
            questionText = "Analytical SAQ (5 Marks). Explain how Gangu's character exposes the hypocrisy of \"middle-class morality\" in Premchand's \"The Child.\"",
            answerText = "At first, the educated narrator dismisses Gangu as an illiterate, foolish servant blinded by infatuation with Gomti, a woman shunned by conventional society. When Gomti leaves and later returns with a newborn baby within six months of marriage, the narrator smugly expects scandal and mocks Gangu. Yet Gangu responds with deep empathy, self-blame, and unconditional love—embracing both mother and child as God's gift. Gangu's quiet nobility humbles the narrator, exposing how conventional \"middle-class morality\" masks prejudice and coldness.",
            explanation = "Model Question Paper II, Section B — 5 Marks Analytical Answer.",
            type = "LONG",
            isImportant = true
        ),

        // ==================== UNIT 2B: I Have a Dream (Martin Luther King Jr.) ====================
        q(
            id = "q_aec1_m_16",
            chapterId = "ch_aec1_4",
            questionText = "Q16 (Model Paper). When and where did Martin Luther King Jr. deliver his \"I Have a Dream\" speech?",
            answerText = "(a) August 28, 1963, Washington, D.C., during the March on Washington for Jobs and Freedom",
            explanation = "Delivered on the steps of the Lincoln Memorial in Washington, D.C.",
            type = "MCQ",
            optionsJson = """["August 28, 1963, Washington, D.C., during the March on Washington for Jobs and Freedom","April 4, 1968, in Memphis","July 4, 1964, in Atlanta","March 15, 1965, in Selma"]""",
            correctOptionIndex = 0,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_17",
            chapterId = "ch_aec1_4",
            questionText = "Q17 (Model Paper). Who is \"a great American\" invoked at the opening of King's speech, and which decree did he sign?",
            answerText = "(c) Abraham Lincoln; the Emancipation Proclamation",
            explanation = "Signed \"five score years\" (100 years) before King's 1963 address.",
            type = "MCQ",
            optionsJson = """["Thomas Jefferson; the Constitution","George Washington; the Bill of Rights","Abraham Lincoln; the Emancipation Proclamation","John F. Kennedy; the Civil Rights Act"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_m_18",
            chapterId = "ch_aec1_4",
            questionText = "Q18 (Model Paper). What does King signify by saying America has given Black citizens a \"bad check\" marked \"insufficient funds\"?",
            answerText = "(b) America has defaulted on its constitutional promise of equality and rights",
            explanation = "The unfulfilled \"promissory note\" of American democracy.",
            type = "MCQ",
            optionsJson = """["The federal treasury has run out of currency","America has defaulted on its constitutional promise of equality and rights","Banks refused loans to Southern farmers","Workers were underpaid during the march"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_19",
            chapterId = "ch_aec1_4",
            questionText = "Q19 (Model Paper). King urges civil rights protesters to respond to \"physical force\" with what?",
            answerText = "(d) Soul force (nonviolent discipline)",
            explanation = "Conducting the struggle on \"the high plane of dignity and discipline\".",
            type = "MCQ",
            optionsJson = """["Armed retaliation","Economic boycotts only","Quiet resignation","Soul force (nonviolent discipline)"]""",
            correctOptionIndex = 3
        ),
        q(
            id = "q_aec1_m_20",
            chapterId = "ch_aec1_4",
            questionText = "Q20 (Model Paper). \"Justice rolls down like waters and righteousness like a mighty stream\" is a biblical allusion to which book?",
            answerText = "(a) Amos (5:24)",
            explanation = "King uses this verse to insist that full justice must flow freely and abundantly.",
            type = "MCQ",
            optionsJson = """["Amos (5:24)","Genesis","Psalms","Revelation"]""",
            correctOptionIndex = 0
        ),
        q(
            id = "q_aec1_tb_16",
            chapterId = "ch_aec1_4",
            questionText = "Q16 (Trap-Buster). Which rhetorical device appears in \"until justice rolls down like waters and righteousness like a mighty stream\"?",
            answerText = "(a) Simile (and biblical allusion)",
            explanation = "Uses \"like\" twice to compare justice and righteousness to flowing water, echoing Amos 5:24.",
            type = "MCQ",
            optionsJson = """["Simile (and biblical allusion)","Oxymoron","Hyperbole","Pun"]""",
            correctOptionIndex = 0
        ),
        q(
            id = "q_aec1_tb_17",
            chapterId = "ch_aec1_4",
            questionText = "Q17 (Trap-Buster). What does King declare about \"the bank of justice\"?",
            answerText = "(c) We refuse to believe that the bank of justice is bankrupt",
            explanation = "King asserts there are abundant \"funds in the great vaults of opportunity\".",
            type = "MCQ",
            optionsJson = """["It is permanently bankrupt","It has closed its doors","We refuse to believe that the bank of justice is bankrupt","It only serves the northern states"]""",
            correctOptionIndex = 2,
            isImportant = true
        ),
        q(
            id = "q_aec1_tb_18",
            chapterId = "ch_aec1_4",
            questionText = "Q18 (Trap-Buster). How does King describe the Governor of Alabama in his dream passage?",
            answerText = "(b) His lips are dripping with words of interposition and nullification",
            explanation = "Refers to Alabama Governor George Wallace's opposition to integration.",
            type = "MCQ",
            optionsJson = """["His lips are completely silent","His lips are dripping with words of interposition and nullification","He marches alongside the protesters","He welcomes children from Georgia"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_19",
            chapterId = "ch_aec1_4",
            questionText = "Q19 (Trap-Buster). Complete the quote: \"Now is the time to rise from the dark and desolate valley of ______ to the sunlit path of racial justice.\"",
            answerText = "(c) segregation",
            explanation = "King contrasts the \"dark and desolate valley of segregation\" with \"the sunlit path of racial justice\".",
            type = "MCQ",
            optionsJson = """["deprivation","poverty","segregation","despair"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_tb_20",
            chapterId = "ch_aec1_4",
            questionText = "Q20 (Trap-Buster). Which location is NOT listed by King in his \"Let freedom ring from...\" sequence?",
            answerText = "(d) Washington, D.C.",
            explanation = "Although King delivered the speech in Washington, D.C., it is not named in the \"Let freedom ring from...\" list.",
            type = "MCQ",
            optionsJson = """["Stone Mountain of Georgia","Lookout Mountain of Tennessee","Snowcapped Rockies of Colorado","Washington, D.C."]""",
            correctOptionIndex = 3
        ),
        q(
            id = "q_aec1_saq_16",
            chapterId = "ch_aec1_4",
            questionText = "SAQ 16 (2 Marks). Why does King refer to \"five score years ago\" at the beginning of his speech?",
            answerText = "He refers to 100 years before his 1963 speech, when Abraham Lincoln signed the Emancipation Proclamation offering hope of freedom to enslaved African Americans.",
            explanation = "Model Question Paper II, Section A — Unit 2B.",
            type = "SHORT",
            isImportant = true
        ),
        q(
            id = "q_aec1_saq_17",
            chapterId = "ch_aec1_4",
            questionText = "SAQ 17 (2 Marks). What is the \"promissory note\" mentioned by King, and who were its \"architects\"?",
            answerText = "The \"promissory note\" is the guarantee of life, liberty, and the pursuit of happiness for all Americans, signed by the \"architects\"—the framers of the Constitution and Declaration of Independence.",
            explanation = "Model Question Paper II, Section A — Unit 2B.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_18",
            chapterId = "ch_aec1_4",
            questionText = "SAQ 18 (2 Marks). Why does King warn against taking \"the tranquilizing drug of gradualism\"?",
            answerText = "Slow, gradual delay acts like a sedative that prolongs segregation and injustice, whereas African Americans need their full citizenship rights right now.",
            explanation = "Model Question Paper II, Section A — Unit 2B.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_19",
            chapterId = "ch_aec1_4",
            questionText = "SAQ 19 (2 Marks). What does King dream for his \"four little children\"?",
            answerText = "He dreams they will one day live in a nation where they are judged not by the colour of their skin, but by the content of their character.",
            explanation = "Model Question Paper II, Section A — Unit 2B.",
            type = "SHORT",
            isImportant = true
        ),
        q(
            id = "q_aec1_saq_20",
            chapterId = "ch_aec1_4",
            questionText = "SAQ 20 (2 Marks). Name any four states or mountains from which King urges freedom to ring near the end of his speech.",
            answerText = "Any four of: the prodigious hilltops of New Hampshire, mighty mountains of New York, heightening Alleghenies of Pennsylvania, snowcapped Rockies of Colorado, curvaceous slopes of California, Stone Mountain of Georgia, Lookout Mountain of Tennessee, or every hill and molehill of Mississippi.",
            explanation = "Model Question Paper II, Section A — Unit 2B.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_laq_4",
            chapterId = "ch_aec1_4",
            questionText = "Analytical SAQ (5 Marks). Comment on the significance of the \"bad check\" and \"bank of justice\" extended metaphor in Martin Luther King Jr.'s \"I Have a Dream.\"",
            answerText = "King frames the founding promises of the U.S. Constitution and Declaration of Independence as a \"promissory note\" owed to every citizen. By declaring that America has given Black citizens a \"bad check\" stamped \"insufficient funds,\" he presents civil rights not as charity or special favours, but as an unpaid debt. Refusing to believe that \"the bank of justice is bankrupt,\" King turns a moral grievance into an urgent demand for immediate payment of freedom and equality.",
            explanation = "Model Question Paper II, Section B — 5 Marks Analytical Answer.",
            type = "LONG",
            isImportant = true
        ),

        // ==================== UNIT 2C: Out of Business (R.K. Narayan) ====================
        q(
            id = "q_aec1_m_21",
            chapterId = "ch_aec1_5",
            questionText = "Q21 (Model Paper). Before losing his livelihood, Rama Rao served as the Malgudi agent for what kind of company?",
            answerText = "(b) A gramophone company",
            explanation = "Located in Northern India, which collapsed after a bank crash in Lahore.",
            type = "MCQ",
            optionsJson = """["A textile mill","A gramophone company","A bicycle manufacturer","A publishing house"]""",
            correctOptionIndex = 1,
            isImportant = true
        ),
        q(
            id = "q_aec1_m_22",
            chapterId = "ch_aec1_5",
            questionText = "Q22 (Model Paper). What was the name of the four-page crossword journal Rama Rao discovered at the Jubilee Reading Room?",
            answerText = "(c) The Captain",
            explanation = "All four pages were devoted to crossword puzzles offering a weekly first prize of 4,000 rupees.",
            type = "MCQ",
            optionsJson = """["The Champion","The Leader","The Captain","The Pioneer"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_m_23",
            chapterId = "ch_aec1_5",
            questionText = "Q23 (Model Paper). What prevented the train from Trichinopoly from arriving while Rama Rao lay across the railway tracks?",
            answerText = "(d) A goods train had derailed three stations away",
            explanation = "The line was blocked, delaying all trains by at least three hours.",
            type = "MCQ",
            optionsJson = """["Heavy flooding near Malgudi","A station strike","He fell asleep and woke too early","A goods train had derailed three stations away"]""",
            correctOptionIndex = 3
        ),
        q(
            id = "q_aec1_m_24",
            chapterId = "ch_aec1_5",
            questionText = "Q24 (Model Paper). How much money did Rama Rao estimate they could receive immediately by selling their Extension bungalow to the tenant?",
            answerText = "(a) Four and a half thousand rupees",
            explanation = "\"This minute we can get four and a half thousand for it\".",
            type = "MCQ",
            optionsJson = """["Four and a half thousand rupees","Four thousand rupees","Five thousand rupees","Eight thousand rupees"]""",
            correctOptionIndex = 0
        ),
        q(
            id = "q_aec1_m_25",
            chapterId = "ch_aec1_5",
            questionText = "Q25 (Model Paper). How much of the bungalow sale money did Rama Rao plan to take to Madras, and what did he swear never to do again?",
            answerText = "(c) Five hundred rupees; never to invest in crossword puzzles",
            explanation = "He asked for \"the half thousand\" and swore \"No, no. Never again\".",
            type = "MCQ",
            optionsJson = """["One hundred rupees; never to trust banks","One thousand rupees; never to work as an agent","Five hundred rupees; never to invest in crossword puzzles","Four thousand rupees; never to return to Malgudi"]""",
            correctOptionIndex = 2,
            isImportant = true
        ),
        q(
            id = "q_aec1_tb_21",
            chapterId = "ch_aec1_5",
            questionText = "Q21 (Trap-Buster). Where was the gramophone company's factory located?",
            answerText = "(b) Somewhere in Northern India",
            explanation = "Rama Rao worked as Malgudi agent for a gramophone company with its factory in Northern India.",
            type = "MCQ",
            optionsJson = """["Somewhere in Southern India","Somewhere in Northern India","In Bombay","In Malgudi"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_22",
            chapterId = "ch_aec1_5",
            questionText = "Q22 (Trap-Buster). Which economy measures did Rama Rao's wife take after the business collapsed?",
            answerText = "(d) All of the above",
            explanation = "She dismissed the cook and servant, shifted the children to a free school, and rented out the Extension bungalow.",
            type = "MCQ",
            optionsJson = """["Dismissed cook and servant","Moved children from a fashionable nursery school to a free school","Let out the Extension bungalow and moved behind the Market","All of the above"]""",
            correctOptionIndex = 3
        ),
        q(
            id = "q_aec1_tb_23",
            chapterId = "ch_aec1_5",
            questionText = "Q23 (Trap-Buster). Why did Rama Rao wish his wife and children had \"less trust in him\"?",
            answerText = "(b) Seeing their anxious, hopeful faces each evening deepened his pain over failing to find work",
            explanation = "He felt unable to fulfill their hope of \"some magic fulfilment\".",
            type = "MCQ",
            optionsJson = """["He planned to abandon them","Seeing their anxious, hopeful faces each evening deepened his pain over failing to find work","He wanted his wife to take over his agency","They doubted his honesty"]""",
            correctOptionIndex = 1
        ),
        q(
            id = "q_aec1_tb_24",
            chapterId = "ch_aec1_5",
            questionText = "Q24 (Trap-Buster). What happened when Rama Rao opened The Captain on the fateful day of the 8,000-rupee results?",
            answerText = "(c) His blunders were numerous, leaving no chance of winning even a few annas",
            explanation = "His blunders were numerous, shattering his hopes completely.",
            type = "MCQ",
            optionsJson = """["He won a partial share","He had made only one small error","His blunders were numerous, leaving no chance of winning even a few annas","The journal had gone bankrupt"]""",
            correctOptionIndex = 2
        ),
        q(
            id = "q_aec1_tb_25",
            chapterId = "ch_aec1_5",
            questionText = "Q25 (Trap-Buster). How did Rama Rao respond when his wife asked if he would spend his 500 rupees on crossword puzzles?",
            answerText = "(a) He swore emphatically, \"No, no. Never again\"",
            explanation = "He completely renounced crossword gambling.",
            type = "MCQ",
            optionsJson = """["He swore emphatically, \"No, no. Never again\"","He remained silent","He laughed and bought a ticket","He admitted he would try one more time"]""",
            correctOptionIndex = 0,
            isImportant = true
        ),
        q(
            id = "q_aec1_saq_21",
            chapterId = "ch_aec1_5",
            questionText = "SAQ 21 (2 Marks). Explain the chain of events that caused Rama Rao's gramophone agency to collapse.",
            answerText = "A Bombay financier's wife eloped with his cashier, prompting the financier to drive off a hill road to his death; this caused a bank in Lahore to crash, which bankrupted the Northern Indian gramophone factory.",
            explanation = "Model Question Paper II, Section A — Unit 2C.",
            type = "SHORT",
            isImportant = true
        ),
        q(
            id = "q_aec1_saq_22",
            chapterId = "ch_aec1_5",
            questionText = "SAQ 22 (2 Marks). What lifestyle changes did Rama Rao's wife make after his business failed?",
            answerText = "She sent away the cook and servant, moved their children from a fashionable nursery school to a free school, let out their Extension bungalow, and moved the family to a small house behind the Market.",
            explanation = "Model Question Paper II, Section A — Unit 2C.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_23",
            chapterId = "ch_aec1_5",
            questionText = "SAQ 23 (2 Marks). What were the terms, weekly prize, and special offer of the journal The Captain?",
            answerText = "The Captain was a four-page crossword journal costing one rupee per entry, offering a regular weekly first prize of 4,000 rupees and a special offer of 8,000 rupees.",
            explanation = "Model Question Paper II, Section A — Unit 2C.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_24",
            chapterId = "ch_aec1_5",
            questionText = "SAQ 24 (2 Marks). Why did Rama Rao demand five rupees from his wife for the special crossword offer, and why was this demand \"atrocious\"?",
            answerText = "With four doubtful corners in the 8,000-rupee puzzle, he wanted to send at least four entries; the demand was \"atrocious\" because five rupees equalled nearly a week's food for his family.",
            explanation = "Model Question Paper II, Section A — Unit 2C.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_saq_25",
            chapterId = "ch_aec1_5",
            questionText = "SAQ 25 (2 Marks). How did Rama Rao escape death on the railway line, and what good news awaited him at home?",
            answerText = "The Trichinopoly train was delayed at least three hours because a goods train had derailed three stations away; at home, his wife told him their Extension tenant wanted to buy the bungalow immediately for cash.",
            explanation = "Model Question Paper II, Section A — Unit 2C.",
            type = "SHORT"
        ),
        q(
            id = "q_aec1_laq_5",
            chapterId = "ch_aec1_5",
            questionText = "Analytical SAQ (5 Marks). Trace how The Captain crossword obsession affects Rama Rao's mental balance and family life before his near-tragic turning point.",
            answerText = "At first, The Captain gives Rama Rao temporary relief from humiliating job rejections and family worries. Soon, however, repeated losses trap him in \"violent alternating between hope and despair,\" wrecking his nerves. He becomes silent and irritable at home, quarrels with his mild-tempered wife over household money, overlooks his children's anxieties, and demands five rupees—nearly a week's food—for four entries. When his blunders appear on results day, crushed false hope drives him onto the railway track.",
            explanation = "Model Question Paper II, Section B — 5 Marks Analytical Answer.",
            type = "LONG",
            isImportant = true
        )
    )
}
