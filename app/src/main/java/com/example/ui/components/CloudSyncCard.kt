package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.cloud.onGoogleSignInClicked
import com.example.data.cloud.signOutFromGoogle
import com.example.data.local.BookmarkEntity
import com.example.data.local.UserEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
fun CloudSyncCard(
    localUser: UserEntity,
    bookmarks: List<BookmarkEntity>,
    courseCode: String,
    semesterTitle: String,
    languageCode: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val syncRepo = remember(context) {
        try {
            FirestoreSyncRepository(context)
        } catch (_: Exception) {
            null
        }
    }

    var firebaseUser by remember { mutableStateOf(try { Firebase.auth.currentUser } catch (_: Exception) { null }) }
    var isSigningIn by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        val auth = try { Firebase.auth } catch (_: Exception) { null }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }

    val isBn = languageCode == "bn"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(
                    Color(0xFF00C2A8).copy(alpha = 0.7f),
                    EnvsBrandPalette.GoldBright.copy(alpha = 0.6f),
                    Color(0xFF3B82F6).copy(alpha = 0.65f)
                )
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (firebaseUser != null) Color(0xFF0E7C5B).copy(alpha = 0.14f)
                            else Color(0xFF1D4ED8).copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (firebaseUser != null) Icons.Default.CloudDone else Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = if (firebaseUser != null) Color(0xFF0E7C5B) else Color(0xFF1D4ED8),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBn) "Firebase ক্লাউড সিঙ্ক ও ব্যাকআপ" else "Firebase Cloud Sync & Backup",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (firebaseUser != null) {
                            firebaseUser?.email ?: firebaseUser?.displayName ?: "Google Connected"
                        } else if (isBn) {
                            "প্রোফাইল, বুকমার্ক ও AI নোট ক্লাউডে সেভ করতে Google দিয়ে সাইন ইন করুন"
                        } else {
                            "Sign in with Google to back up profile, bookmarks & AI notes"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val signedInUid = firebaseUser?.uid
            if (signedInUid.isNullOrBlank()) {
                Button(
                    onClick = {
                        isSigningIn = true
                        errorText = null
                        statusText = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSigningIn = false
                                statusText = if (isBn) "Google সাইন ইন সম্পন্ন!" else "Signed in with Google!"
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                errorText = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    enabled = !isSigningIn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0E348A),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("google_sign_in_cloud_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (isBn) "Google দিয়ে সাইন ইন করুন" else "Sign in with Google",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                key(signedInUid) {
                    var cloudBookmarkCount by remember { mutableIntStateOf(0) }
                    var cloudAiNoteCount by remember { mutableIntStateOf(0) }

                    LaunchedEffect(syncRepo, signedInUid) {
                        val repo = syncRepo ?: return@LaunchedEffect
                        launch {
                            repo.observeBookmarks(signedInUid)
                                .catch { err ->
                                    val fsErr = generateSequence(err) { it.cause }
                                        .filterIsInstance<FirebaseFirestoreException>()
                                        .firstOrNull()
                                    if (fsErr == null && err is CancellationException) throw err
                                    errorText = (fsErr ?: err).localizedMessage
                                }
                                .collect { cloudBookmarkCount = it.size }
                        }
                        launch {
                            repo.observeAiNotes(signedInUid)
                                .catch { err ->
                                    val fsErr = generateSequence(err) { it.cause }
                                        .filterIsInstance<FirebaseFirestoreException>()
                                        .firstOrNull()
                                    if (fsErr == null && err is CancellationException) throw err
                                    errorText = (fsErr ?: err).localizedMessage
                                }
                                .collect { cloudAiNoteCount = it.size }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = cloudBookmarkCount.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0E7C5B)
                                )
                                Text(
                                    text = if (isBn) "সিঙ্কড বুকমার্ক" else "Synced Bookmarks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = cloudAiNoteCount.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1D4ED8)
                                )
                                Text(
                                    text = if (isBn) "ক্লাউড AI নোট" else "Cloud AI Notes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val repo = syncRepo
                                if (repo == null) {
                                    errorText = "Cloud sync is unavailable in this build (add app/google-services.json)."
                                    return@Button
                                }
                                isSyncing = true
                                errorText = null
                                statusText = null
                                scope.launch {
                                    val profileResult = repo.upsertUserProfile(
                                        displayName = localUser.fullName.ifBlank { firebaseUser?.displayName ?: "Student" },
                                        email = firebaseUser?.email ?: localUser.email,
                                        studentId = localUser.studentId,
                                        subjectName = localUser.subjectName,
                                        subjectCode = localUser.subjectCode,
                                        courseCode = courseCode,
                                        semesterTitle = semesterTitle,
                                        photoUrl = firebaseUser?.photoUrl?.toString()
                                    )
                                    var syncedCount = 0
                                    var failed: Throwable? = profileResult.exceptionOrNull()
                                    if (failed == null) {
                                        for (bm in bookmarks.take(40)) {
                                            val r = repo.saveBookmark(
                                                bookmarkId = bm.id,
                                                title = bm.title,
                                                subtitle = bm.subtitle,
                                                chapterId = bm.chapterId
                                            )
                                            if (r.isSuccess) syncedCount++
                                            else {
                                                failed = r.exceptionOrNull()
                                                break
                                            }
                                        }
                                    }
                                    isSyncing = false
                                    if (failed == null) {
                                        statusText = if (isBn) {
                                            "প্রোফাইল ও ${syncedCount}টি বুকমার্ক ক্লাউডে ব্যাকআপ হয়েছে!"
                                        } else {
                                            "Backed up profile & $syncedCount bookmark(s) to Firestore!"
                                        }
                                    } else {
                                        errorText = failed.localizedMessage ?: "Cloud sync failed."
                                    }
                                }
                            },
                            enabled = !isSyncing,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0E7C5B),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sync_now_cloud_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "ব্যাকআপ করুন" else "Sync Now",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                signOutFromGoogle(credentialManager, scope) {
                                    statusText = if (isBn) "Google সাইন আউট হয়েছে" else "Signed out of Google"
                                    errorText = null
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("google_sign_out_cloud_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out of Google",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (!statusText.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = statusText.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF0E7C5B),
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!errorText.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
