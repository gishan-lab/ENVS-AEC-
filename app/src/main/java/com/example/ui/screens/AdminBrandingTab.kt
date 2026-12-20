package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.BrandingSettingsEntity
import com.example.ui.ScholarViewModel
import com.example.ui.components.CollegeBannerImage
import com.example.ui.components.CollegeCrestLogo
import com.example.util.BrandConstants

@Composable
fun AdminBrandingTab(
    branding: BrandingSettingsEntity,
    viewModel: ScholarViewModel
) {
    val context = LocalContext.current
    val previewLogo by viewModel.previewLogoImage.collectAsStateWithLifecycle()
    val previewBanner by viewModel.previewBannerImage.collectAsStateWithLifecycle()

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.adminPickLogoPreview(context, uri)
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.adminPickBannerPreview(context, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Crest Logo & Upload/Preview/Restore Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Global ENVS / AEC® Logo Management", style = MaterialTheme.typography.titleLarge)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CollegeCrestLogo(
                                logoPath = branding.activeLogoPath,
                                size = 96.dp,
                                showGoldRing = true,
                                useFullBadge = true,
                                modifier = Modifier.testTag("admin_active_logo")
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (branding.activeLogoPath == null) "Official ENVS / AEC® Logo" else "Custom Global Logo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    logoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("admin_upload_logo_button")
                            ) {
                                Icon(Icons.Default.Upload, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Upload New Logo")
                            }

                            if (!branding.previousLogoPath.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { viewModel.adminRestorePreviousLogo() },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_restore_prev_logo_button")
                                ) {
                                    Icon(Icons.Default.Restore, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Restore Previous Logo")
                                }
                            }

                            if (branding.activeLogoPath != null) {
                                OutlinedButton(
                                    onClick = { viewModel.adminResetDefaultCrest() },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_reset_crest_button")
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Reset Default Crest")
                                }
                            }
                        }
                    }

                    // Staged Logo Preview Before Publishing
                    previewLogo?.let { staged ->
                        HorizontalDivider()
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Preview Before Publishing (${staged.width}x${staged.height})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                CollegeCrestLogo(
                                    logoPath = staged.localPath,
                                    size = 104.dp,
                                    showGoldRing = true,
                                    useFullBadge = true,
                                    modifier = Modifier.testTag("admin_logo_preview")
                                )
                                Text(staged.displayName, style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.adminClearLogoPreview() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Discard")
                                    }
                                    Button(
                                        onClick = { viewModel.adminPublishPreviewedLogo() },
                                        modifier = Modifier.weight(1f).testTag("admin_publish_logo_button")
                                    ) {
                                        Text("Publish Logo")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // College Banner Image Management
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Platform Banner Image", style = MaterialTheme.typography.titleLarge)
                    CollegeBannerImage(
                        bannerPath = previewBanner?.localPath ?: branding.bannerImagePath,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                bannerPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f).testTag("admin_upload_banner_button")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Choose Banner")
                        }
                        if (branding.bannerImagePath != null || previewBanner != null) {
                            OutlinedButton(
                                onClick = { viewModel.adminResetDefaultBanner() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reset Default")
                            }
                        }
                    }
                    if (previewBanner != null) {
                        Button(
                            onClick = { viewModel.adminPublishPreviewedBanner() },
                            modifier = Modifier.fillMaxWidth().testTag("admin_publish_banner_button")
                        ) {
                            Text("Publish Previewed Banner")
                        }
                    }
                }
            }
        }

        // Placement Visibility Switches
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Logo Placement Controls", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Control where the ${BrandConstants.PLATFORM_TITLE} crest appears across the app:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PlacementToggleRow("Splash Screen", branding.showOnSplash) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnSplash = it))
                    }
                    PlacementToggleRow("Login & Registration Screens", branding.showOnAuth) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnAuth = it))
                    }
                    PlacementToggleRow("Student Home Header", branding.showOnHomeHeader) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnHomeHeader = it))
                    }
                    PlacementToggleRow("Student Dashboard Top Bar", branding.showOnTopBar) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnTopBar = it))
                    }
                    PlacementToggleRow("About Section", branding.showOnAbout) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnAbout = it))
                    }
                    PlacementToggleRow("Profile & Settings", branding.showOnProfile) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnProfile = it))
                    }
                    PlacementToggleRow("Loading Screen Overlay", branding.showOnLoading) {
                        viewModel.adminUpdateBrandingPlacements(branding.copy(showOnLoading = it))
                    }
                }
            }
        }

        // Brand Integrity & Permission Notice
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${BrandConstants.COLLEGE_NAME} • ${BrandConstants.PLATFORM_TITLE}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        BrandConstants.DISCLAIMER_TEXT,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlacementToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
