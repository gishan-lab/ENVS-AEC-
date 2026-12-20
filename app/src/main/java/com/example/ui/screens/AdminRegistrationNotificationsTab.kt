package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.local.RegistrationNotificationEntity
import com.example.data.model.UserRole
import com.example.network.RegistrationEmailConstants
import com.example.ui.AdminDashboardState
import com.example.ui.ScholarViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class RegNotifFilter(val label: String) {
    ALL("All"),
    FAILED("Failed"),
    PENDING("Pending"),
    SENT("Sent")
}

@Composable
fun AdminRegistrationNotificationsTab(
    adminState: AdminDashboardState,
    viewModel: ScholarViewModel,
    isBusy: Boolean
) {
    val logs = adminState.registrationNotifications
    val totalStudents = adminState.allUsers.count { it.role == UserRole.STUDENT.name }
    val dayAgo = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
    val newRegistrationsCount = logs.count { it.registeredAt >= dayAgo }
    val sentCount = logs.count { it.emailStatus == RegistrationEmailConstants.STATUS_SENT }
    val failedCount = logs.count { it.emailStatus == RegistrationEmailConstants.STATUS_FAILED }
    val pendingCount = logs.count { it.emailStatus == RegistrationEmailConstants.STATUS_PENDING }

    var filter by remember { mutableStateOf(RegNotifFilter.ALL) }
    val filteredLogs = remember(logs, filter) {
        when (filter) {
            RegNotifFilter.ALL -> logs
            RegNotifFilter.FAILED -> logs.filter { it.emailStatus == RegistrationEmailConstants.STATUS_FAILED }
            RegNotifFilter.PENDING -> logs.filter { it.emailStatus == RegistrationEmailConstants.STATUS_PENDING }
            RegNotifFilter.SENT -> logs.filter { it.emailStatus == RegistrationEmailConstants.STATUS_SENT }
        }
    }

    val endpointConfigured = remember {
        val url = BuildConfig.REGISTRATION_APPS_SCRIPT_URL.trim()
        val secret = BuildConfig.REGISTRATION_WEBHOOK_SECRET.trim()
        url.startsWith("https://") &&
            !url.contains("YOUR_", ignoreCase = true) &&
            secret.isNotBlank() &&
            !secret.contains("YOUR_", ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_registration_notifications_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // KPI Summary Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RegKpiTile(
                    label = "Total Registrations",
                    value = maxOf(totalStudents, logs.size).toString(),
                    accent = Color(0xFF0A2E73),
                    modifier = Modifier.weight(1f)
                )
                RegKpiTile(
                    label = "New (24h)",
                    value = newRegistrationsCount.toString(),
                    accent = Color(0xFF1967D2),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RegKpiTile(
                    label = "Emails Sent",
                    value = sentCount.toString(),
                    accent = Color(0xFF0E7C5B),
                    modifier = Modifier.weight(1f)
                )
                RegKpiTile(
                    label = "Pending",
                    value = pendingCount.toString(),
                    accent = Color(0xFFB45309),
                    modifier = Modifier.weight(1f)
                )
                RegKpiTile(
                    label = "Failed",
                    value = failedCount.toString(),
                    accent = Color(0xFFC62828),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Delivery Configuration Status Banner (No client key inputs; configured via AI Studio Secrets)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (endpointConfigured) Color(0xFFE8F7EE) else Color(0xFFFFF8E1)
                ),
                border = BorderStroke(
                    1.dp,
                    if (endpointConfigured) Color(0xFF0E7C5B).copy(alpha = 0.4f) else Color(0xFFF7C331)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (endpointConfigured) Icons.Default.MarkEmailRead else Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = if (endpointConfigured) Color(0xFF0E7C5B) else Color(0xFFB45309)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (endpointConfigured) {
                                "Google Apps Script Gmail Webhook Connected"
                            } else {
                                "Google Apps Script Webhook Not Yet Configured"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF071D4E)
                        )
                        Text(
                            text = "Recipient: ${RegistrationEmailConstants.ADMIN_RECIPIENT_EMAIL} • " +
                                if (endpointConfigured) {
                                    "Automatic email alerts are enabled for new student registrations."
                                } else {
                                    "Add REGISTRATION_APPS_SCRIPT_URL and REGISTRATION_WEBHOOK_SECRET in the AI Studio Secrets panel, then use Retry on failed logs."
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }

        // Status Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RegNotifFilter.entries.forEach { entry ->
                    FilterChip(
                        selected = filter == entry,
                        onClick = { filter = entry },
                        label = { Text(entry.label) },
                        modifier = Modifier.testTag("reg_notif_filter_${entry.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No registration notification records found",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "New student registrations will automatically appear here with live Gmail delivery status.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredLogs, key = { it.id }) { item ->
                RegistrationNotificationLogCard(
                    item = item,
                    isBusy = isBusy,
                    onRetry = { viewModel.adminRetryRegistrationNotification(item.id) }
                )
            }
        }
    }
}

@Composable
private fun RegKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RegistrationNotificationLogCard(
    item: RegistrationNotificationEntity,
    isBusy: Boolean,
    onRetry: () -> Unit
) {
    val isSent = item.emailStatus == RegistrationEmailConstants.STATUS_SENT
    val isFailed = item.emailStatus == RegistrationEmailConstants.STATUS_FAILED

    val badgeBg = when {
        isSent -> Color(0xFFE8F7EE)
        isFailed -> Color(0xFFFFEFEF)
        else -> Color(0xFFFFF8E1)
    }
    val badgeFg = when {
        isSent -> Color(0xFF0E7C5B)
        isFailed -> Color(0xFFC62828)
        else -> Color(0xFFB45309)
    }
    val formattedRegTime = remember(item.registeredAt) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(item.registeredAt))
    }
    val courseSem = listOfNotNull(
        item.courseName.takeIf { it.isNotBlank() },
        item.semesterTitle.takeIf { it.isNotBlank() }
    ).joinToString(" • ").ifBlank { "Standard Enrollment" }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (isFailed) Color(0xFFE53935).copy(alpha = 0.35f) else Color(0xFFD6E2F5)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reg_notif_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.studentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ID: ${item.studentId} • Mobile: ${item.mobileNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = item.emailStatus,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "$courseSem • Registered: $formattedRegTime",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )

            if (item.statusMessage.isNotBlank()) {
                Text(
                    text = "Status: ${item.statusMessage} (Attempts: ${item.attemptCount})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFailed) Color(0xFFB71C1C) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isSent) {
                Button(
                    onClick = onRetry,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0A2E73),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("retry_reg_email_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Retry Failed Email",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFailed) "Retry Failed Email" else "Send Email Now",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
