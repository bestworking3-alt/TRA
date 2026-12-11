package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TradeEntity
import com.example.ui.TradeViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoIconButton
import com.example.ui.components.TradeCard
import com.example.ui.components.TradeDetailSheet
import com.example.ui.info.InfoTopic
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ExcelExportManager

enum class HistoryFilter {
    ALL, MISTAKES, DISCIPLINED, WINNERS, LOSERS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: TradeViewModel,
    onNavigateToAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trades by viewModel.trades.collectAsState()
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var showClearDialog by remember { mutableStateOf(false) }

    // Trade Inspection Sheet State
    var selectedTradeForDetail by remember { mutableStateOf<TradeEntity?>(null) }
    val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val mistakeCount = trades.count { !it.isDisciplined }
    val disciplinedCount = trades.count { it.isDisciplined }
    val winnersCount = trades.count { it.netPnL > 0 }
    val losersCount = trades.count { it.netPnL < 0 }

    val filteredTrades = when (selectedFilter) {
        HistoryFilter.ALL -> trades
        HistoryFilter.MISTAKES -> trades.filter { !it.isDisciplined }
        HistoryFilter.DISCIPLINED -> trades.filter { it.isDisciplined }
        HistoryFilter.WINNERS -> trades.filter { it.netPnL > 0 }
        HistoryFilter.LOSERS -> trades.filter { it.netPnL < 0 }
    }

    val totalPnL = filteredTrades.sumOf { it.netPnL }
    val isProfit = totalPnL >= 0
    val pnlColor = if (isProfit) DisciplineTint else LeakRed

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 16.dp)
            .testTag("history_screen_root"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Header Summary Card with Export to Excel & Clear All Options
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
                    .testTag("history_summary_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(text = "Overall Journal History", fontSize = 13.sp, color = TextSecondary)
                                Text(
                                    text = "${trades.size} Total Executions",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            InfoIconButton(
                                onClick = { viewModel.showInfo(InfoTopic.TAB_HISTORY) },
                                modifier = Modifier.size(36.dp),
                                contentDescription = "History Guide"
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Filtered Realized P&L", fontSize = 12.sp, color = TextSecondary)
                            val prefix = if (totalPnL > 0) "+₹" else if (totalPnL < 0) "-₹" else "₹"
                            val formattedPnl = prefix + String.format("%.2f", kotlin.math.abs(totalPnL))
                            Text(
                                text = formattedPnl,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = pnlColor,
                                modifier = Modifier.testTag("history_total_pnl")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Export to Excel (.xlsx) Button at Top of History Tab
                    Button(
                        onClick = {
                            ExcelExportManager.exportAllTradesHistoryToExcel(
                                context = context,
                                trades = trades,
                                filterLabel = "All Logged Trades (${trades.size})"
                            )
                        },
                        enabled = trades.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DisciplineTint,
                            contentColor = ObsidianBackground,
                            disabledContainerColor = ObsidianGlassBorder,
                            disabledContentColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_history_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Export to Excel (${trades.size} Trades)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (trades.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { showClearDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LeakRed),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LeakRed.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("clear_all_trades_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Clear All Executions",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Horizontal Scrolling Glass Filter Pills
        item {
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPillItem(
                    label = "All Trades (${trades.size})",
                    isSelected = selectedFilter == HistoryFilter.ALL,
                    onClick = { selectedFilter = HistoryFilter.ALL },
                    activeColor = DisciplineTint,
                    testTag = "filter_pill_all"
                )

                FilterPillItem(
                    label = "Mistake Trades ($mistakeCount)",
                    isSelected = selectedFilter == HistoryFilter.MISTAKES,
                    onClick = { selectedFilter = HistoryFilter.MISTAKES },
                    activeColor = LeakRed,
                    testTag = "filter_pill_mistakes"
                )

                FilterPillItem(
                    label = "Disciplined Trades ($disciplinedCount)",
                    isSelected = selectedFilter == HistoryFilter.DISCIPLINED,
                    onClick = { selectedFilter = HistoryFilter.DISCIPLINED },
                    activeColor = DisciplineTint,
                    testTag = "filter_pill_disciplined"
                )

                FilterPillItem(
                    label = "Winners ($winnersCount)",
                    isSelected = selectedFilter == HistoryFilter.WINNERS,
                    onClick = { selectedFilter = HistoryFilter.WINNERS },
                    activeColor = DisciplineTint,
                    testTag = "filter_pill_winners"
                )

                FilterPillItem(
                    label = "Losers ($losersCount)",
                    isSelected = selectedFilter == HistoryFilter.LOSERS,
                    onClick = { selectedFilter = HistoryFilter.LOSERS },
                    activeColor = LeakRed,
                    testTag = "filter_pill_losers"
                )
            }
        }

        // Executions List or Empty State
        if (trades.isEmpty()) {
            item {
                EmptyStateCard(onAddClick = onNavigateToAdd)
            }
        } else if (filteredTrades.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(20.dp))
                        .padding(32.dp)
                        .testTag("empty_filter_state_card"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No trades match this filter criteria.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredTrades, key = { it.id }) { trade ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTradeForDetail = trade }
                    ) {
                        TradeCard(
                            trade = trade,
                            onDeleteClick = { viewModel.deleteTrade(it) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(90.dp)) }
    }

    // Trade Inspection Drawer / Detail Modal
    selectedTradeForDetail?.let { trade ->
        TradeDetailSheet(
            trade = trade,
            onDismiss = { selectedTradeForDetail = null },
            onDelete = { viewModel.deleteTrade(it) },
            sheetState = detailSheetState
        )
    }

    // Confirmation Alert Dialog for Clear All
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    text = "Reset All Executions?",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "This will permanently wipe all logged trades from your device storage and reset your quota.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetJournalToZero()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LeakRed),
                    modifier = Modifier.testTag("history_wipe_all_confirm_button")
                ) {
                    Text("Wipe All Trades (Reset to Zero)", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = ObsidianSurface,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun FilterPillItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    activeColor: androidx.compose.ui.graphics.Color,
    testTag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) activeColor else ObsidianGlassBorder)
            .border(
                1.dp,
                if (isSelected) activeColor else ObsidianGlassBorder,
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) ObsidianBackground else TextPrimary
        )
    }
}
