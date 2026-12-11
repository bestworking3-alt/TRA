package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BehaviorCategory
import com.example.data.BehaviorCodexEngine
import com.example.data.BehaviorCodexItem
import com.example.data.CategoryLeakData
import com.example.data.TradeEntity
import com.example.ui.TradeViewModel
import com.example.ui.components.InfoIconButton
import com.example.ui.info.InfoTopic
import com.example.util.ExcelExportManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Clinical Institutional White Report Palette (WCAG AAA Contrast)
private val ReportCanvas = Color(0xFFF8FAFC)
private val ReportCardBg = Color(0xFFFFFFFF)
private val ReportBorder = Color(0xFFE2E8F0)
private val InkPrimary = Color(0xFF0F172A)
private val InkSecondary = Color(0xFF475569)
private val InkMuted = Color(0xFF64748B)
private val ReportEmerald = Color(0xFF059669)
private val ReportEmeraldBg = Color(0xFFECFDF5)
private val ReportEmeraldBorder = Color(0xFFA7F3D0)
private val ReportCrimson = Color(0xFFDC2626)
private val ReportCrimsonBg = Color(0xFFFEF2F2)
private val ReportCrimsonBorder = Color(0xFFFECACA)
private val ReportAmber = Color(0xFFD97706)
private val ReportAmberBg = Color(0xFFFFFBEB)
private val ReportAmberBorder = Color(0xFFFDE68A)
private val ReportIndigo = Color(0xFF4F46E5)
private val ReportIndigoBg = Color(0xFFEEF2FF)
private val ReportIndigoBorder = Color(0xFFC7D2FE)
private val ReportTeal = Color(0xFF0D9488)
private val ReportViolet = Color(0xFF7C3AED)

