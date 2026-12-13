package com.example

import com.example.data.local.ChapterCompletionEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.CollegeNoticeEntity
import com.example.data.local.HistoryEventEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.ui.screens.buildHomeRecentActivities
import com.example.ui.screens.computeChapterCompletionSummary
import com.example.ui.screens.formatRelativeActivityTime
import com.example.ui.screens.selectLatestHomeNotice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeDashboardLogicTest {

    @Test
    fun completionSummary_handlesEmptyPartialAndDuplicateChapters() {
        val empty = computeChapterCompletionSummary(emptyList(), emptyList())
        assertEquals(0, empty.completedChapters)
        assertEquals(0, empty.totalChapters)
        assertEquals(0, empty.completionPercent)

        val chapters = (1..8).map { idx ->
            ChapterEntity(
                id = "ch_$idx",
                subjectId = "sub_1",
                number = idx,
                title = "Chapter $idx",
                overview = "Overview $idx"
            )
        }
        val completions = listOf(
            ChapterCompletionEntity("c1", "u1", "ch_1", "sub_1"),
            ChapterCompletionEntity("c2", "u1", "ch_1", "sub_1"), // duplicate ignored
            ChapterCompletionEntity("c3", "u1", "ch_2", "sub_1"),
            ChapterCompletionEntity("c4", "u1", "ch_3", "sub_1"),
            ChapterCompletionEntity("c5", "u1", "ch_4", "sub_1"),
            ChapterCompletionEntity("c6", "u1", "ch_5", "sub_1"),
            ChapterCompletionEntity("c7", "u1", "ch_6", "sub_1"),
            ChapterCompletionEntity("c8", "u1", "ch_deleted", "sub_1") // non-approved ignored
        )

        val summary = computeChapterCompletionSummary(chapters, completions)
        assertEquals(6, summary.completedChapters)
        assertEquals(8, summary.totalChapters)
        assertEquals(75, summary.completionPercent)
    }

    @Test
    fun formatRelativeActivityTime_formatsExpectedBuckets() {
        val now = 1_750_000_000_000L
        assertEquals("Just now", formatRelativeActivityTime(now - 20_000L, now))
        assertEquals("15m ago", formatRelativeActivityTime(now - 15 * 60_000L, now))
        assertEquals("1 hour ago", formatRelativeActivityTime(now - 3_600_000L, now))
        assertEquals("2 hours ago", formatRelativeActivityTime(now - 2 * 3_600_000L, now))
        assertEquals("1 day ago", formatRelativeActivityTime(now - 86_400_000L, now))
        assertEquals("4 days ago", formatRelativeActivityTime(now - 4 * 86_400_000L, now))
    }

    @Test
    fun selectLatestHomeNotice_prefersPinnedThenNewest() {
        assertNull(selectLatestHomeNotice(emptyList()))

        val olderPinned = CollegeNoticeEntity(
            id = "n1",
            title = "Pinned Notice",
            category = "EXAM_ROUTINE",
            summary = "Routine details",
            body = "Full body",
            isPinned = true,
            publishedAt = 1000L
        )
        val newerUnpinned = CollegeNoticeEntity(
            id = "n2",
            title = "Unpinned Notice",
            category = "ANNOUNCEMENT",
            summary = "General update",
            body = "Body",
            isPinned = false,
            publishedAt = 5000L
        )
        val selected = selectLatestHomeNotice(listOf(newerUnpinned, olderPinned))
        assertEquals("n1", selected?.id)
    }

    @Test
    fun buildHomeRecentActivities_computesLiveRankAndDeduplicatesMockTestHistory() {
        val now = 1_750_000_000_000L
        val attemptStudent1 = MockTestAttemptEntity(
            id = "att_1",
            userId = "u1",
            testId = "test_1",
            testTitle = "ENVS Mock Test",
            subjectId = "sub_envs",
            mode = "EXAM",
            score = 85,
            totalMarks = 100,
            correctCount = 17,
            totalQuestions = 20,
            durationSeconds = 600,
            answersJson = "{}",
            startedAt = now - 86_400_000L,
            completedAt = now - 86_400_000L,
            isVerified = true
        )
        val attemptTopper = attemptStudent1.copy(id = "att_top", userId = "u2", score = 95)
        val attemptSecond = attemptStudent1.copy(id = "att_sec", userId = "u3", score = 91)

        val history = listOf(
            HistoryEventEntity(
                id = "h_dup_test",
                userId = "u1",
                subjectId = "sub_envs",
                subjectName = "ENVS",
                chapterId = "",
                chapterTitle = "",
                actionType = "MOCK_TEST",
                detailTitle = "ENVS Mock Test",
                timestamp = now - 86_400_000L
            ),
            HistoryEventEntity(
                id = "h_read",
                userId = "u1",
                subjectId = "sub_1",
                subjectName = "Philosophy",
                chapterId = "ch_1",
                chapterTitle = "Chapter 1",
                actionType = "READ_CHAPTER",
                detailTitle = "Philosophy - Chapter 1",
                timestamp = now - 2 * 3_600_000L
            )
        )

        val items = buildHomeRecentActivities(
            userId = "u1",
            history = history,
            attempts = listOf(attemptStudent1),
            allVerifiedAttempts = listOf(attemptStudent1, attemptTopper, attemptSecond),
            nowMillis = now
        )

        assertEquals(2, items.size)
        assertEquals("Philosophy - Chapter 1", items[0].title)
        assertFalse(items[0].isTestAttempt)
        assertEquals("2 hours ago", items[0].timeLabel)

        assertEquals("ENVS Mock Test", items[1].title)
        assertTrue(items[1].isTestAttempt)
        assertEquals("Score: 85% • Rank: 3", items[1].subtitle)
        assertEquals("1 day ago", items[1].timeLabel)
    }
}
