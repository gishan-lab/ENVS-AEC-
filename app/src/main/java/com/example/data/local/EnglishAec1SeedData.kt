package com.example.data.local

import kotlinx.coroutines.flow.first

/**
 * Complete structured curriculum for "AEC1 (English)"
 * organized from AEC1_Study_Pack_MCQ_SAQ.pdf into:
 * Subject -> 5 Prescribed Text Chapters -> Cleaned Texts, Glossaries, Comparison Matrices + 80 Verified Q&A + 2 Model Mock Tests.
 */
object EnglishAec1SeedData {

    const val SUBJECT_ID = "sub_eng_aec1"
    const val SEMESTER_ID = "sem_cu_ba_1"
    const val COURSE_ID = "course_ba"
    const val SUBJECT_CODE = "AEC1"
    const val SUBJECT_NAME = "AEC1 (English)"
    const val PDF_ASSET_URI = "asset://aec1_english_study_pack.pdf"
    const val PDF_DISPLAY_NAME = "AEC1_Study_Pack_MCQ_SAQ.pdf"

    val subject = SubjectEntity(
        id = SUBJECT_ID,
        semesterId = SEMESTER_ID,
        code = SUBJECT_CODE,
        name = SUBJECT_NAME,
        description = "AEC-1 Compulsory English: Afterwards (Hardy), Where the Mind is Without Fear (Tagore), The Child (Premchand), I Have a Dream (King), and Out of Business (Narayan) — Cleaned Texts, Glossaries, 50 MCQs & 30 SAQs."
    )

    val chapters = listOf(
        ChapterEntity(
            id = "ch_aec1_1",
            subjectId = SUBJECT_ID,
            number = 1,
            title = "Afterwards — Thomas Hardy",
            overview = "Lyric poem (5 quatrains) from Moments of Vision and Miscellaneous Verses (1917). Themes: mortality, legacy, and quiet observation of nature. Includes full cleaned text, 20-term restored glossary, 10 MCQs & 6 SAQs.",
            sourcePdfName = PDF_DISPLAY_NAME
        ),
        ChapterEntity(
            id = "ch_aec1_2",
            subjectId = SUBJECT_ID,
            number = 2,
            title = "Where the Mind is Without Fear — Rabindranath Tagore",
            overview = "Prose poem / free verse (Gitanjali No. 35, 1912; Bengali original in Naibedya, 1901). Themes: fearless thought, rationalism, moral & national awakening. Includes cleaned text, clause structure, 10 MCQs & 6 SAQs.",
            sourcePdfName = PDF_DISPLAY_NAME
        ),
        ChapterEntity(
            id = "ch_aec1_3",
            subjectId = SUBJECT_ID,
            number = 3,
            title = "The Child — Munshi Premchand",
            overview = "Short story translated from Hindi \"Balak\". Themes: unconditional love, social prejudice vs. moral courage. Includes complete study digest, character contrast, 10 MCQs & 6 SAQs.",
            sourcePdfName = PDF_DISPLAY_NAME
        ),
        ChapterEntity(
            id = "ch_aec1_4",
            subjectId = SUBJECT_ID,
            number = 4,
            title = "I Have a Dream — Martin Luther King Jr.",
            overview = "Public speech delivered on August 28, 1963 during the March on Washington for Jobs and Freedom. Themes: racial justice, nonviolent \"soul force\", brotherhood. Includes digest, metaphor guide, 10 MCQs & 6 SAQs.",
            sourcePdfName = PDF_DISPLAY_NAME
        ),
        ChapterEntity(
            id = "ch_aec1_5",
            subjectId = SUBJECT_ID,
            number = 5,
            title = "Out of Business — R.K. Narayan",
            overview = "Short story from An Astrologer's Day and Other Stories (1947). Themes: economic fragility, false hope of gambling (The Captain), and resilience. Includes digest, timeline, 10 MCQs & 6 SAQs.",
            sourcePdfName = PDF_DISPLAY_NAME
        )
    )

