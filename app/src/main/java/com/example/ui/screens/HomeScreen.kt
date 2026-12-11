package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TradeViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoIconButton
import com.example.ui.components.PreSessionWarningCard
import com.example.ui.components.QuotaRingCard
import com.example.ui.components.TradeCard
import com.example.ui.info.InfoTopic
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun HomeScreen(
    viewModel: TradeViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMyTrader: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val trades by viewModel.trades.collectAsState()
    val todayTrades by viewModel.todayTrades.collectAsState()
    val quotaLimit by viewModel.dailyQuotaLimit.collectAsState()
    val startingCapital by viewModel.startingCapital.collectAsState()
    val riskPercent by viewModel.riskPercentPerTrade.collectAsState()
    val dailyLossLimit by viewModel.dailyLossLimit.collectAsState()
    val totalNetPnL by viewModel.totalNetPnL.collectAsState()
    val overallWinRate by viewModel.overallWinRate.collectAsState()
    val showDesktopWarning by viewModel.showDesktopWarning.collectAsState()
    val isDemoDataActive by viewModel.isDemoDataActive.collectAsState()

    val todayCount = todayTrades.size
    val netPnLToday = todayTrades.sumOf { it.netPnL }
    val todayPnlColor = if (netPnLToday >= 0) DisciplineTint else LeakRed
    val totalPnlColor = if (totalNetPnL >= 0) DisciplineTint else LeakRed
    val maxRiskPerTradeRupees = startingCapital * (riskPercent / 100.0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 16.dp)
            .testTag("home_screen_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // 1-Tap Add or Remove 20 Dummy Trades Control Bar
        item {
            val hasTrades = trades.isNotEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentIndigo.copy(alpha = 0.16f))
                    .border(1.dp, AccentIndigo.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("temp_demo_banner"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasTrades) {
                            "DUMMY / SAMPLE TRADES (${trades.size} LOADED)"
                        } else {
                            "DUMMY TRADES TESTING MODE (0 LOADED)"
                        },
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentIndigo,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = if (hasTrades) {
                            "20-trade Behaviour Graphs & Excel unlocked"
                        } else {
                            "Load 20 dummy trades to unlock Behaviour Graphs"
                        },
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (trades.size < 20) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(DisciplineTint)
                                .clickable { viewModel.loadDummyTrades() }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("add_temp_demo_btn")
                        ) {
                            Text(
                                text = "+ Add 20 Dummy",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianBackground
                            )
                        }
                    }
                    if (hasTrades) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(LeakRed)
                                .clickable { viewModel.removeDummyTrades() }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("remove_temp_demo_btn")
                        ) {
                            Text(
                                text = "Remove Dummy",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 0. Desktop-Only Trading Discipline Notice with Custom Vector Illustration
        item {
            AnimatedVisibility(
                visible = showDesktopWarning,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DesktopTradingWarningBanner(
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_DESKTOP_WARNING) },
                    onDismiss = { viewModel.dismissDesktopWarning() }
                )
            }
        }

        // 1. Apple Activity-Style "Session Quota" Ring Card with Inline - / + Quota Editor
        item {
            QuotaRingCard(
                todayCount = todayCount,
                quotaLimit = quotaLimit,
                onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_QUOTA_LOCKOUT) },
                onDecreaseQuota = { viewModel.setDailyQuota(quotaLimit - 1) },
                onIncreaseQuota = { viewModel.setDailyQuota(quotaLimit + 1) }
            )
        }

        // 2. Portfolio, Risk Appetite & P&L Snapshot (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Total Cumulative P&L Card
                    HomeStatCard(
                        title = "Total Net P&L",
                        value = formatRupeeSigned(totalNetPnL),
                        subtitle = "Capital: ₹${String.format("%,.0f", startingCapital + totalNetPnL)}",
                        valueColor = totalPnlColor,
                        icon = Icons.Outlined.TrendingUp,
                        iconTint = totalPnlColor,
                        testTag = "home_total_net_pnl",
                        modifier = Modifier.weight(1f)
                    )

                    // Today's Net P&L Card
                    HomeStatCard(
                        title = "Today's Net P&L",
                        value = formatRupeeSigned(netPnLToday),
                        subtitle = "Pure today: ${todayTrades.count { it.isDisciplined }} / $todayCount",
                        valueColor = todayPnlColor,
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = todayPnlColor,
                        testTag = "today_net_pnl",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Risk Appetite Card (Tappable -> My Trader Risk Setup)
                    HomeStatCard(
                        title = "Risk Appetite",
                        value = "${String.format("%.1f", riskPercent)}% / Trade",
                        subtitle = "Max ₹${String.format("%,.0f", maxRiskPerTradeRupees)} • Day ₹${String.format("%,.0f", dailyLossLimit)}",
                        valueColor = WarningAmber,
                        icon = Icons.Outlined.Shield,
                        iconTint = WarningAmber,
                        testTag = "home_risk_appetite_card",
                        onClick = onNavigateToMyTrader,
                        modifier = Modifier.weight(1f)
                    )

                    // Total Trades Logged & Win Rate Card
                    HomeStatCard(
                        title = "Trades Logged",
                        value = "${trades.size} Total",
                        subtitle = if (trades.isEmpty()) "Win Rate: --" else "Win Rate: $overallWinRate%",
                        valueColor = AccentIndigo,
                        icon = Icons.Outlined.Assessment,
                        iconTint = AccentIndigo,
                        testTag = "home_total_trades_card",
                        onClick = onNavigateToHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Dynamic Pre-Session Warning Card (Single Interactive Card with Slide-Up Sheet & Disclaimer)
        item {
            PreSessionWarningCard(trades = trades)
        }

        // 4. Single Clean Trade-Logging Action ("+ Record First Execution") when trades exist
        // (When trades.isEmpty(), EmptyStateCard below renders the single "+ Record First Execution" button)
        if (trades.isNotEmpty()) {
            item {
                Button(
                    onClick = onNavigateToAdd,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DisciplineTint,
                        contentColor = ObsidianBackground
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_first_trade_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = ObsidianBackground,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Record First Execution",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBackground
                    )
                }
            }
        }

        // 5. Executions Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Executions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                if (trades.isNotEmpty()) {
                    TextButton(onClick = onNavigateToHistory) {
                        Text(text = "View All (${trades.size})", color = DisciplineTint, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = DisciplineTint,
                            modifier = Modifier.height(14.dp)
                        )
                    }
                }
            }
        }

        // 6. Executions List or Pristine Empty State Card
        if (trades.isEmpty()) {
            item {
                EmptyStateCard(onAddClick = onNavigateToAdd)
            }
        } else {
            items(trades.take(5), key = { it.id }) { trade ->
                TradeCard(
                    trade = trade,
                    onDeleteClick = { viewModel.deleteTrade(it) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(96.dp)) }
    }
}

