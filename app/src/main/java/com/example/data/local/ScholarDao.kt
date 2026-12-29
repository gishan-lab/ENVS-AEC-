package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScholarDao {
    // Users & Auth
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:identifier) OR phone = :identifier LIMIT 1")
    suspend fun findUserByIdentifier(identifier: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun findUserByPhone(phone: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE studentId = :studentId")
    suspend fun countByStudentId(studentId: String): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'SUPER_ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'SUPER_ADMIN'")
    suspend fun getAdminCount(): Int

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isActive = :active, accountStatus = :status WHERE id = :userId")
    suspend fun setUserActive(userId: String, active: Boolean, status: String = if (active) "ACTIVE" else "INACTIVE")

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOtpChallenge(challenge: OtpChallengeEntity)

    @Query("SELECT * FROM otp_challenges WHERE id = :challengeId LIMIT 1")
    suspend fun getOtpChallengeById(challengeId: String): OtpChallengeEntity?

    @Update
    suspend fun updateOtpChallenge(challenge: OtpChallengeEntity)

    @Query("UPDATE otp_challenges SET consumedAt = :now WHERE phone = :phone AND purpose = :purpose AND consumedAt IS NULL")
    suspend fun invalidateOtpChallengesForPhone(phone: String, purpose: String, now: Long)

    // Academic Hierarchy
    @Query("SELECT * FROM courses ORDER BY orderIndex ASC, name ASC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCoursesIgnoreExisting(courses: List<CourseEntity>)

    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourse(courseId: String)

    @Query("SELECT * FROM universities ORDER BY name ASC")
    fun observeUniversities(): Flow<List<UniversityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversity(university: UniversityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversities(universities: List<UniversityEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUniversitiesIgnoreExisting(universities: List<UniversityEntity>)

    @Query("DELETE FROM universities WHERE id = :universityId")
    suspend fun deleteUniversity(universityId: String)

    @Query("SELECT * FROM semesters ORDER BY number ASC")
    fun observeSemesters(): Flow<List<SemesterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: SemesterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemesters(semesters: List<SemesterEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSemestersIgnoreExisting(semesters: List<SemesterEntity>)

    @Query("DELETE FROM semesters WHERE id = :semesterId")
    suspend fun deleteSemester(semesterId: String)

    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubject(subjectId: String)

    @Query("SELECT * FROM chapters WHERE approvalStatus = 'APPROVED' ORDER BY number ASC")
    fun observeApprovedChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY createdAt DESC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT COUNT(*) FROM chapters WHERE subjectId = :subjectId")
    suspend fun countChaptersForSubject(subjectId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Query("UPDATE chapters SET approvalStatus = :status WHERE id = :chapterId")
    suspend fun updateChapterApproval(chapterId: String, status: String)

    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteChapter(chapterId: String)

    // Study Materials
    @Query("SELECT * FROM study_materials WHERE approvalStatus = 'APPROVED' ORDER BY createdAt DESC")
    fun observeApprovedMaterials(): Flow<List<StudyMaterialEntity>>

    @Query("SELECT * FROM study_materials ORDER BY createdAt DESC")
    fun observeAllMaterials(): Flow<List<StudyMaterialEntity>>

    @Query("SELECT * FROM study_materials WHERE approvalStatus = 'PENDING' ORDER BY createdAt DESC")
    fun observePendingMaterials(): Flow<List<StudyMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyMaterial(material: StudyMaterialEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyMaterials(materials: List<StudyMaterialEntity>)

    @Update
    suspend fun updateStudyMaterial(material: StudyMaterialEntity)

    @Query("UPDATE study_materials SET approvalStatus = :status, needsAdminReview = :needsReview, reviewNote = :note WHERE id = :materialId")
    suspend fun updateMaterialApproval(materialId: String, status: String, needsReview: Boolean, note: String)

    // Questions & Answers
    @Query("SELECT * FROM questions WHERE approvalStatus = 'APPROVED' ORDER BY createdAt DESC")
    fun observeApprovedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE approvalStatus = 'PENDING' ORDER BY createdAt DESC")
    fun observePendingQuestions(): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("UPDATE questions SET approvalStatus = :status, needsReview = :needsReview WHERE id = :questionId")
    suspend fun updateQuestionApproval(questionId: String, status: String, needsReview: Boolean)

    // Student Uploads (Strict private isolation unless approved public)
    @Query("SELECT * FROM student_uploads WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeStudentUploadsForUser(userId: String): Flow<List<StudentUploadEntity>>

    @Query("SELECT * FROM student_uploads WHERE approvalStatus = 'APPROVED' ORDER BY createdAt DESC")
    fun observeApprovedPublicStudentUploads(): Flow<List<StudentUploadEntity>>

    @Query("SELECT * FROM student_uploads WHERE isPublicRequested = 1 ORDER BY createdAt DESC")
    fun observePublicRequestedUploads(): Flow<List<StudentUploadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentUpload(upload: StudentUploadEntity)

    @Query("UPDATE student_uploads SET approvalStatus = :status, adminFeedback = :feedback WHERE id = :uploadId")
    suspend fun updateStudentUploadApproval(uploadId: String, status: String, feedback: String)

    // Bookmarks (Private per user)
    @Query("SELECT * FROM bookmarks WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeBookmarksForUser(userId: String): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE userId = :userId AND targetId = :targetId")
    suspend fun deleteBookmark(userId: String, targetId: String)

    // Chapter Completions & Reading Progress (Private per user)
    @Query("SELECT * FROM chapter_completions WHERE userId = :userId ORDER BY completedAt DESC")
    fun observeCompletionsForUser(userId: String): Flow<List<ChapterCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: ChapterCompletionEntity)

    @Query("DELETE FROM chapter_completions WHERE userId = :userId AND chapterId = :chapterId")
    suspend fun deleteCompletion(userId: String, chapterId: String)

    @Query("SELECT * FROM reading_progress WHERE userId = :userId ORDER BY lastReadAt DESC")
    fun observeReadingProgressForUser(userId: String): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    // Complete Student History (Private per user)
    @Query("SELECT * FROM history_events WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeHistoryForUser(userId: String): Flow<List<HistoryEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEvent(event: HistoryEventEntity)

    @Query("UPDATE history_events SET isSynced = 1 WHERE userId = :userId AND isSynced = 0")
    suspend fun markAllHistorySynced(userId: String)

    // Mock Tests & Attempts
    @Query("SELECT * FROM mock_tests WHERE isPublished = 1 ORDER BY createdAt DESC")
    fun observePublishedMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests ORDER BY createdAt DESC")
    fun observeAllMockTests(): Flow<List<MockTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTest(test: MockTestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTests(tests: List<MockTestEntity>)

    @Query("DELETE FROM mock_tests WHERE id = :testId")
    suspend fun deleteMockTest(testId: String)

    @Query("SELECT * FROM mock_test_attempts WHERE userId = :userId ORDER BY completedAt DESC")
    fun observeAttemptsForUser(userId: String): Flow<List<MockTestAttemptEntity>>

    @Query("SELECT * FROM mock_test_attempts ORDER BY completedAt DESC")
    fun observeAllAttempts(): Flow<List<MockTestAttemptEntity>>

    @Query("SELECT * FROM mock_test_attempts WHERE testId = :testId AND isVerified = 1")
    suspend fun getVerifiedAttemptsForTest(testId: String): List<MockTestAttemptEntity>

    @Query("SELECT * FROM mock_test_attempts WHERE id = :attemptId LIMIT 1")
    suspend fun getAttemptById(attemptId: String): MockTestAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: MockTestAttemptEntity)

    @Update
    suspend fun updateAttempt(attempt: MockTestAttemptEntity)

    // Exam Sessions (STARTED vs SUBMITTED tracking)
    @Query("SELECT * FROM exam_sessions WHERE userId = :userId")
    fun observeExamSessionsForUser(userId: String): Flow<List<ExamSessionEntity>>

    @Query("SELECT * FROM exam_sessions ORDER BY startedAt DESC")
    fun observeAllExamSessions(): Flow<List<ExamSessionEntity>>

    @Query("SELECT * FROM exam_sessions WHERE userId = :userId AND testId = :testId LIMIT 1")
    suspend fun getExamSession(userId: String, testId: String): ExamSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamSession(session: ExamSessionEntity)

    @Query("DELETE FROM exam_sessions WHERE userId = :userId")
    suspend fun deleteExamSessionsForUser(userId: String)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :userId OR userId = 'ALL' ORDER BY createdAt DESC")
    fun observeNotificationsForUser(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    // System Logs (Admin Only)
    @Query("SELECT * FROM system_logs ORDER BY createdAt DESC LIMIT 200")
    fun observeSystemLogs(): Flow<List<SystemLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSystemLog(log: SystemLogEntity)

    // Branding Settings
    @Query("SELECT * FROM branding_settings WHERE id = 'default_branding' LIMIT 1")
    fun observeBrandingSettings(): Flow<BrandingSettingsEntity?>

    @Query("SELECT * FROM branding_settings WHERE id = 'default_branding' LIMIT 1")
    suspend fun getBrandingSettings(): BrandingSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBrandingSettings(settings: BrandingSettingsEntity)

    // Creator Profile Settings
    @Query("SELECT * FROM creator_profiles WHERE id = 'default_creator' LIMIT 1")
    fun observeCreatorProfile(): Flow<CreatorProfileEntity?>

    @Query("SELECT * FROM creator_profiles WHERE id = 'default_creator' LIMIT 1")
    suspend fun getCreatorProfile(): CreatorProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCreatorProfile(profile: CreatorProfileEntity)

    // Privacy & Student Data Management
    @Query("DELETE FROM bookmarks WHERE userId = :userId")
    suspend fun deleteAllBookmarksForUser(userId: String)

    @Query("DELETE FROM history_events WHERE userId = :userId")
    suspend fun deleteHistoryForUser(userId: String)

    @Query("DELETE FROM reading_progress WHERE userId = :userId")
    suspend fun deleteReadingProgressForUser(userId: String)

    @Query("DELETE FROM chapter_completions WHERE userId = :userId")
    suspend fun deleteCompletionsForUser(userId: String)

    @Query("DELETE FROM student_uploads WHERE userId = :userId")
    suspend fun deleteStudentUploadsForUser(userId: String)

    @Query("DELETE FROM mock_test_attempts WHERE userId = :userId")
    suspend fun deleteAttemptsForUser(userId: String)

    @Query("DELETE FROM notifications WHERE userId = :userId")
    suspend fun deleteNotificationsForUser(userId: String)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)

    @Query("UPDATE student_uploads SET isPublicRequested = 0, approvalStatus = 'PRIVATE' WHERE id = :uploadId AND userId = :userId")
    suspend fun revertUploadToPrivate(uploadId: String, userId: String)

    // Previous Year Question Papers
    @Query("SELECT * FROM previous_year_papers ORDER BY year DESC, createdAt DESC")
    fun observePreviousYearPapers(): Flow<List<PreviousYearPaperEntity>>

    @Query("SELECT COUNT(*) FROM previous_year_papers")
    suspend fun getPreviousYearPaperCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreviousYearPaper(paper: PreviousYearPaperEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreviousYearPapers(papers: List<PreviousYearPaperEntity>)

    // College Notice Board
    @Query("SELECT * FROM college_notices ORDER BY isPinned DESC, publishedAt DESC")
    fun observeCollegeNotices(): Flow<List<CollegeNoticeEntity>>

    @Query("SELECT COUNT(*) FROM college_notices")
    suspend fun getCollegeNoticeCount(): Int

    @Query("SELECT * FROM college_notices WHERE id = :noticeId LIMIT 1")
    suspend fun getCollegeNoticeById(noticeId: String): CollegeNoticeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollegeNotice(notice: CollegeNoticeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollegeNotices(notices: List<CollegeNoticeEntity>)

    @Query("DELETE FROM college_notices WHERE id = :noticeId")
    suspend fun deleteCollegeNotice(noticeId: String)

    // Achievements & Certificates
    @Query("SELECT * FROM student_achievements WHERE userId = :userId ORDER BY unlockedAt DESC")
    fun observeAchievementsForUser(userId: String): Flow<List<StudentAchievementEntity>>

    @Query("SELECT * FROM student_achievements WHERE userId = :userId")
    suspend fun getAchievementsForUser(userId: String): List<StudentAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: StudentAchievementEntity)

    @Query("SELECT * FROM student_certificates WHERE userId = :userId ORDER BY issuedAt DESC")
    fun observeCertificatesForUser(userId: String): Flow<List<StudentCertificateEntity>>

    @Query("SELECT * FROM student_certificates ORDER BY issuedAt DESC")
    fun observeAllCertificates(): Flow<List<StudentCertificateEntity>>

    @Query("SELECT * FROM student_certificates WHERE id = :certId LIMIT 1")
    suspend fun getCertificateById(certId: String): StudentCertificateEntity?

    @Query("SELECT * FROM student_certificates WHERE userId = :userId AND referenceId = :referenceId AND status = 'VALID' LIMIT 1")
    suspend fun getValidCertificateByRef(userId: String, referenceId: String): StudentCertificateEntity?

    @Query("SELECT * FROM student_certificates WHERE userId = :userId AND referenceId = :referenceId LIMIT 1")
    suspend fun getCertificateByRef(userId: String, referenceId: String): StudentCertificateEntity?

    @Query("SELECT * FROM student_certificates WHERE referenceId = :referenceId AND status = 'VALID'")
    suspend fun getValidCertificatesForExam(referenceId: String): List<StudentCertificateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: StudentCertificateEntity)

    @Update
    suspend fun updateCertificate(certificate: StudentCertificateEntity)

    @Query("DELETE FROM student_achievements WHERE userId = :userId")
    suspend fun deleteAchievementsForUser(userId: String)

    @Query("DELETE FROM student_certificates WHERE userId = :userId")
    suspend fun deleteCertificatesForUser(userId: String)

    // Certificate Settings
    @Query("SELECT * FROM certificate_settings WHERE id = 'default_cert_settings' LIMIT 1")
    fun observeCertificateSettings(): Flow<CertificateSettingsEntity?>

    @Query("SELECT * FROM certificate_settings WHERE id = 'default_cert_settings' LIMIT 1")
    suspend fun getCertificateSettings(): CertificateSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificateSettings(settings: CertificateSettingsEntity)

    // Profile Change Requests & Audit Logs
    @Query("SELECT * FROM profile_change_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeProfileChangeRequestsForUser(userId: String): Flow<List<ProfileChangeRequestEntity>>

    @Query("SELECT * FROM profile_change_requests ORDER BY createdAt DESC")
    fun observeAllProfileChangeRequests(): Flow<List<ProfileChangeRequestEntity>>

    @Query("SELECT * FROM profile_change_requests WHERE id = :requestId LIMIT 1")
    suspend fun getProfileChangeRequestById(requestId: String): ProfileChangeRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfileChangeRequest(request: ProfileChangeRequestEntity)

    @Update
    suspend fun updateProfileChangeRequest(request: ProfileChangeRequestEntity)

    @Query("SELECT * FROM profile_change_logs WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeProfileChangeLogsForUser(userId: String): Flow<List<ProfileChangeLogEntity>>

    @Query("SELECT * FROM profile_change_logs ORDER BY createdAt DESC LIMIT 200")
    fun observeAllProfileChangeLogs(): Flow<List<ProfileChangeLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfileChangeLog(log: ProfileChangeLogEntity)

    @Query("DELETE FROM profile_change_requests WHERE userId = :userId")
    suspend fun deleteProfileChangeRequestsForUser(userId: String)

    @Query("DELETE FROM profile_change_logs WHERE userId = :userId")
    suspend fun deleteProfileChangeLogsForUser(userId: String)

    // Unassigned PDFs Queue
    @Query("SELECT * FROM unassigned_pdfs ORDER BY createdAt DESC")
    fun observeUnassignedPdfs(): Flow<List<UnassignedPdfEntity>>

    @Query("SELECT * FROM unassigned_pdfs WHERE id = :pdfId LIMIT 1")
    suspend fun getUnassignedPdfById(pdfId: String): UnassignedPdfEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnassignedPdf(pdf: UnassignedPdfEntity)

    @Update
    suspend fun updateUnassignedPdf(pdf: UnassignedPdfEntity)

    @Query("DELETE FROM unassigned_pdfs WHERE id = :pdfId")
    suspend fun deleteUnassignedPdf(pdfId: String)

    // Registration Admin Email Notifications
    @Query("SELECT * FROM registration_notifications ORDER BY registeredAt DESC")
    fun observeRegistrationNotifications(): Flow<List<RegistrationNotificationEntity>>

    @Query("SELECT * FROM registration_notifications WHERE id = :notificationId LIMIT 1")
    suspend fun getRegistrationNotificationById(notificationId: String): RegistrationNotificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistrationNotification(notification: RegistrationNotificationEntity)

    @Update
    suspend fun updateRegistrationNotification(notification: RegistrationNotificationEntity)

    // States
    @Query("SELECT * FROM states ORDER BY orderIndex ASC, name ASC")
    fun observeStates(): Flow<List<StateEntity>>

    @Query("SELECT COUNT(*) FROM states")
    suspend fun getStateCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertState(state: StateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStates(states: List<StateEntity>)

    @Query("DELETE FROM states WHERE id = :stateId")
    suspend fun deleteState(stateId: String)

    // Colleges
    @Query("SELECT * FROM colleges ORDER BY name ASC")
    fun observeColleges(): Flow<List<CollegeEntity>>

    @Query("SELECT COUNT(*) FROM colleges")
    suspend fun getCollegeCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollege(college: CollegeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColleges(colleges: List<CollegeEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCollegesIgnoreExisting(colleges: List<CollegeEntity>)

    @Query("DELETE FROM colleges WHERE id = :collegeId")
    suspend fun deleteCollege(collegeId: String)

    // Academic Sessions
    @Query("SELECT * FROM academic_sessions ORDER BY orderIndex DESC, label DESC")
    fun observeAcademicSessions(): Flow<List<AcademicSessionEntity>>

    @Query("SELECT COUNT(*) FROM academic_sessions")
    suspend fun getAcademicSessionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicSession(session: AcademicSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicSessions(sessions: List<AcademicSessionEntity>)

    @Query("DELETE FROM academic_sessions WHERE id = :sessionId")
    suspend fun deleteAcademicSession(sessionId: String)

    // Institution Verification Suggestions
    @Query("SELECT * FROM institution_suggestions ORDER BY createdAt DESC")
    fun observeInstitutionSuggestions(): Flow<List<InstitutionSuggestionEntity>>

    @Query("SELECT * FROM institution_suggestions WHERE id = :suggestionId LIMIT 1")
    suspend fun getInstitutionSuggestionById(suggestionId: String): InstitutionSuggestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstitutionSuggestion(suggestion: InstitutionSuggestionEntity)

    @Update
    suspend fun updateInstitutionSuggestion(suggestion: InstitutionSuggestionEntity)

    @Query("DELETE FROM institution_suggestions WHERE suggestedByUserId = :userId")
    suspend fun deleteInstitutionSuggestionsForUser(userId: String)

    // Idempotent Backfill Helpers
    @Query("UPDATE universities SET stateId = 'state_dl', supportedCourseIdsCsv = 'course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom' WHERE id IN ('univ_du_ba', 'univ_du_bcom') AND (stateId = '' OR stateId = 'state_wb')")
    suspend fun backfillDelhiUniversityState()

    @Query("UPDATE universities SET supportedCourseIdsCsv = 'course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom' WHERE supportedCourseIdsCsv = ''")
    suspend fun backfillUniversitySupportedCourses()

    @Query("UPDATE universities SET name = 'University of Calcutta', shortCode = 'CU', city = 'Kolkata' WHERE id = 'univ_cu_ba' AND name LIKE 'Bankim Sardar College%'")
    suspend fun ensureLegacyCollegeNamesNormalized()

    @Query("UPDATE users SET stateId = 'state_wb', collegeId = 'col_bankim_sardar' WHERE universityId = 'univ_cu_ba' AND stateId = '' AND collegeId = ''")
    suspend fun backfillLegacyCuUsers()

    @Query("UPDATE users SET stateId = 'state_dl' WHERE universityId IN ('univ_du_ba', 'univ_du_bcom') AND stateId = ''")
    suspend fun backfillLegacyDuUsers()

    @Query("UPDATE users SET stateId = 'state_wb', collegeId = 'col_ju_main' WHERE universityId = 'univ_ju_bsc' AND stateId = ''")
    suspend fun backfillLegacyJuUsers()

    suspend fun backfillLegacyUniversityStateAndCourses() {
        backfillDelhiUniversityState()
        backfillUniversitySupportedCourses()
        backfillLegacyCuUsers()
        backfillLegacyDuUsers()
        backfillLegacyJuUsers()
    }
}

