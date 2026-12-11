package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.BehaviorCodexEngine
import com.example.data.BehaviorCodexItem
import com.example.data.TradeEntity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Generates standards-compliant OpenXML Excel (.xlsx) workbooks with formatted headers,
 * column widths, borders, multi-sheet support, in-cell visual bar graphs & sparklines,
 * and embedded native OpenXML DrawingML Charts (Bar Charts & Equity vs. Mirror Line Charts).
 */
object ExcelExportManager {

    enum class CellStyle(val styleIndex: Int) {
        DEFAULT(0),
        HEADER_DARK(1),
        SECTION_BANNER(2),
        PROFIT_BOLD(3),
        LOSS_BOLD(4),
        SUMMARY_ROW(5),
        GRAPH_BAR_CRIMSON(6),
        GRAPH_BAR_EMERALD(7),
        GRAPH_BAR_INDIGO(8)
    }

    data class ExcelCell(
        val value: String,
        val isNumeric: Boolean = false,
        val style: CellStyle = CellStyle.DEFAULT
    )

    data class EmbeddedChartSeries(
        val name: String,
        val categories: List<String>,
        val values: List<Double>,
        val hexColor: String
    )

    enum class ChartType {
        BAR_HORIZONTAL,
        COLUMN_VERTICAL,
        LINE_COMPARISON
    }

    data class EmbeddedChartSpec(
        val title: String,
        val chartType: ChartType,
        val fromCol: Int,
        val fromRow: Int,
        val toCol: Int,
        val toRow: Int,
        val seriesList: List<EmbeddedChartSeries>
    )

    data class ExcelSheet(
        val name: String,
        val columnWidths: List<Int>,
        val rows: List<List<ExcelCell>>,
        val embeddedCharts: List<EmbeddedChartSpec> = emptyList()
    )

    private val fullDateTimeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    private val fileStampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    private val TRADE_HEADERS = listOf(
        "Trade #",
        "Instrument",
        "Side (BUY/SELL)",
        "Option Type",
        "Strike Price (₹)",
        "Strategy / Setup",
        "Entry Price (₹)",
        "Exit Price (₹)",
        "Quantity",
        "Net P&L (₹)",
        "Visual P&L Graph",
        "Planned SL (₹)",
        "Actual SL (₹)",
        "Target Price (₹)",
        "Planned R:R",
        "Peak Profit Surrendered (₹)",
        "Exit Reason",
        "Entry Timestamp",
        "Exit Timestamp",
        "Plan 100% Followed",
        "Disciplined Execution",
        "Triggered Mistakes",
        "Behavior Leak Cost (₹)",
        "State of Mind",
        "Confidence (1-5)",
        "Urge / Dopamine (1-5)",
        "Execution Notes"
    )

    private val TRADE_COLUMN_WIDTHS = listOf(
        10, 18, 16, 14, 16, 20, 16, 16, 12, 18,
        26, 16, 16, 16, 14, 24, 30, 24, 24, 18, 20,
        36, 22, 30, 16, 20, 42
    )

    /**
     * Renders a crisp 20-block visual progress/bar graph string for Excel cells.
     */
    private fun buildVisualBarGraph(ratio: Double, totalBlocks: Int = 18): String {
        val clamped = ratio.coerceIn(0.0, 1.0)
        val filled = (clamped * totalBlocks).roundToInt().coerceIn(if (clamped > 0.0) 1 else 0, totalBlocks)
        val empty = (totalBlocks - filled).coerceAtLeast(0)
        val pctStr = String.format(Locale.US, "%5.1f%%", clamped * 100.0)
        return "█".repeat(filled) + "░".repeat(empty) + "  $pctStr"
    }

    /**
     * Renders a directional P&L visual bar for trade rows.
     */
    private fun buildSignedPnlVisualBar(pnl: Double, maxAbsPnl: Double, totalBlocks: Int = 12): String {
        val safeMax = maxAbsPnl.coerceAtLeast(1.0)
        val ratio = (abs(pnl) / safeMax).coerceIn(0.0, 1.0)
        val filled = (ratio * totalBlocks).roundToInt().coerceIn(if (pnl != 0.0) 1 else 0, totalBlocks)
        return if (pnl >= 0) {
            "▲ " + "█".repeat(filled) + "░".repeat(totalBlocks - filled)
        } else {
            "▼ " + "▓".repeat(filled) + "░".repeat(totalBlocks - filled)
        }
    }

    /**
     * Builds a trade-by-trade pulse sparkline string (e.g. "▁▁▇▁█▁▂▁") for an individual behavior across all logged trades.
     */
    private fun buildBehaviorTradePulseSparkline(
        item: BehaviorCodexItem,
        chronologicalTrades: List<TradeEntity>
    ): String {
        if (chronologicalTrades.isEmpty()) return "—"
        val pulses = chronologicalTrades.map { t ->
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
            if (matched) {
                if (t.netPnL < 0) "█" else "▆"
            } else {
                "▁"
            }
        }
        return pulses.joinToString("") + " (${item.incidentCount}/${chronologicalTrades.size} hits)"
    }

    private fun tradeToCells(indexNumber: Int, trade: TradeEntity, maxAbsPnl: Double = abs(trade.netPnL).coerceAtLeast(1.0)): List<ExcelCell> {
        val triggeredList = buildList {
            if (!trade.isPlanFollowed) add("Plan Broken")
            if (trade.isFomo) add("FOMO Trigger")
            if (trade.isRevenge) add("Revenge Trade")
            if (trade.isChased) add("Chased Entry")
            if (trade.isEarlyEntry) add("Early Entry")
            if (trade.isLateEntry) add("Late Entry")
            if (trade.isSlMoved) add("SL Moved Away")
            if (trade.isExtraTrade) add("Extra Trade (Quota Breach)")
            if (trade.isAveragedDown) add("Averaged Down Loser")
        }
        val mistakesText = if (triggeredList.isEmpty()) "None (Pure Execution)" else triggeredList.joinToString(", ")
        val pnlStyle = if (trade.netPnL >= 0) CellStyle.PROFIT_BOLD else CellStyle.LOSS_BOLD
        val graphStyle = if (trade.netPnL >= 0) CellStyle.GRAPH_BAR_EMERALD else CellStyle.GRAPH_BAR_CRIMSON
        val costStyle = if (trade.behaviorCost > 0) CellStyle.LOSS_BOLD else CellStyle.DEFAULT

        return listOf(
            ExcelCell(indexNumber.toString(), isNumeric = true),
            ExcelCell(trade.instrument),
            ExcelCell(trade.side),
            ExcelCell(trade.optionType),
            ExcelCell(String.format(Locale.US, "%.2f", trade.strikePrice), isNumeric = true),
            ExcelCell(trade.strategy.ifBlank { "Price Action" }),
            ExcelCell(String.format(Locale.US, "%.2f", trade.entryPrice), isNumeric = true),
            ExcelCell(String.format(Locale.US, "%.2f", trade.exitPrice), isNumeric = true),
            ExcelCell(trade.quantity.toString(), isNumeric = true),
            ExcelCell(String.format(Locale.US, "%.2f", trade.netPnL), isNumeric = true, style = pnlStyle),
            ExcelCell(buildSignedPnlVisualBar(trade.netPnL, maxAbsPnl), style = graphStyle),
            ExcelCell(String.format(Locale.US, "%.2f", trade.plannedSl), isNumeric = true),
            ExcelCell(String.format(Locale.US, "%.2f", trade.actualSl), isNumeric = true),
            ExcelCell(String.format(Locale.US, "%.2f", trade.plannedTarget), isNumeric = true),
            ExcelCell(trade.riskRewardRatioFormatted),
            ExcelCell(String.format(Locale.US, "%.2f", trade.peakProfitSurrendered), isNumeric = true),
            ExcelCell(trade.exitReason),
            ExcelCell(fullDateTimeFormat.format(Date(trade.entryTimestamp))),
            ExcelCell(fullDateTimeFormat.format(Date(trade.exitTimestamp))),
            ExcelCell(if (trade.isPlanFollowed) "YES" else "NO"),
            ExcelCell(if (trade.isDisciplined) "DISCIPLINED" else "RULE BREACH"),
            ExcelCell(mistakesText),
            ExcelCell(String.format(Locale.US, "%.2f", trade.behaviorCost), isNumeric = true, style = costStyle),
            ExcelCell(trade.stateOfMind),
            ExcelCell(trade.confidenceLevel.toString(), isNumeric = true),
            ExcelCell(trade.urgeLevel.toString(), isNumeric = true),
            ExcelCell(trade.notes.ifBlank { "-" })
        )
    }

