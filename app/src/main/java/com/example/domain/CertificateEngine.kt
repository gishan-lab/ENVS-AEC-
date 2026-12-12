package com.example.domain

import com.example.data.local.CertificateSettingsEntity
import com.example.data.local.ExamSessionEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.StudentCertificateEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ExamCompletionStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("Started – Not Submitted"),
    SUBMITTED("Submitted & Verified")
}

enum class CertificateEligibilityStatus {
    LOCKED_NOT_STARTED,
    LOCKED_IN_PROGRESS,
    LOCKED_BELOW_PASS_MARK,
    REVOKED,
    UNLOCKED_ELIGIBLE
}

data class CertificateEligibilityResult(
    val status: CertificateEligibilityStatus,
    val completionStatus: ExamCompletionStatus,
    val isUnlocked: Boolean,
    val lockReason: String,
    val bestAttempt: MockTestAttemptEntity?,
    val percentage: Int,
    val liveRank: Int?,
    val certificate: StudentCertificateEntity?
)

enum class VerificationValidity {
    VALID,
    REVOKED,
    INVALID
}

data class CertificateVerificationResult(
    val validity: VerificationValidity,
    val certificateId: String,
    val studentName: String = "",
    val courseName: String = "",
    val universityName: String = "",
    val semesterTitle: String = "",
    val subjectName: String = "",
    val examTitle: String = "",
    val marksObtained: Int = 0,
    val totalMarks: Int = 0,
    val percentage: Int = 0,
    val rank: Int = 0,
    val issuedDateFormatted: String = "",
    val revokedReason: String? = null,
    val message: String = ""
)

data class ExamLeaderboardRow(
    val userId: String,
    val studentName: String,
    val marksObtained: Int,
    val totalMarks: Int,
    val percentage: Int,
    val rank: Int
)

object CertificateEngine {

    const val LOCKED_MESSAGE = "Certificate Locked – Complete Your Examination First."

    fun calculatePercentage(score: Int, totalMarks: Int): Int {
        if (totalMarks <= 0) return 0
        return ((score.coerceIn(0, totalMarks) * 100) / totalMarks).coerceIn(0, 100)
    }

    /**
     * Standard Competition Ranking ("1, 1, 3") based purely on each student's best verified
     * examination percentage and score for the target exam.
     * Never uses registration timestamp, profile creation date, or random numbers.
     */
    fun computeRanksByBestScore(attempts: List<MockTestAttemptEntity>): Map<String, Int> {
        val verifiedAttempts = attempts.filter { it.isVerified && it.totalMarks > 0 }
        if (verifiedAttempts.isEmpty()) return emptyMap()

        val bestPerStudent = verifiedAttempts
            .groupBy { it.userId }
            .mapValues { (_, list) ->
                list.maxWith(
                    compareBy<MockTestAttemptEntity> { calculatePercentage(it.score, it.totalMarks) }
                        .thenBy { it.score }
                )
            }
            .entries
            .sortedWith(
                compareByDescending<Map.Entry<String, MockTestAttemptEntity>> {
                    calculatePercentage(it.value.score, it.value.totalMarks)
                }.thenByDescending { it.value.score }
            )

        val ranks = linkedMapOf<String, Int>()
        var currentRank = 0
        var prevPct = -1
        var prevScore = -1

        bestPerStudent.forEachIndexed { index, entry ->
            val pct = calculatePercentage(entry.value.score, entry.value.totalMarks)
            val score = entry.value.score
            if (index == 0 || pct != prevPct || score != prevScore) {
                currentRank = index + 1
                prevPct = pct
                prevScore = score
            }
            ranks[entry.key] = currentRank
        }
        return ranks
    }

