package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_OWNER_EMAIL = "rgazi6184@gmail.com"
const val HELPLINE_EMAIL = "rahulgazi844@gmail.com"
const val DEFAULT_REGISTRATION_FEE_INR = 20

const val PAYMENT_STATUS_PENDING = "PENDING_PAYMENT"
const val PAYMENT_STATUS_AWAITING = "AWAITING_VERIFICATION"
const val PAYMENT_STATUS_PAID = "PAID"

fun isAdminOwnerEmail(email: String?): Boolean =
    !email.isNullOrBlank() && email.trim().equals(ADMIN_OWNER_EMAIL, ignoreCase = true)

fun isBlockedHelplineEmail(email: String?): Boolean =
    !email.isNullOrBlank() && email.trim().equals(HELPLINE_EMAIL, ignoreCase = true)

@Keep
@IgnoreExtraProperties
data class CloudRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val phone: String = "",
    val studentId: String = "",
    val courseCode: String = "",
    val semesterTitle: String = "",
    val subjectName: String = "",
    val feeAmount: Int = DEFAULT_REGISTRATION_FEE_INR,
    val paymentStatus: String = PAYMENT_STATUS_PENDING,
    val utr: String = "",
    val paymentSubmittedAt: Timestamp? = null,
    val submittedCode: String = "",
    val unlockCodeSalt: String = "",
    val unlockCodeHash: String = "",
    val approvedAt: Timestamp? = null,
    val approvedBy: String = "",
    val completedChapters: Int = 0,
    val quizAttempts: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val lastActiveAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentConfig(
    val ownerUpiId: String = "",
    val ownerWhatsApp: String = "",
    val payeeName: String = "EduNova",
    val feeAmount: Int = DEFAULT_REGISTRATION_FEE_INR,
    val instructionsNote: String = "Pay ₹20 one-time registration fee via UPI, OR enter your 6-digit secret code from the Helpline to unlock EduNova® FREE.",
    val secretCodeSalt: String = "",
    val secretCodeHash: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val hasMasterSecretCode: Boolean
        get() = secretCodeSalt.length >= 16 && secretCodeHash.length == 64
}
