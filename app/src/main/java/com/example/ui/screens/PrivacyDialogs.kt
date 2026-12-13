package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferences
import com.example.data.local.CreatorProfileEntity
import com.example.data.local.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.repository.OtpDispatch
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.util.BrandConstants
import com.example.util.NumericInputGuard
import com.example.util.PrivacyStrings
import com.example.util.authStringsFor

@Composable
fun PrivacyPolicyDialog(
    pStrings: PrivacyStrings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Policy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(pStrings.ctrlPrivacyPolicyTitle)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(pStrings.importantNoticeBody, style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text(pStrings.studentPrivacyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                pStrings.studentPrivacyPoints.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                Text(pStrings.studyDataTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                pStrings.studyDataPoints.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                Text(pStrings.aiGuidelinesTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                pStrings.aiGuidelinesPoints.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = BrandConstants.DISCLAIMER_TEXT,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(pStrings.actionClose) }
        }
    )
}

@Composable
fun AccountSecurityDialog(
    user: UserEntity,
    pStrings: PrivacyStrings,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    viewModel: ScholarViewModel,
    onLoggedOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val authStrings = remember(currentLanguage) { authStringsFor(currentLanguage) }
    val hasPasswordAuth = user.passwordHash.isNotBlank()
    var mode by remember(hasPasswordAuth) { mutableStateOf(0) } // for OTP students: 0 = overview/privacy, 1 = report
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var newQuestion by remember(user.id) { mutableStateOf(user.recoveryQuestion) }
    var newAnswer by remember { mutableStateOf("") }
    var suspiciousDetails by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pStrings.ctrlAccountSecurityTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!hasPasswordAuth) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Session & Privacy") })
                        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Report Issue") })
                    }

                    if (mode == 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${authStrings.studentIdLabel}: ${user.studentId.ifBlank { user.id }}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("${authStrings.mobileNumberLabel}: ${user.phone ?: "Not set"} (${if (user.isPhoneVerified) authStrings.phoneVerifiedBadge else "Unverified"})", style = MaterialTheme.typography.bodySmall)
                                Text("${authStrings.accountStatusLabel}: ${authStrings.accountActiveStatus}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF0E7C5B))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Keep Date of Birth private by default", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Switch(
                                checked = user.dobPrivate,
                                onCheckedChange = { viewModel.setDobPrivacy(it) }
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = suspiciousDetails,
                            onValueChange = { suspiciousDetails = it },
                            label = { Text("Describe suspicious activity") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                viewModel.reportSuspiciousActivity(suspiciousDetails) { ok ->
                                    if (ok) {
                                        suspiciousDetails = ""
                                        onDismiss()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Report Activity") }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Password") })
                        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Recovery") })
                        FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("Report") })
                    }

                    when (mode) {
                        0 -> {
                            OutlinedTextField(
                                value = currentPass,
                                onValueChange = { currentPass = it },
                                label = { Text("Current Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPass,
                                onValueChange = { newPass = it },
                                label = { Text("New Password (6+ chars)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    viewModel.changePassword(currentPass, newPass) { ok ->
                                        if (ok) {
                                            currentPass = ""
                                            newPass = ""
                                            onDismiss()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("privacy_change_password_submit")
                            ) { Text("Update Password") }
                        }
                        1 -> {
                            OutlinedTextField(
                                value = currentPass,
                                onValueChange = { currentPass = it },
                                label = { Text("Current Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newQuestion,
                                onValueChange = { newQuestion = it },
                                label = { Text("Security Recovery Question") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newAnswer,
                                onValueChange = { newAnswer = it },
                                label = { Text("New Recovery Answer") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    viewModel.updateRecoveryQuestion(currentPass, newQuestion, newAnswer) { ok ->
                                        if (ok) {
                                            currentPass = ""
                                            newAnswer = ""
                                            onDismiss()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Save Recovery Question") }
                        }
                        else -> {
                            OutlinedTextField(
                                value = suspiciousDetails,
                                onValueChange = { suspiciousDetails = it },
                                label = { Text("Describe suspicious activity") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    viewModel.reportSuspiciousActivity(suspiciousDetails) { ok ->
                                        if (ok) {
                                            suspiciousDetails = ""
                                            onDismiss()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Report Activity") }
                        }
                    }
                }

                HorizontalDivider()
                OutlinedButton(
                    onClick = {
                        viewModel.logout()
                        onDismiss()
                        onLoggedOut()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Log Out From This Device")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionClose) }
        }
    )
}

@Composable
fun ManageHistoryDialog(
    student: StudentPrivateState,
    pStrings: PrivacyStrings,
    viewModel: ScholarViewModel,
    onOpenHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pStrings.ctrlManageHistoryTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Saved history entries: ${student.history.size}\nActive chapter reading positions: ${student.readingProgress.size}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = {
                        onDismiss()
                        onOpenHistory()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open My History") }

                if (!confirmClear) {
                    OutlinedButton(
                        onClick = { confirmClear = true },
                        enabled = student.history.isNotEmpty() || student.readingProgress.isNotEmpty(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("privacy_clear_history_btn")
                    ) { Text("Clear Saved Study History") }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "This removes your saved reading history and progress entries from this account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(
                                onClick = {
                                    viewModel.clearStudyHistory { ok ->
                                        if (ok) onDismiss()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Confirm Clear History") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionClose) }
        }
    )
}

@Composable
fun ManageBookmarksDialog(
    student: StudentPrivateState,
    pStrings: PrivacyStrings,
    viewModel: ScholarViewModel,
    onOpenBookmarks: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pStrings.ctrlManageBookmarksTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Saved private bookmarks: ${student.bookmarks.size}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = {
                        onDismiss()
                        onOpenBookmarks()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open My Bookmarks") }

                if (!confirmClear) {
                    OutlinedButton(
                        onClick = { confirmClear = true },
                        enabled = student.bookmarks.isNotEmpty(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("privacy_clear_bookmarks_btn")
                    ) { Text("Clear All Bookmarks") }
                } else {
                    Button(
                        onClick = {
                            viewModel.clearAllBookmarks { ok ->
                                if (ok) onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Confirm Delete All Bookmarks") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionClose) }
        }
    )
}

@Composable
fun NotificationPrefsDialog(
    preferences: AppPreferences,
    pStrings: PrivacyStrings,
    viewModel: ScholarViewModel,
    onDismiss: () -> Unit
) {
    var studyUpdates by remember(preferences) { mutableStateOf(preferences.notifyStudyUpdates) }
    var testReminders by remember(preferences) { mutableStateOf(preferences.notifyTestReminders) }
    var uploadApprovals by remember(preferences) { mutableStateOf(preferences.notifyUploadApprovals) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pStrings.ctrlNotificationPrefsTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PreferenceToggleRow("New Study Material Updates", studyUpdates) { studyUpdates = it }
                PreferenceToggleRow("Mock Test & Practice Reminders", testReminders) { testReminders = it }
                PreferenceToggleRow("Upload Approval Alerts", uploadApprovals) { uploadApprovals = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.updateNotificationPreferences(studyUpdates, testReminders, uploadApprovals)
                    onDismiss()
                },
                modifier = Modifier.testTag("privacy_save_notifications_btn")
            ) { Text(pStrings.actionSave) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionCancel) }
        }
    )
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun PrivateUploadsSettingsDialog(
    preferences: AppPreferences,
    student: StudentPrivateState,
    pStrings: PrivacyStrings,
    viewModel: ScholarViewModel,
    onOpenMyUploads: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pStrings.ctrlPrivateUploadsTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PreferenceToggleRow(
                    label = "Keep all new PDFs & notes Private by default",
                    checked = preferences.privateUploadsByDefault,
                    onCheckedChange = { viewModel.setPrivateUploadsByDefault(it) }
                )
                HorizontalDivider()
                Text(
                    "Your Uploaded Files (${student.myUploads.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (student.myUploads.isEmpty()) {
                    Text("No uploaded PDFs or notes yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    student.myUploads.take(6).forEach { upl ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(upl.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                Text(upl.approvalStatus, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (upl.approvalStatus != "PRIVATE") {
                                TextButton(onClick = { viewModel.revertUploadToPrivate(upl.id) }) {
                                    Text("Make Private")
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        onDismiss()
                        onOpenMyUploads()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open My Uploads") }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionClose) }
        }
    )
}

@Composable
fun AccountDeletionDialog(
    user: UserEntity? = null,
    pStrings: PrivacyStrings,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    viewModel: ScholarViewModel,
    onAccountDeleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val authStrings = remember(currentLanguage) { authStringsFor(currentLanguage) }
    val usesPassword = user?.passwordHash?.isNotBlank() == true
    var password by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var pendingOtp by remember { mutableStateOf<OtpDispatch?>(null) }
    var otpInput by remember { mutableStateOf(TextFieldValue("")) }
    val otpGuard = remember { NumericInputGuard(maxLength = 6) }
    var otpError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(pStrings.ctrlDeleteAccountTitle)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (otpError != null) {
                    Text(otpError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                if (usesPassword) {
                    Text(
                        "Verify your password to submit a deletion request to Super Admin or immediately delete your account and all saved study data.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        "Verify your mobile number via OTP to request account deletion or delete your account and saved study data.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (pendingOtp == null) {
                        Button(
                            onClick = {
                                otpError = null
                                viewModel.requestAccountActionOtp(currentLanguage) { res ->
                                    res.onSuccess {
                                        pendingOtp = it
                                        otpInput = TextFieldValue("")
                                        otpGuard.reset()
                                    }.onFailure { otpError = it.message }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(authStrings.sendVerificationOtp) }
                    } else {
                        Surface(
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFF7C331))
                        ) {
                            Text(
                                text = "${authStrings.localOtpBannerPrefix}: ${pendingOtp!!.localVerificationCode}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { incoming ->
                                otpInput = otpGuard.sanitize(otpInput, incoming)
                                otpError = null
                            },
                            label = { Text(authStrings.enterOtpHint) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        if (usesPassword) {
                            viewModel.requestAccountDeletionReview(password, reason) { ok ->
                                if (ok) onDismiss()
                            }
                        } else {
                            val challenge = pendingOtp ?: return@OutlinedButton
                            viewModel.requestAccountDeletionReviewWithOtp(challenge.challengeId, otpInput.text, reason, currentLanguage) { ok ->
                                if (ok) onDismiss()
                            }
                        }
                    },
                    enabled = usesPassword || (pendingOtp != null && otpInput.text.length == 6),
                    modifier = Modifier.fillMaxWidth().testTag("privacy_request_deletion_btn")
                ) { Text("Submit Request to Admin") }
                Button(
                    onClick = {
                        if (usesPassword) {
                            viewModel.deleteAccountImmediately(password) { ok ->
                                if (ok) {
                                    onDismiss()
                                    onAccountDeleted()
                                }
                            }
                        } else {
                            val challenge = pendingOtp ?: return@Button
                            viewModel.deleteStudentAccountWithOtp(challenge.challengeId, otpInput.text, currentLanguage) { ok ->
                                if (ok) {
                                    onDismiss()
                                    onAccountDeleted()
                                }
                            }
                        }
                    },
                    enabled = usesPassword || (pendingOtp != null && otpInput.text.length == 6),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("privacy_delete_now_btn")
                ) { Text("Delete Account & Data Now") }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionCancel) }
        }
    )
}

@Composable
fun ContactSupportDialog(
    creator: CreatorProfileEntity,
    pStrings: PrivacyStrings,
    viewModel: ScholarViewModel,
    onDismiss: () -> Unit
) {
    var subject by remember { mutableStateOf("Privacy / Support Inquiry") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pStrings.ctrlContactSupportTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (creator.contactEmail.isNotBlank()) {
                    Text("Support Email: ${creator.contactEmail}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                if (creator.contactPhone.isNotBlank()) {
                    Text("Support Phone: ${creator.contactPhone}", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.submitStudentFeedback(subject, message) { ok ->
                        if (ok) onDismiss()
                    }
                },
                modifier = Modifier.testTag("privacy_send_support_btn")
            ) { Text("Send") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(pStrings.actionCancel) }
        }
    )
}
