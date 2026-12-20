package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentCertificateEntity
import com.example.domain.CertificateVerificationResult
import com.example.domain.VerificationValidity
import com.example.ui.ScholarViewModel
import com.example.ui.components.CollegeCrestLogo
import com.example.util.BrandConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateVerificationScreen(
    initialQueryId: String = "",
    myCertificates: List<StudentCertificateEntity>,
    viewModel: ScholarViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var inputText by remember(initialQueryId) { mutableStateOf(initialQueryId) }
    var result by remember { mutableStateOf<CertificateVerificationResult?>(null) }
    var isChecking by remember { mutableStateOf(false) }

    fun runVerify(rawInput: String) {
        val extracted = extractCertificateId(rawInput)
        inputText = extracted
        isChecking = true
        viewModel.verifyCertificate(extracted) { res ->
            result = res
            isChecking = false
        }
    }

    LaunchedEffect(initialQueryId) {
        if (initialQueryId.isNotBlank()) {
            runVerify(initialQueryId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF071D4E),
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            ),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("verify_cert_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = null,
                        size = 32.dp,
                        showGoldRing = true
                    )
                    Column {
                        Text("Verify Certificate", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${BrandConstants.PLATFORM_TITLE} Authenticity Registry",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF7C331)
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFF071D4E))
                        Text("Public Certificate Lookup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Enter a Certificate ID or paste a verification URL to confirm whether a certificate is Valid, Revoked, or Invalid. Personal contact details remain protected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Certificate ID or Verification URL") },
                        placeholder = { Text("e.g. ENVS-2026-ECON-A1B2C3D4") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("verify_cert_id_input")
                    )

                    if (myCertificates.isNotEmpty()) {
                        Text("Your Issued Certificate IDs:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            myCertificates.forEach { cert ->
                                AssistChip(
                                    onClick = { runVerify(cert.id) },
                                    label = { Text(cert.id, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { runVerify(inputText) },
                        enabled = !isChecking,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("verify_cert_submit_button")
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isChecking) "Verifying..." else "Verify Authenticity")
                    }
                }
            }

            result?.let { res ->
                VerificationResultCard(res = res)
            }
        }
    }
}

@Composable
private fun VerificationResultCard(res: CertificateVerificationResult) {
    val (bgColor, borderColor, badgeBg, badgeFg, icon) = when (res.validity) {
        VerificationValidity.VALID -> VerificationPalette(
            bg = Color(0xFFF3FBF7),
            border = Color(0xFF0E7C5B),
            badgeBg = Color(0xFFDCF6E8),
            badgeFg = Color(0xFF0E7C5B),
            icon = Icons.Default.Verified
        )
        VerificationValidity.REVOKED -> VerificationPalette(
            bg = Color(0xFFFFF4F4),
            border = Color(0xFFD93025),
            badgeBg = Color(0xFFFCE8E6),
            badgeFg = Color(0xFFD93025),
            icon = Icons.Default.Block
        )
        VerificationValidity.INVALID -> VerificationPalette(
            bg = Color(0xFFFFF9EB),
            border = Color(0xFFD99800),
            badgeBg = Color(0xFFFFF0C4),
            badgeFg = Color(0xFF8A5D00),
            icon = Icons.Default.ErrorOutline
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.5.dp, borderColor),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("verification_result_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = badgeBg, shape = CircleShape, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = badgeFg)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (res.validity) {
                            VerificationValidity.VALID -> "STATUS: VALID CERTIFICATE"
                            VerificationValidity.REVOKED -> "STATUS: REVOKED CERTIFICATE"
                            VerificationValidity.INVALID -> "STATUS: INVALID CERTIFICATE ID"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg
                    )
                    Text(res.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF344054))
                }
            }

            if (res.validity != VerificationValidity.INVALID) {
                HorizontalDivider(color = borderColor.copy(alpha = 0.25f))
                VerificationFieldRow("Certificate ID", res.certificateId)
                VerificationFieldRow("Student Name", res.studentName)
                if (res.courseName.isNotBlank()) VerificationFieldRow("Course", res.courseName)
                if (res.universityName.isNotBlank()) VerificationFieldRow("University", res.universityName)
                if (res.semesterTitle.isNotBlank()) VerificationFieldRow("Semester", res.semesterTitle)
                if (res.subjectName.isNotBlank()) VerificationFieldRow("Subject", res.subjectName)
                VerificationFieldRow("Examination", res.examTitle)
                VerificationFieldRow("Marks & Percentage", "${res.marksObtained} / ${res.totalMarks} (${res.percentage}%)")
                VerificationFieldRow("Rank", if (res.rank > 0) "Rank #${res.rank}" else "Verified")
                VerificationFieldRow("Issue Date", res.issuedDateFormatted)
                if (res.validity == VerificationValidity.REVOKED && !res.revokedReason.isNullOrBlank()) {
                    VerificationFieldRow("Revocation Reason", res.revokedReason)
                }
            } else if (res.certificateId.isNotBlank()) {
                Text(
                    text = "Checked ID: ${res.certificateId}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF5A667D),
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

@Composable
private fun VerificationFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF5A667D), modifier = Modifier.weight(0.42f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B1528), modifier = Modifier.weight(0.58f))
    }
}

private data class VerificationPalette(
    val bg: Color,
    val border: Color,
    val badgeBg: Color,
    val badgeFg: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun extractCertificateId(raw: String): String {
    val trimmed = raw.trim()
    val idx = trimmed.indexOf("id=", ignoreCase = true)
    return if (idx >= 0) trimmed.substring(idx + 3).substringBefore('&').trim() else trimmed
}
