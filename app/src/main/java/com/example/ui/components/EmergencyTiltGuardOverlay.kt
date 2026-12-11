package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.TradeViewModel
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

/**
 * [PROMPT NO. 23/24] EMERGENCY TILT GUARD & 15-MINUTE TIMEOUT OVERLAY
 *
 * Safety-Critical Full-Screen Lockout Modal triggered on:
 * - Trigger A: Daily loss exceeds dailyLossLimit
 * - Trigger B: Daily trade count exceeds maxTradesPerDay (dailyQuotaLimit)
 * - Trigger C: User logged a trade flagged with revenge = true or slMoved = true
 *
 * Features:
 * - Impenetrable Obsidian Barrier
 * - 15-Minute Animated Circular Countdown Timer
 * - Guided Physiological Reset Protocol
 * - High-Friction Override requiring exact oath input
 */
@Composable
fun EmergencyTiltGuardOverlay(
    viewModel: TradeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val showModal by viewModel.showTiltModal.collectAsState()
    val isTiltActive by viewModel.isTiltGuardActive.collectAsState()
    val triggerReason by viewModel.tiltTriggerReason.collectAsState()
    val remainingSeconds by viewModel.tiltRemainingSeconds.collectAsState()

    var typedOath by remember { mutableStateOf("") }
    var showOverrideInput by remember { mutableStateOf(false) }

    val requiredOath = TradeViewModel.CONFIRMATION_OVERRIDE_PHRASE
    val isOathMatched = typedOath.trim().equals(requiredOath.trim(), ignoreCase = false)

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)
    val totalSeconds = TradeViewModel.RESET_TIMEOUT_SECONDS.toFloat()
    val timerProgress = (remainingSeconds / totalSeconds).coerceIn(0f, 1f)

    if (showModal) {
        Dialog(
            onDismissRequest = {
                // Cannot be dismissed by tapping outside during active lockout
                viewModel.dismissTiltModal()
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(ObsidianBackground.copy(alpha = 0.98f))
                    .testTag("emergency_tilt_guard_overlay")
            ) {
                // Subtle crimson hazard glow in background
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(LeakRed.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height * 0.25f),
                            radius = size.width * 0.9f
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Bar: Dismiss/Minimize Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(LeakRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TRADESWAY SAFETY PROTOCOL v24.0",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = LeakRed,
                                letterSpacing = 1.1.sp
                            )
                        }

                        IconButton(
                            onClick = { viewModel.dismissTiltModal() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ObsidianSurface)
                                .testTag("tilt_minimize_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Minimize Tilt Guard",
                                tint = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Crimson Shield Icon & Alert Header
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(LeakRed.copy(alpha = 0.15f))
                            .border(2.dp, LeakRed.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = "Tilt Shield",
                            tint = LeakRed,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "EMERGENCY TILT GUARD ACTIVATED",
                        fontSize = 19.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = LeakRed,
                        textAlign = TextAlign.Center,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.testTag("tilt_guard_title")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "You have breached your pre-set psychological safety threshold. Trading beyond this point is statistically guaranteed to compound drawdowns.",
                        fontSize = 13.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Breach Reason Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(LeakRed.copy(alpha = 0.15f))
                            .border(1.dp, LeakRed.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Warning,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = triggerReason.ifEmpty { "Psychological Safety Limit Exceeded" },
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = WarningAmber
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 15-Minute Animated Circular Countdown Timer
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .testTag("tilt_timer_circle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 10.dp.toPx()
                            val arcPadding = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

                            // Background circular track
                            drawArc(
                                color = ObsidianGlassBorder,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(arcPadding, arcPadding),
                                size = arcSize,
                                style = Stroke(width = strokeWidth)
                            )

                            // Crimson remaining time arc
                            drawArc(
                                color = LeakRed,
                                startAngle = -90f,
                                sweepAngle = 360f * timerProgress,
                                useCenter = false,
                                topLeft = Offset(arcPadding, arcPadding),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formattedTime,
                                fontSize = 34.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (remainingSeconds > 0) TextPrimary else DisciplineTint,
                                modifier = Modifier.testTag("tilt_timer_text")
                            )
                            Text(
                                text = if (remainingSeconds > 0) "MANDATORY TIMEOUT" else "TIMEOUT COMPLETE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (remainingSeconds > 0) LeakRed else DisciplineTint,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Guided Physiological Reset Instructions
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ObsidianSurface)
                            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(20.dp))
                            .padding(18.dp)
                            .testTag("physiological_reset_card")
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.SelfImprovement,
                                    contentDescription = null,
                                    tint = DisciplineTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "GUIDED PHYSIOLOGICAL RESET",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = DisciplineTint,
                                    letterSpacing = 1.1.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            ProtocolStepItem(
                                number = "01",
                                title = "Step Away From The Screen",
                                description = "Physically turn your chair and disconnect visual contact with price charts.",
                                icon = Icons.Outlined.DirectionsWalk,
                                accentColor = WarningAmber
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ProtocolStepItem(
                                number = "02",
                                title = "Take 10 Deep Belly Breaths",
                                description = "Inhale 4s, hold 4s, slow exhale 6s to rapidly lower your cortisol & heart rate.",
                                icon = Icons.Outlined.Air,
                                accentColor = DisciplineTint
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ProtocolStepItem(
                                number = "03",
                                title = "Drink 500ml Of Cold Water",
                                description = "Stimulates vagus nerve activation and halts impulsive dopamine seeking.",
                                icon = Icons.Default.WaterDrop,
                                accentColor = DisciplineTint
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ProtocolStepItem(
                                number = "04",
                                title = "Walk Away From The Terminal",
                                description = "Do not touch order execution controls until the reset timer reaches 00:00.",
                                icon = Icons.Outlined.Shield,
                                accentColor = LeakRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // High Friction Emergency Override Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ObsidianSurface)
                            .border(
                                1.dp,
                                if (showOverrideInput) LeakRed.copy(alpha = 0.5f) else ObsidianGlassBorder,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(16.dp)
                            .testTag("tilt_override_card")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showOverrideInput = !showOverrideInput },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = if (showOverrideInput) LeakRed else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "HIGH-FRICTION EMERGENCY OVERRIDE",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (showOverrideInput) LeakRed else TextSecondary,
                                        letterSpacing = 1.sp
                                    )
                                }

                                Text(
                                    text = if (showOverrideInput) "HIDE" else "SHOW",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showOverrideInput) LeakRed else TextSecondary
                                )
                            }

                            if (showOverrideInput) {
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "To bypass this terminal lockout, you must explicitly acknowledge the psychological hazard by typing the exact oath below:",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Oath Display Box with Copy Button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianBackground)
                                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "\"$requiredOath\"",
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            color = WarningAmber,
                                            modifier = Modifier.weight(1f)
                                        )

                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("Tilt Oath", requiredOath)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Oath Copied to Clipboard", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy Oath",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = typedOath,
                                    onValueChange = { typedOath = it },
                                    label = { Text("Type the confirmation sentence above") },
                                    placeholder = { Text(requiredOath, fontSize = 11.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("tilt_override_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = if (isOathMatched) DisciplineTint else LeakRed,
                                        unfocusedBorderColor = ObsidianGlassBorder,
                                        focusedContainerColor = ObsidianBackground,
                                        unfocusedContainerColor = ObsidianBackground,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Validation Indicator
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isOathMatched) DisciplineTint else LeakRed)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isOathMatched) "Oath matched perfectly. Override unlocked." else "Oath text mismatch. Type the exact sentence.",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isOathMatched) DisciplineTint else TextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (isOathMatched) {
                                            viewModel.overrideTiltGuard(typedOath)
                                            Toast.makeText(
                                                context,
                                                "Terminal Lockout Overridden. Please trade with extreme caution.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    },
                                    enabled = isOathMatched,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LeakRed,
                                        disabledContainerColor = LeakRed.copy(alpha = 0.25f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("tilt_override_submit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = if (isOathMatched) TextPrimary else TextSecondary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OVERRIDE LOCKOUT & ACCEPT RISK",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isOathMatched) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Bottom Dismiss Button (Keep Timeout Active in Background)
                    TextButton(
                        onClick = { viewModel.dismissTiltModal() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tilt_view_journal_button")
                    ) {
                        Text(
                            text = "MINIMIZE & VIEW READ-ONLY JOURNAL",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProtocolStepItem(
    number: String,
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianBackground)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "STEP $number: ",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}
