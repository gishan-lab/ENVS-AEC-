package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.ActivityActionType
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.domain.CertificateEngine
import com.example.domain.CertificateVerificationResult
import com.example.network.AppsScriptRegistrationEmailSender
import com.example.network.RegistrationEmailConstants
import com.example.network.RegistrationEmailPayload
import com.example.network.RegistrationEmailSender
import com.example.network.WelcomeMessageTemplates
import com.example.security.SecurityUtils
import com.example.util.authStringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class OtpDispatch(
    val challengeId: String,
    val normalizedPhone: String,
    val maskedPhone: String,
    val expiresAt: Long,
    val expiresInSeconds: Int,
    val localVerificationCode: String
)

data class StudentProfileUpdateOutcome(
    val updatedUser: UserEntity,
    val submittedApprovalRequest: ProfileChangeRequestEntity? = null,
    val appliedFields: List<String> = emptyList(),
    val pendingProtectedFields: List<String> = emptyList()
)

object OtpPurpose {
    const val REGISTER = "REGISTER"
    const val LOGIN = "LOGIN"
    const val PROFILE_UPDATE = "PROFILE_UPDATE"
    const val ACCOUNT_ACTION = "ACCOUNT_ACTION"
}

private const val OTP_TTL_MS = 5L * 60_000L
private const val SESSION_TTL_MS = 30L * 24 * 60 * 60_000L