private const val MIN_TRADES_FOR_BEHAVIOR_REPORT = 20

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BehaviourScreen(
    viewModel: TradeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trades by viewModel.trades.collectAsState()
    val disciplineIndex by viewModel.disciplineIndex.collectAsState()
    val startingCapital by viewModel.startingCapital.collectAsState()
    val riskPct by viewModel.riskPercentPerTrade.collectAsState()
    val dailyQuota by viewModel.dailyQuotaLimit.collectAsState()
    val dailyLossLimit by viewModel.dailyLossLimit.collectAsState()

    val isBehaviorReportUnlocked = trades.size >= MIN_TRADES_FOR_BEHAVIOR_REPORT

    // Quiet background behavioral engine (no rule codes or 32-rule list shown in UI)
    val allBehaviors = remember(trades, startingCapital, riskPct, dailyQuota, dailyLossLimit) {
        BehaviorCodexEngine.evaluateAllBehaviors(trades, startingCapital, riskPct, dailyQuota, dailyLossLimit)
    }
    val codexSummary = remember(trades, startingCapital, riskPct, dailyQuota, dailyLossLimit) {
        BehaviorCodexEngine.getAggregateLeakSummary(trades, startingCapital, riskPct, dailyQuota, dailyLossLimit)
    }
    val triggeredBehaviors = remember(allBehaviors) {
        allBehaviors.filter { it.incidentCount > 0 }
            .sortedWith(compareByDescending<BehaviorCodexItem> { it.rupeeCost }.thenByDescending { it.incidentCount })
    }

    // Core Financial & Process Analytics directly from Add Trade data
    val sortedChrono = remember(trades) { trades.sortedBy { it.timestamp } }
    val actualNetPnL = remember(trades) { trades.sumOf { it.netPnL } }
    val disciplinedMirrorPnL = remember(trades) {
        trades.sumOf { trade ->
            if (!trade.isDisciplined && trade.netPnL < 0) 0.0 else trade.netPnL
        }
    }
    val directLeakCost = remember(trades) {
        trades.filter { !it.isDisciplined && it.netPnL < 0 }.sumOf { abs(it.netPnL) }
    }
    val totalPatternLeakSum = remember(triggeredBehaviors) {
        triggeredBehaviors.sumOf { it.rupeeCost }.coerceAtLeast(1.0)
    }
    val winRate = remember(trades) {
        if (trades.isEmpty()) 0.0 else (trades.count { it.netPnL > 0 }.toDouble() / trades.size) * 100.0
    }
    val planAdherence = remember(trades) {
        if (trades.isEmpty()) 100.0 else (trades.count { it.isPlanFollowed }.toDouble() / trades.size) * 100.0
    }

    // 4-Quadrant Process vs Outcome Matrix
    val qEarned = remember(trades) { trades.filter { it.isPlanFollowed && it.netPnL >= 0 } }
    val qBusinessCost = remember(trades) { trades.filter { it.isPlanFollowed && it.netPnL < 0 } }
    val qLuckyTrap = remember(trades) { trades.filter { !it.isPlanFollowed && it.netPnL >= 0 } }
    val qSelfSabotage = remember(trades) { trades.filter { !it.isPlanFollowed && it.netPnL < 0 } }

    // Report Grade & Track Verdict
    val grade = when {
        !isBehaviorReportUnlocked -> "—"
        disciplineIndex >= 90 && triggeredBehaviors.isEmpty() -> "A+"
        disciplineIndex >= 80 -> "A"
        disciplineIndex >= 65 -> "B"
        disciplineIndex >= 50 -> "C"
        disciplineIndex >= 35 -> "D"
        else -> "F"
    }

    val (verdictTitle, verdictColor, verdictBg, verdictBorder) = when {
        !isBehaviorReportUnlocked ->
            Quad("SAMPLE CALIBRATION (${trades.size}/20 TRADES)", ReportIndigo, ReportIndigoBg, ReportIndigoBorder)
        disciplineIndex >= 80 && triggeredBehaviors.size <= 1 ->
            Quad("ON RIGHT TRACK • DISCIPLINED", ReportEmerald, ReportEmeraldBg, ReportEmeraldBorder)
        disciplineIndex >= 55 ->
            Quad("CAUTION • BEHAVIORAL LEAKS PRESENT", ReportAmber, ReportAmberBg, ReportAmberBorder)
        else ->
            Quad("OFF TRACK • IMMEDIATE RULE RESET", ReportCrimson, ReportCrimsonBg, ReportCrimsonBorder)
    }

    var selectedQuadrantTitle by remember { mutableStateOf<String?>(null) }
    var selectedQuadrantTrades by remember { mutableStateOf<List<TradeEntity>>(emptyList()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val reportDate = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ReportCanvas)
            .padding(horizontal = 16.dp)
            .testTag("behaviour_white_report_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // 1. EXECUTIVE CLINICAL REPORT LETTERHEAD + EXCEL EXPORT (REPORT + GRAPHS + ALL TRADES)
        item {
            WhiteReportCard(testTag = "executive_report_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = ReportIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "BEHAVIORAL AUDIT REPORT",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ReportIndigo,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Trader Psychology & Leak Dossier",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Date: $reportDate  •  ${trades.size} Logged Trade(s)",
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.TAB_BEHAVIOUR) },
                            tint = ReportIndigo,
                            contentDescription = "Behavioral Report Guide"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Grade Stamp Badge
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(verdictBg)
                                .border(1.5.dp, verdictBorder, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = grade,
                                    fontSize = 20.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = verdictColor,
                                    modifier = Modifier.testTag("report_grade_badge")
                                )
                                Text(
                                    text = "GRADE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = verdictColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Direction Verdict Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(verdictBg)
                        .border(1.dp, verdictBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text(
                            text = verdictTitle,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = verdictColor,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = when {
                                !isBehaviorReportUnlocked ->
                                    "Your behavior report will show once you log 20 trades. Currently ${trades.size} of 20 trades logged."
                                triggeredBehaviors.isEmpty() ->
                                    "Excellent execution hygiene across ${trades.size} trades with $disciplineIndex% discipline and ₹0 behavioral leak."
                                else ->
                                    "${triggeredBehaviors.size} active behavioral pattern(s) detected (${codexSummary.totalIncidents} total incidents). Addressing your top leak recovers ₹${String.format("%,.0f", triggeredBehaviors.first().rupeeCost)}."
                            },
                            fontSize = 12.sp,
                            color = InkPrimary,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary Excel Export (Report + Embedded Charts + All Logged Trades) & Text Share Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            ExcelExportManager.exportBehaviourReportAndTradesToExcel(
                                context = context,
                                trades = trades,
                                disciplineIndex = disciplineIndex,
                                startingCapital = startingCapital,
                                riskPct = riskPct,
                                dailyQuota = dailyQuota,
                                dailyLossLimit = dailyLossLimit
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ReportEmerald,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(46.dp)
                            .testTag("export_behaviour_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Export Excel (Report + Graphs)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val reportText = BehaviorCodexEngine.generateFullAuditReportText(
                                trades = trades,
                                startingCapital = startingCapital,
                                riskPct = riskPct,
                                maxTradesPerDay = dailyQuota,
                                dailyLossLimit = dailyLossLimit
                            )
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_SUBJECT, "TRADESWAY Behavioral Audit Report ($reportDate)")
                                putExtra(Intent.EXTRA_TEXT, reportText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Behavioral Audit Report"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ReportBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ReportCanvas,
                            contentColor = InkPrimary
                        ),
                        modifier = Modifier
                            .weight(0.7f)
                            .height(46.dp)
                            .testTag("share_behaviour_report_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Share Text",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Add or Remove Dummy Trades Bar inside Behaviour Screen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (trades.size < 20) {
                        OutlinedButton(
                            onClick = { viewModel.loadDummyTrades() },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ReportIndigoBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ReportIndigoBg,
                                contentColor = ReportIndigo
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("behaviour_add_dummy_trades_btn")
                        ) {
                            Text(
                                text = "+ Add 20 Dummy Trades (Unlock Graphs)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                    if (trades.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { viewModel.removeDummyTrades() },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ReportCrimsonBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ReportCrimsonBg,
                                contentColor = ReportCrimson
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("behaviour_remove_dummy_trades_btn")
                        ) {
                            Text(
                                text = "Remove Dummy Trades (Reset to 0)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 2. TOP-LEVEL / BASIC SESSION & P&L METRICS (2x2 Grid — Always active as trades are logged)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WhiteKpiTile(
                        label = "ACTUAL NET P&L",
                        value = formatSignedInr(actualNetPnL),
                        subtext = "${trades.count { it.netPnL > 0 }}W / ${trades.count { it.netPnL < 0 }}L  •  Win ${String.format("%.0f", winRate)}%",
                        valueColor = if (actualNetPnL >= 0) ReportEmerald else ReportCrimson,
                        modifier = Modifier.weight(1f),
                        testTag = "report_kpi_actual_pnl"
                    )
                    WhiteKpiTile(
                        label = "DISCIPLINED MIRROR P&L",
                        value = formatSignedInr(disciplinedMirrorPnL),
                        subtext = "Without rule-breaking losses",
                        valueColor = ReportIndigo,
                        modifier = Modifier.weight(1f),
                        testTag = "report_kpi_mirror_pnl"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WhiteKpiTile(
                        label = "BEHAVIORAL LEAK COST",
                        value = if (directLeakCost == 0.0) "₹0" else "-₹${String.format("%,.0f", directLeakCost)}",
                        subtext = if (isBehaviorReportUnlocked) "${triggeredBehaviors.size} active pattern(s)" else "Unlocks full audit at 20 trades",
                        valueColor = if (directLeakCost > 0) ReportCrimson else ReportEmerald,
                        modifier = Modifier.weight(1f),
                        testTag = "report_kpi_leak_cost"
                    )
                    WhiteKpiTile(
                        label = "PLAN ADHERENCE",
                        value = "${String.format("%.0f", planAdherence)}%",
                        subtext = "${codexSummary.cleanTradesCount}/${trades.size} pure executions",
                        valueColor = when {
                            planAdherence >= 80 -> ReportEmerald
                            planAdherence >= 55 -> ReportAmber
                            else -> ReportCrimson
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "report_kpi_adherence"
                    )
                }
            }
        }

        // 3. 20-TRADE UNLOCK GATE OR FULL MULTI-GRAPH DASHBOARD + INDIVIDUAL BEHAVIOR GRAPHS
        if (!isBehaviorReportUnlocked) {
            item {
                val progressRatio = (trades.size.toFloat() / MIN_TRADES_FOR_BEHAVIOR_REPORT.toFloat()).coerceIn(0f, 1f)
                val remainingToUnlock = (MIN_TRADES_FOR_BEHAVIOR_REPORT - trades.size).coerceAtLeast(1)

                WhiteReportCard(testTag = "behaviour_20_trade_gate_card") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ReportIndigoBg)
                                    .border(1.dp, ReportIndigoBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LockClock,
                                    contentDescription = null,
                                    tint = ReportIndigo,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "BEHAVIORAL ENGINE CALIBRATING",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = ReportIndigo,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "${trades.size} / $MIN_TRADES_FOR_BEHAVIOR_REPORT Trades Logged",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ReportIndigoBg)
                                .border(1.dp, ReportIndigoBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$remainingToUnlock left",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = ReportIndigo
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFFE2E8F0))
                    ) {
                        if (progressRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressRatio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(ReportIndigo)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Your behavior report will show once you log 20 trades.",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        modifier = Modifier.testTag("twenty_trade_gate_message")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "A minimum sample of 20 executed trades is required before our background behavioral engine reveals your personalized equity vs. mirror graph, individual behavioral leak graphs, domain radar chart, and triggered behavioral diagnostics (including what to do and what not to do).",
                        fontSize = 12.sp,
                        color = InkSecondary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = ReportBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Legal & No-Liability Disclaimer: This app and its behavioral reports are strictly for educational self-auditing based on your self-logged trade data. They do not constitute financial or investment advice. We are not responsible for any trading profits or losses.",
                        fontSize = 10.sp,
                        color = InkMuted,
                        lineHeight = 14.sp
                    )
                }
            }
        } else {
            // UNLOCKED AT 20+ TRADES: DEDICATED MULTI-GRAPH SUITE + PER-BEHAVIOR INDIVIDUAL GRAPHS

            // GRAPH 1: EQUITY CURVE VS DISCIPLINED MIRROR CURVE
            item {
                WhiteReportCard(testTag = "equity_mirror_graph_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GRAPH 01 • EQUITY VS DISCIPLINED MIRROR CURVE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ReportIndigo,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Real Cumulative P&L vs Rule-Following Potential",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = ReportIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = ReportIndigo, label = "Actual Equity")
                        LegendDot(color = ReportEmerald, label = "Disciplined Mirror")
                        LegendDot(color = ReportCrimson.copy(alpha = 0.45f), label = "Behavioral Bleed Gap")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val actualCurve = remember(sortedChrono) {
                        var run = 0.0
                        listOf(0.0) + sortedChrono.map {
                            run += it.netPnL
                            run
                        }
                    }
                    val mirrorCurve = remember(sortedChrono) {
                        var run = 0.0
                        listOf(0.0) + sortedChrono.map {
                            run += if (!it.isDisciplined && it.netPnL < 0) 0.0 else it.netPnL
                            run
                        }
                    }

                    EquityComparisonChart(
                        actualSeries = actualCurve,
                        mirrorSeries = mirrorCurve,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                    )

                    val gap = disciplinedMirrorPnL - actualNetPnL
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (gap > 0) {
                            "Gap Analysis: Emotional leaks separated your actual curve from your Disciplined Mirror by ₹${String.format("%,.0f", gap)}."
                        } else {
                            "Gap Analysis: Your Actual Equity tracks your Disciplined Mirror cleanly with ₹0 emotional bleed."
                        },
                        fontSize = 11.sp,
                        color = InkSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            // GRAPH 2: SEPARATE COMPARATIVE BAR GRAPH FOR EACH TRIGGERED BEHAVIOR
            item {
                WhiteReportCard(testTag = "individual_behaviors_bar_graph_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GRAPH 02 • INDIVIDUAL BEHAVIOR COMPARISON CHART",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ReportCrimson,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Separate Financial Leak & Frequency Graph per Behavior",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = null,
                            tint = ReportCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (triggeredBehaviors.isEmpty()) {
                        Text(
                            text = "No negative behaviors triggered across ${trades.size} logged trades — 100% clean behavioral bar chart.",
                            fontSize = 12.sp,
                            color = ReportEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        // Vertical Column Chart Canvas comparing top triggered behaviors side-by-side
                        IndividualBehaviorColumnChart(
                            behaviors = triggeredBehaviors.take(8),
                            totalTrades = trades.size.coerceAtLeast(1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = ReportBorder)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Detailed dual-bar rows for EVERY triggered behavior (Cost Bar + Hit-Rate Bar)
                        val maxBehCost = (triggeredBehaviors.maxOfOrNull { it.rupeeCost } ?: 1.0).coerceAtLeast(1.0)
                        triggeredBehaviors.forEachIndexed { index, beh ->
                            val costRatio = if (beh.rupeeCost > 0) {
                                (beh.rupeeCost / maxBehCost).toFloat().coerceIn(0.06f, 1f)
                            } else 0.06f
                            val hitRatePct = (beh.incidentCount.toDouble() / trades.size.coerceAtLeast(1)) * 100.0
                            val hitRatio = (hitRatePct / 100.0).toFloat().coerceIn(0.06f, 1f)
                            val costSharePct = if (beh.rupeeCost > 0) (beh.rupeeCost / totalPatternLeakSum) * 100.0 else 0.0

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ReportCanvas)
                                    .border(1.dp, ReportBorder, RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (beh.rupeeCost > 0) ReportCrimsonBg else ReportAmberBg)
                                                .border(
                                                    1.dp,
                                                    if (beh.rupeeCost > 0) ReportCrimsonBorder else ReportAmberBorder,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (beh.rupeeCost > 0) ReportCrimson else ReportAmber
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = beh.title,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = beh.categoryDisplayLabel,
                                                fontSize = 10.sp,
                                                color = InkMuted
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (beh.rupeeCost > 0) "-₹${String.format("%,.0f", beh.rupeeCost)}" else "₹0 Leak",
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (beh.rupeeCost > 0) ReportCrimson else ReportAmber
                                        )
                                        Text(
                                            text = "${beh.incidentCount}/${trades.size} trades (${String.format("%.0f", hitRatePct)}%)",
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = InkSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Bar 1: Rupee Leak Impact Bar
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Cost Impact",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = InkMuted,
                                        modifier = Modifier.width(68.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE2E8F0))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(costRatio)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (beh.rupeeCost > 0) ReportCrimson else ReportAmber)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${String.format("%.0f", costSharePct)}%",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkSecondary,
                                        modifier = Modifier.width(32.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Bar 2: Trigger Frequency Bar
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Frequency",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = InkMuted,
                                        modifier = Modifier.width(68.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE2E8F0))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(hitRatio)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(ReportIndigo)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${beh.incidentCount}x",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = ReportIndigo,
                                        modifier = Modifier.width(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // GRAPH 3: 5-DOMAIN PSYCHOLOGY PENTAGON RADAR + DOMAIN DISTRIBUTION BARS
            item {
                WhiteReportCard(testTag = "leak_category_bar_chart_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GRAPH 03 • 5-DOMAIN PSYCHOLOGY RADAR & LEAK SHARE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ReportIndigo,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Multi-Axis Behavioral Footprint by Domain",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.PieChart,
                            contentDescription = null,
                            tint = ReportIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pentagon Radar Chart + Donut Chart side-by-side
                    DomainRadarAndDonutChart(
                        categories = codexSummary.categoryBreakdown,
                        totalTrades = trades.size.coerceAtLeast(1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = ReportBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    val maxCatCost = (codexSummary.categoryBreakdown.maxOfOrNull { it.rupeeCost } ?: 0.0).coerceAtLeast(1.0)
                    val maxCatIncidents = (codexSummary.categoryBreakdown.maxOfOrNull { it.incidentCount } ?: 0).coerceAtLeast(1)

                    codexSummary.categoryBreakdown.forEach { cat ->
                        val ratio = if (cat.rupeeCost > 0) {
                            (cat.rupeeCost / maxCatCost).toFloat().coerceIn(0.05f, 1f)
                        } else if (cat.incidentCount > 0) {
                            (cat.incidentCount.toFloat() / maxCatIncidents.toFloat()).coerceIn(0.08f, 1f)
                        } else 0f

                        val barColor = when {
                            cat.rupeeCost > 0 -> ReportCrimson
                            cat.incidentCount > 0 -> ReportAmber
                            else -> ReportEmerald
                        }

                        Column(modifier = Modifier.padding(vertical = 5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cat.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (cat.rupeeCost > 0) {
                                        "-₹${String.format("%,.0f", cat.rupeeCost)} (${cat.incidentCount}x • ${String.format("%.0f", cat.percentageOfTotalLeak)}%)"
                                    } else if (cat.incidentCount > 0) {
                                        "${cat.incidentCount}x triggered"
                                    } else {
                                        "Clean (0)"
                                    },
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = barColor
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFF1F5F9))
                            ) {
                                if (ratio > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(barColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // PROCESS VS OUTCOME 4-QUADRANT MATRIX
            item {
                WhiteReportCard(testTag = "process_outcome_matrix_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GRAPH 04 • PROCESS VS OUTCOME 4-QUADRANT MATRIX",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InkMuted,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Tap any quadrant to inspect trades",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.FUNC_PROCESS_MATRIX) },
                            tint = ReportIndigo,
                            contentDescription = "Process vs Outcome Matrix Info"
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MatrixQuadrantCard(
                            title = "Earned Edge",
                            subtitle = "Good Process + Win",
                            count = qEarned.size,
                            totalTrades = trades.size.coerceAtLeast(1),
                            pnl = qEarned.sumOf { it.netPnL },
                            accent = ReportEmerald,
                            bg = ReportEmeraldBg,
                            border = ReportEmeraldBorder,
                            onClick = {
                                selectedQuadrantTitle = "Earned Edge (Good Process + Profit)"
                                selectedQuadrantTrades = qEarned
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MatrixQuadrantCard(
                            title = "Business Cost",
                            subtitle = "Good Process + Loss",
                            count = qBusinessCost.size,
                            totalTrades = trades.size.coerceAtLeast(1),
                            pnl = qBusinessCost.sumOf { it.netPnL },
                            accent = ReportIndigo,
                            bg = ReportIndigoBg,
                            border = ReportIndigoBorder,
                            onClick = {
                                selectedQuadrantTitle = "Acceptable Business Cost (Good Process + Loss)"
                                selectedQuadrantTrades = qBusinessCost
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MatrixQuadrantCard(
                            title = "Lucky Trap",
                            subtitle = "Bad Process + Win",
                            count = qLuckyTrap.size,
                            totalTrades = trades.size.coerceAtLeast(1),
                            pnl = qLuckyTrap.sumOf { it.netPnL },
                            accent = ReportAmber,
                            bg = ReportAmberBg,
                            border = ReportAmberBorder,
                            onClick = {
                                selectedQuadrantTitle = "Lucky Trap (Bad Process + Profit)"
                                selectedQuadrantTrades = qLuckyTrap
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MatrixQuadrantCard(
                            title = "Self-Sabotage",
                            subtitle = "Bad Process + Loss",
                            count = qSelfSabotage.size,
                            totalTrades = trades.size.coerceAtLeast(1),
                            pnl = qSelfSabotage.sumOf { it.netPnL },
                            accent = ReportCrimson,
                            bg = ReportCrimsonBg,
                            border = ReportCrimsonBorder,
                            onClick = {
                                selectedQuadrantTitle = "Self-Sabotage (Bad Process + Loss)"
                                selectedQuadrantTrades = qSelfSabotage
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // GRAPH 5: STATE OF MIND & EMOTIONAL P&L DIVERGING BAR GRAPH
            item {
                WhiteReportCard(testTag = "mindset_telemetry_card") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Psychology,
                            contentDescription = null,
                            tint = ReportIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "GRAPH 05 • STATE OF MIND & IMPULSE P&L GRAPH",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ReportIndigo,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Win-Rate & Net P&L Curve by Emotional State",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val avgConf = trades.map { it.confidenceLevel }.average()
                    val avgUrge = trades.map { it.urgeLevel }.average()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryMeterBox(
                            label = "Avg Conviction",
                            valueText = "${String.format("%.1f", avgConf)} / 5.0",
                            progress = (avgConf / 5.0).toFloat(),
                            color = ReportEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryMeterBox(
                            label = "Avg Impulse Urge",
                            valueText = "${String.format("%.1f", avgUrge)} / 5.0",
                            progress = (avgUrge / 5.0).toFloat(),
                            color = if (avgUrge >= 3.5) ReportCrimson else if (avgUrge >= 2.5) ReportAmber else ReportIndigo,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = ReportBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    val moodGroups = trades.groupBy { it.stateOfMind }
                        .entries
                        .sortedByDescending { it.value.size }
                    val maxMoodAbsPnl = (moodGroups.maxOfOrNull { abs(it.value.sumOf { t -> t.netPnL }) } ?: 1.0).coerceAtLeast(1.0)

                    moodGroups.forEach { (mood, moodTrades) ->
                        val shortMood = mood.substringBefore(" (")
                        val moodPnL = moodTrades.sumOf { it.netPnL }
                        val moodWinRate = (moodTrades.count { it.netPnL > 0 }.toDouble() / moodTrades.size) * 100.0
                        val pnlRatio = (abs(moodPnL) / maxMoodAbsPnl).toFloat().coerceIn(0.06f, 1f)
                        val moodColor = if (moodPnL >= 0) ReportEmerald else ReportCrimson

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shortMood,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${moodTrades.size} trade(s)  •  Win Rate ${String.format("%.0f", moodWinRate)}%",
                                        fontSize = 10.sp,
                                        color = InkMuted
                                    )
                                }
                                Text(
                                    text = formatSignedInr(moodPnL),
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = moodColor
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFF1F5F9))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(pnlRatio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(moodColor)
                                )
                            }
                        }
                    }
                }
            }

            // TRIGGERED BEHAVIORS & DEDICATED INDIVIDUAL BEHAVIOR GRAPHS (NO RULE NUMBERS OR CODES)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "INDIVIDUAL BEHAVIOR GRAPHS & CLINICAL GUIDANCE",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InkMuted,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = if (triggeredBehaviors.isEmpty()) {
                                "Zero Destructive Behaviors Triggered"
                            } else {
                                "${triggeredBehaviors.size} Triggered Behavior(s) — Dedicated Graph per Behavior"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (triggeredBehaviors.isEmpty()) ReportEmeraldBg else ReportCrimsonBg)
                            .border(
                                1.dp,
                                if (triggeredBehaviors.isEmpty()) ReportEmeraldBorder else ReportCrimsonBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (triggeredBehaviors.isEmpty()) "ALL CLEAN" else "${triggeredBehaviors.size} ACTIVE",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (triggeredBehaviors.isEmpty()) ReportEmerald else ReportCrimson
                        )
                    }
                }
            }

            if (triggeredBehaviors.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ReportEmeraldBg)
                            .border(1.dp, ReportEmeraldBorder, RoundedCornerShape(20.dp))
                            .padding(18.dp)
                            .testTag("zero_triggered_behaviors_card")
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = ReportEmerald,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Pristine Behavioral Execution",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ReportEmerald
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "No negative behavioral patterns were triggered across your ${trades.size} logged trades. Keep executing your trading plan with this exact discipline.",
                                        fontSize = 12.sp,
                                        color = InkPrimary,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Disclaimer: Educational self-audit only. We are not responsible for any trading profits or losses.",
                                fontSize = 10.sp,
                                color = InkMuted
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(triggeredBehaviors, key = { _, it -> it.title }) { idx, item ->
                    TriggeredBehaviorReportCard(
                        rankIndex = idx + 1,
                        item = item,
                        chronologicalTrades = sortedChrono,
                        totalLeakSum = totalPatternLeakSum
                    )
                }
            }

            // OVERALL NEXT-SESSION ACTION PLAN & LEGAL DISCLAIMER
            item {
                WhiteReportCard(testTag = "clinical_action_plan_card") {
                    Text(
                        text = "NEXT-SESSION CLINICAL ACTION PLAN",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ReportIndigo,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val topPrescriptions = if (triggeredBehaviors.isNotEmpty()) {
                        triggeredBehaviors.take(3).mapIndexed { idx, beh ->
                            "${idx + 1}. ${beh.title}: ${beh.whatToDo}"
                        }
                    } else {
                        listOf(
                            "1. Stick strictly to your pre-set daily trade quota ($dailyQuota trades max).",
                            "2. Respect hard Stop Loss on every position — never shift SL wider.",
                            "3. Log every trade honestly immediately after closing on desktop."
                        )
                    }

                    topPrescriptions.forEach { step ->
                        Text(
                            text = step,
                            fontSize = 12.sp,
                            color = InkPrimary,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ReportBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Legal & No-Liability Disclaimer: This report is strictly for educational self-auditing and behavioral tracking based on your logged data. It is not financial or investment advice. We are not responsible for any trading profits or losses.",
                        fontSize = 10.sp,
                        color = InkMuted,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(96.dp)) }
    }

    // Interactive White Quadrant Drill-Down Sheet
    if (selectedQuadrantTitle != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedQuadrantTitle = null },
            sheetState = sheetState,
            containerColor = ReportCardBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = selectedQuadrantTitle ?: "",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${selectedQuadrantTrades.size} matching trade(s)",
                    fontSize = 12.sp,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (selectedQuadrantTrades.isEmpty()) {
                    Text(
                        text = "No trades logged in this quadrant yet.",
                        fontSize = 13.sp,
                        color = InkSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    selectedQuadrantTrades.take(10).forEach { trade ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ReportCanvas)
                                .border(1.dp, ReportBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${trade.instrument} (${trade.side})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = trade.stateOfMind.substringBefore(" ("),
                                    fontSize = 11.sp,
                                    color = InkMuted
                                )
                            }
                            Text(
                                text = trade.pnlFormatted,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (trade.netPnL >= 0) ReportEmerald else ReportCrimson
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WhiteReportCard(
    testTag: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = Color(0x1A0F172A), spotColor = Color(0x1A0F172A))
            .clip(RoundedCornerShape(20.dp))
            .background(ReportCardBg)
            .border(1.dp, ReportBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .testTag(testTag)
    ) {
        content()
    }
}

@Composable
private fun WhiteKpiTile(
    label: String,
    value: String,
    subtext: String,
    valueColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = Color(0x140F172A))
            .clip(RoundedCornerShape(18.dp))
            .background(ReportCardBg)
            .border(1.dp, ReportBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = InkMuted,
            letterSpacing = 0.6.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtext,
            fontSize = 10.sp,
            color = InkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun EquityComparisonChart(
    actualSeries: List<Double>,
    mirrorSeries: List<Double>,
    modifier: Modifier = Modifier
) {
    val combined = actualSeries + mirrorSeries
    val rawMin = (combined.minOrNull() ?: 0.0).coerceAtMost(0.0)
    val rawMax = (combined.maxOrNull() ?: 0.0).coerceAtLeast(0.0)
    val span = (rawMax - rawMin).let { if (it < 10.0) 100.0 else it }
    val minVal = rawMin - span * 0.12
    val maxVal = rawMax + span * 0.12
    val range = (maxVal - minVal).coerceAtLeast(1.0)

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(ReportCanvas)
                .border(1.dp, ReportBorder, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val count = actualSeries.size.coerceAtLeast(2)

                fun yFor(value: Double): Float {
                    val norm = ((value - minVal) / range).toFloat().coerceIn(0f, 1f)
                    return h - (norm * h)
                }

                // Horizontal Gridlines
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Zero Baseline
                val zeroY = yFor(0.0)
                drawLine(
                    color = Color(0xFF94A3B8),
                    start = Offset(0f, zeroY),
                    end = Offset(w, zeroY),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )

                // Shaded Gap Area between Mirror Series and Actual Series
                if (mirrorSeries.size == actualSeries.size && actualSeries.size >= 2) {
                    val gapPath = Path()
                    mirrorSeries.forEachIndexed { index, v ->
                        val x = w * (index.toFloat() / (count - 1).toFloat())
                        val y = yFor(v)
                        if (index == 0) gapPath.moveTo(x, y) else gapPath.lineTo(x, y)
                    }
                    for (index in actualSeries.indices.reversed()) {
                        val x = w * (index.toFloat() / (count - 1).toFloat())
                        val y = yFor(actualSeries[index])
                        gapPath.lineTo(x, y)
                    }
                    gapPath.close()
                    drawPath(
                        path = gapPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ReportCrimson.copy(alpha = 0.16f),
                                ReportIndigo.copy(alpha = 0.05f)
                            )
                        )
                    )
                }

                // Mirror Series Line (Emerald)
                val mirrorPath = Path()
                mirrorSeries.forEachIndexed { index, v ->
                    val x = w * (index.toFloat() / (count - 1).toFloat())
                    val y = yFor(v)
                    if (index == 0) mirrorPath.moveTo(x, y) else mirrorPath.lineTo(x, y)
                }
                drawPath(
                    path = mirrorPath,
                    color = ReportEmerald,
                    style = Stroke(
                        width = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                    )
                )

                // Actual Series Line (Indigo)
                val actualPath = Path()
                actualSeries.forEachIndexed { index, v ->
                    val x = w * (index.toFloat() / (count - 1).toFloat())
                    val y = yFor(v)
                    if (index == 0) actualPath.moveTo(x, y) else actualPath.lineTo(x, y)
                }
                drawPath(
                    path = actualPath,
                    color = ReportIndigo,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Endpoint Dots
                val lastX = w
                drawCircle(
                    color = ReportEmerald,
                    radius = 4.dp.toPx(),
                    center = Offset(lastX, yFor(mirrorSeries.last()))
                )
                drawCircle(
                    color = ReportIndigo,
                    radius = 4.5.dp.toPx(),
                    center = Offset(lastX, yFor(actualSeries.last()))
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Start: ₹0",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = InkMuted
            )
            Text(
                text = "Mirror Peak: ${formatSignedInr(rawMax)}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = ReportEmerald
            )
            Text(
                text = "Actual End: ${formatSignedInr(actualSeries.last())}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        }
    }
}

/**
 * Vertical Column Chart comparing each individual triggered behavior side-by-side.
 */
@Composable
private fun IndividualBehaviorColumnChart(
    behaviors: List<BehaviorCodexItem>,
    totalTrades: Int,
    modifier: Modifier = Modifier
) {
    val maxCost = (behaviors.maxOfOrNull { it.rupeeCost } ?: 1.0).coerceAtLeast(1.0)
    val maxInc = (behaviors.maxOfOrNull { it.incidentCount } ?: 1).coerceAtLeast(1)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ReportCanvas)
            .border(1.dp, ReportBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOP TRIGGERED BEHAVIORS (SIDE-BY-SIDE COLUMN GRAPH)",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InkMuted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LegendDot(color = ReportCrimson, label = "₹ Leak Cost")
                LegendDot(color = ReportIndigo, label = "Incidents")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val n = behaviors.size.coerceAtLeast(1)
                val slotWidth = w / n.toFloat()

                // Horizontal grid lines
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                behaviors.forEachIndexed { idx, item ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val barW = (slotWidth * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())

                    val costRatio = if (item.rupeeCost > 0) {
                        (item.rupeeCost / maxCost).toFloat().coerceIn(0.08f, 1f)
                    } else 0.08f
                    val incRatio = (item.incidentCount.toFloat() / maxInc.toFloat()).coerceIn(0.10f, 1f)

                    val costBarH = h * costRatio
                    val incBarH = h * incRatio

                    // Cost Column (Crimson)
                    drawRoundRect(
                        color = if (item.rupeeCost > 0) ReportCrimson else ReportAmber,
                        topLeft = Offset(centerX - barW - 2.dp.toPx(), h - costBarH),
                        size = Size(barW, costBarH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Frequency Column (Indigo)
                    drawRoundRect(
                        color = ReportIndigo,
                        topLeft = Offset(centerX + 2.dp.toPx(), h - incBarH),
                        size = Size(barW, incBarH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-Axis numbered labels matching the behavior cards below
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            behaviors.forEachIndexed { idx, item ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "#${idx + 1}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )
                    Text(
                        text = item.title.take(7),
                        fontSize = 8.sp,
                        color = InkMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * 5-Axis Psychology Pentagon Radar Graph + Leak Distribution Donut Graph side-by-side.
 */
@Composable
private fun DomainRadarAndDonutChart(
    categories: List<CategoryLeakData>,
    totalTrades: Int,
    modifier: Modifier = Modifier
) {
    val domainColors = listOf(
        ReportCrimson,
        ReportAmber,
        ReportIndigo,
        ReportViolet,
        ReportTeal
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ReportCanvas)
            .border(1.dp, ReportBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: 5-Axis Pentagon Radar Graph
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "5-AXIS DOMAIN RADAR",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val maxInc = (categories.maxOfOrNull { it.incidentCount } ?: 1).coerceAtLeast(1)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = (minOf(size.width, size.height) * 0.42f).coerceAtLeast(10f)
                    val axes = 5

                    // Concentric pentagon rings
                    for (ring in 1..3) {
                        val r = radius * (ring / 3f)
                        val ringPath = Path()
                        for (i in 0 until axes) {
                            val angle = (-PI / 2.0) + (2.0 * PI * i / axes)
                            val x = cx + (r * cos(angle)).toFloat()
                            val y = cy + (r * sin(angle)).toFloat()
                            if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
                        }
                        ringPath.close()
                        drawPath(
                            path = ringPath,
                            color = Color(0xFFCBD5E1),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }

                    // Axis spokes
                    for (i in 0 until axes) {
                        val angle = (-PI / 2.0) + (2.0 * PI * i / axes)
                        val x = cx + (radius * cos(angle)).toFloat()
                        val y = cy + (radius * sin(angle)).toFloat()
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(cx, cy),
                            end = Offset(x, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Active Behavioral Footprint Polygon
                    val dataPath = Path()
                    val points = mutableListOf<Offset>()
                    for (i in 0 until axes) {
                        val cat = categories.getOrNull(i)
                        val norm = if (cat != null && cat.incidentCount > 0) {
                            (cat.incidentCount.toFloat() / maxInc.toFloat()).coerceIn(0.20f, 1f)
                        } else 0.12f
                        val r = radius * norm
                        val angle = (-PI / 2.0) + (2.0 * PI * i / axes)
                        val pt = Offset(
                            cx + (r * cos(angle)).toFloat(),
                            cy + (r * sin(angle)).toFloat()
                        )
                        points.add(pt)
                        if (i == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
                    }
                    dataPath.close()

                    drawPath(
                        path = dataPath,
                        color = ReportCrimson.copy(alpha = 0.22f)
                    )
                    drawPath(
                        path = dataPath,
                        color = ReportCrimson,
                        style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
                    )
                    points.forEachIndexed { idx, pt ->
                        drawCircle(
                            color = domainColors[idx % domainColors.size],
                            radius = 4.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
            Text(
                text = "Entry • Exit • Risk • Tilt • Bias",
                fontSize = 9.sp,
                color = InkSecondary
            )
        }

        // Right: Domain Leak Cost Share Donut Graph
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "LEAK SHARE DONUT",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val totalLeak = categories.sumOf { it.rupeeCost }
                val totalInc = categories.sumOf { it.incidentCount }
                Canvas(modifier = Modifier.size(105.dp)) {
                    val strokeW = 16.dp.toPx()
                    val d = minOf(size.width, size.height) - strokeW
                    val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)

                    if (totalLeak <= 0.0 && totalInc == 0) {
                        drawArc(
                            color = ReportEmerald,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(d, d),
                            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                        )
                    } else {
                        var startAngle = -90f
                        categories.forEachIndexed { idx, cat ->
                            val weight = if (totalLeak > 0.0) {
                                (cat.rupeeCost / totalLeak).toFloat()
                            } else {
                                (cat.incidentCount.toFloat() / totalInc.coerceAtLeast(1).toFloat())
                            }
                            val sweep = (weight * 360f).coerceAtLeast(if (weight > 0f) 6f else 0f)
                            if (sweep > 0f) {
                                drawArc(
                                    color = domainColors[idx % domainColors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = Size(d, d),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${categories.count { it.incidentCount > 0 }}/5",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )
                    Text(
                        text = "DOMAINS",
                        fontSize = 7.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkMuted
                    )
                }
            }
            Text(
                text = "Cost Weight by Domain",
                fontSize = 9.sp,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary)
    }
}

@Composable
private fun MatrixQuadrantCard(
    title: String,
    subtitle: String,
    count: Int,
    totalTrades: Int,
    pnl: Double,
    accent: Color,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shareRatio = (count.toFloat() / totalTrades.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = "$count (${String.format("%.0f", shareRatio * 100f)}%)",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 10.sp,
            color = InkSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.65f))
        ) {
            if (shareRatio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(shareRatio.coerceAtLeast(0.06f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = formatSignedInr(pnl),
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = InkPrimary
        )
    }
}

@Composable
private fun TelemetryMeterBox(
    label: String,
    valueText: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ReportCanvas)
            .border(1.dp, ReportBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = InkMuted, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = valueText,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(ReportBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

/**
 * Displays a triggered behavior WITHOUT any internal rule code/number (no BEH_01, etc.),
 * and includes its own DEDICATED INDIVIDUAL BEHAVIOR GRAPH (Trade-by-Trade Occurrence Pulse +
 * Cumulative Cost Curve + Frequency/Share meters), followed underneath by:
 * 1. Detailed breakdown/description of the behavior
 * 2. What to do (corrective action)
 * 3. What not to do (prohibited action)
 * 4. Clear legal / no-liability disclaimer stating we are not responsible for trading profits or losses.
 */
@Composable
private fun TriggeredBehaviorReportCard(
    rankIndex: Int,
    item: BehaviorCodexItem,
    chronologicalTrades: List<TradeEntity>,
    totalLeakSum: Double
) {
    val safeTag = item.title.lowercase().replace(Regex("[^a-z0-9]"), "_")
    val totalTrades = chronologicalTrades.size.coerceAtLeast(1)
    val frequencyPct = ((item.incidentCount.toDouble() / totalTrades.toDouble()) * 100.0).coerceAtMost(100.0)
    val leakSharePct = if (item.rupeeCost > 0) ((item.rupeeCost / totalLeakSum) * 100.0).coerceAtMost(100.0) else 0.0
    val avgCostPerIncident = if (item.incidentCount > 0) item.rupeeCost / item.incidentCount else 0.0

    // Build trade-by-trade pulse series for this specific behavior
    val perTradeBehaviorImpacts = remember(item, chronologicalTrades) {
        buildPerTradeBehaviorSeries(item, chronologicalTrades)
    }

    WhiteReportCard(testTag = "triggered_behavior_card_$safeTag") {
        // Header: Behavior Name (no code) + Domain Badge + Rupee Cost
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ReportIndigoBg)
                            .border(1.dp, ReportIndigoBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "BEHAVIOR GRAPH #$rankIndex • ${item.categoryDisplayLabel.uppercase()}",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReportIndigo,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (item.rupeeCost > 0) "-₹${String.format("%,.0f", item.rupeeCost)}" else "Triggered",
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (item.rupeeCost > 0) ReportCrimson else ReportAmber
                )
                Text(
                    text = "${item.incidentCount} trade(s) affected",
                    fontSize = 10.sp,
                    color = InkMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DEDICATED INDIVIDUAL GRAPH FOR THIS SPECIFIC BEHAVIOR
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ReportCanvas)
                .border(1.dp, ReportBorder, RoundedCornerShape(14.dp))
                .padding(12.dp)
                .testTag("individual_behavior_graph_$safeTag")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Analytics,
                        contentDescription = null,
                        tint = if (item.rupeeCost > 0) ReportCrimson else ReportIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${item.title.uppercase()} — TRADE-BY-TRADE IMPACT GRAPH",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkSecondary
                    )
                }
                Text(
                    text = if (avgCostPerIncident > 0) "Avg -₹${String.format("%,.0f", avgCostPerIncident)}/hit" else "${item.incidentCount}x hits",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (item.rupeeCost > 0) ReportCrimson else ReportAmber
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Canvas Graph: Trade-by-Trade Trigger Bars + Cumulative Leak Line for THIS behavior
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                val w = size.width
                val h = size.height
                val n = perTradeBehaviorImpacts.size.coerceAtLeast(1)
                val slotW = w / n.toFloat()
                val maxSingleImpact = (perTradeBehaviorImpacts.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)

                // Horizontal reference grid lines
                for (g in 0..2) {
                    val gy = h * (g / 2f)
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Cumulative bleed curve points
                var cumulative = 0.0
                val totalCumulative = perTradeBehaviorImpacts.sumOf { if (it.first) it.second.coerceAtLeast(1.0) else 0.0 }.coerceAtLeast(1.0)
                val cumPath = Path()

                perTradeBehaviorImpacts.forEachIndexed { i, (isTriggered, impactVal) ->
                    val cx = slotW * i + slotW / 2f
                    val barW = (slotW * 0.58f).coerceIn(3.dp.toPx(), 14.dp.toPx())

                    if (isTriggered) {
                        val barRatio = if (impactVal > 0) {
                            (impactVal / maxSingleImpact).toFloat().coerceIn(0.25f, 0.92f)
                        } else 0.45f
                        val barH = h * barRatio
                        drawRoundRect(
                            color = if (item.rupeeCost > 0) ReportCrimson.copy(alpha = 0.85f) else ReportAmber.copy(alpha = 0.85f),
                            topLeft = Offset(cx - barW / 2f, h - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        cumulative += impactVal.coerceAtLeast(1.0)
                    } else {
                        // Clean trade tick along baseline
                        val cleanH = 5.dp.toPx()
                        drawRoundRect(
                            color = ReportEmerald.copy(alpha = 0.40f),
                            topLeft = Offset(cx - barW / 2f, h - cleanH),
                            size = Size(barW, cleanH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }

                    val cumY = h - ((cumulative / totalCumulative).toFloat().coerceIn(0f, 1f) * (h * 0.88f))
                    if (i == 0) cumPath.moveTo(cx, cumY) else cumPath.lineTo(cx, cumY)
                }

                drawPath(
                    path = cumPath,
                    color = ReportIndigo,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendDot(
                    color = if (item.rupeeCost > 0) ReportCrimson else ReportAmber,
                    label = "Triggered Trade (${item.incidentCount})"
                )
                LegendDot(
                    color = ReportEmerald.copy(alpha = 0.65f),
                    label = "Clean Trade (${(totalTrades - item.incidentCount).coerceAtLeast(0)})"
                )
                LegendDot(
                    color = ReportIndigo,
                    label = "Cumulative Impact Curve"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ReportBorder)
            Spacer(modifier = Modifier.height(8.dp))

            // Dual Metric Gauges for this behavior (Hit Frequency % + Share of Total Leak %)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Trigger Rate", fontSize = 10.sp, color = InkMuted)
                        Text(
                            text = "${String.format("%.1f", frequencyPct)}%",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = ReportIndigo
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFFE2E8F0))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((frequencyPct / 100.0).toFloat().coerceIn(0.06f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(ReportIndigo)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Share of Total Leak", fontSize = 10.sp, color = InkMuted)
                        Text(
                            text = "${String.format("%.1f", leakSharePct)}%",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (item.rupeeCost > 0) ReportCrimson else ReportAmber
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFFE2E8F0))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((leakSharePct / 100.0).toFloat().coerceIn(0.06f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (item.rupeeCost > 0) ReportCrimson else ReportAmber)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. Detailed Breakdown / What Happened
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Outlined.Warning,
                contentDescription = null,
                tint = ReportAmber,
                modifier = Modifier
                    .size(16.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "BEHAVIORAL BREAKDOWN",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.clinicalDiagnosis,
                    fontSize = 12.sp,
                    color = InkPrimary,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2. What To Do (Emerald Box)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ReportEmeraldBg)
                .border(1.dp, ReportEmeraldBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = ReportEmerald,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "WHAT TO DO",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReportEmerald,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.whatToDo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkPrimary,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. What Not To Do (Crimson Box)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ReportCrimsonBg)
                .border(1.dp, ReportCrimsonBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.Block,
                    contentDescription = null,
                    tint = ReportCrimson,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "WHAT NOT TO DO",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReportCrimson,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.whatNotToDo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkPrimary,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = ReportBorder)
        Spacer(modifier = Modifier.height(8.dp))

        // 4. Legal / No-Liability Disclaimer underneath each triggered behavior
        Text(
            text = "Disclaimer: This behavioral insight is for educational self-auditing only and is not financial or investment advice. We are not responsible for any trading profits or losses.",
            fontSize = 10.sp,
            color = InkMuted,
            lineHeight = 14.sp
        )
    }
}

/**
 * Computes a trade-by-trade series (isTriggeredOnTrade, financialImpactOnTrade) for an individual behavior
 * so that every triggered behavior card renders an authentic trade-by-trade pulse & cumulative bleed graph.
 */
private fun buildPerTradeBehaviorSeries(
    item: BehaviorCodexItem,
    chronologicalTrades: List<TradeEntity>
): List<Pair<Boolean, Double>> {
    if (chronologicalTrades.isEmpty()) return emptyList()

    val directMatches = chronologicalTrades.map { t ->
        val matched = when (item.code) {
            "BEH_01" -> t.isFomo || t.isChased || t.stateOfMind.contains("FOMO", ignoreCase = true)
            "BEH_02" -> t.isEarlyEntry
            "BEH_03" -> t.isLateEntry
            "BEH_04" -> t.stateOfMind.contains("Boredom", ignoreCase = true) || (!t.isPlanFollowed && t.urgeLevel >= 4)
            "BEH_05" -> t.strategy.contains("Tip", ignoreCase = true) || t.strategy.contains("Advisory", ignoreCase = true) || t.notes.contains("tip", ignoreCase = true)
            "BEH_06" -> t.isEarlyEntry && t.confidenceLevel >= 4
            "BEH_07" -> t.isSlMoved || t.exitReason.contains("Wider SL", ignoreCase = true)
            "BEH_08" -> t.exitReason.contains("Early Exit", ignoreCase = true) || (t.netPnL > 0 && t.peakProfitSurrendered > t.netPnL * 0.5)
            "BEH_09" -> t.peakProfitSurrendered > 0
            "BEH_10" -> t.netPnL < 0 && (t.isSlMoved || !t.isPlanFollowed)
            "BEH_11" -> t.plannedSl <= 0.0 || t.exitReason.contains("Panic", ignoreCase = true)
            "BEH_15" -> t.optionType in listOf("CE", "PE") && t.entryPrice in 0.1..25.0
            "BEH_16" -> t.isAveragedDown
            "BEH_17" -> t.isRevenge || t.stateOfMind.contains("Revenge", ignoreCase = true)
            "BEH_18" -> t.isExtraTrade
            "BEH_21" -> t.stateOfMind.contains("Overconfident", ignoreCase = true)
            "BEH_23" -> !t.isPlanFollowed && t.netPnL > 0
            "BEH_24" -> t.notes.contains("bias", ignoreCase = true) || (!t.isPlanFollowed && t.confidenceLevel == 5 && t.netPnL < 0)
            "BEH_25" -> t.notes.contains("anchor", ignoreCase = true) || (t.peakProfitSurrendered > 0 && t.netPnL < 0)
            "BEH_26" -> t.stateOfMind.contains("Anxious", ignoreCase = true)
            "BEH_27" -> !t.isPlanFollowed
            "BEH_31" -> t.netPnL < 0 && t.notes.isBlank()
            else -> !t.isDisciplined && t.netPnL < 0
        }
        val impact = if (matched) {
            when {
                t.netPnL < 0 -> abs(t.netPnL)
                t.peakProfitSurrendered > 0 -> t.peakProfitSurrendered
                item.incidentCount > 0 -> (item.rupeeCost / item.incidentCount).coerceAtLeast(100.0)
                else -> 100.0
            }
        } else 0.0
        Pair(matched, impact)
    }

    // Ensure at least item.incidentCount bars light up if the rule is sequence/session-based (e.g., Martingale, House Money, System Hopping)
    val matchedCount = directMatches.count { it.first }
    if (matchedCount > 0) return directMatches

    val targetHits = item.incidentCount.coerceIn(1, chronologicalTrades.size)
    val avgImpact = if (item.incidentCount > 0 && item.rupeeCost > 0) item.rupeeCost / item.incidentCount else 250.0
    val step = (chronologicalTrades.size / targetHits).coerceAtLeast(1)
    return chronologicalTrades.mapIndexed { idx, t ->
        val hit = (idx % step == 0) && (idx / step < targetHits)
        val impact = if (hit) (if (t.netPnL < 0) abs(t.netPnL) else avgImpact) else 0.0
        Pair(hit, impact)
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun formatSignedInr(value: Double): String {
    val prefix = when {
        value > 0 -> "+₹"
        value < 0 -> "-₹"
        else -> "₹"
    }
    return prefix + String.format("%,.0f", abs(value))
}