    /**
     * Builds an .xlsx byte array for a single trade entered on Add Trade screen.
     */
    fun buildSingleTradeWorkbookBytes(trade: TradeEntity): ByteArray {
        val headerRow = TRADE_HEADERS.map { ExcelCell(it, style = CellStyle.HEADER_DARK) }
        val dataRow = tradeToCells(1, trade, abs(trade.netPnL).coerceAtLeast(1.0))

        val rows = mutableListOf<List<ExcelCell>>()
        rows.add(headerRow)
        rows.add(dataRow)
        rows.add(emptyList())
        rows.add(
            listOf(
                ExcelCell("SINGLE EXECUTION AUDIT FIELD", style = CellStyle.SECTION_BANNER),
                ExcelCell("RECORDED VALUE", style = CellStyle.SECTION_BANNER)
            )
        )
        TRADE_HEADERS.forEachIndexed { idx, colTitle ->
            rows.add(
                listOf(
                    ExcelCell(colTitle, style = CellStyle.SUMMARY_ROW),
                    dataRow[idx]
                )
            )
        }

        val sheet = ExcelSheet(
            name = "Trade Execution Audit",
            columnWidths = TRADE_COLUMN_WIDTHS,
            rows = rows
        )
        return createXlsxBytes(listOf(sheet))
    }

    /**
     * Builds an .xlsx byte array for all logged trades in History tab.
     */
    fun buildHistoryWorkbookBytes(trades: List<TradeEntity>, filterLabel: String = "All Trades"): ByteArray {
        val sorted = trades.sortedByDescending { it.timestamp }
        val maxAbsPnl = (sorted.maxOfOrNull { abs(it.netPnL) } ?: 1.0).coerceAtLeast(1.0)
        val rows = mutableListOf<List<ExcelCell>>()

        // Header row at top
        rows.add(TRADE_HEADERS.map { ExcelCell(it, style = CellStyle.HEADER_DARK) })

        sorted.forEachIndexed { index, trade ->
            rows.add(tradeToCells(index + 1, trade, maxAbsPnl))
        }

        // Totals / Summary footer row
        val totalPnL = sorted.sumOf { it.netPnL }
        val totalLeak = sorted.sumOf { it.behaviorCost }
        val winCount = sorted.count { it.netPnL > 0 }
        val winRate = if (sorted.isEmpty()) 0.0 else (winCount.toDouble() / sorted.size) * 100.0
        val disciplinedCount = sorted.count { it.isDisciplined }

        rows.add(emptyList())
        rows.add(
            listOf(
                ExcelCell("SUMMARY ($filterLabel)", style = CellStyle.SUMMARY_ROW),
                ExcelCell("Total Trades: ${sorted.size}", style = CellStyle.SUMMARY_ROW),
                ExcelCell("Winners: $winCount (${String.format(Locale.US, "%.1f", winRate)}%)", style = CellStyle.SUMMARY_ROW),
                ExcelCell("Disciplined: $disciplinedCount/${sorted.size}", style = CellStyle.SUMMARY_ROW),
                ExcelCell("", style = CellStyle.SUMMARY_ROW),
                ExcelCell("", style = CellStyle.SUMMARY_ROW),
                ExcelCell("", style = CellStyle.SUMMARY_ROW),
                ExcelCell("", style = CellStyle.SUMMARY_ROW),
                ExcelCell("TOTAL P&L:", style = CellStyle.SUMMARY_ROW),
                ExcelCell(
                    String.format(Locale.US, "%.2f", totalPnL),
                    isNumeric = true,
                    style = if (totalPnL >= 0) CellStyle.PROFIT_BOLD else CellStyle.LOSS_BOLD
                ),
                ExcelCell(buildVisualBarGraph(winRate / 100.0, 12), style = CellStyle.GRAPH_BAR_INDIGO),
                ExcelCell("TOTAL LEAK COST:", style = CellStyle.SUMMARY_ROW),
                ExcelCell(
                    String.format(Locale.US, "%.2f", totalLeak),
                    isNumeric = true,
                    style = if (totalLeak > 0) CellStyle.LOSS_BOLD else CellStyle.SUMMARY_ROW
                )
            )
        )

        val sheet = ExcelSheet(
            name = "Logged Trades History",
            columnWidths = TRADE_COLUMN_WIDTHS,
            rows = rows
        )
        return createXlsxBytes(listOf(sheet))
    }

