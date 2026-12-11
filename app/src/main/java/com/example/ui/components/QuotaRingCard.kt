package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun QuotaRingCard(
    todayCount: Int,
    quotaLimit: Int,
    onInfoClick: (() -> Unit)? = null,
    onDecreaseQuota: (() -> Unit)? = null,
    onIncreaseQuota: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val safeLimit = quotaLimit.coerceAtLeast(1)
    val targetSweep = (todayCount.toFloat() / safeLimit.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    val isExhausted = todayCount >= safeLimit
    val arcGradient = if (isExhausted) {
        listOf(LeakRed, Color(0xFFFF6B6B))
    } else {
        listOf(DisciplineTint, AccentIndigo)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ObsidianSurface.copy(alpha = 0.92f))
            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(24.dp))
            .padding(20.dp)
            .testTag("quota_ring_card")
    ) {
        Column {
            // Header with Info Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAILY SESSION QUOTA",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.testTag("quota_card_header")
                )

                if (onInfoClick != null) {
                    InfoIconButton(
                        onClick = onInfoClick,
                        contentDescription = "Daily Quota Information"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Apple Activity-Style Circular Progress Ring Canvas
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val strokeWidth = 12.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = strokeWidth / 2

                        // Background track arc
                        drawArc(
                            color = Color(0xFF23232A),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            topLeft = Offset(topLeft, topLeft),
                            size = Size(diameter, diameter)
                        )

                        // Active gradient arc
                        val sweepAngle = 260f * animatedProgress
                        if (sweepAngle > 0f) {
                            drawArc(
                                brush = Brush.linearGradient(colors = arcGradient),
                                startAngle = 140f,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                topLeft = Offset(topLeft, topLeft),
                                size = Size(diameter, diameter)
                            )
                        }
                    }

                    // Center tabular count
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$todayCount / $safeLimit",
                            fontSize = 22.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isExhausted) LeakRed else TextPrimary,
                            modifier = Modifier.testTag("center_ring_counter")
                        )
                        Text(
                            text = "TRADES",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Footnote Details + Inline Quota Adjuster
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    val remaining = (safeLimit - todayCount).coerceAtLeast(0)

                    if (isExhausted) {
                        Text(
                            text = "Daily quota exhausted. Terminal locked.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = LeakRed,
                            modifier = Modifier.testTag("quota_footnote_text")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Step away from the order book to prevent over-trading.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    } else if (todayCount == 0) {
                        Text(
                            text = "$safeLimit planned setups remaining.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DisciplineTint,
                            modifier = Modifier.testTag("quota_footnote_text")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pristine session. Wait for clean A+ setups.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "$remaining setup(s) remaining today.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DisciplineTint,
                            modifier = Modifier.testTag("quota_footnote_text")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Quality over frequency. Protect your edge.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    // Inline - / + Quota Limit Stepper right on Home
                    if (onDecreaseQuota != null && onIncreaseQuota != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Max/Day:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianSurfaceElevated)
                                    .border(1.dp, ObsidianGlassBorder, CircleShape)
                                    .clickable(enabled = safeLimit > 1) { onDecreaseQuota() }
                                    .testTag("home_quota_decrease_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease daily trade quota",
                                    tint = if (safeLimit > 1) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Text(
                                text = "$safeLimit",
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = DisciplineTint,
                                modifier = Modifier.testTag("home_quota_value_text")
                            )

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianSurfaceElevated)
                                    .border(1.dp, ObsidianGlassBorder, CircleShape)
                                    .clickable(enabled = safeLimit < 10) { onIncreaseQuota() }
                                    .testTag("home_quota_increase_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase daily trade quota",
                                    tint = if (safeLimit < 10) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
