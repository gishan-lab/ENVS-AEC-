package com.example.data.local

/**
 * Idempotent seed catalog for India-wide States, UG/PG Courses,
 * Universities, Colleges, and Academic Sessions.
 *
 * Existing Bankim Sardar College / CU / DU / JU records remain intact so
 * no pre-existing curriculum links, PDFs, or mock tests are disrupted.
 */
object IndiaInstitutionSeedData {

    fun defaultStates(): List<StateEntity> = listOf(
        StateEntity("state_wb", "WB", "West Bengal", 1),
        StateEntity("state_dl", "DL", "Delhi", 2),
        StateEntity("state_mh", "MH", "Maharashtra", 3),
        StateEntity("state_ka", "KA", "Karnataka", 4),
        StateEntity("state_tn", "TN", "Tamil Nadu", 5),
        StateEntity("state_up", "UP", "Uttar Pradesh", 6),
        StateEntity("state_br", "BR", "Bihar", 7),
        StateEntity("state_as", "AS", "Assam", 8),
        StateEntity("state_od", "OD", "Odisha", 9),
        StateEntity("state_gj", "GJ", "Gujarat", 10),
        StateEntity("state_rj", "RJ", "Rajasthan", 11),
        StateEntity("state_kl", "KL", "Kerala", 12),
        StateEntity("state_tg", "TG", "Telangana", 13),
        StateEntity("state_jh", "JH", "Jharkhand", 14),
        StateEntity("state_pb", "PB", "Punjab", 15),
        StateEntity("state_mp", "MP", "Madhya Pradesh", 16),
        StateEntity("state_uk", "UK", "Uttarakhand", 17),
        StateEntity("state_hp", "HP", "Himachal Pradesh", 18),
        StateEntity("state_ap", "AP", "Andhra Pradesh", 19),
        StateEntity("state_tr", "TR", "Tripura", 20)
    )

    fun defaultCourses(): List<CourseEntity> = listOf(
        CourseEntity("course_ba", "BA", "Bachelor of Arts", "Humanities, Economics, Literature & Constitutional Studies", 1, "UG"),
        CourseEntity("course_bsc", "BSc", "Bachelor of Science", "Computer Science, Physics, Mathematics & Life Sciences", 2, "UG"),
        CourseEntity("course_bcom", "BCom", "Bachelor of Commerce", "Financial Accounting, Corporate Law & Business Economics", 3, "UG"),
        CourseEntity("course_bca", "BCA", "Bachelor of Computer Applications", "Programming, DBMS, Web Engineering & Software Systems", 4, "UG"),
        CourseEntity("course_bsw", "BSW", "Bachelor of Social Work", "Community Development, Social Policy & Field Practice", 5, "UG"),
        CourseEntity("course_ma", "MA", "Master of Arts", "Postgraduate Humanities, Languages, History & Political Science", 6, "PG"),
        CourseEntity("course_msc", "MSc", "Master of Science", "Postgraduate Sciences, Data Science & Environmental Studies", 7, "PG"),
        CourseEntity("course_mcom", "MCom", "Master of Commerce", "Postgraduate Finance, Taxation, Audit & Management", 8, "PG")
    )

    fun defaultAcademicSessions(): List<AcademicSessionEntity> = listOf(
        AcademicSessionEntity("sess_2024_25", "2024-25", true, 1),
        AcademicSessionEntity("sess_2025_26", "2025-26", true, 2),
        AcademicSessionEntity("sess_2026_27", "2026-27", true, 3),
        AcademicSessionEntity("sess_2027_28", "2027-28", true, 4)
    )

