package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.PlaceholderAiStudyRepository
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.repository.ScholarRepository
import com.example.ui.ScholarViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.ScholarHubTheme
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
import com.example.util.authStringsFor
import com.example.util.stringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class AuthOtpFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createTestFixture(): Triple<UiFakeDao, UiFakePreferences, ScholarViewModel> {
        val dao = UiFakeDao()
        val prefs = UiFakePreferences()
        val repo = ScholarRepository(dao, prefs)
        val vm = ScholarViewModel(repo, PlaceholderAiStudyRepository())
        return Triple(dao, prefs, vm)
    }

    private fun mountAuthScreen(vm: ScholarViewModel) {
        composeRule.setContent {
            val catalog by vm.catalogState.collectAsStateWithLifecycle()
            val branding by vm.branding.collectAsStateWithLifecycle()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val adminExists by vm.adminExists.collectAsStateWithLifecycle()
            ScholarHubTheme(darkTheme = false) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(prefs.language),
                    LocalAuthStrings provides authStringsFor(prefs.language)
                ) {
                    AuthScreen(
                        viewModel = vm,
                        catalog = catalog,
                        branding = branding,
                        currentLanguage = prefs.language,
                        adminExists = adminExists,
                        isBusy = false
                    )
                }
            }
        }
    }

    @Test
    fun tabSwitching_andRegistrationOtp_changeMobile_resend_andValidationFlow() {
        val (dao, prefs, vm) = createTestFixture()
        mountAuthScreen(vm)

        // Default is Login tab
        composeRule.onNodeWithTag("login_identifier_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("switch_to_register_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("switch_to_login_button").performScrollTo().assertIsDisplayed()

        // Switch to Registration tab and select Quick Mobile OTP signup
        composeRule.onNodeWithTag("switch_to_register_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("signup_mode_otp").performScrollTo().performClick()
        composeRule.onNodeWithTag("reg_name_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reg_phone_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("reg_dob_input").performScrollTo().assertIsDisplayed()

        // Fill registration fields and request OTP
        composeRule.onNodeWithTag("reg_name_input").performScrollTo().performTextInput("Rahul Sen")
        composeRule.onNodeWithTag("reg_phone_input").performScrollTo().performTextInput("9876543210")
        composeRule.onNodeWithTag("reg_dob_input").performScrollTo().performTextReplacement("15/08/2004")
        composeRule.onNodeWithTag("register_submit_button").performScrollTo().performClick()

        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodes(hasTestTag("otp_verification_card"))
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verify Romantic OTP screen elements are displayed
        composeRule.onNodeWithTag("local_otp_preview_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("otp_code_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("verify_otp_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("otp_edit_details_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("otp_resend_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verify OTP & Continue").assertIsDisplayed()
        composeRule.onNodeWithText("Change Mobile Number").assertIsDisplayed()

        val firstChallenge = dao.latestOtpChallenge()!!

        // Clicking Verify before 6 digits shows error banner and does not authenticate
        composeRule.onNodeWithTag("verify_otp_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()
        assertNull(runBlocking { prefs.preferencesFlow.first().loggedInUserId })

        // Resend OTP creates a new challenge and invalidates the old one
        composeRule.onNodeWithTag("otp_resend_button").performScrollTo().performClick()
        composeRule.waitUntil(5_000L) {
            val latest = dao.latestOtpChallenge()
            latest != null && latest.id != firstChallenge.id
        }
        val secondChallenge = dao.latestOtpChallenge()!!
        assertNotEquals(firstChallenge.id, secondChallenge.id)

        // Change Mobile Number returns back to registration form
        composeRule.onNodeWithTag("otp_edit_details_button").performScrollTo().performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodes(hasTestTag("otp_verification_card"))
                .fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("reg_phone_input").performScrollTo().assertIsDisplayed()
        assertNull(runBlocking { prefs.preferencesFlow.first().loggedInUserId })
    }

    @Test
    fun returningStudentLogin_wrongOtpShowsError_andValidOtpAuthenticates() {
        val (dao, prefs, vm) = createTestFixture()
        val repo = ScholarRepository(dao, prefs)

        val student = runBlocking {
            val regOtp = repo.requestStudentRegistrationOtp(
                fullName = "Ananya Roy",
                mobileNumber = "9123456789",
                rawDob = "10/06/2004",
                language = AppLanguage.ENGLISH
            ).getOrThrow()
            val created = repo.verifyRegistrationOtpAndCreateStudent(
                challengeId = regOtp.challengeId,
                otp = regOtp.localVerificationCode,
                fullName = "Ananya Roy",
                mobileNumber = "9123456789",
                rawDob = "10/06/2004",
                courseId = "course_ba",
                universityId = "univ_cu_ba",
                semesterId = "sem_cu_ba_1",
                language = AppLanguage.ENGLISH
            ).getOrThrow()
            repo.logout(created.id)
            assertNull(prefs.preferencesFlow.first().loggedInUserId)
            created
        }

        mountAuthScreen(vm)

        // Enter registered mobile number and submit
        composeRule.onNodeWithTag("login_identifier_input").performScrollTo().performTextReplacement("9123456789")
        composeRule.onNodeWithTag("login_submit_button").performScrollTo().performClick()

        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodes(hasTestTag("otp_verification_card"))
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Extract the dynamically generated 6-digit OTP from the displayed UI banner (never hardcoded)
        val challenge = dao.latestOtpChallenge()!!
        assertTrue(challenge.id.isNotBlank())
        val bannerTexts = composeRule.onNodeWithTag("local_otp_preview_banner", useUnmergedTree = true)
            .fetchSemanticsNode()
            .let { node ->
                val collected = mutableListOf<String>()
                fun walk(n: SemanticsNode) {
                    n.config.getOrNull(SemanticsProperties.Text)
                        ?.forEach { collected += it.text }
                    n.children.forEach { walk(it) }
                }
                walk(node)
                collected.joinToString(" ")
            }
        val realCode = Regex("\\b\\d{6}\\b").find(bannerTexts)?.value
        assertNotNull("Expected 6-digit OTP in banner: $bannerTexts", realCode)
        val wrongOtp = if (realCode == "000001") "111111" else "000001"

        // Wrong OTP fails with error banner and does not sign in
        composeRule.onNodeWithTag("otp_code_input").performScrollTo().performTextReplacement(wrongOtp)
        composeRule.onNodeWithTag("verify_otp_button").performScrollTo().performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodes(hasTestTag("auth_error_banner"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertNull(runBlocking { prefs.preferencesFlow.first().loggedInUserId })
        assertEquals(4, runBlocking { dao.getOtpChallengeById(challenge.id)?.attemptsRemaining })

        // Valid OTP verifies and persists student session
        composeRule.onNodeWithTag("otp_code_input").performScrollTo().performTextReplacement(realCode!!)
        composeRule.onNodeWithTag("verify_otp_button").performScrollTo().performClick()
        composeRule.waitUntil(5_000L) {
            runBlocking { prefs.preferencesFlow.first().loggedInUserId != null }
        }
        assertEquals(student.id, runBlocking { prefs.preferencesFlow.first().loggedInUserId })
    }

    // Minimal self-contained fakes for UI Compose OTP verification tests
    private class UiFakePreferences : AppPreferencesStore {
        private val flow = MutableStateFlow(AppPreferences())
        override val preferencesFlow: Flow<AppPreferences> = flow
        override suspend fun setLoggedInUserId(userId: String?) = setAuthSession(userId, null)
        override suspend fun setAuthSession(userId: String?, sessionToken: String?) {
            flow.update { it.copy(loggedInUserId = userId, sessionToken = if (userId == null) null else sessionToken) }
        }
        override suspend fun setLanguage(language: AppLanguage) { flow.update { it.copy(language = language) } }
        override suspend fun setDarkMode(enabled: Boolean) { flow.update { it.copy(isDarkMode = enabled) } }
        override suspend fun updatePlatformSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage) {}
        override suspend fun updateNotificationPreferences(studyUpdates: Boolean, testReminders: Boolean, uploadApprovals: Boolean) {}
        override suspend fun setPrivateUploadsByDefault(privateDefault: Boolean) {}
    }

    private class UiFakeDao : ScholarDao {
        private val users = MutableStateFlow<List<UserEntity>>(emptyList())
        private val otpChallenges = MutableStateFlow<List<OtpChallengeEntity>>(emptyList())
        private val logs = MutableStateFlow<List<SystemLogEntity>>(emptyList())
        private val registrationNotifications = MutableStateFlow<List<RegistrationNotificationEntity>>(emptyList())

        fun latestOtpChallenge(): OtpChallengeEntity? = otpChallenges.value.lastOrNull { it.consumedAt == null }

        override fun observeUserById(userId: String) = users.map { list -> list.firstOrNull { it.id == userId } }
        override suspend fun getUserById(userId: String) = users.value.firstOrNull { it.id == userId }
        override suspend fun findUserByIdentifier(identifier: String) =
            users.value.firstOrNull { it.email.equals(identifier, ignoreCase = true) || it.phone == identifier }
        override suspend fun findUserByPhone(phone: String) = users.value.firstOrNull { it.phone == phone }
        override suspend fun countByStudentId(studentId: String) = users.value.count { it.studentId == studentId }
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
        override suspend fun getOtpChallengeById(challengeId: String) = otpChallenges.value.firstOrNull { it.id == challengeId }
        override suspend fun updateOtpChallenge(challenge: OtpChallengeEntity) { insertOtpChallenge(challenge) }
        override suspend fun invalidateOtpChallengesForPhone(phone: String, purpose: String, now: Long) {
            otpChallenges.update { list ->
                list.map {
                    if (it.phone == phone && it.purpose == purpose && it.consumedAt == null) it.copy(consumedAt = now) else it
                }
            }
        }
        override fun observeSystemLogs() = logs
        override suspend fun insertSystemLog(log: SystemLogEntity) { logs.update { listOf(log) + it } }
        override fun observeCourses() = MutableStateFlow(
            listOf(CourseEntity("course_ba", "BA", "Bachelor of Arts", "3-Year Degree"))
        )
        override suspend fun insertCourse(course: CourseEntity) {}
        override suspend fun insertCourses(courses: List<CourseEntity>) {}
        override suspend fun deleteCourse(courseId: String) {}
        override fun observeUniversities() = MutableStateFlow(
            listOf(UniversityEntity("univ_cu_ba", "course_ba", "CU", "University of Calcutta", ""))
        )
        override suspend fun insertUniversity(university: UniversityEntity) {}
        override suspend fun insertUniversities(universities: List<UniversityEntity>) {}
        override suspend fun deleteUniversity(universityId: String) {}
        override fun observeSemesters() = MutableStateFlow(
            listOf(SemesterEntity("sem_cu_ba_1", "univ_cu_ba", 1, "1st Semester"))
        )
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
        override fun observeNotificationsForUser(userId: String) = MutableStateFlow<List<NotificationEntity>>(emptyList())
        override suspend fun insertNotification(notification: NotificationEntity) {}
        override suspend fun insertNotifications(notifications: List<NotificationEntity>) {}
        override suspend fun markNotificationRead(notificationId: String) {}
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
