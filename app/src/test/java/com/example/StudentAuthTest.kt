package com.example

import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.data.repository.ScholarRepository
import com.example.security.SecurityUtils
import com.example.util.authStringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class StudentAuthTest {

    @Test
    fun `first time student registration validates details, verifies OTP, creates unique ID and active session`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val otpResult = repo.requestStudentRegistrationOtp(
            fullName = "  Ananya   Sen  ",
            mobileNumber = "+91 98765 43210",
            rawDob = "15/08/2004",
            language = AppLanguage.ENGLISH
        )
        assertTrue(otpResult.isSuccess)
        val dispatch = otpResult.getOrThrow()
        assertEquals("9876543210", dispatch.normalizedPhone)
        assertEquals(6, dispatch.localVerificationCode.length)

        val regResult = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = dispatch.challengeId,
            otp = dispatch.localVerificationCode,
            fullName = "  Ananya   Sen  ",
            mobileNumber = "+91 98765 43210",
            rawDob = "15/08/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(regResult.isSuccess)
        val student = regResult.getOrThrow()
        assertEquals("Ananya Sen", student.fullName)
        assertEquals("9876543210", student.phone)
        assertEquals("15/08/2004", student.dateOfBirth)
        assertTrue(student.studentId.startsWith("BSC-"))
        assertTrue(student.isPhoneVerified)
        assertTrue(student.dobPrivate)
        assertEquals("ACTIVE", student.accountStatus)
        assertTrue(student.registrationDate > 0L)
        assertTrue(student.lastLoginDate >= student.registrationDate)

        val savedPrefs = prefs.preferencesFlow.first()
        assertEquals(student.id, savedPrefs.loggedInUserId)
        assertFalse(savedPrefs.sessionToken.isNullOrBlank())

        val restoredUser = repo.observeValidatedUser(student.id, savedPrefs.sessionToken).first()
        assertNotNull(restoredUser)
        assertEquals(student.studentId, restoredUser?.studentId)
    }

    @Test
    fun `wrong OTP and 5-attempt lockout prevent account creation and invalidates challenge`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val dispatch = repo.requestStudentRegistrationOtp(
            fullName = "Rohan Das",
            mobileNumber = "9123456789",
            rawDob = "02/03/2003",
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        val wrongOtp = if (dispatch.localVerificationCode == "000000") "111111" else "000000"
        repeat(4) {
            val fail = repo.verifyRegistrationOtpAndCreateStudent(
                challengeId = dispatch.challengeId,
                otp = wrongOtp,
                fullName = "Rohan Das",
                mobileNumber = "9123456789",
                rawDob = "02/03/2003",
                courseId = "course_ba",
                universityId = "univ_cu_ba",
                semesterId = "sem_cu_ba_1",
                language = AppLanguage.ENGLISH
            )
            assertTrue(fail.isFailure)
            assertEquals(authStringsFor(AppLanguage.ENGLISH).errOtpFailed, fail.exceptionOrNull()?.message)
        }

        val lockout = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = dispatch.challengeId,
            otp = wrongOtp,
            fullName = "Rohan Das",
            mobileNumber = "9123456789",
            rawDob = "02/03/2003",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(lockout.isFailure)
        assertEquals(authStringsFor(AppLanguage.ENGLISH).errOtpLocked, lockout.exceptionOrNull()?.message)

        // Even the real code must now fail after lockout
        val afterLockout = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = dispatch.challengeId,
            otp = dispatch.localVerificationCode,
            fullName = "Rohan Das",
            mobileNumber = "9123456789",
            rawDob = "02/03/2003",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(afterLockout.isFailure)
        assertNull(dao.findUserByPhone("9123456789"))
        assertNull(prefs.preferencesFlow.first().loggedInUserId)
    }

    @Test
    fun `expired OTP is rejected cleanly with friendly localized message`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val dispatch = repo.requestStudentRegistrationOtp(
            fullName = "Suman Roy",
            mobileNumber = "9988776655",
            rawDob = "21/11/2005",
            language = AppLanguage.BENGALI
        ).getOrThrow()

        val storedChallenge = dao.getOtpChallengeById(dispatch.challengeId)!!
        dao.updateOtpChallenge(storedChallenge.copy(expiresAt = System.currentTimeMillis() - 10_000L))

        val expired = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = dispatch.challengeId,
            otp = dispatch.localVerificationCode,
            fullName = "Suman Roy",
            mobileNumber = "9988776655",
            rawDob = "21/11/2005",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.BENGALI
        )
        assertTrue(expired.isFailure)
        assertEquals(authStringsFor(AppLanguage.BENGALI).errOtpExpired, expired.exceptionOrNull()?.message)
        assertNull(dao.findUserByPhone("9988776655"))
    }

    @Test
    fun `duplicate mobile registration is blocked without overwriting existing profile`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val firstOtp = repo.requestStudentRegistrationOtp(
            fullName = "Original Student",
            mobileNumber = "9000011111",
            rawDob = "10/05/2004",
            language = AppLanguage.ENGLISH
        ).getOrThrow()
        val created = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = firstOtp.challengeId,
            otp = firstOtp.localVerificationCode,
            fullName = "Original Student",
            mobileNumber = "9000011111",
            rawDob = "10/05/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        val duplicateAttempt = repo.requestStudentRegistrationOtp(
            fullName = "Duplicate Attempt",
            mobileNumber = "+91 9000011111",
            rawDob = "01/01/2002",
            language = AppLanguage.ENGLISH
        )
        assertTrue(duplicateAttempt.isFailure)
        assertEquals(
            authStringsFor(AppLanguage.ENGLISH).errMobileAlreadyRegistered,
            duplicateAttempt.exceptionOrNull()?.message
        )

        val stored = dao.getUserById(created.id)!!
        assertEquals("Original Student", stored.fullName)
        assertEquals("10/05/2004", stored.dateOfBirth)
        assertEquals(created.studentId, stored.studentId)
    }

    @Test
    fun `returning student logs in via OTP, preserves existing profile, rotates session token, and invalidates on logout`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val regOtp = repo.requestStudentRegistrationOtp(
            fullName = "Priya Mondal",
            mobileNumber = "9830012345",
            rawDob = "12/09/2003",
            language = AppLanguage.ENGLISH
        ).getOrThrow()
        val registered = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = regOtp.challengeId,
            otp = regOtp.localVerificationCode,
            fullName = "Priya Mondal",
            mobileNumber = "9830012345",
            rawDob = "12/09/2003",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        ).getOrThrow()
        val initialToken = prefs.preferencesFlow.first().sessionToken

        // Logout invalidates session in preferences and database
        repo.logout(registered.id)
        val afterLogoutPrefs = prefs.preferencesFlow.first()
        assertNull(afterLogoutPrefs.loggedInUserId)
        assertNull(afterLogoutPrefs.sessionToken)
        assertNull(repo.observeValidatedUser(registered.id, initialToken).first())

        // Returning student logs in again using only registered mobile number + OTP
        val loginOtp = repo.requestStudentLoginOtp("09830012345", AppLanguage.ENGLISH).getOrThrow()
        val loggedIn = repo.verifyStudentLoginOtp(
            challengeId = loginOtp.challengeId,
            otp = loginOtp.localVerificationCode,
            mobileNumber = "09830012345",
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        assertEquals(registered.id, loggedIn.id)
        assertEquals(registered.studentId, loggedIn.studentId)
        assertEquals("Priya Mondal", loggedIn.fullName)
        assertEquals("12/09/2003", loggedIn.dateOfBirth)
        assertEquals(registered.registrationDate, loggedIn.registrationDate)
        assertTrue(loggedIn.lastLoginDate >= registered.lastLoginDate)
        assertEquals(1, dao.observeAllUsers().first().size)

        val newToken = prefs.preferencesFlow.first().sessionToken
        assertNotNull(newToken)
        assertNotEquals(initialToken, newToken)
        // Old token must fail validation, new token succeeds
        assertNull(repo.observeValidatedUser(loggedIn.id, initialToken).first())
        assertNull(repo.observeValidatedUser(loggedIn.id, "tampered-token").first())
        assertNotNull(repo.observeValidatedUser(loggedIn.id, newToken).first())
    }

    @Test
    fun `secure profile edit requires OTP verification and preserves studentId and registrationDate`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val regOtp = repo.requestStudentRegistrationOtp(
            fullName = "Arjun Halder",
            mobileNumber = "9748011223",
            rawDob = "05/04/2004",
            language = AppLanguage.ENGLISH
        ).getOrThrow()
        val student = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = regOtp.challengeId,
            otp = regOtp.localVerificationCode,
            fullName = "Arjun Halder",
            mobileNumber = "9748011223",
            rawDob = "05/04/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        val editOtp = repo.requestProfileUpdateOtp(
            user = student,
            newFullName = "Arjun K. Halder",
            newPhone = "9748099887",
            newDob = "06/04/2004",
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        // Wrong OTP fails profile edit
        val badEdit = repo.verifyAndApplyProfileUpdate(
            user = student,
            challengeId = editOtp.challengeId,
            otp = "000001",
            newFullName = "Arjun K. Halder",
            newPhone = "9748099887",
            newDob = "06/04/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(badEdit.isFailure)

        val goodEdit = repo.verifyAndApplyProfileUpdate(
            user = student,
            challengeId = editOtp.challengeId,
            otp = editOtp.localVerificationCode,
            newFullName = "Arjun K. Halder",
            newPhone = "9748099887",
            newDob = "06/04/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(goodEdit.isSuccess)
        val updated = goodEdit.getOrThrow()
        assertEquals(student.studentId, updated.studentId)
        assertEquals(student.registrationDate, updated.registrationDate)
        assertEquals("Arjun K. Halder", updated.fullName)
        assertEquals("9748099887", updated.phone)
        assertEquals("06/04/2004", updated.dateOfBirth)
    }

    @Test
    fun `dob validation, phone normalization, masking, and three-language friendly error messages work`() {
        assertEquals("9876543210", SecurityUtils.normalizePhone("+91 98765-43210"))
        assertEquals("9876543210", SecurityUtils.normalizePhone("09876543210"))
        assertTrue(SecurityUtils.isValidPhone("9876543210"))
        assertFalse(SecurityUtils.isValidPhone("12345"))

        assertEquals("15/08/2004", SecurityUtils.parseAndValidateDob("15/08/2004"))
        assertEquals("05/04/2003", SecurityUtils.parseAndValidateDob("5/4/2003"))
        assertNull(SecurityUtils.parseAndValidateDob("31/02/2004")) // invalid calendar day
        assertNull(SecurityUtils.parseAndValidateDob("01/01/2025")) // too young (< 12)
        assertNull(SecurityUtils.parseAndValidateDob("01/01/1900")) // too old (> 100)

        assertEquals("••••••3210", SecurityUtils.maskPhone("9876543210"))
        assertEquals("•• / •• / ••••", SecurityUtils.maskDob("15/08/2004"))

        AppLanguage.entries.forEach { lang ->
            val s = authStringsFor(lang)
            assertTrue(s.continueToAppButton.isNotBlank())
            assertTrue(s.loginNowButton.isNotBlank())
            assertTrue(s.errEnterFullName.isNotBlank())
            assertTrue(s.errInvalidMobile.isNotBlank())
            assertTrue(s.errCheckDob.isNotBlank())
            assertTrue(s.errOtpFailed.isNotBlank())
            assertTrue(s.errAccountNotFound.isNotBlank())
            assertFalse(s.errUnexpected.contains("Exception", ignoreCase = true))
            assertFalse(s.errUnexpected.contains("SQL", ignoreCase = true))
        }
    }

    @Test
    fun `numeric input guard blocks single-touch double digits while allowing deliberate repeated digits and paste`() {
        val guard = com.example.util.NumericInputGuard(maxLength = 15)
        var state = androidx.compose.ui.text.input.TextFieldValue("")

        // Atomic double-commit ("9" arrives as "99" in one IME callback) -> collapses to "9"
        state = guard.sanitize(
            state,
            androidx.compose.ui.text.input.TextFieldValue("99", androidx.compose.ui.text.TextRange(2)),
            nowMs = 1000L
        )
        assertEquals("9", state.text)

        // Rapid echo ("98" then "988" 25ms later) -> ignores duplicate echo
        state = guard.sanitize(
            state,
            androidx.compose.ui.text.input.TextFieldValue("98", androidx.compose.ui.text.TextRange(2)),
            nowMs = 1200L
        )
        assertEquals("98", state.text)
        state = guard.sanitize(
            state,
            androidx.compose.ui.text.input.TextFieldValue("988", androidx.compose.ui.text.TextRange(3)),
            nowMs = 1225L
        )
        assertEquals("98", state.text)

        // Deliberate second tap after 180ms (e.g. typing 988...) -> allowed!
        state = guard.sanitize(
            state,
            androidx.compose.ui.text.input.TextFieldValue("988", androidx.compose.ui.text.TextRange(3)),
            nowMs = 1405L
        )
        assertEquals("988", state.text)

        // Backspace deletion -> allowed and resets dedupe window
        state = guard.sanitize(
            state,
            androidx.compose.ui.text.input.TextFieldValue("98", androidx.compose.ui.text.TextRange(2)),
            nowMs = 1420L
        )
        assertEquals("98", state.text)

        // Pasting full 10-digit number -> allowed cleanly
        state = guard.sanitize(
            androidx.compose.ui.text.input.TextFieldValue(""),
            androidx.compose.ui.text.input.TextFieldValue("+91 98765 43210", androidx.compose.ui.text.TextRange(15)),
            nowMs = 1600L
        )
        assertEquals("919876543210", state.text)
    }

    @Test
    fun `student profile editing enforces self-only guard, OTP for mobile change, admin approval for protected fields, and audit logs`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val regOtp = repo.requestStudentRegistrationOtp(
            fullName = "Sayan Das",
            mobileNumber = "9831100222",
            rawDob = "10/06/2004",
            language = AppLanguage.ENGLISH
        ).getOrThrow()
        val student = repo.verifyRegistrationOtpAndCreateStudent(
            challengeId = regOtp.challengeId,
            otp = regOtp.localVerificationCode,
            fullName = "Sayan Das",
            mobileNumber = "9831100222",
            rawDob = "10/06/2004",
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        val otherStudent = student.copy(id = "other_stu", studentId = "BSC-999999", phone = "9831100999")
        dao.insertUser(otherStudent)

        val admin = UserEntity(
            id = "admin_1",
            fullName = "Super Admin",
            email = "admin@envs.edu",
            phone = null,
            role = UserRole.SUPER_ADMIN.name,
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            preferredLanguage = AppLanguage.ENGLISH.code,
            studentId = "ADMIN-1",
            isActive = true,
            accountStatus = "ACTIVE"
        )
        dao.insertUser(admin)

        // 1. Self-only guard rejects another student trying to edit student's profile
        val hijacked = repo.applySelfStudentProfileChanges(
            actorUser = otherStudent,
            targetUserId = student.id,
            newFullName = "Hijacked Name",
            newDob = "10/06/2004",
            newPhone = "9831100222",
            newSubjectName = "Philosophy",
            newStudentId = student.studentId,
            newSubjectCode = "",
            newCourseId = "course_ba",
            newUniversityId = "univ_cu_ba",
            newSemesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(hijacked.isFailure)
        assertTrue(hijacked.exceptionOrNull() is SecurityException)

        // 2. Immediate update for normal fields (Full Name, DOB, Subject Name) + audit logs
        val normalUpdate = repo.applySelfStudentProfileChanges(
            actorUser = student,
            targetUserId = student.id,
            newFullName = "Sayan K. Das",
            newDob = "11/06/2004",
            newPhone = "9831100222",
            newSubjectName = "Philosophy",
            newStudentId = student.studentId,
            newSubjectCode = "",
            newCourseId = "course_ba",
            newUniversityId = "univ_cu_ba",
            newSemesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        ).getOrThrow()
        assertEquals("Sayan K. Das", normalUpdate.updatedUser.fullName)
        assertEquals("11/06/2004", normalUpdate.updatedUser.dateOfBirth)
        assertEquals("Philosophy", normalUpdate.updatedUser.subjectName)
        assertTrue(normalUpdate.pendingProtectedFields.isEmpty())
        assertEquals(listOf("Full Name", "Date of Birth", "Subject Name"), normalUpdate.appliedFields)

        // 3. Mobile number change requires OTP verification
        val missingOtpPhoneChange = repo.applySelfStudentProfileChanges(
            actorUser = normalUpdate.updatedUser,
            targetUserId = student.id,
            newFullName = "Sayan K. Das",
            newDob = "11/06/2004",
            newPhone = "9831188777",
            newSubjectName = "Philosophy",
            newStudentId = student.studentId,
            newSubjectCode = "",
            newCourseId = "course_ba",
            newUniversityId = "univ_cu_ba",
            newSemesterId = "sem_cu_ba_1",
            language = AppLanguage.ENGLISH
        )
        assertTrue(missingOtpPhoneChange.isFailure)

        val phoneOtp = repo.requestMobileChangeOtp(normalUpdate.updatedUser, student.id, "9831188777", AppLanguage.ENGLISH).getOrThrow()
        val verifiedPhoneAndProtected = repo.applySelfStudentProfileChanges(
            actorUser = normalUpdate.updatedUser,
            targetUserId = student.id,
            newFullName = "Sayan K. Das",
            newDob = "11/06/2004",
            newPhone = "9831188777",
            newSubjectName = "Philosophy",
            newStudentId = "BSC-2026999",
            newSubjectCode = "CC-1",
            newCourseId = "course_bsc",
            newUniversityId = "univ_cu_ba",
            newSemesterId = "sem_cu_ba_2",
            reasonForProtectedChanges = "Stream transfer approved by office",
            mobileOtpChallengeId = phoneOtp.challengeId,
            mobileOtpCode = phoneOtp.localVerificationCode,
            language = AppLanguage.ENGLISH
        ).getOrThrow()

        // Mobile and academic details apply immediately with audit logs (no admin approval block)
        assertEquals("9831188777", verifiedPhoneAndProtected.updatedUser.phone)
        assertEquals("BSC-2026999", verifiedPhoneAndProtected.updatedUser.studentId)
        assertEquals("CC-1", verifiedPhoneAndProtected.updatedUser.subjectCode)
        assertEquals("course_bsc", verifiedPhoneAndProtected.updatedUser.courseId)
        assertEquals("sem_cu_ba_2", verifiedPhoneAndProtected.updatedUser.semesterId)
        assertTrue(verifiedPhoneAndProtected.pendingProtectedFields.isEmpty())

        val finalStudent = dao.getUserById(student.id)!!
        assertEquals("BSC-2026999", finalStudent.studentId)
        assertEquals("CC-1", finalStudent.subjectCode)
        assertEquals("course_bsc", finalStudent.courseId)
        assertEquals("sem_cu_ba_2", finalStudent.semesterId)

        val logs = dao.observeProfileChangeLogsForUser(student.id).first()
        assertTrue(logs.any { it.changedField == "Mobile Number" && it.verificationType == "OTP_VERIFIED" })
        assertTrue(logs.any { it.changedField == "Student ID" && it.verificationType == "IMMEDIATE" })
        assertTrue(logs.any { it.changedField == "Subject Code" && it.verificationType == "IMMEDIATE" })
    }

    @Test
    fun `unassigned PDF staging and Super Admin assignment preserves exact original filename and content`() = runBlocking {
        val dao = AuthFakeDao()
        val prefs = AuthFakePreferences()
        val repo = ScholarRepository(dao, prefs)

        val admin = UserEntity(
            id = "admin_1",
            fullName = "Super Admin",
            email = "admin@envs.edu",
            phone = null,
            role = UserRole.SUPER_ADMIN.name,
            courseId = "course_ba",
            universityId = "univ_cu_ba",
            semesterId = "sem_cu_ba_1",
            preferredLanguage = AppLanguage.ENGLISH.code,
            studentId = "ADMIN-1",
            isActive = true,
            accountStatus = "ACTIVE"
        )
        dao.insertUser(admin)

        val staged = repo.queueUnassignedPdf(
            actor = admin,
            fileName = "Geography_First_Year_All_Questions_Answers_Bengali (1).pdf",
            displayTitle = "Geography_First_Year_All_Questions_Answers_Bengali (1)",
            localPath = "/data/user/0/com.example/files/pdfs/geo_original.pdf",
            pageCount = 14,
            note = "Needs confirmation before assigning to IDC 1 Chapter 1"
        ).getOrThrow()

        assertEquals("UNASSIGNED", staged.status)
        assertEquals("Geography_First_Year_All_Questions_Answers_Bengali (1).pdf", staged.fileName)

        val subject = SubjectEntity("sub_geo_idc1", "sem_cu_ba_1", "IDC 1", "IDC 1 (Geography)", "Bengali notes")
        val chapter = ChapterEntity("ch_geo_1", "sub_geo_idc1", 1, "মানচিত্র (Map)", "Overview")

        repo.adminAssignUnassignedPdf(
            admin = admin,
            unassignedId = staged.id,
            courseId = "course_ba",
            semesterId = "sem_cu_ba_1",
            subject = subject,
            chapter = chapter,
            publishNow = true
        ).getOrThrow()

        val updatedStaged = dao.getUnassignedPdfById(staged.id)!!
        assertEquals("ASSIGNED", updatedStaged.status)
        assertEquals("sub_geo_idc1", updatedStaged.assignedSubjectId)
        assertEquals("ch_geo_1", updatedStaged.assignedChapterId)

        val published = dao.observeApprovedMaterials().first()
        assertEquals(1, published.size)
        assertEquals("Geography_First_Year_All_Questions_Answers_Bengali (1).pdf", published.first().sourcePdfName)
        assertEquals("/data/user/0/com.example/files/pdfs/geo_original.pdf", published.first().sourcePdfPath)
        assertEquals("ch_geo_1", published.first().chapterId)
    }

    // --- Self-contained JVM Fakes ---

    private class AuthFakePreferences : AppPreferencesStore {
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

    private class AuthFakeDao : ScholarDao {
        private val users = MutableStateFlow<List<UserEntity>>(emptyList())
        private val otpChallenges = MutableStateFlow<List<OtpChallengeEntity>>(emptyList())
        private val logs = MutableStateFlow<List<SystemLogEntity>>(emptyList())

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

        // Unused DAO members for auth tests
        override fun observeCourses() = MutableStateFlow<List<CourseEntity>>(emptyList())
        override suspend fun insertCourse(course: CourseEntity) {}
        override suspend fun insertCourses(courses: List<CourseEntity>) {}
        override suspend fun deleteCourse(courseId: String) {}
        override fun observeUniversities() = MutableStateFlow<List<UniversityEntity>>(emptyList())
        override suspend fun insertUniversity(university: UniversityEntity) {}
        override suspend fun insertUniversities(universities: List<UniversityEntity>) {}
        override suspend fun deleteUniversity(universityId: String) {}
        override fun observeSemesters() = MutableStateFlow<List<SemesterEntity>>(emptyList())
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
        private val materials = MutableStateFlow<List<StudyMaterialEntity>>(emptyList())
        override fun observeApprovedMaterials() = materials.map { list -> list.filter { it.approvalStatus == "APPROVED" } }
        override fun observeAllMaterials() = materials
        override fun observePendingMaterials() = materials.map { list -> list.filter { it.approvalStatus == "PENDING" } }
        override suspend fun insertStudyMaterial(material: StudyMaterialEntity) {
            materials.update { it.filterNot { m -> m.id == material.id } + material }
        }
        override suspend fun insertStudyMaterials(materials: List<StudyMaterialEntity>) {
            materials.forEach { m -> this.materials.update { it.filterNot { x -> x.id == m.id } + m } }
        }
        override suspend fun updateStudyMaterial(material: StudyMaterialEntity) { insertStudyMaterial(material) }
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
        override suspend fun deleteUserById(userId: String) { users.update { it.filterNot { u -> u.id == userId } } }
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
