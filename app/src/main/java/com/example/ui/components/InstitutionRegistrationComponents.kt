package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.domain.AcademicScopeHelper
import com.example.ui.AcademicCatalogState
import com.example.util.BrandConstants

data class AllCollegeUiLabels(
    val platformTitle: String,
    val forAllColleges: String,
    val adminCanAddMore: String,
    val createAccountTitle: String,
    val createAccountSubtitle: String,
    val fullName: String,
    val emailAddress: String,
    val mobileOptional: String,
    val password: String,
    val state: String,
    val university: String,
    val college: String,
    val course: String,
    val academicSession: String,
    val semester: String,
    val subjects: String,
    val preferredLanguage: String,
    val cantFindInstitution: String,
    val submitSuggestionTitle: String,
    val customUnivHint: String,
    val customCollegeHint: String,
    val cityHint: String,
    val pendingVerificationNote: String,
    val createAccountButton: String,
    val searchPlaceholder: String,
    val noMatches: String,
    val updateAcademicDetails: String,
    val saveChanges: String,
    val cancel: String
)

fun allCollegeLabelsFor(language: AppLanguage): AllCollegeUiLabels = when (language) {
    AppLanguage.BENGALI -> AllCollegeUiLabels(
        platformTitle = "ALL COLLEGE LEARNING PLATFORM",
        forAllColleges = "সব কলেজের ছাত্রছাত্রীদের জন্য",
        adminCanAddMore = "উদাহরণস্বরূপ কোর্সের বিভাগ। Admin নতুন কোর্স, বিশ্ববিদ্যালয় ও কলেজ যোগ করতে পারবেন।",
        createAccountTitle = "Create Student Account",
        createAccountSubtitle = "ENVS / AEC® Smart Learning Platform",
        fullName = "পূর্ণ নাম (Full Name)",
        emailAddress = "ইমেল ঠিকানা (Email Address)",
        mobileOptional = "মোবাইল নম্বর (ঐচ্ছিক যদি ইমেল থাকে)",
        password = "পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)",
        state = "রাজ্য (State)",
        university = "বিশ্ববিদ্যালয় (University)",
        college = "কলেজ (College)",
        course = "কোর্স (Course)",
        academicSession = "শিক্ষাবর্ষ (Academic Session)",
        semester = "সেমিস্টার / বর্ষ (Semester)",
        subjects = "বিষয় নির্বাচন (Subjects)",
        preferredLanguage = "পছন্দের ভাষা (Preferred Language)",
        cantFindInstitution = "আমার কলেজ / বিশ্ববিদ্যালয় খুঁজে পাচ্ছি না",
        submitSuggestionTitle = "কলেজ / বিশ্ববিদ্যালয় যোগ করার অনুরোধ",
        customUnivHint = "বিশ্ববিদ্যালয়ের নাম লিখুন",
        customCollegeHint = "কলেজের নাম লিখুন",
        cityHint = "শহর / জেলা (ঐচ্ছিক)",
        pendingVerificationNote = "এটি 'Pending Verification' হিসাবে সংরক্ষিত হবে এবং Admin যাচাইয়ের পর অনুমোদিত হবে।",
        createAccountButton = "স্টুডেন্ট অ্যাকাউন্ট তৈরি করুন",
        searchPlaceholder = "খুঁজুন...",
        noMatches = "কোনো ফলাফল পাওয়া যায়নি",
        updateAcademicDetails = "একাডেমিক তথ্য আপডেট করুন",
        saveChanges = "সংরক্ষণ করুন",
        cancel = "বাতিল"
    )
    AppLanguage.HINDI -> AllCollegeUiLabels(
        platformTitle = "ALL COLLEGE LEARNING PLATFORM",
        forAllColleges = "सभी कॉलेजों के विद्यार्थियों के लिए",
        adminCanAddMore = "उदाहरण के लिए कोर्स विभाग। Admin नए कोर्स, विश्वविद्यालय और कॉलेज जोड़ सकते हैं।",
        createAccountTitle = "Create Student Account",
        createAccountSubtitle = "ENVS / AEC® Smart Learning Platform",
        fullName = "पूरा नाम (Full Name)",
        emailAddress = "ईमेल पता (Email Address)",
        mobileOptional = "मोबाइल नंबर (ईमेल होने पर वैकल्पिक)",
        password = "पासवर्ड (न्यूनतम 6 अक्षर)",
        state = "राज्य (State)",
        university = "विश्वविद्यालय (University)",
        college = "कॉलेज (College)",
        course = "कोर्स (Course)",
        academicSession = "शैक्षणिक सत्र (Academic Session)",
        semester = "सेमेस्टर / वर्ष (Semester)",
        subjects = "विषय चयन (Subjects)",
        preferredLanguage = "पसंदीदा भाषा (Preferred Language)",
        cantFindInstitution = "मेरा कॉलेज / विश्वविद्यालय नहीं मिल रहा है",
        submitSuggestionTitle = "कॉलेज / विश्वविद्यालय जोड़ने का अनुरोध",
        customUnivHint = "विश्वविद्यालय का नाम दर्ज करें",
        customCollegeHint = "कॉलेज का नाम दर्ज करें",
        cityHint = "शहर / जिला (वैकल्पिक)",
        pendingVerificationNote = "यह 'Pending Verification' के रूप में सहेजा जाएगा और Admin की जाँच के बाद मान्य होगा।",
        createAccountButton = "स्टूडेंट अकाउंट बनाएं",
        searchPlaceholder = "खोजें...",
        noMatches = "कोई परिणाम नहीं मिला",
        updateAcademicDetails = "शैक्षणिक विवरण अपडेट करें",
        saveChanges = "सहेजें",
        cancel = "रद्द करें"
    )
    AppLanguage.ENGLISH -> AllCollegeUiLabels(
        platformTitle = "ALL COLLEGE LEARNING PLATFORM",
        forAllColleges = "For students of all recognized colleges & universities",
        adminCanAddMore = "Sample course divisions shown. Super Admin can add more courses, universities, and colleges.",
        createAccountTitle = "Create Student Account",
        createAccountSubtitle = "ENVS / AEC® Smart Learning Platform",
        fullName = "Full Name",
        emailAddress = "Email Address",
        mobileOptional = "Mobile Number (optional if email used)",
        password = "Password (min 6 chars)",
        state = "State",
        university = "University",
        college = "College",
        course = "Course",
        academicSession = "Academic Session",
        semester = "Semester / Year",
        subjects = "Subject Combination",
        preferredLanguage = "Preferred Language",
        cantFindInstitution = "I cannot find my College / University",
        submitSuggestionTitle = "Suggest Missing College / University",
        customUnivHint = "Enter your University name",
        customCollegeHint = "Enter your College name",
        cityHint = "City / District (optional)",
        pendingVerificationNote = "Submitted institutions are saved as Pending Verification until reviewed by Super Admin.",
        createAccountButton = "Create Student Account",
        searchPlaceholder = "Search...",
        noMatches = "No matches found",
        updateAcademicDetails = "Update Academic Details",
        saveChanges = "Save Changes",
        cancel = "Cancel"
    )
}

