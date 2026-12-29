package com.example.data.local

import java.util.Calendar

data class CuExamRoutineRow(
    val dateBn: String,
    val paperTitle: String,
    val timeBn: String,
    val centreType: String, // HOME or AWAY
    val noteBn: String = ""
)

data class CuCoreCourseDay(
    val dateBn: String,
    val firstHalfSubjects: String,
    val secondHalfSubjects: String
)

data class CuExamStreamSchedule(
    val id: String,
    val chipLabel: String,
    val titleBn: String,
    val refCode: String,
    val rows: List<CuExamRoutineRow>,
    val practicalNoteBn: String = "",
    val coreDays: List<CuCoreCourseDay> = emptyList()
)

object CuExamRoutine2026SeedData {
    const val NOTICE_ID = "notice_cu_sem1_exam_routine_2026"
    const val ASSET_PDF_PATH = "asset://cu_sem1_exam_routine_2026.pdf"
    const val PDF_FILE_NAME = "CU_Sem1_Exam_Routine_2026_CCF.pdf"

    val commonRows = listOf(
        CuExamRoutineRow(
            dateBn = "মঙ্গলবার, ৫ জানুয়ারি ২০২৭",
            paperTitle = "AEC (ভাষা পেপার)",
            timeBn = "সকাল ৯টা • দুপুর ১টা • সন্ধ্যা ৬টা",
            centreType = "HOME",
            noteBn = "Morning: 9:00 AM | Day: 1:00 PM | Evening: 6:00 PM"
        ),
        CuExamRoutineRow(
            dateBn = "বুধবার, ৬ জানুয়ারি ২০২৭",
            paperTitle = "CVAC — ENVS (পরিবেশ বিদ্যা)",
            timeBn = "সকাল ৯টা • দুপুর ১টা • সন্ধ্যা ৬টা",
            centreType = "HOME",
            noteBn = "Morning: 9:00 AM | Day: 1:00 PM | Evening: 6:00 PM"
        ),
        CuExamRoutineRow(
            dateBn = "বৃহস্পতিবার, ৭ জানুয়ারি ২০২৭",
            paperTitle = "CVAC — Constitutional Values (সংবিধানিক মূল্যবোধ)",
            timeBn = "সকাল ৯টা • দুপুর ১টা • সন্ধ্যা ৬টা",
            centreType = "HOME",
            noteBn = "Morning: 9:00 AM | Day: 1:00 PM | Evening: 6:00 PM"
        )
    )