    val materials = listOf(
        StudyMaterialEntity(
            id = "mat_aec1_1",
            chapterId = "ch_aec1_1",
            title = "1.1 Afterwards — Thomas Hardy (Cleaned Verse & Restored Glossary)",
            type = "DETAILED_NOTES",
            originalLanguage = "en",
            summary = "Lyric poem in five quatrains from Moments of Vision and Miscellaneous Verses (1917), reflecting on mortality, remembrance, and quiet observation of nature.",
            sectionsJson = """
                [
                  {"heading":"Stanzas 1–2: Spring & Dusk","subheading":"May Leaves and the Dewfall-Hawk","body":"When the Present has latched its postern behind my tremulous stay,\nAnd the May month flaps its glad green leaves like wings,\nDelicate-filmed as new-spun silk, will the neighbours say,\n\"He was a man who used to notice such things\"?\n\nIf it be in the dusk when, like an eyelid's soundless blink,\nThe dewfall-hawk comes crossing the shades to alight\nUpon the wind-warped upland thorn, a gazer may think,\n\"To him this must have been a familiar sight.\""},
                  {"heading":"Stanzas 3–4: Night & Winter Sky","subheading":"The Hedgehog and Full-Starred Heavens","body":"If I pass during some nocturnal blackness, mothy and warm,\nWhen the hedgehog travels furtively over the lawn,\nOne may say, \"He strove that such innocent creatures should come to no harm,\nBut he could do little for them; and now he is gone.\"\n\nIf, when hearing that I have been stilled at last, they stand at the door,\nWatching the full-starred heavens that winter sees,\nWill this thought rise on those who will meet my face no more,\n\"He was one who had an eye for such mysteries\"?"},
                  {"heading":"Stanza 5: Funeral Hour & Legacy","subheading":"The Bell of Quittance","body":"And will any say when my bell of quittance is heard in the gloom,\nAnd a crossing breeze cuts a pause in its outrollings,\nTill they rise again, as they were a new bell's boom,\n\"He hears it not now, but used to notice such things\"?"}
                ]
            """.trimIndent(),
            definitionsJson = """
                [
                  {"term":"latched / postern","definition":"Fastened a door / a back door or side entrance (metaphor for leaving earthly life)."},
                  {"term":"tremulous / delicate-filmed","definition":"Shaking, quivering, or fragile / very fine and fragile in texture (May leaves)."},
                  {"term":"dewfall-hawk / alight","definition":"Night-hawk active at dusk / descend from flight and settle on a wind-warped upland thorn."},
                  {"term":"nocturnal / furtively","definition":"Pertaining to the night / stealthily or secretly (how the spiny hedgehog moves)."},
                  {"term":"stilled / gazer / heavens","definition":"Silenced in death / an observer looking intently / the full-starred winter night sky."},
                  {"term":"bell of quittance / outrollings / gloom","definition":"Church funeral bell signaling departure / resonating sounds of the bell / sorrowful darkness."}
                ]
            """.trimIndent(),
            comparisonTableJson = """
                {
                  "headers":["Stanza","Season / Time of Day","Natural Image","Desired Remembrance"],
                  "rows":[
                    ["Stanza 1","May (Spring)","Glad green leaves like silk wings","Used to notice such things"],
                    ["Stanza 2","Dusk (Twilight)","Dewfall-hawk on upland thorn","Familiar with natural sights"],
                    ["Stanza 3","Warm Summer Night","Hedgehog moving furtively","Strove to protect innocent creatures"],
                    ["Stanza 4","Winter Night","Full-starred winter heavens","Had an eye for natural mysteries"],
                    ["Stanza 5","Funeral Gloom","Paused & resumed funeral bell","Noticed even subtle sounds in nature"]
                  ]
                }
            """.trimIndent(),
            keyPointsJson = """["Published in November 1917 in Moments of Vision and Miscellaneous Verses when Hardy was 77.","\"Like an eyelid's soundless blink\" is a simile; \"latched its postern\" is a metaphor for death.","\"Pass\" is a gentle euphemism for dying; \"bell of quittance\" denotes the funeral bell.","Every stanza contrasts human mortality with nature's continuing cycle."]""",
            revisionSummary = "Remember the 5-stanza cycle: May leaves (Spring) -> Dewfall-hawk (Dusk) -> Hedgehog (Warm Night) -> Starry Sky (Winter) -> Bell of Quittance (Funeral).",
            bnTranslation = "থমাস হার্ডির 'Afterwards' কবিতায় কবি তাঁর মৃত্যুর পর প্রকৃতির সূক্ষ্ম সৌন্দর্য—মে মাসের সবুজ পাতা, গোধূলির পাখি, রাতের সজারু, শীতের তারাভরা আকাশ ও অন্ত্যেষ্টির ঘণ্টাধ্বনির মাধ্যমে প্রতিবেশীদের স্মৃতিতে বেঁচে থাকার প্রত্যাশা ব্যক্ত করেছেন।",
            hiTranslation = "थॉमस हार्डी की कविता 'Afterwards' में कवि मृत्यु के बाद प्रकृति की सूक्ष्म सुंदरता—मई के पत्ते, गोधूलि का बाज़, रात का हेजहॉग, सर्दियों का तारामय आकाश और अंत्येष्टि की घंटी के माध्यम से याद किए जाने की कामना करते हैं।",
            sourcePdfPath = PDF_ASSET_URI,
            sourcePdfName = PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        ),
        StudyMaterialEntity(
            id = "mat_aec1_2",
            chapterId = "ch_aec1_2",
            title = "1.2 Where the Mind is Without Fear — Rabindranath Tagore (Cleaned Text)",
            type = "DETAILED_NOTES",
            originalLanguage = "en",
            summary = "Prose poem / free verse (Gitanjali No. 35, 1912; Bengali original \"Chitto Jetha Bhoyshunyo\" in Naibedya, 1901) praying for an intellectually, morally, and spiritually awakened India.",
            sectionsJson = """
                [
                  {"heading":"Cleaned Poem Text (Complete 8 Lines)","subheading":"Gitanjali Poem 35 (1912)","body":"Where the mind is without fear and the head is held high;\nWhere knowledge is free;\nWhere the world has not been broken up into fragments by narrow domestic walls;\nWhere words come out from the depth of truth;\nWhere tireless striving stretches its arms towards perfection;\nWhere the clear stream of reason has not lost its way into the dreary desert sand of dead habit;\nWhere the mind is led forward by thee into ever-widening thought and action—\nInto that heaven of freedom, my Father, let my country awake."},
                  {"heading":"Structural & Contextual Note","subheading":"One Sentence: 7 Subordinate Clauses + 1 Main Clause","body":"Grammatically, the entire poem consists of one complete sentence composed of seven subordinate clauses introduced by \"Where\" and one main clause (\"Into that heaven of freedom, my Father, let my country awake\"). Originally composed in Bengali (appearing in Naibedya, 1901, known as \"Prarthana\" / \"Chitto Jetha Bhoyshunyo\"), Tagore's English prose rendering appeared as Poem 35 in Gitanjali (1912), ahead of his 1913 Nobel Prize in Literature."}
                ]
            """.trimIndent(),
            definitionsJson = """
                [
                  {"term":"narrow domestic walls","definition":"Social divisions of caste, creed, language, and sectarian prejudice that fragment humanity."},
                  {"term":"tireless striving stretches its arms","definition":"Personification on line 5: abstract human effort is given arms reaching toward perfection."},
                  {"term":"clear stream of reason vs. dead habit","definition":"Metaphor contrasting progressive rational thought against stale customs and blind superstitions."},
                  {"term":"thee / my Father","definition":"Direct address to God / the Almighty in a patriotic prayer for moral and spiritual awakening."}
                ]
            """.trimIndent(),
            comparisonTableJson = """
                {
                  "headers":["Line / Image","Literary Device","Core Meaning"],
                  "rows":[
                    ["\"head is held high\"","Metaphor / Alliteration","Dignity, self-respect, and fearless citizenship"],
                    ["\"narrow domestic walls\"","Metaphor","Divisions of caste, creed, and communal prejudice"],
                    ["\"tireless striving stretches its arms\"","Personification","Continuous hard work pursuing perfection"],
                    ["\"clear stream of reason\" vs. \"desert sand\"","Metaphor / Contrast","Rationality choked by blind, outdated custom"],
                    ["\"my Father\"","Apostrophe","Prayer addressed to God for national awakening"]
                  ]
                }
            """.trimIndent(),
            keyPointsJson = """["Composed in Bengali in Naibedya (1901) and published in English Gitanjali (1912) as Poem 35.","Contains 7 subordinate \"Where\" clauses and 1 closing main prayer clause.","Personification appears in line 5 (\"tireless striving stretches its arms\").","\"Awake\" signifies rising into moral, intellectual, and spiritual consciousness—not mere political change."]""",
            revisionSummary = "Key exam facts: Naibedya (1901) -> Gitanjali No. 35 (1912); 7 subordinate clauses + 1 main clause; personification on line 5; \"dead habit\" = blind superstition.",
            bnTranslation = "রবীন্দ্রনাথ ঠাকুরের 'চিত্ত যেথা ভয়শূন্য' (নৈবেদ্য, ১৯০১; ইংরেজি গীতাঞ্জলি-৩৫, ১৯১২) কবিতায় ভয়হীন মন, মুক্ত জ্ঞান, সংকীর্ণতামুক্ত ঐক্য, সত্যবাদিতা, যুক্তিবাদ ও ঈশ্বরের নেতৃত্বে দেশের নৈতিক ও বৌদ্ধিক জাগরণের প্রার্থনা করা হয়েছে।",
            hiTranslation = "रवींद्रनाथ टैगोर की कविता 'Where the Mind is Without Fear' (नैवेद्य 1901, गीतांजलि-35 1912) में भयमुक्त मन, मुक्त ज्ञान, संकीर्ण दीवारों से परे एकता, सत्य, तर्क और ईश्वर के मार्गदर्शन में देश के नैतिक व बौद्धिक जागरण की प्रार्थना है।",
            sourcePdfPath = PDF_ASSET_URI,
            sourcePdfName = PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        ),
        StudyMaterialEntity(
            id = "mat_aec1_3",
            chapterId = "ch_aec1_3",
            title = "1.3 The Child — Munshi Premchand (Modified Study Digest)",
            type = "DETAILED_NOTES",
            originalLanguage = "en",
            summary = "Translated from Premchand's Hindi story \"Balak\", exposing the hypocrisy of \"middle-class morality\" through an illiterate Brahmin servant Gangu's unconditional love for Gomti Devi and her newborn child.",
            sectionsJson = """
                [
                  {"heading":"Part 1: The Narrator & Gangu's Character","subheading":"Self-Reliance vs. Brahmin Pride","body":"Told by an educated, reserved, middle-class employer who prefers doing small tasks himself—getting water, putting on shoes, or lighting a lamp—for independence and self-reliance, and dislikes unsolicited visits from servants. His servant Gangu is an illiterate, short-tempered Brahmin who never bows to him, refuses used utensils, keeps aloof from the syce and bearer, and abstains from bhang, river bathing, and formal prayer, yet expects full deference due to his birth."},
                  {"heading":"Part 2: Resignation & Marriage to Gomti Devi","subheading":"\"Starving Man\" Indifferent to Dry Bread","body":"One morning, Gangu arrives uninvited and haltingly asks to be relieved of his duties. Determined not to let anyone raise fingers at his employer, he confesses he wants to marry Gomti Devi, a widow expelled from the Widows' Home after two brief marriages that ended within a week or so. Unconvinced by Gangu's belief that a woman cannot stay where there is no love, the narrator accepts his resignation, comparing Gangu to a \"starving man\" indifferent to whether bread is dry."},
                  {"heading":"Part 3: Hawker Life, Departure & The Lucknow Discovery","subheading":"\"Harvested Field\" Analogy & Transformation","body":"Five months later, Gangu lives happily with Gomti in a thatched hut in the same mohalla, working as a hawker, earning about a rupee daily and keeping around ten annas after buying stock. When Gomti suddenly leaves without taking any belongings, the narrator feels secret satisfaction and quotes \"Frailty, thy name is woman.\" Gangu instead blames his own illiteracy, reveres Gomti as a goddess, and goes to search for her. Returning after nearly a month in Nainital, the narrator finds Gangu beaming with joy—like Nanda holding Krishna—holding a one-month-old baby born in the seventh month of marriage at the Women's Hospital in Lucknow. Asked about the child's parentage, Gangu calmly calls it \"God's\" child and remarks: \"After all, when one takes a harvested field one does not refuse the crop merely because someone else has grown it.\" Ashamed of his own \"middle-class morality,\" the narrator kisses the baby, calls Gangu \"the embodiment of goodness,\" and walks with him to meet Gomti."}
                ]
            """.trimIndent(),
            definitionsJson = """
                [
                  {"term":"Balak","definition":"Original Hindi title of Munshi Premchand's short story translated into English as \"The Child\"."},
                  {"term":"starving man analogy","definition":"Narrator's initial view of Gangu's marriage: \"That the piece of bread was dry and tasteless was immaterial to him.\""},
                  {"term":"harvested field analogy","definition":"Gangu's justification for embracing the newborn: one does not refuse a crop simply because someone else sowed it."},
                  {"term":"middle-class morality","definition":"Conventional social hypocrisy exposed as shallow prejudice when contrasted with Gangu's \"embodiment of goodness\"."}
                ]
            """.trimIndent(),
            comparisonTableJson = """
                {
                  "headers":["Aspect","The Educated Narrator","Gangu (The Servant)"],
                  "rows":[
                    ["Social Status","Educated, middle-class writer/employer","Illiterate Brahmin servant turned hawker"],
                    ["View of Marriage","Cautious, skeptical; compares Gangu to a starving man","Believes love and loyalty matter more than gossip"],
                    ["Reaction to Gomti Leaving","Secret satisfaction; quotes \"Frailty, thy name is woman\"","Blames himself, reveres Gomti, searches lovingly"],
                    ["Closing Moral Stance","Middle-class morality stands ashamed; kisses the baby","Calls the child \"God's\" gift (\"embodiment of goodness\")"]
                  ]
                }
            """.trimIndent(),
            keyPointsJson = """["Original Hindi title: \"Balak\" by Munshi Premchand (1880–1936).","Gangu spoke haltingly (NOT without hesitation) when requesting resignation to protect his master's reputation.","As a hawker, Gangu earned ~1 rupee/day and kept ~10 annas after buying stock.","Gangu found Gomti and the newborn at the Women's Hospital in Lucknow."]""",
            revisionSummary = "Track the reversal: the educated narrator looks down on Gangu at first, yet Gangu's compassionate \"harvested field\" wisdom humbles the narrator's middle-class prejudice.",
            bnTranslation = "মুন্সী প্রেমচন্দের 'বালক' গল্পের ইংরেজি অনুবাদ 'The Child'-এ শিক্ষিত মধ্যবিত্ত কথকের সামাজিক সংস্কারের বিপরীতে অশিক্ষিত চাকর গঙ্গুর নিঃস্বার্থ ভালোবাসা ও মানবিক উদারতা জয়ী হয়েছে।",
            hiTranslation = "मुंशी प्रेमचंद की कहानी 'बालक' ('The Child') में शिक्षित मध्यमवर्गीय कथावाचक के पाखंड के विपरीत अनपढ़ नौकर गंगू के निस्वार्थ प्रेम और मानवीय साहस की विजय दिखाई गई है।",
            sourcePdfPath = PDF_ASSET_URI,
            sourcePdfName = PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        ),
        StudyMaterialEntity(
            id = "mat_aec1_4",
            chapterId = "ch_aec1_4",
            title = "1.4 I Have a Dream — Martin Luther King Jr. (Modified Study Digest)",
            type = "DETAILED_NOTES",
            originalLanguage = "en",
            summary = "Delivered on August 28, 1963 in Washington, D.C., during the March on Washington for Jobs and Freedom, demanding racial justice through nonviolent \"soul force\" and American brotherhood.",
            sectionsJson = """
                [
                  {"heading":"1. Historical Context & Emancipation Promise","subheading":"\"Five Score Years Ago\"","body":"Delivered on August 28, 1963, in Washington, D.C., during the March on Washington for Jobs and Freedom, King opens by recalling \"five score years ago\" (100 years earlier), when \"a great American\"—Abraham Lincoln—signed the Emancipation Proclamation. Yet one century later, African Americans remain bound by \"the manacles of segregation and the chains of discrimination,\" isolated on a \"lonely island of poverty in the midst of a vast ocean of material prosperity.\""},
                  {"heading":"2. The Financial Metaphor & Nonviolent Urgency","subheading":"\"Promissory Note\" vs. \"Bad Check\"","body":"Using an extended financial metaphor, King explains that the Constitution and Declaration of Independence signed a \"promissory note\" guaranteeing every citizen life, liberty, and the pursuit of happiness, but America has given Black citizens a \"bad check\" marked \"insufficient funds.\" Yet he refuses to believe that \"the bank of justice is bankrupt.\" Rejecting \"the tranquilizing drug of gradualism,\" King stresses \"the fierce urgency of now,\" calling for protesters to stay on \"the high plane of dignity and discipline,\" meet \"physical force with soul force,\" and echo Amos 5:24 until \"justice rolls down like waters and righteousness like a mighty stream.\""},
                  {"heading":"3. The Dream & \"Let Freedom Ring\"","subheading":"Character Over Skin Color","body":"Rooting his vision in \"all men are created equal,\" King dreams of brotherhood on the \"red hills of Georgia,\" Mississippi transformed into an \"oasis of freedom and justice,\" harmony in Alabama despite its governor's \"lips dripping with the words of interposition and nullification,\" and a nation where his four children are judged \"not... by the color of their skin but by the content of their character.\" Echoing scripture and \"My country, 'tis of thee,\" he calls for freedom to ring from New Hampshire, New York, Pennsylvania, Colorado, California, Stone Mountain (Georgia), Lookout Mountain (Tennessee), and Mississippi until all sing: \"Free at last! free at last! thank God Almighty, we are free at last!\""}
                ]
            """.trimIndent(),
            definitionsJson = """
                [
                  {"term":"five score years ago","definition":"100 years before 1963, referring to Abraham Lincoln's 1863 Emancipation Proclamation."},
                  {"term":"promissory note / bad check","definition":"Constitutional guarantee of equality defaulted upon by America, yet \"we refuse to believe that the bank of justice is bankrupt.\""},
                  {"term":"tranquilizing drug of gradualism","definition":"Slow, delaying tactics that sedate calls for immediate racial justice and equal citizenship."},
                  {"term":"soul force / Amos 5:24","definition":"Nonviolent moral discipline (\"dignity and discipline\") paired with the biblical simile \"justice rolls down like waters\"."}
                ]
            """.trimIndent(),
            comparisonTableJson = """
                {
                  "headers":["Phrase / Allusion","Device / Source","Significance in Speech"],
                  "rows":[
                    ["\"a great American\"","Abraham Lincoln","Signed the Emancipation Proclamation 100 years prior"],
                    ["\"promissory note\" / \"bad check\"","Extended Metaphor","Civil rights framed as an unpaid constitutional debt"],
                    ["\"justice rolls down like waters\"","Simile + Amos 5:24","Justice must flow abundantly like a mighty stream"],
                    ["\"valley of segregation\"","Contrast Metaphor","Dark valley contrasted with sunlit path of racial justice"],
                    ["\"Stone Mountain\" / \"Lookout Mountain\"","Geographical Catalogue","Freedom ringing across North, West, and Deep South"]
                  ]
                }
            """.trimIndent(),
            keyPointsJson = """["Delivered August 28, 1963 in Washington, D.C. at the March on Washington for Jobs and Freedom.","King insists \"we refuse to believe that the bank of justice is bankrupt.\"","Governor of Alabama's lips are \"dripping with words of interposition and nullification\" (not silent).","Washington, D.C. is where the speech was delivered—it is NOT in the \"Let freedom ring from...\" mountain list."]""",
            revisionSummary = "Watch out for common exam traps: King refuses to believe justice's bank is bankrupt; Alabama's governor is NOT silent; Washington D.C. is NOT in the 'Let freedom ring' list.",
            bnTranslation = "মার্টিন লুথার কিং জুনিয়রের ১৯৬৩ সালের ঐতিহাসিক ভাষণে অহিংস 'আত্মিক শক্তি' (Soul Force), সাংবিধানিক সমতার প্রতিশ্রুতি পূরণের তাগিদ এবং বর্ণবৈষম্যহীন ভ্রাতৃত্ববোধের স্বপ্ন ফুটে উঠেছে।",
            hiTranslation = "मार्टिन लूथर किंग जूनियर के 1963 के ऐतिहासिक भाषण में अहिंसक 'आत्मिक बल' (Soul Force), संवैधानिक समानता की तत्काल मांग और रंगभेद से मुक्त भाईचारे का सपना प्रस्तुत किया गया है।",
            sourcePdfPath = PDF_ASSET_URI,
            sourcePdfName = PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        ),
        StudyMaterialEntity(
            id = "mat_aec1_5",
            chapterId = "ch_aec1_5",
            title = "1.5 Out of Business — R.K. Narayan (Modified Study Digest)",
            type = "DETAILED_NOTES",
            originalLanguage = "en",
            summary = "Short story from An Astrologer's Day and Other Stories (1947) tracing Malgudi gramophone agent Rama Rao's sudden ruin, crossword gambling obsession with The Captain, narrow escape, and fresh start.",
            sectionsJson = """
                [
                  {"heading":"1. Sudden Collapse of the Malgudi Agency","subheading":"A Chain of Distant Disasters","body":"A little over a year before the story opens, Rama Rao—approaching forty—loses his livelihood when the Northern Indian gramophone company for which he had worked as Malgudi agent for five years suddenly collapses. The crash strikes like a \"bolt from the blue\" after a chain of events: a Bombay financier's wife elopes with his cashier, the financier drives off a hill road (his car resting 300 feet below), a bank in Lahore crashes, and the gramophone factory folds."},
                  {"heading":"2. Domestic Austerity & Obsession with The Captain","subheading":"From 4,000-Rupee Dreams to 5-Rupee Desperation","body":"With savings gone, Rama Rao's wife cuts expenses by dismissing the cook and servant, shifting their children from a fashionable nursery school to a free school, letting out their Extension bungalow, and moving to a tiny house behind the Market. Discovering The Captain—a four-page crossword journal offering a 4,000-rupee weekly prize—at the Jubilee Reading Room, Rama Rao spends a rupee weekly while winners from Baluchistan, Dacca, and Ceylon claim prizes. When The Captain announces a special 8,000-rupee offer, he demands five rupees—nearly a week's food—for four entries covering four doubtful corners (HOPE/DOPE/ROPE)."},
                  {"heading":"3. Crisis on the Railway Track & Second Chance","subheading":"\"No, no. Never again.\"","body":"Finding numerous blunders on results day, he walks down Railway Station Road in despair and lies across the track awaiting the train from Trichinopoly. The train is delayed at least three hours because a goods train derailed three stations away. Thanking God, he runs home to find their Extension tenant wants to buy the bungalow immediately for cash. Estimating it at 4,500 rupees (\"four and a half thousand\"), Rama Rao plans to leave 4,000 rupees with his wife and take 500 rupees (\"the half thousand\") to Madras. Asked if he will spend it on crosswords, he swears emphatically: \"No, no. Never again.\""}
                ]
            """.trimIndent(),
            definitionsJson = """
                [
                  {"term":"The Captain","definition":"Four-page crossword journal at the Jubilee Reading Room (1 rupee/entry; 4,000-rupee weekly prize; 8,000-rupee special offer)."},
                  {"term":"\"atrocious\" five-rupee demand","definition":"Five rupees equalled nearly a week's food for Rama Rao's struggling household."},
                  {"term":"Trichinopoly train delay","definition":"A goods train derailed three stations away, blocking the track for 3+ hours and sparing Rama Rao's life."},
                  {"term":"\"four and a half thousand\" / \"half thousand\"","definition":"Estimated 4,500-rupee bungalow cash sale: 4,000 for his wife and 500 for Madras."}
                ]
            """.trimIndent(),
            comparisonTableJson = """
                {
                  "headers":["Stage of Story","Financial & Domestic State","Rama Rao's Mindset"],
                  "rows":[
                    ["Before Crash (5 yrs)","Malgudi agent for Northern Indian gramophone co.","Comfortable; children got new clothes every 3 months"],
                    ["After Lahore Bank Crash","Security deposit lost; moved behind the Market","Anxious; tormented by family's hopeful trust"],
                    ["Crossword Mania","Spends 1–5 rupees on The Captain puzzles","Alternating violently between hope and despair"],
                    ["Results & Recovery","Numerous blunders; bungalow sold for ₹4,500","Resilient renewal; vows \"No, no. Never again\""]
                  ]
                }
            """.trimIndent(),
            keyPointsJson = """["Published in An Astrologer's Day and Other Stories (1947).","The gramophone factory was in Northern India (collapsed after a Lahore bank crash).","Wife cut all 3 expenses: dismissed cook/servant, free school for children, rented out Extension bungalow.","On results day, Rama Rao's blunders were numerous; he later swore never to buy crossword entries again."]""",
            revisionSummary = "Chain of collapse: Bombay elopement -> financier's crash -> Lahore bank crash -> Northern Indian gramophone factory folds. Turning point: Trichinopoly train delayed 3+ hrs -> ₹4,500 cash bungalow sale -> ₹500 to Madras.",
            bnTranslation = "আর. কে. নারায়ণের 'Out of Business' গল্পে মালগুড়ির রামা রাওয়ের ব্যবসা ধ্বস, 'The Captain' ক্রসওয়ার্ড নেশার করুণ পরিণতি এবং ট্রেন বিলম্বে প্রাণে বেঁচে নতুন করে ঘুরে দাঁড়ানোর গল্প বর্ণিত হয়েছে।",
            hiTranslation = "आर. के. नारायण की कहानी 'Out of Business' में मालगुडी के रामा राव के व्यापार के पतन, 'The Captain' क्रॉसवर्ड की लत और अंत में नई आशा के साथ जीवन की नई शुरुआत का वर्णन है।",
            sourcePdfPath = PDF_ASSET_URI,
            sourcePdfName = PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        )
    )