    fun evaluateEligibility(
        session: ExamSessionEntity?,
        studentAttemptsForTest: List<MockTestAttemptEntity>,
        allVerifiedAttemptsForTest: List<MockTestAttemptEntity>,
        certificatesForTest: List<StudentCertificateEntity>,
        settings: CertificateSettingsEntity
    ): CertificateEligibilityResult {
        val verifiedAttempts = studentAttemptsForTest.filter { it.isVerified && it.totalMarks > 0 }
        val bestAttempt = verifiedAttempts.maxWithOrNull(
            compareBy<MockTestAttemptEntity> { calculatePercentage(it.score, it.totalMarks) }
                .thenBy { it.score }
        )

        val validCert = certificatesForTest.firstOrNull { it.status == "VALID" }
        val revokedCert = certificatesForTest.firstOrNull { it.status == "REVOKED" }

        val completionStatus = when {
            bestAttempt != null && (session == null || session.status == "SUBMITTED") -> ExamCompletionStatus.SUBMITTED
            session?.status == "SUBMITTED" && bestAttempt != null -> ExamCompletionStatus.SUBMITTED
            session?.status == "STARTED" -> ExamCompletionStatus.IN_PROGRESS
            else -> ExamCompletionStatus.NOT_STARTED
        }

        val ranks = computeRanksByBestScore(allVerifiedAttemptsForTest)
        val liveRank = bestAttempt?.let { ranks[it.userId] }
        val bestPct = bestAttempt?.let { calculatePercentage(it.score, it.totalMarks) } ?: 0

        if (completionStatus == ExamCompletionStatus.NOT_STARTED) {
            return CertificateEligibilityResult(
                status = CertificateEligibilityStatus.LOCKED_NOT_STARTED,
                completionStatus = ExamCompletionStatus.NOT_STARTED,
                isUnlocked = false,
                lockReason = LOCKED_MESSAGE,
                bestAttempt = null,
                percentage = 0,
                liveRank = null,
                certificate = null
            )
        }

        if (completionStatus == ExamCompletionStatus.IN_PROGRESS || bestAttempt == null) {
            return CertificateEligibilityResult(
                status = CertificateEligibilityStatus.LOCKED_IN_PROGRESS,
                completionStatus = ExamCompletionStatus.IN_PROGRESS,
                isUnlocked = false,
                lockReason = "$LOCKED_MESSAGE (Exam started but not submitted)",
                bestAttempt = null,
                percentage = 0,
                liveRank = null,
                certificate = null
            )
        }

        if (validCert == null && revokedCert != null) {
            return CertificateEligibilityResult(
                status = CertificateEligibilityStatus.REVOKED,
                completionStatus = ExamCompletionStatus.SUBMITTED,
                isUnlocked = false,
                lockReason = "Certificate Revoked by Administrator: ${revokedCert.revokedReason ?: "Administrative action"}",
                bestAttempt = bestAttempt,
                percentage = bestPct,
                liveRank = liveRank,
                certificate = revokedCert
            )
        }

        if (bestPct < settings.minPassPercentage || validCert == null) {
            return CertificateEligibilityResult(
                status = CertificateEligibilityStatus.LOCKED_BELOW_PASS_MARK,
                completionStatus = ExamCompletionStatus.SUBMITTED,
                isUnlocked = false,
                lockReason = "$LOCKED_MESSAGE (Minimum ${settings.minPassPercentage}% required; scored $bestPct%)",
                bestAttempt = bestAttempt,
                percentage = bestPct,
                liveRank = liveRank,
                certificate = null
            )
        }

        return CertificateEligibilityResult(
            status = CertificateEligibilityStatus.UNLOCKED_ELIGIBLE,
            completionStatus = ExamCompletionStatus.SUBMITTED,
            isUnlocked = true,
            lockReason = "",
            bestAttempt = bestAttempt,
            percentage = bestPct,
            liveRank = liveRank ?: validCert.rank,
            certificate = validCert
        )
    }

    fun generateUniqueCertificateId(testId: String, timestampMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val year = cal.get(Calendar.YEAR)
        val prefix = testId.replace("test_", "", ignoreCase = true)
            .uppercase(Locale.ENGLISH)
            .replace(Regex("[^A-Z0-9]"), "")
            .take(4)
            .ifBlank { "EXAM" }
        val token = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.ENGLISH).take(8)
        return "ENVS-$year-$prefix-$token"
    }

    fun buildVerificationUrl(certId: String): String =
        "https://envs-aec.edu/verify?id=${certId.trim()}"

    fun formatCertificateDate(timestampMillis: Long): String =
        SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH).format(Date(timestampMillis))

    fun verifyCertificateRecord(
        requestedId: String,
        certificate: StudentCertificateEntity?
    ): CertificateVerificationResult {
        val cleanId = requestedId.trim()
        if (cleanId.isBlank() || certificate == null) {
            return CertificateVerificationResult(
                validity = VerificationValidity.INVALID,
                certificateId = cleanId,
                message = "Invalid or unrecognized Certificate ID. No matching record exists."
            )
        }

        val dateStr = formatCertificateDate(certificate.issuedAt)
        val examTitle = certificate.examTitle.ifBlank { certificate.title }
        val pct = if (certificate.totalMarks > 0) {
            calculatePercentage(certificate.marksObtained, certificate.totalMarks)
        } else certificate.percentage

        if (certificate.status.equals("REVOKED", ignoreCase = true)) {
            return CertificateVerificationResult(
                validity = VerificationValidity.REVOKED,
                certificateId = certificate.id,
                studentName = certificate.studentName,
                courseName = certificate.courseName,
                universityName = certificate.universityName,
                semesterTitle = certificate.semesterTitle,
                subjectName = certificate.subjectName,
                examTitle = examTitle,
                marksObtained = certificate.marksObtained,
                totalMarks = certificate.totalMarks,
                percentage = pct,
                rank = certificate.rank,
                issuedDateFormatted = dateStr,
                revokedReason = certificate.revokedReason ?: "Revoked by Super Admin",
                message = "This certificate was REVOKED and is no longer valid."
            )
        }

        return CertificateVerificationResult(
            validity = VerificationValidity.VALID,
            certificateId = certificate.id,
            studentName = certificate.studentName,
            courseName = certificate.courseName,
            universityName = certificate.universityName,
            semesterTitle = certificate.semesterTitle,
            subjectName = certificate.subjectName,
            examTitle = examTitle,
            marksObtained = certificate.marksObtained,
            totalMarks = certificate.totalMarks,
            percentage = pct,
            rank = certificate.rank,
            issuedDateFormatted = dateStr,
            message = "Verified Authentic Certificate"
        )
    }
}
