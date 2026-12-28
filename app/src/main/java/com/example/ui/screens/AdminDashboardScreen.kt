package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.model.TestScope
import com.example.data.model.UserRole
import com.example.ui.AcademicCatalogState
import com.example.ui.AdminDashboardState
import com.example.ui.ScholarViewModel
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.CollegeCrestLogo
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.PdfPagePreviewDialog
import com.example.util.BrandConstants
import com.example.util.LocalAppStrings
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

private enum class AdminSection(val title: String) {
    OVERVIEW("Overview"),
    CLOUD_USERS("Cloud Users & ₹20"),
    INSTITUTIONS("Institutions"),
    REG_NOTIFICATIONS("Reg. Alerts"),
    HIERARCHY("Hierarchy"),
    CONTENT_STUDIO("PDF & AI"),
    APPROVAL_QUEUE("Approvals"),
    NOTICES_PYQS("Notices & PYQs"),
    CERTIFICATES("Certificates"),
    USERS_TESTS("Tests & Users"),
    CREATOR("Creator"),
    BRANDING("Branding")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminUser: UserEntity,
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
    preferences: AppPreferences,
    branding: BrandingSettingsEntity,
    creatorProfile: CreatorProfileEntity,
    viewModel: ScholarViewModel,
    isBusy: Boolean
) {
    if (adminUser.role != UserRole.SUPER_ADMIN.name) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Unauthorized: Super Admin role required.", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    val strings = LocalAppStrings.current
    val certSettings by viewModel.certificateSettings.collectAsState()
    var activeSection by remember { mutableStateOf(AdminSection.OVERVIEW) }
    val pendingUploadCount = adminState.publicUploadRequests.count { it.approvalStatus == "PENDING" }
    val pendingProfileCount = adminState.profileChangeRequests.count { it.status == "PENDING" }
    val unassignedPdfCount = adminState.unassignedPdfs.count { it.status == "UNASSIGNED" }
    val failedRegEmailCount = adminState.registrationNotifications.count {
        it.emailStatus == com.example.network.RegistrationEmailConstants.STATUS_FAILED
    }
    val pendingInstitutionCount = adminState.institutionSuggestions.count {
        it.status == "PENDING_VERIFICATION"
    }
    val totalPending = adminState.pendingMaterials.size +
        adminState.pendingQuestions.size +
        pendingUploadCount +
        pendingProfileCount +
        unassignedPdfCount +
        pendingInstitutionCount

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF071D4E),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 12.dp)) {
                        if (branding.showOnTopBar) {
                            CollegeCrestLogo(
                                logoPath = branding.activeLogoPath,
                                size = 36.dp,
                                showGoldRing = true
                            )
                        } else {
                            Icon(
                                Icons.Default.WorkspacePremium,
                                contentDescription = "Super Admin",
                                tint = Color(0xFFF7C331),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            "Super Admin",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Control Panel • ${BrandConstants.PLATFORM_TITLE}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF7C331)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setDarkMode(!preferences.isDarkMode) }) {
                        Icon(if (preferences.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Toggle theme")
                    }
                    IconButton(onClick = { viewModel.logout() }, modifier = Modifier.testTag("admin_logout_button")) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = strings.logout)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ScrollableTabRow(selectedTabIndex = activeSection.ordinal, edgePadding = 12.dp) {
                AdminSection.entries.forEach { section ->
                    val label = when {
                        section == AdminSection.INSTITUTIONS && pendingInstitutionCount > 0 -> "${section.title} ($pendingInstitutionCount)"
                        section == AdminSection.APPROVAL_QUEUE && totalPending > 0 -> "${section.title} ($totalPending)"
                        section == AdminSection.REG_NOTIFICATIONS && failedRegEmailCount > 0 -> "${section.title} ($failedRegEmailCount)"
                        else -> section.title
                    }
                    Tab(
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        text = { Text(label) },
                        modifier = Modifier.testTag("admin_tab_${section.name.lowercase()}")
                    )
                }
            }

            when (activeSection) {
                AdminSection.OVERVIEW -> AdminOverviewTab(
                    catalog = catalog,
                    adminState = adminState,
                    preferences = preferences,
                    branding = branding,
                    totalPending = totalPending,
                    viewModel = viewModel,
                    onNavigateSection = { activeSection = it }
                )
                AdminSection.CLOUD_USERS -> {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val regRepo = remember(context) { com.example.data.cloud.RegistrationRepository(context) }
                    CloudUsersAdminScreen(registrationRepo = regRepo)
                }
                AdminSection.INSTITUTIONS -> AdminInstitutionsTab(
                    catalog = catalog,
                    adminState = adminState,
                    viewModel = viewModel
                )
                AdminSection.REG_NOTIFICATIONS -> AdminRegistrationNotificationsTab(
                    adminState = adminState,
                    viewModel = viewModel,
                    isBusy = isBusy
                )
                AdminSection.HIERARCHY -> AdminHierarchyTab(catalog, viewModel)
                AdminSection.CONTENT_STUDIO -> AdminContentStudioTab(catalog, adminState, viewModel, isBusy)
                AdminSection.APPROVAL_QUEUE -> AdminApprovalQueueTab(
                    catalog = catalog,
                    adminState = adminState,
                    viewModel = viewModel,
                    onOpenContentStudio = { activeSection = AdminSection.CONTENT_STUDIO }
                )
                AdminSection.NOTICES_PYQS -> AdminNoticesPyqTab(catalog, viewModel)
                AdminSection.CERTIFICATES -> AdminCertificatesTab(catalog, adminState, branding, certSettings, viewModel)
                AdminSection.USERS_TESTS -> AdminUsersAndTestsTab(catalog, adminState, viewModel)
                AdminSection.CREATOR -> AdminCreatorTab(creatorProfile, viewModel)
                AdminSection.BRANDING -> AdminBrandingTab(branding, viewModel)
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
    preferences: AppPreferences,
    branding: BrandingSettingsEntity,
    totalPending: Int,
    viewModel: ScholarViewModel,
    onNavigateSection: (AdminSection) -> Unit
) {
    val studentUsers = adminState.allUsers.filter { it.role == UserRole.STUDENT.name }
    val activePct = if (studentUsers.isEmpty()) 100 else {
        (studentUsers.count { it.isActive } * 100) / studentUsers.size
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen 9 3-KPI Strip (Students, Chapters, Active %)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiCard(
                    label = "Students",
                    value = studentUsers.size.toString(),
                    icon = Icons.Default.Group,
                    iconTint = Color(0xFF0A2E73),
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    label = "Chapters",
                    value = catalog.allChapters.size.toString(),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    iconTint = Color(0xFF1967D2),
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    label = "Active",
                    value = "$activePct%",
                    icon = Icons.Default.Verified,
                    iconTint = Color(0xFF0E7C5B),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Screen 9 3x2 Action Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminGridTile(
                        title = "Manage\nStudents",
                        icon = Icons.Default.ManageAccounts,
                        modifier = Modifier.weight(1f).testTag("admin_grid_students"),
                        onClick = { onNavigateSection(AdminSection.USERS_TESTS) }
                    )
                    AdminGridTile(
                        title = "Manage\nCourses",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        modifier = Modifier.weight(1f).testTag("admin_grid_courses"),
                        onClick = { onNavigateSection(AdminSection.HIERARCHY) }
                    )
                    AdminGridTile(
                        title = "Upload\nPDF",
                        icon = Icons.Default.UploadFile,
                        modifier = Modifier.weight(1f).testTag("admin_grid_upload"),
                        onClick = { onNavigateSection(AdminSection.CONTENT_STUDIO) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminGridTile(
                        title = if (totalPending > 0) "AI Approval\n($totalPending)" else "AI Content\nApproval",
                        icon = Icons.Default.CloudDone,
                        modifier = Modifier.weight(1f).testTag("admin_grid_approval"),
                        onClick = { onNavigateSection(AdminSection.APPROVAL_QUEUE) }
                    )
                    AdminGridTile(
                        title = "View\nReports",
                        icon = Icons.Default.BarChart,
                        modifier = Modifier.weight(1f).testTag("admin_grid_reports"),
                        onClick = { onNavigateSection(AdminSection.USERS_TESTS) }
                    )
                    AdminGridTile(
                        title = "App\nSettings",
                        icon = Icons.Default.Settings,
                        modifier = Modifier.weight(1f).testTag("admin_grid_settings"),
                        onClick = { onNavigateSection(AdminSection.BRANDING) }
                    )
                }
            }
        }

        // Registration Notifications Quick Summary Card
        item {
            val regLogs = adminState.registrationNotifications
            val failedReg = regLogs.count { it.emailStatus == com.example.network.RegistrationEmailConstants.STATUS_FAILED }
            val sentReg = regLogs.count { it.emailStatus == com.example.network.RegistrationEmailConstants.STATUS_SENT }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateSection(AdminSection.REG_NOTIFICATIONS) }
                    .testTag("admin_reg_notifications_overview_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(
                            imageVector = Icons.Default.MarkEmailUnread,
                            contentDescription = null,
                            tint = if (failedReg > 0) Color(0xFFC62828) else Color(0xFF0A2E73)
                        )
                        Column {
                            Text(
                                "Registration Notifications",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Total: ${studentUsers.size} • Sent: $sentReg • Failed: $failedReg",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (failedReg > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "Open Alerts →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Creator Profile Edit Card (Screen 9)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateSection(AdminSection.CREATOR) }
                    .testTag("admin_creator_profile_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CollegeCrestLogo(logoPath = branding.activeLogoPath, size = 38.dp, showGoldRing = true)
                        Text("Creator Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "Edit Profile →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // College Banner Card (Screen 9 Footer)
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clickable { onNavigateSection(AdminSection.BRANDING) }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CollegeBannerImage(bannerPath = branding.bannerImagePath, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x33071D4E), Color(0xCC071D4E))
                                )
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                BrandConstants.PLATFORM_TITLE,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                BrandConstants.ALL_COLLEGE_TITLE,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF7C331)
                            )
                        }
                    }
                }
            }
        }

        // App & Language Settings
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Platform & Language Settings", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Allow Student Uploads", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.allowStudentUploads,
                            onCheckedChange = { viewModel.adminUpdateSettings(it, preferences.defaultLanguage) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Allow Study PDF Downloads", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.allowPdfDownloads,
                            onCheckedChange = { viewModel.adminSetAllowPdfDownloads(it) },
                            modifier = Modifier.testTag("admin_allow_pdf_downloads_switch")
                        )
                    }
                    Text("Default Platform Language", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = preferences.defaultLanguage == lang,
                                onClick = { viewModel.adminUpdateSettings(preferences.allowStudentUploads, lang) },
                                label = { Text(lang.nativeLabel) }
                            )
                        }
                    }
                }
            }
        }

        // Activity & Error Logs
        item {
            Text("System Activity & Error Logs", style = MaterialTheme.typography.titleLarge)
        }
        items(adminState.systemLogs.take(25), key = { it.id }) { log ->
            Surface(
                color = if (log.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${log.category} • ${log.actorName}", style = MaterialTheme.typography.labelLarge)
                        Text(
                            SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(log.createdAt)),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(log.message, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminGridTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color(0xFFDCEBFF),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = Color(0xFF0A2E73))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                minLines = 2
            )
        }
    }
}

