package com.example

import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.data.repository.ScholarRepository
import com.example.domain.CertificateEligibilityStatus
import com.example.domain.CertificateEngine
import com.example.domain.ExamCompletionStatus
import com.example.domain.VerificationValidity
import com.example.util.QrCodeGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CertificateSystemTest {

    private fun createEnv(): Pair<ScholarRepository, FakeScholarDao> {
        val dao = FakeScholarDao()
        val prefs = FakePreferencesStore()
        return ScholarRepository(dao, prefs) to dao
    }

    private suspend fun seedStudent(
        repo: ScholarRepository,
        name: String,
        email: String
    ): UserEntity {
        val res = repo.registerUser(
            fullName = name,
            email = email,
            phone = null,
            password = "Password123",
            recoveryQuestion = "City?",
            recoveryAnswer = "Kolkata",
            role = UserRole.STUDENT,
            courseId = "course_ba",
            universityId = "univ_cu",
            semesterId = "sem_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(res.isSuccess)
        return res.getOrThrow()
    }

    private suspend fun seedAdmin(repo: ScholarRepository): UserEntity {
        val res = repo.registerUser(
            fullName = "Super Admin",
            email = "admin@envsaec.edu",
            phone = null,
            password = "AdminPass123",
            recoveryQuestion = "City?",
            recoveryAnswer = "Kolkata",
            role = UserRole.SUPER_ADMIN,
            courseId = "course_ba",
            universityId = "univ_cu",
            semesterId = "sem_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(res.isSuccess)
        return res.getOrThrow()
    }

    private fun buildAttempt(
        id: String,
        userId: String,
        testId: String = "test_envs_1",
        score: Int,
        totalMarks: Int = 100,
        completedAt: Long = 1_765_432_800_000L
    ): MockTestAttemptEntity = MockTestAttemptEntity(
        id = id,
        userId = userId,
        testId = testId,
        testTitle = "ENVS Core Mock Test",
        subjectId = "sub_envs_101",
        mode = "TIMED_EXAM",
        score = score,
        totalMarks = totalMarks,
        correctCount = score / 5,
        totalQuestions = 20,
        durationSeconds = 300,
        answersJson = "{}",
        startedAt = completedAt - 300_000L,
        completedAt = completedAt,
        isVerified = true
    )

    @Test
    fun `1_not_started_student_stays_locked_and_chapter_completion_never_issues_certificate`() = runTest {
        val (repo, dao) = createEnv()
        val student = seedStudent(repo, "Arijit Mondal", "arijit@gmail.com")

        // Even completing chapters must NOT unlock or issue a certificate
        val chRes = repo.toggleChapterCompletion(
            userId = student.id,
            studentName = student.fullName,
            currentlyCompleted = false,
            chapterId = "ch_1",
            subjectId = "sub_envs_101",
            subjectName = "Environmental Studies",
            chapterTitle = "Ecology",
            completedInSubjectBefore = 0,
            approvedSubjectChapterCount = 1
        )
        assertTrue(chRes.isSuccess)
        assertTrue(dao.observeCertificatesForUser(student.id).first().isEmpty())

        val eligibility = CertificateEngine.evaluateEligibility(
            session = dao.getExamSession(student.id, "test_envs_1"),
            studentAttemptsForTest = emptyList(),
            allVerifiedAttemptsForTest = emptyList(),
            certificatesForTest = emptyList(),
            settings = dao.getCertificateSettings() ?: CertificateSettingsEntity()
        )
        assertFalse(eligibility.isUnlocked)
        assertEquals(CertificateEligibilityStatus.LOCKED_NOT_STARTED, eligibility.status)
        assertEquals(ExamCompletionStatus.NOT_STARTED, eligibility.completionStatus)
        assertEquals(CertificateEngine.LOCKED_MESSAGE, eligibility.lockReason)
        assertNull(eligibility.certificate)
    }

    @Test
    fun `2_started_but_unsubmitted_exam_keeps_certificate_locked`() = runTest {
        val (repo, dao) = createEnv()
        val student = seedStudent(repo, "Sohini Das", "sohini@gmail.com")

        repo.markExamStarted(student.id, "test_envs_1")
        val session = dao.getExamSession(student.id, "test_envs_1")
        assertNotNull(session)
        assertEquals("STARTED", session?.status)
        assertNull(session?.submittedAt)

        val eligibility = CertificateEngine.evaluateEligibility(
            session = session,
            studentAttemptsForTest = emptyList(),
            allVerifiedAttemptsForTest = emptyList(),
            certificatesForTest = dao.observeCertificatesForUser(student.id).first(),
            settings = dao.getCertificateSettings() ?: CertificateSettingsEntity()
        )
        assertFalse(eligibility.isUnlocked)
        assertEquals(CertificateEligibilityStatus.LOCKED_IN_PROGRESS, eligibility.status)
        assertEquals(ExamCompletionStatus.IN_PROGRESS, eligibility.completionStatus)
        assertTrue(eligibility.lockReason.contains(CertificateEngine.LOCKED_MESSAGE))
        assertTrue(dao.observeCertificatesForUser(student.id).first().isEmpty())
    }

    @Test
    fun `3_and_4_submitted_exam_calculates_marks_checks_pass_threshold_and_records_session`() = runTest {
        val (repo, dao) = createEnv()
        val student = seedStudent(repo, "Rohan Sen", "rohan@gmail.com")
        repo.markExamStarted(student.id, "test_envs_1")

        // Failing submission (35% < 50% default) -> recorded as SUBMITTED, but NO certificate issued
        val failRes = repo.saveMockTestAttempt(
            attempt = buildAttempt("att_fail", student.id, score = 35, totalMarks = 100),
            studentName = student.fullName,
            courseName = "B.A.",
            universityName = "Bankim Sardar College",
            semesterTitle = "1st Semester",
            subjectName = "Environmental Studies",
            chapterTitle = "Ecology"
        )
        assertTrue(failRes.isSuccess)
        assertFalse(failRes.getOrThrow())
        assertEquals("SUBMITTED", dao.getExamSession(student.id, "test_envs_1")?.status)
        assertTrue(dao.observeCertificatesForUser(student.id).first().isEmpty())

        val lockedBelowPass = CertificateEngine.evaluateEligibility(
            session = dao.getExamSession(student.id, "test_envs_1"),
            studentAttemptsForTest = dao.observeAttemptsForUser(student.id).first(),
            allVerifiedAttemptsForTest = dao.getVerifiedAttemptsForTest("test_envs_1"),
            certificatesForTest = emptyList(),
            settings = CertificateSettingsEntity(minPassPercentage = 50)
        )
        assertFalse(lockedBelowPass.isUnlocked)
        assertEquals(CertificateEligibilityStatus.LOCKED_BELOW_PASS_MARK, lockedBelowPass.status)
        assertEquals(35, lockedBelowPass.percentage)
    }

    @Test
    fun `5_and_6_eligible_student_gets_single_certificate_with_date_url_qr_and_no_duplicates`() = runTest {
        val (repo, dao) = createEnv()
        val student = seedStudent(repo, "Rahul Gazi", "rahulgazi@gmail.com")
        val issueMillis = 1_797_000_000_000L // Dec 2026

        val pass1 = repo.saveMockTestAttempt(
            attempt = buildAttempt("att_1", student.id, score = 80, totalMarks = 100, completedAt = issueMillis),
            studentName = student.fullName,
            courseName = "B.A.",
            universityName = "Bankim Sardar College",
            semesterTitle = "1st Semester",
            subjectName = "Environmental Studies",
            chapterTitle = "All Chapters"
        )
        assertTrue(pass1.isSuccess)
        assertTrue(pass1.getOrThrow())

        val certsAfterFirst = dao.observeCertificatesForUser(student.id).first()
        assertEquals(1, certsAfterFirst.size)
        val firstCert = certsAfterFirst.first()
        assertEquals("VALID", firstCert.status)
        assertEquals(80, firstCert.marksObtained)
        assertEquals(100, firstCert.totalMarks)
        assertEquals(80, firstCert.percentage)
        assertEquals(1, firstCert.rank)
        assertTrue(firstCert.id.startsWith("ENVS-"))
        assertEquals(CertificateEngine.buildVerificationUrl(firstCert.id), firstCert.verificationUrl)

        val formattedDate = CertificateEngine.formatCertificateDate(firstCert.issuedAt)
        assertTrue(formattedDate.matches(Regex("\\d{1,2} [A-Za-z]+ \\d{4}")))

        // QR matrix generation deterministic and valid 25x25 with finder corner
        val qr1 = QrCodeGenerator.generateMatrix(firstCert.verificationUrl)
        val qr2 = QrCodeGenerator.generateMatrix(firstCert.verificationUrl)
        assertEquals(25, qr1.size)
        assertTrue(qr1[0][0] && qr1[0][6] && qr1[6][0] && qr1[3][3]) // Top-left finder
        for (r in 0 until 25) {
            assertArrayEquals(qr1[r], qr2[r])
        }

        // Resubmit higher score (92%) on same exam -> updates marks, preserves unique ID, NO duplicate record
        val pass2 = repo.saveMockTestAttempt(
            attempt = buildAttempt("att_2", student.id, score = 92, totalMarks = 100, completedAt = issueMillis + 5000L),
            studentName = student.fullName,
            courseName = "B.A.",
            universityName = "Bankim Sardar College",
            semesterTitle = "1st Semester",
            subjectName = "Environmental Studies",
            chapterTitle = "All Chapters"
        )
        assertTrue(pass2.isSuccess)
        val certsAfterSecond = dao.observeCertificatesForUser(student.id).first()
        assertEquals(1, certsAfterSecond.size)
        assertEquals(firstCert.id, certsAfterSecond.first().id)
        assertEquals(92, certsAfterSecond.first().percentage)

        // Update PDF path metadata after export
        repo.updateCertificatePdfPath(firstCert.id, "/exports/${firstCert.id}.pdf")
        assertEquals("/exports/${firstCert.id}.pdf", dao.getCertificateById(firstCert.id)?.pdfPath)
    }

    @Test
    fun `7_cross_student_certificate_access_is_blocked`() = runTest {
        val (repo, dao) = createEnv()
        val studentA = seedStudent(repo, "Student Alpha", "alpha@gmail.com")
        val studentB = seedStudent(repo, "Student Beta", "beta@gmail.com")

        repo.saveMockTestAttempt(
            attempt = buildAttempt("att_a", studentA.id, score = 88),
            studentName = studentA.fullName,
            courseName = "B.Sc.",
            universityName = "Bankim Sardar College",
            semesterTitle = "1st Semester",
            subjectName = "Environmental Studies",
            chapterTitle = "Ecology"
        )
        val certA = dao.observeCertificatesForUser(studentA.id).first().single()

        // Owner access succeeds
        val ownerCheck = repo.assertStudentCanAccessCertificate(studentA.id, certA.id)
        assertTrue(ownerCheck.isSuccess)

        // Cross-student access fails with SecurityException
        val intruderCheck = repo.assertStudentCanAccessCertificate(studentB.id, certA.id)
        assertTrue(intruderCheck.isFailure)
        assertTrue(intruderCheck.exceptionOrNull() is SecurityException)
    }

    @Test
    fun `8_unknown_certificate_id_verification_returns_invalid`() = runTest {
        val (repo, _) = createEnv()
        val result = repo.verifyCertificateById("ENVS-2026-FAKE-99999999")
        assertEquals(VerificationValidity.INVALID, result.validity)
        assertTrue(result.message.contains("Invalid", ignoreCase = true))
    }

    @Test
    fun `9_admin_revocation_marks_revoked_blocks_download_and_logs_audit`() = runTest {
        val (repo, dao) = createEnv()
        val admin = seedAdmin(repo)
        val student = seedStudent(repo, "Ananya Roy", "ananya@gmail.com")

        repo.saveMockTestAttempt(
            attempt = buildAttempt("att_ananya", student.id, score = 84),
            studentName = student.fullName,
            courseName = "B.Com.",
            universityName = "Bankim Sardar College",
            semesterTitle = "2nd Semester",
            subjectName = "Environmental Studies",
            chapterTitle = "Sustainability"
        )
        val cert = dao.observeCertificatesForUser(student.id).first().single()
        assertEquals(VerificationValidity.VALID, repo.verifyCertificateById(cert.id).validity)

        val revokeRes = repo.adminRevokeCertificate(admin, cert.id, "Verified examination malpractice report")
        assertTrue(revokeRes.isSuccess)

        // Verify lookup returns REVOKED with reason (and zero private phone/email exposure in model)
        val verifyRevoked = repo.verifyCertificateById(cert.id)
        assertEquals(VerificationValidity.REVOKED, verifyRevoked.validity)
        assertEquals("Verified examination malpractice report", verifyRevoked.revokedReason)

        // Download blocked for student
        val accessAfterRevoke = repo.assertStudentCanAccessCertificate(student.id, cert.id)
        assertTrue(accessAfterRevoke.isFailure)

        // Eligibility shows REVOKED & locked
        val elig = CertificateEngine.evaluateEligibility(
            session = dao.getExamSession(student.id, "test_envs_1"),
            studentAttemptsForTest = dao.observeAttemptsForUser(student.id).first(),
            allVerifiedAttemptsForTest = dao.getVerifiedAttemptsForTest("test_envs_1"),
            certificatesForTest = dao.observeCertificatesForUser(student.id).first(),
            settings = CertificateSettingsEntity()
        )
        assertFalse(elig.isUnlocked)
        assertEquals(CertificateEligibilityStatus.REVOKED, elig.status)

        // Audit log contains revocation entry
        val logs = dao.observeSystemLogs().first()
        assertTrue(logs.any { it.category == "CERT_REVOKED" && it.message.contains(cert.id) })
    }

    @Test
    fun `10_competition_tie_ranking_and_live_rank_sync_with_admin_score_correction`() = runTest {
        val (repo, dao) = createEnv()
        val admin = seedAdmin(repo)
        val s1 = seedStudent(repo, "Student One", "s1@gmail.com")
        val s2 = seedStudent(repo, "Student Two", "s2@gmail.com")
        val s3 = seedStudent(repo, "Student Three", "s3@gmail.com")

        // s1 scores 95, s2 scores 95, s3 scores 91 -> expected ranks: s1=1, s2=1, s3=3
        repo.saveMockTestAttempt(
            buildAttempt("a1", s1.id, score = 95),
            s1.fullName, "B.A.", "Bankim Sardar College", "1st Semester", "ENVS", "Unit 1"
        )
        repo.saveMockTestAttempt(
            buildAttempt("a2", s2.id, score = 95),
            s2.fullName, "B.A.", "Bankim Sardar College", "1st Semester", "ENVS", "Unit 1"
        )
        repo.saveMockTestAttempt(
            buildAttempt("a3", s3.id, score = 91),
            s3.fullName, "B.A.", "Bankim Sardar College", "1st Semester", "ENVS", "Unit 1"
        )

        val c1 = dao.observeCertificatesForUser(s1.id).first().single()
        val c2 = dao.observeCertificatesForUser(s2.id).first().single()
        val c3 = dao.observeCertificatesForUser(s3.id).first().single()

        assertEquals(1, c1.rank)
        assertEquals(1, c2.rank)
        assertEquals(3, c3.rank)

        // Now Admin corrects Student Three's attempt from 91 to 98 ->
        // Student Three gets reissued Rank #1, and Student One & Two automatically drop to Rank #2!
        val correctRes = repo.adminCorrectScoreAndReissue(
            admin = admin,
            attemptId = "a3",
            newScore = 98,
            reason = "Rechecked answer script Q14-Q16"
        )
        assertTrue(correctRes.isSuccess)
        val reissuedC3 = correctRes.getOrThrow()!!
        assertEquals(98, reissuedC3.marksObtained)
        assertEquals(1, reissuedC3.rank)
        assertEquals(c3.id, reissuedC3.reissuedFromCertId)
        // Old c3 was automatically superseded/revoked
        assertEquals("REVOKED", dao.getCertificateById(c3.id)?.status)

        // Student One and Two now live-synced to Rank 2
        assertEquals(2, dao.getCertificateById(c1.id)?.rank)
        assertEquals(2, dao.getCertificateById(c2.id)?.rank)
    }

    @Test
    fun `11_idc1_geography_subject_seeds_all_7_chapters_materials_and_ordered_questions`() = runTest {
        val dao = FakeScholarDao()
        GeographyIdc1SeedData.seedIfMissing(dao)

        val subjects = dao.observeSubjects().first()
        val geoSubject = subjects.firstOrNull { it.id == GeographyIdc1SeedData.SUBJECT_ID }
        assertNotNull(geoSubject)
        assertEquals("IDC 1 (Geography)", geoSubject?.name)
        assertEquals("IDC 1", geoSubject?.code)

        val chapters = dao.observeApprovedChapters().first().filter { it.subjectId == GeographyIdc1SeedData.SUBJECT_ID }
        assertEquals(7, chapters.size)
        assertEquals(7, dao.countChaptersForSubject(GeographyIdc1SeedData.SUBJECT_ID))
        assertEquals("Geography_First_Year_All_Questions_Answers_Bengali (1).pdf", GeographyIdc1SeedData.PDF_DISPLAY_NAME)
        assertTrue(chapters.all { it.sourcePdfName == GeographyIdc1SeedData.PDF_DISPLAY_NAME })

        val chIds = chapters.map { it.id }.toSet()
        val materials = dao.observeApprovedMaterials().first().filter { it.chapterId in chIds }
        assertEquals(7, materials.size)
        assertTrue(materials.all { it.sourcePdfPath == GeographyIdc1SeedData.PDF_ASSET_URI })
        assertTrue(materials.all { it.sourcePdfName == GeographyIdc1SeedData.PDF_DISPLAY_NAME })

        val questions = dao.observeApprovedQuestions().first().filter { it.subjectId == GeographyIdc1SeedData.SUBJECT_ID }
        assertTrue(questions.size >= 40)
        // Verify Q1 comes before Q2 under DESC createdAt order
        val ch1Questions = questions.filter { it.chapterId == "ch_geo_1" }.sortedByDescending { it.createdAt }
        assertTrue(ch1Questions.first().questionText.startsWith("১."))
        assertTrue(questions.count { it.type == "MCQ" } == 7)

        val mockTests = dao.observePublishedMockTests().first()
        assertTrue(mockTests.any { it.id == "test_geo_idc1" && it.subjectId == GeographyIdc1SeedData.SUBJECT_ID })
    }

    @Test
    fun `12_aec1_english_subject_seeds_all_5_chapters_materials_80_qa_and_2_mock_tests`() = runTest {
        val dao = FakeScholarDao()
        EnglishAec1SeedData.seedIfMissing(dao)

        val subjects = dao.observeSubjects().first()
        val aecSubject = subjects.firstOrNull { it.id == EnglishAec1SeedData.SUBJECT_ID }
        assertNotNull(aecSubject)
        assertEquals("AEC1 (English)", aecSubject?.name)
        assertEquals("AEC1", aecSubject?.code)
        assertEquals("sem_cu_ba_1", aecSubject?.semesterId)

        val chapters = dao.observeApprovedChapters().first().filter { it.subjectId == EnglishAec1SeedData.SUBJECT_ID }
        assertEquals(5, chapters.size)
        assertEquals(5, dao.countChaptersForSubject(EnglishAec1SeedData.SUBJECT_ID))
        assertEquals("AEC1_Study_Pack_MCQ_SAQ.pdf", EnglishAec1SeedData.PDF_DISPLAY_NAME)
        assertTrue(chapters.all { it.sourcePdfName == EnglishAec1SeedData.PDF_DISPLAY_NAME })

        val chIds = chapters.map { it.id }.toSet()
        val materials = dao.observeApprovedMaterials().first().filter { it.chapterId in chIds }
        assertEquals(5, materials.size)
        assertTrue(materials.all { it.sourcePdfPath == EnglishAec1SeedData.PDF_ASSET_URI })
        assertTrue(materials.all { it.sourcePdfName == EnglishAec1SeedData.PDF_DISPLAY_NAME })

        val questions = dao.observeApprovedQuestions().first().filter { it.subjectId == EnglishAec1SeedData.SUBJECT_ID }
        assertEquals(80, questions.size)
        assertEquals(50, questions.count { it.type == "MCQ" })
        assertEquals(25, questions.count { it.type == "SHORT" })
        assertEquals(5, questions.count { it.type == "LONG" })

        val ch1Ordered = questions.filter { it.chapterId == "ch_aec1_1" }.sortedByDescending { it.createdAt }
        assertTrue(ch1Ordered.first().id == "q_aec1_m_1")

        val mockTests = dao.observePublishedMockTests().first()
        assertTrue(mockTests.any { it.id == "test_aec1_model_paper" && it.subjectId == EnglishAec1SeedData.SUBJECT_ID && it.totalMarks == 50 })
        assertTrue(mockTests.any { it.id == "test_aec1_trap_buster" && it.subjectId == EnglishAec1SeedData.SUBJECT_ID && it.totalMarks == 50 })
    }

    // --- Pure JVM Fakes ---

    private class FakePreferencesStore : AppPreferencesStore {
        private val flow = MutableStateFlow(AppPreferences())
        override val preferencesFlow: Flow<AppPreferences> = flow
        override suspend fun setLoggedInUserId(userId: String?) { setAuthSession(userId, null) }
        override suspend fun setAuthSession(userId: String?, sessionToken: String?) {
            flow.update { it.copy(loggedInUserId = userId, sessionToken = if (userId == null) null else sessionToken) }
        }
        override suspend fun setLanguage(language: AppLanguage) { flow.update { it.copy(language = language) } }
        override suspend fun setDarkMode(enabled: Boolean) { flow.update { it.copy(isDarkMode = enabled) } }
        override suspend fun updatePlatformSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage) {
            flow.update { it.copy(allowStudentUploads = allowStudentUploads, defaultLanguage = defaultLanguage) }
        }
        override suspend fun updateNotificationPreferences(studyUpdates: Boolean, testReminders: Boolean, uploadApprovals: Boolean) {
            flow.update { it.copy(notifyStudyUpdates = studyUpdates, notifyTestReminders = testReminders, notifyUploadApprovals = uploadApprovals) }
        }
        override suspend fun setPrivateUploadsByDefault(privateDefault: Boolean) {
            flow.update { it.copy(privateUploadsByDefault = privateDefault) }
        }
    }

    private class FakeScholarDao : ScholarDao {
        private val users = MutableStateFlow<List<UserEntity>>(emptyList())
        private val otpChallenges = MutableStateFlow<List<OtpChallengeEntity>>(emptyList())
        private val courses = MutableStateFlow<List<CourseEntity>>(emptyList())
        private val universities = MutableStateFlow<List<UniversityEntity>>(emptyList())
        private val semesters = MutableStateFlow<List<SemesterEntity>>(emptyList())
        private val subjects = MutableStateFlow<List<SubjectEntity>>(emptyList())
        private val chapters = MutableStateFlow<List<ChapterEntity>>(emptyList())
        private val materials = MutableStateFlow<List<StudyMaterialEntity>>(emptyList())
        private val questions = MutableStateFlow<List<QuestionEntity>>(emptyList())
        private val uploads = MutableStateFlow<List<StudentUploadEntity>>(emptyList())
        private val bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
        private val completions = MutableStateFlow<List<ChapterCompletionEntity>>(emptyList())
        private val readingProgress = MutableStateFlow<List<ReadingProgressEntity>>(emptyList())
        private val history = MutableStateFlow<List<HistoryEventEntity>>(emptyList())
        private val mockTests = MutableStateFlow<List<MockTestEntity>>(emptyList())
        private val attempts = MutableStateFlow<List<MockTestAttemptEntity>>(emptyList())
        private val examSessions = MutableStateFlow<List<ExamSessionEntity>>(emptyList())
        private val notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
        private val logs = MutableStateFlow<List<SystemLogEntity>>(emptyList())
        private val branding = MutableStateFlow<BrandingSettingsEntity?>(BrandingSettingsEntity())
        private val creator = MutableStateFlow<CreatorProfileEntity?>(CreatorProfileEntity())
        private val papers = MutableStateFlow<List<PreviousYearPaperEntity>>(emptyList())
        private val notices = MutableStateFlow<List<CollegeNoticeEntity>>(emptyList())
        private val achievements = MutableStateFlow<List<StudentAchievementEntity>>(emptyList())
        private val certificates = MutableStateFlow<List<StudentCertificateEntity>>(emptyList())
        private val certSettings = MutableStateFlow<CertificateSettingsEntity?>(CertificateSettingsEntity())

        override fun observeUserById(userId: String) = users.map { list -> list.firstOrNull { it.id == userId } }
        override suspend fun getUserById(userId: String) = users.value.firstOrNull { it.id == userId }
        override suspend fun findUserByIdentifier(identifier: String) =
            users.value.firstOrNull { it.email.equals(identifier, ignoreCase = true) || it.phone == identifier }
        override suspend fun findUserByPhone(phone: String) =
            users.value.firstOrNull { it.phone == phone }
        override suspend fun countByStudentId(studentId: String) =
            users.value.count { it.studentId == studentId }
        override fun observeAdminCount() = users.map { list -> list.count { it.role == "SUPER_ADMIN" } }
        override suspend fun getAdminCount() = users.value.count { it.role == "SUPER_ADMIN" }
        override fun observeAllUsers() = users
        override suspend fun insertUser(user: UserEntity) { users.update { it.filterNot { u -> u.id == user.id } + user } }
        override suspend fun updateUser(user: UserEntity) { insertUser(user) }
        override suspend fun setUserActive(userId: String, active: Boolean, status: String) {
            users.update { list -> list.map { if (it.id == userId) it.copy(isActive = active, accountStatus = status) else it } }
        }
        override suspend fun insertOtpChallenge(challenge: OtpChallengeEntity) {
            otpChallenges.update { it.filterNot { c -> c.id == challenge.id } + challenge }
        }
        override suspend fun getOtpChallengeById(challengeId: String) =
            otpChallenges.value.firstOrNull { it.id == challengeId }
        override suspend fun updateOtpChallenge(challenge: OtpChallengeEntity) {
            insertOtpChallenge(challenge)
        }
        override suspend fun invalidateOtpChallengesForPhone(phone: String, purpose: String, now: Long) {
            otpChallenges.update { list ->
                list.map {
                    if (it.phone == phone && it.purpose == purpose && it.consumedAt == null) {
                        it.copy(consumedAt = now)
                    } else it
                }
            }
        }

        override fun observeCourses() = courses
        override suspend fun insertCourse(course: CourseEntity) { courses.update { it.filterNot { c -> c.id == course.id } + course } }
        override suspend fun insertCourses(courses: List<CourseEntity>) { courses.forEach { insertCourse(it) } }
        override suspend fun deleteCourse(courseId: String) { courses.update { it.filterNot { c -> c.id == courseId } } }

        override fun observeUniversities() = universities
        override suspend fun insertUniversity(university: UniversityEntity) { universities.update { it.filterNot { u -> u.id == university.id } + university } }
        override suspend fun insertUniversities(universities: List<UniversityEntity>) { universities.forEach { insertUniversity(it) } }
        override suspend fun deleteUniversity(universityId: String) { universities.update { it.filterNot { u -> u.id == universityId } } }

        override fun observeSemesters() = semesters
        override suspend fun insertSemester(semester: SemesterEntity) { semesters.update { it.filterNot { s -> s.id == semester.id } + semester } }
        override suspend fun insertSemesters(semesters: List<SemesterEntity>) { semesters.forEach { insertSemester(it) } }
        override suspend fun deleteSemester(semesterId: String) { semesters.update { it.filterNot { s -> s.id == semesterId } } }

        override fun observeSubjects() = subjects
        override suspend fun insertSubject(subject: SubjectEntity) { subjects.update { it.filterNot { s -> s.id == subject.id } + subject } }
        override suspend fun insertSubjects(subjects: List<SubjectEntity>) { subjects.forEach { insertSubject(it) } }
        override suspend fun deleteSubject(subjectId: String) { subjects.update { it.filterNot { s -> s.id == subjectId } } }

        override fun observeApprovedChapters() = chapters.map { it.filter { c -> c.approvalStatus == "APPROVED" } }
        override fun observeAllChapters() = chapters
        override suspend fun countChaptersForSubject(subjectId: String) = chapters.value.count { it.subjectId == subjectId }
        override suspend fun insertChapter(chapter: ChapterEntity) { chapters.update { it.filterNot { c -> c.id == chapter.id } + chapter } }
        override suspend fun insertChapters(chapters: List<ChapterEntity>) { chapters.forEach { insertChapter(it) } }
        override suspend fun updateChapterApproval(chapterId: String, status: String) {
            chapters.update { list -> list.map { if (it.id == chapterId) it.copy(approvalStatus = status) else it } }
        }
        override suspend fun deleteChapter(chapterId: String) { chapters.update { it.filterNot { c -> c.id == chapterId } } }

        override fun observeApprovedMaterials() = materials.map { it.filter { m -> m.approvalStatus == "APPROVED" } }
        override fun observeAllMaterials() = materials
        override fun observePendingMaterials() = materials.map { it.filter { m -> m.approvalStatus == "PENDING" } }
        override suspend fun insertStudyMaterial(material: StudyMaterialEntity) { materials.update { it.filterNot { m -> m.id == material.id } + material } }
        override suspend fun insertStudyMaterials(materials: List<StudyMaterialEntity>) { materials.forEach { insertStudyMaterial(it) } }
        override suspend fun updateStudyMaterial(material: StudyMaterialEntity) { insertStudyMaterial(material) }
        override suspend fun updateMaterialApproval(materialId: String, status: String, needsReview: Boolean, note: String) {
            materials.update { list -> list.map { if (it.id == materialId) it.copy(approvalStatus = status, needsAdminReview = needsReview, reviewNote = note) else it } }
        }

        override fun observeApprovedQuestions() = questions.map { it.filter { q -> q.approvalStatus == "APPROVED" } }
        override fun observeAllQuestions() = questions
        override fun observePendingQuestions() = questions.map { it.filter { q -> q.approvalStatus == "PENDING" } }
        override suspend fun insertQuestion(question: QuestionEntity) { questions.update { it.filterNot { q -> q.id == question.id } + question } }
        override suspend fun insertQuestions(questions: List<QuestionEntity>) { questions.forEach { insertQuestion(it) } }
        override suspend fun updateQuestion(question: QuestionEntity) { insertQuestion(question) }
        override suspend fun updateQuestionApproval(questionId: String, status: String, needsReview: Boolean) {
            questions.update { list -> list.map { if (it.id == questionId) it.copy(approvalStatus = status, needsReview = needsReview) else it } }
        }

        override fun observeStudentUploadsForUser(userId: String) = uploads.map { it.filter { u -> u.userId == userId } }
        override fun observeApprovedPublicStudentUploads() = uploads.map { it.filter { u -> u.approvalStatus == "APPROVED" } }
        override fun observePublicRequestedUploads() = uploads.map { it.filter { u -> u.isPublicRequested } }
        override suspend fun insertStudentUpload(upload: StudentUploadEntity) { uploads.update { it.filterNot { u -> u.id == upload.id } + upload } }
        override suspend fun updateStudentUploadApproval(uploadId: String, status: String, feedback: String) {
            uploads.update { list -> list.map { if (it.id == uploadId) it.copy(approvalStatus = status, adminFeedback = feedback) else it } }
        }

        override fun observeBookmarksForUser(userId: String) = bookmarks.map { it.filter { b -> b.userId == userId } }
        override suspend fun insertBookmark(bookmark: BookmarkEntity) { bookmarks.update { it.filterNot { b -> b.id == bookmark.id } + bookmark } }
        override suspend fun deleteBookmark(userId: String, targetId: String) {
            bookmarks.update { it.filterNot { b -> b.userId == userId && b.targetId == targetId } }
        }

        override fun observeCompletionsForUser(userId: String) = completions.map { it.filter { c -> c.userId == userId } }
        override suspend fun insertCompletion(completion: ChapterCompletionEntity) { completions.update { it.filterNot { c -> c.id == completion.id } + completion } }
        override suspend fun deleteCompletion(userId: String, chapterId: String) {
            completions.update { it.filterNot { c -> c.userId == userId && c.chapterId == chapterId } }
        }

        override fun observeReadingProgressForUser(userId: String) = readingProgress.map { it.filter { r -> r.userId == userId } }
        override suspend fun upsertReadingProgress(progress: ReadingProgressEntity) {
            readingProgress.update { it.filterNot { r -> r.id == progress.id } + progress }
        }

        override fun observeHistoryForUser(userId: String) = history.map { it.filter { h -> h.userId == userId } }
        override suspend fun insertHistoryEvent(event: HistoryEventEntity) { history.update { it.filterNot { h -> h.id == event.id } + event } }
        override suspend fun markAllHistorySynced(userId: String) {
            history.update { list -> list.map { if (it.userId == userId) it.copy(isSynced = true) else it } }
        }

        override fun observePublishedMockTests() = mockTests.map { it.filter { t -> t.isPublished } }
        override fun observeAllMockTests() = mockTests
        override suspend fun insertMockTest(test: MockTestEntity) { mockTests.update { it.filterNot { t -> t.id == test.id } + test } }
        override suspend fun insertMockTests(tests: List<MockTestEntity>) { tests.forEach { insertMockTest(it) } }
        override suspend fun deleteMockTest(testId: String) { mockTests.update { it.filterNot { t -> t.id == testId } } }

        override fun observeAttemptsForUser(userId: String) = attempts.map { it.filter { a -> a.userId == userId } }
        override fun observeAllAttempts() = attempts
        override suspend fun getVerifiedAttemptsForTest(testId: String) = attempts.value.filter { it.testId == testId && it.isVerified }
        override suspend fun getAttemptById(attemptId: String) = attempts.value.firstOrNull { it.id == attemptId }
        override suspend fun insertAttempt(attempt: MockTestAttemptEntity) { attempts.update { it.filterNot { a -> a.id == attempt.id } + attempt } }
        override suspend fun updateAttempt(attempt: MockTestAttemptEntity) { insertAttempt(attempt) }

        override fun observeExamSessionsForUser(userId: String) = examSessions.map { it.filter { s -> s.userId == userId } }
        override fun observeAllExamSessions() = examSessions
        override suspend fun getExamSession(userId: String, testId: String) = examSessions.value.firstOrNull { it.userId == userId && it.testId == testId }
        override suspend fun upsertExamSession(session: ExamSessionEntity) { examSessions.update { it.filterNot { s -> s.id == session.id } + session } }
        override suspend fun deleteExamSessionsForUser(userId: String) { examSessions.update { it.filterNot { s -> s.userId == userId } } }

        override fun observeNotificationsForUser(userId: String) = notifications.map { it.filter { n -> n.userId == userId || n.userId == "ALL" } }
        override suspend fun insertNotification(notification: NotificationEntity) { notifications.update { it.filterNot { n -> n.id == notification.id } + notification } }
        override suspend fun insertNotifications(notifications: List<NotificationEntity>) { notifications.forEach { insertNotification(it) } }
        override suspend fun markNotificationRead(notificationId: String) {
            notifications.update { list -> list.map { if (it.id == notificationId) it.copy(isRead = true) else it } }
        }

        override fun observeSystemLogs() = logs
        override suspend fun insertSystemLog(log: SystemLogEntity) { logs.update { listOf(log) + it.filterNot { l -> l.id == log.id } } }

        override fun observeBrandingSettings() = branding
        override suspend fun getBrandingSettings() = branding.value
        override suspend fun upsertBrandingSettings(settings: BrandingSettingsEntity) { branding.value = settings }

        override fun observeCreatorProfile() = creator
        override suspend fun getCreatorProfile() = creator.value
        override suspend fun upsertCreatorProfile(profile: CreatorProfileEntity) { creator.value = profile }

        override suspend fun deleteAllBookmarksForUser(userId: String) { bookmarks.update { it.filterNot { b -> b.userId == userId } } }
        override suspend fun deleteHistoryForUser(userId: String) { history.update { it.filterNot { h -> h.userId == userId } } }
        override suspend fun deleteReadingProgressForUser(userId: String) { readingProgress.update { it.filterNot { r -> r.userId == userId } } }
        override suspend fun deleteCompletionsForUser(userId: String) { completions.update { it.filterNot { c -> c.userId == userId } } }
        override suspend fun deleteStudentUploadsForUser(userId: String) { uploads.update { it.filterNot { u -> u.userId == userId } } }
        override suspend fun deleteAttemptsForUser(userId: String) { attempts.update { it.filterNot { a -> a.userId == userId } } }
        override suspend fun deleteNotificationsForUser(userId: String) { notifications.update { it.filterNot { n -> n.userId == userId } } }
        override suspend fun deleteUserById(userId: String) { users.update { it.filterNot { u -> u.id == userId } } }
        override suspend fun revertUploadToPrivate(uploadId: String, userId: String) {
            uploads.update { list -> list.map { if (it.id == uploadId && it.userId == userId) it.copy(isPublicRequested = false, approvalStatus = "PRIVATE") else it } }
        }

        override fun observePreviousYearPapers() = papers
        override suspend fun getPreviousYearPaperCount() = papers.value.size
        override suspend fun insertPreviousYearPaper(paper: PreviousYearPaperEntity) { papers.update { it.filterNot { p -> p.id == paper.id } + paper } }
        override suspend fun insertPreviousYearPapers(papers: List<PreviousYearPaperEntity>) { papers.forEach { insertPreviousYearPaper(it) } }

        override fun observeCollegeNotices() = notices
        override suspend fun getCollegeNoticeCount() = notices.value.size
        override suspend fun insertCollegeNotice(notice: CollegeNoticeEntity) { notices.update { it.filterNot { n -> n.id == notice.id } + notice } }
        override suspend fun insertCollegeNotices(notices: List<CollegeNoticeEntity>) { notices.forEach { insertCollegeNotice(it) } }
        override suspend fun deleteCollegeNotice(noticeId: String) { notices.update { it.filterNot { n -> n.id == noticeId } } }

        override fun observeAchievementsForUser(userId: String) = achievements.map { it.filter { a -> a.userId == userId } }
        override suspend fun getAchievementsForUser(userId: String) = achievements.value.filter { it.userId == userId }
        override suspend fun insertAchievement(achievement: StudentAchievementEntity) {
            if (achievements.value.none { it.id == achievement.id }) {
                achievements.update { it + achievement }
            }
        }

        override fun observeCertificatesForUser(userId: String) = certificates.map { it.filter { c -> c.userId == userId } }
        override fun observeAllCertificates() = certificates
        override suspend fun getCertificateById(certId: String) = certificates.value.firstOrNull { it.id == certId }
        override suspend fun getValidCertificateByRef(userId: String, referenceId: String) =
            certificates.value.firstOrNull { it.userId == userId && it.referenceId == referenceId && it.status == "VALID" }
        override suspend fun getCertificateByRef(userId: String, referenceId: String) =
            certificates.value.firstOrNull { it.userId == userId && it.referenceId == referenceId }
        override suspend fun getValidCertificatesForExam(referenceId: String) =
            certificates.value.filter { it.referenceId == referenceId && it.status == "VALID" }
        override suspend fun insertCertificate(certificate: StudentCertificateEntity) {
            certificates.update { it.filterNot { c -> c.id == certificate.id } + certificate }
        }
        override suspend fun updateCertificate(certificate: StudentCertificateEntity) { insertCertificate(certificate) }
        override suspend fun deleteAchievementsForUser(userId: String) { achievements.update { it.filterNot { a -> a.userId == userId } } }
        override suspend fun deleteCertificatesForUser(userId: String) { certificates.update { it.filterNot { c -> c.userId == userId } } }

        override fun observeCertificateSettings() = certSettings
        override suspend fun getCertificateSettings() = certSettings.value
        override suspend fun upsertCertificateSettings(settings: CertificateSettingsEntity) { certSettings.value = settings }

        private val profileChangeRequests = MutableStateFlow<List<ProfileChangeRequestEntity>>(emptyList())
        private val profileChangeLogs = MutableStateFlow<List<ProfileChangeLogEntity>>(emptyList())
        private val unassignedPdfs = MutableStateFlow<List<UnassignedPdfEntity>>(emptyList())

        override fun observeProfileChangeRequestsForUser(userId: String) =
            profileChangeRequests.map { list -> list.filter { it.userId == userId } }
        override fun observeAllProfileChangeRequests() = profileChangeRequests
        override suspend fun getProfileChangeRequestById(requestId: String) =
            profileChangeRequests.value.firstOrNull { it.id == requestId }
        override suspend fun insertProfileChangeRequest(request: ProfileChangeRequestEntity) {
            profileChangeRequests.update { it.filterNot { r -> r.id == request.id } + request }
        }
        override suspend fun updateProfileChangeRequest(request: ProfileChangeRequestEntity) {
            insertProfileChangeRequest(request)
        }
        override fun observeProfileChangeLogsForUser(userId: String) =
            profileChangeLogs.map { list -> list.filter { it.userId == userId } }
        override fun observeAllProfileChangeLogs() = profileChangeLogs
        override suspend fun insertProfileChangeLog(log: ProfileChangeLogEntity) {
            profileChangeLogs.update { listOf(log) + it }
        }
        override suspend fun deleteProfileChangeRequestsForUser(userId: String) {
            profileChangeRequests.update { list -> list.filterNot { it.userId == userId } }
        }
        override suspend fun deleteProfileChangeLogsForUser(userId: String) {
            profileChangeLogs.update { list -> list.filterNot { it.userId == userId } }
        }

        override fun observeUnassignedPdfs() = unassignedPdfs
        override suspend fun getUnassignedPdfById(pdfId: String) =
            unassignedPdfs.value.firstOrNull { it.id == pdfId }
        override suspend fun insertUnassignedPdf(pdf: UnassignedPdfEntity) {
            unassignedPdfs.update { it.filterNot { u -> u.id == pdf.id } + pdf }
        }
        override suspend fun updateUnassignedPdf(pdf: UnassignedPdfEntity) {
            insertUnassignedPdf(pdf)
        }
        override suspend fun deleteUnassignedPdf(pdfId: String) {
            unassignedPdfs.update { list -> list.filterNot { it.id == pdfId } }
        }

        private val registrationNotifications = MutableStateFlow<List<RegistrationNotificationEntity>>(emptyList())
        override fun observeRegistrationNotifications() = registrationNotifications
        override suspend fun getRegistrationNotificationById(notificationId: String) =
            registrationNotifications.value.firstOrNull { it.id == notificationId }
        override suspend fun insertRegistrationNotification(notification: RegistrationNotificationEntity) {
            registrationNotifications.update { it.filterNot { r -> r.id == notification.id } + notification }
        }
        override suspend fun updateRegistrationNotification(notification: RegistrationNotificationEntity) {
            insertRegistrationNotification(notification)
        }
        override suspend fun insertCoursesIgnoreExisting(courses: List<CourseEntity>) {}
        override suspend fun insertUniversitiesIgnoreExisting(universities: List<UniversityEntity>) {}
        override suspend fun insertSemestersIgnoreExisting(semesters: List<SemesterEntity>) {}
        override fun observeStates() = MutableStateFlow<List<StateEntity>>(emptyList())
        override suspend fun getStateCount() = 0
        override suspend fun insertState(state: StateEntity) {}
        override suspend fun insertStates(states: List<StateEntity>) {}
        override suspend fun deleteState(stateId: String) {}
        override fun observeColleges() = MutableStateFlow<List<CollegeEntity>>(emptyList())
        override suspend fun getCollegeCount() = 0
        override suspend fun insertCollege(college: CollegeEntity) {}
        override suspend fun insertColleges(colleges: List<CollegeEntity>) {}
        override suspend fun insertCollegesIgnoreExisting(colleges: List<CollegeEntity>) {}
        override suspend fun deleteCollege(collegeId: String) {}
        override fun observeAcademicSessions() = MutableStateFlow<List<AcademicSessionEntity>>(emptyList())
        override suspend fun getAcademicSessionCount() = 0
        override suspend fun insertAcademicSession(session: AcademicSessionEntity) {}
        override suspend fun insertAcademicSessions(sessions: List<AcademicSessionEntity>) {}
        override suspend fun deleteAcademicSession(sessionId: String) {}
        override fun observeInstitutionSuggestions() = MutableStateFlow<List<InstitutionSuggestionEntity>>(emptyList())
        override suspend fun getInstitutionSuggestionById(suggestionId: String): InstitutionSuggestionEntity? = null
        override suspend fun insertInstitutionSuggestion(suggestion: InstitutionSuggestionEntity) {}
        override suspend fun updateInstitutionSuggestion(suggestion: InstitutionSuggestionEntity) {}
        override suspend fun deleteInstitutionSuggestionsForUser(userId: String) {}
        override suspend fun backfillDelhiUniversityState() {}
        override suspend fun backfillUniversitySupportedCourses() {}
        override suspend fun ensureLegacyCollegeNamesNormalized() {}
        override suspend fun backfillLegacyCuUsers() {}
        override suspend fun backfillLegacyDuUsers() {}
        override suspend fun backfillLegacyJuUsers() {}
    }
}
