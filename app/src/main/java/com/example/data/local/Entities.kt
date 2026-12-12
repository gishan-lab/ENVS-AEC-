package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String?,
    val phone: String?,
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val recoveryQuestion: String = "",
    val recoveryAnswerHash: String = "",
    val role: String, // UserRole.name
    val courseId: String,
    val universityId: String,
    val semesterId: String,
    val preferredLanguage: String, // AppLanguage.code
    val isActive: Boolean = true,
    val avatarPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val studentId: String = "",
    val dateOfBirth: String = "",
    val isPhoneVerified: Boolean = false,
    val dobPrivate: Boolean = true,
    val registrationDate: Long = createdAt,
    val lastLoginDate: Long = createdAt,
    val accountStatus: String = "ACTIVE", // ACTIVE, INACTIVE, SUSPENDED
    val activeSessionHash: String = "",
    val sessionExpiresAt: Long = 0L
)

@Entity(tableName = "otp_challenges")
data class OtpChallengeEntity(
    @PrimaryKey val id: String,
    val phone: String,
    val purpose: String, // REGISTER, LOGIN, PROFILE_UPDATE, ACCOUNT_ACTION
    val otpHash: String,
    val otpSalt: String,
    val attemptsRemaining: Int = 5,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 5 * 60_000L,
    val consumedAt: Long? = null
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val description: String,
    val orderIndex: Int = 0
)

@Entity(tableName = "universities")
data class UniversityEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val name: String,
    val shortCode: String,
    val city: String
)

@Entity(tableName = "semesters")
data class SemesterEntity(
    @PrimaryKey val id: String,
    val universityId: String,
    val number: Int,
    val title: String
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val semesterId: String,
    val code: String,
    val name: String,
    val description: String
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val number: Int,
    val title: String,
    val overview: String,
    val isAiGenerated: Boolean = false,
    val approvalStatus: String = "APPROVED",
    val sourcePdfName: String? = null,
    val createdByUserId: String = "system",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_materials")
data class StudyMaterialEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val title: String,
    val type: String, // StudyMaterialType.name
    val originalLanguage: String = "en",
    val summary: String,
    val sectionsJson: String, // JSON array of {heading, subheading, body}
    val definitionsJson: String, // JSON array of {term, definition}
    val comparisonTableJson: String, // JSON {headers:[], rows:[[]]}
    val keyPointsJson: String, // JSON array of strings
    val revisionSummary: String,
    val bnTranslation: String? = null,
    val hiTranslation: String? = null,
    val needsAdminReview: Boolean = false,
    val reviewNote: String = "",
    val isAiGenerated: Boolean = false,
    val approvalStatus: String = "APPROVED", // ApprovalStatus.name
    val sourcePdfPath: String? = null,
    val sourcePdfName: String? = null,
    val createdByUserId: String = "system",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val subjectId: String,
    val semesterId: String,
    val courseId: String,
    val questionText: String,
    val answerText: String,
    val explanation: String,
    val type: String, // QuestionType.name
    val optionsJson: String = "[]", // JSON array for MCQs
    val correctOptionIndex: Int = -1,
    val isImportant: Boolean = false,
    val originalLanguage: String = "en",
    val bnQuestion: String? = null,
    val bnAnswer: String? = null,
    val hiQuestion: String? = null,
    val hiAnswer: String? = null,
    val isAiGenerated: Boolean = false,
    val approvalStatus: String = "APPROVED",
    val needsReview: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_uploads")
data class StudentUploadEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val studentName: String,
    val chapterId: String,
    val subjectId: String,
    val title: String,
    val notesText: String,
    val pdfPath: String? = null,
    val pdfFileName: String? = null,
    val fileSizeBytes: Long = 0L,
    val isPublicRequested: Boolean = false,
    val approvalStatus: String = "PRIVATE", // PRIVATE, PENDING, APPROVED, REJECTED
    val adminFeedback: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val targetType: String, // CHAPTER, MATERIAL, QUESTION
    val targetId: String,
    val title: String,
    val subtitle: String,
    val chapterId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chapter_completions")
data class ChapterCompletionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val chapterId: String,
    val subjectId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val id: String, // "${userId}_${chapterId}"
    val userId: String,
    val chapterId: String,
    val subjectId: String,
    val chapterTitle: String,
    val subjectName: String,
    val lastSectionIndex: Int,
    val progressPercent: Int,
    val lastReadAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_events")
data class HistoryEventEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subjectId: String,
    val subjectName: String,
    val chapterId: String,
    val chapterTitle: String,
    val actionType: String, // ActivityActionType.name
    val detailTitle: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true
)

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val scope: String, // TestScope.name
    val courseId: String,
    val semesterId: String,
    val subjectId: String,
    val chapterId: String,
    val durationMinutes: Int,
    val totalMarks: Int,
    val questionIdsJson: String, // JSON array of questionIds
    val isPublished: Boolean = true,
    val createdByUserId: String = "system",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mock_test_attempts")
