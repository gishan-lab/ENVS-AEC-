package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AcademicScopeHelper
import com.example.ui.AcademicCatalogState
import com.example.ui.AdminDashboardState
import com.example.ui.ScholarViewModel
import com.example.ui.components.SearchableOption
import com.example.ui.components.SearchablePickerField

@Composable
fun AdminInstitutionsTab(
    catalog: AcademicCatalogState,
    adminState: AdminDashboardState,
    viewModel: ScholarViewModel
) {
    val pendingSuggestions = adminState.institutionSuggestions.filter { it.status == "PENDING_VERIFICATION" }
    val reviewedSuggestions = adminState.institutionSuggestions.filter { it.status != "PENDING_VERIFICATION" }

    var stateCode by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }

    var sessionLabel by remember { mutableStateOf("") }

    var newCourseCode by remember { mutableStateOf("") }
    var newCourseName by remember { mutableStateOf("") }
    var newCourseLevel by remember { mutableStateOf("UG") }

    var univStateId by remember(catalog.states) { mutableStateOf(catalog.states.firstOrNull()?.id.orEmpty()) }
    var univName by remember { mutableStateOf("") }
    var univCode by remember { mutableStateOf("") }
    var univCity by remember { mutableStateOf("") }

    var colStateId by remember(catalog.states) { mutableStateOf(catalog.states.firstOrNull()?.id.orEmpty()) }
    var colUnivId by remember { mutableStateOf("") }
    var colName by remember { mutableStateOf("") }
    var colCode by remember { mutableStateOf("") }
    var colCity by remember { mutableStateOf("") }

    val univsForCol = remember(catalog.universities, colStateId) {
        AcademicScopeHelper.universitiesForState(catalog.universities, colStateId)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_institutions_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Institution Verification Queue
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (pendingSuggestions.isNotEmpty()) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFFD97706))
                        Text(
                            text = "Institution Verification Queue (${pendingSuggestions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (pendingSuggestions.isEmpty()) {
                        Text(
                            text = "No pending college or university suggestions right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(pendingSuggestions, key = { it.id }) { sug ->
            var editedName by remember(sug.id) { mutableStateOf(sug.institutionName) }
            var adminNote by remember(sug.id) { mutableStateOf("") }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                border = BorderStroke(1.dp, Color(0xFFFCD34D))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${sug.type} • PENDING_VERIFICATION",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = sug.stateName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF78350F)
                        )
                    }
                    Text(
                        text = "Submitted by ${sug.suggestedByName}" +
                            if (sug.parentUniversityName.isNotBlank()) " • Under ${sug.parentUniversityName}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF78350F)
                    )
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Verified Name (editable)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Admin Verification Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.reviewInstitutionSuggestion(sug.id, true, editedName, adminNote)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7C5B)),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Approve & Add")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.reviewInstitutionSuggestion(sug.id, false, editedName, adminNote)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Reject", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // 2. Add UG / PG Course
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Courses (${catalog.courses.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCourseCode,
                            onValueChange = { newCourseCode = it },
                            label = { Text("Code (e.g. BBA)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(selected = newCourseLevel == "UG", onClick = { newCourseLevel = "UG" }, label = { Text("UG") }, modifier = Modifier.heightIn(min = 48.dp))
                            FilterChip(selected = newCourseLevel == "PG", onClick = { newCourseLevel = "PG" }, label = { Text("PG") }, modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                    OutlinedTextField(
                        value = newCourseName,
                        onValueChange = { newCourseName = it },
                        label = { Text("Full Course Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.addCourseWithLevel(newCourseCode, newCourseName, "", newCourseLevel)
                            newCourseCode = ""
                            newCourseName = ""
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Add Course")
                    }
                }
            }
        }

        // 3. Add University (State-scoped)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Universities (${catalog.universities.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SearchablePickerField(
                        label = "State",
                        placeholder = "Select state",
                        selectedText = catalog.states.find { it.id == univStateId }?.name.orEmpty(),
                        options = catalog.states.map { SearchableOption(it.id, it.name, badge = it.code) },
                        selectedId = univStateId,
                        onSelect = { univStateId = it.id }
                    )
                    OutlinedTextField(value = univName, onValueChange = { univName = it }, label = { Text("University Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = univCode, onValueChange = { univCode = it }, label = { Text("Short Code") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = univCity, onValueChange = { univCity = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            viewModel.addUniversityWithState(
                                stateId = univStateId,
                                courseId = catalog.courses.firstOrNull()?.id ?: "course_ba",
                                name = univName,
                                shortCode = univCode,
                                city = univCity,
                                supportedCourseIdsCsv = catalog.courses.joinToString(",") { it.id }
                            )
                            univName = ""
                            univCode = ""
                            univCity = ""
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Add University")
                    }
                }
            }
        }

        // 4. Add College (State + University scoped)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Colleges (${catalog.colleges.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SearchablePickerField(
                        label = "State",
                        placeholder = "Select state",
                        selectedText = catalog.states.find { it.id == colStateId }?.name.orEmpty(),
                        options = catalog.states.map { SearchableOption(it.id, it.name, badge = it.code) },
                        selectedId = colStateId,
                        onSelect = {
                            colStateId = it.id
                            colUnivId = ""
                        }
                    )
                    SearchablePickerField(
                        label = "Affiliated University",
                        placeholder = "Select university",
                        selectedText = univsForCol.find { it.id == colUnivId }?.name.orEmpty(),
                        options = univsForCol.map { SearchableOption(it.id, it.name, badge = it.shortCode) },
                        selectedId = colUnivId,
                        onSelect = { colUnivId = it.id }
                    )
                    OutlinedTextField(value = colName, onValueChange = { colName = it }, label = { Text("College Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = colCode, onValueChange = { colCode = it }, label = { Text("Short Code") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = colCity, onValueChange = { colCity = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            viewModel.addCollege(
                                stateId = colStateId,
                                universityId = colUnivId,
                                name = colName,
                                shortCode = colCode,
                                city = colCity,
                                supportedCourseIdsCsv = catalog.courses.joinToString(",") { it.id }
                            )
                            colName = ""
                            colCode = ""
                            colCity = ""
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Add College")
                    }
                }
            }
        }

        // 5. States & Academic Sessions
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("States (${catalog.states.size}) & Sessions (${catalog.academicSessions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = stateCode, onValueChange = { stateCode = it }, label = { Text("Code") }, singleLine = true, modifier = Modifier.weight(0.35f))
                        OutlinedTextField(value = stateName, onValueChange = { stateName = it }, label = { Text("State Name") }, singleLine = true, modifier = Modifier.weight(0.65f))
                    }
                    Button(
                        onClick = {
                            viewModel.addState(stateCode, stateName)
                            stateCode = ""
                            stateName = ""
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Add State")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = sessionLabel,
                            onValueChange = { sessionLabel = it },
                            label = { Text("New Session (e.g. 2028-29)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                viewModel.addAcademicSession(sessionLabel)
                                sessionLabel = ""
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Add")
                        }
                    }
                }
            }
        }

        if (reviewedSuggestions.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Verification Decisions (${reviewedSuggestions.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(reviewedSuggestions.take(10), key = { "rev_${it.id}" }) { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.correctedName.ifBlank { item.institutionName }, fontWeight = FontWeight.SemiBold)
                            Text("${item.type} • ${item.stateName}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = item.status,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (item.status == "APPROVED") Color(0xFF0E7C5B) else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