    val streamSchedules = listOf(
        CuExamStreamSchedule(
            id = "4y_ba_bsc",
            chipLabel = "4Y B.A/B.Sc",
            titleBn = "৪ বছরের B.A. / B.Sc. (Honours / Major) সেমিস্টার-১",
            refCode = "CE/Allot/Sem-I/CCF/26/90",
            rows = commonRows + listOf(
                CuExamRoutineRow("শনিবার, ৯ জানুয়ারি ২০২৭", "DSCC-1", "সকাল ১০:০০টা", "AWAY"),
                CuExamRoutineRow("সোমবার, ১১ জানুয়ারি ২০২৭", "SEC-1", "সকাল ১০:০০টা", "AWAY"),
                CuExamRoutineRow("শুক্রবার, ২২ জানুয়ারি ২০২৭", "MN-1 (Minor)", "সকাল ১০:০০টা", "HOME")
            ),
            practicalNoteBn = "প্র্যাকটিক্যাল পরীক্ষা: DSCC ও SEC অন্য কলেজে (Away Centre) এবং Minor নিজের কলেজে (Home Centre) — ২৮ জানুয়ারি থেকে ৬ ফেব্রুয়ারি ২০২৭।"
        ),
        CuExamStreamSchedule(
            id = "3y_ba_bsc",
            chipLabel = "3Y B.A/B.Sc",
            titleBn = "৩ বছরের B.A. / B.Sc. (MDC / General) সেমিস্টার-১",
            refCode = "CE/Allot/Sem-I/CCF/26/91",
            rows = commonRows,
            coreDays = listOf(
                CuCoreCourseDay(
                    dateBn = "সোমবার, ১৮ জানুয়ারি ২০২৭",
                    firstHalfSubjects = "Statistics, Physiology, English",
                    secondHalfSubjects = "Anthropology, Computer Science, Bengali, Hindi, Urdu, French, Linguistics"
                ),
                CuCoreCourseDay(
                    dateBn = "মঙ্গলবার, ১৯ জানুয়ারি ২০২৭",
                    firstHalfSubjects = "Geology, Electronics, Political Science, Library & Information Studies",
                    secondHalfSubjects = "Geography, Molecular Biology, Psychology, Philosophy, Microbiology, Journalism & Mass Communication"
                ),
                CuCoreCourseDay(
                    dateBn = "বুধবার, ২০ জানুয়ারি ২০২৭",
                    firstHalfSubjects = "Chemistry, Sociology, Defense Studies, Music, Household Art, Pali, Arabic, Persian, Sanskrit, Biochemistry",
                    secondHalfSubjects = "Botany, Economics, Food & Nutrition"
                ),
                CuCoreCourseDay(
                    dateBn = "বৃহস্পতিবার, ২১ জানুয়ারি ২০২৭",
                    firstHalfSubjects = "Physics, Zoology, Education, Home Science Extension Education, Social Science, Film Studies, Physical Education, Human Rights, Russian, Women Studies",
                    secondHalfSubjects = "Human Development, History, Ancient Indian & World History, Islamic History & Culture, Mathematics, Environmental Science"
                )
            ),
            practicalNoteBn = "Core Course 1 পরীক্ষা অন্য কলেজে (Away Centre): ১ম অর্ধ সকাল ১০:০০টা, ২য় অর্ধ দুপুর ২:০০টা। প্র্যাকটিক্যাল নিজের কলেজে — ২৮ জানুয়ারি থেকে ৬ ফেব্রুয়ারি ২০২৭।"
        ),
        CuExamStreamSchedule(
            id = "4y_voc",
            chipLabel = "4Y Voc",
            titleBn = "৪ বছরের B.A. / B.Sc. / B.Com. (Vocational) সেমিস্টার-১",
            refCode = "CE/Allot/Sem-I/CCF/26/92",
            rows = commonRows + listOf(
                CuExamRoutineRow("শনিবার, ৯ জানুয়ারি ২০২৭", "DSCC-1 (Core Vocational)", "সকাল ১০:০০টা", "AWAY"),
                CuExamRoutineRow("সোমবার, ১১ জানুয়ারি ২০২৭", "SEC-1 (Core Vocational)", "সকাল ১০:০০টা", "AWAY"),
                CuExamRoutineRow("শুক্রবার, ২২ জানুয়ারি ২০২৭", "MN-1 (Humanities / Science)", "সকাল ১০:০০টা", "HOME"),
                CuExamRoutineRow("সোমবার, ২৫ জানুয়ারি ২০২৭", "MN-1: Principles & Practice of Management (Commerce)", "১ম অর্ধ: সকাল ১০টা • ২য় অর্ধ: দুপুর ২টা", "HOME")
            ),
            practicalNoteBn = "প্র্যাকটিক্যাল পরীক্ষা: DSCC, SEC ও Minor ২৮ জানুয়ারি থেকে ৬ ফেব্রুয়ারি ২০২৭ (UGBOS নিয়ম অনুযায়ী Away/Home Centre)।"
        ),
        CuExamStreamSchedule(
            id = "4y_bcom",
            chipLabel = "4Y B.Com",
            titleBn = "৪ বছরের B.Com. (Honours) সেমিস্টার-১",
            refCode = "CE/Allot/Sem-I/CCF/26/93",
            rows = commonRows + listOf(
                CuExamRoutineRow("শনিবার, ৯ জানুয়ারি ২০২৭", "Financial Accounting I [DSCC-1]", "দুপুর ২:০০টা", "AWAY"),
                CuExamRoutineRow("সোমবার, ১১ জানুয়ারি ২০২৭", "Entrepreneurship Development [SEC-1]", "দুপুর ২:০০টা", "AWAY"),
                CuExamRoutineRow("সোমবার, ২৫ জানুয়ারি ২০২৭", "Principles & Practice of Management [Minor MN-1]", "১ম অর্ধ: সকাল ১০টা • ২য় অর্ধ: দুপুর ২টা", "HOME")
            ),
            practicalNoteBn = "থিওরি DSCC/SEC অন্য কলেজে (Away Centre) এবং Minor নিজের কলেজে (Home Centre)।"
        ),
        CuExamStreamSchedule(
            id = "3y_bcom",
            chipLabel = "3Y B.Com",
            titleBn = "৩ বছরের B.Com. (MDC / General) সেমিস্টার-১",
            refCode = "CE/Allot/Sem-I/CCF/26/94",
            rows = commonRows + listOf(
                CuExamRoutineRow("সোমবার, ১৮ জানুয়ারি ২০২৭", "Financial Accounting I [MDC-1]", "দুপুর ২:০০টা", "AWAY"),
                CuExamRoutineRow("বুধবার, ২০ জানুয়ারি ২০২৭", "Entrepreneurship Development [SEC-1]", "দুপুর ২:০০টা", "AWAY"),
                CuExamRoutineRow("শুক্রবার, ২২ জানুয়ারি ২০২৭", "Principles & Practice of Management [Minor MN-1]", "দুপুর ২:০০টা", "HOME")
            ),
            practicalNoteBn = "থিওরি MDC/SEC অন্য কলেজে (Away Centre) এবং Minor নিজের কলেজে (Home Centre)।"
        )
    )