@Composable
fun AllCollegeCourseShowcaseCard(
    courses: List<CourseEntity>,
    language: AppLanguage,
    selectedCourseId: String = "",
    onCourseSelected: ((CourseEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val labels = remember(language) { allCollegeLabelsFor(language) }
    val displayCourses = remember(courses) {
        if (courses.isNotEmpty()) courses.sortedBy { it.orderIndex }
        else IndiaInstitutionSeedData.defaultCourses()
    }
    val gold = Color(0xFFC59B27)
    val navy = Color(0xFF0A265A)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("all_college_course_showcase"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
        border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(gold.copy(alpha = 0.6f), Color(0xFF3B82F6).copy(alpha = 0.45f)))),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = BrandConstants.PLATFORM_TITLE,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = navy
            )
            Text(
                text = labels.platformTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = gold,
                textAlign = TextAlign.Center
            )
            Text(
                text = BrandConstants.MOTTO,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF475569)
            )
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Text(
                text = labels.forAllColleges,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displayCourses.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { course ->
                            val isSelected = selectedCourseId == course.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) Color(0xFFE8F0FF) else Color(0xFFF6F7F9),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF1D4ED8) else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = onCourseSelected != null) {
                                        onCourseSelected?.invoke(course)
                                    }
                                    .testTag("course_tile_${course.code.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = course.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color(0xFF0A2E8A) else Color(0xFF0F172A)
                                    )
                                    if (course.level == "PG") {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PG",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = gold
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Text(
                text = labels.adminCanAddMore,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
        }
    }
}

