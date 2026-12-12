package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BrandingSettingsEntity
import com.example.util.BrandConstants
import java.io.File

/**
 * Renders the active college crest logo at exact 1:1 natural proportions (ContentScale.Fit)
 * without cropping, stretching, or distorting colors/spelling.
 * Falls back to a clean placeholder badge if a custom uploaded file path is unavailable.
 */
@Composable
fun CollegeCrestLogo(
    logoPath: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    showGoldRing: Boolean = false
) {
    val fileExists = remember(logoPath) {
        !logoPath.isNullOrBlank() && File(logoPath).exists()
    }
    val isMissingCustomPath = !logoPath.isNullOrBlank() && !fileExists

    val containerModifier = modifier
        .size(size)
        .then(
            if (showGoldRing) {
                Modifier
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                    .background(Color.White)
            } else {
                Modifier.clip(CircleShape)
            }
        )

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        when {
            fileExists -> {
                AsyncImage(
                    model = File(logoPath!!),
                    contentDescription = "${BrandConstants.COLLEGE_NAME} ${BrandConstants.PLATFORM_TITLE} crest logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            isMissingCustomPath -> {
                // Temporary placeholder if uploaded logo path is unavailable
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Temporary crest placeholder",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(size * 0.55f)
                        )
                    }
                }
            }
            else -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bsc_crest_logo),
                    contentDescription = "${BrandConstants.COLLEGE_NAME} ${BrandConstants.PLATFORM_TITLE} crest logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun CollegeBannerImage(
    bannerPath: String?,
    modifier: Modifier = Modifier
) {
    val fileExists = remember(bannerPath) {
        !bannerPath.isNullOrBlank() && File(bannerPath).exists()
    }
    if (fileExists) {
        AsyncImage(
            model = File(bannerPath!!),
            contentDescription = "${BrandConstants.COLLEGE_NAME} banner",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_hero_campus),
            contentDescription = "${BrandConstants.COLLEGE_NAME} campus banner",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun UserAvatarBadge(
    avatarPath: String?,
    fallbackText: String,
    size: Dp,
    modifier: Modifier = Modifier,
    isCreator: Boolean = false
) {
    val exists = remember(avatarPath) { !avatarPath.isNullOrBlank() && File(avatarPath).exists() }
    Surface(
        color = if (isCreator) Color(0xFFDCEBFF) else Color(0xFF0A2463),
        shape = CircleShape,
        modifier = modifier
            .size(size)
            .border(2.5.dp, Color(0xFFF7C331), CircleShape)
            .clip(CircleShape)
    ) {
        if (exists) {
            AsyncImage(
                model = File(avatarPath!!),
                contentDescription = "Profile avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF1A439E), Color(0xFF081B4B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCreator) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Creator placeholder avatar",
                        tint = Color(0xFFF7C331),
                        modifier = Modifier.size(size * 0.52f)
                    )
                } else {
                    Text(
                        text = fallbackText.take(1).uppercase().ifBlank { "S" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun BrandSplashScreen(
    branding: BrandingSettingsEntity,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.76f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 450)
        )
        kotlinx.coroutines.delay(950)
        onFinished()
    }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 600))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF071D4E),
                        Color(0xFF10378C),
                        Color(0xFF061539)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .testTag("splash_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .scale(scale.value)
                .alpha(alpha.value)
        ) {
            if (branding.showOnSplash) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(216.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0x55F7C331),
                                    Color(0x00F7C331)
                                )
                            ),
                            shape = CircleShape
                        )
                ) {
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 192.dp,
                        showGoldRing = true,
                        modifier = Modifier.testTag("splash_logo")
                    )
                }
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
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = BrandConstants.MOTTO,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF7C331),
                textAlign = TextAlign.Center
            )
            Text(
                text = "— ${BrandConstants.PLATFORM_SUBTITLE} —",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFD6E4FF),
                textAlign = TextAlign.Center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            CircularProgressIndicator(
                color = Color(0xFFF7C331),
                trackColor = Color.White.copy(alpha = 0.2f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "Loading...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun BrandLoadingOverlay(
    branding: BrandingSettingsEntity,
    message: String = "Loading...",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
            .testTag("brand_loading_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (branding.showOnLoading) {
                    CollegeCrestLogo(
                        logoPath = branding.activeLogoPath,
                        size = 56.dp,
                        showGoldRing = true,
                        modifier = Modifier.testTag("loading_logo")
                    )
                }
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.secondary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun BrandAboutCard(
    branding: BrandingSettingsEntity,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth().testTag("about_section_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("About ${BrandConstants.PLATFORM_TITLE}", style = MaterialTheme.typography.titleMedium)
            }
            if (branding.showOnAbout) {
                CollegeCrestLogo(
                    logoPath = branding.activeLogoPath,
                    size = 112.dp,
                    showGoldRing = true,
                    modifier = Modifier.testTag("about_logo")
                )
            }
            Text(
                text = BrandConstants.COLLEGE_NAME,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = BrandConstants.PLATFORM_TITLE,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${BrandConstants.MOTTO} • ${BrandConstants.PLATFORM_SUBTITLE}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = BrandConstants.DISCLAIMER_TEXT,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun AuthFormCrestHeader(
    logoPath: String?,
    logoTestTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CollegeCrestLogo(
            logoPath = logoPath,
            size = 88.dp,
            showGoldRing = true,
            modifier = Modifier.testTag(logoTestTag)
        )
        Text(
            text = BrandConstants.COLLEGE_NAME,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${BrandConstants.PLATFORM_TITLE} • ${BrandConstants.MOTTO}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Displays the uploaded HD signatory signature verbatim with ContentScale.Fit
 * so original aspect ratio, stroke clarity, and proportions remain intact.
 */
@Composable
fun AuthorizedSignatureImage(
    customSignaturePath: String?,
    modifier: Modifier = Modifier
) {
    val customExists = remember(customSignaturePath) {
        !customSignaturePath.isNullOrBlank() && File(customSignaturePath).exists()
    }
    if (customExists) {
        AsyncImage(
            model = File(customSignaturePath!!),
            contentDescription = "Authorized Signatory Signature",
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_authorized_signature),
            contentDescription = "Authorized Signatory Signature",
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    }
}
