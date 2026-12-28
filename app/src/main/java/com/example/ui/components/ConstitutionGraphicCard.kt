package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium Indian Constitution (CVAC 1,2) graphic design card:
 * Tricolor saffron-white-green ribbon, royal navy/indigo gradient,
 * and smoothly rotating 24-spoke Ashoka Chakra emblem.
 */
@Composable
fun ConstitutionHeroCard(
    subtitle: String,
    badgeText: String = "CVAC 1,2 • Constitution",
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "constitution_chakra")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chakra_spin"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gold_glow"
    )

    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF041235), Color(0xFF0C2A78), Color(0xFF143B9E))
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFFF9933), Color(0xFFFFE082), Color(0xFF138808))
                ),
                shape = shape
            )
            .testTag("constitution_hero_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle tricolor top accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFF9933), Color(0xFFFFFFFF), Color(0xFF138808))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(56.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension * 0.42f
                        // Warm golden outer halo
                        drawCircle(
                            color = Color(0xFFF7C331).copy(alpha = glowPulse),
                            radius = radius * 1.18f,
                            center = center
                        )
                        // Ashoka Chakra ring
                        drawCircle(
                            color = Color(0xFFFFFFFF),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFF7C331),
                            radius = radius * 0.19f,
                            center = center
                        )
                        rotate(degrees = rotation, pivot = center) {
                            for (i in 0 until 24) {
                                val angle = (i * 15.0) * PI / 180.0
                                val start = Offset(
                                    x = center.x + (radius * 0.22f * cos(angle)).toFloat(),
                                    y = center.y + (radius * 0.22f * sin(angle)).toFloat()
                                )
                                val end = Offset(
                                    x = center.x + (radius * 0.94f * cos(angle)).toFloat(),
                                    y = center.y + (radius * 0.94f * sin(angle)).toFloat()
                                )
                                drawLine(
                                    color = if (i % 2 == 0) Color(0xFFFFEE9C) else Color(0xFF93C5FD),
                                    start = start,
                                    end = end,
                                    strokeWidth = 1.25.dp.toPx()
                                )
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF7C331).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = Color(0xFFFFEE9C),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        NewAddedBadge()
                    }
                    Text(
                        text = "ভারতের সংবিধান (Indian Constitution)",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = subtitle,
                        color = Color(0xFFDBEAFE),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            // Subtle bottom gold accent line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF138808), Color(0xFFFFFFFF), Color(0xFFFF9933))
                        )
                    )
            )
        }
    }
}
