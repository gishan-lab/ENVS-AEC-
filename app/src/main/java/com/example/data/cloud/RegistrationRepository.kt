package com.example.data.cloud

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.security.SecureRandom

private val UTR_REGEX = Regex("^[a-zA-Z0-9]{8,24}$")
private val SIX_DIGIT_REGEX = Regex("^[0-9]{6}$")
private val UPI_REGEX = Regex("^[a-zA-Z0-9._\\-]{2,64}@[a-zA-Z0-9.\\-]{2,32}$")

class RegistrationRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth
    private val secureRandom = SecureRandom()

    private fun requireSignedInUser() =
        auth.currentUser ?: throw IllegalStateException("Please sign in with Google first.")

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun generateSixDigitCode(): String =
        (100_000 + secureRandom.nextInt(900_000)).toString()

    fun observeMyRegistration(expectedUid: String): Flow<CloudRegistration?> = flow {
        if (expectedUid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "registrations/$expectedUid"
        emitAll(
            db.collection("registrations").document(expectedUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CloudRegistration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == expectedUid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePaymentConfig(): Flow<PaymentConfig> = flow {
        val path = "appConfig/payment"
        emitAll(
            db.collection("appConfig").document("payment")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        PaymentConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: PaymentConfig()
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    emit(PaymentConfig())
                }
        )
    }

    fun observeAllRegistrations(): Flow<List<CloudRegistration>> = flow {
        val user = auth.currentUser
        if (user == null || !isAdminOwnerEmail(user.email)) {
            emit(emptyList())
            return@flow
        }
        val path = "registrations"
        emitAll(
            db.collection("registrations")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudRegistration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastActiveAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    /**
     * Ensures the signed-in user has a real registration record in Firestore.
     * Never overwrites paymentStatus or unlock codes on existing documents.
     */
    suspend fun ensureRegistrationRecord(
        displayName: String,
        phone: String?,
        studentId: String?,
        courseCode: String?,
        semesterTitle: String?,
        subjectName: String?,
        completedChapters: Int,
        quizAttempts: Int,
        feeAmount: Int = DEFAULT_REGISTRATION_FEE_INR
    ): Result<CloudRegistration?> {
        var path = "registrations/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = requireSignedInUser()
            val uid = user.uid
            val email = user.email?.trim()?.takeIf { it.isNotEmpty() }?.take(160)
                ?: throw IllegalStateException("Verified Google Gmail address is required.")
            if (isBlockedHelplineEmail(email)) {
                throw SecurityException("This Gmail ($HELPLINE_EMAIL) is reserved for the EduNova® Helpline and cannot be used to log in.")
            }
            val docRef = db.collection("registrations").document(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            val safeName = displayName.trim().ifBlank { user.displayName ?: email.substringBefore("@") }.take(80)
            val safePhoto = user.photoUrl?.toString()?.trim()?.takeIf { it.startsWith("http") }?.take(500)
            val safeChapters = completedChapters.coerceIn(0, 10_000)
            val safeQuizzes = quizAttempts.coerceIn(0, 10_000)

            if (snapshot.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "phone" to phone?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                    "studentId" to studentId?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                    "courseCode" to courseCode?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                    "semesterTitle" to semesterTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                    "subjectName" to subjectName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
                    "completedChapters" to safeChapters,
                    "quizAttempts" to safeQuizzes,
                    "lastActiveAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val isAdmin = isAdminOwnerEmail(email) && user.isEmailVerified
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email,
                    "photoUrl" to safePhoto,
                    "phone" to phone?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                    "studentId" to studentId?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                    "courseCode" to courseCode?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                    "semesterTitle" to semesterTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                    "subjectName" to subjectName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
                    "feeAmount" to feeAmount.coerceIn(0, 1000),
                    "paymentStatus" to if (isAdmin) PAYMENT_STATUS_PAID else PAYMENT_STATUS_PENDING,
                    "approvedBy" to if (isAdmin) email else null,
                    "approvedAt" to if (isAdmin) FieldValue.serverTimestamp() else null,
                    "completedChapters" to safeChapters,
                    "quizAttempts" to safeQuizzes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            val latest = docRef.get().await().toObject(
                CloudRegistration::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(latest)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateActivityStats(
        completedChapters: Int,
        quizAttempts: Int,
        studentId: String? = null,
        courseCode: String? = null,
        semesterTitle: String? = null,
        subjectName: String? = null,
        phone: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "registrations/$uid"
        return try {
            val updates = mutableMapOf<String, Any?>(
                "completedChapters" to completedChapters.coerceIn(0, 10_000),
                "quizAttempts" to quizAttempts.coerceIn(0, 10_000),
                "studentId" to studentId?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "courseCode" to courseCode?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                "semesterTitle" to semesterTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "subjectName" to subjectName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
                "phone" to phone?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                "lastActiveAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("registrations").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitUtrProof(utrRaw: String, phoneRaw: String?): Result<Unit> {
        var path = "registrations/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireSignedInUser().uid
            val cleanUtr = utrRaw.trim().replace(" ", "").uppercase()
            require(UTR_REGEX.matches(cleanUtr)) {
                "Enter a valid 8–24 character UTR / Transaction ID (letters & digits only)."
            }
            val docRef = db.collection("registrations").document(uid)
            path = docRef.path
            val updates = mutableMapOf<String, Any?>(
                "utr" to cleanUtr,
                "phone" to phoneRaw?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                "paymentStatus" to PAYMENT_STATUS_AWAITING,
                "paymentSubmittedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun verifySixDigitCode(codeRaw: String): Result<Unit> {
        var path = "registrations/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireSignedInUser().uid
            val cleanCode = codeRaw.trim().filter { it.isDigit() }
            require(SIX_DIGIT_REGEX.matches(cleanCode)) {
                "Please enter the 6-digit code sent to your Gmail."
            }
            val docRef = db.collection("registrations").document(uid)
            path = docRef.path
            val updates = mapOf<String, Any>(
                "submittedCode" to cleanCode,
                "paymentStatus" to PAYMENT_STATUS_PAID,
                "approvedAt" to FieldValue.serverTimestamp(),
                "approvedBy" to "free_code_verified",
                "lastActiveAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            val msg = if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                "Invalid 6-digit secret code. Tap \"Request Free Code\" to message the Helpline ($HELPLINE_EMAIL)."
            } else {
                e.localizedMessage ?: "Verification failed."
            }
            Result.failure(IllegalArgumentException(msg, e))
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Admin-only: generates a cryptographically random 6-digit unlock code,
     * stores ONLY its salted SHA-256 hash in Firestore, and returns the
     * plaintext code once so Admin can send it to the student's Gmail.
     */
    suspend fun generateUnlockCodeForUser(targetUid: String): Result<String> {
        val path = "registrations/$targetUid"
        return try {
            val admin = requireSignedInUser()
            require(isAdminOwnerEmail(admin.email) && admin.isEmailVerified) {
                "Admin Gmail ($ADMIN_OWNER_EMAIL) required."
            }
            val code = generateSixDigitCode()
            val salt = generateSaltHex()
            val hash = sha256Hex("$salt:$code")
            db.collection("registrations").document(targetUid).update(
                mapOf(
                    "unlockCodeSalt" to salt,
                    "unlockCodeHash" to hash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun approveUserDirectly(targetUid: String): Result<Unit> {
        val path = "registrations/$targetUid"
        return try {
            val admin = requireSignedInUser()
            require(isAdminOwnerEmail(admin.email) && admin.isEmailVerified) {
                "Admin Gmail ($ADMIN_OWNER_EMAIL) required."
            }
            db.collection("registrations").document(targetUid).update(
                mapOf(
                    "paymentStatus" to PAYMENT_STATUS_PAID,
                    "approvedAt" to FieldValue.serverTimestamp(),
                    "approvedBy" to (admin.email ?: ADMIN_OWNER_EMAIL),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeUserAccess(targetUid: String): Result<Unit> {
        val path = "registrations/$targetUid"
        return try {
            val admin = requireSignedInUser()
            require(isAdminOwnerEmail(admin.email) && admin.isEmailVerified) {
                "Admin Gmail ($ADMIN_OWNER_EMAIL) required."
            }
            db.collection("registrations").document(targetUid).update(
                mapOf(
                    "paymentStatus" to PAYMENT_STATUS_PENDING,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePaymentConfig(
        ownerUpiId: String,
        ownerWhatsApp: String,
        payeeName: String,
        feeAmount: Int,
        instructionsNote: String,
        existingSecretSalt: String = "",
        existingSecretHash: String = "",
        newMasterSecretCode: String = "",
        clearMasterSecretCode: Boolean = false
    ): Result<Unit> {
        val path = "appConfig/payment"
        return try {
            val admin = requireSignedInUser()
            require(isAdminOwnerEmail(admin.email) && admin.isEmailVerified) {
                "Admin Gmail ($ADMIN_OWNER_EMAIL) required."
            }
            val cleanUpi = ownerUpiId.trim()
            require(cleanUpi.isEmpty() || UPI_REGEX.matches(cleanUpi)) {
                "Enter a valid UPI ID (e.g., yourname@okaxis) or leave blank."
            }
            val cleanSecret = newMasterSecretCode.trim().filter { it.isDigit() }
            if (cleanSecret.isNotEmpty() && !SIX_DIGIT_REGEX.matches(cleanSecret)) {
                throw IllegalArgumentException("Master secret code must be exactly 6 digits.")
            }
            val safeFee = feeAmount.coerceIn(0, 1000)
            val finalSalt: String
            val finalHash: String
            when {
                clearMasterSecretCode -> {
                    finalSalt = ""
                    finalHash = ""
                }
                cleanSecret.isNotEmpty() -> {
                    finalSalt = generateSaltHex()
                    finalHash = sha256Hex("$finalSalt:$cleanSecret")
                }
                else -> {
                    finalSalt = existingSecretSalt
                    finalHash = existingSecretHash
                }
            }
            val data = mutableMapOf<String, Any?>(
                "ownerUpiId" to cleanUpi,
                "ownerWhatsApp" to ownerWhatsApp.trim().filter { it.isDigit() }.take(20),
                "payeeName" to payeeName.trim().ifBlank { "EduNova" }.take(60),
                "feeAmount" to safeFee,
                "instructionsNote" to instructionsNote.trim().take(300),
                "secretCodeSalt" to finalSalt.takeIf { it.isNotEmpty() },
                "secretCodeHash" to finalHash.takeIf { it.isNotEmpty() },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("appConfig").document("payment").set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