    fun defaultUniversities(): List<UniversityEntity> {
        val allUgPg = "course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom"
        return listOf(
            // Preserve existing IDs so current students/subjects/PDFs keep working seamlessly
            UniversityEntity("univ_cu_ba", "course_ba", "University of Calcutta", "CU", "Kolkata", "state_wb", true, allUgPg),
            UniversityEntity("univ_du_ba", "course_ba", "University of Delhi", "DU", "New Delhi", "state_dl", true, allUgPg),
            UniversityEntity("univ_ju_bsc", "course_bsc", "Jadavpur University", "JU", "Kolkata", "state_wb", true, "course_ba,course_bsc,course_bca,course_ma,course_msc"),
            UniversityEntity("univ_du_bcom", "course_bcom", "University of Delhi (Commerce)", "DU-COM", "New Delhi", "state_dl", true, "course_bcom,course_mcom"),
            // Additional major recognized universities across India
            UniversityEntity("univ_wbsu", "course_ba", "West Bengal State University", "WBSU", "Barasat", "state_wb", true, allUgPg),
            UniversityEntity("univ_vu", "course_ba", "Vidyasagar University", "VU", "Midnapore", "state_wb", true, allUgPg),
            UniversityEntity("univ_bu", "course_ba", "The University of Burdwan", "BU", "Bardhaman", "state_wb", true, allUgPg),
            UniversityEntity("univ_klyu", "course_ba", "University of Kalyani", "KU", "Kalyani", "state_wb", true, allUgPg),
            UniversityEntity("univ_nbu", "course_ba", "University of North Bengal", "NBU", "Siliguri", "state_wb", true, allUgPg),
            UniversityEntity("univ_rbu", "course_ba", "Rabindra Bharati University", "RBU", "Kolkata", "state_wb", true, "course_ba,course_ma,course_bsw"),
            UniversityEntity("univ_jnu", "course_ma", "Jawaharlal Nehru University", "JNU", "New Delhi", "state_dl", true, "course_ba,course_ma,course_msc"),
            UniversityEntity("univ_mu", "course_bcom", "University of Mumbai", "MU", "Mumbai", "state_mh", true, allUgPg),
            UniversityEntity("univ_sppu", "course_bsc", "Savitribai Phule Pune University", "SPPU", "Pune", "state_mh", true, allUgPg),
            UniversityEntity("univ_bcu", "course_bca", "Bengaluru City University", "BCU", "Bengaluru", "state_ka", true, allUgPg),
            UniversityEntity("univ_unom", "course_bsc", "University of Madras", "UNOM", "Chennai", "state_tn", true, allUgPg),
            UniversityEntity("univ_bhu", "course_ba", "Banaras Hindu University", "BHU", "Varanasi", "state_up", true, allUgPg),
            UniversityEntity("univ_pu", "course_ba", "Patna University", "PU", "Patna", "state_br", true, allUgPg),
            UniversityEntity("univ_gau", "course_ba", "Gauhati University", "GU", "Guwahati", "state_as", true, allUgPg),
            UniversityEntity("univ_uu", "course_ba", "Utkal University", "UU", "Bhubaneswar", "state_od", true, allUgPg),
            UniversityEntity("univ_guj", "course_bcom", "Gujarat University", "GUJ", "Ahmedabad", "state_gj", true, allUgPg),
            UniversityEntity("univ_ru", "course_ba", "University of Rajasthan", "RU", "Jaipur", "state_rj", true, allUgPg),
            UniversityEntity("univ_uok", "course_bsc", "University of Kerala", "UoK", "Thiruvananthapuram", "state_kl", true, allUgPg),
            UniversityEntity("univ_ou", "course_ba", "Osmania University", "OU", "Hyderabad", "state_tg", true, allUgPg)
        )
    }

