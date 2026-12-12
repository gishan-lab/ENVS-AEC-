package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.CertificateSettingsEntity
import com.example.data.local.StudentCertificateEntity
import com.example.domain.CertificateEngine
import com.example.util.BrandConstants
import com.example.util.CertificateQrCode

@Composable
fun CertificatePreviewDialog(
    cert: StudentCertificateEntity,
    branding: BrandingSettingsEntity,
    certSettings: CertificateSettingsEntity,
    onDownloadPdf: () -> Unit,
    onShare: () -> Unit,
    onVerifyClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val issueDateStr = remember(cert.issuedAt) {
        CertificateEngine.formatCertificateDate(cert.issuedAt)
    }
    val verifyUrl = remember(cert.id, cert.verificationUrl) {
        cert.verificationUrl.ifBlank { CertificateEngine.buildVerificationUrl(cert.id) }
    }
    val examTitle = cert.examTitle.ifBlank { cert.title }
    val marksText = if (cert.totalMarks > 0) {
        "${cert.marksObtained}/${cert.totalMarks} (${cert.percentage}%)"
    } else cert.scoreSummary
    val rankText = if (cert.rank > 0) "Rank #${cert.rank}" else "Verified Merit"
    val isClassic = certSettings.designTheme == "CLASSIC_CREST"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 600.dp)
                .border(4.dp, Color(0xFF071D4E), MaterialTheme.shapes.extraLarge)
                .padding(4.dp)
                .border(
                    width = if (isClassic) 2.5.dp else 1.5.dp,
                    color = Color(0xFFF7C331),
                    shape = MaterialTheme.shapes.large
                )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header with Crest Logo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF071D4E), Color(0xFF143B8F))
                            )
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CollegeCrestLogo(logoPath = branding.activeLogoPath, size = 50.dp, showGoldRing = true)
                        Column {
                            Text(
                                text = BrandConstants.COLLEGE_NAME,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF7C331),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = BrandConstants.PLATFORM_TITLE,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = BrandConstants.PLATFORM_SUBTITLE,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD6E4FF)
                            )
                        }
                    }
                }

                Text(
                    text = "CERTIFICATE OF ACHIEVEMENT",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF071D4E),
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(color = Color(0xFFF7C331), thickness = 2.dp, modifier = Modifier.width(140.dp))

                Text(
                    text = "THIS CERTIFICATE IS PROUDLY PRESENTED TO",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5A667D),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = cert.studentName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A2463),
                    textAlign = TextAlign.Center
                )

                val acadDetails = listOfNotNull(
                    cert.courseName.takeIf { it.isNotBlank() },
                    cert.universityName.takeIf { it.isNotBlank() },
                    cert.semesterTitle.takeIf { it.isNotBlank() },
                    cert.subjectName.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (acadDetails.isNotBlank()) {
                    Text(
                        text = acadDetails,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF3E4B63),
                        textAlign = TextAlign.Center
                    )
                }

                Text("for verified achievement in", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5A667D))
                Text(
                    text = examTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF071D4E),
                    textAlign = TextAlign.Center
                )

                // Marks, Percentage, and Rank Strip
                Surface(
                    color = Color(0xFFF1F6FF),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, Color(0xFFD4DDEE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Verified Marks", style = MaterialTheme.typography.labelSmall, color = Color(0xFF5A667D))
                            Text(marksText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0E7C5B))
                        }
                        VerticalDivider(modifier = Modifier.height(28.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Merit Rank", style = MaterialTheme.typography.labelSmall, color = Color(0xFF5A667D))
                            Text(rankText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF071D4E))
                        }
                    }
                }

                // Bottom QR + Metadata + Uploaded HD Signature Row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        CertificateQrCode(payload = verifyUrl, size = 64.dp)
                        Text(
                            text = "ID: ${cert.id}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF071D4E)
                        )
                        Text(
                            text = "Issued: $issueDateStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF5A667D)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        AuthorizedSignatureImage(
                            customSignaturePath = certSettings.customSignaturePath,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("certificate_preview_signature")
                        )
                        HorizontalDivider(color = Color(0xFFC99210), thickness = 1.dp, modifier = Modifier.padding(vertical = 3.dp))
                        Text(
                            text = certSettings.signatureLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF071D4E),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = certSettings.signatoryOrg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF5A667D),
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "Digital platform merit certificate for ENVS / AEC® coursework. Does not constitute an official university degree transcript.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7A8599),
                    textAlign = TextAlign.Center
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share")
                    }
                    OutlinedButton(onClick = onVerifyClick, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Verify")
                    }
                }
                Button(
                    onClick = onDownloadPdf,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_download_cert_pdf")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download Certificate PDF")
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    }
}
