package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

object EnvsBrandPalette {
    val NavyDeep = Color(0xFF061947)
    val NavyMid = Color(0xFF0E348A)
    val NavyBright = Color(0xFF1749B8)
    val GoldBright = Color(0xFFF7C331)
    val GoldRich = Color(0xFFD99800)
    val LightCanvas = Color(0xFFF3F7FF)

    @Composable
    fun pageCanvas(): Color =
        if (MaterialTheme.colorScheme.background.luminance() < 0.3f) {
            MaterialTheme.colorScheme.background
        } else {
            LightCanvas
        }

    @Composable
    fun headlineOnSurface(): Color =
        if (MaterialTheme.colorScheme.surface.luminance() < 0.3f) {
            MaterialTheme.colorScheme.onSurface
        } else {
            NavyDeep
        }
}

data class SubjectVisualStyle(
    val gradient: List<Color>,
    val icon: ImageVector,
    val badgeBg: Color
)

fun subjectVisualStyleFor(code: String, name: String, index: Int): SubjectVisualStyle {
    val key = "${code.lowercase()} ${name.lowercase()}"
    return when {
        key.contains("phil") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFF285DF2), Color(0xFF0C2B7A)),
            icon = Icons.Default.AccountBalance,
            badgeBg = Color(0x33FFFFFF)
        )
        key.contains("beng") || key.contains("bangla") || key.contains("বাংলা") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFF18BA5E), Color(0xFF077438)),
            icon = Icons.AutoMirrored.Filled.MenuBook,
            badgeBg = Color(0x33FFFFFF)
        )
        key.contains("econ") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFFFFA01A), Color(0xFFD84E00)),
            icon = Icons.Default.TrendingUp,
            badgeBg = Color(0x33FFFFFF)
        )
        key.contains("geog") || key.contains("envs") || key.contains("env") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFF0BB6C6), Color(0xFF076B8E)),
            icon = Icons.Default.Public,
            badgeBg = Color(0x33FFFFFF)
        )
        key.contains("eng") || key.contains("aec") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFF9344F5), Color(0xFF4F16A8)),
            icon = Icons.Default.Translate,
            badgeBg = Color(0x33FFFFFF)
        )
        key.contains("hist") || key.contains("ইতিহাস") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFFC23B22), Color(0xFF7D1B0C)),
            icon = Icons.Default.HistoryEdu,
            badgeBg = Color(0x33FFFFFF)
        )
        key.contains("edu") || key.contains("cc-1") || key.contains("শিক্ষা") -> SubjectVisualStyle(
            gradient = listOf(Color(0xFF1565C0), Color(0xFF08306B)),
            icon = Icons.Default.School,
            badgeBg = Color(0x33FFFFFF)
        )
        else -> {
            val presets = listOf(
                listOf(Color(0xFF285DF2), Color(0xFF0C2B7A)),
                listOf(Color(0xFF18BA5E), Color(0xFF077438)),
                listOf(Color(0xFFFFA01A), Color(0xFFD84E00)),
                listOf(Color(0xFF9344F5), Color(0xFF4F16A8)),
                listOf(Color(0xFF0BB6C6), Color(0xFF076B8E))
            )
            SubjectVisualStyle(
                gradient = presets[index % presets.size],
                icon = Icons.Default.AutoStories,
                badgeBg = Color(0x33FFFFFF)
            )
        }
    }
}

@Composable
fun RoyalNavyCurvedTopBar(
    title: String,
    titleIcon: ImageVector,
    onBack: (() -> Unit)? = null,
    backTestTag: String = "screen_back_button",
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        border = BorderStroke(1.dp, EnvsBrandPalette.GoldBright.copy(alpha = 0.35f)),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EnvsBrandPalette.NavyDeep,
                            EnvsBrandPalette.NavyMid,
                            Color(0xFF1543A8)
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (onBack != null) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag(backTestTag)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(44.dp))
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CollegeCrestLogo(
                        logoPath = null,
                        size = 28.dp,
                        showGoldRing = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = titleIcon,
                        contentDescription = null,
                        tint = EnvsBrandPalette.GoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = trailingContent
                )
            }
        }
    }
}

@Composable
fun ResponsiveContentFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth(),
            content = content
        )
    }
}
