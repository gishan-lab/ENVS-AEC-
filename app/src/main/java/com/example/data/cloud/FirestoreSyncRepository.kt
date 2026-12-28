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
import java.util.UUID

private val SAFE_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")

class FirestoreSyncRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to use Firebase cloud sync.")
        }
        return uid
    }

    private fun sanitizeId(raw: String, prefix: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return if (cleaned.isNotBlank() && SAFE_ID_REGEX.matches(cleaned)) cleaned
        else "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}"
    }

    fun observeProfile(expectedUid: String): Flow<CloudUserProfile?> = flow {
        if (expectedUid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$expectedUid"
        emitAll(
            db.collection("users").document(expectedUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == expectedUid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookmarks(expectedUid: String): Flow<List<CloudBookmark>> = flow {
        if (expectedUid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$expectedUid/bookmarks"
        emitAll(
            db.collection("users").document(expectedUid).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == expectedUid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAiNotes(expectedUid: String): Flow<List<CloudAiNote>> = flow {
        if (expectedUid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$expectedUid/aiNotes"
        emitAll(
            db.collection("users").document(expectedUid).collection("aiNotes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAiNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == expectedUid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(
        displayName: String,
        email: String?,
        studentId: String?,
        subjectName: String?,
        subjectCode: String?,
        courseCode: String?,
        semesterTitle: String?,
        photoUrl: String?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val safeName = displayName.trim().ifBlank { "Student" }.take(80)
            val existing = docRef.get().await()

            val mutableFields = mutableMapOf<String, Any?>(
                "displayName" to safeName,
                "email" to email?.trim()?.takeIf { it.isNotEmpty() }?.take(160),
                "studentId" to studentId?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "subjectName" to subjectName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
                "subjectCode" to subjectCode?.trim()?.takeIf { it.isNotEmpty() }?.take(32),
                "courseCode" to courseCode?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                "semesterTitle" to semesterTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "photoUrl" to photoUrl?.trim()?.takeIf { it.startsWith("http") }?.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (existing.exists()) {
                docRef.update(mutableFields).await()
            } else {
                val createMap = mutableFields.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBookmark(
        bookmarkId: String,
        title: String,
        subtitle: String?,
        chapterId: String?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(bookmarkId, "bm")
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(safeId)
            path = docRef.path
            val safeTitle = title.trim().ifBlank { "Bookmark" }.take(160)
            val existing = docRef.get().await()

            val fields = mutableMapOf<String, Any?>(
                "title" to safeTitle,
                "subtitle" to subtitle?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
                "chapterId" to chapterId?.trim()?.takeIf { it.isNotEmpty() }?.take(128),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (existing.exists()) {
                docRef.update(fields).await()
            } else {
                val createMap = fields.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBookmark(bookmarkId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$bookmarkId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(bookmarkId, "bm")
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(safeId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAiNote(
        question: String,
        answer: String,
        subjectTag: String?
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/aiNotes"
        return try {
            val uid = requireUserId()
            val safeQ = question.trim().take(500)
            val safeA = answer.trim().take(6000)
            require(safeQ.isNotEmpty() && safeA.isNotEmpty()) { "Question and answer cannot be empty." }
            val noteId = "note_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val docRef = db.collection("users").document(uid).collection("aiNotes").document(noteId)
            path = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "question" to safeQ,
                "answer" to safeA,
                "subjectTag" to subjectTag?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(noteId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAiNote(noteId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/aiNotes/$noteId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(noteId, "note")
            val docRef = db.collection("users").document(uid).collection("aiNotes").document(safeId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
