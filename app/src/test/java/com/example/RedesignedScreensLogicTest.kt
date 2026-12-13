package com.example

import com.example.data.local.*
import com.example.data.model.ActivityActionType
import com.example.ui.AcademicCatalogState
import com.example.ui.StudentPrivateState
import com.example.ui.screens.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedesignedScreensLogicTest {

    @Test
    fun appPreferences_pdfDownloadsDisabledByDefault() {
        val prefs = AppPreferences()
        assertFalse(prefs.allowPdfDownloads)
        assertTrue(prefs.privateUploadsByDefault)
    }

    @Test
    fun buildUnifiedHistoryItems_combinesStudyTestRankAndValidCertificates() {
        val now = 1_760_000_000_000L
        val catalog = AcademicCatalogState(
            subjects = listOf(
                SubjectEntity("sub_phil", "sem_1", "CC-1", "Philosophy", "Ethics"),
                SubjectEntity("sub_beng", "sem_1", "CC-2", "Bengali", "Literature")
            )
        )
        val student = StudentPrivateState(
            readingProgress = listOf(
                ReadingProgressEntity(
                    id = "u1_ch1",
                    userId = "u1",
                    chapterId = "ch_1",
                    subjectId = "sub_phil",
                    chapterTitle = "Chapter 1",
                    subjectName = "Philosophy",
                    lastSectionIndex = 2,
                    progressPercent = 75,
                    lastReadAt = now - 60_000L
                )
            ),
            history = listOf(
                HistoryEventEntity(
                    id = "h1",
                    userId = "u1",
                    subjectId = "sub_phil",
                    subjectName = "Philosophy",
                    chapterId = "ch_1",
                    chapterTitle = "Chapter 1",
                    actionType = ActivityActionType.OPENED_CHAPTER.name,
                    detailTitle = "Philosophy - Chapter 1",
                    timestamp = now - 2 * 3_600_000L
                ),
                HistoryEventEntity(
                    id = "h_test_done",
                    userId = "u1",
                    subjectId = "sub_phil",
                    subjectName = "Philosophy",
                    chapterId = "test_1",
                    chapterTitle = "Philosophy",
                    actionType = ActivityActionType.COMPLETED_TEST.name,
                    detailTitle = "Completed Mock Test",
                    timestamp = now - 3 * 3_600_000L
                )
            ),
            attempts = listOf(
                MockTestAttemptEntity(
                    id = "att_u1",
                    userId = "u1",
                    testId = "test_1",
                    testTitle = "Philosophy Unit Test",
                    subjectId = "sub_phil",
                    mode = "TIMED_EXAM",
                    score = 80,
                    totalMarks = 100,
                    correctCount = 16,
                    totalQuestions = 20,
                    durationSeconds = 300,
                    answersJson = "{}",
                    startedAt = now - 4 * 3_600_000L,
                    completedAt = now - 3 * 3_600_000L,
                    isVerified = true
                )
            ),
            certificates = listOf(
                StudentCertificateEntity(
                    id = "CERT-VALID-1",
                    userId = "u1",
                    studentName = "Rahul Gazi",
                    title = "Philosophy Honors Certificate",
                    category = "MOCK_TEST",
                    referenceId = "test_1",
                    scoreSummary = "80% • Rank #2",
                    xpEarned = 150,
                    issuedAt = now - 86_400_000L,
                    subjectName = "Philosophy",
                    status = "VALID"
                ),
                StudentCertificateEntity(
                    id = "CERT-REVOKED-2",
                    userId = "u1",
                    studentName = "Rahul Gazi",
                    title = "Revoked Certificate",
                    category = "MOCK_TEST",
                    referenceId = "test_2",
                    scoreSummary = "40%",
                    xpEarned = 0,
                    issuedAt = now - 2 * 86_400_000L,
                    subjectName = "Bengali",
                    status = "REVOKED"
                )
            )
        )

        val peerAttempt = MockTestAttemptEntity(
            id = "att_u2",
            userId = "u2",
            testId = "test_1",
            testTitle = "Philosophy Unit Test",
            subjectId = "sub_phil",
            mode = "TIMED_EXAM",
            score = 95,
            totalMarks = 100,
            correctCount = 19,
            totalQuestions = 20,
            durationSeconds = 250,
            answersJson = "{}",
            startedAt = now - 5 * 3_600_000L,
            completedAt = now - 4 * 3_600_000L,
            isVerified = true
        )

        val items = buildUnifiedHistoryItems(
            catalog = catalog,
            student = student,
            allVerifiedAttempts = listOf(peerAttempt, student.attempts.first()),
            nowMillis = now
        )

        assertEquals(4, items.size)
        // Sorted chronologically descending
        assertEquals(UnifiedHistoryKind.STUDY, items[0].kind)
        assertEquals(75, items[0].progressPercent)

        assertEquals(UnifiedHistoryKind.TEST, items[1].kind)
        assertEquals(2, items[1].rank) // Peer scored 95, u1 scored 80 -> live rank #2
        assertTrue(items[1].metaLine.contains("Rank: #2"))

        assertEquals(UnifiedHistoryKind.CERTIFICATE, items[2].kind)
        assertTrue(items[2].isCertificateValid)

        assertEquals(UnifiedHistoryKind.CERTIFICATE, items[3].kind)
        assertFalse(items[3].isCertificateValid)
    }

    @Test
    fun filterUnifiedHistoryItems_filtersSegmentsSearchDatesAndSubjects() {
        val now = 1_760_000_000_000L
        val startOfToday = now - 4 * 3_600_000L
        val sevenDaysAgo = now - 7L * 86_400_000L
        val items = listOf(
            UnifiedHistoryItem(
                key = "s1",
                kind = UnifiedHistoryKind.STUDY,
                title = "Philosophy - Chapter 1",
                subtitle = "Philosophy",
                metaLine = "2 hours ago",
                subjectId = "sub_phil",
                subjectName = "Philosophy",
                timestamp = now - 2 * 3_600_000L
            ),
            UnifiedHistoryItem(
                key = "t1",
                kind = UnifiedHistoryKind.TEST,
                title = "Mock Test - Bengali",
                subtitle = "Bengali",
                metaLine = "Score: 9/10 (90%)",
                subjectId = "sub_beng",
                subjectName = "Bengali",
                attemptId = "att_1",
                timestamp = now - 2 * 86_400_000L
            ),
            UnifiedHistoryItem(
                key = "c1",
                kind = UnifiedHistoryKind.CERTIFICATE,
                title = "Certificate Earned",
                subtitle = "ENVS Merit",
                metaLine = "Issued",
                subjectId = "sub_envs",
                subjectName = "ENVS",
                certificateId = "CERT-99",
                isCertificateValid = true,
                timestamp = now - 10 * 86_400_000L
            )
        )

        assertEquals(
            1,
            filterUnifiedHistoryItems(
                items, HistorySegment.TEST, HistoryDateFilter.ALL, null, "", startOfToday, sevenDaysAgo
            ).size
        )
        assertEquals(
            1,
            filterUnifiedHistoryItems(
                items, HistorySegment.CERTIFICATE, HistoryDateFilter.ALL, null, "CERT-99", startOfToday, sevenDaysAgo
            ).size
        )
        assertEquals(
            1,
            filterUnifiedHistoryItems(
                items, HistorySegment.ALL, HistoryDateFilter.TODAY, null, "", startOfToday, sevenDaysAgo
            ).size
        )
        assertEquals(
            2,
            filterUnifiedHistoryItems(
                items, HistorySegment.ALL, HistoryDateFilter.LAST_7_DAYS, null, "", startOfToday, sevenDaysAgo
            ).size
        )
        assertEquals(
            1,
            filterUnifiedHistoryItems(
                items, HistorySegment.ALL, HistoryDateFilter.ALL, "sub_beng", "", startOfToday, sevenDaysAgo
            ).size
        )
    }
}