@Composable
private fun AdminHierarchyTab(catalog: AcademicCatalogState, viewModel: ScholarViewModel) {
    var courseCode by remember { mutableStateOf("") }
    var courseName by remember { mutableStateOf("") }
    var univName by remember { mutableStateOf("") }
    var univCode by remember { mutableStateOf("") }
    var univCity by remember { mutableStateOf("") }
    var semNumber by remember { mutableStateOf("3") }
    var subjectCode by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var chapterNum by remember { mutableStateOf("1") }
    var chapterTitle by remember { mutableStateOf("") }
    var chapterOverview by remember { mutableStateOf("") }

    var selectedCourseId by remember(catalog.courses) { mutableStateOf(catalog.courses.firstOrNull()?.id.orEmpty()) }
    var selectedUnivId by remember(catalog.universities) { mutableStateOf(catalog.universities.firstOrNull()?.id.orEmpty()) }
    var selectedSemId by remember(catalog.semesters) { mutableStateOf(catalog.semesters.firstOrNull()?.id.orEmpty()) }
    var selectedSubjectId by remember(catalog.subjects) { mutableStateOf(catalog.subjects.firstOrNull()?.id.orEmpty()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Course (BA, BSc, BCom, etc.)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = courseCode, onValueChange = { courseCode = it }, label = { Text("Course Code (e.g. BCA)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = courseName, onValueChange = { courseName = it }, label = { Text("Course Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        if (courseCode.isNotBlank() && courseName.isNotBlank()) {
                            viewModel.adminAddCourse(courseCode, courseName, "University undergraduate degree")
                            courseCode = ""; courseName = ""
                        }
                    }) { Text("Add Course") }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add University (under ${catalog.courses.find { it.id == selectedCourseId }?.code ?: "Course"})", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        catalog.courses.forEach { c ->
                            FilterChip(selected = selectedCourseId == c.id, onClick = { selectedCourseId = c.id }, label = { Text(c.code) })
                        }
                    }
                    OutlinedTextField(value = univName, onValueChange = { univName = it }, label = { Text("University Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = univCode, onValueChange = { univCode = it }, label = { Text("Short Code") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = univCity, onValueChange = { univCity = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(onClick = {
                        if (univName.isNotBlank()) {
                            viewModel.adminAddUniversity(selectedCourseId, univName, univCode.ifBlank { "UNIV" }, univCity.ifBlank { "India" })
                            univName = ""; univCode = ""; univCity = ""
                        }
                    }) { Text("Add University") }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Semester / Subject / Chapter", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = semNumber, onValueChange = { semNumber = it }, label = { Text("Sem #") }, singleLine = true, modifier = Modifier.width(90.dp))
                        Button(onClick = {
                            val num = semNumber.toIntOrNull() ?: 1
                            if (selectedUnivId.isNotBlank()) {
                                viewModel.adminAddSemester(selectedUnivId, num, "Semester $num")
                            }
                        }) { Text("Add Semester") }
                    }
                    HorizontalDivider()
                    OutlinedTextField(value = subjectCode, onValueChange = { subjectCode = it }, label = { Text("Subject Code (e.g. MATH-301)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        if (subjectName.isNotBlank() && selectedSemId.isNotBlank()) {
                            viewModel.adminAddSubject(selectedSemId, subjectCode.ifBlank { "SUB" }, subjectName, "University core subject")
                            subjectCode = ""; subjectName = ""
                        }
                    }) { Text("Add Subject to Semester") }
                    HorizontalDivider()
                    OutlinedTextField(value = chapterNum, onValueChange = { chapterNum = it }, label = { Text("Chapter Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = chapterTitle, onValueChange = { chapterTitle = it }, label = { Text("Chapter Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = chapterOverview, onValueChange = { chapterOverview = it }, label = { Text("Chapter Overview") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        if (chapterTitle.isNotBlank() && selectedSubjectId.isNotBlank()) {
                            viewModel.adminAddChapter(selectedSubjectId, chapterNum.toIntOrNull() ?: 1, chapterTitle, chapterOverview.ifBlank { "Core syllabus chapter" })
                            chapterTitle = ""; chapterOverview = ""
                        }
                    }, modifier = Modifier.testTag("admin_add_chapter_button")) { Text("Add Chapter") }
                }
            }
        }
    }
}

