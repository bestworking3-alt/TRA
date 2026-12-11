package com.example.ui.components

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TradeEntity
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreSessionWarningCard(
    trades: List<TradeEntity>,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val leakTrades = trades.filter { !it.isDisciplined }
    val hasLeaks = leakTrades.isNotEmpty()

    // Find worst leak trade & total cost
    val worstLeakTrade = leakTrades.minByOrNull { it.netPnL }
    val worstLeakCost = if (worstLeakTrade != null && worstLeakTrade.netPnL < 0) {
        kotlin.math.abs(worstLeakTrade.netPnL)
    } else 0.0

    val worstLeakType = when {
        worstLeakTrade?.isFomo == true -> "FOMO Chasing"
        worstLeakTrade?.isRevenge == true -> "Revenge Trading"
        worstLeakTrade?.isSlMoved == true -> "SL Moving"
        worstLeakTrade?.isChased == true -> "Chased Entry"
        worstLeakTrade?.isEarlyEntry == true -> "Early Entry"
        else -> "Rule Breach"
    }

    val cardBg = if (hasLeaks) ObsidianSurface.copy(alpha = 0.88f) else ObsidianSurface.copy(alpha = 0.88f)
    val cardBorderColor = if (hasLeaks) LeakRed.copy(alpha = 0.4f) else DisciplineTint.copy(alpha = 0.4f)
    val pillBg = if (hasLeaks) LeakRed.copy(alpha = 0.18f) else DisciplineTint.copy(alpha = 0.18f)
    val pillTextColor = if (hasLeaks) LeakRed else DisciplineTint

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardBg)
            .border(1.dp, cardBorderColor, RoundedCornerShape(24.dp))
            .clickable { showSheet = true }
            .padding(20.dp)
            .testTag("pre_session_warning_card")
    ) {
        Column {
            // Pill Badge + Chevron Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(pillBg)
                        .border(1.dp, pillTextColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("warning_card_pill")
                ) {
                    Text(
                        text = if (hasLeaks) "LEAK DETECTED" else "DISCIPLINE INTACT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pillTextColor,
                        letterSpacing = 0.5.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Review",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillTextColor
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = pillTextColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Headline
            Text(
                text = if (hasLeaks) {
                    if (worstLeakCost > 0) "$worstLeakType Cost You ₹${String.format("%.2f", worstLeakCost)}"
                    else "$worstLeakType Triggered in Session"
                } else {
                    "Mindset Ready. Stick to your risk limit today."
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.testTag("warning_card_title")
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Subtext
            Text(
                text = if (hasLeaks) {
                    "Tap to review psychological trigger and today's iron antidote →"
                } else {
                    "No emotional leaks detected. Wait for candle closure."
                },
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.testTag("warning_card_subtext")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Disclaimer: Educational self-audit journal only. Not investment advice; Tradesway is not responsible for trading profits or losses.",
                fontSize = 10.sp,
                color = TextSecondary.copy(alpha = 0.8f),
                lineHeight = 14.sp,
                modifier = Modifier.testTag("disclaimer_footer_text")
            )
        }
    }

    // iOS Slide-Up Sheet Modal
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            scrimColor = ObsidianBackground.copy(alpha = 0.7f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .testTag("slide_up_sheet_modal")
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (hasLeaks) LeakRed.copy(alpha = 0.15f) else DisciplineTint.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasLeaks) Icons.Outlined.Warning else Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = if (hasLeaks) LeakRed else DisciplineTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = if (hasLeaks) "Psychological Trigger Audit" else "Session Readiness Clean",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "TRADESWAY Behavioral Analysis",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (hasLeaks) {
                    // Evidence Section
                    Text(
                        text = "REAL TRADE EVIDENCE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    leakTrades.take(2).forEach { trade ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianGlassBorder.copy(alpha = 0.5f))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${trade.instrument} (${trade.side})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = trade.pnlFormatted,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (trade.netPnL >= 0) DisciplineTint else LeakRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "State of Mind: ${trade.stateOfMind} | Trigger: ${
                                        listOfNotNull(
                                            if (trade.isFomo) "FOMO" else null,
                                            if (trade.isRevenge) "Revenge" else null,
                                            if (trade.isSlMoved) "SL Moved" else null,
                                            if (trade.isChased) "Chased" else null
                                        ).joinToString(", ")
                                    }",
                                    fontSize = 11.sp,
                                    color = LeakRed
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Iron Antidote Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(DisciplineTint.copy(alpha = 0.12f))
                            .border(1.dp, DisciplineTint.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Psychology,
                                    contentDescription = null,
                                    tint = DisciplineTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "IRON ANTIDOTE PROTOCOL",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DisciplineTint,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "1. Set hard Stop Loss immediately upon order fill.\n" +
                                        "2. Wait for candle close before taking any secondary entry.\n" +
                                        "3. If 2 consecutive losses occur, lock terminal for 60 minutes.",
                                fontSize = 12.sp,
                                color = TextPrimary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(DisciplineTint.copy(alpha = 0.12f))
                            .border(1.dp, DisciplineTint.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Zero behavioral leaks recorded. Your execution mindset is 100% aligned with risk rules. Keep waiting for high-probability setups.",
                            fontSize = 13.sp,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Acknowledge & Dismiss Button
                Button(
                    onClick = { showSheet = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DisciplineTint,
                        contentColor = ObsidianBackground
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("acknowledge_dismiss_button")
                ) {
                    Text(
                        text = "Acknowledge & Dismiss",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
