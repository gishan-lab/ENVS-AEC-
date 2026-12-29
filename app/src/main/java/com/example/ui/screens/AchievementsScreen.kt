package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import kotlinx.coroutines.launch
import com.example.data.local.*
import com.example.domain.CertificateEligibilityStatus
import com.example.domain.CertificateEngine
import com.example.ui.AcademicCatalogState
import com.example.ui.LeaderboardEntry
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.*
import com.example.util.BrandConstants

data class BadgeCatalogItem(
    val keyPrefix: String,
    val title: String,
    val subtitle: String,
    val xpPoints: Int
)

private val BADGE_MILESTONES = listOf(
    BadgeCatalogItem("first_chapter", "First Chapter Scholar", "Complete your first syllabus chapter", 30),
    BadgeCatalogItem("audio_scholar", "Audio Learner", "Listen to notes/chapters with TTS Audio", 25),
    BadgeCatalogItem("first_mock_test", "Mock Test Challenger", "Finish a Practice or Timed Mock Test", 50),
    BadgeCatalogItem("high_scorer", "Distinction Scholar", "Score 80% or higher on a Mock Test", 100),
    BadgeCatalogItem("course_mastery_", "Course Mastery", "Complete subject modules and prepare for exam", 120)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    catalog: AcademicCatalogState,
    student: StudentPrivateState,
    allVerifiedAttempts: List<MockTestAttemptEntity>,
    leaderboard: List<LeaderboardEntry>,
    branding: BrandingSettingsEntity,
    certSettings: CertificateSettingsEntity,
    viewModel: ScholarViewModel,
    onNavigateToMockTests: () -> Unit,
    onOpenVerification: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeCertificate by remember { mutableStateOf<StudentCertificateEntity?>(null) }

    val saveCertificateDirectly: (StudentCertificateEntity) -> Unit = { cert ->
        scope.launch {
            val fileRes = com.example.util.PdfExportUtils.generateCertificatePdfFile(context, cert, certSettings)
            val file = fileRes.getOrNull()
            if (file == null) {
                Toast.makeText(context, fileRes.exceptionOrNull()?.message ?: "Certificate generation failed.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val saved = com.example.util.PdfUtils.savePdfToDownloads(
                context = context,
                sourcePath = file.absolutePath,
                fileName = "EduNova_Certificate_${cert.id}.pdf"
            )
            val msg = saved.fold(
                onSuccess = { "Saved: ${it.locationLabel}/${it.displayName}" },
                onFailure = { it.message ?: "Failed saving PDF." }
            )
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler {
        if (activeCertificate != null) activeCertificate = null else onBack()
    }

    val totalXp = student.achievements.sumOf { it.xpPoints }
    val validCertCount = student.certificates.count { it.status == "VALID" }
    val streakStats = remember(student.history, student.completions, student.attempts) {
        computeMonthlyStreakStats(
            timestamps = student.history.map { it.timestamp } +
                student.completions.map { it.completedAt } +
                student.attempts.map { it.completedAt }
        )
    }

    val examEvaluations = remember(
        catalog.publishedMockTests,
        student.examSessions,
        student.attempts,
        allVerifiedAttempts,
        student.certificates,
        certSettings
    ) {
        catalog.publishedMockTests.map { test ->
            val session = student.examSessions.firstOrNull { it.testId == test.id }
            val myAttempts = student.attempts.filter { it.testId == test.id }
            val allForTest = allVerifiedAttempts.filter { it.testId == test.id }
            val myCerts = student.certificates.filter { it.referenceId == test.id }
            test to CertificateEngine.evaluateEligibility(
                session = session,
                studentAttemptsForTest = myAttempts,
                allVerifiedAttemptsForTest = allForTest,
                certificatesForTest = myCerts,
                settings = certSettings
            )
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
                navigationIconContentColor = Color.White,
                actionIconContentColor = Color.White
            ),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 32.dp,
                        showGoldRing = true
                    )
                    Column {
                        Text("MY CERTIFICATES & XP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "$validCertCount Unlocked • Min ${certSettings.minPassPercentage}% Exam Required",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF7C331)
                        )
                    }
                }
            },
            actions = {
                TextButton(
                    onClick = { onOpenVerification("") },
                    modifier = Modifier.testTag("open_cert_verification_button")
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = "Verify", tint = Color(0xFFF7C331), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Verify", color = Color(0xFFF7C331), fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero XP + Streak KPI Strip
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2463)),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HeroMetricColumn(Icons.Default.Bolt, Color(0xFFF7C331), totalXp.toString(), "Total XP")
                        HeroMetricColumn(Icons.Default.LocalFireDepartment, Color(0xFFFF8A65), "${streakStats.currentStreak}d", "Streak")
                        HeroMetricColumn(Icons.Default.CalendarToday, Color(0xFF81D4FA), streakStats.activeDaysThisMonth.size.toString(), "Active Days")
                        HeroMetricColumn(Icons.Default.WorkspacePremium, Color(0xFF80CBC4), validCertCount.toString(), "Certificates")
                    }
                }
            }

            // MY CERTIFICATES Header + Verify shortcut
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("MY CERTIFICATES", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "Certificates unlock strictly after exam submission (${certSettings.minPassPercentage}%+ pass).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenVerification("") },
                        modifier = Modifier.testTag("my_certs_verify_button")
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Verify ID")
                    }
                }
            }

            items(examEvaluations, key = { (test, _) -> test.id }) { (test, eval) ->
                val validCert = eval.certificate?.takeIf { eval.status == CertificateEligibilityStatus.UNLOCKED_ELIGIBLE }
                if (validCert != null) {
                    val issueDate = remember(validCert.issuedAt) { CertificateEngine.formatCertificateDate(validCert.issuedAt) }
                    val marksStr = if (validCert.totalMarks > 0) {
                        "${validCert.marksObtained}/${validCert.totalMarks} (${validCert.percentage}%)"
                    } else validCert.scoreSummary

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.5.dp, Color(0xFFF7C331)),
                        modifier = Modifier.fillMaxWidth().testTag("certificate_unlocked_${test.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(color = Color(0xFFDCF6E8), shape = CircleShape, modifier = Modifier.size(42.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF0E7C5B))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(test.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "$marksStr  •  Rank #${eval.liveRank ?: validCert.rank}  •  $issueDate",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF0E7C5B),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "Certificate ID: ${validCert.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AuthorizedSignatureImage(
                                    customSignaturePath = certSettings.customSignaturePath,
                                    modifier = Modifier.width(90.dp).height(34.dp)
                                )
                                Text(
                                    "${certSettings.signatureLabel} • ${certSettings.signatoryOrg}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { activeCertificate = validCert },
                                    modifier = Modifier.weight(1f).testTag("get_certificate_btn_${validCert.id}")
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("View Certificate")
                                }
                                OutlinedButton(
                                    onClick = { saveCertificateDirectly(validCert) },
                                    modifier = Modifier.weight(1f).testTag("download_certificate_pdf_btn_${validCert.id}")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Download PDF")
                                }
                            }
                        }
                    }
                } else {
                    val isRevoked = eval.status == CertificateEligibilityStatus.REVOKED
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isRevoked) Color(0xFFFFF4F4) else MaterialTheme.colorScheme.surface
                        ),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(
                            1.dp,
                            if (isRevoked) Color(0xFFD93025) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("certificate_locked_${test.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = if (isRevoked) Color(0xFFFCE8E6) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isRevoked) Icons.Default.Block else Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = if (isRevoked) Color(0xFFD93025) else Color(0xFF071D4E)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(test.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Exam Status: ${eval.completionStatus.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = eval.lockReason,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isRevoked) Color(0xFFD93025) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Strictly NO Download PDF button when locked or revoked!
                            if (!isRevoked) {
                                OutlinedButton(
                                    onClick = onNavigateToMockTests,
                                    modifier = Modifier.fillMaxWidth().testTag("locked_take_exam_${test.id}")
                                ) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Go to Examination")
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Study Streak Calendar
            item { MonthlyStreakCalendarCard(streakStats = streakStats) }

            // Achievement Badges
            item { Text("Achievement Badges", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            items(BADGE_MILESTONES) { badge ->
                val unlocked = student.achievements.firstOrNull {
                    it.badgeKey == badge.keyPrefix || it.badgeKey.startsWith(badge.keyPrefix)
                }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked != null) Color(0xFFFFFAEB) else MaterialTheme.colorScheme.surface
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (unlocked != null) Color(0xFFF7C331) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (unlocked != null) Icons.Default.MilitaryTech else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked != null) Color(0xFF071D4E) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(badge.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            color = if (unlocked != null) Color(0xFFDCF6E8) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = if (unlocked != null) "+${unlocked.xpPoints} XP ✓" else "+${badge.xpPoints} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked != null) Color(0xFF0E7C5B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Leaderboard
            item { LeaderboardCard(leaderboard = leaderboard) }
        }
    }

    activeCertificate?.let { cert ->
        CertificatePreviewDialog(
            cert = cert,
            branding = branding,
            certSettings = certSettings,
            onDownloadPdf = {
                saveCertificateDirectly(cert)
            },
            onShare = {
                val shareText = buildString {
                    appendLine("Certificate of Achievement — ${BrandConstants.COLLEGE_NAME}")
                    appendLine("${BrandConstants.PLATFORM_TITLE} (${BrandConstants.MOTTO})")
                    appendLine("Student: ${cert.studentName}")
                    appendLine("Exam: ${cert.examTitle.ifBlank { cert.title }}")
                    appendLine("Marks: ${cert.marksObtained}/${cert.totalMarks} (${cert.percentage}%) • Rank #${cert.rank}")
                    appendLine("Certificate ID: ${cert.id}")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Certificate: ${cert.title}")
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(intent, "Share Certificate"))
            },
            onVerifyClick = {
                val id = cert.id
                activeCertificate = null
                onOpenVerification(id)
            },
            onDismiss = { activeCertificate = null }
        )
    }
}
