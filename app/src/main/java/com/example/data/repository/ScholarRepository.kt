package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.ActivityActionType
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.domain.CertificateEngine
import com.example.domain.CertificateVerificationResult
import com.example.security.SecurityUtils
import com.example.util.authStringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class OtpDispatch(
    val challengeId: String,
    val normalizedPhone: String,
    val maskedPhone: String,
    val expiresAt: Long,
    val expiresInSeconds: Int,
    val localVerificationCode: String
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
    private val prefs: AppPreferencesStore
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
            logAction(user.id, user.fullName, "AUTH", "Registered verified student account ($studentId).", false)
            Result.success(user)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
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
            logAction(user.id, cleanName, "SECURITY", "Student completed OTP-verified profile update.", false)
            Result.success(updated)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }

    suspend fun setDobPrivacy(user: UserEntity, dobPrivate: Boolean): Result<UserEntity> {
        return try {
            val updated = user.copy(dobPrivate = dobPrivate)
            dao.updateUser(updated)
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
            val updated = user.copy(
                fullName = fullName.trim().ifBlank { user.fullName },
                courseId = courseId,
                universityId = universityId,
                semesterId = semesterId,
                preferredLanguage = language.code
            )
            dao.updateUser(updated)
            prefs.setLanguage(language)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserAvatar(user: UserEntity, avatarPath: String?): Result<UserEntity> {
        return try {
            val updated = user.copy(avatarPath = avatarPath)
            dao.updateUser(updated)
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
                        description = "Completed your first syllabus chapter on ENVS / AEC®.",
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
        return try {
            dao.insertMockTest(test)
            logAction(admin.id, admin.fullName, "MOCK_TEST", "Created mock test '${test.title}'.", false)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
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
                return Result.failure(IllegalStateException("Already displaying the default Bankim Sardar College crest."))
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
            logAction(admin.id, admin.fullName, "BRANDING", "Restored built-in Bankim Sardar College crest.", false)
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
            dao.deleteUserById(user.id)
            logAction(user.id, user.fullName, "ACCOUNT_DELETED", "Student deleted their account via OTP verification.", false)
            prefs.setAuthSession(null, null)
            Result.success(Unit)
        } catch (_: Exception) {
            Result.failure(IllegalStateException(strings.errUnexpected))
        }
    }
}