@Composable
private fun AdminApprovalQueueTab(
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
    viewModel: ScholarViewModel,
    onOpenContentStudio: () -> Unit
) {
    val strings = LocalAppStrings.current
    var previewPdfPair by remember { mutableStateOf<Pair<String, String>?>(null) }
    val pendingUploads = adminState.publicUploadRequests.filter { it.approvalStatus == "PENDING" }
    val pendingProfileRequests = adminState.profileChangeRequests.filter { it.status == "PENDING" }
    val unassignedPdfs = adminState.unassignedPdfs.filter { it.status == "UNASSIGNED" }

    fun resolveAcademicLabel(fieldName: String, rawValue: String): String {
        if (rawValue.isBlank()) return "Not set"
        return when (fieldName) {
            "courseId" -> catalog.courses.find { it.id == rawValue }?.let { "${it.code} (${it.name})" } ?: rawValue
            "semesterId" -> catalog.semesters.find { it.id == rawValue }?.title ?: rawValue
            else -> rawValue
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.pendingApprovalTitle, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            FirebaseAiNoticeBanner(noticeText = viewModel.aiRepository.statusNotice)
        }

        if (unassignedPdfs.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${unassignedPdfs.size} Unassigned PDF(s) Need Placement",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            TextButton(onClick = onOpenContentStudio) {
                                Text("Assign in PDF & AI →")
                            }
                        }
                        unassignedPdfs.forEach { pdf ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                                Text(pdf.fileName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                TextButton(onClick = { previewPdfPair = pdf.localPath to pdf.fileName }) {
                                    Text("Preview")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (
            adminState.pendingMaterials.isEmpty() &&
            adminState.pendingQuestions.isEmpty() &&
            pendingUploads.isEmpty() &&
            pendingProfileRequests.isEmpty() &&
            unassignedPdfs.isEmpty()
        ) {
            item { EmptyIllustrationCard("No pending profile verifications, AI drafts, or upload requests right now.") }
        }

        if (pendingProfileRequests.isNotEmpty()) {
            item {
                Text(
                    "Student Profile Verification Requests (${pendingProfileRequests.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(pendingProfileRequests, key = { it.id }) { req ->
            var adminNote by remember(req.id) { mutableStateOf("") }
            val diffLines = buildList {
                if (req.requestedStudentId != req.currentStudentId) {
                    add("Student ID: ${req.currentStudentId.ifBlank { "Unset" }} → ${req.requestedStudentId}")
                }
                if (req.requestedSubjectCode != req.currentSubjectCode) {
                    add("Subject Code: ${req.currentSubjectCode.ifBlank { "Unset" }} → ${req.requestedSubjectCode}")
                }
                if (req.requestedCourseId != req.currentCourseId) {
                    add("Course: ${resolveAcademicLabel("courseId", req.currentCourseId)} → ${resolveAcademicLabel("courseId", req.requestedCourseId)}")
                }
                if (req.requestedSemesterId != req.currentSemesterId) {
                    add("Semester: ${resolveAcademicLabel("semesterId", req.currentSemesterId)} → ${resolveAcademicLabel("semesterId", req.requestedSemesterId)}")
                }
                if (req.requestedSubjectName.isNotBlank() && req.requestedSubjectName != req.currentSubjectName) {
                    add("Subject: ${req.currentSubjectName.ifBlank { "Unset" }} → ${req.requestedSubjectName}")
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${req.studentName} (${req.currentStudentId})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(color = Color(0xFFFFF3E0), shape = MaterialTheme.shapes.small) {
                            Text(
                                "Verification Required",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE65100),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    diffLines.forEach { line ->
                        Text(line, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    if (req.reason.isNotBlank()) {
                        Text("Student Reason: ${req.reason}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Super Admin Verification Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.adminReviewProfileChangeRequest(req.id, false, adminNote) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).testTag("reject_profile_req_${req.id}")
                        ) { Text(strings.reject) }
                        Button(
                            onClick = { viewModel.adminReviewProfileChangeRequest(req.id, true, adminNote) },
                            modifier = Modifier.weight(1f).testTag("approve_profile_req_${req.id}")
                        ) { Text(strings.approve) }
                    }
                }
            }
        }

        items(adminState.pendingMaterials, key = { it.id }) { mat ->
            var editTitle by remember(mat.id) { mutableStateOf(mat.title) }
            var editSummary by remember(mat.id) { mutableStateOf(mat.summary) }
            var reviewNote by remember(mat.id) { mutableStateOf(mat.reviewNote) }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        AssistChip(onClick = {}, label = { Text(if (mat.isAiGenerated) "AI Generated Draft" else "Pending Material") })
                        if (mat.needsAdminReview) {
                            AssistChip(onClick = {}, label = { Text("Needs OCR/Review") })
                        }
                    }
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Edit Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editSummary, onValueChange = { editSummary = it }, label = { Text("Edit Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reviewNote, onValueChange = { reviewNote = it }, label = { Text("Admin Verification Note") }, modifier = Modifier.fillMaxWidth())
                    if (mat.sourcePdfPath != null) {
                        OutlinedButton(onClick = { previewPdfPair = mat.sourcePdfPath to (mat.sourcePdfName ?: "Source.pdf") }) {
                            Text("Preview Attached PDF")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.adminApproveMaterial(mat, false, editTitle, editSummary, reviewNote) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) { Text(strings.reject) }
                        Button(
                            onClick = { viewModel.adminApproveMaterial(mat, true, editTitle, editSummary, reviewNote) },
                            modifier = Modifier.weight(1f).testTag("approve_material_${mat.id}")
                        ) { Text(strings.approve) }
                    }
                }
            }
        }

        items(adminState.pendingQuestions, key = { it.id }) { q ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pending AI ${q.type}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(q.questionText, style = MaterialTheme.typography.titleMedium)
                    Text("Answer: ${q.answerText}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { viewModel.adminApproveQuestion(q, false) }, modifier = Modifier.weight(1f)) { Text(strings.reject) }
                        Button(onClick = { viewModel.adminApproveQuestion(q, true) }, modifier = Modifier.weight(1f)) { Text(strings.approve) }
                    }
                }
            }
        }

        items(pendingUploads, key = { it.id }) { upl ->
            var feedback by remember(upl.id) { mutableStateOf("") }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Student Public Upload • ${upl.studentName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(upl.title, style = MaterialTheme.typography.titleMedium)
                    if (upl.notesText.isNotBlank()) Text(upl.notesText, style = MaterialTheme.typography.bodySmall)
                    if (upl.pdfPath != null) {
                        OutlinedButton(onClick = { previewPdfPair = upl.pdfPath to (upl.pdfFileName ?: "StudentUpload.pdf") }) {
                            Text("Inspect PDF")
                        }
                    }
                    OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Feedback to Student") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { viewModel.adminReviewStudentUpload(upl, false, feedback) }, modifier = Modifier.weight(1f)) { Text(strings.reject) }
                        Button(onClick = { viewModel.adminReviewStudentUpload(upl, true, feedback) }, modifier = Modifier.weight(1f)) { Text(strings.approve) }
                    }
                }
            }
        }

        if (adminState.profileChangeLogs.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Recent Profile Change Audit Logs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(adminState.profileChangeLogs.take(15), key = { it.id }) { log ->
                val studentLabel = adminState.allUsers.find { it.id == log.userId }?.fullName ?: log.userId
                val actorLabel = if (log.actorId == log.userId) "Student" else "Super Admin"
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "$studentLabel • ${log.changedField}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(log.createdAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${log.oldValue} → ${log.newValue}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Verification: ${log.verificationType} • By $actorLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    previewPdfPair?.let { (path, name) ->
        PdfPagePreviewDialog(pdfPath = path, fileName = name, onDismiss = { previewPdfPair = null })
    }
}

@Composable
private fun AdminUsersAndTestsTab(
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
    viewModel: ScholarViewModel
) {
    var testTitle by remember { mutableStateOf("") }
    var testDuration by remember { mutableStateOf("15") }
    var testScope by remember { mutableStateOf(TestScope.CHAPTER) }
    val approvedMcqs = remember(catalog.approvedQuestions) {
        catalog.approvedQuestions.filter { it.type == "MCQ" }
    }
    val selectedMcqIds = remember { mutableStateListOf<String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create & Publish Mock Test", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(value = testTitle, onValueChange = { testTitle = it }, label = { Text("Mock Test Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = testDuration, onValueChange = { testDuration = it }, label = { Text("Duration (minutes)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TestScope.entries.forEach { sc ->
                            FilterChip(selected = testScope == sc, onClick = { testScope = sc }, label = { Text(sc.label) })
                        }
                    }
                    Text("Select Approved MCQs (${selectedMcqIds.size} selected):", style = MaterialTheme.typography.labelMedium)
                    approvedMcqs.take(8).forEach { q ->
                        val checked = q.id in selectedMcqIds
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedMcqIds.add(q.id) else selectedMcqIds.remove(q.id)
                                }
                            )
                            Text(q.questionText.take(65), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Button(
                        onClick = {
                            val firstQ = approvedMcqs.find { it.id in selectedMcqIds }
                            viewModel.adminCreateMockTest(
                                title = testTitle,
                                description = "${testScope.label} mock evaluation",
                                scope = testScope,
                                courseId = firstQ?.courseId.orEmpty(),
                                semesterId = firstQ?.semesterId.orEmpty(),
                                subjectId = firstQ?.subjectId.orEmpty(),
                                chapterId = firstQ?.chapterId.orEmpty(),
                                durationMinutes = testDuration.toIntOrNull() ?: 15,
                                questionIds = selectedMcqIds.toList()
                            )
                            testTitle = ""
                            selectedMcqIds.clear()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Publish Mock Test") }
                }
            }
        }

        item { Text("Registered Accounts (${adminState.allUsers.size})", style = MaterialTheme.typography.titleLarge) }
        items(adminState.allUsers, key = { it.id }) { usr ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.medium) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${usr.fullName} (${usr.role})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        val idLabel = usr.studentId.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty()
                        val contactLabel = usr.email ?: usr.phone?.let { com.example.security.SecurityUtils.maskPhone(it) } ?: "No identifier"
                        Text("$idLabel$contactLabel • ${usr.accountStatus}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (usr.role != UserRole.SUPER_ADMIN.name) {
                        Switch(
                            checked = usr.isActive,
                            onCheckedChange = { viewModel.adminToggleUserActive(usr) }
                        )
                    }
                }
            }
        }

        item { Text("All Mock Test Results (${adminState.allAttempts.size})", style = MaterialTheme.typography.titleLarge) }
        items(adminState.allAttempts.take(20), key = { it.id }) { att ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.small) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(att.testTitle, style = MaterialTheme.typography.titleSmall)
                        Text("${att.mode} • ${att.correctCount}/${att.totalQuestions} correct", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${att.score}/${att.totalMarks}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
