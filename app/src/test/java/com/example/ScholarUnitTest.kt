package com.example

import com.example.data.model.AppLanguage
import com.example.security.SecurityUtils
import com.example.util.BrandConstants
import com.example.util.privacyStringsFor
import com.example.util.stringsFor
import org.junit.Assert.*
import org.junit.Test

class ScholarUnitTest {

    @Test
    fun `password hashing verifies matching secret and rejects wrong secret`() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashSecret("StudyPass123", salt)
        assertTrue(SecurityUtils.verifySecret("StudyPass123", salt, hash))
        assertFalse(SecurityUtils.verifySecret("WrongPass", salt, hash))
    }

    @Test
    fun `email phone and filename sanitization validation works`() {
        assertTrue(SecurityUtils.isValidEmail("student@gmail.com"))
        assertFalse(SecurityUtils.isValidEmail("invalid-email"))
        assertTrue(SecurityUtils.isValidPhone("9876543210"))
        assertFalse(SecurityUtils.isValidPhone("12345"))
        assertEquals("lecture_notes_1.pdf", SecurityUtils.sanitizeFileName("../dir/lecture notes 1.pdf"))
    }

    @Test
    fun `all three languages provide complete non-blank localization strings`() {
        assertEquals("Smart Learning Platform", stringsFor(AppLanguage.ENGLISH).tagline)
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertEquals("ENVS / AEC®", s.appName)
            assertTrue(s.tagline.isNotBlank())
            assertTrue(s.navHome.isNotBlank())
            assertTrue(s.navStudy.isNotBlank())
            assertTrue(s.navMockTest.isNotBlank())
            assertTrue(s.navHistory.isNotBlank())
            assertTrue(s.navProfile.isNotBlank())
            assertTrue(s.continueLearning.isNotBlank())
            assertTrue(s.pendingApprovalTitle.isNotBlank())
        }
    }

    @Test
    fun `privacy page strings cover all guidelines and controls in three languages`() {
        AppLanguage.entries.forEach { lang ->
            val p = privacyStringsFor(lang)
            assertTrue(p.pageTitle.isNotBlank())
            assertEquals("TRUST & PRIVACY GUIDELINES", p.guidelinesHeader)
            assertEquals(4, p.studentPrivacyPoints.size)
            assertEquals(4, p.accountSecurityPoints.size)
            assertEquals(4, p.studyDataPoints.size)
            assertEquals(4, p.aiGuidelinesPoints.size)
            assertEquals(3, p.uploadGuidelinesPoints.size)
            assertTrue(p.importantNoticeBody.contains("ENVS / AEC®"))
            assertTrue(p.ctrlPrivacyPolicyTitle.isNotBlank())
            assertTrue(p.ctrlDeleteAccountTitle.isNotBlank())
            assertTrue(p.ctrlContactSupportTitle.isNotBlank())
        }
    }

    @Test
    fun `exact all-college branding constants and non-endorsement notice match requirements`() {
        assertEquals("ALL COLLEGE & UNIVERSITY LEARNING PLATFORM", BrandConstants.COLLEGE_NAME)
        assertEquals("ENVS / AEC®", BrandConstants.PLATFORM_TITLE)
        assertEquals("Learn • Practice • Achieve", BrandConstants.MOTTO)
        assertEquals("Smart Learning Platform", BrandConstants.PLATFORM_SUBTITLE)
        assertEquals("ENVS / AEC® – All College & University Learning Platform", BrandConstants.LOGO_CONTENT_DESC)
        assertTrue(BrandConstants.DISCLAIMER_TEXT.contains("do not constitute an official college website or institutional endorsement"))
    }

    @Test
    fun `pyq notice achievement and certificate entities preserve metadata`() {
        val pyq = com.example.data.local.PreviousYearPaperEntity(
            id = "pyq_1",
            courseId = "course_ba",
            semesterId = "sem_1",
            subjectId = "sub_envs_101",
            year = 2025,
            title = "ENVS 2025",
            examType = "SEMESTER_EXAM",
            language = "bn",
            questionPaperText = "Q1",
            answerKeyText = "A1"
        )
        assertEquals(2025, pyq.year)
        assertEquals("bn", pyq.language)

        val notice = com.example.data.local.CollegeNoticeEntity(
            id = "n_1",
            title = "Exam Routine",
            category = "EXAM_ROUTINE",
            summary = "Summary",
            body = "Full body",
            isPinned = true
        )
        assertTrue(notice.isPinned)
        assertEquals("EXAM_ROUTINE", notice.category)

        val cert = com.example.data.local.StudentCertificateEntity(
            id = "cert_1",
            userId = "usr_1",
            studentName = "Rahul Gazi",
            title = "ENVS Mock Test",
            category = "MOCK_TEST",
            referenceId = "test_1",
            scoreSummary = "18/20 (90%)",
            xpEarned = 100
        )
        assertEquals(100, cert.xpEarned)
        assertEquals("MOCK_TEST", cert.category)
    }
}