    val durationRules = listOf(
        Triple("≤ ২৫ নম্বর (Non-MCQ)", "≤ ৫০ নম্বর (MCQ)", "১ ঘণ্টা"),
        Triple("> ২৫ – ≤ ৫০ (Non-MCQ)", "> ৫০ – ≤ ১০০ (MCQ)", "২ ঘণ্টা"),
        Triple("> ৫০ – ≤ ৭৫ (Non-MCQ)", "প্রযোজ্য নয়", "৩ ঘণ্টা"),
        Triple("> ৭৫ – ≤ ১০০ (Non-MCQ)", "প্রযোজ্য নয়", "৪ ঘণ্টা")
    )

    val importantRulesBn = listOf(
        "অ্যাডমিট কার্ড ছাড়া কোনো পরীক্ষার্থীকে পরীক্ষায় বসতে দেওয়া হবে না।",
        "অ্যাডমিট কার্ডে লেখা তারিখ, সময়, বিষয়, পেপার ও গ্রুপ অনুযায়ী পরীক্ষা দিতে হবে।",
        "Home Centre = নিজের কলেজ (AEC, CVAC ও Minor পরীক্ষা এখানে হবে)।",
        "Away Centre = অন্য কলেজ (DSCC, SEC ও Core/MDC থিওরি পরীক্ষা এখানে হবে)।",
        "Internal / Continuous Assessment ও Tutorial-এর তারিখ আগেই কলেজ পোর্টালে জানানো হয়েছে (CE/RMCC/26/25/XLVIII dt. 06.11.2026)।",
        "অনিবার্য কারণে বিশ্ববিদ্যালয় কর্তৃপক্ষ এই রুটিন পরিবর্তন করতে পারে।"
    )

