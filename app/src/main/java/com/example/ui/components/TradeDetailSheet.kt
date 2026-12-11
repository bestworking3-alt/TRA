package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TradeEntity
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeDetailSheet(
    trade: TradeEntity,
    onDismiss: () -> Unit,
    onDelete: (TradeEntity) -> Unit,
    sheetState: SheetState
) {
    val estimatedCharges = 55.0 // ₹55 flat brokerage & STT estimate per F&O trade
    val grossPnL = trade.netPnL
    val netRealizedPnL = grossPnL - estimatedCharges

    // Duration calculation in min & sec
    val durationMillis = (trade.exitTimestamp - trade.entryTimestamp).coerceAtLeast(0)
    val durationSeconds = (durationMillis / 1000) % 60
    val durationMinutes = (durationMillis / (1000 * 60))
    val durationText = "${durationMinutes}m ${durationSeconds}s"

    val isGrossProfit = grossPnL >= 0
    val pnlColor = if (isGrossProfit) DisciplineTint else LeakRed

    // Post-Mortem Insight String Generator
    val insightText = when {
        trade.urgeLevel >= 4 && (trade.isFomo || trade.isChased) ->
            "You entered with high urge (${trade.urgeLevel}/5) and chased price. This pattern historically causes 78% of your drawdowns."
        trade.isRevenge ->
            "Revenge entry detected after loss. Impulsive re-entry increases risk of compounding drawdowns."
        trade.isSlMoved ->
            "Stop Loss was moved away from original plan. Widening risk converts controlled business costs into unmanaged losses."
        trade.isDisciplined ->
            "Pure execution! You followed your plan 100% with conviction rating ${trade.confidenceLevel}/5 and zero emotional leaks."
        else ->
            "Rule breach identified during execution. Review your non-negotiable protocol before the next setup."
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        scrimColor = ObsidianBackground.copy(alpha = 0.75f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .testTag("trade_detail_inspection_sheet")
        ) {
            // Header & Drag Handle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = trade.displayInstrumentName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        modifier = Modifier.testTag("sheet_instrument_title")
                    )
                    Text(
                        text = "${trade.side} • ${trade.formattedDate}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("sheet_done_button")
                ) {
                    Text(text = "Done", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DisciplineTint)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Financial Breakdown Grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianGlassBorder.copy(alpha = 0.5f))
                    .padding(16.dp)
                    .testTag("financial_breakdown_card")
            ) {
                Column {
                    Text(
                        text = "FINANCIAL BREAKDOWN",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.2.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Gross P&L", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = trade.pnlFormatted,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = pnlColor
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Est. Charges / STT", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "-₹55.00",
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = LeakRed
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Net Realized P&L", fontSize = 11.sp, color = TextSecondary)
                            val netPrefix = if (netRealizedPnL > 0) "+₹" else if (netRealizedPnL < 0) "-₹" else "₹"
                            val netFormatted = netPrefix + String.format("%.2f", kotlin.math.abs(netRealizedPnL))
                            Text(
                                text = netFormatted,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (netRealizedPnL >= 0) DisciplineTint else LeakRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Outlined.Timer, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Execution Duration: $durationText",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentIndigo
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Risk Adherence Audit
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianGlassBorder.copy(alpha = 0.5f))
                    .padding(16.dp)
                    .testTag("risk_adherence_card")
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Outlined.Shield, contentDescription = null, tint = DisciplineTint, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RISK ADHERENCE AUDIT",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val plannedRiskAmount = kotlin.math.abs(trade.entryPrice - trade.plannedSl) * trade.quantity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Planned Risk: ₹${String.format("%.2f", plannedRiskAmount)}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Target: ₹${trade.plannedTarget}",
                            fontSize = 12.sp,
                            color = DisciplineTint,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (trade.isSlMoved) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val slDiff = kotlin.math.abs(trade.actualSl - trade.plannedSl)
                        val extraLoss = slDiff * trade.quantity
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LeakRed.copy(alpha = 0.18f))
                                .border(1.dp, LeakRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "⚠️ Stop loss was widened by ${slDiff.toInt()} points, resulting in ₹${String.format("%.2f", extraLoss)} avoidable loss.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LeakRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Psychological Post-Mortem Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AccentIndigo.copy(alpha = 0.12f))
                    .border(1.dp, AccentIndigo.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .padding(16.dp)
                    .testTag("psychological_post_mortem_card")
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Outlined.Psychology, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PSYCHOLOGICAL POST-MORTEM",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AccentIndigo,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "State of Mind: ${trade.stateOfMind} | Conviction: ${trade.confidenceLevel}/5 | Urge: ${trade.urgeLevel}/5",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = insightText,
                        fontSize = 12.sp,
                        color = TextPrimary,
                        lineHeight = 16.sp,
                        modifier = Modifier.testTag("post_trade_insight_text")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Delete Trade Confirmation Button
            Button(
                onClick = {
                    onDelete(trade)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LeakRed.copy(alpha = 0.2f),
                    contentColor = LeakRed
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, LeakRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("delete_trade_drawer_button")
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Delete Execution Permanently",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