    fun defaultColleges(): List<CollegeEntity> {
        val allUg = "course_ba,course_bsc,course_bcom,course_bca,course_bsw"
        val allUgPg = "$allUg,course_ma,course_msc,course_mcom"
        return listOf(
            // University of Calcutta
            CollegeEntity("col_bankim_sardar", "univ_cu_ba", "state_wb", "Bankim Sardar College", "BSC", "Tangrakhali", allUg, true),
            CollegeEntity("col_scottish_church", "univ_cu_ba", "state_wb", "Scottish Church College", "SCC", "Kolkata", allUgPg, true),
            CollegeEntity("col_asutosh", "univ_cu_ba", "state_wb", "Asutosh College", "AC", "Kolkata", allUgPg, true),
            CollegeEntity("col_lady_brabourne", "univ_cu_ba", "state_wb", "Lady Brabourne College", "LBC", "Kolkata", "course_ba,course_bsc,course_ma,course_msc", true),
            CollegeEntity("col_st_xaviers_kol", "univ_cu_ba", "state_wb", "St. Xavier's College (Kolkata)", "SXC", "Kolkata", allUgPg, true),
            CollegeEntity("col_vidyasagar_kol", "univ_cu_ba", "state_wb", "Vidyasagar College", "VC", "Kolkata", allUg, true),
            CollegeEntity("col_dinabandhu_andrews", "univ_cu_ba", "state_wb", "Dinabandhu Andrews College", "DAC", "Kolkata", allUg, true),
            CollegeEntity("col_fakir_chand", "univ_cu_ba", "state_wb", "Fakir Chand College", "FCC", "Diamond Harbour", allUgPg, true),
            CollegeEntity("col_barasat_govt", "univ_wbsu", "state_wb", "Barasat Government College", "BGC", "Barasat", allUgPg, true),
            CollegeEntity("col_basirhat", "univ_wbsu", "state_wb", "Basirhat College", "BC", "Basirhat", allUg, true),
            CollegeEntity("col_midnapore", "univ_vu", "state_wb", "Midnapore College", "MC", "Midnapore", allUgPg, true),
            CollegeEntity("col_burdwan_raj", "univ_bu", "state_wb", "Burdwan Raj College", "BRC", "Bardhaman", allUg, true),
            CollegeEntity("col_kalyani_maha", "univ_klyu", "state_wb", "Kalyani Mahavidyalaya", "KM", "Kalyani", allUg, true),
            CollegeEntity("col_siliguri", "univ_nbu", "state_wb", "Siliguri College", "SC", "Siliguri", allUg, true),
            CollegeEntity("col_rbu_campus", "univ_rbu", "state_wb", "Rabindra Bharati University Campus", "RBU-C", "Kolkata", "course_ba,course_ma,course_bsw", true),
            CollegeEntity("col_ju_main", "univ_ju_bsc", "state_wb", "Jadavpur University Main Campus", "JU-M", "Kolkata", "course_ba,course_bsc,course_bca,course_ma,course_msc", true),
            // University of Delhi
            CollegeEntity("col_hindu_du", "univ_du_ba", "state_dl", "Hindu College", "HC-DU", "New Delhi", allUgPg, true),
            CollegeEntity("col_miranda_du", "univ_du_ba", "state_dl", "Miranda House", "MH-DU", "New Delhi", "course_ba,course_bsc,course_ma,course_msc", true),
            CollegeEntity("col_hansraj_du", "univ_du_ba", "state_dl", "Hansraj College", "HRC-DU", "New Delhi", allUgPg, true),
            CollegeEntity("col_srcc_du", "univ_du_bcom", "state_dl", "Shri Ram College of Commerce", "SRCC", "New Delhi", "course_bcom,course_mcom", true),
            CollegeEntity("col_jnu_campus", "univ_jnu", "state_dl", "JNU Main Academic Complex", "JNU-M", "New Delhi", "course_ba,course_ma,course_msc", true),
            // Maharashtra
            CollegeEntity("col_xaviers_mum", "univ_mu", "state_mh", "St. Xavier's College (Mumbai)", "SXC-M", "Mumbai", allUgPg, true),
            CollegeEntity("col_mithibai_mum", "univ_mu", "state_mh", "Mithibai College", "MIT-M", "Mumbai", allUgPg, true),
            CollegeEntity("col_fergusson_pune", "univ_sppu", "state_mh", "Fergusson College", "FC-P", "Pune", allUgPg, true),
            // Karnataka
            CollegeEntity("col_st_josephs_blr", "univ_bcu", "state_ka", "St. Joseph's University College", "SJU", "Bengaluru", allUgPg, true),
            // Tamil Nadu
            CollegeEntity("col_loyola_che", "univ_unom", "state_tn", "Loyola College", "LC-C", "Chennai", allUgPg, true),
            // Uttar Pradesh
            CollegeEntity("col_bhu_arts", "univ_bhu", "state_up", "BHU Faculty of Arts & Social Sciences", "BHU-A", "Varanasi", allUgPg, true),
            // Bihar, Assam, Odisha, Gujarat, Rajasthan, Kerala, Telangana
            CollegeEntity("col_patna_coll", "univ_pu", "state_br", "Patna College", "PC", "Patna", allUgPg, true),
            CollegeEntity("col_cotton_guw", "univ_gau", "state_as", "Cotton University College", "CU-G", "Guwahati", allUgPg, true),
            CollegeEntity("col_ravenshaw_ut", "univ_uu", "state_od", "Utkal University Affiliated College", "UU-C", "Bhubaneswar", allUgPg, true),
            CollegeEntity("col_st_xaviers_ahm", "univ_guj", "state_gj", "St. Xavier's College (Ahmedabad)", "SXC-A", "Ahmedabad", allUgPg, true),
            CollegeEntity("col_maharaja_jai", "univ_ru", "state_rj", "University Maharaja College", "UMC", "Jaipur", allUg, true),
            CollegeEntity("col_univ_coll_tvm", "univ_uok", "state_kl", "University College Thiruvananthapuram", "UC-T", "Thiruvananthapuram", allUgPg, true),
            CollegeEntity("col_nizam_hyd", "univ_ou", "state_tg", "Nizam College", "NC-H", "Hyderabad", allUgPg, true)
        )
    }

