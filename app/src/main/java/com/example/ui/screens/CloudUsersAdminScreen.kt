package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.cloud.*
import com.example.ui.components.AuroraConstellationBackdrop
import com.example.ui.components.EnvsBrandPalette
import com.example.ui.components.PulseOrbitPill
import com.example.ui.components.ResponsiveContentFrame
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private enum class UserFilter(val label: String) {
    ALL("All"),
    AWAITING("Awaiting"),
    PAID("Paid"),
    PENDING("Pending")
}

private data class IssuedCodeDialogState(
    val user: CloudRegistration,
    val code: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudUsersAdminScreen(
    registrationRepo: RegistrationRepository,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var firebaseUser by remember { mutableStateOf(try { Firebase.auth.currentUser } catch (_: Exception) { null }) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> firebaseUser = auth.currentUser }
        val auth = try { Firebase.auth } catch (_: Exception) { null }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }

    val isAuthorizedAdmin = firebaseUser != null &&
        isAdminOwnerEmail(firebaseUser?.email) &&
        (firebaseUser?.isEmailVerified == true)

    var allUsers by remember { mutableStateOf<List<CloudRegistration>>(emptyList()) }
    var paymentConfig by remember { mutableStateOf(PaymentConfig()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(UserFilter.ALL) }
    var showPaymentConfigEditor by remember { mutableStateOf(false) }
    var issuedCodeDialog by remember { mutableStateOf<IssuedCodeDialogState?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(isAuthorizedAdmin, firebaseUser?.uid) {
        if (!isAuthorizedAdmin) {
            allUsers = emptyList()
            return@LaunchedEffect
        }
        isLoading = true
        errorMessage = null
        launch {
            registrationRepo.observePaymentConfig()
                .catch { /* keep default */ }
                .collect { paymentConfig = it }
        }
        launch {
            registrationRepo.observeAllRegistrations()
                .catch { err ->
                    if (err is CancellationException) throw err
                    errorMessage = err.localizedMessage ?: "Failed to load registrations."
                    isLoading = false
                }
                .collect { list ->
                    allUsers = list
                    isLoading = false
                }
        }
    }

    val totalCount = allUsers.size
    val paidCount = remember(allUsers) { allUsers.count { it.paymentStatus == PAYMENT_STATUS_PAID } }
    val awaitingCount = remember(allUsers) { allUsers.count { it.paymentStatus == PAYMENT_STATUS_AWAITING } }
    val pendingCount = remember(allUsers) { allUsers.count { it.paymentStatus == PAYMENT_STATUS_PENDING } }
    val totalCollected = remember(allUsers) {
        allUsers.filter { it.paymentStatus == PAYMENT_STATUS_PAID }.sumOf { it.feeAmount }
    }

    val filteredUsers = remember(allUsers, activeFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        allUsers.filter { u ->
            val matchFilter = when (activeFilter) {
                UserFilter.ALL -> true
                UserFilter.AWAITING -> u.paymentStatus == PAYMENT_STATUS_AWAITING
                UserFilter.PAID -> u.paymentStatus == PAYMENT_STATUS_PAID
                UserFilter.PENDING -> u.paymentStatus == PAYMENT_STATUS_PENDING
            }
            val matchQuery = q.isEmpty() ||
                u.displayName.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.utr.lowercase().contains(q) ||
                u.studentId.lowercase().contains(q) ||
                u.phone.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EnvsBrandPalette.pageCanvas())
    ) {
        if (onBack != null) {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF071D4E),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("cloud_admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Users & ₹20 Fees", fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = if (isAuthorizedAdmin) "Live Firebase Directory • $ADMIN_OWNER_EMAIL" else "Admin Access Required",
                            style = MaterialTheme.typography.labelSmall,
                            color = EnvsBrandPalette.GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            )
        }

        if (!isAuthorizedAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.6f)),
                    modifier = Modifier.widthIn(max = 460.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin login",
                            tint = Color(0xFF0E348A),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "Admin Gmail Required",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Only $ADMIN_OWNER_EMAIL can view all students' registration details, verify ₹20 payments, and issue 6-digit unlock codes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (firebaseUser != null && !isAdminOwnerEmail(firebaseUser?.email)) {
                            Text(
                                text = "Currently signed in as: ${firebaseUser?.email}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = { isSigningIn = false },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            },
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E348A), contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("admin_google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Sign in as Admin ($ADMIN_OWNER_EMAIL)", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            return@Column
        }

        ResponsiveContentFrame(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero KPI Summary Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF061A4C), Color(0xFF10358B))
                                    )
                                )
                        ) {
                            AuroraConstellationBackdrop(
                                modifier = Modifier.matchParentSize(),
                                intensity = 0.85f
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                "Live App Users & Fees",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            PulseOrbitPill(
                                                label = "LIVE DB",
                                                dotColor = Color(0xFF4ADE80),
                                                backgroundColor = Color(0xFF14532D).copy(alpha = 0.7f),
                                                contentColor = Color(0xFFDCFCE7)
                                            )
                                        }
                                        Text(
                                            "Auto-synced from every installed APK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFFF4C2)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EnvsBrandPalette.GoldBright
                                    ) {
                                    Text(
                                        text = "₹$totalCollected",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF061A4C),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AdminKpiTile("Total", totalCount.toString(), Color(0xFF93C5FD), Modifier.weight(1f))
                                    AdminKpiTile("Paid", paidCount.toString(), Color(0xFF4ADE80), Modifier.weight(1f))
                                    AdminKpiTile("Awaiting", awaitingCount.toString(), Color(0xFFFBBF24), Modifier.weight(1f))
                                    AdminKpiTile("Pending", pendingCount.toString(), Color(0xFFFCA5A5), Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Payment Config Card (UPI ID / Fee Amount / WhatsApp)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "₹${paymentConfig.feeAmount} UPI Payment Settings",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (paymentConfig.ownerUpiId.isNotBlank()) {
                                            "UPI: ${paymentConfig.ownerUpiId}"
                                        } else {
                                            "Tap Edit to add your real UPI ID"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (paymentConfig.ownerUpiId.isNotBlank()) Color(0xFF0E7C5B) else Color(0xFFB45309)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showPaymentConfigEditor = !showPaymentConfigEditor },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_payment_config_editor")
                                ) {
                                    Icon(if (showPaymentConfigEditor) Icons.Default.ExpandLess else Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (showPaymentConfigEditor) "Hide" else "Edit")
                                }
                            }

                            if (showPaymentConfigEditor) {
                                PaymentConfigEditorForm(
                                    initialConfig = paymentConfig,
                                    registrationRepo = registrationRepo,
                                    onSaved = {
                                        showPaymentConfigEditor = false
                                        infoMessage = "UPI & ₹ fee settings updated for all students!"
                                    },
                                    onError = { errorMessage = it }
                                )
                            }
                        }
                    }
                }

                // Messages
                if (!infoMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(1.dp, Color(0xFF16A34A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoMessage.orEmpty(),
                                color = Color(0xFF14532D),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                if (!errorMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEE2E2),
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = Color(0xFF7F1D1D),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Search & Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search name, Gmail, UTR, Student ID, phone…") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_users_search_input")
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UserFilter.entries.forEach { filter ->
                                val count = when (filter) {
                                    UserFilter.ALL -> totalCount
                                    UserFilter.AWAITING -> awaitingCount
                                    UserFilter.PAID -> paidCount
                                    UserFilter.PENDING -> pendingCount
                                }
                                FilterChip(
                                    selected = activeFilter == filter,
                                    onClick = { activeFilter = filter },
                                    label = { Text("${filter.label} ($count)") },
                                    modifier = Modifier.testTag("admin_filter_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (filteredUsers.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.PeopleOutline, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("No users in this view yet", fontWeight = FontWeight.Bold)
                                Text(
                                    "As students install the APK and sign in with Gmail, their details appear here instantly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { reg ->
                        AdminUserDetailCard(
                            reg = reg,
                            dateFormatter = dateFormatter,
                            onGenerateCode = {
                                errorMessage = null
                                infoMessage = null
                                scope.launch {
                                    registrationRepo.generateUnlockCodeForUser(reg.userId)
                                        .onSuccess { code ->
                                            issuedCodeDialog = IssuedCodeDialogState(reg, code)
                                        }
                                        .onFailure {
                                            errorMessage = it.message ?: "Failed to generate code."
                                        }
                                }
                            },
                            onApproveDirectly = {
                                errorMessage = null
                                infoMessage = null
                                scope.launch {
                                    registrationRepo.approveUserDirectly(reg.userId)
                                        .onSuccess { infoMessage = "Approved ${reg.displayName}!" }
                                        .onFailure { errorMessage = it.message ?: "Approval failed." }
                                }
                            },
                            onRevoke = {
                                scope.launch {
                                    registrationRepo.revokeUserAccess(reg.userId)
                                        .onSuccess { infoMessage = "Reset ${reg.displayName} to Pending." }
                                        .onFailure { errorMessage = it.message ?: "Update failed." }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // One-time 6-Digit Code Issued Dialog with 1-tap Send to Gmail / Copy / WhatsApp
    issuedCodeDialog?.let { dialogState ->
        val user = dialogState.user
        val code = dialogState.code
        val emailBody = """
            Hello ${user.displayName},

            Your EduNova® registration has been approved!

            Your 6-digit unlock secret code is: $code

            Open the EduNova® app, enter this 6-digit code, and tap "Verify Code & Unlock App" to enter.

            Helpline: $HELPLINE_EMAIL
            Regards,
            EduNova® Admin
        """.trimIndent()

        AlertDialog(
            onDismissRequest = { issuedCodeDialog = null },
            icon = { Icon(Icons.Default.Key, contentDescription = null, tint = Color(0xFF0E7C5B)) },
            title = { Text("6-Digit Code Generated!", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "For: ${user.displayName}\nGmail: ${user.email}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF061A4C),
                        border = BorderStroke(1.5.dp, EnvsBrandPalette.GoldBright),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("UNLOCK CODE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFF4C2))
                            Text(
                                text = code,
                                style = MaterialTheme.typography.headlineLarge,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = EnvsBrandPalette.GoldBright,
                                letterSpacing = 8.sp
                            )
                        }
                    }
                    Text(
                        text = "Only a secure hash is stored in the database. Send this code to the student's Gmail now:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${user.email}")
                                putExtra(Intent.EXTRA_SUBJECT, "EduNova® Registration Secret Code: $code")
                                putExtra(Intent.EXTRA_TEXT, emailBody)
                            }
                            runCatching {
                                context.startActivity(mailIntent)
                            }.onFailure {
                                Toast.makeText(context, "No Gmail/Email app found — copy code manually.", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("send_code_gmail_button")
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send to Gmail App", fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("EduNova 6-Digit Code", code))
                                Toast.makeText(context, "Code $code copied!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("copy_generated_code_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy")
                        }
                        if (user.phone.filter { it.isDigit() }.length >= 10) {
                            val digits = user.phone.filter { it.isDigit() }.let { if (it.length == 10) "91$it" else it }
                            OutlinedButton(
                                onClick = {
                                    val waUri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(emailBody)}")
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, waUri)) }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("share_code_whatsapp_button")
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF15803D))
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp", color = Color(0xFF15803D))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { issuedCodeDialog = null }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun AdminKpiTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun PaymentConfigEditorForm(
    initialConfig: PaymentConfig,
    registrationRepo: RegistrationRepository,
    onSaved: () -> Unit,
    onError: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var upiId by remember(initialConfig.ownerUpiId) { mutableStateOf(initialConfig.ownerUpiId) }
    var whatsapp by remember(initialConfig.ownerWhatsApp) { mutableStateOf(initialConfig.ownerWhatsApp) }
    var payeeName by remember(initialConfig.payeeName) { mutableStateOf(initialConfig.payeeName) }
    var feeText by remember(initialConfig.feeAmount) { mutableStateOf(initialConfig.feeAmount.toString()) }
    var note by remember(initialConfig.instructionsNote) { mutableStateOf(initialConfig.instructionsNote) }
    var newSecretCode by remember { mutableStateOf("") }
    var clearSecretCode by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = upiId,
            onValueChange = { upiId = it.trim() },
            label = { Text("Your Real UPI ID (e.g. name@okaxis)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("admin_upi_id_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = feeText,
                onValueChange = { feeText = it.filter { ch -> ch.isDigit() }.take(4) },
                label = { Text("Fee (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.4f).testTag("admin_fee_amount_input")
            )
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it.filter { ch -> ch.isDigit() }.take(15) },
                label = { Text("WhatsApp (91…)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.weight(0.6f).testTag("admin_whatsapp_input")
            )
        }
        OutlinedTextField(
            value = payeeName,
            onValueChange = { payeeName = it.take(60) },
            label = { Text("Payee Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = { Text("Payment Instruction Note") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (initialConfig.hasMasterSecretCode) Color(0xFFDCFCE7) else Color(0xFFFFFBEB),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (initialConfig.hasMasterSecretCode) {
                    "Master 6-Digit Free Secret Code: ACTIVE (stored hashed securely). Enter a new 6-digit code below to rotate it."
                } else {
                    "Master 6-Digit Free Secret Code: Not set. Set one below so any student you share it with can unlock EduNova® FREE!"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (initialConfig.hasMasterSecretCode) Color(0xFF14532D) else Color(0xFF92400E),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(10.dp)
            )
        }
        OutlinedTextField(
            value = newSecretCode,
            onValueChange = {
                newSecretCode = it.filter { ch -> ch.isDigit() }.take(6)
                if (newSecretCode.isNotEmpty()) clearSecretCode = false
            },
            label = { Text("Set/Rotate 6-Digit Free Secret Code (optional)") },
            placeholder = { Text("• • • • • •") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("admin_master_secret_code_input")
        )
        if (initialConfig.hasMasterSecretCode) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = clearSecretCode, onCheckedChange = { clearSecretCode = it; if (it) newSecretCode = "" })
                Text("Disable/Clear Master Free Secret Code", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(
            text = "Helpline Gmail shown to students (blocked from login): $HELPLINE_EMAIL",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = {
                saving = true
                scope.launch {
                    val fee = feeText.toIntOrNull() ?: DEFAULT_REGISTRATION_FEE_INR
                    registrationRepo.updatePaymentConfig(
                        ownerUpiId = upiId,
                        ownerWhatsApp = whatsapp,
                        payeeName = payeeName,
                        feeAmount = fee,
                        instructionsNote = note,
                        existingSecretSalt = initialConfig.secretCodeSalt,
                        existingSecretHash = initialConfig.secretCodeHash,
                        newMasterSecretCode = newSecretCode,
                        clearMasterSecretCode = clearSecretCode
                    )
                        .onSuccess {
                            newSecretCode = ""
                            clearSecretCode = false
                            onSaved()
                        }
                        .onFailure { onError(it.message ?: "Failed to save payment settings.") }
                    saving = false
                }
            },
            enabled = !saving && (newSecretCode.isEmpty() || newSecretCode.length == 6),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7C5B), contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_payment_config_button")
        ) {
            if (saving) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text("Save Payment & Secret Code", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminUserDetailCard(
    reg: CloudRegistration,
    dateFormatter: SimpleDateFormat,
    onGenerateCode: () -> Unit,
    onApproveDirectly: () -> Unit,
    onRevoke: () -> Unit
) {
    val isPaid = reg.paymentStatus == PAYMENT_STATUS_PAID
    val isAwaiting = reg.paymentStatus == PAYMENT_STATUS_AWAITING
    val (statusBg, statusFg, statusText) = when {
        isPaid -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "PAID ₹${reg.feeAmount}")
        isAwaiting -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), "AWAITING")
        else -> Triple(Color(0xFFE0E7FF), Color(0xFF3730A3), "PENDING")
    }
    val joinedText = remember(reg.createdAt) {
        reg.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now"
    }
    val activeText = remember(reg.lastActiveAt) {
        reg.lastActiveAt?.toDate()?.let { dateFormatter.format(it) } ?: joinedText
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isAwaiting) 1.5.dp else 1.dp,
            color = if (isAwaiting) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isPaid) Color(0xFF0E7C5B).copy(alpha = 0.14f) else Color(0xFF1D4ED8).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reg.displayName.take(1).uppercase().ifBlank { "S" },
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPaid) Color(0xFF0E7C5B) else Color(0xFF1D4ED8)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(reg.displayName.ifBlank { "Student" }, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(reg.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(shape = RoundedCornerShape(999.dp), color = statusBg) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Metadata grid
            val metaLine = listOfNotNull(
                reg.studentId.takeIf { it.isNotBlank() }?.let { "ID: $it" },
                reg.courseCode.takeIf { it.isNotBlank() },
                reg.semesterTitle.takeIf { it.isNotBlank() },
                reg.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" }
            ).joinToString(" • ")
            if (metaLine.isNotBlank()) {
                Text(metaLine, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (reg.utr.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color(0xFFB45309))
                        Text(
                            text = "UTR: ${reg.utr}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Joined: $joinedText", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Active: $activeText", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Text(
                text = "Chapters: ${reg.completedChapters} • Tests: ${reg.quizAttempts}" +
                    if (reg.unlockCodeHash.isNotBlank() && !isPaid) " • 6-digit code issued" else "",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF0E348A),
                fontWeight = FontWeight.SemiBold
            )

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isPaid) {
                    Button(
                        onClick = onGenerateCode,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E348A), contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("gen_code_${reg.userId}")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("6-Digit Code", maxLines = 1, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onApproveDirectly,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7C5B), contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("approve_user_${reg.userId}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Approve", maxLines = 1, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (!isAdminOwnerEmail(reg.email)) {
                    OutlinedButton(
                        onClick = onRevoke,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset to Pending")
                    }
                }
            }
        }
    }
}
