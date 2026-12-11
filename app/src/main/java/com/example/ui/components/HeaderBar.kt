package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WarningAmber

@Composable
fun HeaderBar(
    disciplineIndex: Int,
    onInfoClick: () -> Unit = {},
    isLightTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val containerBg = if (isLightTheme) androidx.compose.ui.graphics.Color(0xFFFFFFFF) else ObsidianSurface.copy(alpha = 0.88f)
    val borderColor = if (isLightTheme) androidx.compose.ui.graphics.Color(0xFFE2E8F0) else ObsidianGlassBorder
    val titleColor = if (isLightTheme) androidx.compose.ui.graphics.Color(0xFF0F172A) else TextPrimary
    val accentGreen = if (isLightTheme) androidx.compose.ui.graphics.Color(0xFF059669) else DisciplineTint
    val accentAmber = if (isLightTheme) androidx.compose.ui.graphics.Color(0xFFD97706) else WarningAmber
    val accentRed = if (isLightTheme) androidx.compose.ui.graphics.Color(0xFFDC2626) else LeakRed

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(containerBg)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("header_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Title + Session Active Pulse Dot
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentGreen.copy(alpha = alphaAnim))
                        .testTag("live_indicator_dot")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "TRADESWAY",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier.testTag("app_title")
                    )
                    Text(
                        text = if (isLightTheme) "Behavioral Intelligence" else "Session Active",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGreen,
                        modifier = Modifier.testTag("session_active_status")
                    )
                }
            }

            // Discipline Health Gauge Pill + Info (i) Guide Button
            val badgeColor = when {
                disciplineIndex >= 80 -> accentGreen
                disciplineIndex >= 50 -> accentAmber
                else -> accentRed
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(badgeColor.copy(alpha = if (isLightTheme) 0.12f else 0.15f))
                        .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("discipline_pill")
                ) {
                    Text(
                        text = "$disciplineIndex% DISCIPLINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                InfoIconButton(
                    onClick = onInfoClick,
                    tint = accentGreen,
                    contentDescription = "Active Screen Guide"
                )
            }
        }
    }
}