    fun defaultAdditionalSemesters(): List<SemesterEntity> = listOf(
        SemesterEntity("sem_cu_ba_3", "univ_cu_ba", 3, "3rd Semester"),
        SemesterEntity("sem_cu_ba_4", "univ_cu_ba", 4, "4th Semester"),
        SemesterEntity("sem_cu_ba_5", "univ_cu_ba", 5, "5th Semester"),
        SemesterEntity("sem_cu_ba_6", "univ_cu_ba", 6, "6th Semester"),
        SemesterEntity("sem_du_ba_2", "univ_du_ba", 2, "2nd Semester"),
        SemesterEntity("sem_du_ba_3", "univ_du_ba", 3, "3rd Semester"),
        SemesterEntity("sem_du_ba_4", "univ_du_ba", 4, "4th Semester"),
        SemesterEntity("sem_ju_bsc_3", "univ_ju_bsc", 3, "3rd Semester"),
        SemesterEntity("sem_ju_bsc_4", "univ_ju_bsc", 4, "4th Semester"),
        SemesterEntity("sem_du_bcom_2", "univ_du_bcom", 2, "2nd Semester"),
        SemesterEntity("sem_wbsu_1", "univ_wbsu", 1, "1st Semester"),
        SemesterEntity("sem_wbsu_2", "univ_wbsu", 2, "2nd Semester"),
        SemesterEntity("sem_vu_1", "univ_vu", 1, "1st Semester"),
        SemesterEntity("sem_bu_1", "univ_bu", 1, "1st Semester"),
        SemesterEntity("sem_klyu_1", "univ_klyu", 1, "1st Semester"),
        SemesterEntity("sem_nbu_1", "univ_nbu", 1, "1st Semester"),
        SemesterEntity("sem_mu_1", "univ_mu", 1, "1st Semester"),
        SemesterEntity("sem_sppu_1", "univ_sppu", 1, "1st Semester"),
        SemesterEntity("sem_bcu_1", "univ_bcu", 1, "1st Semester"),
        SemesterEntity("sem_bhu_1", "univ_bhu", 1, "1st Semester"),
        SemesterEntity("sem_unom_1", "univ_unom", 1, "1st Semester"),
        SemesterEntity("sem_pu_1", "univ_pu", 1, "1st Semester"),
        SemesterEntity("sem_gau_1", "univ_gau", 1, "1st Semester"),
        SemesterEntity("sem_uu_1", "univ_uu", 1, "1st Semester"),
        SemesterEntity("sem_guj_1", "univ_guj", 1, "1st Semester"),
        SemesterEntity("sem_ru_1", "univ_ru", 1, "1st Semester"),
        SemesterEntity("sem_uok_1", "univ_uok", 1, "1st Semester"),
        SemesterEntity("sem_ou_1", "univ_ou", 1, "1st Semester")
    )

    suspend fun seedIfMissing(dao: ScholarDao) {
        if (dao.getStateCount() == 0) {
            dao.insertStates(defaultStates())
        }
        if (dao.getAcademicSessionCount() == 0) {
            dao.insertAcademicSessions(defaultAcademicSessions())
        }
        // Always ensure all 8 core UG/PG courses exist without overwriting admin edits
        dao.insertCoursesIgnoreExisting(defaultCourses())
        // Ensure additional universities & colleges exist without clobbering existing rows
        dao.insertUniversitiesIgnoreExisting(defaultUniversities())
        if (dao.getCollegeCount() == 0) {
            dao.insertColleges(defaultColleges())
        } else {
            dao.insertCollegesIgnoreExisting(defaultColleges())
        }
        dao.insertSemestersIgnoreExisting(defaultAdditionalSemesters())
        // Ensure every existing university has a clean stateId & Bankim Sardar College is mapped cleanly
        dao.backfillLegacyUniversityStateAndCourses()
        // Ensure existing users missing state/college/session remain linked properly where appropriate
        dao.ensureLegacyCollegeNamesNormalized()
    }
}