class ScholarRepository(
    private val dao: ScholarDao,
    private val prefs: AppPreferencesStore,
    private val registrationEmailSender: RegistrationEmailSender = AppsScriptRegistrationEmailSender()
) {
    val preferencesFlow: Flow<AppPreferences> = prefs.preferencesFlow

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUserById(userId)

    fun observeValidatedUser(userId: String, sessionToken: String?): Flow<UserEntity?> =
        dao.observeUserById(userId).map { user ->
            if (user == null) return@map null
            if (!user.isActive || user.accountStatus != "ACTIVE") return@map null
            if (user.activeSessionHash == "REVOKED") return@map null
            if (user.activeSessionHash.isNotBlank()) {
                val validToken = SecurityUtils.verifySessionToken(sessionToken, user.activeSessionHash)
                val notExpired = user.sessionExpiresAt == 0L || user.sessionExpiresAt > System.currentTimeMillis()
                if (!validToken || !notExpired) return@map null
            } else if (!sessionToken.isNullOrBlank() || user.sessionExpiresAt != 0L) {
                return@map null
            }
            user
        }

    fun observeAdminCount(): Flow<Int> = dao.observeAdminCount()
    fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()

    fun observeCourses(): Flow<List<CourseEntity>> = dao.observeCourses()
    fun observeUniversities(): Flow<List<UniversityEntity>> = dao.observeUniversities()
    fun observeSemesters(): Flow<List<SemesterEntity>> = dao.observeSemesters()
    fun observeSubjects(): Flow<List<SubjectEntity>> = dao.observeSubjects()
    fun observeApprovedChapters(): Flow<List<ChapterEntity>> = dao.observeApprovedChapters()
    fun observeAllChapters(): Flow<List<ChapterEntity>> = dao.observeAllChapters()
    fun observeApprovedMaterials(): Flow<List<StudyMaterialEntity>> = dao.observeApprovedMaterials()
    fun observeAllMaterials(): Flow<List<StudyMaterialEntity>> = dao.observeAllMaterials()
    fun observePendingMaterials(): Flow<List<StudyMaterialEntity>> = dao.observePendingMaterials()
    fun observeApprovedQuestions(): Flow<List<QuestionEntity>> = dao.observeApprovedQuestions()
    fun observeAllQuestions(): Flow<List<QuestionEntity>> = dao.observeAllQuestions()
    fun observePendingQuestions(): Flow<List<QuestionEntity>> = dao.observePendingQuestions()

    fun observeStudentUploads(userId: String): Flow<List<StudentUploadEntity>> =
        dao.observeStudentUploadsForUser(userId)

    fun observeApprovedPublicUploads(): Flow<List<StudentUploadEntity>> =
        dao.observeApprovedPublicStudentUploads()

    fun observePublicRequestedUploads(): Flow<List<StudentUploadEntity>> =
        dao.observePublicRequestedUploads()

    fun observeBookmarks(userId: String): Flow<List<BookmarkEntity>> =
        dao.observeBookmarksForUser(userId)

    fun observeCompletions(userId: String): Flow<List<ChapterCompletionEntity>> =
        dao.observeCompletionsForUser(userId)

    fun observeReadingProgress(userId: String): Flow<List<ReadingProgressEntity>> =
        dao.observeReadingProgressForUser(userId)

    fun observeHistory(userId: String): Flow<List<HistoryEventEntity>> =
        dao.observeHistoryForUser(userId)

    fun observePublishedMockTests(): Flow<List<MockTestEntity>> =
        dao.observePublishedMockTests()

    fun observeAllMockTests(): Flow<List<MockTestEntity>> =
        dao.observeAllMockTests()

    fun observeAttemptsForUser(userId: String): Flow<List<MockTestAttemptEntity>> =
        dao.observeAttemptsForUser(userId)

    fun observeAllAttempts(): Flow<List<MockTestAttemptEntity>> =
        dao.observeAllAttempts()

    fun observeNotifications(userId: String): Flow<List<NotificationEntity>> =
        dao.observeNotificationsForUser(userId)

    fun observeSystemLogs(): Flow<List<SystemLogEntity>> =
        dao.observeSystemLogs()

    fun observeBranding(): Flow<BrandingSettingsEntity?> =
        dao.observeBrandingSettings()

    fun observeCreatorProfile(): Flow<CreatorProfileEntity?> =
        dao.observeCreatorProfile()

    fun observePreviousYearPapers(): Flow<List<PreviousYearPaperEntity>> =
        dao.observePreviousYearPapers()

    fun observeCollegeNotices(): Flow<List<CollegeNoticeEntity>> =
        dao.observeCollegeNotices()

    fun observeAchievements(userId: String): Flow<List<StudentAchievementEntity>> =
        dao.observeAchievementsForUser(userId)

    fun observeCertificates(userId: String): Flow<List<StudentCertificateEntity>> =
        dao.observeCertificatesForUser(userId)

    fun observeAllCertificates(): Flow<List<StudentCertificateEntity>> =
        dao.observeAllCertificates()

    fun observeExamSessionsForUser(userId: String): Flow<List<ExamSessionEntity>> =
        dao.observeExamSessionsForUser(userId)

    fun observeAllExamSessions(): Flow<List<ExamSessionEntity>> =
        dao.observeAllExamSessions()

    fun observeCertificateSettings(): Flow<CertificateSettingsEntity?> =
        dao.observeCertificateSettings()

    fun observeProfileChangeRequestsForUser(userId: String): Flow<List<ProfileChangeRequestEntity>> =
        dao.observeProfileChangeRequestsForUser(userId)

    fun observeAllProfileChangeRequests(): Flow<List<ProfileChangeRequestEntity>> =
        dao.observeAllProfileChangeRequests()

    fun observeProfileChangeLogsForUser(userId: String): Flow<List<ProfileChangeLogEntity>> =
        dao.observeProfileChangeLogsForUser(userId)

    fun observeAllProfileChangeLogs(): Flow<List<ProfileChangeLogEntity>> =
        dao.observeAllProfileChangeLogs()

    fun observeUnassignedPdfs(): Flow<List<UnassignedPdfEntity>> =
        dao.observeUnassignedPdfs()

    fun observeRegistrationNotifications(): Flow<List<RegistrationNotificationEntity>> =
        dao.observeRegistrationNotifications()

    suspend fun setLanguage(language: AppLanguage) {
        prefs.setLanguage(language)
    }

    suspend fun setDarkMode(enabled: Boolean) {
        prefs.setDarkMode(enabled)
    }

    suspend fun updatePlatformSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage, admin: UserEntity) {
        if (admin.role != UserRole.SUPER_ADMIN.name) return
        prefs.updatePlatformSettings(allowStudentUploads, defaultLanguage)
        logAction(admin.id, admin.fullName, "SETTINGS", "Updated default language to ${defaultLanguage.englishLabel}; student uploads=${allowStudentUploads}", false)
    }

    suspend fun setAllowPdfDownloads(allowed: Boolean, admin: UserEntity) {
        if (admin.role != UserRole.SUPER_ADMIN.name) return
        prefs.setAllowPdfDownloads(allowed)
        logAction(admin.id, admin.fullName, "SETTINGS", "Updated PDF download policy: allowPdfDownloads=$allowed", false)
    }

    private suspend fun generateUniqueStudentId(): String {
        repeat(15) {
            val candidate = SecurityUtils.generateStudentIdCandidate()
            if (dao.countByStudentId(candidate) == 0) return candidate
        }
        return "BSC-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase()}"
    }

    private suspend fun issueOtpChallenge(normalizedPhone: String, purpose: String): OtpDispatch {
        val now = System.currentTimeMillis()
        dao.invalidateOtpChallengesForPhone(normalizedPhone, purpose, now)
        val otp = SecurityUtils.generateSixDigitOtp()
        val salt = SecurityUtils.generateSalt()
        val challenge = OtpChallengeEntity(
            id = "otp_${UUID.randomUUID().toString().take(12)}",
            phone = normalizedPhone,
            purpose = purpose,
            otpHash = SecurityUtils.hashSecret(otp, salt),
            otpSalt = salt,
            attemptsRemaining = 5,
            createdAt = now,
            expiresAt = now + OTP_TTL_MS,
            consumedAt = null
        )
        dao.insertOtpChallenge(challenge)
        return OtpDispatch(
            challengeId = challenge.id,
            normalizedPhone = normalizedPhone,
            maskedPhone = SecurityUtils.maskPhone(normalizedPhone),
            expiresAt = challenge.expiresAt,
            expiresInSeconds = (OTP_TTL_MS / 1000L).toInt(),
            localVerificationCode = otp
        )
    }

    private suspend fun verifyOtpChallenge(
        challengeId: String,
        normalizedPhone: String,
        purpose: String,
        enteredOtp: String,
        language: AppLanguage,
        now: Long = System.currentTimeMillis()
    ): Result<Unit> {
        val strings = authStringsFor(language)
        val cleanOtp = enteredOtp.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            return Result.failure(IllegalArgumentException(strings.errOtpRequired))
        }
        val challenge = dao.getOtpChallengeById(challengeId)
            ?: return Result.failure(IllegalArgumentException(strings.errOtpFailed))
        if (challenge.phone != normalizedPhone || challenge.purpose != purpose || challenge.consumedAt != null) {
            return Result.failure(IllegalArgumentException(strings.errOtpFailed))
        }
        if (now > challenge.expiresAt) {
            dao.updateOtpChallenge(challenge.copy(consumedAt = now))
            return Result.failure(IllegalArgumentException(strings.errOtpExpired))
        }
        if (challenge.attemptsRemaining <= 0) {
            return Result.failure(IllegalArgumentException(strings.errOtpLocked))
        }
        val matched = SecurityUtils.verifySecret(cleanOtp, challenge.otpSalt, challenge.otpHash)
        if (!matched) {
            val left = (challenge.attemptsRemaining - 1).coerceAtLeast(0)
            dao.updateOtpChallenge(challenge.copy(attemptsRemaining = left))
            val msg = if (left == 0) strings.errOtpLocked else strings.errOtpFailed
            return Result.failure(IllegalArgumentException(msg))
        }
        dao.updateOtpChallenge(challenge.copy(consumedAt = now))
        return Result.success(Unit)
    }

    suspend fun requestStudentRegistrationOtp(
        fullName: String,
        mobileNumber: String,
        rawDob: String,
        language: AppLanguage
    ): Result<OtpDispatch> {
        val strings = authStringsFor(language)
        return try {
            val cleanName = fullName.trim().replace(Regex("\\s+"), " ")
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException(strings.errEnterFullName))
            }
            if (mobileNumber.isBlank()) {
                return Result.failure(IllegalArgumentException(strings.errEnterMobile))
            }
            val normalizedPhone = SecurityUtils.normalizePhone(mobileNumber)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            if (SecurityUtils.parseAndValidateDob(rawDob) == null) {
                return Result.failure(IllegalArgumentException(strings.errCheckDob))
            }

            val existing = dao.findUserByPhone(normalizedPhone)
            if (existing != null) {
                return Result.failure(IllegalArgumentException(strings.errMobileAlreadyRegistered))
            }
            Result.success(issueOtpChallenge(normalizedPhone, OtpPurpose.REGISTER))
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun verifyRegistrationOtpAndCreateStudent(
        challengeId: String,
        otp: String,
        fullName: String,
        mobileNumber: String,
        rawDob: String,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage
    ): Result<UserEntity> {
        val strings = authStringsFor(language)
        return try {
            val cleanName = fullName.trim().replace(Regex("\\s+"), " ")
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException(strings.errEnterFullName))
            }
            val normalizedPhone = SecurityUtils.normalizePhone(mobileNumber)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            val validDob = SecurityUtils.parseAndValidateDob(rawDob)
                ?: return Result.failure(IllegalArgumentException(strings.errCheckDob))

            val duplicate = dao.findUserByPhone(normalizedPhone)
            if (duplicate != null) {
                return Result.failure(IllegalArgumentException(strings.errMobileAlreadyRegistered))
            }

            val otpResult = verifyOtpChallenge(
                challengeId = challengeId,
                normalizedPhone = normalizedPhone,
                purpose = OtpPurpose.REGISTER,
                enteredOtp = otp,
                language = language
            )
            if (otpResult.isFailure) {
                return Result.failure(otpResult.exceptionOrNull() ?: IllegalArgumentException(strings.errOtpFailed))
            }

            val now = System.currentTimeMillis()
            val studentId = generateUniqueStudentId()
            val sessionToken = SecurityUtils.generateSessionToken()
            val sessionHash = SecurityUtils.hashSessionToken(sessionToken)

            val user = UserEntity(
                id = "usr_${UUID.randomUUID().toString().take(10)}",
                fullName = cleanName,
                email = null,
                phone = normalizedPhone,
                passwordHash = "",
                passwordSalt = "",
                recoveryQuestion = "",
                recoveryAnswerHash = "",
                role = UserRole.STUDENT.name,
                courseId = courseId.ifBlank { "course_ba" },
                universityId = universityId.ifBlank { "univ_cu_ba" },
                semesterId = semesterId.ifBlank { "sem_cu_ba_1" },
                preferredLanguage = language.code,
                isActive = true,
                createdAt = now,
                studentId = studentId,
                dateOfBirth = validDob,
                isPhoneVerified = true,
                dobPrivate = true,
                registrationDate = now,
                lastLoginDate = now,
                accountStatus = "ACTIVE",
                activeSessionHash = sessionHash,
                sessionExpiresAt = now + SESSION_TTL_MS
            )
            dao.insertUser(user)
            prefs.setAuthSession(user.id, sessionToken)
            prefs.setLanguage(language)

            // 1. Save permanent Bengali Welcome Notification in student's in-app notification history
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_welcome_${user.id}",
                    userId = user.id,
                    title = WelcomeMessageTemplates.WELCOME_NOTIFICATION_TITLE,
                    body = WelcomeMessageTemplates.buildBengaliWelcomeMessage(user.fullName),
                    type = "WELCOME",
                    isRead = false,
                    createdAt = now
                )
            )

            // 2. Record initial PENDING admin registration notification & trigger Apps Script
            val courses = runCatching { dao.observeCourses().firstOrNull().orEmpty() }.getOrDefault(emptyList())
            val semesters = runCatching { dao.observeSemesters().firstOrNull().orEmpty() }.getOrDefault(emptyList())
            val resolvedCourseName = courses.find { it.id == user.courseId }?.let {
                if (it.code.isNotBlank() && it.name.isNotBlank()) "${it.code} — ${it.name}" else it.name.ifBlank { it.code }
            }.orEmpty()
            val resolvedSemesterTitle = semesters.find { it.id == user.semesterId }?.title.orEmpty()

            val regLog = RegistrationNotificationEntity(
                id = "reglog_${UUID.randomUUID().toString().take(12)}",
                userId = user.id,
                studentName = user.fullName,
                studentId = user.studentId,
                mobileNumber = normalizedPhone,
                courseName = resolvedCourseName,
                semesterTitle = resolvedSemesterTitle,
                recipientEmail = RegistrationEmailConstants.ADMIN_RECIPIENT_EMAIL,
                emailStatus = RegistrationEmailConstants.STATUS_PENDING,
                statusMessage = "Pending delivery to ${RegistrationEmailConstants.ADMIN_RECIPIENT_EMAIL}",
                attemptCount = 0,
                registeredAt = now
            )
            dao.insertRegistrationNotification(regLog)
            logAction(user.id, user.fullName, "AUTH", "Registered verified student account ($studentId).", false)

            // Trigger Google Apps Script email webhook automatically without blocking student onboarding on errors
            dispatchRegistrationEmailInternal(regLog)

            Result.success(user)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    private suspend fun dispatchRegistrationEmailInternal(log: RegistrationNotificationEntity): RegistrationNotificationEntity {
        val current = dao.getRegistrationNotificationById(log.id) ?: log
        if (current.emailStatus == RegistrationEmailConstants.STATUS_SENT) {
            return current
        }

        val attemptTime = System.currentTimeMillis()
        val formattedTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(current.registeredAt))
        val payload = RegistrationEmailPayload(
            registrationId = current.id,
            studentName = current.studentName,
            studentId = current.studentId,
            mobileNumber = current.mobileNumber,
            registrationDateTime = formattedTime,
            courseName = current.courseName,
            semesterTitle = current.semesterTitle,
            recipientEmail = current.recipientEmail
        )

        val outcome = registrationEmailSender.sendRegistrationAlert(payload)
        val updated = current.copy(
            emailStatus = if (outcome.isSent) RegistrationEmailConstants.STATUS_SENT else RegistrationEmailConstants.STATUS_FAILED,
            statusMessage = outcome.message,
            attemptCount = current.attemptCount + 1,
            lastAttemptAt = attemptTime,
            sentAt = if (outcome.isSent) (outcome.sentAtMillis ?: attemptTime) else current.sentAt
        )
        dao.updateRegistrationNotification(updated)
        logAction(
            current.userId,
            current.studentName,
            "REG_EMAIL",
            "Admin registration email (${current.studentId}): ${updated.emailStatus} — ${updated.statusMessage}",
            !outcome.isSent
        )
        return updated
    }

    suspend fun retryRegistrationNotification(
        admin: UserEntity,
        notificationLogId: String
    ): Result<RegistrationNotificationEntity> {
        if (admin.role != UserRole.SUPER_ADMIN.name) {
            return Result.failure(SecurityException("Super Admin required to retry registration notifications."))
        }
        return try {
            val existing = dao.getRegistrationNotificationById(notificationLogId)
                ?: return Result.failure(IllegalArgumentException("Registration notification record not found."))
            if (existing.emailStatus == RegistrationEmailConstants.STATUS_SENT) {
                return Result.success(existing)
            }
            val pendingUpdate = existing.copy(
                emailStatus = RegistrationEmailConstants.STATUS_PENDING,
                statusMessage = "Retrying delivery to ${existing.recipientEmail}..."
            )
            dao.updateRegistrationNotification(pendingUpdate)
            val result = dispatchRegistrationEmailInternal(pendingUpdate)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun requestStudentLoginOtp(
        mobileNumber: String,
        language: AppLanguage
    ): Result<OtpDispatch> {
        val strings = authStringsFor(language)
        return try {
            if (mobileNumber.isBlank()) {
                return Result.failure(IllegalArgumentException(strings.errEnterMobile))
            }
            val normalizedPhone = SecurityUtils.normalizePhone(mobileNumber)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            val existing = dao.findUserByPhone(normalizedPhone)
                ?: return Result.failure(IllegalArgumentException(strings.errAccountNotFound))
            if (!existing.isActive || existing.accountStatus != "ACTIVE") {
                return Result.failure(IllegalStateException(strings.errAccountInactive))
            }
            if (existing.role != UserRole.STUDENT.name) {
                return Result.failure(SecurityException(strings.errPortalRestricted))
            }
            Result.success(issueOtpChallenge(normalizedPhone, OtpPurpose.LOGIN))
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun verifyStudentLoginOtp(
        challengeId: String,
        otp: String,
        mobileNumber: String,
        language: AppLanguage
    ): Result<UserEntity> {
        val strings = authStringsFor(language)
        return try {
            val normalizedPhone = SecurityUtils.normalizePhone(mobileNumber)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            val existing = dao.findUserByPhone(normalizedPhone)
                ?: return Result.failure(IllegalArgumentException(strings.errAccountNotFound))
            if (!existing.isActive || existing.accountStatus != "ACTIVE") {
                return Result.failure(IllegalStateException(strings.errAccountInactive))
            }
            if (existing.role != UserRole.STUDENT.name) {
                return Result.failure(SecurityException(strings.errPortalRestricted))
            }

            val otpResult = verifyOtpChallenge(
                challengeId = challengeId,
                normalizedPhone = normalizedPhone,
                purpose = OtpPurpose.LOGIN,
                enteredOtp = otp,
                language = language
            )
            if (otpResult.isFailure) {
                logAction(existing.id, existing.fullName, "AUTH_FAIL", "OTP verification failed during student login.", true)
                return Result.failure(otpResult.exceptionOrNull() ?: IllegalArgumentException(strings.errOtpFailed))
            }

            val now = System.currentTimeMillis()
            val sessionToken = SecurityUtils.generateSessionToken()
            val sessionHash = SecurityUtils.hashSessionToken(sessionToken)
            val resolvedStudentId = existing.studentId.ifBlank { generateUniqueStudentId() }
            val resolvedRegDate = if (existing.registrationDate > 0L) existing.registrationDate else existing.createdAt

            // Preserve original name, phone, DOB, studentId, and registrationDate; update session & lastLoginDate only
            val updated = existing.copy(
                studentId = resolvedStudentId,
                registrationDate = resolvedRegDate,
                lastLoginDate = now,
                isPhoneVerified = true,
                preferredLanguage = language.code,
                activeSessionHash = sessionHash,
                sessionExpiresAt = now + SESSION_TTL_MS
            )
            dao.updateUser(updated)
            prefs.setAuthSession(updated.id, sessionToken)
            prefs.setLanguage(language)
            logAction(updated.id, updated.fullName, "AUTH", "Student signed in via OTP (${updated.studentId}).", false)
            Result.success(updated)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun requestProfileUpdateOtp(
        user: UserEntity,
        newFullName: String,
        newPhone: String,
        newDob: String,
        language: AppLanguage
    ): Result<OtpDispatch> {
        val strings = authStringsFor(language)
        return try {
            val cleanName = newFullName.trim().replace(Regex("\\s+"), " ")
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException(strings.errEnterFullName))
            }
            val normalizedPhone = SecurityUtils.normalizePhone(newPhone)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            if (SecurityUtils.parseAndValidateDob(newDob) == null) {
                return Result.failure(IllegalArgumentException(strings.errCheckDob))
            }
            val owner = dao.findUserByPhone(normalizedPhone)
            if (owner != null && owner.id != user.id) {
                return Result.failure(IllegalArgumentException(strings.errMobileAlreadyRegistered))
            }
            Result.success(issueOtpChallenge(normalizedPhone, OtpPurpose.PROFILE_UPDATE))
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun verifyAndApplyProfileUpdate(
        user: UserEntity,
        challengeId: String,
        otp: String,
        newFullName: String,
        newPhone: String,
        newDob: String,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage
    ): Result<UserEntity> {
        val strings = authStringsFor(language)
        return try {
            val cleanName = newFullName.trim().replace(Regex("\\s+"), " ")
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException(strings.errEnterFullName))
            }
            val normalizedPhone = SecurityUtils.normalizePhone(newPhone)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            val validDob = SecurityUtils.parseAndValidateDob(newDob)
                ?: return Result.failure(IllegalArgumentException(strings.errCheckDob))

            val owner = dao.findUserByPhone(normalizedPhone)
            if (owner != null && owner.id != user.id) {
                return Result.failure(IllegalArgumentException(strings.errMobileAlreadyRegistered))
            }

            val otpResult = verifyOtpChallenge(
                challengeId = challengeId,
                normalizedPhone = normalizedPhone,
                purpose = OtpPurpose.PROFILE_UPDATE,
                enteredOtp = otp,
                language = language
            )
            if (otpResult.isFailure) {
                return Result.failure(otpResult.exceptionOrNull() ?: IllegalArgumentException(strings.errOtpFailed))
            }

            val updated = user.copy(
                fullName = cleanName,
                phone = normalizedPhone,
                dateOfBirth = validDob,
                isPhoneVerified = true,
                courseId = courseId,
                universityId = universityId,
                semesterId = semesterId,
                preferredLanguage = language.code
            )
            dao.updateUser(updated)
            prefs.setLanguage(language)
            if (cleanName != user.fullName) {
                recordProfileFieldChange(user.id, user.id, "Full Name", user.fullName, cleanName, "OTP_VERIFIED")
            }
            if (normalizedPhone != SecurityUtils.normalizePhone(user.phone.orEmpty())) {
                recordProfileFieldChange(
                    user.id,
                    user.id,
                    "Mobile Number",
                    SecurityUtils.maskPhone(user.phone.orEmpty()),
                    SecurityUtils.maskPhone(normalizedPhone),
                    "OTP_VERIFIED"
                )
            }
            if (validDob != user.dateOfBirth) {
                recordProfileFieldChange(user.id, user.id, "Date of Birth", "Hidden", "Updated", "OTP_VERIFIED")
            }
            logAction(user.id, cleanName, "SECURITY", "Student completed OTP-verified profile update.", false)
            Result.success(updated)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    private suspend fun recordProfileFieldChange(
        userId: String,
        actorId: String,
        field: String,
        oldValue: String,
        newValue: String,
        verificationType: String
    ) {
        dao.insertProfileChangeLog(
            ProfileChangeLogEntity(
                id = "pcl_${UUID.randomUUID().toString().take(10)}",
                userId = userId,
                actorId = actorId,
                changedField = field,
                oldValue = oldValue,
                newValue = newValue,
                verificationType = verificationType
            )
        )
    }

    suspend fun requestMobileChangeOtp(
        actorUser: UserEntity,
        targetUserId: String,
        newPhone: String,
        language: AppLanguage
    ): Result<OtpDispatch> {
        val strings = authStringsFor(language)
        if (actorUser.id != targetUserId || actorUser.role != UserRole.STUDENT.name) {
            return Result.failure(SecurityException("Access denied: you may only update your own profile."))
        }
        return try {
            val normalizedPhone = SecurityUtils.normalizePhone(newPhone)
            if (!SecurityUtils.isValidPhone(normalizedPhone)) {
                return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
            }
            val owner = dao.findUserByPhone(normalizedPhone)
            if (owner != null && owner.id != targetUserId) {
                return Result.failure(IllegalArgumentException(strings.errMobileAlreadyRegistered))
            }
            Result.success(issueOtpChallenge(normalizedPhone, OtpPurpose.PROFILE_UPDATE))
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun applySelfStudentProfileChanges(
        actorUser: UserEntity,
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
        language: AppLanguage
    ): Result<StudentProfileUpdateOutcome> {
        val strings = authStringsFor(language)
        if (actorUser.id != targetUserId || actorUser.role != UserRole.STUDENT.name) {
            return Result.failure(SecurityException("Access denied: students may only edit their own profile."))
        }
        return try {
            val existing = dao.getUserById(targetUserId) ?: actorUser
            val cleanName = newFullName.trim().replace(Regex("\\s+"), " ")
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException(strings.errEnterFullName))
            }
            val validDob = if (newDob.trim().isBlank()) {
                ""
            } else {
                SecurityUtils.parseAndValidateDob(newDob)
                    ?: return Result.failure(IllegalArgumentException(strings.errCheckDob))
            }

            val cleanSubjectName = newSubjectName.trim().replace(Regex("\\s+"), " ")
            val cleanSubjectCode = newSubjectCode.trim().uppercase()
            val cleanStudentId = newStudentId.trim().uppercase()
            if (cleanStudentId.isNotBlank() && cleanStudentId.length < 3) {
                return Result.failure(IllegalArgumentException("Student ID must be at least 3 characters."))
            }

            val currentPhoneNorm = SecurityUtils.normalizePhone(existing.phone.orEmpty())
            val requestedPhoneNorm = SecurityUtils.normalizePhone(newPhone)
            val phoneChanged = requestedPhoneNorm != currentPhoneNorm
            if (phoneChanged) {
                if (!SecurityUtils.isValidPhone(requestedPhoneNorm)) {
                    return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
                }
                val owner = dao.findUserByPhone(requestedPhoneNorm)
                if (owner != null && owner.id != existing.id) {
                    return Result.failure(IllegalArgumentException(strings.errMobileAlreadyRegistered))
                }
                val challengeId = mobileOtpChallengeId.orEmpty()
                val otp = mobileOtpCode.orEmpty()
                if (challengeId.isBlank() || otp.isBlank()) {
                    return Result.failure(IllegalArgumentException("OTP verification is required to change your mobile number."))
                }
                val otpCheck = verifyOtpChallenge(
                    challengeId = challengeId,
                    normalizedPhone = requestedPhoneNorm,
                    purpose = OtpPurpose.PROFILE_UPDATE,
                    enteredOtp = otp,
                    language = language
                )
                if (otpCheck.isFailure) {
                    return Result.failure(otpCheck.exceptionOrNull() ?: IllegalArgumentException(strings.errOtpFailed))
                }
            }

            val studentIdChanged = cleanStudentId != existing.studentId.trim().uppercase()
            val subjectCodeChanged = cleanSubjectCode != existing.subjectCode.trim().uppercase()
            val courseChanged = newCourseId.isNotBlank() && newCourseId != existing.courseId
            val universityChanged = newUniversityId.isNotBlank() && newUniversityId != existing.universityId
            val semesterChanged = newSemesterId.isNotBlank() && newSemesterId != existing.semesterId

            if (studentIdChanged && cleanStudentId.isNotBlank() && dao.countByStudentId(cleanStudentId) > 0) {
                return Result.failure(IllegalArgumentException("That Student ID is already assigned to another student."))
            }

            val appliedFields = mutableListOf<String>()
            var updated = existing.copy(preferredLanguage = language.code)

            if (cleanName != existing.fullName) {
                updated = updated.copy(fullName = cleanName)
                recordProfileFieldChange(existing.id, actorUser.id, "Full Name", existing.fullName, cleanName, "IMMEDIATE")
                appliedFields += "Full Name"
            }
            if (studentIdChanged) {
                updated = updated.copy(studentId = cleanStudentId)
                recordProfileFieldChange(
                    existing.id,
                    actorUser.id,
                    "Student ID",
                    existing.studentId.ifBlank { "Unset" },
                    cleanStudentId.ifBlank { "Cleared" },
                    "IMMEDIATE"
                )
                appliedFields += "Student ID"
            }
            if (validDob != existing.dateOfBirth) {
                updated = updated.copy(dateOfBirth = validDob)
                recordProfileFieldChange(
                    existing.id,
                    actorUser.id,
                    "Date of Birth",
                    existing.dateOfBirth.ifBlank { "Unset" },
                    if (validDob.isBlank()) "Cleared" else "Updated",
                    "IMMEDIATE"
                )
                appliedFields += "Date of Birth"
            }
            if (cleanSubjectName != existing.subjectName) {
                updated = updated.copy(subjectName = cleanSubjectName)
                recordProfileFieldChange(
                    existing.id,
                    actorUser.id,
                    "Subject Name",
                    existing.subjectName.ifBlank { "Unset" },
                    cleanSubjectName.ifBlank { "Cleared" },
                    "IMMEDIATE"
                )
                appliedFields += "Subject Name"
            }
            if (subjectCodeChanged) {
                updated = updated.copy(subjectCode = cleanSubjectCode)
                recordProfileFieldChange(
                    existing.id,
                    actorUser.id,
                    "Subject Code",
                    existing.subjectCode.ifBlank { "Unset" },
                    cleanSubjectCode.ifBlank { "Cleared" },
                    "IMMEDIATE"
                )
                appliedFields += "Subject Code"
            }
            if (courseChanged) {
                updated = updated.copy(courseId = newCourseId)
                recordProfileFieldChange(existing.id, actorUser.id, "Course", existing.courseId.ifBlank { "Unset" }, newCourseId, "IMMEDIATE")
                appliedFields += "Course"
            }
            if (universityChanged) {
                updated = updated.copy(universityId = newUniversityId)
                recordProfileFieldChange(existing.id, actorUser.id, "University", existing.universityId.ifBlank { "Unset" }, newUniversityId, "IMMEDIATE")
                appliedFields += "University"
            }
            if (semesterChanged) {
                updated = updated.copy(semesterId = newSemesterId)
                recordProfileFieldChange(existing.id, actorUser.id, "Semester", existing.semesterId.ifBlank { "Unset" }, newSemesterId, "IMMEDIATE")
                appliedFields += "Semester"
            }
            if (phoneChanged) {
                updated = updated.copy(phone = requestedPhoneNorm, isPhoneVerified = true)
                recordProfileFieldChange(
                    existing.id,
                    actorUser.id,
                    "Mobile Number",
                    SecurityUtils.maskPhone(currentPhoneNorm),
                    SecurityUtils.maskPhone(requestedPhoneNorm),
                    "OTP_VERIFIED"
                )
                appliedFields += "Mobile Number"
            }

            if (appliedFields.isNotEmpty() || updated.preferredLanguage != existing.preferredLanguage) {
                dao.updateUser(updated)
                prefs.setLanguage(language)
            }

            if (appliedFields.isNotEmpty()) {
                logAction(
                    existing.id,
                    updated.fullName,
                    "PROFILE_UPDATE",
                    "Updated own profile fields: ${appliedFields.joinToString(", ")}.",
                    false
                )
            }

            Result.success(
                StudentProfileUpdateOutcome(
                    updatedUser = updated,
                    submittedApprovalRequest = null,
                    appliedFields = appliedFields,
                    pendingProtectedFields = emptyList()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminReviewProfileChangeRequest(
        admin: UserEntity,
        requestId: String,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) {
            return Result.failure(SecurityException("Super Admin required to review profile changes."))
        }
        return try {
            val req = dao.getProfileChangeRequestById(requestId)
                ?: return Result.failure(IllegalArgumentException("Profile change request not found."))
            if (req.status != "PENDING") {
                return Result.failure(IllegalStateException("Request has already been reviewed (${req.status})."))
            }
            val student = dao.getUserById(req.userId)
                ?: return Result.failure(IllegalArgumentException("Student account not found."))

            val now = System.currentTimeMillis()
            val cleanNote = adminNote.trim()

            if (approve) {
                if (req.requestedStudentId != student.studentId && dao.countByStudentId(req.requestedStudentId) > 0) {
                    return Result.failure(IllegalStateException("Requested Student ID ${req.requestedStudentId} is already in use."))
                }
                val updatedStudent = student.copy(
                    studentId = req.requestedStudentId.ifBlank { student.studentId },
                    subjectCode = req.requestedSubjectCode,
                    subjectName = req.requestedSubjectName.ifBlank { student.subjectName },
                    courseId = req.requestedCourseId.ifBlank { student.courseId },
                    universityId = req.requestedUniversityId.ifBlank { student.universityId },
                    semesterId = req.requestedSemesterId.ifBlank { student.semesterId }
                )
                dao.updateUser(updatedStudent)
                dao.updateProfileChangeRequest(
                    req.copy(
                        status = "APPROVED",
                        adminNote = cleanNote,
                        reviewedByAdminId = admin.id,
                        reviewedAt = now
                    )
                )
                if (req.requestedStudentId != student.studentId) {
                    recordProfileFieldChange(student.id, admin.id, "Student ID", student.studentId, req.requestedStudentId, "ADMIN_APPROVED")
                }
                if (req.requestedSubjectCode != student.subjectCode) {
                    recordProfileFieldChange(student.id, admin.id, "Subject Code", student.subjectCode.ifBlank { "Unset" }, req.requestedSubjectCode, "ADMIN_APPROVED")
                }
                if (req.requestedCourseId != student.courseId) {
                    recordProfileFieldChange(student.id, admin.id, "Course", student.courseId, req.requestedCourseId, "ADMIN_APPROVED")
                }
                if (req.requestedSemesterId != student.semesterId) {
                    recordProfileFieldChange(student.id, admin.id, "Semester", student.semesterId, req.requestedSemesterId, "ADMIN_APPROVED")
                }
                dao.insertNotification(
                    NotificationEntity(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        userId = student.id,
                        title = "Profile Update Approved",
                        body = "Super Admin approved your academic profile update." + if (cleanNote.isNotBlank()) " Note: $cleanNote" else "",
                        type = "APPROVAL"
                    )
                )
                logAction(admin.id, admin.fullName, "PROFILE_APPROVAL", "Approved profile change request ${req.id} for ${student.fullName}.", false)
            } else {
                dao.updateProfileChangeRequest(
                    req.copy(
                        status = "REJECTED",
                        adminNote = cleanNote.ifBlank { "Verification criteria not met." },
                        reviewedByAdminId = admin.id,
                        reviewedAt = now
                    )
                )
                recordProfileFieldChange(
                    student.id,
                    admin.id,
                    "Academic Profile Request",
                    req.currentStudentId,
                    "Rejected: ${cleanNote.ifBlank { "Not approved" }}",
                    "ADMIN_REJECTED"
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        userId = student.id,
                        title = "Profile Update Request Declined",
                        body = cleanNote.ifBlank { "Please contact college administration to verify your details." },
                        type = "APPROVAL"
                    )
                )
                logAction(admin.id, admin.fullName, "PROFILE_APPROVAL", "Rejected profile change request ${req.id} for ${student.fullName}.", false)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setDobPrivacy(user: UserEntity, dobPrivate: Boolean): Result<UserEntity> {
        return try {
            val updated = user.copy(dobPrivate = dobPrivate)
            dao.updateUser(updated)
            recordProfileFieldChange(
                user.id,
                user.id,
                "DOB Privacy",
                if (user.dobPrivate) "Private" else "Visible",
                if (dobPrivate) "Private" else "Visible",
                "IMMEDIATE"
            )
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun requestAccountActionOtp(user: UserEntity, language: AppLanguage): Result<OtpDispatch> {
        val strings = authStringsFor(language)
        val phone = user.phone?.let { SecurityUtils.normalizePhone(it) }.orEmpty()
        if (!SecurityUtils.isValidPhone(phone)) {
            return Result.failure(IllegalArgumentException(strings.errInvalidMobile))
        }
        return try {
            Result.success(issueOtpChallenge(phone, OtpPurpose.ACCOUNT_ACTION))
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun registerUser(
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
        language: AppLanguage
    ): Result<UserEntity> {
        return try {
            val cleanName = fullName.trim()
            val cleanEmail = email?.trim()?.takeIf { it.isNotBlank() }
            val cleanPhone = phone?.let { SecurityUtils.normalizePhone(it) }?.takeIf { it.isNotBlank() }

            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException("Please enter your full name."))
            }
            if (cleanEmail == null && cleanPhone == null) {
                return Result.failure(IllegalArgumentException("Provide a valid Gmail address or mobile number."))
            }
            if (cleanEmail != null && !SecurityUtils.isValidEmail(cleanEmail)) {
                return Result.failure(IllegalArgumentException("Please enter a valid Gmail or email address."))
            }
            if (com.example.data.cloud.isBlockedHelplineEmail(cleanEmail)) {
                return Result.failure(IllegalArgumentException("This Gmail (${com.example.data.cloud.HELPLINE_EMAIL}) is reserved for the EduNova® Helpline and cannot be used to register or log in."))
            }
            if (cleanPhone != null && !SecurityUtils.isValidPhone(cleanPhone)) {
                return Result.failure(IllegalArgumentException("Please enter a valid 10–15 digit mobile number."))
            }
            if (password.length < 6) {
                return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
            }
            if (recoveryAnswer.trim().length < 2) {
                return Result.failure(IllegalArgumentException("Please provide a recovery answer for password reset."))
            }

            if (role == UserRole.SUPER_ADMIN && dao.getAdminCount() > 0) {
                return Result.failure(IllegalStateException("Super Admin account has already been claimed."))
            }

            val existing = (cleanEmail ?: cleanPhone)?.let { dao.findUserByIdentifier(it) }
            if (existing != null) {
                return Result.failure(IllegalArgumentException("An account with this Gmail or mobile number already exists."))
            }
            if (cleanEmail != null && cleanPhone != null && dao.findUserByIdentifier(cleanPhone) != null) {
                return Result.failure(IllegalArgumentException("An account with this mobile number already exists."))
            }

            val now = System.currentTimeMillis()
            val salt = SecurityUtils.generateSalt()
            val sessionToken = SecurityUtils.generateSessionToken()
            val user = UserEntity(
                id = "usr_${UUID.randomUUID().toString().take(10)}",
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone,
                passwordHash = SecurityUtils.hashSecret(password, salt),
                passwordSalt = salt,
                recoveryQuestion = recoveryQuestion.trim(),
                recoveryAnswerHash = SecurityUtils.hashSecret(recoveryAnswer.trim().lowercase(), salt),
                role = role.name,
                courseId = courseId,
                universityId = universityId,
                semesterId = semesterId,
                preferredLanguage = language.code,
                isActive = true,
                createdAt = now,
                studentId = if (role == UserRole.STUDENT) generateUniqueStudentId() else "ADMIN-001",
                isPhoneVerified = cleanPhone != null,
                registrationDate = now,
                lastLoginDate = now,
                accountStatus = "ACTIVE",
                activeSessionHash = SecurityUtils.hashSessionToken(sessionToken),
                sessionExpiresAt = now + SESSION_TTL_MS
            )
            dao.insertUser(user)
            prefs.setAuthSession(user.id, sessionToken)
            prefs.setLanguage(language)
            logAction(user.id, user.fullName, "AUTH", "Registered new ${role.name} account.", false)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, password: String, requiredRole: UserRole? = null): Result<UserEntity> {
        return try {
            val trimmed = identifier.trim()
            if (com.example.data.cloud.isBlockedHelplineEmail(trimmed)) {
                return Result.failure(SecurityException("This Gmail (${com.example.data.cloud.HELPLINE_EMAIL}) is reserved for the EduNova® Helpline and cannot be used to log in."))
            }
            val normalized = if (trimmed.contains("@")) trimmed else SecurityUtils.normalizePhone(trimmed).ifBlank { trimmed }
            val user = dao.findUserByIdentifier(normalized)
                ?: return Result.failure(IllegalArgumentException("Account not found for the entered Gmail or mobile number."))

            if (!user.isActive || user.accountStatus != "ACTIVE") {
                return Result.failure(IllegalStateException("This account has been deactivated by the Super Admin."))
            }
            if (requiredRole != null && user.role != requiredRole.name) {
                return Result.failure(SecurityException("Access denied: this portal is restricted to ${requiredRole.name} accounts."))
            }
            if (!SecurityUtils.verifySecret(password, user.passwordSalt, user.passwordHash)) {
                logAction(user.id, user.fullName, "AUTH_FAIL", "Invalid login password attempt.", true)
                return Result.failure(IllegalArgumentException("Incorrect password. Please try again or recover your password."))
            }

            val now = System.currentTimeMillis()
            val sessionToken = SecurityUtils.generateSessionToken()
            val updated = user.copy(
                lastLoginDate = now,
                activeSessionHash = SecurityUtils.hashSessionToken(sessionToken),
                sessionExpiresAt = now + SESSION_TTL_MS
            )
            dao.updateUser(updated)
            prefs.setAuthSession(updated.id, sessionToken)
            prefs.setLanguage(AppLanguage.fromCode(updated.preferredLanguage))
            logAction(updated.id, updated.fullName, "AUTH", "Signed in as ${updated.role}.", false)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findRecoveryQuestion(identifier: String): Result<Pair<String, String>> {
        val trimmed = identifier.trim()
        if (com.example.data.cloud.isBlockedHelplineEmail(trimmed)) {
            return Result.failure(
                IllegalArgumentException("rahulgazi844@gmail.com is reserved strictly for helpline support and cannot be used to log in or recover accounts.")
            )
        }
        val normalized = if (trimmed.contains("@")) trimmed else SecurityUtils.normalizePhone(trimmed).ifBlank { trimmed }
        val user = dao.findUserByIdentifier(normalized)
            ?: return Result.failure(IllegalArgumentException("No account matched that Gmail or mobile number."))
        return Result.success(user.id to user.recoveryQuestion)
    }

    suspend fun resetPasswordWithRecovery(userId: String, recoveryAnswer: String, newPassword: String): Result<Unit> {
        return try {
            val user = dao.getUserById(userId)
                ?: return Result.failure(IllegalArgumentException("User record not found."))
            if (newPassword.length < 6) {
                return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
            }
            val verified = SecurityUtils.verifySecret(
                recoveryAnswer.trim().lowercase(),
                user.passwordSalt,
                user.recoveryAnswerHash
            )
            if (!verified) {
                return Result.failure(IllegalArgumentException("Recovery answer does not match our records."))
            }
            val newSalt = SecurityUtils.generateSalt()
            val updated = user.copy(
                passwordSalt = newSalt,
                passwordHash = SecurityUtils.hashSecret(newPassword, newSalt),
                recoveryAnswerHash = SecurityUtils.hashSecret(recoveryAnswer.trim().lowercase(), newSalt)
            )
            dao.updateUser(updated)
            logAction(user.id, user.fullName, "AUTH", "Password recovered and rotated.", false)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(currentUserId: String? = null) {
        if (!currentUserId.isNullOrBlank()) {
            dao.getUserById(currentUserId)?.let { existing ->
                dao.updateUser(existing.copy(activeSessionHash = "REVOKED", sessionExpiresAt = 1L))
            }
        }
        prefs.setAuthSession(null, null)
    }

    suspend fun updateStudentProfile(
        user: UserEntity,
        fullName: String,
        courseId: String,
        universityId: String,
        semesterId: String,
        language: AppLanguage
    ): Result<UserEntity> {
        return try {
            val cleanName = fullName.trim().ifBlank { user.fullName }
            val updated = user.copy(
                fullName = cleanName,
                courseId = courseId,
                universityId = universityId,
                semesterId = semesterId,
                preferredLanguage = language.code
            )
            dao.updateUser(updated)
            prefs.setLanguage(language)
            if (cleanName != user.fullName) {
                recordProfileFieldChange(user.id, user.id, "Full Name", user.fullName, cleanName, "IMMEDIATE")
            }
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserAvatar(user: UserEntity, avatarPath: String?, actorUserId: String = user.id): Result<UserEntity> {
        if (actorUserId != user.id) {
            return Result.failure(SecurityException("Access denied: you may only update your own profile photo."))
        }
        return try {
            val updated = user.copy(avatarPath = avatarPath)
            dao.updateUser(updated)
            recordProfileFieldChange(
                user.id,
                actorUserId,
                "Profile Photo",
                if (user.avatarPath.isNullOrBlank()) "Default" else "Previous photo",
                if (avatarPath.isNullOrBlank()) "Default" else "Cropped photo saved",
                "IMMEDIATE"
            )
            logAction(user.id, user.fullName, "PROFILE_PHOTO", "Updated profile photo.", false)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitStudentFeedback(user: UserEntity, subject: String, message: String): Result<Unit> {
        return try {
            if (message.trim().length < 3) {
                return Result.failure(IllegalArgumentException("Please enter your message before sending."))
            }
            logAction(
                user.id,
                user.fullName,
                "FEEDBACK",
                "${subject.trim().ifBlank { "Student Feedback" }}: ${message.trim()}",
                false
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Verified Activity History & Reading Progress
    suspend fun recordHistoryEvent(
        userId: String,
        subjectId: String,
        subjectName: String,
        chapterId: String,
        chapterTitle: String,
        actionType: ActivityActionType,
        detailTitle: String
    ): Result<Unit> {
        return try {
            if (userId.isBlank()) return Result.failure(IllegalStateException("User session required."))
            dao.insertHistoryEvent(
                HistoryEventEntity(
                    id = "hist_${UUID.randomUUID().toString().take(10)}",
                    userId = userId,
                    subjectId = subjectId,
                    subjectName = subjectName,
                    chapterId = chapterId,
                    chapterTitle = chapterTitle,
                    actionType = actionType.name,
                    detailTitle = detailTitle,
                    timestamp = System.currentTimeMillis(),
                    isSynced = true
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveReadingPosition(
        userId: String,
        chapterId: String,
        subjectId: String,
        chapterTitle: String,
        subjectName: String,
        sectionIndex: Int,
        progressPercent: Int
    ): Result<Unit> {
        return try {
            if (userId.isBlank()) return Result.failure(IllegalStateException("User session required."))
            dao.upsertReadingProgress(
                ReadingProgressEntity(
                    id = "${userId}_${chapterId}",
                    userId = userId,
                    chapterId = chapterId,
                    subjectId = subjectId,
                    chapterTitle = chapterTitle,
                    subjectName = subjectName,
                    lastSectionIndex = sectionIndex,
                    progressPercent = progressPercent.coerceIn(0, 100),
                    lastReadAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        userId: String,
        currentlyBookmarked: Boolean,
        targetType: String,
        targetId: String,
        title: String,
        subtitle: String,
        chapterId: String,
        subjectId: String,
        subjectName: String,
        chapterTitle: String
    ): Result<Boolean> {
        return try {
            if (currentlyBookmarked) {
                dao.deleteBookmark(userId, targetId)
                Result.success(false)
            } else {
                dao.insertBookmark(
                    BookmarkEntity(
                        id = "${userId}_${targetId}",
                        userId = userId,
                        targetType = targetType,
                        targetId = targetId,
                        title = title,
                        subtitle = subtitle,
                        chapterId = chapterId
                    )
                )
                recordHistoryEvent(
                    userId, subjectId, subjectName, chapterId, chapterTitle,
                    ActivityActionType.BOOKMARKED, title
                )
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleChapterCompletion(
        userId: String,
        studentName: String,
        currentlyCompleted: Boolean,
        chapterId: String,
        subjectId: String,
        subjectName: String,
        chapterTitle: String,
        completedInSubjectBefore: Int,
        approvedSubjectChapterCount: Int
    ): Result<Boolean> {
        return try {
            if (currentlyCompleted) {
                dao.deleteCompletion(userId, chapterId)
                Result.success(false)
            } else {
                dao.insertCompletion(
                    ChapterCompletionEntity(
                        id = "${userId}_${chapterId}",
                        userId = userId,
                        chapterId = chapterId,
                        subjectId = subjectId
                    )
                )
                recordHistoryEvent(
                    userId, subjectId, subjectName, chapterId, chapterTitle,
                    ActivityActionType.COMPLETED_CHAPTER, chapterTitle
                )
                dao.insertAchievement(
                    StudentAchievementEntity(
                        id = "${userId}_first_chapter",
                        userId = userId,
                        badgeKey = "first_chapter",
                        title = "First Chapter Scholar",
                        description = "Completed your first syllabus chapter on EduNova®.",
                        xpPoints = 30
                    )
                )
                val requiredCount = approvedSubjectChapterCount.coerceIn(1, 2)
                val completedAfter = completedInSubjectBefore + 1
                if (completedAfter >= requiredCount) {
                    dao.insertAchievement(
                        StudentAchievementEntity(
                            id = "${userId}_course_mastery_${subjectId}",
                            userId = userId,
                            badgeKey = "course_mastery_${subjectId}",
                            title = "Course Mastery: $subjectName",
                            description = "Completed $completedAfter module(s) in $subjectName. Complete the required exam to unlock a certificate.",
                            xpPoints = 120
                        )
                    )
                }
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun awardAudioLearningBadge(userId: String) {
        try {
            dao.insertAchievement(
                StudentAchievementEntity(
                    id = "${userId}_audio_scholar",
                    userId = userId,
                    badgeKey = "audio_scholar",
                    title = "Audio Learner",
                    description = "Used Text-to-Speech Audio Learning to listen to notes & chapters.",
                    xpPoints = 25
                )
            )
        } catch (_: Exception) {
        }
    }

    // Student Uploads
    suspend fun submitStudentUpload(
        user: UserEntity,
        chapterId: String,
        subjectId: String,
        title: String,
        notesText: String,
        pdfPath: String?,
        pdfFileName: String?,
        fileSizeBytes: Long,
        requestPublic: Boolean
    ): Result<StudentUploadEntity> {
        return try {
            if (title.trim().length < 3) {
                return Result.failure(IllegalArgumentException("Please enter a title for your study upload."))
            }
            if (notesText.isBlank() && pdfPath.isNullOrBlank()) {
                return Result.failure(IllegalArgumentException("Attach a PDF or write study notes before saving."))
            }
            val entity = StudentUploadEntity(
                id = "upl_${UUID.randomUUID().toString().take(10)}",
                userId = user.id,
                studentName = user.fullName,
                chapterId = chapterId,
                subjectId = subjectId,
                title = title.trim(),
                notesText = notesText.trim(),
                pdfPath = pdfPath,
                pdfFileName = pdfFileName,
                fileSizeBytes = fileSizeBytes,
                isPublicRequested = requestPublic,
                approvalStatus = if (requestPublic) "PENDING" else "PRIVATE"
            )
            dao.insertStudentUpload(entity)
            logAction(user.id, user.fullName, "STUDENT_UPLOAD", "Uploaded '${entity.title}' (publicRequested=$requestPublic).", false)
            Result.success(entity)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Exam Sessions & Mock Tests
    suspend fun markExamStarted(userId: String, testId: String) {
        if (userId.isBlank() || testId.isBlank()) return
        try {
            val existing = dao.getExamSession(userId, testId)
            if (existing?.status != "SUBMITTED") {
                dao.upsertExamSession(
                    ExamSessionEntity(
                        id = "${userId}_${testId}",
                        userId = userId,
                        testId = testId,
                        status = "STARTED",
                        startedAt = existing?.startedAt ?: System.currentTimeMillis(),
                        submittedAt = null
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    suspend fun saveMockTestAttempt(
        attempt: MockTestAttemptEntity,
        studentName: String,
        courseName: String,
        universityName: String,
        semesterTitle: String,
        subjectName: String,
        chapterTitle: String
    ): Result<Boolean> {
        return try {
            val user = dao.getUserById(attempt.userId)
                ?: return Result.failure(SecurityException("Authenticated student account required."))
            if (!user.isActive) {
                return Result.failure(SecurityException("Account is inactive."))
            }
            if (attempt.totalQuestions <= 0 || attempt.totalMarks <= 0) {
                return Result.failure(IllegalArgumentException("Invalid examination submission."))
            }

            val submittedAt = attempt.completedAt
            val verifiedAttempt = attempt.copy(isVerified = true)
            dao.insertAttempt(verifiedAttempt)

            // Record authoritative SUBMITTED exam session
            val existingSession = dao.getExamSession(attempt.userId, attempt.testId)
            dao.upsertExamSession(
                ExamSessionEntity(
                    id = "${attempt.userId}_${attempt.testId}",
                    userId = attempt.userId,
                    testId = attempt.testId,
                    status = "SUBMITTED",
                    startedAt = existingSession?.startedAt ?: attempt.startedAt,
                    submittedAt = submittedAt
                )
            )

            recordHistoryEvent(
                userId = attempt.userId,
                subjectId = attempt.subjectId,
                subjectName = subjectName,
                chapterId = attempt.testId,
                chapterTitle = chapterTitle,
                actionType = ActivityActionType.COMPLETED_TEST,
                detailTitle = "${attempt.testTitle} (${attempt.score}/${attempt.totalMarks})"
            )
            dao.insertAchievement(
                StudentAchievementEntity(
                    id = "${attempt.userId}_first_mock_test",
                    userId = attempt.userId,
                    badgeKey = "first_mock_test",
                    title = "Mock Test Challenger",
                    description = "Completed a practice or timed Mock Test.",
                    xpPoints = 50
                )
            )
            val pct = CertificateEngine.calculatePercentage(attempt.score, attempt.totalMarks)
            if (pct >= 80) {
                dao.insertAchievement(
                    StudentAchievementEntity(
                        id = "${attempt.userId}_high_scorer",
                        userId = attempt.userId,
                        badgeKey = "high_scorer",
                        title = "Distinction Scholar (80%+)",
                        description = "Scored $pct% on ${attempt.testTitle}.",
                        xpPoints = 100
                    )
                )
            }

            val settings = dao.getCertificateSettings() ?: CertificateSettingsEntity()
            val allTestAttempts = dao.getVerifiedAttemptsForTest(attempt.testId)
            val ranksByUser = CertificateEngine.computeRanksByBestScore(allTestAttempts)
            val myBestAttempt = allTestAttempts
                .filter { it.userId == attempt.userId }
                .maxWithOrNull(
                    compareBy<MockTestAttemptEntity> { CertificateEngine.calculatePercentage(it.score, it.totalMarks) }
                        .thenBy { it.score }
                ) ?: verifiedAttempt
            val bestPct = CertificateEngine.calculatePercentage(myBestAttempt.score, myBestAttempt.totalMarks)
            val myRank = ranksByUser[attempt.userId] ?: 1

            var certificateIssued = false
            if (bestPct >= settings.minPassPercentage) {
                val existingValid = dao.getValidCertificateByRef(attempt.userId, attempt.testId)
                val xp = if (bestPct >= 80) 100 else 60
                if (existingValid == null) {
                    val certId = CertificateEngine.generateUniqueCertificateId(attempt.testId, submittedAt)
                    val newCert = StudentCertificateEntity(
                        id = certId,
                        userId = attempt.userId,
                        studentName = studentName,
                        title = attempt.testTitle,
                        category = "MOCK_TEST",
                        referenceId = attempt.testId,
                        scoreSummary = "${myBestAttempt.score}/${myBestAttempt.totalMarks} ($bestPct%)",
                        xpEarned = xp,
                        issuedAt = submittedAt,
                        courseName = courseName,
                        universityName = universityName,
                        semesterTitle = semesterTitle,
                        subjectName = subjectName,
                        examTitle = attempt.testTitle,
                        marksObtained = myBestAttempt.score,
                        totalMarks = myBestAttempt.totalMarks,
                        percentage = bestPct,
                        rank = myRank,
                        status = "VALID",
                        verificationUrl = CertificateEngine.buildVerificationUrl(certId)
                    )
                    dao.insertCertificate(newCert)
                    logAction(
                        user.id,
                        user.fullName,
                        "CERT_ISSUED",
                        "Issued certificate $certId for ${attempt.testTitle} (${myBestAttempt.score}/${myBestAttempt.totalMarks}, $bestPct%, Rank #$myRank).",
                        false
                    )
                } else {
                    // Prevent duplicate certificate for same (userId, testId); update marks if improved, preserve ID
                    val updatedCert = existingValid.copy(
                        studentName = studentName,
                        courseName = courseName.ifBlank { existingValid.courseName },
                        universityName = universityName.ifBlank { existingValid.universityName },
                        semesterTitle = semesterTitle.ifBlank { existingValid.semesterTitle },
                        subjectName = subjectName.ifBlank { existingValid.subjectName },
                        examTitle = attempt.testTitle,
                        marksObtained = myBestAttempt.score,
                        totalMarks = myBestAttempt.totalMarks,
                        percentage = bestPct,
                        scoreSummary = "${myBestAttempt.score}/${myBestAttempt.totalMarks} ($bestPct%)",
                        xpEarned = maxOf(existingValid.xpEarned, xp),
                        rank = myRank,
                        verificationUrl = existingValid.verificationUrl.ifBlank {
                            CertificateEngine.buildVerificationUrl(existingValid.id)
                        }
                    )
                    dao.updateCertificate(updatedCert)
                }
                certificateIssued = true
            }

            // Automatically synchronize live competition ranks across all valid certificates for this exam
            syncExamCertificateRanks(attempt.testId, ranksByUser)

            Result.success(certificateIssued)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun syncExamCertificateRanks(testId: String, ranksByUser: Map<String, Int>) {
        val validCerts = dao.getValidCertificatesForExam(testId)
        validCerts.forEach { cert ->
            val updatedRank = ranksByUser[cert.userId]
            if (updatedRank != null && updatedRank != cert.rank) {
                dao.updateCertificate(cert.copy(rank = updatedRank))
            }
        }
    }

    suspend fun verifyCertificateById(certId: String): CertificateVerificationResult {
        val clean = certId.trim()
        val cert = if (clean.isBlank()) null else dao.getCertificateById(clean)
        return CertificateEngine.verifyCertificateRecord(clean, cert)
    }

    suspend fun assertStudentCanAccessCertificate(
        requestingUserId: String,
        certId: String
    ): Result<StudentCertificateEntity> {
        if (requestingUserId.isBlank()) {
            return Result.failure(SecurityException("Sign in required to download certificates."))
        }
        val cert = dao.getCertificateById(certId)
            ?: return Result.failure(IllegalArgumentException("Certificate not found."))
        if (cert.userId != requestingUserId) {
            return Result.failure(SecurityException("Access denied: you may only access your own certificates."))
        }
        if (cert.status != "VALID") {
            return Result.failure(IllegalStateException("This certificate has been revoked and cannot be downloaded."))
        }
        return Result.success(cert)
    }

    suspend fun updateCertificatePdfPath(certId: String, path: String) {
        val cert = dao.getCertificateById(certId) ?: return
        dao.updateCertificate(cert.copy(pdfPath = path))
    }

    // Super Admin Certificate Management
    suspend fun adminRevokeCertificate(
        admin: UserEntity,
        certId: String,
        reason: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanReason = reason.trim()
        if (cleanReason.length < 4) {
            return Result.failure(IllegalArgumentException("Please enter a valid revocation reason."))
        }
        return try {
            val cert = dao.getCertificateById(certId)
                ?: return Result.failure(IllegalArgumentException("Certificate not found."))
            if (cert.status == "REVOKED") {
                return Result.failure(IllegalStateException("Certificate is already revoked."))
            }
            val now = System.currentTimeMillis()
            dao.updateCertificate(
                cert.copy(
                    status = "REVOKED",
                    revokedReason = cleanReason,
                    revokedByAdminId = admin.id,
                    revokedAt = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = cert.userId,
                    title = "Certificate Revoked",
                    body = "Your certificate (${cert.id}) for ${cert.examTitle.ifBlank { cert.title }} was revoked: $cleanReason",
                    type = "SYSTEM"
                )
            )
            logAction(admin.id, admin.fullName, "CERT_REVOKED", "Revoked certificate ${cert.id} (${cert.studentName}). Reason: $cleanReason", true)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun adminCorrectScoreAndReissue(
        admin: UserEntity,
        attemptId: String,
        newScore: Int,
        reason: String
    ): Result<StudentCertificateEntity?> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanReason = reason.trim()
        if (cleanReason.length < 3) {
            return Result.failure(IllegalArgumentException("Enter an audit reason for authorized mark correction."))
        }
        return try {
            val attempt = dao.getAttemptById(attemptId)
                ?: return Result.failure(IllegalArgumentException("Attempt record not found."))
            val boundedScore = newScore.coerceIn(0, attempt.totalMarks)
            val updatedAttempt = attempt.copy(
                score = boundedScore,
                isVerified = true,
                adminCorrectionNote = "Corrected by ${admin.fullName}: $cleanReason"
            )
            dao.updateAttempt(updatedAttempt)

            val allAttempts = dao.getVerifiedAttemptsForTest(attempt.testId)
            val ranksByUser = CertificateEngine.computeRanksByBestScore(allAttempts)
            val bestAttempt = allAttempts
                .filter { it.userId == attempt.userId }
                .maxWithOrNull(
                    compareBy<MockTestAttemptEntity> { CertificateEngine.calculatePercentage(it.score, it.totalMarks) }
                        .thenBy { it.score }
                ) ?: updatedAttempt
            val bestPct = CertificateEngine.calculatePercentage(bestAttempt.score, bestAttempt.totalMarks)
            val myRank = ranksByUser[attempt.userId] ?: 1

            val existingValid = dao.getValidCertificateByRef(attempt.userId, attempt.testId)
            val settings = dao.getCertificateSettings() ?: CertificateSettingsEntity()
            val studentUser = dao.getUserById(attempt.userId)
            val now = System.currentTimeMillis()

            var reissuedCert: StudentCertificateEntity? = null
            if (existingValid != null) {
                dao.updateCertificate(
                    existingValid.copy(
                        status = "REVOKED",
                        revokedReason = "Superseded by authorized score correction: $cleanReason",
                        revokedByAdminId = admin.id,
                        revokedAt = now
                    )
                )
            }

            if (bestPct >= settings.minPassPercentage) {
                val newId = CertificateEngine.generateUniqueCertificateId(attempt.testId, now)
                val xp = if (bestPct >= 80) 100 else 60
                val created = StudentCertificateEntity(
                    id = newId,
                    userId = attempt.userId,
                    studentName = existingValid?.studentName ?: studentUser?.fullName ?: "Student",
                    title = attempt.testTitle,
                    category = "MOCK_TEST",
                    referenceId = attempt.testId,
                    scoreSummary = "${bestAttempt.score}/${bestAttempt.totalMarks} ($bestPct%)",
                    xpEarned = xp,
                    issuedAt = now,
                    courseName = existingValid?.courseName.orEmpty(),
                    universityName = existingValid?.universityName.orEmpty(),
                    semesterTitle = existingValid?.semesterTitle.orEmpty(),
                    subjectName = existingValid?.subjectName.orEmpty(),
                    examTitle = attempt.testTitle,
                    marksObtained = bestAttempt.score,
                    totalMarks = bestAttempt.totalMarks,
                    percentage = bestPct,
                    rank = myRank,
                    status = "VALID",
                    reissuedFromCertId = existingValid?.id,
                    verificationUrl = CertificateEngine.buildVerificationUrl(newId)
                )
                dao.insertCertificate(created)
                reissuedCert = created
            }

            syncExamCertificateRanks(attempt.testId, ranksByUser)
            logAction(
                admin.id,
                admin.fullName,
                "CERT_REISSUE",
                "Corrected marks on attempt ${attempt.id} to $boundedScore/${attempt.totalMarks} ($bestPct%, Rank #$myRank). Reason: $cleanReason" +
                    if (reissuedCert != null) " Reissued cert ${reissuedCert.id}." else "",
                false
            )
            Result.success(reissuedCert)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun adminUpdateCertificateSettings(
        admin: UserEntity,
        minPassPercentage: Int,
        designTheme: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val current = dao.getCertificateSettings() ?: CertificateSettingsEntity()
            val boundedPass = minPassPercentage.coerceIn(1, 100)
            dao.upsertCertificateSettings(
                current.copy(
                    minPassPercentage = boundedPass,
                    designTheme = designTheme,
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "CERT_SETTINGS", "Updated min pass %=$boundedPass, border theme=$designTheme.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun adminUpdateSignatureImage(
        admin: UserEntity,
        signaturePath: String?
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val current = dao.getCertificateSettings() ?: CertificateSettingsEntity()
            dao.upsertCertificateSettings(
                current.copy(
                    customSignaturePath = signaturePath,
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(
                admin.id,
                admin.fullName,
                "CERT_SIGNATURE",
                if (signaturePath != null) "Updated authorized signatory image." else "Restored default uploaded HD signature.",
                false
            )
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // Admin Operations (Role-guarded)
    suspend fun addCourse(admin: UserEntity, code: String, name: String, description: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val entity = CourseEntity("course_${UUID.randomUUID().toString().take(6)}", code.trim().uppercase(), name.trim(), description.trim(), 10)
            dao.insertCourse(entity)
            logAction(admin.id, admin.fullName, "HIERARCHY", "Added course ${entity.code}", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addUniversity(admin: UserEntity, courseId: String, name: String, shortCode: String, city: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val entity = UniversityEntity("univ_${UUID.randomUUID().toString().take(6)}", courseId, name.trim(), shortCode.trim().uppercase(), city.trim())
            dao.insertUniversity(entity)
            logAction(admin.id, admin.fullName, "HIERARCHY", "Added university ${entity.name}", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addSemester(admin: UserEntity, universityId: String, number: Int, title: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val entity = SemesterEntity("sem_${UUID.randomUUID().toString().take(6)}", universityId, number, title.trim())
            dao.insertSemester(entity)
            logAction(admin.id, admin.fullName, "HIERARCHY", "Added ${entity.title}", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addSubject(admin: UserEntity, semesterId: String, code: String, name: String, description: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val entity = SubjectEntity("sub_${UUID.randomUUID().toString().take(6)}", semesterId, code.trim().uppercase(), name.trim(), description.trim())
            dao.insertSubject(entity)
            logAction(admin.id, admin.fullName, "HIERARCHY", "Added subject ${entity.name}", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addChapter(admin: UserEntity, subjectId: String, number: Int, title: String, overview: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val entity = ChapterEntity("ch_${UUID.randomUUID().toString().take(6)}", subjectId, number, title.trim(), overview.trim(), createdByUserId = admin.id)
            dao.insertChapter(entity)
            logAction(admin.id, admin.fullName, "HIERARCHY", "Added chapter ${entity.title}", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun saveGeneratedContentToPendingQueue(
        admin: UserEntity,
        material: StudyMaterialEntity,
        questions: List<QuestionEntity>
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            // Strictly enforce PENDING status for all AI-generated items
            dao.insertStudyMaterial(material.copy(approvalStatus = "PENDING"))
            dao.insertQuestions(questions.map { it.copy(approvalStatus = "PENDING") })
            logAction(admin.id, admin.fullName, "AI_QUEUE", "Queued '${material.title}' + ${questions.size} questions for approval.", false)
            Result.success(Unit)
        } catch (e: Exception) {
            logAction(admin.id, admin.fullName, "AI_QUEUE", "Failed queuing AI content: ${e.message}", true)
            Result.failure(e)
        }
    }

    suspend fun approveOrRejectMaterial(
        admin: UserEntity,
        material: StudyMaterialEntity,
        approve: Boolean,
        editedTitle: String,
        editedSummary: String,
        note: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val status = if (approve) "APPROVED" else "REJECTED"
            dao.updateStudyMaterial(
                material.copy(
                    title = editedTitle.trim().ifBlank { material.title },
                    summary = editedSummary.trim().ifBlank { material.summary },
                    approvalStatus = status,
                    needsAdminReview = false,
                    reviewNote = note.trim()
                )
            )
            if (approve) {
                dao.insertNotification(
                    NotificationEntity(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        userId = "ALL",
                        title = "New Study Material Published",
                        body = "${editedTitle.ifBlank { material.title }} is now available in the Study Library.",
                        type = "NEW_CONTENT"
                    )
                )
            }
            logAction(admin.id, admin.fullName, "APPROVAL", "${status} study material '${material.title}'.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun approveOrRejectQuestion(admin: UserEntity, question: QuestionEntity, approve: Boolean): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val status = if (approve) "APPROVED" else "REJECTED"
            dao.updateQuestionApproval(question.id, status, false)
            logAction(admin.id, admin.fullName, "APPROVAL", "${status} question '${question.questionText.take(40)}'.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun approveOrRejectStudentUpload(admin: UserEntity, upload: StudentUploadEntity, approve: Boolean, feedback: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val status = if (approve) "APPROVED" else "REJECTED"
            dao.updateStudentUploadApproval(upload.id, status, feedback.trim())
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = upload.userId,
                    title = if (approve) "Your Study Upload Was Approved" else "Study Upload Needs Revision",
                    body = if (approve) "'${upload.title}' is now shared publicly with peers." else "'${upload.title}' was not approved: ${feedback.ifBlank { "Please verify clarity." }}",
                    type = "APPROVAL"
                )
            )
            logAction(admin.id, admin.fullName, "UPLOAD_REVIEW", "$status upload '${upload.title}'.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun setUserActive(admin: UserEntity, targetUserId: String, active: Boolean): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.setUserActive(targetUserId, active)
            logAction(admin.id, admin.fullName, "USER_MGMT", "Set user $targetUserId active=$active", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createMockTest(admin: UserEntity, test: MockTestEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        if (test.title.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Enter a valid Mock Test title."))
        }
        return try {
            dao.insertMockTest(test)
            logAction(admin.id, admin.fullName, "MOCK_TEST", "Created mock test '${test.title}'.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun adminAttachOriginalPdfToChapter(
        admin: UserEntity,
        chapter: ChapterEntity,
        displayTitle: String,
        summary: String,
        localPath: String,
        originalFileName: String,
        publishImmediately: Boolean = true
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val cleanTitle = displayTitle.trim().ifBlank { originalFileName.substringBeforeLast('.') }
            val cleanSummary = summary.trim().ifBlank { "Original PDF File attached verbatim without modification." }
            val material = StudyMaterialEntity(
                id = "mat_pdf_${UUID.randomUUID().toString().take(8)}",
                chapterId = chapter.id,
                title = cleanTitle,
                type = "PDF_NOTES",
                originalLanguage = "en",
                summary = cleanSummary,
                sectionsJson = "[]",
                definitionsJson = "[]",
                comparisonTableJson = """{"headers":[],"rows":[]}""",
                keyPointsJson = "[]",
                revisionSummary = "",
                isAiGenerated = false,
                approvalStatus = if (publishImmediately) "APPROVED" else "PENDING",
                sourcePdfPath = localPath,
                sourcePdfName = originalFileName,
                createdByUserId = admin.id
            )
            dao.insertStudyMaterial(material)
            if (chapter.sourcePdfName.isNullOrBlank()) {
                dao.insertChapter(chapter.copy(sourcePdfName = originalFileName))
            }
            if (publishImmediately) {
                dao.insertNotification(
                    NotificationEntity(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        userId = "ALL",
                        title = "New Chapter PDF Added",
                        body = "$originalFileName added to Chapter ${chapter.number}: ${chapter.title}.",
                        type = "NEW_CONTENT"
                    )
                )
            }
            logAction(admin.id, admin.fullName, "ORIGINAL_PDF", "Attached original PDF '$originalFileName' to ${chapter.title}.", false)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun queueUnassignedPdf(
        actor: UserEntity,
        fileName: String,
        displayTitle: String,
        localPath: String,
        pageCount: Int,
        note: String
    ): Result<UnassignedPdfEntity> {
        if (actor.role != UserRole.SUPER_ADMIN.name) {
            return Result.failure(SecurityException("Super Admin required to stage unassigned PDFs."))
        }
        return try {
            val item = UnassignedPdfEntity(
                id = "updf_${UUID.randomUUID().toString().take(10)}",
                fileName = fileName,
                displayTitle = displayTitle.trim().ifBlank { fileName.substringBeforeLast('.') },
                localPath = localPath,
                pageCount = pageCount,
                note = note.trim().ifBlank { "Subject/chapter not identified — queued for Super Admin placement." },
                status = "UNASSIGNED",
                uploadedByUserId = actor.id
            )
            dao.insertUnassignedPdf(item)
            logAction(actor.id, actor.fullName, "UNASSIGNED_PDF", "Placed '$fileName' into Unassigned PDF section for review.", false)
            Result.success(item)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminAssignUnassignedPdf(
        admin: UserEntity,
        unassignedId: String,
        courseId: String,
        semesterId: String,
        subject: SubjectEntity,
        chapter: ChapterEntity,
        publishNow: Boolean
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val item = dao.getUnassignedPdfById(unassignedId)
                ?: return Result.failure(IllegalArgumentException("Unassigned PDF entry not found."))
            adminAttachOriginalPdfToChapter(
                admin = admin,
                chapter = chapter,
                displayTitle = item.displayTitle,
                summary = "Original PDF File placed under ${subject.name} • Chapter ${chapter.number}: ${chapter.title}.",
                localPath = item.localPath,
                originalFileName = item.fileName,
                publishImmediately = publishNow
            ).getOrThrow()

            dao.updateUnassignedPdf(
                item.copy(
                    status = "ASSIGNED",
                    assignedCourseId = courseId,
                    assignedSemesterId = semesterId,
                    assignedSubjectId = subject.id,
                    assignedChapterId = chapter.id
                )
            )
            logAction(admin.id, admin.fullName, "UNASSIGNED_PDF", "Assigned '${item.fileName}' to ${subject.name} -> Ch ${chapter.number}.", false)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminDismissUnassignedPdf(admin: UserEntity, unassignedId: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.deleteUnassignedPdf(unassignedId)
            logAction(admin.id, admin.fullName, "UNASSIGNED_PDF", "Removed unassigned PDF entry $unassignedId.", false)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun publishCollegeNotice(admin: UserEntity, notice: CollegeNoticeEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.insertCollegeNotice(notice)
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = "ALL",
                    title = "College Notice: ${notice.title}",
                    body = notice.summary,
                    type = "SYSTEM"
                )
            )
            logAction(admin.id, admin.fullName, "NOTICE", "Published college notice '${notice.title}'.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteCollegeNotice(admin: UserEntity, noticeId: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.deleteCollegeNotice(noticeId)
            logAction(admin.id, admin.fullName, "NOTICE", "Removed college notice $noticeId.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun publishPreviousYearPaper(admin: UserEntity, paper: PreviousYearPaperEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.insertPreviousYearPaper(paper)
            logAction(admin.id, admin.fullName, "PYQ", "Published PYQ paper '${paper.title}' (${paper.year}).", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun logAction(actorId: String, actorName: String, category: String, message: String, isError: Boolean) {
        try {
            dao.insertSystemLog(
                SystemLogEntity(
                    id = "log_${UUID.randomUUID().toString().take(10)}",
                    actorUserId = actorId,
                    actorName = actorName,
                    category = category,
                    message = message,
                    isError = isError
                )
            )
        } catch (_: Exception) {
        }
    }

    // Super Admin Branding Controls
    suspend fun publishCustomLogo(admin: UserEntity, newLogoPath: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val current = dao.getBrandingSettings() ?: BrandingSettingsEntity()
            dao.upsertBrandingSettings(
                current.copy(
                    previousLogoPath = current.activeLogoPath,
                    activeLogoPath = newLogoPath,
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "BRANDING", "Updated active college logo.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun restorePreviousLogo(admin: UserEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val current = dao.getBrandingSettings() ?: BrandingSettingsEntity()
            val prev = current.previousLogoPath
            if (prev == null && current.activeLogoPath == null) {
                return Result.failure(IllegalStateException("Already displaying the official EduNova® logo."))
            }
            dao.upsertBrandingSettings(
                current.copy(
                    activeLogoPath = prev,
                    previousLogoPath = current.activeLogoPath,
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "BRANDING", "Restored previous logo.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun resetToDefaultCrest(admin: UserEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val current = dao.getBrandingSettings() ?: BrandingSettingsEntity()
            dao.upsertBrandingSettings(
                current.copy(
                    previousLogoPath = current.activeLogoPath,
                    activeLogoPath = null,
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "BRANDING", "Restored official EduNova® logo.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun publishCollegeBanner(admin: UserEntity, bannerPath: String?): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            val current = dao.getBrandingSettings() ?: BrandingSettingsEntity()
            dao.upsertBrandingSettings(
                current.copy(
                    bannerImagePath = bannerPath,
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "BRANDING", if (bannerPath != null) "Updated college banner." else "Reset college banner to default.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateBrandingPlacements(admin: UserEntity, updated: BrandingSettingsEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.upsertBrandingSettings(
                updated.copy(
                    id = "default_branding",
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "BRANDING", "Updated logo visibility placements.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateCreatorProfile(admin: UserEntity, profile: CreatorProfileEntity): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        return try {
            dao.upsertCreatorProfile(
                profile.copy(
                    id = "default_creator",
                    updatedByAdminId = admin.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            logAction(admin.id, admin.fullName, "CREATOR_PROFILE", "Updated About the Creator details (${profile.name}).", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // Privacy Controls & Account Security
    suspend fun updateNotificationPreferences(
        studyUpdates: Boolean,
        testReminders: Boolean,
        uploadApprovals: Boolean
    ) {
        prefs.updateNotificationPreferences(studyUpdates, testReminders, uploadApprovals)
    }

    suspend fun setPrivateUploadsByDefault(privateDefault: Boolean) {
        prefs.setPrivateUploadsByDefault(privateDefault)
    }

    suspend fun changePassword(user: UserEntity, currentPassword: String, newPassword: String): Result<UserEntity> {
        return try {
            if (!SecurityUtils.verifySecret(currentPassword, user.passwordSalt, user.passwordHash)) {
                return Result.failure(IllegalArgumentException("Current password is incorrect."))
            }
            if (newPassword.length < 6) {
                return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
            }
            val newSalt = SecurityUtils.generateSalt()
            val updated = user.copy(
                passwordSalt = newSalt,
                passwordHash = SecurityUtils.hashSecret(newPassword, newSalt)
            )
            dao.updateUser(updated)
            logAction(user.id, user.fullName, "SECURITY", "Student updated account password.", false)
            Result.success(updated)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateRecoveryQuestion(
        user: UserEntity,
        currentPassword: String,
        newQuestion: String,
        newAnswer: String
    ): Result<UserEntity> {
        return try {
            if (!SecurityUtils.verifySecret(currentPassword, user.passwordSalt, user.passwordHash)) {
                return Result.failure(IllegalArgumentException("Current password is incorrect."))
            }
            if (newQuestion.trim().length < 4 || newAnswer.trim().length < 2) {
                return Result.failure(IllegalArgumentException("Enter a valid recovery question and answer."))
            }
            val updated = user.copy(
                recoveryQuestion = newQuestion.trim(),
                recoveryAnswerHash = SecurityUtils.hashSecret(newAnswer.trim().lowercase(), user.passwordSalt)
            )
            dao.updateUser(updated)
            logAction(user.id, user.fullName, "SECURITY", "Updated password recovery question.", false)
            Result.success(updated)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun reportSuspiciousActivity(user: UserEntity, details: String): Result<Unit> {
        return try {
            if (details.trim().length < 4) {
                return Result.failure(IllegalArgumentException("Please describe the suspicious activity."))
            }
            logAction(user.id, user.fullName, "SECURITY_ALERT", details.trim(), true)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun clearStudyHistory(userId: String): Result<Unit> {
        return try {
            dao.deleteHistoryForUser(userId)
            dao.deleteReadingProgressForUser(userId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun clearAllBookmarks(userId: String): Result<Unit> {
        return try {
            dao.deleteAllBookmarksForUser(userId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun revertUploadToPrivate(userId: String, uploadId: String): Result<Unit> {
        return try {
            dao.revertUploadToPrivate(uploadId, userId)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun requestAccountDeletionReview(user: UserEntity, password: String, reason: String): Result<Unit> {
        return try {
            if (!SecurityUtils.verifySecret(password, user.passwordSalt, user.passwordHash)) {
                return Result.failure(IllegalArgumentException("Password verification failed."))
            }
            logAction(
                user.id,
                user.fullName,
                "DELETION_REQUEST",
                "Account deletion requested by ${user.email ?: user.phone ?: user.fullName}. Reason: ${reason.trim().ifBlank { "No reason provided" }}",
                true
            )
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = user.id,
                    title = "Account Deletion Request Logged",
                    body = "Your account deletion request has been recorded for administrator review.",
                    type = "SYSTEM"
                )
            )
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteAccountImmediately(user: UserEntity, password: String): Result<Unit> {
        return try {
            if (user.role == UserRole.SUPER_ADMIN.name) {
                return Result.failure(IllegalStateException("Super Admin account cannot be self-deleted here."))
            }
            if (!SecurityUtils.verifySecret(password, user.passwordSalt, user.passwordHash)) {
                return Result.failure(IllegalArgumentException("Password verification failed."))
            }
            dao.deleteAllBookmarksForUser(user.id)
            dao.deleteHistoryForUser(user.id)
            dao.deleteReadingProgressForUser(user.id)
            dao.deleteCompletionsForUser(user.id)
            dao.deleteStudentUploadsForUser(user.id)
            dao.deleteAttemptsForUser(user.id)
            dao.deleteExamSessionsForUser(user.id)
            dao.deleteNotificationsForUser(user.id)
            dao.deleteAchievementsForUser(user.id)
            dao.deleteCertificatesForUser(user.id)
            dao.deleteProfileChangeRequestsForUser(user.id)
            dao.deleteProfileChangeLogsForUser(user.id)
            dao.deleteUserById(user.id)
            logAction(user.id, user.fullName, "ACCOUNT_DELETED", "Student deleted their account and all private data.", false)
            prefs.setAuthSession(null, null)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun requestAccountDeletionReviewWithOtp(
        user: UserEntity,
        challengeId: String,
        otp: String,
        reason: String,
        language: AppLanguage
    ): Result<Unit> {
        val strings = authStringsFor(language)
        return try {
            val phone = user.phone?.let { SecurityUtils.normalizePhone(it) }.orEmpty()
            val otpCheck = verifyOtpChallenge(challengeId, phone, OtpPurpose.ACCOUNT_ACTION, otp, language)
            if (otpCheck.isFailure) {
                return Result.failure(otpCheck.exceptionOrNull() ?: IllegalArgumentException(strings.errOtpFailed))
            }
            logAction(
                user.id,
                user.fullName,
                "DELETION_REQUEST",
                "Account deletion requested by ${user.studentId.ifBlank { user.fullName }}. Reason: ${reason.trim().ifBlank { "No reason provided" }}",
                true
            )
            dao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = user.id,
                    title = "Account Deletion Request Logged",
                    body = "Your account deletion request has been recorded for administrator review.",
                    type = "SYSTEM"
                )
            )
            Result.success(Unit)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun deleteStudentAccountWithOtp(
        user: UserEntity,
        challengeId: String,
        otp: String,
        language: AppLanguage
    ): Result<Unit> {
        val strings = authStringsFor(language)
        return try {
            if (user.role == UserRole.SUPER_ADMIN.name) {
                return Result.failure(IllegalStateException("Super Admin account cannot be self-deleted here."))
            }
            val phone = user.phone?.let { SecurityUtils.normalizePhone(it) }.orEmpty()
            val otpCheck = verifyOtpChallenge(challengeId, phone, OtpPurpose.ACCOUNT_ACTION, otp, language)
            if (otpCheck.isFailure) {
                return Result.failure(otpCheck.exceptionOrNull() ?: IllegalArgumentException(strings.errOtpFailed))
            }
            dao.deleteAllBookmarksForUser(user.id)
            dao.deleteHistoryForUser(user.id)
            dao.deleteReadingProgressForUser(user.id)
            dao.deleteCompletionsForUser(user.id)
            dao.deleteStudentUploadsForUser(user.id)
            dao.deleteAttemptsForUser(user.id)
            dao.deleteExamSessionsForUser(user.id)
            dao.deleteNotificationsForUser(user.id)
            dao.deleteAchievementsForUser(user.id)
            dao.deleteCertificatesForUser(user.id)
            dao.deleteProfileChangeRequestsForUser(user.id)
            dao.deleteProfileChangeLogsForUser(user.id)
            dao.deleteUserById(user.id)
            logAction(user.id, user.fullName, "ACCOUNT_DELETED", "Student deleted their account via OTP verification.", false)
            prefs.setAuthSession(null, null)
            Result.success(Unit)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    // -------------------------------------------------------------------------
    // All-College & University Open Education Platform
    // -------------------------------------------------------------------------

    fun observeStates(): Flow<List<StateEntity>> = dao.observeStates()
    fun observeColleges(): Flow<List<CollegeEntity>> = dao.observeColleges()
    fun observeAcademicSessions(): Flow<List<AcademicSessionEntity>> = dao.observeAcademicSessions()
    fun observeInstitutionSuggestions(): Flow<List<InstitutionSuggestionEntity>> = dao.observeInstitutionSuggestions()

    suspend fun registerOpenStudent(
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
        parentUniversityName: String = ""
    ): Result<UserEntity> {
        return try {
            val cleanName = fullName.trim()
            val cleanEmail = email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
            val cleanPhone = phone?.let { SecurityUtils.normalizePhone(it) }?.takeIf { it.isNotBlank() }
            val cleanCustomUniv = customUniversityName.trim()
            val cleanCustomCollege = customCollegeName.trim()

            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException("Please enter your full name."))
            }
            if (cleanEmail == null && cleanPhone == null) {
                return Result.failure(IllegalArgumentException("Please enter a valid email address or mobile number."))
            }
            if (cleanEmail != null && !SecurityUtils.isValidEmail(cleanEmail)) {
                return Result.failure(IllegalArgumentException("Please enter a valid email address."))
            }
            if (com.example.data.cloud.isBlockedHelplineEmail(cleanEmail)) {
                return Result.failure(IllegalArgumentException("This Gmail (${com.example.data.cloud.HELPLINE_EMAIL}) is reserved for the EduNova® Helpline and cannot be used to register or log in."))
            }
            if (cleanPhone != null && !SecurityUtils.isValidPhone(cleanPhone)) {
                return Result.failure(IllegalArgumentException("Please enter a valid 10–15 digit mobile number."))
            }
            if (password.length < 6) {
                return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
            }
            if (stateId.isBlank()) {
                return Result.failure(IllegalArgumentException("Please select your State."))
            }
            if (universityId.isBlank() && cleanCustomUniv.length < 3) {
                return Result.failure(IllegalArgumentException("Please select your University or suggest a missing University."))
            }
            if (collegeId.isBlank() && cleanCustomCollege.length < 3 && cleanCustomUniv.length < 3) {
                return Result.failure(IllegalArgumentException("Please select your College or submit a missing College."))
            }
            if (courseId.isBlank()) {
                return Result.failure(IllegalArgumentException("Please select your Course."))
            }

            if (cleanEmail != null && dao.findUserByIdentifier(cleanEmail) != null) {
                return Result.failure(IllegalArgumentException("An account with this email address already exists."))
            }
            if (cleanPhone != null && dao.findUserByIdentifier(cleanPhone) != null) {
                return Result.failure(IllegalArgumentException("An account with this mobile number already exists."))
            }

            val hasPendingInstitution = cleanCustomUniv.isNotBlank() || cleanCustomCollege.isNotBlank()
            val now = System.currentTimeMillis()
            val salt = SecurityUtils.generateSalt()
            val sessionToken = SecurityUtils.generateSessionToken()
            val userId = "usr_${UUID.randomUUID().toString().take(10)}"
            val studentId = generateUniqueStudentId()
            val noteParts = buildList {
                if (cleanCustomUniv.isNotBlank()) add("University: $cleanCustomUniv")
                if (cleanCustomCollege.isNotBlank()) add("College: $cleanCustomCollege")
                if (customCity.trim().isNotBlank()) add("City: ${customCity.trim()}")
            }

            val user = UserEntity(
                id = userId,
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone,
                passwordHash = SecurityUtils.hashSecret(password, salt),
                passwordSalt = salt,
                recoveryQuestion = "Registered Email/Mobile",
                recoveryAnswerHash = SecurityUtils.hashSecret((cleanEmail ?: cleanPhone.orEmpty()).lowercase(), salt),
                role = UserRole.STUDENT.name,
                courseId = courseId,
                universityId = if (universityId.isNotBlank()) universityId else "pending_univ",
                semesterId = semesterId,
                preferredLanguage = language.code,
                isActive = true,
                createdAt = now,
                studentId = studentId,
                isPhoneVerified = false,
                registrationDate = now,
                lastLoginDate = now,
                accountStatus = "ACTIVE",
                activeSessionHash = SecurityUtils.hashSessionToken(sessionToken),
                sessionExpiresAt = now + SESSION_TTL_MS,
                subjectName = subjectSummaryName.trim(),
                stateId = stateId,
                collegeId = if (collegeId.isNotBlank()) collegeId else "pending_col",
                academicSessionId = academicSessionId,
                selectedSubjectIdsJson = com.example.domain.AcademicScopeHelper.toJsonStringArray(selectedSubjectIds),
                institutionStatus = if (hasPendingInstitution) "PENDING_VERIFICATION" else "VERIFIED",
                customInstitutionNote = noteParts.joinToString(" • ")
            )
            dao.insertUser(user)

            // Record missing University/College suggestion explicitly as PENDING_VERIFICATION
            if (cleanCustomUniv.isNotBlank()) {
                dao.insertInstitutionSuggestion(
                    InstitutionSuggestionEntity(
                        id = "isug_${UUID.randomUUID().toString().take(10)}",
                        suggestedByUserId = userId,
                        suggestedByName = cleanName,
                        type = "UNIVERSITY",
                        stateId = stateId,
                        stateName = stateName,
                        parentUniversityId = "",
                        parentUniversityName = "",
                        institutionName = cleanCustomUniv,
                        shortCode = cleanCustomUniv.take(8).uppercase().replace(Regex("[^A-Z0-9]"), ""),
                        city = customCity.trim(),
                        courseIdsCsv = courseId,
                        status = "PENDING_VERIFICATION",
                        createdAt = now
                    )
                )
            }
            if (cleanCustomCollege.isNotBlank()) {
                dao.insertInstitutionSuggestion(
                    InstitutionSuggestionEntity(
                        id = "isug_${UUID.randomUUID().toString().take(10)}",
                        suggestedByUserId = userId,
                        suggestedByName = cleanName,
                        type = "COLLEGE",
                        stateId = stateId,
                        stateName = stateName,
                        parentUniversityId = universityId,
                        parentUniversityName = parentUniversityName.ifBlank { cleanCustomUniv },
                        institutionName = cleanCustomCollege,
                        shortCode = cleanCustomCollege.take(8).uppercase().replace(Regex("[^A-Z0-9]"), ""),
                        city = customCity.trim(),
                        courseIdsCsv = courseId,
                        status = "PENDING_VERIFICATION",
                        createdAt = now
                    )
                )
            }

            prefs.setAuthSession(user.id, sessionToken)
            prefs.setLanguage(language)
            logAction(
                user.id,
                user.fullName,
                "AUTH",
                if (hasPendingInstitution) "Registered student account with pending institution verification." else "Registered new student account.",
                false
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitInstitutionSuggestion(
        user: UserEntity?,
        type: String,
        stateId: String,
        stateName: String,
        parentUniversityId: String,
        parentUniversityName: String,
        institutionName: String,
        shortCode: String,
        city: String,
        courseIdsCsv: String
    ): Result<InstitutionSuggestionEntity> {
        val cleanName = institutionName.trim()
        if (cleanName.length < 3) {
            return Result.failure(IllegalArgumentException("Please enter a valid institution name (at least 3 characters)."))
        }
        if (stateId.isBlank()) {
            return Result.failure(IllegalArgumentException("Please select the State."))
        }
        val normalizedType = if (type.equals("UNIVERSITY", ignoreCase = true)) "UNIVERSITY" else "COLLEGE"
        return try {
            val suggestion = InstitutionSuggestionEntity(
                id = "isug_${UUID.randomUUID().toString().take(10)}",
                suggestedByUserId = user?.id ?: "guest",
                suggestedByName = user?.fullName ?: "Prospective Student",
                type = normalizedType,
                stateId = stateId,
                stateName = stateName.trim(),
                parentUniversityId = parentUniversityId.trim(),
                parentUniversityName = parentUniversityName.trim(),
                institutionName = cleanName,
                shortCode = shortCode.trim().uppercase().take(10),
                city = city.trim(),
                courseIdsCsv = courseIdsCsv.trim(),
                status = "PENDING_VERIFICATION",
                createdAt = System.currentTimeMillis()
            )
            dao.insertInstitutionSuggestion(suggestion)
            if (user != null) {
                logAction(
                    user.id,
                    user.fullName,
                    "INSTITUTION_SUGGESTION",
                    "Submitted $normalizedType '$cleanName' for Admin verification.",
                    false
                )
            }
            Result.success(suggestion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reviewInstitutionSuggestion(
        admin: UserEntity,
        suggestionId: String,
        approve: Boolean,
        correctedName: String,
        adminNote: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) {
            return Result.failure(SecurityException("Super Admin required to verify institutions."))
        }
        return try {
            val sug = dao.getInstitutionSuggestionById(suggestionId)
                ?: return Result.failure(IllegalArgumentException("Suggestion record not found."))
            if (sug.status != "PENDING_VERIFICATION") {
                return Result.failure(IllegalStateException("Suggestion already reviewed (${sug.status})."))
            }
            val now = System.currentTimeMillis()
            val finalName = correctedName.trim().ifBlank { sug.institutionName }
            val cleanNote = adminNote.trim()
            if (approve) {
                val createdId: String
                if (sug.type == "UNIVERSITY") {
                    createdId = "univ_${UUID.randomUUID().toString().take(8)}"
                    val primaryCourse = com.example.domain.AcademicScopeHelper
                        .parseCsvIds(sug.courseIdsCsv)
                        .firstOrNull() ?: "course_ba"
                    dao.insertUniversity(
                        UniversityEntity(
                            id = createdId,
                            courseId = primaryCourse,
                            name = finalName,
                            shortCode = sug.shortCode.ifBlank { finalName.take(6).uppercase() },
                            city = sug.city.ifBlank { sug.stateName },
                            stateId = sug.stateId,
                            isVerified = true,
                            supportedCourseIdsCsv = sug.courseIdsCsv.ifBlank { "course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom" }
                        )
                    )
                    // Create starter 1st & 2nd semester shells so students can immediately browse
                    dao.insertSemester(SemesterEntity("sem_${createdId}_1", createdId, 1, "1st Semester"))
                    dao.insertSemester(SemesterEntity("sem_${createdId}_2", createdId, 2, "2nd Semester"))
                    dao.getUserById(sug.suggestedByUserId)?.let { stu ->
                        if (stu.universityId == "pending_univ" || stu.institutionStatus == "PENDING_VERIFICATION") {
                            dao.updateUser(
                                stu.copy(
                                    universityId = createdId,
                                    institutionStatus = "VERIFIED",
                                    customInstitutionNote = ""
                                )
                            )
                        }
                    }
                } else {
                    createdId = "col_${UUID.randomUUID().toString().take(8)}"
                    dao.insertCollege(
                        CollegeEntity(
                            id = createdId,
                            universityId = sug.parentUniversityId.ifBlank { "univ_cu_ba" },
                            stateId = sug.stateId,
                            name = finalName,
                            shortCode = sug.shortCode.ifBlank { finalName.take(6).uppercase() },
                            city = sug.city.ifBlank { sug.stateName },
                            supportedCourseIdsCsv = sug.courseIdsCsv.ifBlank { "course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom" },
                            isVerified = true,
                            createdAt = now
                        )
                    )
                    dao.getUserById(sug.suggestedByUserId)?.let { stu ->
                        if (stu.collegeId == "pending_col" || stu.institutionStatus == "PENDING_VERIFICATION") {
                            dao.updateUser(
                                stu.copy(
                                    collegeId = createdId,
                                    institutionStatus = "VERIFIED",
                                    customInstitutionNote = ""
                                )
                            )
                        }
                    }
                }
                dao.updateInstitutionSuggestion(
                    sug.copy(
                        status = "APPROVED",
                        correctedName = finalName,
                        adminNote = cleanNote,
                        reviewedAt = now,
                        reviewedByAdminId = admin.id
                    )
                )
                if (sug.suggestedByUserId != "guest") {
                    dao.insertNotification(
                        NotificationEntity(
                            id = "notif_${UUID.randomUUID().toString().take(8)}",
                            userId = sug.suggestedByUserId,
                            title = "Institution Verified",
                            body = "$finalName has been verified and added to EduNova®.",
                            type = "APPROVAL"
                        )
                    )
                }
                logAction(admin.id, admin.fullName, "INSTITUTION_VERIFY", "Approved ${sug.type}: $finalName", false)
            } else {
                dao.updateInstitutionSuggestion(
                    sug.copy(
                        status = "REJECTED",
                        correctedName = finalName,
                        adminNote = cleanNote.ifBlank { "Could not verify institution details." },
                        reviewedAt = now,
                        reviewedByAdminId = admin.id
                    )
                )
                if (sug.suggestedByUserId != "guest") {
                    dao.insertNotification(
                        NotificationEntity(
                            id = "notif_${UUID.randomUUID().toString().take(8)}",
                            userId = sug.suggestedByUserId,
                            title = "Institution Suggestion Declined",
                            body = cleanNote.ifBlank { "Please update your institution details from Profile." },
                            type = "APPROVAL"
                        )
                    )
                }
                logAction(admin.id, admin.fullName, "INSTITUTION_VERIFY", "Rejected ${sug.type}: ${sug.institutionName}", false)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStudentAcademicDetails(
        user: UserEntity,
        stateId: String,
        universityId: String,
        collegeId: String,
        courseId: String,
        academicSessionId: String,
        semesterId: String,
        selectedSubjectIds: List<String>,
        subjectSummaryName: String,
        preferredLanguage: AppLanguage
    ): Result<UserEntity> {
        return try {
            if (stateId.isBlank() || universityId.isBlank() || courseId.isBlank()) {
                return Result.failure(IllegalArgumentException("Please select State, University, and Course."))
            }
            val updated = user.copy(
                stateId = stateId,
                universityId = universityId,
                collegeId = collegeId,
                courseId = courseId,
                academicSessionId = academicSessionId,
                semesterId = semesterId,
                selectedSubjectIdsJson = com.example.domain.AcademicScopeHelper.toJsonStringArray(selectedSubjectIds),
                subjectName = subjectSummaryName.trim(),
                preferredLanguage = preferredLanguage.code,
                institutionStatus = if (collegeId == "pending_col" || universityId == "pending_univ") "PENDING_VERIFICATION" else "VERIFIED"
            )
            dao.updateUser(updated)
            prefs.setLanguage(preferredLanguage)
            recordProfileFieldChange(
                user.id,
                user.id,
                "Academic Details",
                "${user.courseId}/${user.universityId}/${user.semesterId}",
                "$courseId/$universityId/$semesterId",
                "IMMEDIATE"
            )
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addState(admin: UserEntity, code: String, name: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanName = name.trim()
        val cleanCode = code.trim().uppercase().take(4)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter a valid state name."))
        dao.insertState(StateEntity("state_${UUID.randomUUID().toString().take(8)}", cleanCode.ifBlank { cleanName.take(2).uppercase() }, cleanName, 50))
        logAction(admin.id, admin.fullName, "HIERARCHY", "Added state $cleanName.", false)
        return Result.success(Unit)
    }

    suspend fun deleteState(admin: UserEntity, stateId: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        dao.deleteState(stateId)
        return Result.success(Unit)
    }

    suspend fun addUniversityWithState(
        admin: UserEntity,
        stateId: String,
        courseId: String,
        name: String,
        shortCode: String,
        city: String,
        supportedCourseIdsCsv: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanName = name.trim()
        if (cleanName.length < 3) return Result.failure(IllegalArgumentException("Enter a valid university name."))
        if (stateId.isBlank()) return Result.failure(IllegalArgumentException("Select a state."))
        val id = "univ_${UUID.randomUUID().toString().take(8)}"
        dao.insertUniversity(
            UniversityEntity(
                id = id,
                courseId = courseId.ifBlank { "course_ba" },
                name = cleanName,
                shortCode = shortCode.trim().uppercase().ifBlank { cleanName.take(5).uppercase() },
                city = city.trim(),
                stateId = stateId,
                isVerified = true,
                supportedCourseIdsCsv = supportedCourseIdsCsv.ifBlank { "course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom" }
            )
        )
        dao.insertSemester(SemesterEntity("sem_${id}_1", id, 1, "1st Semester"))
        logAction(admin.id, admin.fullName, "HIERARCHY", "Added university $cleanName.", false)
        return Result.success(Unit)
    }

    suspend fun addCollege(
        admin: UserEntity,
        stateId: String,
        universityId: String,
        name: String,
        shortCode: String,
        city: String,
        supportedCourseIdsCsv: String
    ): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanName = name.trim()
        if (cleanName.length < 3) return Result.failure(IllegalArgumentException("Enter a valid college name."))
        if (stateId.isBlank() || universityId.isBlank()) return Result.failure(IllegalArgumentException("Select state and university."))
        dao.insertCollege(
            CollegeEntity(
                id = "col_${UUID.randomUUID().toString().take(8)}",
                universityId = universityId,
                stateId = stateId,
                name = cleanName,
                shortCode = shortCode.trim().uppercase().ifBlank { cleanName.take(5).uppercase() },
                city = city.trim(),
                supportedCourseIdsCsv = supportedCourseIdsCsv.ifBlank { "course_ba,course_bsc,course_bcom,course_bca,course_bsw,course_ma,course_msc,course_mcom" },
                isVerified = true
            )
        )
        logAction(admin.id, admin.fullName, "HIERARCHY", "Added college $cleanName.", false)
        return Result.success(Unit)
    }

    suspend fun deleteCollege(admin: UserEntity, collegeId: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        dao.deleteCollege(collegeId)
        return Result.success(Unit)
    }

    suspend fun addAcademicSession(admin: UserEntity, label: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanLabel = label.trim()
        if (cleanLabel.length < 4) return Result.failure(IllegalArgumentException("Enter a valid session (e.g., 2026-27)."))
        dao.insertAcademicSession(AcademicSessionEntity("sess_${UUID.randomUUID().toString().take(8)}", cleanLabel, true, 10))
        logAction(admin.id, admin.fullName, "HIERARCHY", "Added academic session $cleanLabel.", false)
        return Result.success(Unit)
    }

    suspend fun deleteAcademicSession(admin: UserEntity, sessionId: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        dao.deleteAcademicSession(sessionId)
        return Result.success(Unit)
    }

    suspend fun addCourseWithLevel(admin: UserEntity, code: String, name: String, description: String, level: String): Result<Unit> {
        if (admin.role != UserRole.SUPER_ADMIN.name) return Result.failure(SecurityException("Super Admin required."))
        val cleanCode = code.trim().uppercase()
        val cleanName = name.trim()
        if (cleanCode.isBlank() || cleanName.isBlank()) return Result.failure(IllegalArgumentException("Enter course code and full name."))
        dao.insertCourse(
            CourseEntity(
                id = "course_${cleanCode.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${UUID.randomUUID().toString().take(4)}",
                code = cleanCode,
                name = cleanName,
                description = description.trim().ifBlank { "$cleanName ($level) curriculum" },
                orderIndex = 20,
                level = if (level.equals("PG", ignoreCase = true)) "PG" else "UG"
            )
        )
        logAction(admin.id, admin.fullName, "HIERARCHY", "Added course $cleanCode ($level).", false)
        return Result.success(Unit)
    }
}