@Composable
private fun DesktopTradingWarningBanner(
    onInfoClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF17131B))
            .border(1.dp, WarningAmber.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(14.dp)
            .testTag("desktop_trading_warning_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Custom Vector Illustration: Desktop Monitor (Check) vs Mobile Phone (Cross)
            DesktopVsMobileIllustration(
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarningAmber.copy(alpha = 0.18f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "TERMINAL DISCIPLINE RULE",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarningAmber,
                            letterSpacing = 0.6.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InfoIconButton(
                            onClick = onInfoClick,
                            tint = WarningAmber,
                            contentDescription = "Desktop Trading Rule Info"
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("dismiss_desktop_warning_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss notice",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Don't trade on mobile — trade only on Desktop / Computer",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Use mobile only to log & audit your psychology after closing trades.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun DesktopVsMobileIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0E0E13))
            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(52.dp)) {
            val w = size.width
            val h = size.height

            // Desktop Monitor Screen (Left-Center)
            drawRoundRect(
                color = Color(0xFF1F2937),
                topLeft = Offset(w * 0.06f, h * 0.14f),
                size = Size(w * 0.62f, h * 0.46f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = DisciplineTint,
                topLeft = Offset(w * 0.06f, h * 0.14f),
                size = Size(w * 0.62f, h * 0.46f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2.4f)
            )
            // Monitor Stand
            drawLine(
                color = DisciplineTint,
                start = Offset(w * 0.37f, h * 0.60f),
                end = Offset(w * 0.37f, h * 0.74f),
                strokeWidth = 3f
            )
            drawLine(
                color = DisciplineTint,
                start = Offset(w * 0.22f, h * 0.74f),
                end = Offset(w * 0.52f, h * 0.74f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            // Green Checkmark inside monitor
            drawLine(
                color = DisciplineTint,
                start = Offset(w * 0.23f, h * 0.38f),
                end = Offset(w * 0.34f, h * 0.48f),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = DisciplineTint,
                start = Offset(w * 0.34f, h * 0.48f),
                end = Offset(w * 0.52f, h * 0.27f),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )

            // Mobile Phone (Bottom-Right) with Red Cross
            drawRoundRect(
                color = Color(0xFF2B1216),
                topLeft = Offset(w * 0.60f, h * 0.42f),
                size = Size(w * 0.34f, h * 0.48f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = LeakRed,
                topLeft = Offset(w * 0.60f, h * 0.42f),
                size = Size(w * 0.34f, h * 0.48f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2.2f)
            )
            // Red X on phone
            drawLine(
                color = LeakRed,
                start = Offset(w * 0.68f, h * 0.55f),
                end = Offset(w * 0.86f, h * 0.77f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = LeakRed,
                start = Offset(w * 0.86f, h * 0.55f),
                end = Offset(w * 0.68f, h * 0.77f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HomeStatCard(
    title: String,
    value: String,
    subtitle: String,
    valueColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    testTag: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clickableMod = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(20.dp))
            .then(clickableMod)
            .padding(14.dp)
            .testTag(testTag)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                fontSize = 17.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

private fun formatRupeeSigned(value: Double): String {
    val prefix = when {
        value > 0 -> "+₹"
        value < 0 -> "-₹"
        else -> "₹"
    }
    return prefix + String.format("%,.0f", kotlin.math.abs(value))
}
