package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiConversionResult
import com.example.ai.AiStudyRepository
import com.example.ai.PlaceholderAiStudyRepository
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.repository.OtpDispatch
import com.example.data.repository.ScholarRepository
import com.example.data.repository.StudentProfileUpdateOutcome
import com.example.domain.CertificateVerificationResult
import com.example.util.BrandConstants
import com.example.util.ImageBrandingUtils
import com.example.util.PdfExportUtils
import com.example.util.PdfUtils
import com.example.util.ValidatedBrandImage
import com.example.util.ValidatedPdfResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AcademicCatalogState(
    val courses: List<CourseEntity> = emptyList(),
    val universities: List<UniversityEntity> = emptyList(),
    val semesters: List<SemesterEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val approvedChapters: List<ChapterEntity> = emptyList(),
    val allChapters: List<ChapterEntity> = emptyList(),
    val approvedMaterials: List<StudyMaterialEntity> = emptyList(),
    val approvedQuestions: List<QuestionEntity> = emptyList(),
    val publishedMockTests: List<MockTestEntity> = emptyList(),
    val previousYearPapers: List<PreviousYearPaperEntity> = emptyList(),
    val collegeNotices: List<CollegeNoticeEntity> = emptyList(),
    val states: List<StateEntity> = emptyList(),
    val colleges: List<CollegeEntity> = emptyList(),
    val academicSessions: List<AcademicSessionEntity> = emptyList()
)

data class StudentPrivateState(
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val completions: List<ChapterCompletionEntity> = emptyList(),
    val readingProgress: List<ReadingProgressEntity> = emptyList(),
    val history: List<HistoryEventEntity> = emptyList(),
    val attempts: List<MockTestAttemptEntity> = emptyList(),
    val examSessions: List<ExamSessionEntity> = emptyList(),
    val myUploads: List<StudentUploadEntity> = emptyList(),
    val publicUploads: List<StudentUploadEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val achievements: List<StudentAchievementEntity> = emptyList(),
    val certificates: List<StudentCertificateEntity> = emptyList(),
    val profileChangeRequests: List<ProfileChangeRequestEntity> = emptyList(),
    val profileChangeLogs: List<ProfileChangeLogEntity> = emptyList()
)

data class LeaderboardEntry(
    val userId: String,
    val displayName: String,
    val score: Int,
    val questionsAnswered: Int,
    val accuracyPercent: Int,
    val isCurrentUser: Boolean
)

data class AdminDashboardState(
    val allUsers: List<UserEntity> = emptyList(),
    val pendingMaterials: List<StudyMaterialEntity> = emptyList(),
    val allMaterials: List<StudyMaterialEntity> = emptyList(),
    val pendingQuestions: List<QuestionEntity> = emptyList(),
    val allQuestions: List<QuestionEntity> = emptyList(),
    val publicUploadRequests: List<StudentUploadEntity> = emptyList(),
    val allMockTests: List<MockTestEntity> = emptyList(),
    val allAttempts: List<MockTestAttemptEntity> = emptyList(),
    val allExamSessions: List<ExamSessionEntity> = emptyList(),
    val allCertificates: List<StudentCertificateEntity> = emptyList(),
    val systemLogs: List<SystemLogEntity> = emptyList(),
    val profileChangeRequests: List<ProfileChangeRequestEntity> = emptyList(),
    val profileChangeLogs: List<ProfileChangeLogEntity> = emptyList(),
    val unassignedPdfs: List<UnassignedPdfEntity> = emptyList(),
    val registrationNotifications: List<RegistrationNotificationEntity> = emptyList(),
    val institutionSuggestions: List<InstitutionSuggestionEntity> = emptyList()
)

