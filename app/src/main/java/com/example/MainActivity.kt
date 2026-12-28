package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import com.example.ai.configureAppCheck
import com.example.data.cloud.PAYMENT_STATUS_PAID
import com.example.data.cloud.PaymentConfig
import com.example.data.cloud.RegistrationRepository
import com.example.data.cloud.isAdminOwnerEmail
import com.example.data.model.UserRole
import com.example.network.WelcomeMessageTemplates
import com.example.ui.ScholarViewModel
import com.example.ui.components.BrandLoadingOverlay
import com.example.ui.components.BrandSplashScreen
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.FloatingAiAgentOverlay
import com.example.ui.components.PremiumCurvedBottomNavigation
import com.example.ui.screens.*
import com.example.ui.theme.ScholarHubTheme
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
import com.example.util.authStringsFor
import com.example.util.stringsFor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_STUDY = "study"
private const val ROUTE_MOCK_TEST = "mock_test"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_PROFILE = "profile"

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: ScholarViewModel = viewModel(
                factory = ScholarViewModel.factory(applicationContext)
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val branding by viewModel.branding.collectAsStateWithLifecycle()
            val creatorProfile by viewModel.creatorProfile.collectAsStateWithLifecycle()
            val certSettings by viewModel.certificateSettings.collectAsStateWithLifecycle()
            val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
            val adminExists by viewModel.adminExists.collectAsStateWithLifecycle()
            val catalog by viewModel.catalogState.collectAsStateWithLifecycle()
            val studentState by viewModel.studentState.collectAsStateWithLifecycle()
            val allVerifiedAttempts by viewModel.allVerifiedAttempts.collectAsStateWithLifecycle()
            val adminState by viewModel.adminState.collectAsStateWithLifecycle()
            val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
            val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
            val pendingWelcomeStudentName by viewModel.pendingWelcomeStudentName.collectAsStateWithLifecycle()

            var showSplash by remember { mutableStateOf(true) }

            val strings = remember(preferences.language) { stringsFor(preferences.language) }
            val authStrings = remember(preferences.language) { authStringsFor(preferences.language) }
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(statusMessage) {
                val msg = statusMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearStatusMessage()
                }
            }

            ScholarHubTheme(darkTheme = preferences.isDarkMode) {
                CompositionLocalProvider(
                    LocalAppStrings provides strings,
                    LocalAuthStrings provides authStrings
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (showSplash) {
                            BrandSplashScreen(
                                branding = branding,
                                onFinished = { showSplash = false }
                            )
                        } else {
                            val user = currentUser
                            if (user == null) {
                                Scaffold(
                                    snackbarHost = { SnackbarHost(snackbarHostState) }
                                ) { innerPadding ->
                                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                        AuthScreen(
                                            viewModel = viewModel,
                                            catalog = catalog,
                                            branding = branding,
                                            currentLanguage = preferences.language,
                                            adminExists = adminExists,
                                            isBusy = isBusy
                                        )
                                    }
                                }
                            } else if (user.role == UserRole.SUPER_ADMIN.name) {
                                Scaffold(
                                    snackbarHost = { SnackbarHost(snackbarHostState) }
                                ) { innerPadding ->
                                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                        AdminDashboardScreen(
                                            adminUser = user,
                                            catalog = catalog,
                                            adminState = adminState,
                                            preferences = preferences,
                                            branding = branding,
                                            creatorProfile = creatorProfile,
                                            viewModel = viewModel,
                                            isBusy = isBusy
                                        )
                                    }
                                }
                            } else {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                val registrationRepo = remember(context) { RegistrationRepository(context) }
                                var firebaseUser by remember {
                                    mutableStateOf(try { Firebase.auth.currentUser } catch (_: Exception) { null })
                                }
                                DisposableEffect(Unit) {
                                    val listener = FirebaseAuth.AuthStateListener { auth ->
                                        firebaseUser = auth.currentUser
                                    }
                                    val auth = try { Firebase.auth } catch (_: Exception) { null }
                                    auth?.addAuthStateListener(listener)
                                    onDispose { auth?.removeAuthStateListener(listener) }
                                }

                                val isCloudAdmin = firebaseUser != null &&
                                    isAdminOwnerEmail(firebaseUser?.email) &&
                                    (firebaseUser?.isEmailVerified == true)

                                var cloudRegistration by remember(firebaseUser?.uid) {
                                    mutableStateOf<com.example.data.cloud.CloudRegistration?>(null)
                                }
                                var paymentConfig by remember { mutableStateOf(PaymentConfig()) }
                                var isLoadingRegistration by remember(firebaseUser?.uid) {
                                    mutableStateOf(firebaseUser != null)
                                }
                                var showCloudAdmin by remember { mutableStateOf(false) }

                                val userCourseCode = remember(catalog.courses, user.courseId) {
                                    catalog.courses.find { it.id == user.courseId }?.code.orEmpty()
                                }
                                val userSemesterTitle = remember(catalog.semesters, user.semesterId) {
                                    catalog.semesters.find { it.id == user.semesterId }?.title.orEmpty()
                                }

                                LaunchedEffect(firebaseUser?.uid, user.id) {
                                    val fb = firebaseUser
                                    if (fb == null) {
                                        cloudRegistration = null
                                        isLoadingRegistration = false
                                        return@LaunchedEffect
                                    }
                                    isLoadingRegistration = true
                                    launch {
                                        registrationRepo.observePaymentConfig()
                                            .catch { /* fallback default */ }
                                            .collect { paymentConfig = it }
                                    }
                                    launch {
                                        registrationRepo.ensureRegistrationRecord(
                                            displayName = user.fullName,
                                            phone = user.phone,
                                            studentId = user.studentId,
                                            courseCode = userCourseCode,
                                            semesterTitle = userSemesterTitle,
                                            subjectName = user.subjectName,
                                            completedChapters = studentState.completions.size,
                                            quizAttempts = studentState.attempts.size
                                        )
                                    }
                                    launch {
                                        registrationRepo.observeMyRegistration(fb.uid)
                                            .catch { err ->
                                                if (err is CancellationException) throw err
                                                isLoadingRegistration = false
                                            }
                                            .collect { reg ->
                                                cloudRegistration = reg
                                                isLoadingRegistration = false
                                            }
                                    }
                                }

                                // Sync live study activity stats to owner's Firestore database
                                LaunchedEffect(
                                    firebaseUser?.uid,
                                    studentState.completions.size,
                                    studentState.attempts.size,
                                    cloudRegistration?.paymentStatus
                                ) {
                                    val fb = firebaseUser
                                    if (fb != null && cloudRegistration != null) {
                                        registrationRepo.updateActivityStats(
                                            completedChapters = studentState.completions.size,
                                            quizAttempts = studentState.attempts.size,
                                            studentId = user.studentId,
                                            courseCode = userCourseCode,
                                            semesterTitle = userSemesterTitle,
                                            subjectName = user.subjectName,
                                            phone = user.phone
                                        )
                                    }
                                }

                                val isRegistrationUnlocked = isCloudAdmin ||
                                    (cloudRegistration?.paymentStatus == PAYMENT_STATUS_PAID)

                                if (showCloudAdmin && isCloudAdmin) {
                                    CloudUsersAdminScreen(
                                        registrationRepo = registrationRepo,
                                        onBack = { showCloudAdmin = false }
                                    )
                                } else if (!isRegistrationUnlocked) {
                                    RegistrationPaymentGateScreen(
                                        localUser = user,
                                        firebaseUser = firebaseUser,
                                        registration = cloudRegistration,
                                        paymentConfig = paymentConfig,
                                        isLoadingRegistration = isLoadingRegistration,
                                        branding = branding,
                                        languageCode = preferences.language.code,
                                        registrationRepo = registrationRepo,
                                        onBackToLocalAuth = { viewModel.logout() },
                                        onAdminBypass = { /* state reacts automatically */ },
                                        onUnlocked = { /* state reacts automatically */ }
                                    )
                                } else {
                                val navController = rememberNavController()
                                val navBackStackEntry by navController.currentBackStackEntryAsState()
                                val currentRoute = navBackStackEntry?.destination?.route

                                var jumpChapterId by remember { mutableStateOf<String?>(null) }
                                var jumpSubjectId by remember { mutableStateOf<String?>(null) }
                                var studySearchQuery by remember { mutableStateOf("") }
                                var studyReaderTab by remember { mutableStateOf(ChapterReaderTab.ALL) }
                                var studyOpenBookmarks by remember { mutableStateOf(false) }
                                var studyOpenUploads by remember { mutableStateOf(false) }
                                var mockTestShowAttempts by remember { mutableStateOf(false) }
                                var jumpAttemptId by remember { mutableStateOf<String?>(null) }
                                var showAboutCreator by remember { mutableStateOf(false) }
                                var showPrivacy by remember { mutableStateOf(false) }
                                var showPyqPapers by remember { mutableStateOf(false) }
                                var showNoticeBoard by remember { mutableStateOf(false) }
                                var showAchievements by remember { mutableStateOf(false) }
                                var verifyCertificateId by remember { mutableStateOf<String?>(null) }

                                fun navigateToTab(route: String) {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }

                                if (showPrivacy) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        PrivacyScreen(
                                            user = user,
                                            student = studentState,
                                            preferences = preferences,
                                            branding = branding,
                                            creatorProfile = creatorProfile,
                                            currentLanguage = preferences.language,
                                            viewModel = viewModel,
                                            onNavigateToHistory = {
                                                showPrivacy = false
                                                navigateToTab(ROUTE_HISTORY)
                                            },
                                            onNavigateToBookmarks = {
                                                showPrivacy = false
                                                jumpChapterId = null
                                                studyOpenUploads = false
                                                studyOpenBookmarks = true
                                                navigateToTab(ROUTE_STUDY)
                                            },
                                            onNavigateToMyUploads = {
                                                showPrivacy = false
                                                jumpChapterId = null
                                                studyOpenBookmarks = false
                                                studyOpenUploads = true
                                                navigateToTab(ROUTE_STUDY)
                                            },
                                            onBack = { showPrivacy = false }
                                        )
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        )
                                    }
                                } else if (showPyqPapers) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        PreviousYearPapersScreen(
                                            catalog = catalog,
                                            student = studentState,
                                            currentLanguage = preferences.language,
                                            viewModel = viewModel,
                                            onBack = { showPyqPapers = false }
                                        )
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        )
                                    }
                                } else if (showNoticeBoard) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        NoticeBoardScreen(
                                            catalog = catalog,
                                            branding = branding,
                                            onBack = { showNoticeBoard = false }
                                        )
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        )
                                    }
                                } else if (verifyCertificateId != null) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        CertificateVerificationScreen(
                                            initialQueryId = verifyCertificateId.orEmpty(),
                                            myCertificates = studentState.certificates,
                                            viewModel = viewModel,
                                            onBack = { verifyCertificateId = null }
                                        )
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        )
                                    }
                                } else if (showAchievements) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AchievementsScreen(
                                            catalog = catalog,
                                            student = studentState,
                                            allVerifiedAttempts = allVerifiedAttempts,
                                            leaderboard = leaderboard,
                                            branding = branding,
                                            certSettings = certSettings,
                                            viewModel = viewModel,
                                            onNavigateToMockTests = {
                                                showAchievements = false
                                                jumpAttemptId = null
                                                mockTestShowAttempts = false
                                                navigateToTab(ROUTE_MOCK_TEST)
                                            },
                                            onOpenVerification = { certId ->
                                                verifyCertificateId = certId
                                            },
                                            onBack = { showAchievements = false }
                                        )
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        )
                                    }
                                } else if (showAboutCreator) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AboutCreatorScreen(
                                            creator = creatorProfile,
                                            branding = branding,
                                            viewModel = viewModel,
                                            onBack = { showAboutCreator = false }
                                        )
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        )
                                    }
                                } else {
                                    Scaffold(
                                        snackbarHost = { SnackbarHost(snackbarHostState) },
                                        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                                        bottomBar = {
                                            PremiumCurvedBottomNavigation(
                                                currentRoute = currentRoute,
                                                studyLabel = strings.navStudy,
                                                testLabel = strings.navMockTest,
                                                homeLabel = strings.navHome,
                                                historyLabel = strings.navHistory,
                                                profileLabel = strings.navProfile,
                                                showKnowledgeFooter = currentRoute == ROUTE_HOME,
                                                onSelectStudy = {
                                                    jumpChapterId = null
                                                    studySearchQuery = ""
                                                    studyReaderTab = ChapterReaderTab.ALL
                                                    studyOpenBookmarks = false
                                                    studyOpenUploads = false
                                                    navigateToTab(ROUTE_STUDY)
                                                },
                                                onSelectTest = {
                                                    jumpAttemptId = null
                                                    mockTestShowAttempts = false
                                                    navigateToTab(ROUTE_MOCK_TEST)
                                                },
                                                onSelectHome = { navigateToTab(ROUTE_HOME) },
                                                onSelectHistory = { navigateToTab(ROUTE_HISTORY) },
                                                onSelectProfile = { navigateToTab(ROUTE_PROFILE) }
                                            )
                                        }
                                    ) { innerPadding ->
                                        NavHost(
                                            navController = navController,
                                            startDestination = ROUTE_HOME,
                                            enterTransition = {
                                                fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                                    slideInHorizontally(
                                                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                                                        initialOffsetX = { it / 14 }
                                                    )
                                            },
                                            exitTransition = {
                                                fadeOut(animationSpec = tween(170, easing = FastOutSlowInEasing)) +
                                                    slideOutHorizontally(
                                                        animationSpec = tween(170, easing = FastOutSlowInEasing),
                                                        targetOffsetX = { -it / 18 }
                                                    )
                                            },
                                            popEnterTransition = {
                                                fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                                    slideInHorizontally(
                                                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                                                        initialOffsetX = { -it / 14 }
                                                    )
                                            },
                                            popExitTransition = {
                                                fadeOut(animationSpec = tween(170, easing = FastOutSlowInEasing)) +
                                                    slideOutHorizontally(
                                                        animationSpec = tween(170, easing = FastOutSlowInEasing),
                                                        targetOffsetX = { it / 18 }
                                                    )
                                            },
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(innerPadding)
                                                .consumeWindowInsets(innerPadding)
                                        ) {
                                            composable(ROUTE_HOME) {
                                                HomeDashboardScreen(
                                                    user = user,
                                                    catalog = catalog,
                                                    student = studentState,
                                                    branding = branding,
                                                    currentLanguage = preferences.language,
                                                    viewModel = viewModel,
                                                    allVerifiedAttempts = allVerifiedAttempts,
                                                    onResumeChapter = { chapterId ->
                                                        jumpChapterId = chapterId
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToStudy = {
                                                        jumpChapterId = null
                                                        jumpSubjectId = null
                                                        studySearchQuery = ""
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToAiStudy = {
                                                        val latestChap = studentState.readingProgress.firstOrNull()?.chapterId
                                                            ?.takeIf { id -> catalog.approvedChapters.any { it.id == id } }
                                                        val firstChap = latestChap
                                                            ?: catalog.approvedChapters.firstOrNull { ch ->
                                                                catalog.approvedMaterials.any { it.chapterId == ch.id }
                                                            }?.id
                                                            ?: catalog.approvedChapters.firstOrNull()?.id
                                                        jumpChapterId = firstChap
                                                        studyReaderTab = ChapterReaderTab.NOTES
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToMockTests = {
                                                        jumpAttemptId = null
                                                        mockTestShowAttempts = false
                                                        navigateToTab(ROUTE_MOCK_TEST)
                                                    },
                                                    onNavigateToHistory = { navigateToTab(ROUTE_HISTORY) },
                                                    onNavigateToProfile = { navigateToTab(ROUTE_PROFILE) },
                                                    onOpenNoticeBoard = { showNoticeBoard = true },
                                                    onOpenAchievements = { showAchievements = true }
                                                )
                                            }
                                            composable(ROUTE_STUDY) {
                                                StudyLibraryScreen(
                                                    user = user,
                                                    catalog = catalog,
                                                    student = studentState,
                                                    branding = branding,
                                                    currentLanguage = preferences.language,
                                                    viewModel = viewModel,
                                                    initialChapterId = jumpChapterId,
                                                    initialSubjectId = jumpSubjectId,
                                                    initialSearchQuery = studySearchQuery,
                                                    initialReaderTab = studyReaderTab,
                                                    initialLibraryFilterBookmarks = studyOpenBookmarks,
                                                    initialLibraryFilterUploads = studyOpenUploads,
                                                    onOpenPyqPapers = { showPyqPapers = true },
                                                    onBackToHome = { navigateToTab(ROUTE_HOME) }
                                                )
                                            }
                                            composable(ROUTE_MOCK_TEST) {
                                                MockTestScreen(
                                                    catalog = catalog,
                                                    student = studentState,
                                                    viewModel = viewModel,
                                                    allVerifiedAttempts = allVerifiedAttempts,
                                                    initialShowAttempts = mockTestShowAttempts,
                                                    initialAttemptId = jumpAttemptId,
                                                    onOpenPyqPapers = { showPyqPapers = true },
                                                    onOpenCertificates = { showAchievements = true },
                                                    onBackToHome = { navigateToTab(ROUTE_HOME) }
                                                )
                                            }
                                            composable(ROUTE_HISTORY) {
                                                HistoryScreen(
                                                    catalog = catalog,
                                                    student = studentState,
                                                    viewModel = viewModel,
                                                    preferences = preferences,
                                                    currentLanguage = preferences.language,
                                                    allVerifiedAttempts = allVerifiedAttempts,
                                                    onResumeChapter = { chapterId ->
                                                        jumpChapterId = chapterId
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onOpenTestResult = { attemptId ->
                                                        jumpAttemptId = attemptId
                                                        mockTestShowAttempts = false
                                                        navigateToTab(ROUTE_MOCK_TEST)
                                                    },
                                                    onOpenAchievements = { showAchievements = true },
                                                    onVerifyCertificate = { certId -> verifyCertificateId = certId },
                                                    onBackToHome = { navigateToTab(ROUTE_HOME) }
                                                )
                                            }
                                            composable(ROUTE_PROFILE) {
                                                ProfileScreen(
                                                    user = user,
                                                    catalog = catalog,
                                                    student = studentState,
                                                    branding = branding,
                                                    currentLanguage = preferences.language,
                                                    isDarkMode = preferences.isDarkMode,
                                                    viewModel = viewModel,
                                                    preferences = preferences,
                                                    creatorProfile = creatorProfile,
                                                    onNavigateToBookmarks = {
                                                        jumpChapterId = null
                                                        studyOpenUploads = false
                                                        studyOpenBookmarks = true
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToResults = {
                                                        jumpAttemptId = null
                                                        mockTestShowAttempts = true
                                                        navigateToTab(ROUTE_MOCK_TEST)
                                                    },
                                                    onNavigateToHistory = { navigateToTab(ROUTE_HISTORY) },
                                                    onOpenAboutCreator = { showAboutCreator = true },
                                                    onOpenPrivacy = { showPrivacy = true },
                                                    onOpenAchievements = { showAchievements = true },
                                                    onOpenNoticeBoard = { showNoticeBoard = true },
                                                    onOpenPyqPapers = { showPyqPapers = true },
                                                    onOpenVerifyCertificate = { verifyCertificateId = "" },
                                                    onOpenCloudAdmin = if (isCloudAdmin) ({ showCloudAdmin = true }) else null,
                                                    onBackToHome = { navigateToTab(ROUTE_HOME) }
                                                )
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }

                        val welcomeName = pendingWelcomeStudentName
                        val activeUser = currentUser
                        if (!showSplash && activeUser != null && activeUser.role != UserRole.SUPER_ADMIN.name && !welcomeName.isNullOrBlank()) {
                            StudentRegistrationWelcomeDialog(
                                studentName = welcomeName,
                                activeLogoPath = branding.activeLogoPath,
                                onDismiss = { viewModel.dismissWelcomeModal() }
                            )
                        }

                        val activeUserForAi = currentUser
                        if (!showSplash && activeUserForAi != null) {
                            FloatingAiAgentOverlay(
                                aiRepository = viewModel.aiRepository,
                                catalog = catalog,
                                currentLanguage = preferences.language.code,
                                studentName = activeUserForAi.fullName
                            )
                        }

                        if (isBusy) {
                            BrandLoadingOverlay(branding = branding)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentRegistrationWelcomeDialog(
    studentName: String,
    activeLogoPath: String?,
    onDismiss: () -> Unit
) {
    val welcomeBody = remember(studentName) {
        WelcomeMessageTemplates.buildBengaliWelcomeMessage(studentName)
    }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, Color(0xFFF7C331)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_welcome_modal")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF061A4C), Color(0xFF10358B), Color(0xFF061A4C))
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CollegeCrestLogo(
                            logoPath = activeLogoPath,
                            size = 64.dp,
                            showGoldRing = true
                        )
                        Text(
                            text = WelcomeMessageTemplates.WELCOME_NOTIFICATION_TITLE,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF7C331)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = welcomeBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0D2E7A),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dismiss_welcome_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFF7C331),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "শুরু করো • Continue to App",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
