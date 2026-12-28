package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.cloud.*
import com.example.data.local.BrandingSettingsEntity
import com.example.data.local.UserEntity
import com.example.ui.components.AuroraConstellationBackdrop
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.HolographicBorderCard
import com.example.ui.components.PulseOrbitPill
import com.example.ui.components.ResponsiveContentFrame
import com.example.util.BrandConstants
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun RegistrationPaymentGateScreen(
    localUser: UserEntity,
    firebaseUser: FirebaseUser?,
    registration: CloudRegistration?,
    paymentConfig: PaymentConfig,
    isLoadingRegistration: Boolean,
    branding: BrandingSettingsEntity,
    languageCode: String,
    registrationRepo: RegistrationRepository,
    onBackToLocalAuth: () -> Unit,
    onAdminBypass: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isBn = languageCode == "bn"

    var isSigningIn by remember { mutableStateOf(false) }
    var isSubmittingUtr by remember { mutableStateOf(false) }
    var isVerifyingCode by remember { mutableStateOf(false) }

    var utrInput by remember(registration?.utr) { mutableStateOf(registration?.utr.orEmpty()) }
    var phoneInput by remember(localUser.phone, registration?.phone) {
        mutableStateOf(registration?.phone?.takeIf { it.isNotBlank() } ?: localUser.phone.orEmpty())
    }
    var sixDigitCodeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val feeAmount = (paymentConfig.feeAmount.takeIf { it > 0 } ?: DEFAULT_REGISTRATION_FEE_INR)
    val upiId = paymentConfig.ownerUpiId.trim()
    val payeeName = paymentConfig.payeeName.ifBlank { "EduNova" }
    val shortUid = firebaseUser?.uid?.take(8)?.uppercase().orEmpty()
    val status = registration?.paymentStatus ?: PAYMENT_STATUS_PENDING

    LaunchedEffect(firebaseUser?.email, firebaseUser?.isEmailVerified, registration?.paymentStatus) {
        val fb = firebaseUser
        if (fb != null && isAdminOwnerEmail(fb.email) && fb.isEmailVerified) {
            onAdminBypass()
        } else if (registration?.paymentStatus == PAYMENT_STATUS_PAID) {
            onUnlocked()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF051640),
                        Color(0xFF0C2A72),
                        EnvsBrandPalette.pageCanvas()
                    ),
                    startY = 0f,
                    endY = 900f
                )
            )
    ) {
        AuroraConstellationBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .align(Alignment.TopCenter),
            intensity = 1.05f
        )
        ResponsiveContentFrame(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Brand Banner
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 76.dp,
                        showGoldRing = true
                    )
                    Text(
                        text = BrandConstants.PLATFORM_TITLE,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    PulseOrbitPill(
                        label = if (isBn) "রেজিস্ট্রেশন ফি • মাত্র ₹$feeAmount (একবার)" else "ONE-TIME REGISTRATION • ₹$feeAmount",
                        dotColor = EnvsBrandPalette.GoldBright,
                        backgroundColor = EnvsBrandPalette.GoldBright.copy(alpha = 0.22f),
                        contentColor = Color(0xFFFFF4C2)
                    )
                }

                // Error / Success feedback
                AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFB91C1C))
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7F1D1D),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = !successMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.dp, Color(0xFF16A34A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF15803D))
                            Text(
                                text = successMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF14532D),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (firebaseUser == null) {
                    // Step 1: Google Sign-In (Gmail required for database sync & 6-digit code)
                    HolographicBorderCard(
                        cornerRadius = 24.dp,
                        borderWidth = 1.8.dp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1D4ED8).copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MarkEmailRead,
                                    contentDescription = "Verify Gmail",
                                    tint = Color(0xFF1D4ED8),
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Text(
                                text = if (isBn) "প্রথমে আপনার Gmail দিয়ে সাইন ইন করুন" else "Step 1: Verify Your Gmail Account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (isBn) {
                                    "₹$feeAmount রেজিস্ট্রেশন ফি দেওয়ার পর আপনার Gmail-এ ৬ সংখ্যার ভেরিফিকেশন কোড পাঠানো হবে এবং আপনার স্টাডি ডেটা সুরক্ষিতভাবে ডেটাবেসে সেভ হবে।"
                                } else {
                                    "Your Gmail receives the 6-digit unlock code after the ₹$feeAmount registration payment and links your progress securely to the database."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = {
                                    isSigningIn = true
                                    errorMessage = null
                                    successMessage = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            successMessage = if (isBn) "Gmail সফলভাবে যুক্ত হয়েছে!" else "Gmail verified!"
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            isSigningIn = false
                                        }
                                    )
                                },
                                enabled = !isSigningIn,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0E348A),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("gate_google_sign_in_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                } else {
                                    Icon(Icons.Default.AccountCircle, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (isBn) "Google (Gmail) দিয়ে এগিয়ে যান" else "Continue with Google (Gmail)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }

                            TextButton(
                                onClick = onBackToLocalAuth,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("gate_back_to_login_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isBn) "অন্য অ্যাকাউন্টে লগইন করুন" else "Switch Local Account")
                            }
                        }
                    }
                } else {
                    // Signed-in Gmail Identity Strip
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E7C5B).copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = "Verified Gmail", tint = Color(0xFF0E7C5B))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localUser.fullName.ifBlank { firebaseUser.displayName ?: "Student" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = firebaseUser.email.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RegistrationStatusPill(status = status, isBn = isBn)
                        }
                    }

                    // 1-Click Helpline Gmail Card (always visible for Free Code requests & All Help)
                    HolographicBorderCard(
                        cornerRadius = 22.dp,
                        borderWidth = 1.6.dp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = "Helpline", tint = Color(0xFFDC2626))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBn) "হেল্পলাইন ও ফ্রি কোড রিকোয়েস্ট" else "EduNova® Helpline & Free Code",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = HELPLINE_EMAIL,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF1D4ED8),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("EduNova Helpline Gmail", HELPLINE_EMAIL))
                                        Toast.makeText(context, "Helpline Gmail copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("copy_helpline_email_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Helpline Gmail")
                                }
                            }

                            Text(
                                text = if (isBn) {
                                    "যেকোনো সাহায্য বা ₹$feeAmount ফি ফ্রি করার ৬ সংখ্যার সিক্রেট কোড পেতে এক ক্লিকে নিচের বাটনে চাপ দিন — সরাসরি আপনার Gmail থেকে আমাদের কাছে রিকোয়েস্ট চলে যাবে।"
                                } else {
                                    "Tap once to request a 6-digit FREE unlock secret code or ask for any help directly via our helpline Gmail."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val requestBody = """
                                Hello EduNova® Helpline,

                                Please send me a 6-digit secret code to unlock EduNova® registration (FREE).

                                Student Name: ${localUser.fullName.ifBlank { firebaseUser.displayName ?: "Student" }}
                                Gmail: ${firebaseUser.email.orEmpty()}
                                Mobile: ${phoneInput.ifBlank { localUser.phone.orEmpty() }.ifBlank { "Not provided" }}
                                Student ID: ${localUser.studentId.ifBlank { shortUid }}
                                Course/Note: ${localUser.customInstitutionNote.ifBlank { "EduNova® App" }}

                                Thank you!
                            """.trimIndent()

                            Button(
                                onClick = {
                                    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$HELPLINE_EMAIL")
                                        putExtra(Intent.EXTRA_SUBJECT, "EduNova® 6-Digit Secret Code Request (${localUser.fullName.ifBlank { "Student" }})")
                                        putExtra(Intent.EXTRA_TEXT, requestBody)
                                    }
                                    runCatching {
                                        context.startActivity(mailIntent)
                                    }.onFailure {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("EduNova Code Request", "To: $HELPLINE_EMAIL\n\n$requestBody"))
                                        errorMessage = if (isBn) {
                                            "ফোনে Gmail অ্যাপ পাওয়া যায়নি। মেসেজটি কপি করা হয়েছে — $HELPLINE_EMAIL-এ পাঠান।"
                                        } else {
                                            "No Gmail app found. Request copied — please email $HELPLINE_EMAIL."
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("one_click_request_code_button")
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isBn) "১ ক্লিকে ফ্রি কোড রিকোয়েস্ট পাঠান" else "1-Click Request Free Code (Gmail)",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val helpBody = "Hello EduNova® Helpline,\n\nI need help with:\n\n---\nName: ${localUser.fullName}\nGmail: ${firebaseUser.email.orEmpty()}\nID: ${localUser.studentId.ifBlank { shortUid }}"
                                    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$HELPLINE_EMAIL")
                                        putExtra(Intent.EXTRA_SUBJECT, "EduNova® Help & Support")
                                        putExtra(Intent.EXTRA_TEXT, helpBody)
                                    }
                                    runCatching { context.startActivity(mailIntent) }
                                        .onFailure {
                                            Toast.makeText(context, "Email: $HELPLINE_EMAIL", Toast.LENGTH_LONG).show()
                                        }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("one_click_help_support_button")
                            ) {
                                Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isBn) "যেকোনো সাহায্যের জন্য মেসেজ করুন" else "Any Help & Support (Gmail)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (isLoadingRegistration) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EnvsBrandPalette.GoldBright)
                        }
                    } else {
                        // Step 2: Pay ₹20 via UPI & Submit UTR Proof
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.3.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.55f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF0E348A),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("1", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                        }
                                    }
                                    Text(
                                        text = if (isBn) "UPI দিয়ে ₹$feeAmount পেমেন্ট করুন" else "Pay ₹$feeAmount via UPI App",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                if (paymentConfig.instructionsNote.isNotBlank()) {
                                    Text(
                                        text = paymentConfig.instructionsNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (upiId.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "UPI ID",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = upiId,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cb.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId))
                                                    Toast.makeText(context, "UPI ID copied", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.testTag("copy_upi_button")
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI ID")
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            val uri = Uri.Builder()
                                                .scheme("upi")
                                                .authority("pay")
                                                .appendQueryParameter("pa", upiId)
                                                .appendQueryParameter("pn", payeeName)
                                                .appendQueryParameter("am", feeAmount.toString())
                                                .appendQueryParameter("cu", "INR")
                                                .appendQueryParameter("tn", "EDUNOVA20-$shortUid")
                                                .build()
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            }.onFailure {
                                                errorMessage = if (isBn) {
                                                    "আপনার ফোনে কোনো UPI অ্যাপ (PhonePe/GPay/Paytm) পাওয়া যায়নি। উপরের UPI ID কপি করে ₹$feeAmount পাঠান।"
                                                } else {
                                                    "No UPI app found. Please copy the UPI ID above and pay ₹$feeAmount manually."
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0E7C5B),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("pay_upi_button")
                                    ) {
                                        Icon(Icons.Default.Payment, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "PhonePe / GPay / Paytm দিয়ে ₹$feeAmount দিন" else "Pay ₹$feeAmount via UPI App",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFFFFBEB),
                                        border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706))
                                            Text(
                                                text = if (isBn) {
                                                    "অ্যাডমিন এখনও UPI ID সেট করেননি। পেমেন্টের জন্য অ্যাডমিনের সাথে যোগাযোগ করুন ($ADMIN_OWNER_EMAIL)।"
                                                } else {
                                                    "Admin has not configured a UPI ID yet. Please contact Admin ($ADMIN_OWNER_EMAIL) to complete registration."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF92400E)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                                OutlinedTextField(
                                    value = utrInput,
                                    onValueChange = { utrInput = it.filter { ch -> ch.isLetterOrDigit() }.take(24).uppercase() },
                                    label = { Text(if (isBn) "UTR / ট্রানজ্যাকশন আইডি (১২ সংখ্যা)" else "UTR / Transaction ID (8–24 chars)") },
                                    placeholder = { Text("e.g., 412345678901") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("utr_input_field")
                                )

                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                                    label = { Text(if (isBn) "মোবাইল নম্বর (ঐচ্ছিক)" else "Mobile Number (optional)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("payment_phone_input")
                                )

                                Button(
                                    onClick = {
                                        isSubmittingUtr = true
                                        errorMessage = null
                                        successMessage = null
                                        scope.launch {
                                            registrationRepo.submitUtrProof(utrInput, phoneInput)
                                                .onSuccess {
                                                    successMessage = if (isBn) {
                                                        "UTR জমা হয়েছে! অ্যাডমিন যাচাই করে আপনার Gmail-এ (${firebaseUser.email}) ৬ সংখ্যার কোড পাঠাবেন।"
                                                    } else {
                                                        "Payment proof submitted! Admin will verify and send your 6-digit code to ${firebaseUser.email}."
                                                    }
                                                }
                                                .onFailure {
                                                    errorMessage = it.message ?: "Failed to submit UTR."
                                                }
                                            isSubmittingUtr = false
                                        }
                                    },
                                    enabled = !isSubmittingUtr && utrInput.length >= 8,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF0E348A),
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("submit_utr_button")
                                ) {
                                    if (isSubmittingUtr) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                    } else {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = if (status == PAYMENT_STATUS_AWAITING) {
                                            if (isBn) "UTR আপডেট করুন" else "Update Payment Proof (UTR)"
                                        } else {
                                            if (isBn) "পেমেন্ট প্রুফ (UTR) জমা দিন" else "Submit Payment Proof (UTR)"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (paymentConfig.ownerWhatsApp.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            val waMsg = Uri.encode(
                                                "Hi Admin, I paid ₹$feeAmount for EduNova®.\nName: ${localUser.fullName}\nGmail: ${firebaseUser.email}\nUTR: ${utrInput.ifBlank { "Pending" }}\nPlease send my 6-digit code to my Gmail."
                                            )
                                            val waUri = Uri.parse("https://wa.me/${paymentConfig.ownerWhatsApp}?text=$waMsg")
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("notify_admin_whatsapp_button")
                                    ) {
                                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF15803D))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "WhatsApp-এ অ্যাডমিনকে জানান" else "Notify Admin on WhatsApp",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                }
                            }
                        }

                        // Step 3: Enter 6-Digit Gmail Verification Code
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.3.dp, Color(0xFF0E7C5B).copy(alpha = 0.55f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF0E7C5B),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("2", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                        }
                                    }
                                    Text(
                                        text = if (isBn) "৬ সংখ্যার সিক্রেট কোড (ফি ফ্রি!)" else "6-Digit Secret Code (FREE Unlock)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Text(
                                    text = if (isBn) {
                                        "অ্যাডমিনের দেওয়া ৬ সংখ্যার সিক্রেট কোড থাকলে এখানে লিখুন — ₹$feeAmount ফি ছাড়াই সম্পূর্ণ ফ্রি-তে EduNova® আনলক হয়ে যাবে!"
                                    } else {
                                        "Have a 6-digit secret code from Admin / Helpline ($HELPLINE_EMAIL)? Enter it below to waive the ₹$feeAmount fee and unlock EduNova® FREE!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = sixDigitCodeInput,
                                    onValueChange = { incoming ->
                                        sixDigitCodeInput = incoming.filter { it.isDigit() }.take(6)
                                    },
                                    label = { Text(if (isBn) "৬ সংখ্যার কোড" else "6-Digit Verification Code") },
                                    placeholder = { Text("• • • • • •") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 6.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("six_digit_code_input")
                                )

                                Button(
                                    onClick = {
                                        isVerifyingCode = true
                                        errorMessage = null
                                        successMessage = null
                                        scope.launch {
                                            registrationRepo.verifySixDigitCode(sixDigitCodeInput)
                                                .onSuccess {
                                                    successMessage = if (isBn) "অভিনন্দন! আপনার রেজিস্ট্রেশন সম্পন্ন হয়েছে।" else "Verified! Unlocking EduNova®…"
                                                    onUnlocked()
                                                }
                                                .onFailure {
                                                    errorMessage = it.message ?: "Invalid 6-digit code."
                                                }
                                            isVerifyingCode = false
                                        }
                                    },
                                    enabled = !isVerifyingCode && sixDigitCodeInput.length == 6,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EnvsBrandPalette.GoldBright,
                                        contentColor = Color(0xFF061A4C)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("verify_six_digit_code_button")
                                ) {
                                    if (isVerifyingCode) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFF061A4C), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                    } else {
                                        Icon(Icons.Default.LockOpen, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = if (isBn) "কোড যাচাই করে অ্যাপে প্রবেশ করুন" else "Verify Code & Unlock App",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        // Sign out / switch account row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    signOutFromGoogle(credentialManager, scope) {
                                        errorMessage = null
                                        successMessage = null
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("gate_sign_out_google_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isBn) "Gmail পরিবর্তন করুন" else "Switch Gmail")
                            }
                        }
                    }
                }

                // Honest transparency footer
                Text(
                    text = if (isBn) {
                        "নোট: এটি ম্যানুয়াল ভেরিফিকেশন সিস্টেম — অ্যাডমিন পেমেন্ট চেক করে আপনার Gmail-এ ৬ সংখ্যার কোড পাঠাবেন।"
                    } else {
                        "Note: Payment verification is manual — Admin verifies your UTR and sends the 6-digit unlock code to your Gmail."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp, start = 8.dp, end = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun RegistrationStatusPill(status: String, isBn: Boolean) {
    val (bg, fg, label) = when (status) {
        PAYMENT_STATUS_PAID -> Triple(
            Color(0xFFDCFCE7), Color(0xFF15803D),
            if (isBn) "পরিশোধিত" else "PAID"
        )
        PAYMENT_STATUS_AWAITING -> Triple(
            Color(0xFFFEF3C7), Color(0xFFB45309),
            if (isBn) "যাচাই চলছে" else "AWAITING"
        )
        else -> Triple(
            Color(0xFFE0E7FF), Color(0xFF3730A3),
            if (isBn) "বাকি" else "PENDING"
        )
    }
    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
