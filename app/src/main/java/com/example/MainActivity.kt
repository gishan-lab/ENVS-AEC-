package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.example.data.model.UserRole
import com.example.ui.ScholarViewModel
import com.example.ui.components.BrandLoadingOverlay
import com.example.ui.components.BrandSplashScreen
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.screens.*
import com.example.ui.theme.ScholarHubTheme
import com.example.util.BrandConstants
import com.example.util.LocalAppStrings
import com.example.util.LocalAuthStrings
import com.example.util.authStringsFor
import com.example.util.stringsFor

private const val ROUTE_HOME = "home"
private const val ROUTE_STUDY = "study"
private const val ROUTE_MOCK_TEST = "mock_test"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_PROFILE = "profile"

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                                        contentWindowInsets = WindowInsets.safeDrawing,
                                        topBar = {
                                            TopAppBar(
                                                colors = TopAppBarDefaults.topAppBarColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                title = {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        if (branding.showOnTopBar) {
                                                            CollegeCrestLogo(
                                                                logoPath = branding.activeLogoPath,
                                                                size = 36.dp,
                                                                showGoldRing = true,
                                                                modifier = Modifier.testTag("dashboard_topbar_logo")
                                                            )
                                                        }
                                                        Column {
                                                            Text(
                                                                text = BrandConstants.COLLEGE_NAME,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.secondary,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Text(
                                                                text = BrandConstants.PLATFORM_TITLE,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                            )
                                        },
                                        bottomBar = {
                                            NavigationBar(
                                                windowInsets = WindowInsets.navigationBars
                                            ) {
                                                NavigationBarItem(
                                                    selected = currentRoute == ROUTE_HOME,
                                                    onClick = { navigateToTab(ROUTE_HOME) },
                                                    icon = {
                                                        Icon(
                                                            if (currentRoute == ROUTE_HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                                            contentDescription = strings.navHome
                                                        )
                                                    },
                                                    label = { Text(strings.navHome, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_home")
                                                )
                                                NavigationBarItem(
                                                    selected = currentRoute == ROUTE_STUDY,
                                                    onClick = {
                                                        jumpChapterId = null
                                                        studySearchQuery = ""
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    icon = {
                                                        Icon(
                                                            if (currentRoute == ROUTE_STUDY) Icons.AutoMirrored.Filled.MenuBook else Icons.Outlined.MenuBook,
                                                            contentDescription = strings.navStudy
                                                        )
                                                    },
                                                    label = { Text(strings.navStudy, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_study")
                                                )
                                                NavigationBarItem(
                                                    selected = currentRoute == ROUTE_MOCK_TEST,
                                                    onClick = {
                                                        mockTestShowAttempts = false
                                                        navigateToTab(ROUTE_MOCK_TEST)
                                                    },
                                                    icon = {
                                                        Icon(
                                                            if (currentRoute == ROUTE_MOCK_TEST) Icons.Filled.Quiz else Icons.Outlined.Quiz,
                                                            contentDescription = strings.navMockTest
                                                        )
                                                    },
                                                    label = { Text(strings.navMockTest, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_mock_test")
                                                )
                                                NavigationBarItem(
                                                    selected = currentRoute == ROUTE_HISTORY,
                                                    onClick = { navigateToTab(ROUTE_HISTORY) },
                                                    icon = {
                                                        Icon(
                                                            if (currentRoute == ROUTE_HISTORY) Icons.Filled.History else Icons.Outlined.History,
                                                            contentDescription = strings.navHistory
                                                        )
                                                    },
                                                    label = { Text(strings.navHistory, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_history")
                                                )
                                                NavigationBarItem(
                                                    selected = currentRoute == ROUTE_PROFILE,
                                                    onClick = { navigateToTab(ROUTE_PROFILE) },
                                                    icon = {
                                                        Icon(
                                                            if (currentRoute == ROUTE_PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                                            contentDescription = strings.navProfile
                                                        )
                                                    },
                                                    label = { Text(strings.navProfile, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_profile")
                                                )
                                            }
                                        }
                                    ) { innerPadding ->
                                        NavHost(
                                            navController = navController,
                                            startDestination = ROUTE_HOME,
                                            modifier = Modifier.fillMaxSize().padding(innerPadding)
                                        ) {
                                            composable(ROUTE_HOME) {
                                                HomeDashboardScreen(
                                                    user = user,
                                                    catalog = catalog,
                                                    student = studentState,
                                                    branding = branding,
                                                    currentLanguage = preferences.language,
                                                    viewModel = viewModel,
                                                    onOpenSubject = { subject ->
                                                        jumpSubjectId = subject.id
                                                        jumpChapterId = null
                                                        studySearchQuery = ""
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onResumeChapter = { chapterId ->
                                                        jumpChapterId = chapterId
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onSearchStudy = { query ->
                                                        studySearchQuery = query
                                                        jumpChapterId = null
                                                        jumpSubjectId = null
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToStudy = {
                                                        jumpChapterId = null
                                                        studySearchQuery = ""
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToAiStudy = {
                                                        val firstChap = catalog.approvedChapters.firstOrNull { ch ->
                                                            catalog.approvedMaterials.any { it.chapterId == ch.id }
                                                        } ?: catalog.approvedChapters.firstOrNull()
                                                        jumpChapterId = firstChap?.id
                                                        studyReaderTab = ChapterReaderTab.NOTES
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToMockTests = {
                                                        mockTestShowAttempts = false
                                                        navigateToTab(ROUTE_MOCK_TEST)
                                                    },
                                                    onNavigateToHistory = { navigateToTab(ROUTE_HISTORY) },
                                                    onOpenPyqPapers = { showPyqPapers = true },
                                                    onOpenNoticeBoard = { showNoticeBoard = true },
                                                    onOpenAchievements = { showAchievements = true },
                                                    onOpenVerifyCertificate = { verifyCertificateId = "" }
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
                                                    onOpenPyqPapers = { showPyqPapers = true }
                                                )
                                            }
                                            composable(ROUTE_MOCK_TEST) {
                                                MockTestScreen(
                                                    catalog = catalog,
                                                    student = studentState,
                                                    viewModel = viewModel,
                                                    initialShowAttempts = mockTestShowAttempts,
                                                    onOpenCertificates = { showAchievements = true }
                                                )
                                            }
                                            composable(ROUTE_HISTORY) {
                                                HistoryScreen(
                                                    catalog = catalog,
                                                    student = studentState,
                                                    onResumeChapter = { chapterId ->
                                                        jumpChapterId = chapterId
                                                        studyReaderTab = ChapterReaderTab.ALL
                                                        studyOpenBookmarks = false
                                                        studyOpenUploads = false
                                                        navigateToTab(ROUTE_STUDY)
                                                    }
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
                                                    onNavigateToBookmarks = {
                                                        jumpChapterId = null
                                                        studyOpenUploads = false
                                                        studyOpenBookmarks = true
                                                        navigateToTab(ROUTE_STUDY)
                                                    },
                                                    onNavigateToResults = {
                                                        mockTestShowAttempts = true
                                                        navigateToTab(ROUTE_MOCK_TEST)
                                                    },
                                                    onNavigateToHistory = { navigateToTab(ROUTE_HISTORY) },
                                                    onOpenAboutCreator = { showAboutCreator = true },
                                                    onOpenPrivacy = { showPrivacy = true },
                                                    onOpenAchievements = { showAchievements = true },
                                                    onOpenNoticeBoard = { showNoticeBoard = true },
                                                    onOpenPyqPapers = { showPyqPapers = true },
                                                    onOpenVerifyCertificate = { verifyCertificateId = "" }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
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