    fun buildNoticeEntity(): CollegeNoticeEntity {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 18, 17, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return CollegeNoticeEntity(
            id = NOTICE_ID,
            title = "কলকাতা বিশ্ববিদ্যালয় সেমিস্টার-১ পরীক্ষার রুটিন ২০২৬ (সহজ বাংলায়)",
            category = "EXAM_ROUTINE",
            summary = "৪ ও ৩ বছরের B.A., B.Sc., B.Com. ও Vocational (CCF 2022) — ৫ থেকে ২৫ জানুয়ারি ২০২৭ • নিজের কলেজ ও অন্য কলেজের সম্পূর্ণ বাংলা তালিকা।",
            body = """
                কলকাতা বিশ্ববিদ্যালয় (University of Calcutta)
                সেমিস্টার-১ তাত্ত্বিক পরীক্ষার রুটিন ২০২৬ (CCF 2022)
                প্রকাশের তারিখ: ১৮ ডিসেম্বর ২০২৬ • সেনেট হাউস, কলকাতা

                ━━━━━━━━━━━━━━━━━━━━━━
                সবার জন্য একই তারিখ (নিজের কলেজ / Home Centre)
                ━━━━━━━━━━━━━━━━━━━━━━
                • মঙ্গলবার, ৫ জানুয়ারি ২০২৭ — AEC (ভাষা পেপার)
                • বুধবার, ৬ জানুয়ারি ২০২৭ — CVAC: ENVS (পরিবেশ বিদ্যা)
                • বৃহস্পতিবার, ৭ জানুয়ারি ২০২৭ — CVAC: Constitutional Values (সংবিধানিক মূল্যবোধ)
                সময়: Morning Shift সকাল ৯:০০টা | Day Shift দুপুর ১:০০টা | Evening Shift সন্ধ্যা ৬:০০টা

                ━━━━━━━━━━━━━━━━━━━━━━
                ১) ৪ বছরের B.A./B.Sc. (Honours / Major)
                ━━━━━━━━━━━━━━━━━━━━━━
                • ৯ জানুয়ারি (শনিবার) — DSCC-1 — সকাল ১০:০০টা (অন্য কলেজ)
                • ১১ জানুয়ারি (সোমবার) — SEC-1 — সকাল ১০:০০টা (অন্য কলেজ)
                • ২২ জানুয়ারি (শুক্রবার) — MN-1 (Minor) — সকাল ১০:০০টা (নিজের কলেজ)

                ━━━━━━━━━━━━━━━━━━━━━━
                ২) ৩ বছরের B.A./B.Sc. — Core Course 1 (অন্য কলেজ)
                (১ম অর্ধ: সকাল ১০:০০টা | ২য় অর্ধ: দুপুর ২:০০টা)
                ━━━━━━━━━━━━━━━━━━━━━━
                • ১৮ জানুয়ারি (সোমবার):
                  ১ম অর্ধ: Statistics, Physiology, English
                  ২য় অর্ধ: Anthropology, Computer Science, Bengali, Hindi, Urdu, French, Linguistics
                • ১৯ জানুয়ারি (মঙ্গলবার):
                  ১ম অর্ধ: Geology, Electronics, Political Science, Library & Info. Studies
                  ২য় অর্ধ: Geography, Molecular Biology, Psychology, Philosophy, Microbiology, Journalism
                • ২০ জানুয়ারি (বুধবার):
                  ১ম অর্ধ: Chemistry, Sociology, Defense Studies, Music, Household Art, Pali, Arabic, Persian, Sanskrit, Biochemistry
                  ২য় অর্ধ: Botany, Economics, Food & Nutrition
                • ২১ জানুয়ারি (বৃহস্পতিবার):
                  ১ম অর্ধ: Physics, Zoology, Education, Home Science Ext., Social Science, Film Studies, Physical Education, Human Rights, Russian, Women Studies
                  ২য় অর্ধ: Human Development, History, AIWH, Islamic History & Culture, Mathematics, Environmental Science

                ━━━━━━━━━━━━━━━━━━━━━━
                ৩) ৪ বছরের Vocational (B.A./B.Sc./B.Com.)
                ━━━━━━━━━━━━━━━━━━━━━━
                • ৯ জানুয়ারি (শনিবার) — DSCC-1 — সকাল ১০:০০টা (অন্য কলেজ)
                • ১১ জানুয়ারি (সোমবার) — SEC-1 — সকাল ১০:০০টা (অন্য কলেজ)
                • ২২ জানুয়ারি (শুক্রবার) — MN-1 (Humanities/Science) — সকাল ১০:০০টা (নিজের কলেজ)
                • ২৫ জানুয়ারি (সোমবার) — MN-1 Principles & Practice of Management (Commerce) — ১ম অর্ধ ১০টা / ২য় অর্ধ ২টা (নিজের কলেজ)

                ━━━━━━━━━━━━━━━━━━━━━━
                ৪) ৪ বছরের B.Com. (Honours)
                ━━━━━━━━━━━━━━━━━━━━━━
                • ৯ জানুয়ারি (শনিবার) — Financial Accounting I [DSCC-1] — দুপুর ২:০০টা (অন্য কলেজ)
                • ১১ জানুয়ারি (সোমবার) — Entrepreneurship Development [SEC-1] — দুপুর ২:০০টা (অন্য কলেজ)
                • ২৫ জানুয়ারি (সোমবার) — Principles & Practice of Management [MN-1] — ১০টা / ২টা (নিজের কলেজ)

                ━━━━━━━━━━━━━━━━━━━━━━
                ৫) ৩ বছরের B.Com. (MDC / General)
                ━━━━━━━━━━━━━━━━━━━━━━
                • ১৮ জানুয়ারি (সোমবার) — Financial Accounting I [MDC-1] — দুপুর ২:০০টা (অন্য কলেজ)
                • ২০ জানুয়ারি (বুধবার) — Entrepreneurship Development [SEC-1] — দুপুর ২:০০টা (অন্য কলেজ)
                • ২২ জানুয়ারি (শুক্রবার) — Principles & Practice of Management [MN-1] — দুপুর ২:০০টা (নিজের কলেজ)

                ━━━━━━━━━━━━━━━━━━━━━━
                পরীক্ষার সময়কাল (Full Marks অনুযায়ী)
                ━━━━━━━━━━━━━━━━━━━━━━
                • ১ ঘণ্টা: Non-MCQ ≤ ২৫ অথবা MCQ ≤ ৫০
                • ২ ঘণ্টা: Non-MCQ ২৬–৫০ অথবা MCQ ৫১–১০০
                • ৩ ঘণ্টা: Non-MCQ ৫১–৭৫
                • ৪ ঘণ্টা: Non-MCQ ৭৬–১০০

                প্র্যাকটিক্যাল পরীক্ষা: ২৮ জানুয়ারি – ৬ ফেব্রুয়ারি ২০২৭।
                জরুরি নিয়ম: অ্যাডমিট কার্ড ছাড়া পরীক্ষায় বসতে দেওয়া হবে না।
            """.trimIndent(),
            courseId = "ALL",
            semesterId = "ALL",
            pdfPath = ASSET_PDF_PATH,
            pdfFileName = PDF_FILE_NAME,
            isPinned = true,
            publishedBy = "Controller of Examinations, University of Calcutta (বাংলায় EduNova®)",
            publishedAt = cal.timeInMillis
        )
    }

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existing = dao.getCollegeNoticeById(NOTICE_ID)
        val fresh = buildNoticeEntity()
        if (existing == null || existing.pdfPath != ASSET_PDF_PATH) {
            dao.insertCollegeNotice(fresh)
        }
    }
}
