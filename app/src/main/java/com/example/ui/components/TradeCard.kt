package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TradeEntity
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TradeCard(
    trade: TradeEntity,
    onDeleteClick: (TradeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isProfit = trade.netPnL >= 0
    val pnlColor = if (isProfit) DisciplineTint else LeakRed
    val sideColor = if (trade.side.equals("BUY", ignoreCase = true)) DisciplineTint else LeakRed

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .testTag("trade_card_${trade.id}")
    ) {
        Column {
            // Top Row: Instrument, Side Badge, P&L, 1-Tap Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(sideColor.copy(alpha = 0.2f))
                            .border(1.dp, sideColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = trade.side.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = sideColor
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = trade.displayInstrumentName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = trade.pnlFormatted,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = pnlColor,
                        modifier = Modifier.testTag("trade_pnl_${trade.id}")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { onDeleteClick(trade) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(LeakRed.copy(alpha = 0.15f))
                            .testTag("delete_trade_${trade.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Trade",
                            tint = LeakRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Details Row: Entry, Exit, Qty, Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Entry / Exit", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "₹${trade.entryPrice} → ₹${trade.exitPrice}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Qty", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "${trade.quantity}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Time", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = trade.formattedDate,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Risk Row: Planned SL vs Actual SL
            if (trade.plannedSl > 0 || trade.actualSl > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianGlassBorder.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Planned SL: ₹${trade.plannedSl} | Actual SL: ₹${trade.actualSl}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "${trade.riskRewardRatioFormatted} R:R",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = DisciplineTint
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Behavioral & State Tags Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // State of Mind Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentIndigo.copy(alpha = 0.15f))
                        .border(1.dp, AccentIndigo.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "🧠 ${trade.stateOfMind}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = AccentIndigo
                    )
                }

                // Leak Cost Tag (if behavior cost > 0)
                if (trade.behaviorCost > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(LeakRed.copy(alpha = 0.22f))
                            .border(1.dp, LeakRed.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Leak Cost: -₹${String.format("%.2f", trade.behaviorCost)}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = LeakRed
                        )
                    }
                }

                if (trade.isDisciplined) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(DisciplineTint.copy(alpha = 0.15f))
                            .border(1.dp, DisciplineTint.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "✨ Pure Execution",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DisciplineTint
                        )
                    }
                } else {
                    if (trade.isFomo) BehavioralTag("⚠️ FOMO")
                    if (trade.isRevenge) BehavioralTag("⚠️ Revenge")
                    if (trade.isChased) BehavioralTag("⚠️ Chased")
                    if (trade.isEarlyEntry) BehavioralTag("⚠️ Early Entry")
                    if (trade.isLateEntry) BehavioralTag("⚠️ Late Entry")
                    if (trade.isSlMoved) BehavioralTag("⚠️ SL Moved")
                    if (trade.isExtraTrade) BehavioralTag("⚠️ Extra Trade")
                    if (trade.isAveragedDown) BehavioralTag("⚠️ Averaged Down")
                }
            }
        }
    }
}

@Composable
private fun BehavioralTag(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(LeakRed.copy(alpha = 0.18f))
            .border(1.dp, LeakRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LeakRed
        )
    }
}
