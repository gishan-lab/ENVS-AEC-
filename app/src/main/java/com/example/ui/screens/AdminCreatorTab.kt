package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CreatorProfileEntity
import com.example.ui.ScholarViewModel
import com.example.ui.components.UserAvatarBadge

@Composable
fun AdminCreatorTab(
    creatorProfile: CreatorProfileEntity,
    viewModel: ScholarViewModel
) {
    val context = LocalContext.current

    var name by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.name) }
    var roleTitle by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.roleTitle) }
    var quote by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.quote) }
    var aboutText by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.aboutText) }
    var missionTitle by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.missionTitle) }
    var missionSubtitle by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.missionSubtitle) }
    var instructionsText by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.instructionsText) }
    var contactEmail by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.contactEmail) }
    var contactPhone by remember(creatorProfile.id, creatorProfile.updatedAt) { mutableStateOf(creatorProfile.contactPhone) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.adminPickCreatorAvatar(context, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Creator Profile & About Screen Editor",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    UserAvatarBadge(
                        avatarPath = creatorProfile.avatarPath,
                        fallbackText = name,
                        size = 92.dp,
                        isCreator = true
                    )
                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("admin_pick_creator_avatar")
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Upload Creator Photo")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Creator Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = roleTitle,
                        onValueChange = { roleTitle = it },
                        label = { Text("Role / Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = quote,
                        onValueChange = { quote = it },
                        label = { Text("Featured Quote") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = aboutText,
                        onValueChange = { aboutText = it },
                        label = { Text("About This App") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = missionTitle,
                            onValueChange = { missionTitle = it },
                            label = { Text("Mission Title") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = missionSubtitle,
                            onValueChange = { missionSubtitle = it },
                            label = { Text("Mission Subtitle") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = instructionsText,
                        onValueChange = { instructionsText = it },
                        label = { Text("Creator's Instructions") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contactEmail,
                            onValueChange = { contactEmail = it },
                            label = { Text("Contact Email") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it },
                            label = { Text("Contact Phone") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            viewModel.adminSaveCreatorProfile(
                                creatorProfile.copy(
                                    name = name.trim().ifBlank { creatorProfile.name },
                                    roleTitle = roleTitle.trim().ifBlank { creatorProfile.roleTitle },
                                    quote = quote.trim(),
                                    aboutText = aboutText.trim(),
                                    missionTitle = missionTitle.trim().ifBlank { "Our Mission" },
                                    missionSubtitle = missionSubtitle.trim(),
                                    instructionsText = instructionsText.trim(),
                                    contactEmail = contactEmail.trim(),
                                    contactPhone = contactPhone.trim()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_creator_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Creator Profile")
                    }
                }
            }
        }
    }
}