    val mockTests = listOf(
        MockTestEntity(
            id = "test_aec1_model_paper",
            title = "AEC1 (English): Model Question Paper I (25 MCQs)",
            description = "Full 50-mark examination (25 questions × 2 marks) covering Hardy, Tagore, Premchand, Martin Luther King Jr., and R.K. Narayan.",
            scope = "SUBJECT",
            courseId = COURSE_ID,
            semesterId = SEMESTER_ID,
            subjectId = SUBJECT_ID,
            chapterId = "ch_aec1_1",
            durationMinutes = 25,
            totalMarks = 50,
            questionIdsJson = (1..25).joinToString(prefix = "[", postfix = "]") { "\"q_aec1_m_$it\"" }
        ),
        MockTestEntity(
            id = "test_aec1_trap_buster",
            title = "AEC1 (English): Trap-Buster Practice Exam (25 MCQs)",
            description = "25 audited \"Trap-Buster\" MCQs fixing common past-paper errors and factual slips across all 5 prescribed texts.",
            scope = "SUBJECT",
            courseId = COURSE_ID,
            semesterId = SEMESTER_ID,
            subjectId = SUBJECT_ID,
            chapterId = "ch_aec1_1",
            durationMinutes = 25,
            totalMarks = 50,
            questionIdsJson = (1..25).joinToString(prefix = "[", postfix = "]") { "\"q_aec1_tb_$it\"" }
        )
    )

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existingChapters = dao.observeApprovedChapters().first()
            .filter { it.subjectId == SUBJECT_ID }
        if (dao.countChaptersForSubject(SUBJECT_ID) < chapters.size) {
            dao.insertSubject(subject)
            dao.insertChapters(chapters)
            dao.insertStudyMaterials(materials)
            val baseTime = 1_800_100_000_000L
            val orderedQuestions = EnglishAec1Questions.all.mapIndexed { idx, q ->
                q.copy(createdAt = baseTime - idx * 1000L)
            }
            dao.insertQuestions(orderedQuestions)
            dao.insertMockTests(mockTests)
        } else if (existingChapters.any { it.sourcePdfName != PDF_DISPLAY_NAME }) {
            dao.insertSubject(subject)
            dao.insertChapters(chapters)
            dao.insertStudyMaterials(materials)
        }
    }
}