data class MockTestAttemptEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val testId: String,
    val testTitle: String,
    val subjectId: String,
    val mode: String, // TestMode.name
    val score: Int,
    val totalMarks: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val durationSeconds: Int,
    val answersJson: String, // JSON map questionId -> selectedIndex
    val startedAt: Long,
    val completedAt: Long,
    val isVerified: Boolean = true,
    val adminCorrectionNote: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String, // "ALL" or specific userId
    val title: String,
    val body: String,
    val type: String, // APPROVAL, NEW_CONTENT, TEST_REMINDER, SYSTEM
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "system_logs")
data class SystemLogEntity(
    @PrimaryKey val id: String,
    val actorUserId: String,
    val actorName: String,
    val category: String,
    val message: String,
    val isError: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "branding_settings")
data class BrandingSettingsEntity(
    @PrimaryKey val id: String = "default_branding",
    val activeLogoPath: String? = null,
    val previousLogoPath: String? = null,
    val bannerImagePath: String? = null,
    val showOnSplash: Boolean = true,
    val showOnAuth: Boolean = true,
    val showOnHomeHeader: Boolean = true,
    val showOnTopBar: Boolean = true,
    val showOnAbout: Boolean = true,
    val showOnProfile: Boolean = true,
    val showOnLoading: Boolean = true,
    val updatedByAdminId: String = "system",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_profiles")
data class CreatorProfileEntity(
    @PrimaryKey val id: String = "default_creator",
    val name: String = "Rahul Gazi",
    val roleTitle: String = "App Creator & Developer",
    val quote: String = "Education is the key to a better future.",
    val aboutText: String = "ENVS / AEC® is a smart learning platform for Bankim Sardar College students. Study, practice and achieve your goals with ease.",
    val missionTitle: String = "Our Mission",
    val missionSubtitle: String = "Quality Education for All",
    val instructionsText: String = "1. Select your Course, University, Semester, and Subject in the Study Library.\n2. Switch between Bengali, English, and Hindi anytime from Profile or Home.\n3. Take chapter, subject, and semester Mock Tests to track your progress in My History.",
    val contactEmail: String = "support@envsaeclearning.edu",
    val contactPhone: String = "",
    val avatarPath: String? = null,
    val updatedByAdminId: String = "system",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "previous_year_papers")
data class PreviousYearPaperEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val semesterId: String,
    val subjectId: String,
    val year: Int,
    val title: String,
    val examType: String, // SEMESTER_EXAM, INTERNAL, MODEL_PAPER
    val language: String = "en",
    val durationLabel: String = "2 Hours",
    val totalMarks: Int = 50,
    val questionPaperText: String,
    val answerKeyText: String,
    val importantQuestionsJson: String = "[]",
    val pdfPath: String? = null,
    val pdfFileName: String? = null,
    val createdByUserId: String = "system",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "college_notices")
data class CollegeNoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // EXAM_ROUTINE, HOLIDAY, ANNOUNCEMENT, PDF_NOTICE
    val summary: String,
    val body: String,
    val courseId: String = "ALL",
    val semesterId: String = "ALL",
    val pdfPath: String? = null,
    val pdfFileName: String? = null,
    val isPinned: Boolean = false,
    val publishedBy: String = "College Admin",
    val publishedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_achievements")
data class StudentAchievementEntity(
    @PrimaryKey val id: String, // "${userId}_${badgeKey}"
    val userId: String,
    val badgeKey: String,
    val title: String,
    val description: String,
    val xpPoints: Int,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_certificates")
data class StudentCertificateEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val studentName: String,
    val title: String,
    val category: String, // MOCK_TEST
    val referenceId: String, // testId
    val scoreSummary: String,
    val xpEarned: Int,
    val issuedAt: Long = System.currentTimeMillis(),
    val courseName: String = "",
    val universityName: String = "",
    val semesterTitle: String = "",
    val subjectName: String = "",
    val examTitle: String = "",
    val marksObtained: Int = 0,
    val totalMarks: Int = 0,
    val percentage: Int = 0,
    val rank: Int = 0,
    val status: String = "VALID", // VALID, REVOKED
    val revokedReason: String? = null,
    val revokedByAdminId: String? = null,
    val revokedAt: Long? = null,
    val reissuedFromCertId: String? = null,
    val pdfPath: String? = null,
    val verificationUrl: String = ""
)

@Entity(tableName = "exam_sessions")
data class ExamSessionEntity(
    @PrimaryKey val id: String, // "${userId}_${testId}"
    val userId: String,
    val testId: String,
    val status: String, // STARTED, SUBMITTED
    val startedAt: Long = System.currentTimeMillis(),
    val submittedAt: Long? = null
)

@Entity(tableName = "certificate_settings")
data class CertificateSettingsEntity(
    @PrimaryKey val id: String = "default_cert_settings",
    val minPassPercentage: Int = 50,
    val designTheme: String = "ROYAL_GOLD", // ROYAL_GOLD, CLASSIC_CREST
    val customSignaturePath: String? = null,
    val signatureLabel: String = "Authorized Signatory",
    val signatoryOrg: String = "ENVS / AEC®",
    val updatedByAdminId: String = "system",
    val updatedAt: Long = System.currentTimeMillis()
)
