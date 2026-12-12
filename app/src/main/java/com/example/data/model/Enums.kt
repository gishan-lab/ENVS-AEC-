package com.example.data.model

enum class AppLanguage(val code: String, val nativeLabel: String, val englishLabel: String) {
    ENGLISH("en", "English", "English"),
    BENGALI("bn", "বাংলা", "Bengali"),
    HINDI("hi", "हिन्दी", "Hindi");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class UserRole {
    STUDENT,
    SUPER_ADMIN
}

enum class ApprovalStatus {
    PRIVATE,
    PENDING,
    APPROVED,
    REJECTED
}

enum class QuestionType(val label: String) {
    SHORT("Short Question"),
    LONG("Long Question"),
    MCQ("Multiple Choice"),
    IMPORTANT("Important Question")
}

enum class StudyMaterialType(val label: String) {
    SHORT_NOTES("Short Notes"),
    DETAILED_NOTES("Detailed Notes"),
    PDF_DIGEST("PDF Study Guide")
}

enum class TestScope(val label: String) {
    CHAPTER("Chapter-wise"),
    SUBJECT("Subject-wise"),
    SEMESTER("Semester-wise"),
    FULL_MOCK("Full Mock Test")
}

enum class TestMode(val label: String) {
    PRACTICE("Practice Mode"),
    TIMED_EXAM("Timed Exam")
}

enum class ActivityActionType {
    OPENED_CHAPTER,
    VIEWED_QUESTION,
    VIEWED_ANSWER,
    OPENED_PDF_OR_NOTE,
    BOOKMARKED,
    COMPLETED_CHAPTER,
    STARTED_TEST,
    COMPLETED_TEST
}
