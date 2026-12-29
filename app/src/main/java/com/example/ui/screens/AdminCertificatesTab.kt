package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.CertificateEngine
import com.example.ui.AcademicCatalogState
import com.example.ui.AdminDashboardState
import com.example.ui.ScholarViewModel
import com.example.ui.components.AuthorizedSignatureImage
import com.example.ui.components.CertificatePreviewDialog
import com.example.util.PdfExportUtils
import kotlinx.coroutines.launch

@Composable
fun AdminCertificatesTab(
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
    branding: BrandingSettingsEntity,
    certSettings: CertificateSettingsEntity,
    viewModel: ScholarViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var minPassInput by remember(certSettings.minPassPercentage) {
        mutableStateOf(certSettings.minPassPercentage.toString())
    }
    var selectedTheme by remember(certSettings.designTheme) {
        mutableStateOf(certSettings.designTheme)
    }

    var revokeTarget by remember { mutableStateOf<StudentCertificateEntity?>(null) }
    var revokeReason by remember { mutableStateOf("") }

    var editScoreTarget by remember { mutableStateOf<MockTestAttemptEntity?>(null) }
    var newScoreInput by remember { mutableStateOf("") }
    var correctionReason by remember { mutableStateOf("") }

    var previewCert by remember { mutableStateOf<StudentCertificateEntity?>(null) }

    val signaturePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.adminPickAndSaveSignature(context, uri)
        }
    }

    val downloadAdminReportDirectly: () -> Unit = {
        scope.launch {
            val body = buildString {
                appendLine("OFFICIAL EXAMINATION RESULTS & CERTIFICATE REGISTRY REPORT")
                appendLine("Generated: ${com.example.domain.CertificateEngine.formatCertificateDate(System.currentTimeMillis())}")
                appendLine("Total Verified Submissions: ${adminState.allAttempts.count { it.isVerified }}")
                appendLine("Issued Certificates: ${adminState.allCertificates.size} (Valid: ${adminState.allCertificates.count { it.status == "VALID" }}, Revoked: ${adminState.allCertificates.count { it.status == "REVOKED" }})")
                appendLine()
                appendLine("ISSUED CERTIFICATES & AUTOMATIC RANKINGS")
                appendLine("------------------------------------------------------------")
                if (adminState.allCertificates.isEmpty()) {
                    appendLine("No certificates issued yet.")
                } else {
                    adminState.allCertificates
                        .sortedWith(compareBy<StudentCertificateEntity> { it.examTitle.ifBlank { it.title } }.thenBy { it.rank })
                        .forEach { cert ->
                            val examName = cert.examTitle.ifBlank { cert.title }
                            val dateStr = com.example.domain.CertificateEngine.formatCertificateDate(cert.issuedAt)
                            appendLine(
                                "ID: ${cert.id} | Status: ${cert.status} | Rank: #${cert.rank} | " +
                                    "Student: ${cert.studentName} | Exam: $examName | " +
                                    "Marks: ${cert.marksObtained}/${cert.totalMarks} (${cert.percentage}%) | Issued: $dateStr"
                            )
                            if (!cert.revokedReason.isNullOrBlank()) {
                                appendLine("   Revocation Reason: ${cert.revokedReason}")
                            }
                        }
                }
            }
            val fileRes = PdfExportUtils.generateFormattedDocumentPdfFile(
                context = context,
                fileNamePrefix = "EduNova_Certificate_Report",
                heading = "Super Admin Certificate & Ranking Report",
                subtitle = "${com.example.util.BrandConstants.COLLEGE_NAME} • ${com.example.util.BrandConstants.PLATFORM_TITLE}",
                body = body
            )
            val file = fileRes.getOrNull()
            if (file == null) {
                Toast.makeText(context, "Report export failed.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val saved = com.example.util.PdfUtils.savePdfToDownloads(
                context = context,
                sourcePath = file.absolutePath,
                fileName = "EduNova_Certificate_Report.pdf"
            )
            val msg = saved.fold(
                onSuccess = { "Saved: ${it.locationLabel}/${it.displayName}" },
                onFailure = { it.message ?: "Report export failed." }
            )
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val downloadSingleCertDirectly: (StudentCertificateEntity) -> Unit = { c ->
        scope.launch {
            val fileRes = PdfExportUtils.generateCertificatePdfFile(context, c, certSettings)
            val file = fileRes.getOrNull()
            if (file == null) {
                Toast.makeText(context, "Failed saving PDF.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val saved = com.example.util.PdfUtils.savePdfToDownloads(
                context = context,
                sourcePath = file.absolutePath,
                fileName = "EduNova_Certificate_${c.id}.pdf"
            )
            val msg = saved.fold(
                onSuccess = { "Saved: ${it.locationLabel}/${it.displayName}" },
                onFailure = { it.message ?: "Failed saving PDF." }
            )
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val usersById = remember(adminState.allUsers) { adminState.allUsers.associateBy { it.id } }
    val filteredCerts = remember(adminState.allCertificates, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) adminState.allCertificates
        else adminState.allCertificates.filter {
            it.studentName.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true) ||
                it.examTitle.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Admin Header & Report Export
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF071D4E)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Certificate, Signature & Ranking Controls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Valid: ${adminState.allCertificates.count { it.status == "VALID" }} • " +
                            "Revoked: ${adminState.allCertificates.count { it.status == "REVOKED" }} • " +
                            "Exam Sessions: ${adminState.allExamSessions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF7C331)
                    )
                    Button(
                        onClick = downloadAdminReportDirectly,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF7C331), contentColor = Color(0xFF071D4E)),
                        modifier = Modifier.fillMaxWidth().testTag("admin_export_cert_report_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Download Admin Certificate & Rank Report (PDF)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Signature, Design & Eligibility Rules
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Authorized Signatory & Eligibility Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Surface(
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD4DDEE)),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AuthorizedSignatureImage(
                                customSignaturePath = certSettings.customSignaturePath,
                                modifier = Modifier.fillMaxWidth().height(64.dp)
                            )
                            Text(
                                "${certSettings.signatureLabel} • ${certSettings.signatoryOrg}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF071D4E)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                signaturePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).testTag("admin_replace_signature_btn")
                        ) {
                            Icon(Icons.Default.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Replace Signature")
                        }
                        if (certSettings.customSignaturePath != null) {
                            TextButton(
                                onClick = { viewModel.adminRestoreDefaultSignature() },
                                modifier = Modifier.weight(1f)
                            ) { Text("Restore Original") }
                        }
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = minPassInput,
                        onValueChange = { minPassInput = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Minimum Pass Percentage (%)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_min_pass_input")
                    )

                    Text("Certificate Border Design Theme", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedTheme == "ROYAL_GOLD",
                            onClick = { selectedTheme = "ROYAL_GOLD" },
                            label = { Text("Royal Navy & Gold") }
                        )
                        FilterChip(
                            selected = selectedTheme == "CLASSIC_CREST",
                            onClick = { selectedTheme = "CLASSIC_CREST" },
                            label = { Text("Classic Double Crest") }
                        )
                    }

                    Button(
                        onClick = {
                            val passPct = minPassInput.toIntOrNull() ?: 50
                            viewModel.adminUpdateCertificateSettings(passPct, selectedTheme)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_cert_settings_btn")
                    ) { Text("Save Eligibility & Design Settings") }
                }
            }
        }

        // Automatic Exam Rankings & Completion Summary
        item { Text("Automatic Exam Rankings & Completion", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }

        items(catalog.publishedMockTests, key = { "rank_${it.id}" }) { test ->
            val testAttempts = adminState.allAttempts.filter { it.testId == test.id && it.isVerified }
            val testSessions = adminState.allExamSessions.filter { it.testId == test.id }
            val inProgressCount = testSessions.count { it.status == "STARTED" }
            val submittedCount = testAttempts.map { it.userId }.distinct().size
            val ranks = CertificateEngine.computeRanksByBestScore(testAttempts)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(test.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Submitted Students: $submittedCount • In Progress: $inProgressCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (ranks.isEmpty()) {
                        Text("No verified submissions yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        ranks.entries.sortedBy { it.value }.forEach { (uid, rank) ->
                            val best = testAttempts.filter { it.userId == uid }.maxByOrNull { it.score }
                            val name = usersById[uid]?.fullName ?: "Student"
                            if (best != null) {
                                val pct = CertificateEngine.calculatePercentage(best.score, best.totalMarks)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Rank #$rank • $name", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${best.score}/${best.totalMarks} ($pct%)", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0E7C5B))
                                        TextButton(
                                            onClick = {
                                                editScoreTarget = best
                                                newScoreInput = best.score.toString()
                                                correctionReason = ""
                                            }
                                        ) { Text("Correct Marks") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Issued Certificates Search & Management
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Issued Certificates Registry (${filteredCerts.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by student name or Certificate ID") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_cert_search_input")
                )
            }
        }

        if (filteredCerts.isEmpty()) {
            item {
                EmptyIllustrationCard("No certificates match your search yet.")
            }
        } else {
            items(filteredCerts, key = { it.id }) { cert ->
                val isRevoked = cert.status == "REVOKED"
                val issueDate = CertificateEngine.formatCertificateDate(cert.issuedAt)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isRevoked) Color(0xFFFFF4F4) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isRevoked) Color(0xFFD93025) else Color(0xFFF7C331)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().testTag("admin_cert_card_${cert.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(cert.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(
                                color = if (isRevoked) Color(0xFFFCE8E6) else Color(0xFFDCF6E8),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = cert.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRevoked) Color(0xFFD93025) else Color(0xFF0E7C5B),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(cert.examTitle.ifBlank { cert.title }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "ID: ${cert.id} • Marks: ${cert.marksObtained}/${cert.totalMarks} (${cert.percentage}%) • Rank #${cert.rank}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("Issued: $issueDate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isRevoked && !cert.revokedReason.isNullOrBlank()) {
                            Text("Revoked Reason: ${cert.revokedReason}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD93025))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { previewCert = cert },
                                modifier = Modifier.weight(1f)
                            ) { Text("Preview") }
                            if (!isRevoked) {
                                OutlinedButton(
                                    onClick = {
                                        revokeTarget = cert
                                        revokeReason = ""
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.weight(1f).testTag("admin_revoke_btn_${cert.id}")
                                ) { Text("Revoke") }
                            }
                        }
                    }
                }
            }
        }
    }

    revokeTarget?.let { cert ->
        AlertDialog(
            onDismissRequest = { revokeTarget = null },
            title = { Text("Revoke Certificate?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Revoking ${cert.id} for ${cert.studentName}. This action is permanent and logged.")
                    OutlinedTextField(
                        value = revokeReason,
                        onValueChange = { revokeReason = it },
                        label = { Text("Revocation Reason (required)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminRevokeCertificate(cert.id, revokeReason)
                        revokeTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Confirm Revoke") }
            },
            dismissButton = {
                TextButton(onClick = { revokeTarget = null }) { Text("Cancel") }
            }
        )
    }

    editScoreTarget?.let { att ->
        AlertDialog(
            onDismissRequest = { editScoreTarget = null },
            title = { Text("Authorized Mark Correction & Reissue") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Exam: ${att.testTitle} (Max ${att.totalMarks})")
                    OutlinedTextField(
                        value = newScoreInput,
                        onValueChange = { newScoreInput = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Corrected Score (0..${att.totalMarks})") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = correctionReason,
                        onValueChange = { correctionReason = it },
                        label = { Text("Audit Reason (required)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = newScoreInput.toIntOrNull() ?: att.score
                        viewModel.adminCorrectScoreAndReissue(att.id, updated, correctionReason)
                        editScoreTarget = null
                    }
                ) { Text("Update & Reissue") }
            },
            dismissButton = {
                TextButton(onClick = { editScoreTarget = null }) { Text("Cancel") }
            }
        )
    }

    previewCert?.let { cert ->
        CertificatePreviewDialog(
            cert = cert,
            branding = branding,
            certSettings = certSettings,
            onDownloadPdf = {
                downloadSingleCertDirectly(cert)
            },
            onShare = {},
            onVerifyClick = { previewCert = null },
            onDismiss = { previewCert = null }
        )
    }
}