class ScholarViewModel(
    private val repository: ScholarRepository,
    val aiRepository: AiStudyRepository
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val branding: StateFlow<BrandingSettingsEntity> = repository.observeBranding()
        .map { it ?: BrandingSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrandingSettingsEntity())

    val creatorProfile: StateFlow<CreatorProfileEntity> = repository.observeCreatorProfile()
        .map { it ?: CreatorProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CreatorProfileEntity())

    val certificateSettings: StateFlow<CertificateSettingsEntity> = repository.observeCertificateSettings()
        .map { it ?: CertificateSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CertificateSettingsEntity())

    val adminExists: StateFlow<Boolean> = repository.observeAdminCount()
        .map { it > 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val currentUser: StateFlow<UserEntity?> = preferences
        .flatMapLatest { prefs ->
            val uid = prefs.loggedInUserId
            if (uid.isNullOrBlank()) flowOf(null) else repository.observeValidatedUser(uid, prefs.sessionToken)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val catalogPart1 = combine(
        repository.observeCourses(),
        repository.observeUniversities(),
        repository.observeSemesters(),
        repository.observeSubjects(),
        repository.observeApprovedChapters()
    ) { courses, universities, semesters, subjects, approvedChapters ->
        AcademicCatalogState(
            courses = courses,
            universities = universities,
            semesters = semesters,
            subjects = subjects,
            approvedChapters = approvedChapters
        )
    }

    private val catalogPart2 = combine(
        catalogPart1,
        repository.observeAllChapters(),
        repository.observeApprovedMaterials(),
        repository.observeApprovedQuestions(),
        repository.observePublishedMockTests()
    ) { base, allChapters, materials, questions, tests ->
        base.copy(
            allChapters = allChapters,
            approvedMaterials = materials,
            approvedQuestions = questions,
            publishedMockTests = tests
        )
    }

    private val catalogPart3 = combine(
        catalogPart2,
        repository.observePreviousYearPapers(),
        repository.observeCollegeNotices()
    ) { base, pyqs, notices ->
        base.copy(
            previousYearPapers = pyqs,
            collegeNotices = notices
        )
    }

    val catalogState: StateFlow<AcademicCatalogState> = combine(
        catalogPart3,
        repository.observeStates(),
        repository.observeColleges(),
        repository.observeAcademicSessions()
    ) { base, states, colleges, sessions ->
        base.copy(
            states = states,
            colleges = colleges,
            academicSessions = sessions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AcademicCatalogState())

    val studentState: StateFlow<StudentPrivateState> = currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(StudentPrivateState())
            } else {
                val p1 = combine(
                    repository.observeBookmarks(user.id),
                    repository.observeCompletions(user.id),
                    repository.observeReadingProgress(user.id),
                    repository.observeHistory(user.id)
                ) { bookmarks, completions, progress, history ->
                    StudentPrivateState(
                        bookmarks = bookmarks,
                        completions = completions,
                        readingProgress = progress,
                        history = history
                    )
                }
                val p2 = combine(
                    p1,
                    repository.observeAttemptsForUser(user.id),
                    repository.observeExamSessionsForUser(user.id),
                    repository.observeStudentUploads(user.id),
                    repository.observeApprovedPublicUploads()
                ) { base, attempts, sessions, myUploads, publicUploads ->
                    base.copy(
                        attempts = attempts,
                        examSessions = sessions,
                        myUploads = myUploads,
                        publicUploads = publicUploads
                    )
                }
                val p3 = combine(
                    p2,
                    repository.observeNotifications(user.id),
                    repository.observeAchievements(user.id),
                    repository.observeCertificates(user.id)
                ) { base, notifications, achievements, certificates ->
                    base.copy(
                        notifications = notifications,
                        achievements = achievements,
                        certificates = certificates
                    )
                }
                combine(
                    p3,
                    repository.observeProfileChangeRequestsForUser(user.id),
                    repository.observeProfileChangeLogsForUser(user.id)
                ) { base, requests, changeLogs ->
                    base.copy(
                        profileChangeRequests = requests,
                        profileChangeLogs = changeLogs
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudentPrivateState())

    val allVerifiedAttempts: StateFlow<List<MockTestAttemptEntity>> = repository.observeAllAttempts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntry>> = combine(
        repository.observeAllUsers(),
        repository.observeAllAttempts(),
        currentUser
    ) { users, attempts, activeUser ->
        val students = users.filter { it.role == UserRole.STUDENT.name && it.isActive }
        students.map { student ->
            val userAttempts = attempts.filter { it.userId == student.id }
            val totalScore = userAttempts.sumOf { it.score }
            val totalQs = userAttempts.sumOf { it.totalQuestions }
            val totalCorrect = userAttempts.sumOf { it.correctCount }
            val accuracy = if (totalQs > 0) ((totalCorrect * 100) / totalQs).coerceIn(0, 100) else 0
            val isMe = activeUser?.id == student.id
            LeaderboardEntry(
                userId = student.id,
                displayName = if (isMe) "${student.fullName} (You)" else student.fullName,
                score = totalScore,
                questionsAnswered = totalQs,
                accuracyPercent = accuracy,
                isCurrentUser = isMe
            )
        }.sortedWith(
            compareByDescending<LeaderboardEntry> { it.score }
                .thenByDescending { it.accuracyPercent }
                .thenBy { it.displayName }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminState: StateFlow<AdminDashboardState> = currentUser
        .flatMapLatest { user ->
            if (user?.role != UserRole.SUPER_ADMIN.name) {
                flowOf(AdminDashboardState())
            } else {
                val a1 = combine(
                    repository.observeAllUsers(),
                    repository.observePendingMaterials(),
                    repository.observeAllMaterials(),
                    repository.observePendingQuestions(),
                    repository.observeAllQuestions()
                ) { users, pendingMats, allMats, pendingQs, allQs ->
                    AdminDashboardState(
                        allUsers = users,
                        pendingMaterials = pendingMats,
                        allMaterials = allMats,
                        pendingQuestions = pendingQs,
                        allQuestions = allQs
                    )
                }
                val a2 = combine(
                    a1,
                    repository.observePublicRequestedUploads(),
                    repository.observeAllMockTests(),
                    repository.observeAllAttempts(),
                    repository.observeSystemLogs()
                ) { base, uploadReqs, tests, attempts, logs ->
                    base.copy(
                        publicUploadRequests = uploadReqs,
                        allMockTests = tests,
                        allAttempts = attempts,
                        systemLogs = logs
                    )
                }
                val a3 = combine(
                    a2,
                    repository.observeAllExamSessions(),
                    repository.observeAllCertificates(),
                    repository.observeAllProfileChangeRequests()
                ) { base, sessions, certs, profileReqs ->
                    base.copy(
                        allExamSessions = sessions,
                        allCertificates = certs,
                        profileChangeRequests = profileReqs
                    )
                }
                combine(
                    a3,
                    repository.observeAllProfileChangeLogs(),
                    repository.observeUnassignedPdfs(),
                    repository.observeRegistrationNotifications(),
                    repository.observeInstitutionSuggestions()
                ) { base, changeLogs, unassignedPdfs, registrationNotifications, institutionSuggestions ->
                    base.copy(
                        profileChangeLogs = changeLogs,
                        unassignedPdfs = unassignedPdfs,
                        registrationNotifications = registrationNotifications,
                        institutionSuggestions = institutionSuggestions
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardState())

    // Transient UI feedback messages
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _latestPdfValidation = MutableStateFlow<ValidatedPdfResult?>(null)
    val latestPdfValidation: StateFlow<ValidatedPdfResult?> = _latestPdfValidation.asStateFlow()

    private val _latestAiPreview = MutableStateFlow<AiConversionResult?>(null)
    val latestAiPreview: StateFlow<AiConversionResult?> = _latestAiPreview.asStateFlow()

    private val _previewLogoImage = MutableStateFlow<ValidatedBrandImage?>(null)
    val previewLogoImage: StateFlow<ValidatedBrandImage?> = _previewLogoImage.asStateFlow()

    private val _previewBannerImage = MutableStateFlow<ValidatedBrandImage?>(null)
    val previewBannerImage: StateFlow<ValidatedBrandImage?> = _previewBannerImage.asStateFlow()

    // One-time Bengali welcome popup shown only right after a new student completes registration
    private val _pendingWelcomeStudentName = MutableStateFlow<String?>(null)
    val pendingWelcomeStudentName: StateFlow<String?> = _pendingWelcomeStudentName.asStateFlow()

    fun dismissWelcomeModal() {
        _pendingWelcomeStudentName.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearPdfAndAiPreview() {
        _latestPdfValidation.value = null
        _latestAiPreview.value = null
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun requestStudentRegistrationOtp(
        fullName: String,
        mobileNumber: String,
        rawDob: String,
        language: AppLanguage,
        onResult: (Result<OtpDispatch>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestStudentRegistrationOtp(fullName, mobileNumber, rawDob, language)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun verifyRegistrationOtpAndCreateStudent(
        challengeId: String,
        otp: String,
        fullName: String,
        mobileNumber: String,
        rawDob: String,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.verifyRegistrationOtpAndCreateStudent(
                challengeId, otp, fullName, mobileNumber, rawDob,
                courseId, universityId, semesterId, language
            )
            res.onSuccess { createdUser ->
                _pendingWelcomeStudentName.value = createdUser.fullName
            }
            _isBusy.value = false
            onResult(res)
        }
    }

    fun adminRetryRegistrationNotification(logId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.retryRegistrationNotification(admin, logId)
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { updated ->
                    if (updated.emailStatus == com.example.network.RegistrationEmailConstants.STATUS_SENT) {
                        "Admin notification email sent for ${updated.studentName}."
                    } else {
                        "Email retry failed: ${updated.statusMessage}"
                    }
                },
                onFailure = { err -> err.message ?: "Retry failed." }
            )
        }
    }

    fun requestStudentLoginOtp(
        mobileNumber: String,
        language: AppLanguage,
        onResult: (Result<OtpDispatch>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestStudentLoginOtp(mobileNumber, language)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun verifyStudentLoginOtp(
        challengeId: String,
        otp: String,
        mobileNumber: String,
        language: AppLanguage,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.verifyStudentLoginOtp(challengeId, otp, mobileNumber, language)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun requestProfileUpdateOtp(
        newFullName: String,
        newPhone: String,
        newDob: String,
        language: AppLanguage,
        onResult: (Result<OtpDispatch>) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestProfileUpdateOtp(user, newFullName, newPhone, newDob, language)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun verifyAndApplyProfileUpdate(
        challengeId: String,
        otp: String,
        newFullName: String,
        newPhone: String,
        newDob: String,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.verifyAndApplyProfileUpdate(
                user, challengeId, otp, newFullName, newPhone, newDob,
                courseId, universityId, semesterId, language
            )
            _isBusy.value = false
            if (res.isSuccess) {
                _statusMessage.value = "Profile updated after OTP verification."
            }
            onResult(res)
        }
    }

    fun setDobPrivacy(dobPrivate: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.setDobPrivacy(user, dobPrivate)
            if (res.isSuccess) {
                _statusMessage.value = if (dobPrivate) "Date of Birth set to Private." else "Date of Birth visible in your profile."
            }
        }
    }

    fun requestAccountActionOtp(language: AppLanguage, onResult: (Result<OtpDispatch>) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestAccountActionOtp(user, language)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun registerUser(
        fullName: String,
        email: String?,
        phone: String?,
        password: String,
        recoveryQuestion: String,
        recoveryAnswer: String,
        role: UserRole,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.registerUser(
                fullName, email, phone, password, recoveryQuestion, recoveryAnswer,
                role, courseId, universityId, semesterId, language
            )
            _isBusy.value = false
            onResult(res)
        }
    }

    fun login(
        identifier: String,
        password: String,
        requiredRole: UserRole? = null,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.login(identifier, password, requiredRole)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun findRecoveryQuestion(identifier: String, onResult: (Result<Pair<String, String>>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.findRecoveryQuestion(identifier))
        }
    }

    fun resetPassword(userId: String, answer: String, newPass: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.resetPasswordWithRecovery(userId, answer, newPass))
        }
    }

    fun logout() {
        val uid = currentUser.value?.id
        viewModelScope.launch { repository.logout(uid) }
    }

    fun updateProfile(
        fullName: String,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.updateStudentProfile(user, fullName, courseId, universityId, semesterId, language)
            _statusMessage.value = if (res.isSuccess) "Profile saved to database." else res.exceptionOrNull()?.message
        }
    }

    fun updateStudentAvatar(context: Context, uri: Uri) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val imgRes = ImageBrandingUtils.importAndValidateImage(context, uri, "avatar_${user.id.take(6)}")
            _isBusy.value = false
            if (imgRes.isSuccess) {
                val saveRes = repository.updateUserAvatar(user, imgRes.getOrNull()?.localPath, actorUserId = user.id)
                _statusMessage.value = if (saveRes.isSuccess) "Profile photo updated." else saveRes.exceptionOrNull()?.message
            } else {
                _statusMessage.value = imgRes.exceptionOrNull()?.message ?: "Could not load selected image."
            }
        }
    }

    fun cropAndSaveStudentAvatar(
        context: Context,
        uri: Uri,
        zoom: Float,
        offsetXFraction: Float,
        offsetYFraction: Float,
        onDone: (Boolean) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val cropped = ImageBrandingUtils.cropAndSaveAvatar(
                context = context,
                uri = uri,
                zoom = zoom,
                offsetXFraction = offsetXFraction,
                offsetYFraction = offsetYFraction,
                userId = user.id
            )
            if (cropped.isSuccess) {
                val saveRes = repository.updateUserAvatar(user, cropped.getOrNull()?.localPath, actorUserId = user.id)
                _isBusy.value = false
                if (saveRes.isSuccess) {
                    _statusMessage.value = "Cropped profile photo saved securely."
                    onDone(true)
                } else {
                    _statusMessage.value = saveRes.exceptionOrNull()?.message ?: "Could not save profile photo."
                    onDone(false)
                }
            } else {
                _isBusy.value = false
                _statusMessage.value = cropped.exceptionOrNull()?.message ?: "Could not crop selected photo."
                onDone(false)
            }
        }
    }

    fun removeStudentAvatar() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateUserAvatar(user, null, actorUserId = user.id)
            _isBusy.value = false
            _statusMessage.value = if (res.isSuccess) {
                "Profile photo removed."
            } else {
                res.exceptionOrNull()?.message ?: "Could not remove profile photo."
            }
        }
    }

    fun requestMobileChangeOtp(
        targetUserId: String,
        newPhone: String,
        language: AppLanguage,
        onResult: (Result<OtpDispatch>) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestMobileChangeOtp(user, targetUserId, newPhone, language)
            _isBusy.value = false
            onResult(res)
        }
    }

    fun applyStudentProfileChanges(
        targetUserId: String,
        newFullName: String,
        newDob: String,
        newPhone: String,
        newSubjectName: String,
        newStudentId: String,
        newSubjectCode: String,
        newCourseId: String,
        newUniversityId: String,
        newSemesterId: String,
        reasonForProtectedChanges: String = "",
        mobileOtpChallengeId: String? = null,
        mobileOtpCode: String? = null,
        language: AppLanguage,
        onResult: (Result<StudentProfileUpdateOutcome>) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.applySelfStudentProfileChanges(
                actorUser = user,
                targetUserId = targetUserId,
                newFullName = newFullName,
                newDob = newDob,
                newPhone = newPhone,
                newSubjectName = newSubjectName,
                newStudentId = newStudentId,
                newSubjectCode = newSubjectCode,
                newCourseId = newCourseId,
                newUniversityId = newUniversityId,
                newSemesterId = newSemesterId,
                reasonForProtectedChanges = reasonForProtectedChanges,
                mobileOtpChallengeId = mobileOtpChallengeId,
                mobileOtpCode = mobileOtpCode,
                language = language
            )
            _isBusy.value = false
            res.onSuccess { outcome ->
                _statusMessage.value = if (outcome.appliedFields.isNotEmpty()) {
                    "Profile updated (${outcome.appliedFields.joinToString(", ")})."
                } else {
                    "Profile preferences saved."
                }
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not update profile."
            }
            onResult(res)
        }
    }

    fun adminReviewProfileChangeRequest(requestId: String, approve: Boolean, note: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.adminReviewProfileChangeRequest(admin, requestId, approve, note)
            _statusMessage.value = if (res.isSuccess) {
                if (approve) "Student profile update approved and applied." else "Profile change request declined."
            } else {
                res.exceptionOrNull()?.message
            }
        }
    }

    fun submitStudentFeedback(subject: String, message: String, onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.submitStudentFeedback(user, subject, message)
            if (res.isSuccess) {
                _statusMessage.value = "Feedback sent to Super Admin logs."
                onDone(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
                onDone(false)
            }
        }
    }

    fun recordChapterOpened(chapter: ChapterEntity, subject: SubjectEntity?) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.recordHistoryEvent(
                userId = user.id,
                subjectId = subject?.id ?: chapter.subjectId,
                subjectName = subject?.name ?: "Subject",
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                actionType = ActivityActionType.OPENED_CHAPTER,
                detailTitle = "Opened Chapter ${chapter.number}: ${chapter.title}"
            )
            if (res.isFailure) {
                _statusMessage.value = "Failed saving study history: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun recordMaterialOpened(material: StudyMaterialEntity, chapter: ChapterEntity, subject: SubjectEntity?) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.recordHistoryEvent(
                userId = user.id,
                subjectId = subject?.id ?: chapter.subjectId,
                subjectName = subject?.name ?: "Subject",
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                actionType = ActivityActionType.OPENED_PDF_OR_NOTE,
                detailTitle = material.title
            )
        }
    }

    fun recordQuestionOrAnswerViewed(
        question: QuestionEntity,
        chapterTitle: String,
        subjectName: String,
        viewedAnswer: Boolean
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.recordHistoryEvent(
                userId = user.id,
                subjectId = question.subjectId,
                subjectName = subjectName,
                chapterId = question.chapterId,
                chapterTitle = chapterTitle,
                actionType = if (viewedAnswer) ActivityActionType.VIEWED_ANSWER else ActivityActionType.VIEWED_QUESTION,
                detailTitle = question.questionText.take(80)
            )
        }
    }

    fun saveReadingPosition(
        chapter: ChapterEntity,
        subject: SubjectEntity?,
        sectionIndex: Int,
        progressPercent: Int
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.saveReadingPosition(
                userId = user.id,
                chapterId = chapter.id,
                subjectId = subject?.id ?: chapter.subjectId,
                chapterTitle = chapter.title,
                subjectName = subject?.name ?: "Subject",
                sectionIndex = sectionIndex,
                progressPercent = progressPercent
            )
            if (res.isFailure) {
                _statusMessage.value = "Could not persist reading position."
            }
        }
    }

    fun toggleBookmark(
        targetType: String,
        targetId: String,
        title: String,
        subtitle: String,
        chapterId: String,
        subjectId: String,
        subjectName: String,
        chapterTitle: String
    ) {
        val user = currentUser.value ?: return
        val isBookmarked = studentState.value.bookmarks.any { it.targetId == targetId }
        viewModelScope.launch {
            val res = repository.toggleBookmark(
                user.id, isBookmarked, targetType, targetId, title, subtitle,
                chapterId, subjectId, subjectName, chapterTitle
            )
            _statusMessage.value = when (res.getOrNull()) {
                true -> "Bookmarked and saved to database."
                false -> "Bookmark removed."
                null -> "Bookmark error: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun toggleChapterCompleted(chapter: ChapterEntity, subject: SubjectEntity?) {
        val user = currentUser.value ?: return
        val subjectId = subject?.id ?: chapter.subjectId
        val isCompleted = studentState.value.completions.any { it.chapterId == chapter.id }
        val completedBefore = studentState.value.completions.count { it.subjectId == subjectId }
        val totalSubjectChapters = catalogState.value.approvedChapters.count { it.subjectId == subjectId }.coerceAtLeast(1)
        viewModelScope.launch {
            val res = repository.toggleChapterCompletion(
                userId = user.id,
                studentName = user.fullName,
                currentlyCompleted = isCompleted,
                chapterId = chapter.id,
                subjectId = subjectId,
                subjectName = subject?.name ?: "Subject",
                chapterTitle = chapter.title,
                completedInSubjectBefore = completedBefore,
                approvedSubjectChapterCount = totalSubjectChapters
            )
            _statusMessage.value = when (res.getOrNull()) {
                true -> "Chapter completed! Progress & achievements updated."
                false -> "Chapter completion cleared."
                null -> "Save failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun recordAudioSessionStarted() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.awardAudioLearningBadge(user.id)
        }
    }

    fun validateAndPickPdf(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = PdfUtils.importAndValidatePdf(context, uri)
            _isBusy.value = false
            if (res.isSuccess) {
                _latestPdfValidation.value = res.getOrNull()
                _statusMessage.value = "PDF validated (${res.getOrNull()?.pageCount} pages)."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message ?: "Invalid PDF selected."
            }
        }
    }

    fun submitStudentUpload(
        chapterId: String,
        subjectId: String,
        title: String,
        notesText: String,
        requestPublic: Boolean,
        onDone: (Boolean) -> Unit
    ) {
        val user = currentUser.value ?: return
        val pdf = _latestPdfValidation.value
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitStudentUpload(
                user = user,
                chapterId = chapterId,
                subjectId = subjectId,
                title = title,
                notesText = notesText,
                pdfPath = pdf?.localPath,
                pdfFileName = pdf?.displayName,
                fileSizeBytes = pdf?.sizeBytes ?: 0L,
                requestPublic = requestPublic
            )
            _isBusy.value = false
            if (res.isSuccess) {
                _latestPdfValidation.value = null
                _statusMessage.value = if (requestPublic) {
                    "Uploaded privately and submitted to Super Admin for public approval."
                } else {
                    "Saved to your private study notes."
                }
                onDone(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
                onDone(false)
            }
        }
    }

    fun recordTestStarted(test: MockTestEntity, subjectName: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.markExamStarted(user.id, test.id)
            repository.recordHistoryEvent(
                userId = user.id,
                subjectId = test.subjectId,
                subjectName = subjectName,
                chapterId = test.chapterId,
                chapterTitle = test.title,
                actionType = ActivityActionType.STARTED_TEST,
                detailTitle = "Started ${test.title}"
            )
        }
    }

    fun submitMockTestAttempt(
        test: MockTestEntity,
        questions: List<QuestionEntity>,
        selectedAnswers: Map<String, Int>,
        mode: TestMode,
        durationSeconds: Int,
        startedAt: Long,
        subjectName: String,
        onSaved: (MockTestAttemptEntity) -> Unit
    ) {
        val user = currentUser.value ?: return
        val cat = catalogState.value
        val courseName = cat.courses.find { it.id == (test.courseId.ifBlank { user.courseId }) }?.let { "${it.code} (${it.name})" }
            ?: "Undergraduate Course"
        val universityName = cat.universities.find { it.id == user.universityId }?.name
            ?: BrandConstants.ALL_COLLEGE_TITLE
        val semesterTitle = cat.semesters.find { it.id == (test.semesterId.ifBlank { user.semesterId }) }?.title
            ?: "Semester 1"

        viewModelScope.launch {
            var correctCount = 0
            val answerJson = JSONObject()
            questions.forEach { q ->
                val chosen = selectedAnswers[q.id] ?: -1
                answerJson.put(q.id, chosen)
                if (chosen == q.correctOptionIndex && q.correctOptionIndex >= 0) {
                    correctCount++
                }
            }
            val totalQs = questions.size.coerceAtLeast(1)
            val score = (correctCount * test.totalMarks) / totalQs
            val attempt = MockTestAttemptEntity(
                id = "att_${UUID.randomUUID().toString().take(10)}",
                userId = user.id,
                testId = test.id,
                testTitle = test.title,
                subjectId = test.subjectId,
                mode = mode.name,
                score = score,
                totalMarks = test.totalMarks,
                correctCount = correctCount,
                totalQuestions = questions.size,
                durationSeconds = durationSeconds,
                answersJson = answerJson.toString(),
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                isVerified = true
            )
            val res = repository.saveMockTestAttempt(
                attempt = attempt,
                studentName = user.fullName,
                courseName = courseName,
                universityName = universityName,
                semesterTitle = semesterTitle,
                subjectName = subjectName,
                chapterTitle = test.title
            )
            if (res.isSuccess) {
                val gotCert = res.getOrNull() == true
                _statusMessage.value = if (gotCert) {
                    "Exam submitted (${score}/${test.totalMarks}) — Rank calculated & Certificate unlocked!"
                } else {
                    "Exam submitted (${score}/${test.totalMarks}). Score ${certificateSettings.value.minPassPercentage}%+ to unlock your certificate."
                }
                onSaved(attempt)
            } else {
                _statusMessage.value = "Failed saving test result: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun verifyCertificate(certId: String, onResult: (CertificateVerificationResult) -> Unit) {
        viewModelScope.launch {
            onResult(repository.verifyCertificateById(certId))
        }
    }

    fun downloadOwnCertificateToUri(
        context: Context,
        uri: Uri,
        certId: String,
        onDone: (Boolean, String) -> Unit
    ) {
        val user = currentUser.value
        if (user == null) {
            onDone(false, "Sign in required to download certificates.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val accessRes = repository.assertStudentCanAccessCertificate(user.id, certId)
            if (accessRes.isFailure) {
                _isBusy.value = false
                val msg = accessRes.exceptionOrNull()?.message ?: "Unauthorized certificate access."
                _statusMessage.value = msg
                onDone(false, msg)
                return@launch
            }
            val cert = accessRes.getOrThrow()
            val settings = certificateSettings.value
            val cachedFile = PdfExportUtils.generateCertificatePdfFile(context, cert, settings)
            if (cachedFile.isSuccess) {
                repository.updateCertificatePdfPath(cert.id, cachedFile.getOrThrow().absolutePath)
            }
            val writeRes = PdfExportUtils.writeCertificateToUri(context, uri, cert, settings)
            _isBusy.value = false
            if (writeRes.isSuccess) {
                _statusMessage.value = "Certificate PDF downloaded."
                onDone(true, "Certificate PDF downloaded.")
            } else {
                val err = writeRes.exceptionOrNull()?.message ?: "Failed saving certificate PDF."
                _statusMessage.value = err
                onDone(false, err)
            }
        }
    }

    fun adminRevokeCertificate(certId: String, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.adminRevokeCertificate(admin, certId, reason)
            _statusMessage.value = if (res.isSuccess) "Certificate revoked and logged." else res.exceptionOrNull()?.message
        }
    }

    fun adminCorrectScoreAndReissue(attemptId: String, newScore: Int, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.adminCorrectScoreAndReissue(admin, attemptId, newScore, reason)
            _statusMessage.value = if (res.isSuccess) {
                val reissued = res.getOrNull()
                if (reissued != null) "Marks updated, ranks synced, and certificate reissued (${reissued.id})."
                else "Marks updated & ranks recalculated."
            } else {
                res.exceptionOrNull()?.message
            }
        }
    }

    fun adminUpdateCertificateSettings(minPassPercentage: Int, designTheme: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.adminUpdateCertificateSettings(admin, minPassPercentage, designTheme)
            _statusMessage.value = if (res.isSuccess) "Certificate eligibility & border settings updated." else res.exceptionOrNull()?.message
        }
    }

    fun adminPickAndSaveSignature(context: Context, uri: Uri) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val imgRes = ImageBrandingUtils.importAndValidateImage(context, uri, "signature")
            if (imgRes.isSuccess) {
                val saveRes = repository.adminUpdateSignatureImage(admin, imgRes.getOrThrow().localPath)
                _statusMessage.value = if (saveRes.isSuccess) "Authorized signature updated." else saveRes.exceptionOrNull()?.message
            } else {
                _statusMessage.value = imgRes.exceptionOrNull()?.message ?: "Invalid signature image."
            }
            _isBusy.value = false
        }
    }

    fun adminRestoreDefaultSignature() {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.adminUpdateSignatureImage(admin, null)
            _statusMessage.value = if (res.isSuccess) "Restored original HD authorized signature." else res.exceptionOrNull()?.message
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    // Super Admin Actions
    fun adminConvertPdfToStudyPack(
        chapter: ChapterEntity,
        subject: SubjectEntity?,
        semesterId: String,
        courseId: String
    ) {
        val admin = currentUser.value ?: return
        val pdf = _latestPdfValidation.value ?: run {
            _statusMessage.value = "Please pick a valid PDF first."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.convertPdfToStudyMaterial(
                pdfResult = pdf,
                chapterId = chapter.id,
                subjectId = subject?.id ?: chapter.subjectId,
                semesterId = semesterId,
                courseId = courseId,
                chapterTitle = chapter.title,
                adminUserId = admin.id
            )
            _isBusy.value = false
            if (res.isSuccess) {
                _latestAiPreview.value = res.getOrNull()
                _statusMessage.value = "PDF converted! Preview below and queue for approval."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminGenerateFromNotes(
        chapter: ChapterEntity,
        subject: SubjectEntity?,
        semesterId: String,
        courseId: String,
        notes: String
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.generateChapterStudyPack(
                chapterId = chapter.id,
                subjectId = subject?.id ?: chapter.subjectId,
                semesterId = semesterId,
                courseId = courseId,
                chapterTitle = chapter.title,
                sourceNotes = notes,
                adminUserId = admin.id
            )
            _isBusy.value = false
            if (res.isSuccess) {
                _latestAiPreview.value = res.getOrNull()
                _statusMessage.value = "AI draft generated! Sent to preview — must enter Pending Approval before students see it."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminSendPreviewToPendingQueue() {
        val admin = currentUser.value ?: return
        val preview = _latestAiPreview.value ?: return
        viewModelScope.launch {
            val res = repository.saveGeneratedContentToPendingQueue(admin, preview.material, preview.generatedQuestions)
            if (res.isSuccess) {
                _latestAiPreview.value = null
                _latestPdfValidation.value = null
                _statusMessage.value = "Sent to Pending Approval queue. Students cannot view it until approved."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminApproveMaterial(
        material: StudyMaterialEntity,
        approve: Boolean,
        editedTitle: String,
        editedSummary: String,
        note: String
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.approveOrRejectMaterial(admin, material, approve, editedTitle, editedSummary, note)
            _statusMessage.value = if (res.isSuccess) {
                if (approve) "Material approved and published to Study Library." else "Material rejected."
            } else res.exceptionOrNull()?.message
        }
    }

    fun adminApproveQuestion(question: QuestionEntity, approve: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.approveOrRejectQuestion(admin, question, approve)
            _statusMessage.value = if (res.isSuccess) {
                if (approve) "Question approved." else "Question rejected."
            } else res.exceptionOrNull()?.message
        }
    }

    fun adminReviewStudentUpload(upload: StudentUploadEntity, approve: Boolean, feedback: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.approveOrRejectStudentUpload(admin, upload, approve, feedback)
            _statusMessage.value = if (res.isSuccess) {
                if (approve) "Student upload approved for public library." else "Student upload rejected."
            } else res.exceptionOrNull()?.message
        }
    }

    fun adminAttachOriginalPdfDirect(
        chapter: ChapterEntity,
        displayTitle: String,
        summary: String,
        publishImmediately: Boolean = true
    ) {
        val admin = currentUser.value ?: return
        val pdf = _latestPdfValidation.value ?: run {
            _statusMessage.value = "Please pick a valid PDF first."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminAttachOriginalPdfToChapter(
                admin = admin,
                chapter = chapter,
                displayTitle = displayTitle,
                summary = summary,
                localPath = pdf.localPath,
                originalFileName = pdf.displayName,
                publishImmediately = publishImmediately
            )
            _isBusy.value = false
            if (res.isSuccess) {
                _latestPdfValidation.value = null
                _statusMessage.value = "Original PDF '${pdf.displayName}' attached verbatim to Chapter ${chapter.number}."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminSendLatestPdfToUnassigned(displayTitle: String, note: String) {
        val admin = currentUser.value ?: return
        val pdf = _latestPdfValidation.value ?: run {
            _statusMessage.value = "Please pick a valid PDF first."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.queueUnassignedPdf(
                actor = admin,
                fileName = pdf.displayName,
                displayTitle = displayTitle,
                localPath = pdf.localPath,
                pageCount = pdf.pageCount,
                note = note
            )
            _isBusy.value = false
            if (res.isSuccess) {
                _latestPdfValidation.value = null
                _statusMessage.value = "Placed '${pdf.displayName}' in Unassigned PDF section for review."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminAssignUnassignedPdf(
        unassignedId: String,
        courseId: String,
        semesterId: String,
        subject: SubjectEntity,
        chapter: ChapterEntity,
        publishNow: Boolean = true
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminAssignUnassignedPdf(admin, unassignedId, courseId, semesterId, subject, chapter, publishNow)
            _isBusy.value = false
            _statusMessage.value = if (res.isSuccess) {
                "Assigned original PDF to ${subject.name} • Chapter ${chapter.number}."
            } else {
                res.exceptionOrNull()?.message
            }
        }
    }

    fun adminDismissUnassignedPdf(unassignedId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.adminDismissUnassignedPdf(admin, unassignedId)
            _statusMessage.value = if (res.isSuccess) "Removed from Unassigned PDF queue." else res.exceptionOrNull()?.message
        }
    }

    fun adminToggleUserActive(user: UserEntity) {
        val admin = currentUser.value ?: return
        if (user.id == admin.id) {
            _statusMessage.value = "Cannot deactivate your own active Super Admin account."
            return
        }
        viewModelScope.launch {
            repository.setUserActive(admin, user.id, !user.isActive)
        }
    }

    fun adminAddCourse(code: String, name: String, desc: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addCourse(admin, code, name, desc)
            _statusMessage.value = if (res.isSuccess) "Course added." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddUniversity(courseId: String, name: String, shortCode: String, city: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addUniversity(admin, courseId, name, shortCode, city)
            _statusMessage.value = if (res.isSuccess) "University added." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddSemester(universityId: String, number: Int, title: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addSemester(admin, universityId, number, title)
            _statusMessage.value = if (res.isSuccess) "Semester added." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddSubject(semesterId: String, code: String, name: String, desc: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addSubject(admin, semesterId, code, name, desc)
            _statusMessage.value = if (res.isSuccess) "Subject added." else res.exceptionOrNull()?.message
        }
    }

    fun adminAddChapter(subjectId: String, number: Int, title: String, overview: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addChapter(admin, subjectId, number, title, overview)
            _statusMessage.value = if (res.isSuccess) "Chapter added." else res.exceptionOrNull()?.message
        }
    }

    fun adminCreateMockTest(
        title: String,
        description: String,
        scope: TestScope,
        courseId: String,
        semesterId: String,
        subjectId: String,
        chapterId: String,
        durationMinutes: Int,
        questionIds: List<String>
    ) {
        val admin = currentUser.value ?: return
        if (title.isBlank() || questionIds.isEmpty()) {
            _statusMessage.value = "Enter a test title and select at least 1 MCQ."
            return
        }
        viewModelScope.launch {
            val qArray = JSONArray(questionIds)
            val test = MockTestEntity(
                id = "test_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                description = description.trim().ifBlank { "${scope.label} evaluation" },
                scope = scope.name,
                courseId = courseId,
                semesterId = semesterId,
                subjectId = subjectId,
                chapterId = chapterId,
                durationMinutes = durationMinutes.coerceIn(5, 180),
                totalMarks = questionIds.size * 10,
                questionIdsJson = qArray.toString(),
                isPublished = true,
                createdByUserId = admin.id
            )
            val res = repository.createMockTest(admin, test)
            _statusMessage.value = if (res.isSuccess) "Mock test published!" else res.exceptionOrNull()?.message
        }
    }

    fun adminPublishNotice(
        title: String,
        category: String,
        summary: String,
        body: String,
        courseId: String,
        semesterId: String,
        isPinned: Boolean,
        attachLatestPdf: Boolean
    ) {
        val admin = currentUser.value ?: return
        if (title.isBlank() || body.isBlank()) {
            _statusMessage.value = "Please enter a notice title and full notice text."
            return
        }
        val pdf = if (attachLatestPdf) _latestPdfValidation.value else null
        viewModelScope.launch {
            val notice = CollegeNoticeEntity(
                id = "notice_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                category = category,
                summary = summary.trim().ifBlank { body.trim().take(120) },
                body = body.trim(),
                courseId = courseId.ifBlank { "ALL" },
                semesterId = semesterId.ifBlank { "ALL" },
                pdfPath = pdf?.localPath,
                pdfFileName = pdf?.displayName,
                isPinned = isPinned,
                publishedBy = "${admin.fullName} • College Admin"
            )
            val res = repository.publishCollegeNotice(admin, notice)
            if (res.isSuccess) {
                if (attachLatestPdf) _latestPdfValidation.value = null
                _statusMessage.value = "College notice published to Notice Board & Notifications!"
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminDeleteNotice(noticeId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.deleteCollegeNotice(admin, noticeId)
            _statusMessage.value = if (res.isSuccess) "Notice deleted." else res.exceptionOrNull()?.message
        }
    }

    fun adminPublishPyqPaper(
        courseId: String,
        semesterId: String,
        subjectId: String,
        year: Int,
        title: String,
        examType: String,
        languageCode: String,
        durationLabel: String,
        totalMarks: Int,
        questionPaperText: String,
        answerKeyText: String,
        importantQsRaw: String,
        attachLatestPdf: Boolean
    ) {
        val admin = currentUser.value ?: return
        if (title.isBlank() || questionPaperText.isBlank()) {
            _statusMessage.value = "Enter a paper title and question paper content."
            return
        }
        val pdf = if (attachLatestPdf) _latestPdfValidation.value else null
        val impList = importantQsRaw
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val impJson = JSONArray(impList).toString()
        viewModelScope.launch {
            val paper = PreviousYearPaperEntity(
                id = "pyq_${UUID.randomUUID().toString().take(8)}",
                courseId = courseId,
                semesterId = semesterId,
                subjectId = subjectId,
                year = year.coerceIn(2000, 2035),
                title = title.trim(),
                examType = examType,
                language = languageCode,
                durationLabel = durationLabel.ifBlank { "2 Hours" },
                totalMarks = totalMarks.coerceIn(10, 200),
                questionPaperText = questionPaperText.trim(),
                answerKeyText = answerKeyText.trim().ifBlank { "Model answers will be updated shortly." },
                importantQuestionsJson = impJson,
                pdfPath = pdf?.localPath,
                pdfFileName = pdf?.displayName,
                createdByUserId = admin.id
            )
            val res = repository.publishPreviousYearPaper(admin, paper)
            if (res.isSuccess) {
                if (attachLatestPdf) _latestPdfValidation.value = null
                _statusMessage.value = "Previous Year Question Paper published!"
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminUpdateSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.updatePlatformSettings(allowStudentUploads, defaultLanguage, admin)
            _statusMessage.value = "Platform settings updated."
        }
    }

    fun adminSetAllowPdfDownloads(allowed: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.setAllowPdfDownloads(allowed, admin)
            _statusMessage.value = if (allowed) "PDF downloads enabled for students." else "PDF downloads disabled by Admin."
        }
    }

    fun adminPickLogoPreview(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = ImageBrandingUtils.importAndValidateImage(context, uri, "logo")
            _isBusy.value = false
            if (res.isSuccess) {
                _previewLogoImage.value = res.getOrNull()
                _statusMessage.value = "Logo loaded into preview. Tap Publish to apply."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message ?: "Invalid logo image."
            }
        }
    }

    fun adminClearLogoPreview() {
        _previewLogoImage.value = null
    }

    fun adminPublishPreviewedLogo() {
        val admin = currentUser.value ?: return
        val preview = _previewLogoImage.value ?: return
        viewModelScope.launch {
            val res = repository.publishCustomLogo(admin, preview.localPath)
            if (res.isSuccess) {
                _previewLogoImage.value = null
                _statusMessage.value = "New college logo published!"
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminRestorePreviousLogo() {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.restorePreviousLogo(admin)
            _statusMessage.value = if (res.isSuccess) "Previous logo restored." else res.exceptionOrNull()?.message
        }
    }

    fun adminResetDefaultCrest() {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.resetToDefaultCrest(admin)
            _statusMessage.value = if (res.isSuccess) "Official ENVS / AEC® logo restored." else res.exceptionOrNull()?.message
        }
    }

    fun adminPickBannerPreview(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = ImageBrandingUtils.importAndValidateImage(context, uri, "banner")
            _isBusy.value = false
            if (res.isSuccess) {
                _previewBannerImage.value = res.getOrNull()
                _statusMessage.value = "Banner loaded into preview. Tap Publish Banner to apply."
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message ?: "Invalid banner image."
            }
        }
    }

    fun adminPublishPreviewedBanner() {
        val admin = currentUser.value ?: return
        val preview = _previewBannerImage.value ?: return
        viewModelScope.launch {
            val res = repository.publishCollegeBanner(admin, preview.localPath)
            if (res.isSuccess) {
                _previewBannerImage.value = null
                _statusMessage.value = "College banner updated!"
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminResetDefaultBanner() {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            _previewBannerImage.value = null
            val res = repository.publishCollegeBanner(admin, null)
            _statusMessage.value = if (res.isSuccess) "Default college banner restored." else res.exceptionOrNull()?.message
        }
    }

    fun adminUpdateBrandingPlacements(updated: BrandingSettingsEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.updateBrandingPlacements(admin, updated)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun adminSaveCreatorProfile(updated: CreatorProfileEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.updateCreatorProfile(admin, updated)
            _statusMessage.value = if (res.isSuccess) "Creator profile saved." else res.exceptionOrNull()?.message
        }
    }

    fun adminPickCreatorAvatar(context: Context, uri: Uri) {
        val admin = currentUser.value ?: return
        val current = creatorProfile.value
        viewModelScope.launch {
            _isBusy.value = true
            val res = ImageBrandingUtils.importAndValidateImage(context, uri, "creator_avatar")
            _isBusy.value = false
            if (res.isSuccess) {
                val path = res.getOrNull()?.localPath
                val saveRes = repository.updateCreatorProfile(admin, current.copy(avatarPath = path))
                _statusMessage.value = if (saveRes.isSuccess) "Creator avatar updated." else saveRes.exceptionOrNull()?.message
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message ?: "Invalid creator image."
            }
        }
    }

    // Functional Privacy Controls
    fun updateNotificationPreferences(studyUpdates: Boolean, testReminders: Boolean, uploadApprovals: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationPreferences(studyUpdates, testReminders, uploadApprovals)
            _statusMessage.value = "Notification preferences saved."
        }
    }

    fun setPrivateUploadsByDefault(privateDefault: Boolean) {
        viewModelScope.launch {
            repository.setPrivateUploadsByDefault(privateDefault)
            _statusMessage.value = if (privateDefault) {
                "New uploads will default to Private."
            } else {
                "Uploads can request public review by default."
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.changePassword(user, currentPassword, newPassword)
            _statusMessage.value = if (res.isSuccess) "Password updated securely." else res.exceptionOrNull()?.message
            onDone(res.isSuccess)
        }
    }

    fun updateRecoveryQuestion(
        currentPassword: String,
        newQuestion: String,
        newAnswer: String,
        onDone: (Boolean) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.updateRecoveryQuestion(user, currentPassword, newQuestion, newAnswer)
            _statusMessage.value = if (res.isSuccess) "Security recovery question updated." else res.exceptionOrNull()?.message
            onDone(res.isSuccess)
        }
    }

    fun reportSuspiciousActivity(details: String, onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.reportSuspiciousActivity(user, details)
            _statusMessage.value = if (res.isSuccess) {
                "Security report logged for Super Admin review."
            } else {
                res.exceptionOrNull()?.message
            }
            onDone(res.isSuccess)
        }
    }

    fun clearStudyHistory(onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.clearStudyHistory(user.id)
            _statusMessage.value = if (res.isSuccess) "Saved study history cleared." else res.exceptionOrNull()?.message
            onDone(res.isSuccess)
        }
    }

    fun clearAllBookmarks(onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.clearAllBookmarks(user.id)
            _statusMessage.value = if (res.isSuccess) "All bookmarks cleared." else res.exceptionOrNull()?.message
            onDone(res.isSuccess)
        }
    }

    fun revertUploadToPrivate(uploadId: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.revertUploadToPrivate(user.id, uploadId)
            _statusMessage.value = if (res.isSuccess) "Upload set back to Private." else res.exceptionOrNull()?.message
        }
    }

    fun requestAccountDeletionReview(password: String, reason: String, onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.requestAccountDeletionReview(user, password, reason)
            _statusMessage.value = if (res.isSuccess) {
                "Account deletion request submitted."
            } else {
                res.exceptionOrNull()?.message
            }
            onDone(res.isSuccess)
        }
    }

    fun deleteAccountImmediately(password: String, onDone: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.deleteAccountImmediately(user, password)
            _statusMessage.value = if (res.isSuccess) {
                "Account and private study data deleted."
            } else {
                res.exceptionOrNull()?.message
            }
            onDone(res.isSuccess)
        }
    }

    fun requestAccountDeletionReviewWithOtp(
        challengeId: String,
        otp: String,
        reason: String,
        language: AppLanguage,
        onDone: (Boolean) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.requestAccountDeletionReviewWithOtp(user, challengeId, otp, reason, language)
            _statusMessage.value = if (res.isSuccess) {
                "Account deletion request submitted."
            } else {
                res.exceptionOrNull()?.message
            }
            onDone(res.isSuccess)
        }
    }

    fun deleteStudentAccountWithOtp(
        challengeId: String,
        otp: String,
        language: AppLanguage,
        onDone: (Boolean) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.deleteStudentAccountWithOtp(user, challengeId, otp, language)
            _statusMessage.value = if (res.isSuccess) {
                "Account and private study data deleted."
            } else {
                res.exceptionOrNull()?.message
            }
            onDone(res.isSuccess)
        }
    }

    // -------------------------------------------------------------------------
    // All-College & University Open Education Platform Actions
    // -------------------------------------------------------------------------

    fun registerOpenStudent(
        fullName: String,
        email: String?,
        phone: String?,
        password: String,
        stateId: String,
        universityId: String,
        collegeId: String,
        courseId: String,
        academicSessionId: String,
        semesterId: String,
        selectedSubjectIds: List<String>,
        subjectSummaryName: String,
        language: AppLanguage,
        customUniversityName: String = "",
        customCollegeName: String = "",
        customCity: String = "",
        stateName: String = "",
        parentUniversityName: String = "",
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.registerOpenStudent(
                fullName = fullName,
                email = email,
                phone = phone,
                password = password,
                stateId = stateId,
                universityId = universityId,
                collegeId = collegeId,
                courseId = courseId,
                academicSessionId = academicSessionId,
                semesterId = semesterId,
                selectedSubjectIds = selectedSubjectIds,
                subjectSummaryName = subjectSummaryName,
                language = language,
                customUniversityName = customUniversityName,
                customCollegeName = customCollegeName,
                customCity = customCity,
                stateName = stateName,
                parentUniversityName = parentUniversityName
            )
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = if (it.institutionStatus == "PENDING_VERIFICATION") {
                    "Account created! Your college/university suggestion is saved as Pending Verification."
                } else {
                    "Welcome to ENVS / AEC®!"
                }
            }
            onResult(res)
        }
    }

    fun submitInstitutionSuggestion(
        type: String,
        stateId: String,
        stateName: String,
        parentUniversityId: String,
        parentUniversityName: String,
        institutionName: String,
        shortCode: String,
        city: String,
        courseIdsCsv: String,
        onResult: (Result<InstitutionSuggestionEntity>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.submitInstitutionSuggestion(
                user = currentUser.value,
                type = type,
                stateId = stateId,
                stateName = stateName,
                parentUniversityId = parentUniversityId,
                parentUniversityName = parentUniversityName,
                institutionName = institutionName,
                shortCode = shortCode,
                city = city,
                courseIdsCsv = courseIdsCsv
            )
            _statusMessage.value = if (res.isSuccess) {
                "Submitted for Admin review (Pending Verification)."
            } else {
                res.exceptionOrNull()?.message
            }
            onResult(res)
        }
    }

    fun reviewInstitutionSuggestion(
        suggestionId: String,
        approve: Boolean,
        correctedName: String,
        adminNote: String
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.reviewInstitutionSuggestion(admin, suggestionId, approve, correctedName, adminNote)
            _statusMessage.value = when {
                res.isFailure -> res.exceptionOrNull()?.message
                approve -> "Institution verified and added to official catalog."
                else -> "Institution suggestion declined."
            }
        }
    }

    fun updateStudentAcademicDetails(
        stateId: String,
        universityId: String,
        collegeId: String,
        courseId: String,
        academicSessionId: String,
        semesterId: String,
        selectedSubjectIds: List<String>,
        subjectSummaryName: String,
        preferredLanguage: AppLanguage,
        onResult: (Result<UserEntity>) -> Unit = {}
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.updateStudentAcademicDetails(
                user = user,
                stateId = stateId,
                universityId = universityId,
                collegeId = collegeId,
                courseId = courseId,
                academicSessionId = academicSessionId,
                semesterId = semesterId,
                selectedSubjectIds = selectedSubjectIds,
                subjectSummaryName = subjectSummaryName,
                preferredLanguage = preferredLanguage
            )
            _statusMessage.value = if (res.isSuccess) "Academic details updated." else res.exceptionOrNull()?.message
            onResult(res)
        }
    }

    fun addState(code: String, name: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addState(admin, code, name)
            _statusMessage.value = if (res.isSuccess) "State added." else res.exceptionOrNull()?.message
        }
    }

    fun deleteState(stateId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.deleteState(admin, stateId)
            _statusMessage.value = if (res.isSuccess) "State removed." else res.exceptionOrNull()?.message
        }
    }

    fun addUniversityWithState(
        stateId: String,
        courseId: String,
        name: String,
        shortCode: String,
        city: String,
        supportedCourseIdsCsv: String
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addUniversityWithState(admin, stateId, courseId, name, shortCode, city, supportedCourseIdsCsv)
            _statusMessage.value = if (res.isSuccess) "University added." else res.exceptionOrNull()?.message
        }
    }

    fun addCollege(
        stateId: String,
        universityId: String,
        name: String,
        shortCode: String,
        city: String,
        supportedCourseIdsCsv: String
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addCollege(admin, stateId, universityId, name, shortCode, city, supportedCourseIdsCsv)
            _statusMessage.value = if (res.isSuccess) "College added." else res.exceptionOrNull()?.message
        }
    }

    fun deleteCollege(collegeId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.deleteCollege(admin, collegeId)
            _statusMessage.value = if (res.isSuccess) "College removed." else res.exceptionOrNull()?.message
        }
    }

    fun addAcademicSession(label: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addAcademicSession(admin, label)
            _statusMessage.value = if (res.isSuccess) "Academic session added." else res.exceptionOrNull()?.message
        }
    }

    fun deleteAcademicSession(sessionId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.deleteAcademicSession(admin, sessionId)
            _statusMessage.value = if (res.isSuccess) "Academic session removed." else res.exceptionOrNull()?.message
        }
    }

    fun addCourseWithLevel(code: String, name: String, description: String, level: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.addCourseWithLevel(admin, code, name, description, level)
            _statusMessage.value = if (res.isSuccess) "Course $code ($level) added." else res.exceptionOrNull()?.message
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = ScholarDatabase.getInstance(context)
                val prefs = PreferencesManager(context)
                val repo = ScholarRepository(db.scholarDao(), prefs)
                val aiRepo = PlaceholderAiStudyRepository()
                return ScholarViewModel(repo, aiRepo) as T
            }
        }
    }
}
