package com.example

import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.data.repository.ScholarRepository
import com.example.network.AppsScriptRegistrationEmailSender
import com.example.network.RegistrationDispatchResult
import com.example.network.RegistrationEmailConstants
import com.example.network.RegistrationEmailPayload
import com.example.network.RegistrationEmailSender
import com.example.network.WelcomeMessageTemplates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RegistrationNotificationTest {

    @Test
    fun sampleStudentRegistration_savesProfile_savesBengaliWelcome_andSendsPrivacySafeAdminEmail() = runTest {
        val dao = RegNotifFakeDao()
        val prefs = RegNotifFakePrefs()
        val fakeSender = RecordingEmailSender(
            behavior = {
                RegistrationDispatchResult(
                    isSent = true,
                    status = RegistrationEmailConstants.STATUS_SENT,
                    message = "Email delivered to rahulgazi844@gmail.com",
                    sentAtMillis = 123456789L
                )
            }
        )
        val repo = ScholarRepository(dao, prefs, fakeSender)

        val otpRes = repo.requestStudentRegistrationOtp(
            fullName = "Ananya Sen",
            mobileNumber = "9876543210",
            rawDob = "15/08/2004",
            language = AppLanguage.BENGALI
        )
        assertTrue(otpRes.isSuccess)
        val dispatch = otpRes.getOrThrow()

        val regRes = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = dispatch.challengeId,
            otp = dispatch.localVerificationCode,
            fullName = "Ananya Sen",
            mobileNumber = "9876543210",
            rawDob = "15/08/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.BENGALI
        )
        assertTrue(regRes.isSuccess)
        val student = regRes.getOrThrow()

        // 1. Student saved cleanly in database
        val storedUser = dao.getUserById(student.id)
        assertNotNull(storedUser)
        assertEquals("Ananya Sen", storedUser!!.fullName)
        assertEquals("15/08/2004", storedUser.dateOfBirth)

        // 2. Bengali Welcome Notification permanently saved in student's notification history
        val studentNotifs = dao.observeNotificationsForUser(student.id).first()
        val welcomeNotif = studentNotifs.firstOrNull { it.type == "WELCOME" }
        assertNotNull("Expected WELCOME notification to be persisted", welcomeNotif)
        assertEquals(WelcomeMessageTemplates.WELCOME_NOTIFICATION_TITLE, welcomeNotif!!.title)
        assertTrue(welcomeNotif.body.contains("প্রিয় Ananya Sen,"))
        assertTrue(welcomeNotif.body.contains("ENVS / AEC®-এ তোমাকে আন্তরিক স্বাগতম!"))
        assertTrue(welcomeNotif.body.contains("Rahul Gazi"))
        assertTrue(welcomeNotif.body.contains("Creator – ENVS / AEC®"))

        // 3. Google Apps Script email webhook automatically triggered once with SENT log
        assertEquals(1, fakeSender.sentPayloads.size)
        val payload = fakeSender.sentPayloads.single()
        assertEquals("Ananya Sen", payload.studentName)
        assertEquals(student.studentId, payload.studentId)
        assertEquals("9876543210", payload.mobileNumber)
        assertEquals(RegistrationEmailConstants.ADMIN_RECIPIENT_EMAIL, payload.recipientEmail)
        assertEquals(RegistrationEmailConstants.EMAIL_SUBJECT, payload.subject)
        assertTrue(payload.courseName.contains("BA"))
        assertTrue(payload.semesterTitle.contains("1st Semester"))

        // Privacy rule: DOB must NEVER appear in the email JSON payload
        val json = payload.toJsonString("test_secret")
        assertFalse("DOB must not leak into email payload", json.contains("15/08/2004"))
        assertFalse(json.contains("dateOfBirth"))

        val logs = dao.observeRegistrationNotifications().first()
        assertEquals(1, logs.size)
        assertEquals(RegistrationEmailConstants.STATUS_SENT, logs.single().emailStatus)
        assertEquals(1, logs.single().attemptCount)
    }

    @Test
    fun failedWebhook_recordsFailedStatus_andAdminRetryPreventsDuplicatesAfterSuccess() = runTest {
        val dao = RegNotifFakeDao()
        val prefs = RegNotifFakePrefs()
        var shouldSucceed = false
        val fakeSender = RecordingEmailSender(
            behavior = {
                if (shouldSucceed) {
                    RegistrationDispatchResult(
                        isSent = true,
                        status = RegistrationEmailConstants.STATUS_SENT,
                        message = "Delivered on retry",
                        sentAtMillis = 999999L
                    )
                } else {
                    RegistrationDispatchResult(
                        isSent = false,
                        status = RegistrationEmailConstants.STATUS_FAILED,
                        message = "Network timeout"
                    )
                }
            }
        )
        val repo = ScholarRepository(dao, prefs, fakeSender)

        // Register while endpoint fails
        val dispatch = repo.requestStudentRegistrationOtp(
            "Rohan Das", "9123456780", "10/03/2005", AppLanguage.ENGLISH
        ).getOrThrow()
        val regResult = repo.verifyRegistrationOtpAndCreateStudent(
            dispatch.challengeId, dispatch.localVerificationCode,
            "Rohan Das", "9123456780", "10/03/2005",
            "course_ba", "univ_cu_ba", "sem_cu_ba_1", AppLanguage.ENGLISH
        )
        // Student onboarding must STILL succeed cleanly even if email failed
        assertTrue(regResult.isSuccess)

        val initialLog = dao.observeRegistrationNotifications().first().single()
        assertEquals(RegistrationEmailConstants.STATUS_FAILED, initialLog.emailStatus)
        assertEquals("Network timeout", initialLog.statusMessage)
        assertEquals(1, initialLog.attemptCount)

        // Create Super Admin for retry
        val admin = UserEntity(
            id = "admin_1",
            fullName = "Rahul Gazi",
            email = "rahulgazi844@gmail.com",
            phone = null,
            passwordHash = "h",
            passwordSalt = "s",
            recoveryQuestion = "q",
            recoveryAnswerHash = "a",
            role = UserRole.SUPER_ADMIN.name,
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            preferredLanguage = AppLanguage.ENGLISH.code
        )
        dao.insertUser(admin)

        // Endpoint recovers -> Super Admin retries failed notification
        shouldSucceed = true
        val retryRes = repo.retryRegistrationNotification(admin, initialLog.id)
        assertTrue(retryRes.isSuccess)
        val retriedLog = retryRes.getOrThrow()
        assertEquals(RegistrationEmailConstants.STATUS_SENT, retriedLog.emailStatus)
        assertEquals(2, retriedLog.attemptCount)
        assertEquals(2, fakeSender.sentPayloads.size)
        // Idempotency key must stay identical on retry
        assertEquals(fakeSender.sentPayloads[0].registrationId, fakeSender.sentPayloads[1].registrationId)

        // Calling retry again on an already SENT record must NOT send duplicate email
        val duplicateRetry = repo.retryRegistrationNotification(admin, initialLog.id)
        assertTrue(duplicateRetry.isSuccess)
        assertEquals("Expected duplicate suppression on already SENT record", 2, fakeSender.sentPayloads.size)
    }

    @Test
    fun returningLogin_doesNotCreateDuplicateWelcomeOrRegistrationEmail() = runTest {
        val dao = RegNotifFakeDao()
        val prefs = RegNotifFakePrefs()
        val fakeSender = RecordingEmailSender(
            behavior = {
                RegistrationDispatchResult(
                    isSent = true,
                    status = RegistrationEmailConstants.STATUS_SENT,
                    message = "Sent"
                )
            }
        )
        val repo = ScholarRepository(dao, prefs, fakeSender)

        val regOtp = repo.requestStudentRegistrationOtp(
            "Suman Mondal", "9800112233", "20/05/2003", AppLanguage.BENGALI
        ).getOrThrow()
        val student = repo.verifyRegistrationOtpAndCreateStudent(
            regOtp.challengeId, regOtp.localVerificationCode,
            "Suman Mondal", "9800112233", "20/05/2003",
            "course_ba", "univ_cu_ba", "sem_cu_ba_1", AppLanguage.BENGALI
        ).getOrThrow()

        // Returning login
        val loginOtp = repo.requestStudentLoginOtp("9800112233", AppLanguage.BENGALI).getOrThrow()
        val loginRes = repo.verifyStudentLoginOtp(
            loginOtp.challengeId, loginOtp.localVerificationCode, "9800112233", AppLanguage.BENGALI
        )
        assertTrue(loginRes.isSuccess)

        val welcomeNotifs = dao.observeNotificationsForUser(student.id).first().filter { it.type == "WELCOME" }
        assertEquals(1, welcomeNotifs.size)
        assertEquals(1, fakeSender.sentPayloads.size)
        assertEquals(1, dao.observeRegistrationNotifications().first().size)
    }

    @Test
    fun unconfiguredAppsScriptSender_returnsTruthfulFailure() = runTest {
        val sender = AppsScriptRegistrationEmailSender(
            endpointUrlProvider = { "" },
            secretTokenProvider = { "" }
        )
        assertFalse(sender.isConfigured())
        val result = sender.sendRegistrationAlert(
            RegistrationEmailPayload(
                registrationId = "reg_1",
                studentName = "Test Student",
                studentId = "BSC-2026-100001",
                mobileNumber = "9000000000",
                registrationDateTime = "17 Dec 2026, 04:00 PM"
            )
        )
        assertFalse(result.isSent)
        assertEquals(RegistrationEmailConstants.STATUS_FAILED, result.status)
        assertTrue(result.message.contains("not configured", ignoreCase = true))
    }

    private class RecordingEmailSender(
        private val behavior: (RegistrationEmailPayload) -> RegistrationDispatchResult
    ) : RegistrationEmailSender {
        val sentPayloads = mutableListOf<RegistrationEmailPayload>()
        override fun isConfigured(): Boolean = true
        override suspend fun sendRegistrationAlert(payload: RegistrationEmailPayload): RegistrationDispatchResult {
            sentPayloads += payload
            return behavior(payload)
        }
    }

    private class RegNotifFakePrefs : AppPreferencesStore {
        private val flow = MutableStateFlow(AppPreferences())
        override val preferencesFlow: Flow<AppPreferences> = flow
        override suspend fun setLoggedInUserId(userId: String?) = setAuthSession(userId, null)
        override suspend fun setLanguage(language: AppLanguage) { flow.update { it.copy(language = language) } }
        override suspend fun setDarkMode(enabled: Boolean) { flow.update { it.copy(isDarkMode = enabled) } }
        override suspend fun setAuthSession(userId: String?, sessionToken: String?) {
            flow.update { it.copy(loggedInUserId = userId, sessionToken = sessionToken) }
        }
        override suspend fun updatePlatformSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage) {
            flow.update { it.copy(allowStudentUploads = allowStudentUploads, defaultLanguage = defaultLanguage) }
        }
        override suspend fun setAllowPdfDownloads(allowed: Boolean) {
            flow.update { it.copy(allowPdfDownloads = allowed) }
        }
        override suspend fun updateNotificationPreferences(studyUpdates: Boolean, testReminders: Boolean, uploadApprovals: Boolean) {}
        override suspend fun setPrivateUploadsByDefault(privateDefault: Boolean) {}
    }

    private class RegNotifFakeDao : ScholarDao {
        private val users = MutableStateFlow<List<UserEntity>>(emptyList())
        private val otpChallenges = MutableStateFlow<List<OtpChallengeEntity>>(emptyList())
        private val notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
        private val logs = MutableStateFlow<List<SystemLogEntity>>(emptyList())
        private val regNotifs = MutableStateFlow<List<RegistrationNotificationEntity>>(emptyList())
        private val courses = MutableStateFlow(
            listOf(CourseEntity(id = "course_ba", code = "BA", name = "Bachelor of Arts", description = "Undergraduate Arts"))
        )
        private val semesters = MutableStateFlow(
            listOf(SemesterEntity(id = "sem_cu_ba_1", universityId = "univ_cu_ba", number = 1, title = "1st Semester"))
        )

        override fun observeUserById(userId: String) = users.map { l -> l.firstOrNull { it.id == userId } }
        override suspend fun getUserById(userId: String) = users.value.firstOrNull { it.id == userId }
        override suspend fun findUserByIdentifier(identifier: String) =
            users.value.firstOrNull { it.email.equals(identifier, ignoreCase = true) || it.phone == identifier }
        override suspend fun findUserByPhone(phone: String) = users.value.firstOrNull { it.phone == phone }
        override suspend fun countByStudentId(studentId: String) = users.value.count { it.studentId == studentId }
        override fun observeAdminCount() = users.map { l -> l.count { it.role == "SUPER_ADMIN" } }
        override suspend fun getAdminCount() = users.value.count { it.role == "SUPER_ADMIN" }
        override fun observeAllUsers() = users
        override suspend fun insertUser(user: UserEntity) { users.update { it.filterNot { u -> u.id == user.id } + user } }
        override suspend fun updateUser(user: UserEntity) { insertUser(user) }
        override suspend fun setUserActive(userId: String, active: Boolean, status: String) {}
        override suspend fun insertOtpChallenge(challenge: OtpChallengeEntity) {
            otpChallenges.update { it.filterNot { c -> c.id == challenge.id } + challenge }
        }
        override suspend fun getOtpChallengeById(challengeId: String) = otpChallenges.value.firstOrNull { it.id == challengeId }
        override suspend fun updateOtpChallenge(challenge: OtpChallengeEntity) { insertOtpChallenge(challenge) }
        override suspend fun invalidateOtpChallengesForPhone(phone: String, purpose: String, now: Long) {
            otpChallenges.update { list ->
                list.map {
                    if (it.phone == phone && it.purpose == purpose && it.consumedAt == null) it.copy(consumedAt = now) else it
                }
            }
        }
        override fun observeCourses() = courses
        override suspend fun insertCourse(course: CourseEntity) {}
        override suspend fun insertCourses(courses: List<CourseEntity>) {}
        override suspend fun deleteCourse(courseId: String) {}
        override fun observeUniversities() = MutableStateFlow<List<UniversityEntity>>(emptyList())
        override suspend fun insertUniversity(university: UniversityEntity) {}
        override suspend fun insertUniversities(universities: List<UniversityEntity>) {}
        override suspend fun deleteUniversity(universityId: String) {}
        override fun observeSemesters() = semesters
        override suspend fun insertSemester(semester: SemesterEntity) {}
        override suspend fun insertSemesters(semesters: List<SemesterEntity>) {}
        override suspend fun deleteSemester(semesterId: String) {}
        override fun observeSubjects() = MutableStateFlow<List<SubjectEntity>>(emptyList())
        override suspend fun insertSubject(subject: SubjectEntity) {}
        override suspend fun insertSubjects(subjects: List<SubjectEntity>) {}
        override suspend fun deleteSubject(subjectId: String) {}
        override fun observeApprovedChapters() = MutableStateFlow<List<ChapterEntity>>(emptyList())
        override fun observeAllChapters() = MutableStateFlow<List<ChapterEntity>>(emptyList())
        override suspend fun countChaptersForSubject(subjectId: String) = 0
        override suspend fun insertChapter(chapter: ChapterEntity) {}
        override suspend fun insertChapters(chapters: List<ChapterEntity>) {}
        override suspend fun updateChapterApproval(chapterId: String, status: String) {}
        override suspend fun deleteChapter(chapterId: String) {}
        override fun observeApprovedMaterials() = MutableStateFlow<List<StudyMaterialEntity>>(emptyList())
        override fun observeAllMaterials() = MutableStateFlow<List<StudyMaterialEntity>>(emptyList())
        override fun observePendingMaterials() = MutableStateFlow<List<StudyMaterialEntity>>(emptyList())
        override suspend fun insertStudyMaterial(material: StudyMaterialEntity) {}
        override suspend fun insertStudyMaterials(materials: List<StudyMaterialEntity>) {}
        override suspend fun updateStudyMaterial(material: StudyMaterialEntity) {}
        override suspend fun updateMaterialApproval(materialId: String, status: String, needsReview: Boolean, note: String) {}
        override fun observeApprovedQuestions() = MutableStateFlow<List<QuestionEntity>>(emptyList())
        override fun observeAllQuestions() = MutableStateFlow<List<QuestionEntity>>(emptyList())
        override fun observePendingQuestions() = MutableStateFlow<List<QuestionEntity>>(emptyList())
        override suspend fun insertQuestion(question: QuestionEntity) {}
        override suspend fun insertQuestions(questions: List<QuestionEntity>) {}
        override suspend fun updateQuestion(question: QuestionEntity) {}
        override suspend fun updateQuestionApproval(questionId: String, status: String, needsReview: Boolean) {}
        override fun observeStudentUploadsForUser(userId: String) = MutableStateFlow<List<StudentUploadEntity>>(emptyList())
        override fun observeApprovedPublicStudentUploads() = MutableStateFlow<List<StudentUploadEntity>>(emptyList())
        override fun observePublicRequestedUploads() = MutableStateFlow<List<StudentUploadEntity>>(emptyList())
        override suspend fun insertStudentUpload(upload: StudentUploadEntity) {}
        override suspend fun updateStudentUploadApproval(uploadId: String, status: String, feedback: String) {}
        override fun observeBookmarksForUser(userId: String) = MutableStateFlow<List<BookmarkEntity>>(emptyList())
        override suspend fun insertBookmark(bookmark: BookmarkEntity) {}
        override suspend fun deleteBookmark(userId: String, targetId: String) {}
        override fun observeCompletionsForUser(userId: String) = MutableStateFlow<List<ChapterCompletionEntity>>(emptyList())
        override suspend fun insertCompletion(completion: ChapterCompletionEntity) {}
        override suspend fun deleteCompletion(userId: String, chapterId: String) {}
        override fun observeReadingProgressForUser(userId: String) = MutableStateFlow<List<ReadingProgressEntity>>(emptyList())
        override suspend fun upsertReadingProgress(progress: ReadingProgressEntity) {}
        override fun observeHistoryForUser(userId: String) = MutableStateFlow<List<HistoryEventEntity>>(emptyList())
        override suspend fun insertHistoryEvent(event: HistoryEventEntity) {}
        override suspend fun markAllHistorySynced(userId: String) {}
        override fun observePublishedMockTests() = MutableStateFlow<List<MockTestEntity>>(emptyList())
        override fun observeAllMockTests() = MutableStateFlow<List<MockTestEntity>>(emptyList())
        override suspend fun insertMockTest(test: MockTestEntity) {}
        override suspend fun insertMockTests(tests: List<MockTestEntity>) {}
        override suspend fun deleteMockTest(testId: String) {}
        override fun observeAttemptsForUser(userId: String) = MutableStateFlow<List<MockTestAttemptEntity>>(emptyList())
        override fun observeAllAttempts() = MutableStateFlow<List<MockTestAttemptEntity>>(emptyList())
        override suspend fun getVerifiedAttemptsForTest(testId: String) = emptyList<MockTestAttemptEntity>()
        override suspend fun getAttemptById(attemptId: String): MockTestAttemptEntity? = null
        override suspend fun insertAttempt(attempt: MockTestAttemptEntity) {}
        override suspend fun updateAttempt(attempt: MockTestAttemptEntity) {}
        override fun observeExamSessionsForUser(userId: String) = MutableStateFlow<List<ExamSessionEntity>>(emptyList())
        override fun observeAllExamSessions() = MutableStateFlow<List<ExamSessionEntity>>(emptyList())
        override suspend fun getExamSession(userId: String, testId: String): ExamSessionEntity? = null
        override suspend fun upsertExamSession(session: ExamSessionEntity) {}
        override suspend fun deleteExamSessionsForUser(userId: String) {}
        override fun observeNotificationsForUser(userId: String) =
            notifications.map { list -> list.filter { it.userId == userId || it.userId == "ALL" } }
        override suspend fun insertNotification(notification: NotificationEntity) {
            notifications.update { it.filterNot { n -> n.id == notification.id } + notification }
        }
        override suspend fun insertNotifications(notifications: List<NotificationEntity>) {
            notifications.forEach { insertNotification(it) }
        }
        override suspend fun markNotificationRead(notificationId: String) {}
        override fun observeSystemLogs() = logs
        override suspend fun insertSystemLog(log: SystemLogEntity) { logs.update { listOf(log) + it } }
        override fun observeBrandingSettings() = MutableStateFlow<BrandingSettingsEntity?>(null)
        override suspend fun getBrandingSettings(): BrandingSettingsEntity? = null
        override suspend fun upsertBrandingSettings(settings: BrandingSettingsEntity) {}
        override fun observeCreatorProfile() = MutableStateFlow<CreatorProfileEntity?>(null)
        override suspend fun getCreatorProfile(): CreatorProfileEntity? = null
        override suspend fun upsertCreatorProfile(profile: CreatorProfileEntity) {}
        override suspend fun deleteAllBookmarksForUser(userId: String) {}
        override suspend fun deleteHistoryForUser(userId: String) {}
        override suspend fun deleteReadingProgressForUser(userId: String) {}
        override suspend fun deleteCompletionsForUser(userId: String) {}
        override suspend fun deleteStudentUploadsForUser(userId: String) {}
        override suspend fun deleteAttemptsForUser(userId: String) {}
        override suspend fun deleteNotificationsForUser(userId: String) {}
        override suspend fun deleteUserById(userId: String) {}
        override suspend fun revertUploadToPrivate(uploadId: String, userId: String) {}
        override fun observePreviousYearPapers() = MutableStateFlow<List<PreviousYearPaperEntity>>(emptyList())
        override suspend fun getPreviousYearPaperCount() = 0
        override suspend fun insertPreviousYearPaper(paper: PreviousYearPaperEntity) {}
        override suspend fun insertPreviousYearPapers(papers: List<PreviousYearPaperEntity>) {}
        override fun observeCollegeNotices() = MutableStateFlow<List<CollegeNoticeEntity>>(emptyList())
        override suspend fun getCollegeNoticeCount() = 0
        override suspend fun insertCollegeNotice(notice: CollegeNoticeEntity) {}
        override suspend fun insertCollegeNotices(notices: List<CollegeNoticeEntity>) {}
        override suspend fun deleteCollegeNotice(noticeId: String) {}
        override fun observeAchievementsForUser(userId: String) = MutableStateFlow<List<StudentAchievementEntity>>(emptyList())
        override suspend fun getAchievementsForUser(userId: String) = emptyList<StudentAchievementEntity>()
        override suspend fun insertAchievement(achievement: StudentAchievementEntity) {}
        override fun observeCertificatesForUser(userId: String) = MutableStateFlow<List<StudentCertificateEntity>>(emptyList())
        override fun observeAllCertificates() = MutableStateFlow<List<StudentCertificateEntity>>(emptyList())
        override suspend fun getCertificateById(certId: String): StudentCertificateEntity? = null
        override suspend fun getValidCertificateByRef(userId: String, referenceId: String): StudentCertificateEntity? = null
        override suspend fun getCertificateByRef(userId: String, referenceId: String): StudentCertificateEntity? = null
        override suspend fun getValidCertificatesForExam(referenceId: String) = emptyList<StudentCertificateEntity>()
        override suspend fun insertCertificate(certificate: StudentCertificateEntity) {}
        override suspend fun updateCertificate(certificate: StudentCertificateEntity) {}
        override suspend fun deleteAchievementsForUser(userId: String) {}
        override suspend fun deleteCertificatesForUser(userId: String) {}
        override fun observeCertificateSettings() = MutableStateFlow<CertificateSettingsEntity?>(null)
        override suspend fun getCertificateSettings(): CertificateSettingsEntity? = null
        override suspend fun upsertCertificateSettings(settings: CertificateSettingsEntity) {}
        override fun observeProfileChangeRequestsForUser(userId: String) = MutableStateFlow<List<ProfileChangeRequestEntity>>(emptyList())
        override fun observeAllProfileChangeRequests() = MutableStateFlow<List<ProfileChangeRequestEntity>>(emptyList())
        override suspend fun getProfileChangeRequestById(requestId: String): ProfileChangeRequestEntity? = null
        override suspend fun insertProfileChangeRequest(request: ProfileChangeRequestEntity) {}
        override suspend fun updateProfileChangeRequest(request: ProfileChangeRequestEntity) {}
        override fun observeProfileChangeLogsForUser(userId: String) = MutableStateFlow<List<ProfileChangeLogEntity>>(emptyList())
        override fun observeAllProfileChangeLogs() = MutableStateFlow<List<ProfileChangeLogEntity>>(emptyList())
        override suspend fun insertProfileChangeLog(log: ProfileChangeLogEntity) {}
        override suspend fun deleteProfileChangeRequestsForUser(userId: String) {}
        override suspend fun deleteProfileChangeLogsForUser(userId: String) {}
        override fun observeUnassignedPdfs() = MutableStateFlow<List<UnassignedPdfEntity>>(emptyList())
        override suspend fun getUnassignedPdfById(pdfId: String): UnassignedPdfEntity? = null
        override suspend fun insertUnassignedPdf(pdf: UnassignedPdfEntity) {}
        override suspend fun updateUnassignedPdf(pdf: UnassignedPdfEntity) {}
        override suspend fun deleteUnassignedPdf(pdfId: String) {}

        override fun observeRegistrationNotifications() = regNotifs
        override suspend fun getRegistrationNotificationById(notificationId: String) =
            regNotifs.value.firstOrNull { it.id == notificationId }
        override suspend fun insertRegistrationNotification(notification: RegistrationNotificationEntity) {
            regNotifs.update { it.filterNot { r -> r.id == notification.id } + notification }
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
