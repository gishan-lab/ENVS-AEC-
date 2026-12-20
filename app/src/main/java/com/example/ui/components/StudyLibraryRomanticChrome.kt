package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SubjectEntity
import com.example.util.BrandConstants

@Composable
fun RomanticStudyLibraryHeader(
    allowUploads: Boolean,
    uploadContentDescription: String,
    onBack: () -> Unit,
    onOpenPyq: () -> Unit,
    onOpenUpload: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    showFilterStrip: Boolean,
    onToggleFilterStrip: () -> Unit
) {
    val borderPulse = rememberInfiniteTransition(label = "study_hdr_border")
    val glowAlpha by borderPulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hdr_glow"
    )
    val searchInteraction = remember { MutableInteractionSource() }
    val searchFocused by searchInteraction.collectIsFocusedAsState()
    val searchBorderColor by animateColorAsState(
        targetValue = if (searchFocused) NeonPinkSoft else NeonBlue.copy(alpha = 0.65f),
        animationSpec = tween(220),
        label = "search_border_color"
    )
    val searchElevation by animateDpAsState(
        targetValue = if (searchFocused) 10.dp else 4.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "search_elev"
    )

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    NeonBlue.copy(alpha = glowAlpha),
                    NeonPinkSoft.copy(alpha = glowAlpha),
                    NeonGold.copy(alpha = glowAlpha * 0.9f),
                    NeonBlue.copy(alpha = glowAlpha)
                )
            )
        ),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF04143D),
                            Color(0xFF102A7A),
                            Color(0xFF1B3BB8)
                        )
                    )
                )
                .diagonalLightSweep(durationMillis = 5600, peakAlpha = 0.14f, tint = NeonPinkSoft)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Subtle floating heart particles in header
            AnimatedFloatingHeartBadge(
                phaseOffset = 0.2f,
                tint = NeonPinkSoft,
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-66).dp, y = 4.dp)
            )
            AnimatedFloatingHeartBadge(
                phaseOffset = 1.9f,
                tint = NeonPink,
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = (-60).dp, y = 2.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Brand crest row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 2.dp,
                                    brush = Brush.linearGradient(listOf(NeonGold, Color.White, NeonGold)),
                                    shape = CircleShape
                                )
                                .background(Color(0xFF04175E))
                                .padding(1.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_envs_aec_logo_mark),
                                contentDescription = BrandConstants.LOGO_CONTENT_DESC,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ENVS / ",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "AEC®",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = NeonGold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Text(
                                text = "Study Smart... Achieve More...",
                                fontSize = 11.5.sp,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFE7F0FF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    RomanticAuthNeonHeartLoop(
                        modifier = Modifier
                            .width(68.dp)
                            .height(42.dp)
                    )
                }

                // Sub-header row: Back | Stacked Books + Study Library | Scroll PYQ (+ optional upload)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color(0xFF1547B8).copy(alpha = 0.72f),
                        shape = CircleShape,
                        border = BorderStroke(1.4.dp, NeonBlue.copy(alpha = 0.9f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("study_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Animated3DBookStackIcon(modifier = Modifier.size(30.dp))
                                Text(
                                    text = "Study Library",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (allowUploads) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = CircleShape,
                                border = BorderStroke(1.2.dp, NeonPinkSoft.copy(alpha = 0.75f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                IconButton(
                                    onClick = onOpenUpload,
                                    modifier = Modifier.testTag("student_upload_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = uploadContentDescription,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            color = Color(0xFF1547B8).copy(alpha = 0.75f),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, NeonGold.copy(alpha = 0.92f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = onOpenPyq,
                                modifier = Modifier.testTag("study_header_pyq_button")
                            ) {
                                AnimatedScrollDocIcon(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }

                // Glowing Search pill + Filter toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(if (searchFocused) 2.2.dp else 1.5.dp, searchBorderColor),
                        shadowElevation = searchElevation,
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            interactionSource = searchInteraction,
                            placeholder = {
                                Text(
                                    text = "Search subject (Geography, AEC1, Philosophy...)",
                                    fontSize = 12.5.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = Color(0xFF334155),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                AnimatedSearchPulseIcon(modifier = Modifier.size(22.dp))
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search",
                                            tint = Color(0xFF1E3A8A)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(28.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = Color(0xFF0A2563),
                                unfocusedTextColor = Color(0xFF0A2563)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("study_search_input")
                        )
                    }

                    Surface(
                        color = if (showFilterStrip) EnvsBrandPalette.GoldBright else Color(0xFF123699),
                        shape = CircleShape,
                        border = BorderStroke(1.4.dp, EnvsBrandPalette.GoldBright),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onToggleFilterStrip,
                            modifier = Modifier.testTag("study_filter_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Toggle Study Filters",
                                tint = if (showFilterStrip) EnvsBrandPalette.NavyDeep else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RomanticSemesterDropdownPill(
    primaryLabel: String,
    secondaryLabel: String,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arrowRot by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sem_arrow_rot"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(listOf(NeonBlue.copy(alpha = 0.72f), NeonPinkSoft.copy(alpha = 0.65f), NeonBlue.copy(alpha = 0.72f)))
        ),
        shadowElevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .testTag("study_course_semester_selector")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedGraduationCapIcon(isActive = true, modifier = Modifier.size(30.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryLabel,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0A2563),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondaryLabel.isNotBlank()) {
                    Text(
                        text = secondaryLabel,
                        fontSize = 11.sp,
                        color = Color(0xFF475569),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Change Course and Semester",
                tint = Color(0xFF0A2563),
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = arrowRot }
            )
        }
    }
}

@Composable
fun RomanticSubjectTabPill(
    label: String,
    selected: Boolean,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tab_pill_scale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.2.dp,
            brush = if (selected) {
                Brush.horizontalGradient(listOf(NeonBlue, Color.White, NeonPinkSoft))
            } else {
                Brush.horizontalGradient(listOf(NeonPinkSoft.copy(alpha = 0.55f), NeonBlue.copy(alpha = 0.45f)))
            }
        ),
        shadowElevation = if (selected) 7.dp else 3.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .background(
                    if (selected) {
                        Brush.horizontalGradient(listOf(Color(0xFF0B35A0), Color(0xFF1D4ED8), Color(0xFF0A2B80)))
                    } else {
                        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.94f), Color(0xFFFDF2F8)))
                    }
                )
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            Box(modifier = Modifier.size(19.dp), contentAlignment = Alignment.Center) {
                iconContent()
            }
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) Color.White else Color(0xFF0A2563),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun Romantic3DSubjectCard(
    index: Int,
    subject: SubjectEntity,
    chapterCount: Int,
    qaCount: Int,
    pdfCount: Int,
    cardWidth: Dp,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pulse = rememberInfiniteTransition(label = "rom_subj_${subject.id}")
    val goldGlow by pulse.animateFloat(
        initialValue = if (isSelected) 0.78f else 0.55f,
        targetValue = if (isSelected) 1f else 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200 + (index % 3) * 280, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rom_gold_${subject.id}"
    )

    val key = "${subject.code.lowercase()} ${subject.name.lowercase()}"
    val isEnvsOrAec = key.contains("envs") || key.contains("env") || key.contains("geog")
    val isPhilosophy = key.contains("phil")
    val gradientColors = when {
        isEnvsOrAec -> listOf(Color(0xFF0EC47E), Color(0xFF059669), Color(0xFF0B5C7B))
        isPhilosophy -> listOf(Color(0xFFD926A9), Color(0xFF6D28D9), Color(0xFF172554))
        key.contains("beng") || key.contains("bangla") || key.contains("বাংলা") -> listOf(Color(0xFF16A34A), Color(0xFF0D9488), Color(0xFF064E3B))
        key.contains("econ") -> listOf(Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFF7C2D12))
        key.contains("eng") || key.contains("aec") -> listOf(Color(0xFF8B5CF6), Color(0xFF4F46E5), Color(0xFF1E1B4B))
        key.contains("sans") -> listOf(Color(0xFFEC4899), Color(0xFF9333EA), Color(0xFF4C1D95))
        else -> {
            val palettes = listOf(
                listOf(Color(0xFF2563EB), Color(0xFF4F46E5), Color(0xFF0F172A)),
                listOf(Color(0xFF06B6D4), Color(0xFF0284C7), Color(0xFF0C4A6E)),
                listOf(Color(0xFFE11D48), Color(0xFF9333EA), Color(0xFF3B0764))
            )
            palettes[index % palettes.size]
        }
    }

    val badgeLabel = when {
        subject.code.isNotBlank() -> subject.code
        isPhilosophy -> "CC1 • SEC-1"
        else -> "Paper"
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isSelected) 2.6.dp else 1.8.dp,
            brush = Brush.linearGradient(
                listOf(
                    NeonGold.copy(alpha = goldGlow),
                    Color(0xFFFFF59D).copy(alpha = goldGlow),
                    NeonPinkSoft.copy(alpha = goldGlow * 0.8f)
                )
            )
        ),
        shadowElevation = if (isSelected) 12.dp else 6.dp,
        color = Color.Transparent,
        modifier = Modifier
            .width(cardWidth)
            .height(216.dp)
            .staggeredEntrance(index = index, stepDelayMillis = 40)
            .premiumTouchTilt(interactionSource = interactionSource, maxTiltDegrees = 7f, pressedScale = 0.96f)
            .testTag("subject_card_${subject.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .diagonalLightSweep(
                    durationMillis = 4400 + (index % 3) * 400,
                    peakAlpha = if (isSelected) 0.22f else 0.14f,
                    tint = Color.White
                )
                .padding(11.dp)
        ) {
            // Floating pink mini heart
            AnimatedFloatingHeartBadge(
                phaseOffset = index * 0.9f,
                tint = NeonPink,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 2.dp, y = (-4).dp)
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    AnimatedSubject3DGraphic(
                        code = subject.code,
                        name = subject.name,
                        modifier = Modifier.size(68.dp)
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.48f))
                    ) {
                        Text(
                            text = badgeLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = subject.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        lineHeight = 16.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (pdfCount > 0 && qaCount == 0) {
                            "$chapterCount Ch • $pdfCount PDF"
                        } else {
                            "$chapterCount Ch • $qaCount Q&A"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF1F5F9),
                        maxLines = 1
                    )
                }

                // Golden "Open Subject →" pill button
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300), Color(0xFFFFEA00))))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Open Subject →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF061947),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RomanticSubjectDetailsPanel(
    subject: SubjectEntity,
    mcqCount: Int,
    onOpenChapterNotes: () -> Unit,
    onOpenImportantQa: () -> Unit,
    onOpenMcqPractice: () -> Unit,
    onOpenPrevYearPapers: () -> Unit,
    onOpenRevisionNotes: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(listOf(NeonPinkSoft.copy(alpha = 0.72f), NeonBlue.copy(alpha = 0.65f), NeonGold.copy(alpha = 0.72f)))
        ),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.96f), Color(0xFFFCE7F3).copy(alpha = 0.45f))
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedCradledEarthEmblem(
                    code = subject.code,
                    name = subject.name,
                    modifier = Modifier.size(72.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Surface(
                        color = Color(0xFFDBEAFE),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = subject.code.ifBlank { "SUBJECT" },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E3A8A),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = subject.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0A2563),
                        maxLines = 2
                    )
                    if (subject.description.isNotBlank()) {
                        Text(
                            text = subject.description,
                            fontSize = 11.5.sp,
                            color = Color(0xFF334155),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Romantic Quote flourish
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Study Today... Build a Better Tomorrow...",
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBE185D),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(4.dp))
                AnimatedFloatingHeartBadge(
                    phaseOffset = 0.5f,
                    tint = RoseCrimson,
                    modifier = Modifier.size(16.dp)
                )
            }

            // 2x2 Action Pills Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RomanticActionPillButton(
                    label = "Chapter Notes",
                    borderColor = NeonBlue.copy(alpha = 0.72f),
                    bgGradient = listOf(Color.White, Color(0xFFEFF6FF)),
                    iconContent = { AnimatedPageTurnBookIcon(modifier = Modifier.size(22.dp)) },
                    onClick = onOpenChapterNotes,
                    testTag = "study_qa_notes",
                    modifier = Modifier.weight(1f)
                )
                RomanticActionPillButton(
                    label = "Important Q&A",
                    borderColor = NeonGold.copy(alpha = 0.90f),
                    bgGradient = listOf(Color.White, Color(0xFFFFFBEB)),
                    iconContent = { AnimatedGoldenStarSparkleIcon(modifier = Modifier.size(22.dp)) },
                    onClick = onOpenImportantQa,
                    testTag = "study_qa_important",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RomanticActionPillButton(
                    label = if (mcqCount > 0) "MCQ Practice ($mcqCount)" else "MCQ Practice",
                    borderColor = NeonGreen.copy(alpha = 0.78f),
                    bgGradient = listOf(Color.White, Color(0xFFECFDF5)),
                    iconContent = { AnimatedMcqCheckPencilIcon(modifier = Modifier.size(22.dp)) },
                    onClick = onOpenMcqPractice,
                    testTag = "study_qa_mcq",
                    modifier = Modifier.weight(1f)
                )
                RomanticActionPillButton(
                    label = "Prev Year Papers",
                    borderColor = Color(0xFFF59E0B).copy(alpha = 0.78f),
                    bgGradient = listOf(Color.White, Color(0xFFFFF7ED)),
                    iconContent = { AnimatedScrollDocIcon(modifier = Modifier.size(22.dp)) },
                    onClick = onOpenPrevYearPapers,
                    testTag = "study_qa_pyq",
                    modifier = Modifier.weight(1f)
                )
            }

            // Secondary Revision Notes pill so existing testTag & action remain intact
            Surface(
                onClick = onOpenRevisionNotes,
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF7ED),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("study_qa_revision")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Quick Revision Notes",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }
    }
}

@Composable
private fun RomanticActionPillButton(
    label: String,
    borderColor: Color,
    bgGradient: List<Color>,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.4.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .premiumTouchTilt(interactionSource = interactionSource, maxTiltDegrees = 4f, pressedScale = 0.96f)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(bgGradient))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)
        ) {
            iconContent()
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0A2563),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