data class SearchableOption(
    val id: String,
    val label: String,
    val subtitle: String = "",
    val badge: String = ""
)

@Composable
fun SearchablePickerField(
    label: String,
    placeholder: String,
    selectedText: String,
    options: List<SearchableOption>,
    selectedId: String,
    onSelect: (SearchableOption) -> Unit,
    searchPlaceholder: String = "Search...",
    noMatchesText: String = "No matches found",
    enabled: Boolean = true,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    var openDialog by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1E293B)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (enabled) Color(0xFFF8FAFC) else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = enabled) {
                    query = ""
                    openDialog = true
                }
                .let { if (testTag.isNotBlank()) it.testTag(testTag) else it }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedText.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selectedText.isNotBlank()) Color(0xFF0F172A) else Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = label,
                    tint = Color(0xFF475569)
                )
            }
        }
    }

    if (openDialog) {
        val filtered = remember(options, query) {
            if (query.isBlank()) options
            else options.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.subtitle.contains(query, ignoreCase = true) ||
                    it.badge.contains(query, ignoreCase = true)
            }
        }
        Dialog(onDismissRequest = { openDialog = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A265A)
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(searchPlaceholder) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(noMatchesText, color = Color(0xFF64748B))
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filtered, key = { it.id }) { opt ->
                                val isSelected = opt.id == selectedId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(0xFFE8F0FF) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF1D4ED8) else Color(0xFFE2E8F0)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onSelect(opt)
                                            openDialog = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = opt.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0F172A)
                                            )
                                            if (opt.subtitle.isNotBlank()) {
                                                Text(
                                                    text = opt.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        }
                                        if (opt.badge.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFEF3C7)
                                            ) {
                                                Text(
                                                    text = opt.badge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF92400E),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(
                        onClick = { openDialog = false },
                        modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpenStudentRegistrationCard(
    catalog: AcademicCatalogState,
    currentLanguage: AppLanguage,
    isBusy: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onSubmitRegistration: (
        fullName: String,
        email: String?,
        phone: String?,
        password: String,
        stateId: String,
        universityId: String,
        collegeId: String,
        courseId: String,
        academicSessionId: String,
        semesterId: String,
        selectedSubjectIds: List<String>,
        subjectSummaryName: String,
        language: AppLanguage,
        customUniversityName: String,
        customCollegeName: String,
        customCity: String,
        stateName: String,
        parentUniversityName: String
    ) -> Unit,
    onError: (String) -> Unit
) {
    val labels = remember(currentLanguage) { allCollegeLabelsFor(currentLanguage) }
    val states = remember(catalog.states) {
        if (catalog.states.isNotEmpty()) catalog.states else IndiaInstitutionSeedData.defaultStates()
    }
    val sessions = remember(catalog.academicSessions) {
        if (catalog.academicSessions.isNotEmpty()) catalog.academicSessions else IndiaInstitutionSeedData.defaultAcademicSessions()
    }
    val courses = remember(catalog.courses) {
        if (catalog.courses.isNotEmpty()) catalog.courses else IndiaInstitutionSeedData.defaultCourses()
    }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var selectedStateId by remember { mutableStateOf("") }
    var selectedUniversityId by remember { mutableStateOf("") }
    var selectedCollegeId by remember { mutableStateOf("") }
    var selectedCourseId by remember { mutableStateOf("") }
    var selectedSessionId by remember(sessions) { mutableStateOf(sessions.firstOrNull()?.id.orEmpty()) }
    var selectedSemesterId by remember { mutableStateOf("") }
    var selectedSubjectIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var showMissingInstitution by remember { mutableStateOf(false) }
    var customUniversityName by remember { mutableStateOf("") }
    var customCollegeName by remember { mutableStateOf("") }
    var customCity by remember { mutableStateOf("") }

    val univsForState = remember(catalog.universities, selectedStateId) {
        AcademicScopeHelper.universitiesForState(catalog.universities, selectedStateId)
    }
    val selectedUniv = univsForState.find { it.id == selectedUniversityId }
    val collegesForUniv = remember(catalog.colleges, selectedUniversityId, selectedStateId) {
        AcademicScopeHelper.collegesForUniversity(catalog.colleges, selectedUniversityId, selectedStateId)
    }
    val selectedCollege = collegesForUniv.find { it.id == selectedCollegeId }
    val availableCourses = remember(courses, selectedUniv, selectedCollege) {
        AcademicScopeHelper.coursesForInstitution(courses, selectedUniv, selectedCollege)
    }
    val semestersForUniv = remember(catalog.semesters, selectedUniversityId) {
        AcademicScopeHelper.semestersForUniversity(catalog.semesters, selectedUniversityId)
    }
    val subjectsForSem = remember(catalog.subjects, selectedSemesterId) {
        AcademicScopeHelper.subjectsForSemester(catalog.subjects, selectedSemesterId)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AllCollegeCourseShowcaseCard(
            courses = courses,
            language = currentLanguage,
            selectedCourseId = selectedCourseId,
            onCourseSelected = { selectedCourseId = it.id }
        )

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
            border = BorderStroke(1.2.dp, Color(0xFFDBEAFE)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = labels.createAccountTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0A265A)
                    )
                    Text(
                        text = labels.createAccountSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569)
                    )
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(labels.fullName) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_reg_name_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(labels.emailAddress) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_reg_email_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                    label = { Text(labels.mobileOptional) },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_reg_phone_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(labels.password) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_reg_password_input")
                )

                // State -> University -> College -> Course -> Academic Session -> Semester
                SearchablePickerField(
                    label = labels.state,
                    placeholder = "Select your state",
                    selectedText = states.find { it.id == selectedStateId }?.name.orEmpty(),
                    options = states.map { SearchableOption(it.id, it.name, badge = it.code) },
                    selectedId = selectedStateId,
                    searchPlaceholder = labels.searchPlaceholder,
                    noMatchesText = labels.noMatches,
                    testTag = "open_reg_state_picker",
                    onSelect = {
                        selectedStateId = it.id
                        selectedUniversityId = ""
                        selectedCollegeId = ""
                        selectedSemesterId = ""
                        selectedSubjectIds = emptySet()
                    }
                )

                SearchablePickerField(
                    label = labels.university,
                    placeholder = if (selectedStateId.isBlank()) "Select state first" else "Select your university",
                    selectedText = selectedUniv?.name.orEmpty().ifBlank { customUniversityName },
                    options = univsForState.map {
                        SearchableOption(it.id, it.name, subtitle = it.city, badge = it.shortCode)
                    },
                    selectedId = selectedUniversityId,
                    enabled = selectedStateId.isNotBlank(),
                    searchPlaceholder = labels.searchPlaceholder,
                    noMatchesText = labels.noMatches,
                    testTag = "open_reg_university_picker",
                    onSelect = {
                        selectedUniversityId = it.id
                        selectedCollegeId = ""
                        customUniversityName = ""
                        selectedSemesterId = AcademicScopeHelper.semestersForUniversity(catalog.semesters, it.id).firstOrNull()?.id.orEmpty()
                        selectedSubjectIds = emptySet()
                    }
                )

                SearchablePickerField(
                    label = labels.college,
                    placeholder = if (selectedUniversityId.isBlank()) "Select university first" else "Select your college",
                    selectedText = selectedCollege?.name.orEmpty().ifBlank { customCollegeName },
                    options = collegesForUniv.map {
                        SearchableOption(it.id, it.name, subtitle = it.city, badge = it.shortCode)
                    },
                    selectedId = selectedCollegeId,
                    enabled = selectedUniversityId.isNotBlank(),
                    searchPlaceholder = labels.searchPlaceholder,
                    noMatchesText = labels.noMatches,
                    testTag = "open_reg_college_picker",
                    onSelect = {
                        selectedCollegeId = it.id
                        customCollegeName = ""
                    }
                )

                // Self-service "I cannot find my College/University" toggle
                TextButton(
                    onClick = { showMissingInstitution = !showMissingInstitution },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_missing_institution_button")
                ) {
                    Icon(
                        imageVector = if (showMissingInstitution) Icons.Default.ExpandLess else Icons.Default.AddLocationAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(labels.cantFindInstitution, fontWeight = FontWeight.SemiBold)
                }

                if (showMissingInstitution) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = labels.submitSuggestionTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                            Text(
                                text = labels.pendingVerificationNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F)
                            )
                            OutlinedTextField(
                                value = customUniversityName,
                                onValueChange = { customUniversityName = it },
                                label = { Text(labels.customUnivHint) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("custom_university_input")
                            )
                            OutlinedTextField(
                                value = customCollegeName,
                                onValueChange = { customCollegeName = it },
                                label = { Text(labels.customCollegeHint) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("custom_college_input")
                            )
                            OutlinedTextField(
                                value = customCity,
                                onValueChange = { customCity = it },
                                label = { Text(labels.cityHint) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                SearchablePickerField(
                    label = labels.course,
                    placeholder = "Select your course",
                    selectedText = availableCourses.find { it.id == selectedCourseId }?.let { "${it.code} — ${it.name}" }.orEmpty(),
                    options = availableCourses.map {
                        SearchableOption(it.id, "${it.code} — ${it.name}", subtitle = it.description, badge = it.level)
                    },
                    selectedId = selectedCourseId,
                    searchPlaceholder = labels.searchPlaceholder,
                    noMatchesText = labels.noMatches,
                    testTag = "open_reg_course_picker",
                    onSelect = { selectedCourseId = it.id }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SearchablePickerField(
                        label = labels.academicSession,
                        placeholder = "Session",
                        selectedText = sessions.find { it.id == selectedSessionId }?.label.orEmpty(),
                        options = sessions.map { SearchableOption(it.id, it.label) },
                        selectedId = selectedSessionId,
                        testTag = "open_reg_session_picker",
                        onSelect = { selectedSessionId = it.id },
                        modifier = Modifier.weight(1f)
                    )
                    SearchablePickerField(
                        label = labels.semester,
                        placeholder = "Semester",
                        selectedText = semestersForUniv.find { it.id == selectedSemesterId }?.title.orEmpty(),
                        options = semestersForUniv.map { SearchableOption(it.id, it.title) },
                        selectedId = selectedSemesterId,
                        enabled = semestersForUniv.isNotEmpty(),
                        testTag = "open_reg_semester_picker",
                        onSelect = {
                            selectedSemesterId = it.id
                            selectedSubjectIds = emptySet()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (subjectsForSem.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = labels.subjects,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            subjectsForSem.forEach { sub ->
                                val selected = sub.id in selectedSubjectIds
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedSubjectIds = if (selected) selectedSubjectIds - sub.id else selectedSubjectIds + sub.id
                                    },
                                    label = { Text(sub.code, maxLines = 1) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = labels.preferredLanguage,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1E293B)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = currentLanguage == lang
                            FilterChip(
                                selected = selected,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.nativeLabel, maxLines = 1) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val stateName = states.find { it.id == selectedStateId }?.name.orEmpty()
                        val selectedSubjectNames = subjectsForSem
                            .filter { it.id in selectedSubjectIds }
                            .joinToString(", ") { it.code }
                        if (fullName.trim().length < 2) {
                            onError("Please enter your full name.")
                            return@Button
                        }
                        if (email.trim().isBlank() && phone.trim().isBlank()) {
                            onError("Please enter your email address or mobile number.")
                            return@Button
                        }
                        if (password.length < 6) {
                            onError("Password must be at least 6 characters.")
                            return@Button
                        }
                        if (selectedStateId.isBlank()) {
                            onError("Please select your State.")
                            return@Button
                        }
                        if (selectedUniversityId.isBlank() && customUniversityName.trim().length < 3) {
                            onError("Please select your University or enter a missing University.")
                            return@Button
                        }
                        if (selectedCourseId.isBlank()) {
                            onError("Please select your Course.")
                            return@Button
                        }
                        onSubmitRegistration(
                            fullName.trim(),
                            email.trim().takeIf { it.isNotBlank() },
                            phone.trim().takeIf { it.isNotBlank() },
                            password,
                            selectedStateId,
                            selectedUniversityId,
                            selectedCollegeId,
                            selectedCourseId,
                            selectedSessionId,
                            selectedSemesterId,
                            selectedSubjectIds.toList(),
                            selectedSubjectNames,
                            currentLanguage,
                            customUniversityName.trim(),
                            customCollegeName.trim(),
                            customCity.trim(),
                            stateName,
                            selectedUniv?.name.orEmpty()
                        )
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0A2E8A),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("open_register_submit_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(labels.createAccountButton, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentAcademicDetailsEditorDialog(
    user: UserEntity,
    catalog: AcademicCatalogState,
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
        stateId: String,
        universityId: String,
        collegeId: String,
        courseId: String,
        academicSessionId: String,
        semesterId: String,
        selectedSubjectIds: List<String>,
        subjectSummaryName: String,
        preferredLanguage: AppLanguage
    ) -> Unit
) {
    val labels = remember(currentLanguage) { allCollegeLabelsFor(currentLanguage) }
    val states = remember(catalog.states) {
        if (catalog.states.isNotEmpty()) catalog.states else IndiaInstitutionSeedData.defaultStates()
    }
    val sessions = remember(catalog.academicSessions) {
        if (catalog.academicSessions.isNotEmpty()) catalog.academicSessions else IndiaInstitutionSeedData.defaultAcademicSessions()
    }
    var stateId by remember(user) { mutableStateOf(user.stateId.ifBlank { states.firstOrNull()?.id.orEmpty() }) }
    var universityId by remember(user) { mutableStateOf(user.universityId) }
    var collegeId by remember(user) { mutableStateOf(user.collegeId) }
    var courseId by remember(user) { mutableStateOf(user.courseId) }
    var sessionId by remember(user) { mutableStateOf(user.academicSessionId.ifBlank { sessions.firstOrNull()?.id.orEmpty() }) }
    var semesterId by remember(user) { mutableStateOf(user.semesterId) }
    var subjectIds by remember(user) { mutableStateOf(AcademicScopeHelper.parseJsonStringList(user.selectedSubjectIdsJson).toSet()) }
    var lang by remember(user) { mutableStateOf(AppLanguage.fromCode(user.preferredLanguage)) }

    val univs = remember(catalog.universities, stateId) {
        AcademicScopeHelper.universitiesForState(catalog.universities, stateId)
    }
    val cols = remember(catalog.colleges, universityId, stateId) {
        AcademicScopeHelper.collegesForUniversity(catalog.colleges, universityId, stateId)
    }
    val sems = remember(catalog.semesters, universityId) {
        AcademicScopeHelper.semestersForUniversity(catalog.semesters, universityId)
    }
    val subs = remember(catalog.subjects, semesterId) {
        AcademicScopeHelper.subjectsForSemester(catalog.subjects, semesterId)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = labels.updateAcademicDetails,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    SearchablePickerField(
                        label = labels.state,
                        placeholder = "Select state",
                        selectedText = states.find { it.id == stateId }?.name.orEmpty(),
                        options = states.map { SearchableOption(it.id, it.name, badge = it.code) },
                        selectedId = stateId,
                        onSelect = {
                            stateId = it.id
                            universityId = ""
                            collegeId = ""
                            semesterId = ""
                            subjectIds = emptySet()
                        }
                    )
                }
                item {
                    SearchablePickerField(
                        label = labels.university,
                        placeholder = "Select university",
                        selectedText = univs.find { it.id == universityId }?.name.orEmpty(),
                        options = univs.map { SearchableOption(it.id, it.name, subtitle = it.city, badge = it.shortCode) },
                        selectedId = universityId,
                        onSelect = {
                            universityId = it.id
                            collegeId = ""
                            semesterId = AcademicScopeHelper.semestersForUniversity(catalog.semesters, it.id).firstOrNull()?.id.orEmpty()
                            subjectIds = emptySet()
                        }
                    )
                }
                item {
                    SearchablePickerField(
                        label = labels.college,
                        placeholder = "Select college",
                        selectedText = cols.find { it.id == collegeId }?.name.orEmpty(),
                        options = cols.map { SearchableOption(it.id, it.name, subtitle = it.city, badge = it.shortCode) },
                        selectedId = collegeId,
                        onSelect = { collegeId = it.id }
                    )
                }
                item {
                    SearchablePickerField(
                        label = labels.course,
                        placeholder = "Select course",
                        selectedText = catalog.courses.find { it.id == courseId }?.let { "${it.code} — ${it.name}" }.orEmpty(),
                        options = catalog.courses.map { SearchableOption(it.id, "${it.code} — ${it.name}", badge = it.level) },
                        selectedId = courseId,
                        onSelect = { courseId = it.id }
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SearchablePickerField(
                            label = labels.academicSession,
                            placeholder = "Session",
                            selectedText = sessions.find { it.id == sessionId }?.label.orEmpty(),
                            options = sessions.map { SearchableOption(it.id, it.label) },
                            selectedId = sessionId,
                            onSelect = { sessionId = it.id },
                            modifier = Modifier.weight(1f)
                        )
                        SearchablePickerField(
                            label = labels.semester,
                            placeholder = "Semester",
                            selectedText = sems.find { it.id == semesterId }?.title.orEmpty(),
                            options = sems.map { SearchableOption(it.id, it.title) },
                            selectedId = semesterId,
                            onSelect = {
                                semesterId = it.id
                                subjectIds = emptySet()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (subs.isNotEmpty()) {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            subs.forEach { sub ->
                                FilterChip(
                                    selected = sub.id in subjectIds,
                                    onClick = {
                                        subjectIds = if (sub.id in subjectIds) subjectIds - sub.id else subjectIds + sub.id
                                    },
                                    label = { Text(sub.code) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppLanguage.entries.forEach { opt ->
                            FilterChip(
                                selected = lang == opt,
                                onClick = { lang = opt },
                                label = { Text(opt.nativeLabel, maxLines = 1) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(labels.cancel)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val summary = subs.filter { it.id in subjectIds }.joinToString(", ") { it.code }
                                onSave(stateId, universityId, collegeId, courseId, sessionId, semesterId, subjectIds.toList(), summary, lang)
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(labels.saveChanges)
                        }
                    }
                }
            }
        }
    }
}
