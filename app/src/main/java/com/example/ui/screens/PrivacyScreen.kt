package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.ui.ScholarViewModel
import com.example.ui.StudentPrivateState
import com.example.ui.components.CollegeCrestLogo
import com.example.util.BrandConstants
import com.example.util.privacyStringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class ActivePrivacyDialog {
    POLICY,
    SECURITY,
    HISTORY,
    BOOKMARKS,
    NOTIFICATIONS,
    PRIVATE_UPLOADS,
    DELETE_ACCOUNT,
    CONTACT_SUPPORT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(
    user: UserEntity,
    student: StudentPrivateState,
    preferences: AppPreferences,
    branding: BrandingSettingsEntity,
    creatorProfile: CreatorProfileEntity,
    currentLanguage: AppLanguage,
    viewModel: ScholarViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToMyUploads: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val pStrings = remember(currentLanguage) { privacyStringsFor(currentLanguage) }
    val darkTheme = preferences.isDarkMode || isSystemInDarkTheme()
    var activeDialog by remember { mutableStateOf<ActivePrivacyDialog?>(null) }
    var zoomedPhotoRes by remember { mutableStateOf<Int?>(null) }
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contentVisible = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF071D4E),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(pStrings.pageTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(pStrings.pageSubtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFF7C331))
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 12.dp)) {
                        CollegeCrestLogo(
                            logoPath = branding.activeLogoPath,
                            size = 34.dp,
                            showGoldRing = true
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("privacy_page_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. TOP IMAGE SECTION (Two Uploaded Images — Crisp, Uncropped, Natural Proportions)
            item {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn() + slideInVertically { it / 8 }
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, Color(0xFFF7C331).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .testTag("privacy_top_images_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val spacing = if (maxWidth > 520.dp) 16.dp else 10.dp
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PrivacyTopShowcaseImage(
                                        drawableRes = R.drawable.img_privacy_showcase_1,
                                        contentDesc = "Creator addressing college students",
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("privacy_uploaded_image_1"),
                                        onClick = { zoomedPhotoRes = R.drawable.img_privacy_showcase_1 }
                                    )
                                    PrivacyTopShowcaseImage(
                                        drawableRes = R.drawable.img_privacy_showcase_2,
                                        contentDesc = "Creator outdoor portrait",
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("privacy_uploaded_image_2"),
                                        onClick = { zoomedPhotoRes = R.drawable.img_privacy_showcase_2 }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = pStrings.topShowcaseCaption,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AppLanguage.entries.forEach { lang ->
                                        FilterChip(
                                            selected = currentLanguage == lang,
                                            onClick = { viewModel.setLanguage(lang) },
                                            label = { Text(lang.nativeLabel, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("privacy_lang_${lang.code}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. SCROLLABLE PRIVACY CONTENT — TRUST & PRIVACY GUIDELINES
            item {
                Surface(
                    color = Color(0xFF0A2463),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFF7C331))
                        Text(
                            text = pStrings.guidelinesHeader,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            item {
                PrivacyGuidelineCard(
                    title = pStrings.studentPrivacyTitle,
                    points = pStrings.studentPrivacyPoints,
                    icon = Icons.Default.VerifiedUser,
                    accentColor = Color(0xFF0A2E73),
                    badgeBg = Color(0xFFDCEBFF)
                )
            }

            item {
                PrivacyGuidelineCard(
                    title = pStrings.accountSecurityTitle,
                    points = pStrings.accountSecurityPoints,
                    icon = Icons.Default.Lock,
                    accentColor = Color(0xFF0E7C5B),
                    badgeBg = Color(0xFFDCF6E8)
                )
            }

            item {
                PrivacyGuidelineCard(
                    title = pStrings.studyDataTitle,
                    points = pStrings.studyDataPoints,
                    icon = Icons.Default.FolderShared,
                    accentColor = Color(0xFF1967D2),
                    badgeBg = Color(0xFFE3EEFF)
                )
            }

            item {
                PrivacyGuidelineCard(
                    title = pStrings.aiGuidelinesTitle,
                    points = pStrings.aiGuidelinesPoints,
                    icon = Icons.Default.Psychology,
                    accentColor = Color(0xFF5634A8),
                    badgeBg = Color(0xFFEDE4FF)
                )
            }

            item {
                PrivacyGuidelineCard(
                    title = pStrings.uploadGuidelinesTitle,
                    points = pStrings.uploadGuidelinesPoints,
                    icon = Icons.Default.UploadFile,
                    accentColor = Color(0xFFB56E00),
                    badgeBg = Color(0xFFFFF0D2)
                )
            }

            // Important Notice Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (darkTheme) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFFFF7DB)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFF7C331)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFFD99800),
                            modifier = Modifier.size(26.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = pStrings.importantNoticeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (darkTheme) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFF1D2433)
                            )
                            Text(
                                text = pStrings.importantNoticeBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (darkTheme) MaterialTheme.colorScheme.onSecondaryContainer else Color(0xFF333D4F)
                            )
                        }
                    }
                }
            }

            // 3. PRIVACY CONTROLS (All 8 Functional Actions)
            item {
                Surface(
                    color = Color(0xFF0A2463),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFFF7C331))
                        Text(
                            text = pStrings.controlsHeader,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        PrivacyControlRow(
                            icon = Icons.Default.Policy,
                            iconTint = Color(0xFF0A2E73),
                            title = pStrings.ctrlPrivacyPolicyTitle,
                            subtitle = pStrings.ctrlPrivacyPolicyDesc,
                            modifier = Modifier.testTag("ctrl_privacy_policy")
                        ) { activeDialog = ActivePrivacyDialog.POLICY }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PrivacyControlRow(
                            icon = Icons.Default.Security,
                            iconTint = Color(0xFF0E7C5B),
                            title = pStrings.ctrlAccountSecurityTitle,
                            subtitle = pStrings.ctrlAccountSecurityDesc,
                            modifier = Modifier.testTag("ctrl_account_security")
                        ) { activeDialog = ActivePrivacyDialog.SECURITY }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PrivacyControlRow(
                            icon = Icons.Default.History,
                            iconTint = Color(0xFF1967D2),
                            title = pStrings.ctrlManageHistoryTitle,
                            subtitle = "${pStrings.ctrlManageHistoryDesc} (${student.history.size})",
                            modifier = Modifier.testTag("ctrl_manage_history")
                        ) { activeDialog = ActivePrivacyDialog.HISTORY }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PrivacyControlRow(
                            icon = Icons.Default.Bookmark,
                            iconTint = Color(0xFFD99800),
                            title = pStrings.ctrlManageBookmarksTitle,
                            subtitle = "${pStrings.ctrlManageBookmarksDesc} (${student.bookmarks.size})",
                            modifier = Modifier.testTag("ctrl_manage_bookmarks")
                        ) { activeDialog = ActivePrivacyDialog.BOOKMARKS }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        val notifCount = listOf(
                            preferences.notifyStudyUpdates,
                            preferences.notifyTestReminders,
                            preferences.notifyUploadApprovals
                        ).count { it }
                        PrivacyControlRow(
                            icon = Icons.Default.NotificationsActive,
                            iconTint = Color(0xFF5634A8),
                            title = pStrings.ctrlNotificationPrefsTitle,
                            subtitle = "${pStrings.ctrlNotificationPrefsDesc} ($notifCount/3 active)",
                            modifier = Modifier.testTag("ctrl_notification_prefs")
                        ) { activeDialog = ActivePrivacyDialog.NOTIFICATIONS }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PrivacyControlRow(
                            icon = Icons.Default.LockPerson,
                            iconTint = Color(0xFF0A2E73),
                            title = pStrings.ctrlPrivateUploadsTitle,
                            subtitle = if (preferences.privateUploadsByDefault) "Private by default • ${student.myUploads.size} files" else "Public review enabled • ${student.myUploads.size} files",
                            modifier = Modifier.testTag("ctrl_private_uploads")
                        ) { activeDialog = ActivePrivacyDialog.PRIVATE_UPLOADS }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PrivacyControlRow(
                            icon = Icons.Default.DeleteForever,
                            iconTint = MaterialTheme.colorScheme.error,
                            title = pStrings.ctrlDeleteAccountTitle,
                            subtitle = pStrings.ctrlDeleteAccountDesc,
                            modifier = Modifier.testTag("ctrl_delete_account")
                        ) { activeDialog = ActivePrivacyDialog.DELETE_ACCOUNT }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                        PrivacyControlRow(
                            icon = Icons.Default.SupportAgent,
                            iconTint = Color(0xFF0E7C5B),
                            title = pStrings.ctrlContactSupportTitle,
                            subtitle = pStrings.ctrlContactSupportDesc,
                            modifier = Modifier.testTag("ctrl_contact_support")
                        ) { activeDialog = ActivePrivacyDialog.CONTACT_SUPPORT }
                    }
                }
            }

            // 4. BOTTOM COLLEGE BRANDING SECTION (Navy Blue & Gold Footer with Crest Logo)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, Color(0xFFF7C331)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp)
                        .testTag("privacy_bottom_branding_footer")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF071D4E),
                                        Color(0xFF10378C),
                                        Color(0xFF061539)
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(120.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0x66F7C331), Color(0x00F7C331))
                                    ),
                                    shape = CircleShape
                                )
                        ) {
                            CollegeCrestLogo(
                                logoPath = branding.activeLogoPath,
                                size = 104.dp,
                                showGoldRing = true,
                                modifier = Modifier.testTag("privacy_footer_logo")
                            )
                        }

                        Text(
                            text = BrandConstants.COLLEGE_NAME,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = BrandConstants.PLATFORM_TITLE,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = BrandConstants.MOTTO,
                            style = MaterialTheme.typography.titleMedium,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF7C331),
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            color = Color(0xFFF7C331),
                            shape = CircleShape
                        ) {
                            Text(
                                text = BrandConstants.PLATFORM_SUBTITLE,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF071D4E),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = BrandConstants.DISCLAIMER_TEXT,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDCEBFF),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Active Control Dialogs
    when (activeDialog) {
        ActivePrivacyDialog.POLICY -> PrivacyPolicyDialog(pStrings) { activeDialog = null }
        ActivePrivacyDialog.SECURITY -> AccountSecurityDialog(
            user = user,
            pStrings = pStrings,
            currentLanguage = currentLanguage,
            viewModel = viewModel,
            onLoggedOut = onBack,
            onDismiss = { activeDialog = null }
        )
        ActivePrivacyDialog.HISTORY -> ManageHistoryDialog(
            student = student,
            pStrings = pStrings,
            viewModel = viewModel,
            onOpenHistory = {
                onBack()
                onNavigateToHistory()
            },
            onDismiss = { activeDialog = null }
        )
        ActivePrivacyDialog.BOOKMARKS -> ManageBookmarksDialog(
            student = student,
            pStrings = pStrings,
            viewModel = viewModel,
            onOpenBookmarks = {
                onBack()
                onNavigateToBookmarks()
            },
            onDismiss = { activeDialog = null }
        )
        ActivePrivacyDialog.NOTIFICATIONS -> NotificationPrefsDialog(
            preferences = preferences,
            pStrings = pStrings,
            viewModel = viewModel,
            onDismiss = { activeDialog = null }
        )
        ActivePrivacyDialog.PRIVATE_UPLOADS -> PrivateUploadsSettingsDialog(
            preferences = preferences,
            student = student,
            pStrings = pStrings,
            viewModel = viewModel,
            onOpenMyUploads = {
                onBack()
                onNavigateToMyUploads()
            },
            onDismiss = { activeDialog = null }
        )
        ActivePrivacyDialog.DELETE_ACCOUNT -> AccountDeletionDialog(
            user = user,
            pStrings = pStrings,
            currentLanguage = currentLanguage,
            viewModel = viewModel,
            onAccountDeleted = onBack,
            onDismiss = { activeDialog = null }
        )
        ActivePrivacyDialog.CONTACT_SUPPORT -> ContactSupportDialog(
            creator = creatorProfile,
            pStrings = pStrings,
            viewModel = viewModel,
            onDismiss = { activeDialog = null }
        )
        null -> Unit
    }

    // Full-Quality Natural Proportions Lightbox Preview on Image Tap
    zoomedPhotoRes?.let { resId ->
        val context = LocalContext.current
        var lightboxState by remember(resId) {
            mutableStateOf<PrivacyShowcaseImageState>(PrivacyShowcaseImageState.Loading)
        }
        LaunchedEffect(resId) {
            lightboxState = PrivacyShowcaseImageState.Loading
            lightboxState = decodeShowcaseDrawable(context, resId, maxEdge = 1600)
        }
        Dialog(
            onDismissRequest = { zoomedPhotoRes = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { zoomedPhotoRes = null }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                when (val s = lightboxState) {
                    is PrivacyShowcaseImageState.Loading -> {
                        CircularProgressIndicator(color = Color(0xFFF7C331))
                    }
                    is PrivacyShowcaseImageState.Loaded -> {
                        Image(
                            bitmap = s.bitmap,
                            contentDescription = "Full-resolution uploaded image preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(s.aspectRatio)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    is PrivacyShowcaseImageState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.BrokenImage, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                            Text(s.message, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                IconButton(
                    onClick = { zoomedPhotoRes = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close image preview", tint = Color.White)
                }
            }
        }
    }
}

private sealed interface PrivacyShowcaseImageState {
    data object Loading : PrivacyShowcaseImageState
    data class Loaded(val bitmap: ImageBitmap, val aspectRatio: Float) : PrivacyShowcaseImageState
    data class Error(val message: String) : PrivacyShowcaseImageState
}

private suspend fun decodeShowcaseDrawable(
    context: Context,
    drawableRes: Int,
    maxEdge: Int
): PrivacyShowcaseImageState = withContext(Dispatchers.IO) {
    try {
        val res = context.resources
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        res.openRawResource(drawableRes).use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        val origW = bounds.outWidth
        val origH = bounds.outHeight
        if (origW <= 0 || origH <= 0) {
            return@withContext PrivacyShowcaseImageState.Error("Unable to read image dimensions.")
        }

        var sampleSize = 1
        val longest = maxOf(origW, origH)
        while (longest / sampleSize > maxEdge) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = res.openRawResource(drawableRes).use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext PrivacyShowcaseImageState.Error("Could not decode image.")

        val aspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
        PrivacyShowcaseImageState.Loaded(bitmap.asImageBitmap(), aspect)
    } catch (e: OutOfMemoryError) {
        PrivacyShowcaseImageState.Error("Memory limit reached while loading image.")
    } catch (e: Exception) {
        PrivacyShowcaseImageState.Error(e.message ?: "Failed to load image.")
    }
}

@Composable
private fun PrivacyTopShowcaseImage(
    drawableRes: Int,
    contentDesc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var reloadNonce by remember { mutableIntStateOf(0) }
    var imageState by remember(drawableRes) {
        mutableStateOf<PrivacyShowcaseImageState>(PrivacyShowcaseImageState.Loading)
    }

    LaunchedEffect(drawableRes, reloadNonce) {
        imageState = PrivacyShowcaseImageState.Loading
        imageState = decodeShowcaseDrawable(context, drawableRes, maxEdge = 1280)
    }

    val aspectRatio = (imageState as? PrivacyShowcaseImageState.Loaded)?.aspectRatio ?: (1086f / 1448f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 6.dp,
        border = BorderStroke(1.5.dp, Color(0xFFF7C331).copy(alpha = 0.75f)),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = imageState is PrivacyShowcaseImageState.Loaded, onClick = onClick)
    ) {
        when (val state = imageState) {
            is PrivacyShowcaseImageState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }
            is PrivacyShowcaseImageState.Loaded -> {
                Image(
                    bitmap = state.bitmap,
                    contentDescription = contentDesc,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is PrivacyShowcaseImageState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.BrokenImage,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { reloadNonce++ },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Retry", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyGuidelineCard(
    title: String,
    points: List<String>,
    icon: ImageVector,
    accentColor: Color,
    badgeBg: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                points.forEach { bullet ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF0E7C5B),
                            modifier = Modifier.padding(top = 2.dp).size(16.dp)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyControlRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = iconTint.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