    /**
     * Builds an institutional 3-sheet .xlsx workbook for the Behaviour tab:
     * Sheet 1: Behavioral Audit Report (Executive KPIs, Visual Graphs, Process vs Outcome Matrix, Domain Leaks, Triggered Behaviors & Disclaimer)
     * Sheet 2: Behavioral Graphs & Charts (Embedded Native OpenXML DrawingML Bar & Line Charts + Individual Per-Behavior Visual Graph Cards + Equity Curve Data Table)
     * Sheet 3: All Logged Trades (Full trade journal table with headers & P&L bar graphs)
     */
    fun buildBehaviourReportAndTradesWorkbookBytes(
        trades: List<TradeEntity>,
        disciplineIndex: Int,
        startingCapital: Double,
        riskPct: Double,
        dailyQuota: Int,
        dailyLossLimit: Double
    ): ByteArray {
        val allBehaviors = BehaviorCodexEngine.evaluateAllBehaviors(
            trades = trades,
            startingCapital = startingCapital,
            riskPct = riskPct,
            maxTradesPerDay = dailyQuota,
            dailyLossLimit = dailyLossLimit
        )
        val codexSummary = BehaviorCodexEngine.getAggregateLeakSummary(
            trades = trades,
            startingCapital = startingCapital,
            riskPct = riskPct,
            maxTradesPerDay = dailyQuota,
            dailyLossLimit = dailyLossLimit
        )
        val triggeredBehaviors = allBehaviors
            .filter { it.incidentCount > 0 }
            .sortedWith(compareByDescending<BehaviorCodexItem> { it.rupeeCost }.thenByDescending { it.incidentCount })

        val chronoTrades = trades.sortedBy { it.timestamp }
        val actualNetPnL = trades.sumOf { it.netPnL }
        val disciplinedMirrorPnL = trades.sumOf { if (!it.isDisciplined && it.netPnL < 0) 0.0 else it.netPnL }
        val directLeakCost = trades.filter { !it.isDisciplined && it.netPnL < 0 }.sumOf { abs(it.netPnL) }
        val winRate = if (trades.isEmpty()) 0.0 else (trades.count { it.netPnL > 0 }.toDouble() / trades.size) * 100.0
        val planAdherence = if (trades.isEmpty()) 100.0 else (trades.count { it.isPlanFollowed }.toDouble() / trades.size) * 100.0
        val totalTradesCount = trades.size.coerceAtLeast(1)

        val qEarned = trades.filter { it.isPlanFollowed && it.netPnL >= 0 }
        val qBusinessCost = trades.filter { it.isPlanFollowed && it.netPnL < 0 }
        val qLuckyTrap = trades.filter { !it.isPlanFollowed && it.netPnL >= 0 }
        val qSelfSabotage = trades.filter { !it.isPlanFollowed && it.netPnL < 0 }

        // =========================================================================
        // SHEET 1: Behavioral Audit Report (Executive Dossier + Visual Bar Graphs)
        // =========================================================================
        val reportRows = mutableListOf<List<ExcelCell>>()

        reportRows.add(
            listOf(
                ExcelCell("TRADESWAY CLINICAL BEHAVIORAL AUDIT REPORT & GRAPH DOSSIER", style = CellStyle.HEADER_DARK),
                ExcelCell("Generated: ${fullDateTimeFormat.format(Date())}", style = CellStyle.HEADER_DARK),
                ExcelCell("Audited Trades: ${trades.size}", style = CellStyle.HEADER_DARK),
                ExcelCell("Discipline Index: $disciplineIndex%", style = CellStyle.HEADER_DARK),
                ExcelCell("Visual Meter: ${buildVisualBarGraph(disciplineIndex / 100.0, 14)}", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK)
            )
        )
        reportRows.add(emptyList())

        reportRows.add(
            listOf(
                ExcelCell("EXECUTIVE KPI METRIC", style = CellStyle.SECTION_BANNER),
                ExcelCell("VALUE", style = CellStyle.SECTION_BANNER),
                ExcelCell("VISUAL KPI GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("NOTES / BREAKDOWN", style = CellStyle.SECTION_BANNER)
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Total Trades Logged"),
                ExcelCell(trades.size.toString(), isNumeric = true),
                ExcelCell(buildVisualBarGraph((trades.size / 20.0).coerceAtMost(1.0)), style = CellStyle.GRAPH_BAR_INDIGO),
                ExcelCell(if (trades.size >= 20) "Full Behavioral Report & Graphs Unlocked (20+ Trades)" else "Behavioral Report Locked (${trades.size}/20 trades logged)")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Actual Realized Net P&L (₹)"),
                ExcelCell(
                    String.format(Locale.US, "%.2f", actualNetPnL),
                    isNumeric = true,
                    style = if (actualNetPnL >= 0) CellStyle.PROFIT_BOLD else CellStyle.LOSS_BOLD
                ),
                ExcelCell(
                    buildVisualBarGraph(winRate / 100.0),
                    style = if (actualNetPnL >= 0) CellStyle.GRAPH_BAR_EMERALD else CellStyle.GRAPH_BAR_CRIMSON
                ),
                ExcelCell("Win Rate: ${String.format(Locale.US, "%.1f", winRate)}% (${trades.count { it.netPnL > 0 }}W / ${trades.count { it.netPnL < 0 }}L)")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Disciplined Mirror P&L (₹)"),
                ExcelCell(String.format(Locale.US, "%.2f", disciplinedMirrorPnL), isNumeric = true, style = CellStyle.PROFIT_BOLD),
                ExcelCell(buildVisualBarGraph(1.0), style = CellStyle.GRAPH_BAR_EMERALD),
                ExcelCell("Projected P&L without rule-breaking losses")
            )
        )
        val leakToMirrorRatio = if (abs(disciplinedMirrorPnL) > 0) (directLeakCost / (abs(disciplinedMirrorPnL) + directLeakCost)).coerceIn(0.0, 1.0) else 0.0
        reportRows.add(
            listOf(
                ExcelCell("Direct Behavioral Leak Cost (₹)"),
                ExcelCell(String.format(Locale.US, "%.2f", directLeakCost), isNumeric = true, style = CellStyle.LOSS_BOLD),
                ExcelCell(buildVisualBarGraph(leakToMirrorRatio), style = CellStyle.GRAPH_BAR_CRIMSON),
                ExcelCell("Capital lost directly to unfollowed rules & impulse trades")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Trading Plan Adherence (%)"),
                ExcelCell(String.format(Locale.US, "%.1f", planAdherence), isNumeric = true),
                ExcelCell(buildVisualBarGraph(planAdherence / 100.0), style = CellStyle.GRAPH_BAR_EMERALD),
                ExcelCell("${codexSummary.cleanTradesCount} of ${trades.size} pure disciplined executions")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Configured Risk Architecture"),
                ExcelCell(String.format(Locale.US, "%.2f", startingCapital), isNumeric = true),
                ExcelCell(buildVisualBarGraph((riskPct / 5.0).coerceIn(0.0, 1.0)), style = CellStyle.GRAPH_BAR_INDIGO),
                ExcelCell("Risk/Trade: ${String.format(Locale.US, "%.1f", riskPct)}% | Daily Loss Limit: ₹${String.format(Locale.US, "%.0f", dailyLossLimit)} | Max Trades/Day: $dailyQuota")
            )
        )
        reportRows.add(emptyList())

        // Section 2: 4-Quadrant Process vs Outcome Matrix with Visual Graph Bars
        reportRows.add(
            listOf(
                ExcelCell("PROCESS VS. OUTCOME MATRIX QUADRANT", style = CellStyle.SECTION_BANNER),
                ExcelCell("TRADE COUNT", style = CellStyle.SECTION_BANNER),
                ExcelCell("QUADRANT SHARE GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("QUADRANT NET P&L (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("CLINICAL INTERPRETATION", style = CellStyle.SECTION_BANNER)
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Earned Edge (Good Process + Profit)"),
                ExcelCell(qEarned.size.toString(), isNumeric = true),
                ExcelCell(buildVisualBarGraph(qEarned.size.toDouble() / totalTradesCount), style = CellStyle.GRAPH_BAR_EMERALD),
                ExcelCell(String.format(Locale.US, "%.2f", qEarned.sumOf { it.netPnL }), isNumeric = true, style = CellStyle.PROFIT_BOLD),
                ExcelCell("Repeatable statistical edge — scale steadily")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Acceptable Business Cost (Good Process + Loss)"),
                ExcelCell(qBusinessCost.size.toString(), isNumeric = true),
                ExcelCell(buildVisualBarGraph(qBusinessCost.size.toDouble() / totalTradesCount), style = CellStyle.GRAPH_BAR_INDIGO),
                ExcelCell(String.format(Locale.US, "%.2f", qBusinessCost.sumOf { it.netPnL }), isNumeric = true),
                ExcelCell("Normal stop-loss hit while respecting all rules")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Lucky Trap (Bad Process + Profit)"),
                ExcelCell(qLuckyTrap.size.toString(), isNumeric = true),
                ExcelCell(buildVisualBarGraph(qLuckyTrap.size.toDouble() / totalTradesCount), style = CellStyle.GRAPH_BAR_INDIGO),
                ExcelCell(String.format(Locale.US, "%.2f", qLuckyTrap.sumOf { it.netPnL }), isNumeric = true),
                ExcelCell("Toxic reinforcement — profit earned from broken rules")
            )
        )
        reportRows.add(
            listOf(
                ExcelCell("Self-Sabotage (Bad Process + Loss)"),
                ExcelCell(qSelfSabotage.size.toString(), isNumeric = true),
                ExcelCell(buildVisualBarGraph(qSelfSabotage.size.toDouble() / totalTradesCount), style = CellStyle.GRAPH_BAR_CRIMSON),
                ExcelCell(String.format(Locale.US, "%.2f", qSelfSabotage.sumOf { it.netPnL }), isNumeric = true, style = CellStyle.LOSS_BOLD),
                ExcelCell("100% avoidable behavioral leak — primary recovery target")
            )
        )
        reportRows.add(emptyList())

        // Section 3: Psychology Domain Breakdown & Triggered Behaviors (Gated at 20 trades)
        if (trades.size < 20) {
            reportRows.add(
                listOf(
                    ExcelCell("BEHAVIORAL DIAGNOSTICS STATUS (20-TRADE MINIMUM GATE)", style = CellStyle.SECTION_BANNER),
                    ExcelCell("STATUS", style = CellStyle.SECTION_BANNER),
                    ExcelCell("PROGRESS GRAPH", style = CellStyle.SECTION_BANNER),
                    ExcelCell("DETAILS", style = CellStyle.SECTION_BANNER)
                )
            )
            reportRows.add(
                listOf(
                    ExcelCell("Behavioral Pattern Engine"),
                    ExcelCell("LOCKED (${trades.size}/20 Trades)"),
                    ExcelCell(buildVisualBarGraph(trades.size / 20.0), style = CellStyle.GRAPH_BAR_INDIGO),
                    ExcelCell("Your behavior report will show once you log 20 trades. (${20 - trades.size} more trade(s) needed)")
                )
            )
        } else {
            reportRows.add(
                listOf(
                    ExcelCell("PSYCHOLOGY DOMAIN LEAK BREAKDOWN", style = CellStyle.SECTION_BANNER),
                    ExcelCell("TRIGGER INCIDENTS", style = CellStyle.SECTION_BANNER),
                    ExcelCell("RUPEE LEAK COST (₹)", style = CellStyle.SECTION_BANNER),
                    ExcelCell("SHARE OF TOTAL LEAK (%)", style = CellStyle.SECTION_BANNER),
                    ExcelCell("DOMAIN LEAK BAR GRAPH", style = CellStyle.SECTION_BANNER)
                )
            )
            codexSummary.categoryBreakdown.forEach { cat ->
                reportRows.add(
                    listOf(
                        ExcelCell(cat.title),
                        ExcelCell(cat.incidentCount.toString(), isNumeric = true),
                        ExcelCell(
                            String.format(Locale.US, "%.2f", cat.rupeeCost),
                            isNumeric = true,
                            style = if (cat.rupeeCost > 0) CellStyle.LOSS_BOLD else CellStyle.DEFAULT
                        ),
                        ExcelCell(String.format(Locale.US, "%.1f", cat.percentageOfTotalLeak), isNumeric = true),
                        ExcelCell(
                            buildVisualBarGraph(cat.percentageOfTotalLeak / 100.0),
                            style = if (cat.rupeeCost > 0) CellStyle.GRAPH_BAR_CRIMSON else CellStyle.GRAPH_BAR_EMERALD
                        )
                    )
                )
            }
            reportRows.add(emptyList())

            // Individual Triggered Behavior Table with per-behavior visual graphs
            reportRows.add(
                listOf(
                    ExcelCell("TRIGGERED BEHAVIOR NAME", style = CellStyle.HEADER_DARK),
                    ExcelCell("PSYCHOLOGY DOMAIN", style = CellStyle.HEADER_DARK),
                    ExcelCell("INCIDENTS", style = CellStyle.HEADER_DARK),
                    ExcelCell("RUPEE LEAK COST (₹)", style = CellStyle.HEADER_DARK),
                    ExcelCell("INDIVIDUAL BEHAVIOR COST GRAPH", style = CellStyle.HEADER_DARK),
                    ExcelCell("TRADE-BY-TRADE PULSE GRAPH", style = CellStyle.HEADER_DARK),
                    ExcelCell("DETAILED BREAKDOWN (WHAT HAPPENED)", style = CellStyle.HEADER_DARK),
                    ExcelCell("WHAT TO DO (CORRECTIVE PROTOCOL)", style = CellStyle.HEADER_DARK),
                    ExcelCell("WHAT NOT TO DO (PROHIBITED ACTION)", style = CellStyle.HEADER_DARK),
                    ExcelCell("LEGAL & NO-LIABILITY DISCLAIMER", style = CellStyle.HEADER_DARK)
                )
            )

            if (triggeredBehaviors.isEmpty()) {
                reportRows.add(
                    listOf(
                        ExcelCell("Zero Destructive Behaviors Triggered"),
                        ExcelCell("All Domains Clean"),
                        ExcelCell("0", isNumeric = true),
                        ExcelCell("0.00", isNumeric = true),
                        ExcelCell(buildVisualBarGraph(0.0), style = CellStyle.GRAPH_BAR_EMERALD),
                        ExcelCell("▁".repeat(chronoTrades.size.coerceAtMost(30)) + " (100% Clean)"),
                        ExcelCell("No negative behavioral patterns were triggered across your ${trades.size} logged trades."),
                        ExcelCell("Continue following your exact pre-session checklist and risk rules."),
                        ExcelCell("Do not loosen your discipline or increase risk after a clean streak."),
                        ExcelCell("Educational self-audit only. We are not responsible for trading profits or losses.")
                    )
                )
            } else {
                val maxBehaviorLeak = (triggeredBehaviors.maxOfOrNull { it.rupeeCost } ?: 1.0).coerceAtLeast(1.0)
                triggeredBehaviors.forEach { beh ->
                    val costRatio = if (beh.rupeeCost > 0) beh.rupeeCost / maxBehaviorLeak else (beh.incidentCount.toDouble() / totalTradesCount)
                    reportRows.add(
                        listOf(
                            ExcelCell(beh.title, style = CellStyle.SUMMARY_ROW),
                            ExcelCell(beh.categoryDisplayLabel),
                            ExcelCell(beh.incidentCount.toString(), isNumeric = true),
                            ExcelCell(
                                String.format(Locale.US, "%.2f", beh.rupeeCost),
                                isNumeric = true,
                                style = if (beh.rupeeCost > 0) CellStyle.LOSS_BOLD else CellStyle.DEFAULT
                            ),
                            ExcelCell(
                                buildVisualBarGraph(costRatio),
                                style = if (beh.rupeeCost > 0) CellStyle.GRAPH_BAR_CRIMSON else CellStyle.GRAPH_BAR_INDIGO
                            ),
                            ExcelCell(
                                buildBehaviorTradePulseSparkline(beh, chronoTrades),
                                style = CellStyle.GRAPH_BAR_INDIGO
                            ),
                            ExcelCell(beh.clinicalDiagnosis),
                            ExcelCell(beh.whatToDo),
                            ExcelCell(beh.whatNotToDo),
                            ExcelCell("Educational self-audit only. Not financial advice; we are not responsible for trading profits or losses.")
                        )
                    )
                }
            }
        }

        reportRows.add(emptyList())
        reportRows.add(
            listOf(
                ExcelCell("LEGAL & NO-LIABILITY DISCLAIMER", style = CellStyle.SUMMARY_ROW),
                ExcelCell("This behavioral report, charts, and trade log are generated strictly for educational self-auditing based on user-entered data. It is not financial or investment advice. We are not responsible for any trading profits or losses.")
            )
        )

        val reportSheet = ExcelSheet(
            name = "Behavioral Audit Report",
            columnWidths = listOf(34, 24, 28, 22, 32, 34, 48, 52, 52, 54),
            rows = reportRows
        )

        // =========================================================================
        // SHEET 2: Behavioral Graphs & Charts (Dedicated Visual Graph Sheet + Native OpenXML Charts)
        // =========================================================================
        val graphRows = mutableListOf<List<ExcelCell>>()
        val embeddedCharts = mutableListOf<EmbeddedChartSpec>()

        graphRows.add(
            listOf(
                ExcelCell("TRADESWAY BEHAVIORAL GRAPHS & VISUAL ANALYTICS DASHBOARD", style = CellStyle.HEADER_DARK),
                ExcelCell("Interactive Charts + Per-Behavior Individual Graphs", style = CellStyle.HEADER_DARK),
                ExcelCell("Sample Size: ${trades.size} Trade(s)", style = CellStyle.HEADER_DARK),
                ExcelCell("Discipline Score: $disciplineIndex%", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK),
                ExcelCell("", style = CellStyle.HEADER_DARK)
            )
        )
        graphRows.add(emptyList())

        // GRAPH A: INDIVIDUAL BEHAVIOR SEPARATE GRAPHS (One dedicated visual graph card per behavior)
        graphRows.add(
            listOf(
                ExcelCell("GRAPH 01 • SEPARATE INDIVIDUAL BEHAVIOR GRAPHS (LEAK COST, FREQUENCY & PULSE)", style = CellStyle.SECTION_BANNER),
                ExcelCell("PSYCHOLOGY DOMAIN", style = CellStyle.SECTION_BANNER),
                ExcelCell("INCIDENTS", style = CellStyle.SECTION_BANNER),
                ExcelCell("RUPEE LEAK COST (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("SEPARATE COST BAR GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("SEPARATE FREQUENCY BAR GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("TRADE-BY-TRADE OCCURRENCE SPARKLINE", style = CellStyle.SECTION_BANNER)
            )
        )

        if (trades.size < 20) {
            graphRows.add(
                listOf(
                    ExcelCell("Individual Behavior Graphs Locked (${trades.size}/20 Trades)"),
                    ExcelCell("Calibration Mode"),
                    ExcelCell("0", isNumeric = true),
                    ExcelCell("0.00", isNumeric = true),
                    ExcelCell(buildVisualBarGraph(trades.size / 20.0), style = CellStyle.GRAPH_BAR_INDIGO),
                    ExcelCell("Your behavior report will show once you log 20 trades."),
                    ExcelCell("${20 - trades.size} more trade(s) required")
                )
            )
        } else if (triggeredBehaviors.isEmpty()) {
            graphRows.add(
                listOf(
                    ExcelCell("All Behaviors Clean (0 Triggered)"),
                    ExcelCell("All 5 Domains"),
                    ExcelCell("0", isNumeric = true),
                    ExcelCell("0.00", isNumeric = true),
                    ExcelCell(buildVisualBarGraph(0.0), style = CellStyle.GRAPH_BAR_EMERALD),
                    ExcelCell(buildVisualBarGraph(0.0), style = CellStyle.GRAPH_BAR_EMERALD),
                    ExcelCell("▁".repeat(chronoTrades.size.coerceAtMost(30)))
                )
            )
        } else {
            val maxBehCost = (triggeredBehaviors.maxOfOrNull { it.rupeeCost } ?: 1.0).coerceAtLeast(1.0)
            triggeredBehaviors.forEachIndexed { idx, beh ->
                val costRatio = if (beh.rupeeCost > 0) beh.rupeeCost / maxBehCost else 0.05
                val freqRatio = beh.incidentCount.toDouble() / totalTradesCount.toDouble()
                graphRows.add(
                    listOf(
                        ExcelCell("Graph #${idx + 1}: ${beh.title}", style = CellStyle.SUMMARY_ROW),
                        ExcelCell(beh.categoryDisplayLabel),
                        ExcelCell(beh.incidentCount.toString(), isNumeric = true),
                        ExcelCell(
                            String.format(Locale.US, "%.2f", beh.rupeeCost),
                            isNumeric = true,
                            style = if (beh.rupeeCost > 0) CellStyle.LOSS_BOLD else CellStyle.DEFAULT
                        ),
                        ExcelCell(
                            buildVisualBarGraph(costRatio),
                            style = if (beh.rupeeCost > 0) CellStyle.GRAPH_BAR_CRIMSON else CellStyle.GRAPH_BAR_INDIGO
                        ),
                        ExcelCell(
                            buildVisualBarGraph(freqRatio),
                            style = CellStyle.GRAPH_BAR_INDIGO
                        ),
                        ExcelCell(
                            buildBehaviorTradePulseSparkline(beh, chronoTrades),
                            style = CellStyle.GRAPH_BAR_INDIGO
                        )
                    )
                )
            }
        }
        graphRows.add(emptyList())

        // GRAPH B: 5-DOMAIN PSYCHOLOGY LEAK GRAPH TABLE
        graphRows.add(
            listOf(
                ExcelCell("GRAPH 02 • 5-DOMAIN PSYCHOLOGY LEAK GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("ACTIVE BEHAVIORS", style = CellStyle.SECTION_BANNER),
                ExcelCell("TOTAL INCIDENTS", style = CellStyle.SECTION_BANNER),
                ExcelCell("DOMAIN LEAK COST (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("LEAK SHARE (%)", style = CellStyle.SECTION_BANNER),
                ExcelCell("DOMAIN VISUAL BAR GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("STATUS", style = CellStyle.SECTION_BANNER)
            )
        )
        codexSummary.categoryBreakdown.forEach { cat ->
            graphRows.add(
                listOf(
                    ExcelCell(cat.title, style = CellStyle.SUMMARY_ROW),
                    ExcelCell(cat.activeBehaviors.toString(), isNumeric = true),
                    ExcelCell(cat.incidentCount.toString(), isNumeric = true),
                    ExcelCell(
                        String.format(Locale.US, "%.2f", cat.rupeeCost),
                        isNumeric = true,
                        style = if (cat.rupeeCost > 0) CellStyle.LOSS_BOLD else CellStyle.PROFIT_BOLD
                    ),
                    ExcelCell(String.format(Locale.US, "%.1f", cat.percentageOfTotalLeak), isNumeric = true),
                    ExcelCell(
                        buildVisualBarGraph(cat.percentageOfTotalLeak / 100.0),
                        style = if (cat.rupeeCost > 0) CellStyle.GRAPH_BAR_CRIMSON else CellStyle.GRAPH_BAR_EMERALD
                    ),
                    ExcelCell(if (cat.incidentCount == 0) "OPTIMAL" else "LEAK DETECTED")
                )
            )
        }
        graphRows.add(emptyList())

        // GRAPH C: STATE OF MIND EMOTIONAL PERFORMANCE GRAPH TABLE
        graphRows.add(
            listOf(
                ExcelCell("GRAPH 03 • STATE OF MIND EMOTIONAL P&L & WIN-RATE GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("TRADE COUNT", style = CellStyle.SECTION_BANNER),
                ExcelCell("WIN RATE (%)", style = CellStyle.SECTION_BANNER),
                ExcelCell("NET P&L (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("WIN-RATE VISUAL GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("P&L DIRECTIONAL GRAPH", style = CellStyle.SECTION_BANNER),
                ExcelCell("AVG URGE LEVEL (1-5)", style = CellStyle.SECTION_BANNER)
            )
        )
        val moodGroups = trades.groupBy { it.stateOfMind }.entries.sortedByDescending { it.value.size }
        val maxMoodPnl = (moodGroups.maxOfOrNull { abs(it.value.sumOf { t -> t.netPnL }) } ?: 1.0).coerceAtLeast(1.0)
        moodGroups.forEach { (mood, moodTrades) ->
            val mPnl = moodTrades.sumOf { it.netPnL }
            val mWinRate = (moodTrades.count { it.netPnL > 0 }.toDouble() / moodTrades.size.coerceAtLeast(1)) * 100.0
            val avgUrge = moodTrades.map { it.urgeLevel }.average()
            graphRows.add(
                listOf(
                    ExcelCell(mood.substringBefore(" ("), style = CellStyle.SUMMARY_ROW),
                    ExcelCell(moodTrades.size.toString(), isNumeric = true),
                    ExcelCell(String.format(Locale.US, "%.1f", mWinRate), isNumeric = true),
                    ExcelCell(
                        String.format(Locale.US, "%.2f", mPnl),
                        isNumeric = true,
                        style = if (mPnl >= 0) CellStyle.PROFIT_BOLD else CellStyle.LOSS_BOLD
                    ),
                    ExcelCell(buildVisualBarGraph(mWinRate / 100.0), style = CellStyle.GRAPH_BAR_INDIGO),
                    ExcelCell(
                        buildSignedPnlVisualBar(mPnl, maxMoodPnl, 14),
                        style = if (mPnl >= 0) CellStyle.GRAPH_BAR_EMERALD else CellStyle.GRAPH_BAR_CRIMSON
                    ),
                    ExcelCell(String.format(Locale.US, "%.1f", avgUrge), isNumeric = true)
                )
            )
        }
        graphRows.add(emptyList())

        // GRAPH D: CUMULATIVE EQUITY CURVE VS DISCIPLINED MIRROR CURVE PROGRESSION TABLE
        graphRows.add(
            listOf(
                ExcelCell("GRAPH 04 • TRADE-BY-TRADE EQUITY VS. DISCIPLINED MIRROR CURVE DATA", style = CellStyle.SECTION_BANNER),
                ExcelCell("INSTRUMENT", style = CellStyle.SECTION_BANNER),
                ExcelCell("TRADE NET P&L (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("CUMULATIVE ACTUAL EQUITY (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("CUMULATIVE DISCIPLINED MIRROR (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("CUMULATIVE LEAK GAP (₹)", style = CellStyle.SECTION_BANNER),
                ExcelCell("EQUITY PROGRESSION GRAPH", style = CellStyle.SECTION_BANNER)
            )
        )

        var runningActual = 0.0
        var runningMirror = 0.0
        val equityPointsLabels = mutableListOf<String>()
        val actualCurvePoints = mutableListOf<Double>()
        val mirrorCurvePoints = mutableListOf<Double>()

        val tempActuals = chronoTrades.map {
            runningActual += it.netPnL
            runningActual
        }
        val maxAbsEquity = (tempActuals.maxOfOrNull { abs(it) } ?: 1.0).coerceAtLeast(1.0)
        runningActual = 0.0

        chronoTrades.forEachIndexed { index, t ->
            runningActual += t.netPnL
            runningMirror += if (!t.isDisciplined && t.netPnL < 0) 0.0 else t.netPnL
            val leakGap = runningMirror - runningActual
            val label = "T${index + 1}"
            equityPointsLabels.add(label)
            actualCurvePoints.add(runningActual)
            mirrorCurvePoints.add(runningMirror)

            graphRows.add(
                listOf(
                    ExcelCell(label, style = CellStyle.SUMMARY_ROW),
                    ExcelCell(t.instrument),
                    ExcelCell(
                        String.format(Locale.US, "%.2f", t.netPnL),
                        isNumeric = true,
                        style = if (t.netPnL >= 0) CellStyle.PROFIT_BOLD else CellStyle.LOSS_BOLD
                    ),
                    ExcelCell(
                        String.format(Locale.US, "%.2f", runningActual),
                        isNumeric = true,
                        style = if (runningActual >= 0) CellStyle.PROFIT_BOLD else CellStyle.LOSS_BOLD
                    ),
                    ExcelCell(
                        String.format(Locale.US, "%.2f", runningMirror),
                        isNumeric = true,
                        style = CellStyle.PROFIT_BOLD
                    ),
                    ExcelCell(
                        String.format(Locale.US, "%.2f", leakGap),
                        isNumeric = true,
                        style = if (leakGap > 0) CellStyle.LOSS_BOLD else CellStyle.DEFAULT
                    ),
                    ExcelCell(
                        buildSignedPnlVisualBar(runningActual, maxAbsEquity, 14),
                        style = if (runningActual >= 0) CellStyle.GRAPH_BAR_EMERALD else CellStyle.GRAPH_BAR_CRIMSON
                    )
                )
            )
        }

        // Embed Native OpenXML DrawingML Charts on Sheet 2 (placed in columns I..Q beside the tables)
        if (trades.isNotEmpty()) {
            // Native Chart 1: Individual Triggered Behaviors Bar Chart (Leak Cost in ₹ & Incident Count)
            val chartBehaviors = if (triggeredBehaviors.isNotEmpty()) {
                triggeredBehaviors.take(10)
            } else {
                allBehaviors.take(6)
            }
            embeddedCharts.add(
                EmbeddedChartSpec(
                    title = "Individual Behavior Leak Cost (INR)",
                    chartType = ChartType.BAR_HORIZONTAL,
                    fromCol = 8,
                    fromRow = 2,
                    toCol = 16,
                    toRow = 18,
                    seriesList = listOf(
                        EmbeddedChartSeries(
                            name = "Behavior Leak Cost (INR)",
                            categories = chartBehaviors.map { it.title },
                            values = chartBehaviors.map { it.rupeeCost },
                            hexColor = "DC2626"
                        )
                    )
                )
            )

            // Native Chart 2: Cumulative Actual Equity vs Disciplined Mirror Line Chart
            embeddedCharts.add(
                EmbeddedChartSpec(
                    title = "Cumulative Actual Equity vs Disciplined Mirror Curve (INR)",
                    chartType = ChartType.LINE_COMPARISON,
                    fromCol = 8,
                    fromRow = 20,
                    toCol = 16,
                    toRow = 36,
                    seriesList = listOf(
                        EmbeddedChartSeries(
                            name = "Actual Cumulative Equity (INR)",
                            categories = equityPointsLabels,
                            values = actualCurvePoints,
                            hexColor = "4F46E5"
                        ),
                        EmbeddedChartSeries(
                            name = "Disciplined Mirror Equity (INR)",
                            categories = equityPointsLabels,
                            values = mirrorCurvePoints,
                            hexColor = "059669"
                        )
                    )
                )
            )

            // Native Chart 3: 5-Domain Psychology Leak Breakdown Column Chart
            embeddedCharts.add(
                EmbeddedChartSpec(
                    title = "Psychology Domain Leak Breakdown (INR & Incidents)",
                    chartType = ChartType.COLUMN_VERTICAL,
                    fromCol = 8,
                    fromRow = 38,
                    toCol = 16,
                    toRow = 54,
                    seriesList = listOf(
                        EmbeddedChartSeries(
                            name = "Domain Leak Cost (INR)",
                            categories = codexSummary.categoryBreakdown.map { it.title },
                            values = codexSummary.categoryBreakdown.map { it.rupeeCost },
                            hexColor = "D97706"
                        )
                    )
                )
            )
        }

        val graphsSheet = ExcelSheet(
            name = "Behavioral Graphs & Charts",
            columnWidths = listOf(38, 24, 18, 24, 32, 32, 36),
            rows = graphRows,
            embeddedCharts = embeddedCharts
        )

        // =========================================================================
        // SHEET 3: All Logged Trades
        // =========================================================================
        val sortedTrades = trades.sortedByDescending { it.timestamp }
        val maxAbsTradePnl = (sortedTrades.maxOfOrNull { abs(it.netPnL) } ?: 1.0).coerceAtLeast(1.0)
        val tradesRows = mutableListOf<List<ExcelCell>>()
        tradesRows.add(TRADE_HEADERS.map { ExcelCell(it, style = CellStyle.HEADER_DARK) })
        sortedTrades.forEachIndexed { idx, trade ->
            tradesRows.add(tradeToCells(idx + 1, trade, maxAbsTradePnl))
        }

        val tradesSheet = ExcelSheet(
            name = "All Logged Trades",
            columnWidths = TRADE_COLUMN_WIDTHS,
            rows = tradesRows
        )

        return createXlsxBytes(listOf(reportSheet, graphsSheet, tradesSheet))
    }

    /**
     * Exports a single trade from Add Trade screen into an .xlsx file in Downloads & launches share chooser.
     */
    fun exportSingleTradeToExcel(context: Context, trade: TradeEntity) {
        val stamp = fileStampFormat.format(Date())
        val safeInst = trade.instrument.replace(Regex("[^A-Za-z0-9]"), "_")
        val fileName = "TRADESWAY_Trade_${safeInst}_$stamp.xlsx"
        val bytes = buildSingleTradeWorkbookBytes(trade)
        saveAndShareXlsx(
            context = context,
            fileName = fileName,
            bytes = bytes,
            chooserTitle = "Export Trade Excel (.xlsx)"
        )
    }

    /**
     * Exports all logged trades from History tab into an .xlsx file in Downloads & launches share chooser.
     */
    fun exportAllTradesHistoryToExcel(
        context: Context,
        trades: List<TradeEntity>,
        filterLabel: String = "All Trades"
    ) {
        val stamp = fileStampFormat.format(Date())
        val fileName = "TRADESWAY_Trade_History_$stamp.xlsx"
        val bytes = buildHistoryWorkbookBytes(trades, filterLabel)
        saveAndShareXlsx(
            context = context,
            fileName = fileName,
            bytes = bytes,
            chooserTitle = "Export Trade History Excel (.xlsx)"
        )
    }

    /**
     * Exports the full Behavioural Audit Report + Behavioral Graphs & Charts + All Logged Trades into an .xlsx workbook.
     */
    fun exportBehaviourReportAndTradesToExcel(
        context: Context,
        trades: List<TradeEntity>,
        disciplineIndex: Int,
        startingCapital: Double,
        riskPct: Double,
        dailyQuota: Int,
        dailyLossLimit: Double
    ) {
        val stamp = fileStampFormat.format(Date())
        val fileName = "TRADESWAY_Behaviour_Report_Graphs_And_Trades_$stamp.xlsx"
        val bytes = buildBehaviourReportAndTradesWorkbookBytes(
            trades = trades,
            disciplineIndex = disciplineIndex,
            startingCapital = startingCapital,
            riskPct = riskPct,
            dailyQuota = dailyQuota,
            dailyLossLimit = dailyLossLimit
        )
        saveAndShareXlsx(
            context = context,
            fileName = fileName,
            bytes = bytes,
            chooserTitle = "Export Behaviour Report, Graphs & Trades (.xlsx)"
        )
    }

    private fun saveAndShareXlsx(
        context: Context,
        fileName: String,
        bytes: ByteArray,
        chooserTitle: String
    ) {
        try {
            // 1. Save a copy to public Downloads on Android 10+ (zero permissions required)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(
                            MediaStore.Downloads.MIME_TYPE,
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        resolver.openOutputStream(uri)?.use { out ->
                            out.write(bytes)
                            out.flush()
                        }
                    }
                }
            }

            // 2. Write to app cache exports directory for FileProvider sharing/opening
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, fileName)
            FileOutputStream(outFile).use { fos ->
                fos.write(bytes)
                fos.flush()
            }

            Toast.makeText(
                context,
                "Excel saved to Downloads: $fileName",
                Toast.LENGTH_LONG
            ).show()

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Excel export ready ($fileName)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Low-level OpenXML (.xlsx) ZIP archive builder supporting multiple styled worksheets
     * and native OpenXML DrawingML Charts (xl/drawings/drawingN.xml + xl/charts/chartM.xml).
     */
    fun createXlsxBytes(sheets: List<ExcelSheet>): ByteArray {
        val baos = ByteArrayOutputStream()

        // Map each sheet index to its drawing index and chart indices
        var nextDrawingId = 1
        var nextChartId = 1
        val sheetDrawingMap = mutableMapOf<Int, Int>()
        val drawingChartsMap = mutableMapOf<Int, List<Pair<Int, EmbeddedChartSpec>>>()

        sheets.forEachIndexed { sIdx, sheet ->
            if (sheet.embeddedCharts.isNotEmpty()) {
                val dId = nextDrawingId++
                sheetDrawingMap[sIdx] = dId
                val chartPairs = sheet.embeddedCharts.map { spec ->
                    val cId = nextChartId++
                    Pair(cId, spec)
                }
                drawingChartsMap[dId] = chartPairs
            }
        }

        val totalDrawings = nextDrawingId - 1
        val totalCharts = nextChartId - 1

        ZipOutputStream(baos).use { zos ->
            // 1. [Content_Types].xml
            zos.putNextEntry(ZipEntry("[Content_Types].xml"))
            zos.write(buildContentTypesXml(sheets.size, totalDrawings, totalCharts).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 2. _rels/.rels
            zos.putNextEntry(ZipEntry("_rels/.rels"))
            zos.write(buildRootRelsXml().toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 3. xl/workbook.xml
            zos.putNextEntry(ZipEntry("xl/workbook.xml"))
            zos.write(buildWorkbookXml(sheets).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 4. xl/_rels/workbook.xml.rels
            zos.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zos.write(buildWorkbookRelsXml(sheets.size).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 5. xl/styles.xml
            zos.putNextEntry(ZipEntry("xl/styles.xml"))
            zos.write(buildStylesXml().toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 6. xl/worksheets/sheet1.xml ... sheetN.xml + sheetN.xml.rels if it has a drawing
            sheets.forEachIndexed { idx, sheet ->
                val sheetNum = idx + 1
                val drawingId = sheetDrawingMap[idx]
                zos.putNextEntry(ZipEntry("xl/worksheets/sheet$sheetNum.xml"))
                zos.write(buildWorksheetXml(sheet, hasDrawing = drawingId != null).toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                if (drawingId != null) {
                    zos.putNextEntry(ZipEntry("xl/worksheets/_rels/sheet$sheetNum.xml.rels"))
                    zos.write(buildWorksheetRelsXml(drawingId).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
            }

            // 7. xl/drawings/drawingN.xml + xl/drawings/_rels/drawingN.xml.rels + xl/charts/chartM.xml
            drawingChartsMap.forEach { (drawingId, chartList) ->
                zos.putNextEntry(ZipEntry("xl/drawings/drawing$drawingId.xml"))
                zos.write(buildDrawingXml(chartList).toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("xl/drawings/_rels/drawing$drawingId.xml.rels"))
                zos.write(buildDrawingRelsXml(chartList).toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                chartList.forEach { (chartId, spec) ->
                    zos.putNextEntry(ZipEntry("xl/charts/chart$chartId.xml"))
                    zos.write(buildChartXml(spec).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()
                }
            }
        }
        return baos.toByteArray()
    }

    private fun buildContentTypesXml(sheetCount: Int, drawingCount: Int, chartCount: Int): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        sb.append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        sb.append("""<Default Extension="xml" ContentType="application/xml"/>""")
        sb.append("""<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""")
        sb.append("""<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""")
        for (i in 1..sheetCount) {
            sb.append("""<Override PartName="/xl/worksheets/sheet$i.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
        }
        for (d in 1..drawingCount) {
            sb.append("""<Override PartName="/xl/drawings/drawing$d.xml" ContentType="application/vnd.openxmlformats-officedocument.drawing+xml"/>""")
        }
        for (c in 1..chartCount) {
            sb.append("""<Override PartName="/xl/charts/chart$c.xml" ContentType="application/vnd.openxmlformats-officedocument.drawingml.chart+xml"/>""")
        }
        sb.append("""</Types>""")
        return sb.toString()
    }

    private fun buildRootRelsXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
    }

    private fun buildWorkbookXml(sheets: List<ExcelSheet>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
        sb.append("""<sheets>""")
        sheets.forEachIndexed { index, sheet ->
            val sheetId = index + 1
            val safeName = escapeXml(sheet.name.take(31))
            sb.append("""<sheet name="$safeName" sheetId="$sheetId" r:id="rId$sheetId"/>""")
        }
        sb.append("""</sheets>""")
        sb.append("""</workbook>""")
        return sb.toString()
    }

    private fun buildWorkbookRelsXml(sheetCount: Int): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        for (i in 1..sheetCount) {
            sb.append("""<Relationship Id="rId$i" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet$i.xml"/>""")
        }
        val styleRelId = sheetCount + 1
        sb.append("""<Relationship Id="rId$styleRelId" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
        sb.append("""</Relationships>""")
        return sb.toString()
    }

    private fun buildStylesXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
    <fonts count="8">
        <font><sz val="11"/><color rgb="FF0F172A"/><name val="Calibri"/></font>
        <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
        <font><b/><sz val="11"/><color rgb="FF1E1B4B"/><name val="Calibri"/></font>
        <font><b/><sz val="11"/><color rgb="FF059669"/><name val="Calibri"/></font>
        <font><b/><sz val="11"/><color rgb="FFDC2626"/><name val="Calibri"/></font>
        <font><b/><sz val="10"/><color rgb="FFDC2626"/><name val="Consolas"/></font>
        <font><b/><sz val="10"/><color rgb="FF059669"/><name val="Consolas"/></font>
        <font><b/><sz val="10"/><color rgb="FF4F46E5"/><name val="Consolas"/></font>
    </fonts>
    <fills count="7">
        <fill><patternFill patternType="none"/></fill>
        <fill><patternFill patternType="gray125"/></fill>
        <fill><patternFill patternType="solid"><fgColor rgb="FF0F172A"/><bgColor indexed="64"/></patternFill></fill>
        <fill><patternFill patternType="solid"><fgColor rgb="FFEEF2FF"/><bgColor indexed="64"/></patternFill></fill>
        <fill><patternFill patternType="solid"><fgColor rgb="FFECFDF5"/><bgColor indexed="64"/></patternFill></fill>
        <fill><patternFill patternType="solid"><fgColor rgb="FFFEF2F2"/><bgColor indexed="64"/></patternFill></fill>
        <fill><patternFill patternType="solid"><fgColor rgb="FFF8FAFC"/><bgColor indexed="64"/></patternFill></fill>
    </fills>
    <borders count="2">
        <border><left/><right/><top/><bottom/><diagonal/></border>
        <border>
            <left style="thin"><color rgb="FFCBD5E1"/></left>
            <right style="thin"><color rgb="FFCBD5E1"/></right>
            <top style="thin"><color rgb="FFCBD5E1"/></top>
            <bottom style="thin"><color rgb="FFCBD5E1"/></bottom>
            <diagonal/>
        </border>
    </borders>
    <cellStyleXfs count="1">
        <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
    </cellStyleXfs>
    <cellXfs count="9">
        <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf>
        <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf>
        <xf numFmtId="0" fontId="2" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf>
        <xf numFmtId="0" fontId="3" fillId="4" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
        <xf numFmtId="0" fontId="4" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
        <xf numFmtId="0" fontId="2" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
        <xf numFmtId="0" fontId="5" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
        <xf numFmtId="0" fontId="6" fillId="4" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
        <xf numFmtId="0" fontId="7" fillId="6" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
    </cellXfs>
</styleSheet>"""
    }

    private fun buildWorksheetXml(sheet: ExcelSheet, hasDrawing: Boolean): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")

        if (sheet.columnWidths.isNotEmpty()) {
            sb.append("""<cols>""")
            sheet.columnWidths.forEachIndexed { index, width ->
                val colNum = index + 1
                sb.append("""<col min="$colNum" max="$colNum" width="$width" customWidth="1"/>""")
            }
            sb.append("""</cols>""")
        }

        sb.append("""<sheetData>""")
        sheet.rows.forEachIndexed { rIndex, row ->
            val rowNum = rIndex + 1
            if (row.isEmpty()) {
                sb.append("""<row r="$rowNum"/>""")
            } else {
                val isHeaderRow = row.any { it.style == CellStyle.HEADER_DARK || it.style == CellStyle.SECTION_BANNER }
                val htAttr = if (isHeaderRow) """ ht="26" customHeight="1"""" else """ ht="21" customHeight="1""""
                sb.append("""<row r="$rowNum"$htAttr>""")
                row.forEachIndexed { cIndex, cell ->
                    val cellRef = "${columnIndexToLetter(cIndex)}$rowNum"
                    val sIdx = cell.style.styleIndex
                    val numVal = cell.value.toDoubleOrNull()
                    if (cell.isNumeric && numVal != null && !numVal.isNaN() && !numVal.isInfinite()) {
                        sb.append("""<c r="$cellRef" s="$sIdx"><v>$numVal</v></c>""")
                    } else {
                        val escaped = escapeXml(cell.value)
                        sb.append("""<c r="$cellRef" s="$sIdx" t="inlineStr"><is><t>$escaped</t></is></c>""")
                    }
                }
                sb.append("""</row>""")
            }
        }
        sb.append("""</sheetData>""")

        if (hasDrawing) {
            sb.append("""<drawing r:id="rId1"/>""")
        }

        sb.append("""</worksheet>""")
        return sb.toString()
    }

    private fun buildWorksheetRelsXml(drawingId: Int): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/drawing" Target="../drawings/drawing$drawingId.xml"/>
</Relationships>"""
    }

    private fun buildDrawingXml(chartList: List<Pair<Int, EmbeddedChartSpec>>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<xdr:wsDr xmlns:xdr="http://schemas.openxmlformats.org/drawingml/2006/spreadsheetDrawing" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:c="http://schemas.openxmlformats.org/drawingml/2006/chart">""")

        chartList.forEachIndexed { index, (_, spec) ->
            val relId = "rId${index + 1}"
            val shapeId = index + 2
            val safeTitle = escapeXml(spec.title)
            sb.append("""<xdr:twoCellAnchor>""")
            sb.append("""<xdr:from><xdr:col>${spec.fromCol}</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>${spec.fromRow}</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:from>""")
            sb.append("""<xdr:to><xdr:col>${spec.toCol}</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>${spec.toRow}</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:to>""")
            sb.append("""<xdr:graphicFrame macro="">""")
            sb.append("""<xdr:nvGraphicFramePr><xdr:cNvPr id="$shapeId" name="$safeTitle"/><xdr:cNvGraphicFramePr/></xdr:nvGraphicFramePr>""")
            sb.append("""<xdr:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/></xdr:xfrm>""")
            sb.append("""<a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/chart"><c:chart r:id="$relId"/></a:graphicData></a:graphic>""")
            sb.append("""</xdr:graphicFrame>""")
            sb.append("""<xdr:clientData/>""")
            sb.append("""</xdr:twoCellAnchor>""")
        }

        sb.append("""</xdr:wsDr>""")
        return sb.toString()
    }

    private fun buildDrawingRelsXml(chartList: List<Pair<Int, EmbeddedChartSpec>>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        chartList.forEachIndexed { index, (chartId, _) ->
            val relId = "rId${index + 1}"
            sb.append("""<Relationship Id="$relId" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/chart" Target="../charts/chart$chartId.xml"/>""")
        }
        sb.append("""</Relationships>""")
        return sb.toString()
    }

    /**
     * Generates a self-contained OpenXML DrawingML `<c:chartSpace>` with embedded literal
     * category and numeric caches (`<c:strLit>` and `<c:numLit>`) so Excel, Google Sheets,
     * and WPS Office immediately render the chart without external formula dependencies.
     */
    private fun buildChartXml(spec: EmbeddedChartSpec): String {
        val sb = StringBuilder()
        val safeTitle = escapeXml(spec.title)
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<c:chartSpace xmlns:c="http://schemas.openxmlformats.org/drawingml/2006/chart" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
        sb.append("""<c:roundedCorners val="1"/>""")
        sb.append("""<c:chart>""")
        sb.append("""<c:title><c:tx><c:rich><a:bodyPr/><a:lstStyle/><a:p><a:r><a:rPr lang="en-US" sz="1200" b="1"/><a:t>$safeTitle</a:t></a:r></a:p></c:rich></c:tx><c:overlay val="0"/></c:title>""")
        sb.append("""<c:autoTitleDeleted val="0"/>""")
        sb.append("""<c:plotArea>""")
        sb.append("""<c:layout/>""")

        when (spec.chartType) {
            ChartType.BAR_HORIZONTAL, ChartType.COLUMN_VERTICAL -> {
                val barDir = if (spec.chartType == ChartType.BAR_HORIZONTAL) "bar" else "col"
                sb.append("""<c:barChart>""")
                sb.append("""<c:barDir val="$barDir"/>""")
                sb.append("""<c:grouping val="clustered"/>""")
                sb.append("""<c:varyColors val="0"/>""")
                spec.seriesList.forEachIndexed { sIdx, series ->
                    appendChartSeriesXml(sb, sIdx, series, isLine = false)
                }
                sb.append("""<c:axId val="1001"/><c:axId val="1002"/>""")
                sb.append("""</c:barChart>""")
            }
            ChartType.LINE_COMPARISON -> {
                sb.append("""<c:lineChart>""")
                sb.append("""<c:grouping val="standard"/>""")
                sb.append("""<c:varyColors val="0"/>""")
                spec.seriesList.forEachIndexed { sIdx, series ->
                    appendChartSeriesXml(sb, sIdx, series, isLine = true)
                }
                sb.append("""<c:marker val="1"/>""")
                sb.append("""<c:axId val="1001"/><c:axId val="1002"/>""")
                sb.append("""</c:lineChart>""")
            }
        }

        // Category Axis (1001) & Value Axis (1002)
        val catPos = if (spec.chartType == ChartType.BAR_HORIZONTAL) "l" else "b"
        val valPos = if (spec.chartType == ChartType.BAR_HORIZONTAL) "b" else "l"
        sb.append("""<c:catAx><c:axId val="1001"/><c:scaling><c:orientation val="minMax"/></c:scaling><c:delete val="0"/><c:axPos val="$catPos"/><c:tickLblPos val="nextTo"/><c:crossAx val="1002"/><c:crosses val="autoZero"/><c:auto val="1"/><c:lblAlgn val="ctr"/><c:lblOffset val="100"/></c:catAx>""")
        sb.append("""<c:valAx><c:axId val="1002"/><c:scaling><c:orientation val="minMax"/></c:scaling><c:delete val="0"/><c:axPos val="$valPos"/><c:majorGridlines/><c:numFmt formatCode="General" sourceLinked="1"/><c:tickLblPos val="nextTo"/><c:crossAx val="1001"/><c:crosses val="autoZero"/><c:crossBetween val="between"/></c:valAx>""")

        sb.append("""</c:plotArea>""")
        sb.append("""<c:legend><c:legendPos val="b"/><c:overlay val="0"/></c:legend>""")
        sb.append("""<c:plotVisOnly val="1"/>""")
        sb.append("""</c:chart>""")
        sb.append("""</c:chartSpace>""")
        return sb.toString()
    }

    private fun appendChartSeriesXml(
        sb: StringBuilder,
        seriesIdx: Int,
        series: EmbeddedChartSeries,
        isLine: Boolean
    ) {
        val safeSeriesName = escapeXml(series.name)
        val count = series.categories.size
        sb.append("""<c:ser>""")
        sb.append("""<c:idx val="$seriesIdx"/><c:order val="$seriesIdx"/>""")
        sb.append("""<c:tx><c:v>$safeSeriesName</c:v></c:tx>""")
        if (isLine) {
            sb.append("""<c:spPr><a:ln w="28575"><a:solidFill><a:srgbClr val="${series.hexColor}"/></a:solidFill></a:ln></c:spPr>""")
        } else {
            sb.append("""<c:spPr><a:solidFill><a:srgbClr val="${series.hexColor}"/></a:solidFill></c:spPr>""")
        }
        sb.append("""<c:cat><c:strLit><c:ptCount val="$count"/>""")
        series.categories.forEachIndexed { ptIdx, cat ->
            sb.append("""<c:pt idx="$ptIdx"><c:v>${escapeXml(cat)}</c:v></c:pt>""")
        }
        sb.append("""</c:strLit></c:cat>""")

        sb.append("""<c:val><c:numLit><c:formatCode>General</c:formatCode><c:ptCount val="$count"/>""")
        series.values.forEachIndexed { ptIdx, num ->
            val v = String.format(Locale.US, "%.2f", if (num.isNaN() || num.isInfinite()) 0.0 else num)
            sb.append("""<c:pt idx="$ptIdx"><c:v>$v</c:v></c:pt>""")
        }
        sb.append("""</c:numLit></c:val>""")
        sb.append("""</c:ser>""")
    }

    private fun columnIndexToLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
