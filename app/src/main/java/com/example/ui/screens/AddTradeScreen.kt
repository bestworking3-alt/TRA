package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TradeEntity
import com.example.ui.TradeViewModel
import com.example.ui.components.InfoIconButton
import com.example.ui.info.InfoTopic
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.util.ExcelExportManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddTradeScreen(
    viewModel: TradeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var instrument by remember { mutableStateOf("NIFTY") }
    var customInstrument by remember { mutableStateOf("") }
    var side by remember { mutableStateOf("BUY") }
    var strategy by remember { mutableStateOf("Price Action") }

    // Option Strike State
    var optionType by remember { mutableStateOf("CE") }
    var strikePriceText by remember { mutableStateOf("24500") }

    // Price & Sizing Triad
    var entryText by remember { mutableStateOf("150.00") }
    var exitText by remember { mutableStateOf("185.00") }
    var quantityText by remember { mutableStateOf("25") }

    // Risk Boundary Parameters
    var plannedSlText by remember { mutableStateOf("130.00") }
    var actualSlText by remember { mutableStateOf("130.00") }
    var plannedTargetText by remember { mutableStateOf("200.00") }

    // Profit Giveback Leak Tracker
    var peakProfitSurrenderedText by remember { mutableStateOf("0.00") }

    // Exit Reason State
    var exitReason by remember { mutableStateOf("Target Reached (Plan Success)") }
    var showExitReasonSheet by remember { mutableStateOf(false) }
    val exitSheetState = rememberModalBottomSheetState()

    val exitReasonOptions = listOf(
        "Target Reached (Plan Success)",
        "Planned SL Hit (Acceptable Business Cost)",
        "Trailing SL Hit (Capital Protected)",
        "Panic Manual Exit (Psychological Premature Cut)",
        "Premature Profit Snatch (Fear Exit)",
        "Held Past Planned SL (Hope-Holding Zombie)",
        "System 3:15 PM Auto-Squareoff"
    )

    // High-Precision Date & Timestamps
    var entryTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var exitTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Master Process Switch & Behavioral Trigger Badges (Directly connected to Behavior Engine)
    var isPlanFollowed by remember { mutableStateOf(true) }
    var isFomo by remember { mutableStateOf(false) }
    var isRevenge by remember { mutableStateOf(false) }
    var isChased by remember { mutableStateOf(false) }
    var isEarlyEntry by remember { mutableStateOf(false) }
    var isLateEntry by remember { mutableStateOf(false) }
    var isSlMoved by remember { mutableStateOf(false) }
    var isExtraTrade by remember { mutableStateOf(false) }
    var isAveragedDown by remember { mutableStateOf(false) }

    // Additional Behavioral Engine Triggers (Directly wired into strategy/exitReason/notes/timestamps)
    var isTipFollowed by remember { mutableStateOf(false) }
    var isConfirmationBias by remember { mutableStateOf(false) }
    var isPriceAnchored by remember { mutableStateOf(false) }
    var isFearProfitSnatch by remember { mutableStateOf(false) }

    // 6 Psychological States
    var stateOfMind by remember { mutableStateOf("Calm & Focused (Optimal State)") }
    var showStateOfMindSheet by remember { mutableStateOf(false) }
    val stateOfMindSheetState = rememberModalBottomSheetState()

    val psychologicalStatesList = listOf(
        "Calm & Focused (Optimal State)",
        "Anxious / Rushed (High Stress)",
        "Overconfident (Post-Win Euphoria)",
        "Frustrated / Angry (Pre-Tilt State)",
        "Exhausted / Distracted (Cognitive Fatigue)",
        "Neutral (Routine Execution)"
    )

    // Tactile Sliders State
    var confidenceSlider by remember { mutableFloatStateOf(3f) } // 1..5
    var urgeSlider by remember { mutableFloatStateOf(1f) }       // 1..5

    var notes by remember { mutableStateOf("") }

    val instrumentsList = listOf("NIFTY", "BANKNIFTY", "FINNIFTY", "SENSEX", "EQUITY")
    val optionTypeList = listOf("CE", "PE", "NONE")
    val strategyList = listOf(
        "Price Action",
        "Breakout",
        "Pullback",
        "A+ Prime Setup",
        "Scalp",
        "Advisory / Tip Call"
    )

    // Dynamic In-Memory Calculations
    val entryPrice = entryText.toDoubleOrNull() ?: 0.0
    val exitPrice = exitText.toDoubleOrNull() ?: 0.0
    val quantity = quantityText.toIntOrNull() ?: 0
    val plannedSl = plannedSlText.toDoubleOrNull() ?: 0.0
    val actualSl = actualSlText.toDoubleOrNull() ?: plannedSl
    val plannedTarget = plannedTargetText.toDoubleOrNull() ?: 0.0
    val peakGiveback = peakProfitSurrenderedText.toDoubleOrNull() ?: 0.0
    val netPnL = (exitPrice - entryPrice) * quantity * (if (side == "BUY") 1.0 else -1.0)

    // Auto-detect if user entered an Actual SL that was widened beyond Planned SL
    val isActualSlWidened = remember(side, entryPrice, plannedSl, actualSl) {
        if (plannedSl <= 0.0 || actualSl <= 0.0 || plannedSl == actualSl) false
        else if (side == "BUY") actualSl < plannedSl
        else actualSl > plannedSl
    }
    val effectiveSlMoved = isSlMoved || isActualSlWidened

    val riskPerUnit = abs(entryPrice - plannedSl)
    val rewardPerUnit = abs(plannedTarget - entryPrice)
    val riskRewardFormatted = if (riskPerUnit > 0.0 && rewardPerUnit > 0.0) {
        "1:" + String.format(Locale.US, "%.1f", rewardPerUnit / riskPerUnit)
    } else {
        "1:1.0"
    }

    val anyMistakeTriggered = !isPlanFollowed || isFomo || isRevenge || isChased ||
            isEarlyEntry || isLateEntry || effectiveSlMoved || isExtraTrade ||
            isAveragedDown || isTipFollowed || isConfirmationBias ||
            isPriceAnchored || isFearProfitSnatch || peakGiveback > 0.0 ||
            exitReason.contains("Panic", ignoreCase = true) ||
            exitReason.contains("Fear", ignoreCase = true) ||
            exitReason.contains("Hope", ignoreCase = true)

    val effectivePlanFollowed = isPlanFollowed && !anyMistakeTriggered
    val isDisciplined = effectivePlanFollowed

    // Dynamic Real-Time Behavior Cost in ₹ (The Pain Mirror)
    val calculatedBehaviorCost: Double = when {
        isDisciplined && peakGiveback == 0.0 -> 0.0
        effectiveSlMoved && actualSl > 0.0 && plannedSl > 0.0 && netPnL < 0 -> {
            val plannedLoss = abs(entryPrice - plannedSl) * quantity
            val actualLoss = abs(netPnL)
            val extraLoss = (actualLoss - plannedLoss).coerceAtLeast(0.0)
            (if (extraLoss > 0) extraLoss else actualLoss) + peakGiveback
        }
        !isDisciplined && netPnL < 0 -> abs(netPnL) + peakGiveback
        peakGiveback > 0.0 -> peakGiveback
        else -> 0.0
    }

    val isFormValid = (entryPrice > 0) && (exitPrice > 0) && (quantity > 0)

    val strikeStep = when (instrument) {
        "NIFTY", "FINNIFTY" -> 50.0
        "BANKNIFTY", "SENSEX" -> 100.0
        else -> 10.0
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val isLockoutActive by viewModel.isLockoutActive.collectAsState()
    val isTiltActive by viewModel.isTiltGuardActive.collectAsState()
    val tiltRemainingSeconds by viewModel.tiltRemainingSeconds.collectAsState()
    val tiltMinutes = tiltRemainingSeconds / 60
    val tiltSecs = tiltRemainingSeconds % 60
    val tiltFormattedTime = String.format(Locale.US, "%02d:%02d", tiltMinutes, tiltSecs)

    // Helper to build the exact TradeEntity from current form inputs (used by both Save & Export Excel)
    fun buildCurrentTradeEntity(): TradeEntity {
        val finalInstrument = if (instrument == "EQUITY") customInstrument.ifBlank { "EQUITY" } else instrument
        val strikeVal = strikePriceText.toDoubleOrNull() ?: 0.0
        val structuredNotes = buildString {
            if (notes.isNotBlank()) append(notes.trim())
            if (isTipFollowed && !contains("telegram", ignoreCase = true) && !contains("tip", ignoreCase = true)) {
                if (isNotEmpty()) append(" | ")
                append("Telegram tip / advisory call followed")
            }
            if (isConfirmationBias && !contains("bias", ignoreCase = true)) {
                if (isNotEmpty()) append(" | ")
                append("Confirmation bias media/news")
            }
            if (isPriceAnchored && !contains("anchor", ignoreCase = true)) {
                if (isNotEmpty()) append(" | ")
                append("Price anchoring at entry cost basis")
            }
            if (isFearProfitSnatch && !contains("fear", ignoreCase = true)) {
                if (isNotEmpty()) append(" | ")
                append("Premature profit snatch due to fear")
            }
        }
        val finalExitReason = if (isFearProfitSnatch && !exitReason.contains("Fear", ignoreCase = true)) {
            "Premature Profit Snatch (Fear Exit)"
        } else {
            exitReason
        }
        val finalStrategy = if (isTipFollowed) "Advisory / Tip Call" else strategy

        return TradeEntity(
            instrument = finalInstrument,
            side = side,
            entryPrice = entryPrice,
            exitPrice = exitPrice,
            quantity = quantity,
            plannedSl = plannedSl,
            actualSl = actualSl,
            plannedTarget = plannedTarget,
            peakProfitSurrendered = peakGiveback,
            exitReason = finalExitReason,
            optionType = if (instrument != "EQUITY") optionType else "NONE",
            strikePrice = if (instrument != "EQUITY" && optionType != "NONE") strikeVal else 0.0,
            timestamp = exitTimestamp,
            entryTimestamp = entryTimestamp,
            exitTimestamp = exitTimestamp,
            isPlanFollowed = effectivePlanFollowed,
            isFomo = isFomo,
            isRevenge = isRevenge,
            isChased = isChased,
            isEarlyEntry = isEarlyEntry,
            isLateEntry = isLateEntry,
            isSlMoved = effectiveSlMoved,
            isExtraTrade = isExtraTrade,
            isAveragedDown = isAveragedDown,
            confidenceLevel = confidenceSlider.toInt(),
            urgeLevel = urgeSlider.toInt(),
            stateOfMind = stateOfMind,
            notes = structuredNotes,
            strategy = finalStrategy
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 16.dp)
            .testTag("add_trade_screen_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // Screen Title Header
        item {
            Column {
                Text(
                    text = "Add Execution & Risk Audit",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Log prices, risk boundaries, and behavioral triggers.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        if (isLockoutActive || isTiltActive) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(LeakRed.copy(alpha = 0.2f))
                        .border(1.5.dp, LeakRed, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                        .testTag("terminal_tilt_lockout_banner")
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = LeakRed,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TERMINAL TILT LOCKOUT ACTIVE",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LeakRed
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Psychological safety threshold breached ($tiltFormattedTime timeout). Trade submission is locked.",
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    lineHeight = 15.sp
                                )
                            }
                            InfoIconButton(
                                onClick = { viewModel.showInfo(InfoTopic.FUNC_TILT_GUARD) },
                                tint = LeakRed,
                                modifier = Modifier.size(34.dp),
                                contentDescription = "Tilt Guard Protocol Info"
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.openTiltModal() },
                            colors = ButtonDefaults.buttonColors(containerColor = LeakRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("open_tilt_guard_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OPEN EMERGENCY TILT GUARD & RESET ($tiltFormattedTime)",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // 1. INSTRUMENT, STRATEGY & ORDER STRUCTURE CARD
        item {
            AddTradeSectionCard(testTag = "instrument_order_structure_card") {
                AddTradeSectionHeader(
                    title = "INSTRUMENT & ORDER STRUCTURE",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_INSTRUMENT_ORDER) },
                    infoDescription = "Instrument & Order Structure Info"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Select Instrument",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    instrumentsList.forEach { item ->
                        val isSelected = instrument == item
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) DisciplineTint else ObsidianSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) DisciplineTint else ObsidianGlassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    instrument = item
                                    quantityText = when (item) {
                                        "NIFTY" -> "25"
                                        "BANKNIFTY" -> "15"
                                        "FINNIFTY" -> "25"
                                        "SENSEX" -> "10"
                                        else -> "1"
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("instrument_pill_$item")
                        ) {
                            Text(
                                text = item,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) ObsidianBackground else TextPrimary
                            )
                        }
                    }
                }

                if (instrument == "EQUITY") {
                    Spacer(modifier = Modifier.height(12.dp))
                    AddTradeLabeledTextField(
                        label = "Stock Symbol (e.g. RELIANCE)",
                        value = customInstrument,
                        onValueChange = { customInstrument = it },
                        keyboardType = KeyboardType.Text,
                        testTag = "custom_instrument_input"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Order Direction",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                        .testTag("side_split_selector")
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (side == "BUY") DisciplineTint else Color.Transparent)
                            .clickable { side = "BUY" }
                            .padding(vertical = 11.dp)
                            .testTag("side_buy_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "BUY (LONG)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (side == "BUY") Color(0xFF000000) else TextSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (side == "SELL") LeakRed else Color.Transparent)
                            .clickable { side = "SELL" }
                            .padding(vertical = 11.dp)
                            .testTag("side_sell_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SELL (SHORT)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (side == "SELL") Color(0xFFFFFFFF) else TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Strategy / Setup Classification",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    strategyList.forEach { strat ->
                        val isSelected = strategy == strat
                        val isTip = strat == "Advisory / Tip Call"
                        val activeBg = if (isTip) LeakRed else AccentIndigo
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) activeBg else ObsidianSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) activeBg else ObsidianGlassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    strategy = strat
                                    if (isTip) {
                                        isTipFollowed = true
                                        isPlanFollowed = false
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("strategy_pill_${strat.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = strat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // 2. OPTION TYPE & STRIKE MODULE (Cleanly separated header & controls)
        item {
            AddTradeSectionCard(testTag = "option_strike_module") {
                AddTradeSectionHeader(
                    title = "OPTION TYPE & STRIKE",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_OPTION_STRIKE) },
                    infoDescription = "Option Type & Strike Info"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Contract Type",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        optionTypeList.forEach { opt ->
                            val isSelected = optionType == opt
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) AccentIndigo else ObsidianSurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) AccentIndigo else ObsidianGlassBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { optionType = opt }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                                    .testTag("option_type_$opt")
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextSecondary
                                )
                            }
                        }
                    }
                }

                if (optionType != "NONE") {
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Strike Price (₹)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Step: ±${strikeStep.toInt()} pts",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val cur = strikePriceText.toDoubleOrNull() ?: 24500.0
                                    strikePriceText = "${(cur - strikeStep).coerceAtLeast(0.0).toInt()}"
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease Strike",
                                    tint = TextPrimary
                                )
                            }

                            OutlinedTextField(
                                value = strikePriceText,
                                onValueChange = { strikePriceText = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .width(104.dp)
                                    .testTag("strike_price_input")
                            )

                            IconButton(
                                onClick = {
                                    val cur = strikePriceText.toDoubleOrNull() ?: 24500.0
                                    strikePriceText = "${(cur + strikeStep).toInt()}"
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase Strike",
                                    tint = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. PRICE & SIZING TRIAD (Aligned 3-column inputs with top labels)
        item {
            val pnlColor = if (netPnL >= 0) DisciplineTint else LeakRed
            val prefix = if (netPnL > 0) "+₹" else if (netPnL < 0) "-₹" else "₹"
            val pnlFormatted = prefix + String.format(Locale.US, "%.2f", abs(netPnL))

            AddTradeSectionCard(testTag = "price_sizing_triad_card") {
                AddTradeSectionHeader(
                    title = "PRICE & SIZING TRIAD",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_PRICE_SIZING) },
                    infoDescription = "Price & Sizing Triad Info",
                    trailingBadge = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(pnlColor.copy(alpha = 0.16f))
                                .border(1.dp, pnlColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("dynamic_pnl_calculator_pill")
                        ) {
                            Text(
                                text = "NET P&L: $pnlFormatted",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = pnlColor
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AddTradeLabeledTextField(
                        label = "Entry Price (₹)",
                        value = entryText,
                        onValueChange = { entryText = it },
                        testTag = "entry_price_triad_input",
                        modifier = Modifier.weight(1f)
                    )

                    AddTradeLabeledTextField(
                        label = "Exit Price (₹)",
                        value = exitText,
                        onValueChange = { exitText = it },
                        testTag = "exit_price_triad_input",
                        modifier = Modifier.weight(1f)
                    )

                    AddTradeLabeledTextField(
                        label = "Quantity",
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        testTag = "quantity_triad_input",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. RISK BOUNDARY PARAMETERS (Aligned 3-column inputs with top labels — no squished inner labels)
        item {
            AddTradeSectionCard(testTag = "risk_boundary_card") {
                AddTradeSectionHeader(
                    title = "RISK BOUNDARY PARAMETERS",
                    icon = Icons.Outlined.Shield,
                    iconTint = DisciplineTint,
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_RISK_CALCULATOR) },
                    infoDescription = "Risk & Position Sizing Calculator Info",
                    trailingBadge = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(DisciplineTint.copy(alpha = 0.16f))
                                .border(1.dp, DisciplineTint.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("dynamic_rr_display")
                        ) {
                            Text(
                                text = "$riskRewardFormatted R:R",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = DisciplineTint
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AddTradeLabeledTextField(
                        label = "Planned SL (₹)",
                        value = plannedSlText,
                        onValueChange = { plannedSlText = it },
                        testTag = "planned_sl_input",
                        modifier = Modifier.weight(1f)
                    )

                    AddTradeLabeledTextField(
                        label = "Actual SL (₹)",
                        value = actualSlText,
                        onValueChange = {
                            actualSlText = it
                            val newActual = it.toDoubleOrNull() ?: 0.0
                            val pSl = plannedSlText.toDoubleOrNull() ?: 0.0
                            if (pSl > 0.0 && newActual > 0.0) {
                                val widened = if (side == "BUY") newActual < pSl else newActual > pSl
                                if (widened) {
                                    isSlMoved = true
                                    isPlanFollowed = false
                                }
                            }
                        },
                        testTag = "actual_sl_input",
                        modifier = Modifier.weight(1f)
                    )

                    AddTradeLabeledTextField(
                        label = "Target (₹)",
                        value = plannedTargetText,
                        onValueChange = { plannedTargetText = it },
                        testTag = "planned_target_input",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isActualSlWidened) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "⚠️ Actual SL is wider than Planned SL — 'SL Moved Away' trigger automatically linked.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarningAmber
                    )
                }
            }
        }

        // 5. PROFIT GIVEBACK TRACKER
        item {
            AddTradeSectionCard(testTag = "profit_giveback_card") {
                AddTradeSectionHeader(
                    title = "PROFIT GIVEBACK TRACKER",
                    icon = Icons.AutoMirrored.Outlined.TrendingDown,
                    iconTint = LeakRed,
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_PROFIT_GIVEBACK) },
                    infoDescription = "Profit Giveback Tracker Info"
                )

                Spacer(modifier = Modifier.height(12.dp))

                AddTradeLabeledTextField(
                    label = "Peak Unrealized Profit Surrendered (₹)",
                    value = peakProfitSurrenderedText,
                    onValueChange = {
                        peakProfitSurrenderedText = it
                        val v = it.toDoubleOrNull() ?: 0.0
                        if (v > 0.0) {
                            isPlanFollowed = false
                        }
                    },
                    accentColor = LeakRed,
                    testTag = "peak_profit_giveback_input"
                )
            }
        }

        // 6. EXIT REASON SELECTOR
        item {
            AddTradeSectionCard(
                testTag = "exit_reason_selector_card",
                onClick = { showExitReasonSheet = true }
            ) {
                AddTradeSectionHeader(
                    title = "EXIT REASON",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_EXIT_REASON) },
                    infoDescription = "Exit Reason Info"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = exitReason,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selected_exit_reason_text")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Change ↓",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DisciplineTint
                    )
                }
            }
        }

        // 7. EXECUTION TIMESTAMPS
        item {
            AddTradeSectionCard(testTag = "timestamps_module_card") {
                AddTradeSectionHeader(
                    title = "EXECUTION TIMESTAMPS",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_TIMESTAMPS) },
                    infoDescription = "Execution Timestamps Info"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurfaceElevated)
                            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                showHighContrastDateTimePicker(
                                    context = context,
                                    initialMillis = entryTimestamp,
                                    onDateTimeSelected = { entryTimestamp = it }
                                )
                            }
                            .padding(12.dp)
                            .testTag("entry_timestamp_picker")
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = DisciplineTint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Entry Time",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dateFormat.format(Date(entryTimestamp)),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianSurfaceElevated)
                            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                showHighContrastDateTimePicker(
                                    context = context,
                                    initialMillis = exitTimestamp,
                                    onDateTimeSelected = { exitTimestamp = it }
                                )
                            }
                            .padding(12.dp)
                            .testTag("exit_timestamp_picker")
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = AccentIndigo,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Exit Time",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dateFormat.format(Date(exitTimestamp)),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // 8. 1-TAP BEHAVIORAL AUDIT & CONNECTED BEHAVIOR TRIGGERS
        item {
            AddTradeSectionCard(testTag = "behavioral_audit_section_card") {
                AddTradeSectionHeader(
                    title = "1-TAP BEHAVIORAL AUDIT",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_PRE_CHECKLIST) },
                    infoDescription = "Behavioral Audit & Checklist Info"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Was Your Trading Plan 100% Respected?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianBackground)
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (effectivePlanFollowed) DisciplineTint else Color.Transparent)
                                    .clickable {
                                        isPlanFollowed = true
                                        isFomo = false
                                        isRevenge = false
                                        isChased = false
                                        isEarlyEntry = false
                                        isLateEntry = false
                                        isSlMoved = false
                                        isExtraTrade = false
                                        isAveragedDown = false
                                        isTipFollowed = false
                                        isConfirmationBias = false
                                        isPriceAnchored = false
                                        isFearProfitSnatch = false
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("master_switch_yes"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (effectivePlanFollowed) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF000000),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "YES (100% PLAN)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (effectivePlanFollowed) Color(0xFF000000) else TextSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (!effectivePlanFollowed) LeakRed else Color.Transparent)
                                    .clickable { isPlanFollowed = false }
                                    .padding(vertical = 10.dp)
                                    .testTag("master_switch_no"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "NO (RULE LEAK)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (!effectivePlanFollowed) Color(0xFFFFFFFF) else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "BEHAVIORAL MISTAKE TRIGGERS (DIRECTLY FEEDS REPORT)",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                val badgeList = listOf(
                    MistakeBadgeData("FOMO Trigger", "Chased green/red move", isFomo, "mistake_badge_fomo_trigger") {
                        isFomo = !isFomo
                        if (isFomo) isPlanFollowed = false
                    },
                    MistakeBadgeData("Revenge Trade", "Impulse re-entry after loss", isRevenge, "mistake_badge_revenge_trade") {
                        isRevenge = !isRevenge
                        if (isRevenge) isPlanFollowed = false
                    },
                    MistakeBadgeData("Chased Entry", ">1.5% past entry zone", isChased, "mistake_badge_chased_entry") {
                        isChased = !isChased
                        if (isChased) isPlanFollowed = false
                    },
                    MistakeBadgeData("Early Entry", "Jumped before candle close", isEarlyEntry, "mistake_badge_early_entry") {
                        isEarlyEntry = !isEarlyEntry
                        if (isEarlyEntry) isPlanFollowed = false
                    },
                    MistakeBadgeData("Late Entry", "Hesitated, entered late", isLateEntry, "mistake_badge_late_entry") {
                        isLateEntry = !isLateEntry
                        if (isLateEntry) isPlanFollowed = false
                    },
                    MistakeBadgeData("SL Moved Away", "Widened stop to avoid loss", effectiveSlMoved, "mistake_badge_sl_moved_away") {
                        isSlMoved = !isSlMoved
                        if (isSlMoved) isPlanFollowed = false
                    },
                    MistakeBadgeData("Extra Trade", "Broke daily trade quota", isExtraTrade, "mistake_badge_extra_trade") {
                        isExtraTrade = !isExtraTrade
                        if (isExtraTrade) isPlanFollowed = false
                    },
                    MistakeBadgeData("Averaged Down", "Added qty to losing position", isAveragedDown, "mistake_badge_averaged_down") {
                        isAveragedDown = !isAveragedDown
                        if (isAveragedDown) isPlanFollowed = false
                    },
                    MistakeBadgeData("Fear Profit Cut", "Snatched tiny profit early", isFearProfitSnatch, "mistake_badge_fear_profit_cut") {
                        isFearProfitSnatch = !isFearProfitSnatch
                        if (isFearProfitSnatch) {
                            isPlanFollowed = false
                            exitReason = "Premature Profit Snatch (Fear Exit)"
                        }
                    },
                    MistakeBadgeData("Tip / Herd Call", "Followed Telegram or tip", isTipFollowed, "mistake_badge_tip_herd_call") {
                        isTipFollowed = !isTipFollowed
                        if (isTipFollowed) {
                            isPlanFollowed = false
                            strategy = "Advisory / Tip Call"
                        }
                    },
                    MistakeBadgeData("Confirmation Bias", "Ignored chart invalidation", isConfirmationBias, "mistake_badge_confirmation_bias") {
                        isConfirmationBias = !isConfirmationBias
                        if (isConfirmationBias) isPlanFollowed = false
                    },
                    MistakeBadgeData("Price Anchoring", "Fixated on entry price", isPriceAnchored, "mistake_badge_price_anchoring") {
                        isPriceAnchored = !isPriceAnchored
                        if (isPriceAnchored) isPlanFollowed = false
                    }
                )

                val chunkedBadges = badgeList.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chunkedBadges.forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { badge ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (badge.isActive) LeakRed.copy(alpha = 0.18f)
                                            else ObsidianSurfaceElevated
                                        )
                                        .border(
                                            1.dp,
                                            if (badge.isActive) LeakRed.copy(alpha = 0.6f)
                                            else ObsidianGlassBorder,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { badge.onToggle() }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag(badge.testTag)
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = badge.title,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (badge.isActive) Color(0xFFFF6961) else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (badge.isActive) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFF6961),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = badge.subtitle,
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            lineHeight = 13.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. STATE OF MIND SELECTOR CARD
        item {
            AddTradeSectionCard(
                testTag = "state_of_mind_card",
                onClick = { showStateOfMindSheet = true }
            ) {
                AddTradeSectionHeader(
                    title = "STATE OF MIND (PSYCHOLOGY)",
                    icon = Icons.Outlined.Psychology,
                    iconTint = AccentIndigo,
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_STATE_OF_MIND) },
                    infoDescription = "State of Mind Info"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stateOfMind,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selected_state_of_mind_text")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Change ↓",
                        fontSize = 12.sp,
                        color = AccentIndigo,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 10. CONVICTION & DOPAMINE METERS CARD
        item {
            AddTradeSectionCard(testTag = "tactile_sliders_card") {
                AddTradeSectionHeader(
                    title = "CONVICTION & DOPAMINE METERS",
                    onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_CONVICTION_DOPAMINE) },
                    infoDescription = "Conviction & Dopamine Meters Info"
                )

                Spacer(modifier = Modifier.height(14.dp))

                val confLabel = when (confidenceSlider.toInt()) {
                    1 -> "1: Zero Conviction"
                    2 -> "2: Low Conviction"
                    3 -> "3: Moderate Conviction"
                    4 -> "4: Strong Conviction"
                    else -> "5: Supreme Conviction"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Confidence Level",
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = confLabel,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = DisciplineTint
                    )
                }

                Slider(
                    value = confidenceSlider,
                    onValueChange = { confidenceSlider = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = DisciplineTint,
                        activeTrackColor = DisciplineTint,
                        inactiveTrackColor = ObsidianGlassBorder
                    ),
                    modifier = Modifier.testTag("confidence_slider")
                )

                Spacer(modifier = Modifier.height(10.dp))

                val urgeLabel = when (urgeSlider.toInt()) {
                    1 -> "1: Patiently Waited"
                    2 -> "2: Slight Impatience"
                    3 -> "3: Moderate Urge"
                    4 -> "4: High Urge"
                    else -> "5: Compulsive Itch"
                }

                val urgeColor = when (urgeSlider.toInt()) {
                    1, 2 -> DisciplineTint
                    3 -> WarningAmber
                    else -> LeakRed
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Urge to Trade (Dopamine)",
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = urgeLabel,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = urgeColor
                    )
                }

                Slider(
                    value = urgeSlider,
                    onValueChange = {
                        urgeSlider = it
                        if (it >= 5f) isPlanFollowed = false
                    },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = urgeColor,
                        activeTrackColor = urgeColor,
                        inactiveTrackColor = ObsidianGlassBorder
                    ),
                    modifier = Modifier.testTag("urge_slider")
                )
            }
        }

        // 11. THE PAIN MIRROR (REAL-TIME BEHAVIOR COST IN ₹)
        item {
            val isCostZero = calculatedBehaviorCost == 0.0 && isDisciplined
            val costCardBg = if (isCostZero) DisciplineTint.copy(alpha = 0.12f) else LeakRed.copy(alpha = 0.15f)
            val costCardBorder = if (isCostZero) DisciplineTint.copy(alpha = 0.35f) else LeakRed.copy(alpha = 0.45f)
            val costTextColor = if (isCostZero) DisciplineTint else LeakRed

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(costCardBg)
                    .border(1.dp, costCardBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("pain_mirror_behavior_cost_card")
            ) {
                Column {
                    AddTradeSectionHeader(
                        title = "THE PAIN MIRROR",
                        icon = if (isCostZero) Icons.Outlined.CheckCircle else Icons.Outlined.ReportProblem,
                        iconTint = costTextColor,
                        titleColor = costTextColor,
                        onInfoClick = { viewModel.showInfo(InfoTopic.FUNC_PAIN_MIRROR) },
                        infoDescription = "Pain Mirror Info",
                        trailingBadge = {
                            Text(
                                text = if (calculatedBehaviorCost == 0.0) "₹0.00" else "-₹${String.format(Locale.US, "%.2f", calculatedBehaviorCost)}",
                                fontSize = 17.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = costTextColor,
                                modifier = Modifier.testTag("realtime_behavior_cost_value")
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isCostZero) {
                            "Behavior Cost: ₹0.00 (Disciplined Execution). No capital sacrificed to emotional leaks."
                        } else {
                            "Behavior Leak Cost: ₹${String.format(Locale.US, "%.2f", calculatedBehaviorCost)}. Triggered rule breaches will be logged directly to your Behavioral Audit Report."
                        },
                        fontSize = 12.sp,
                        color = TextPrimary,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // 12. EXECUTION NOTES + EXPORT EXCEL (THIS TRADE) + SAVE EXECUTION & PSYCHOLOGY
        item {
            AddTradeSectionCard(testTag = "notes_and_submit_card") {
                AddTradeLabeledTextField(
                    label = "Strategy / Execution Notes (Optional)",
                    value = notes,
                    onValueChange = { notes = it },
                    keyboardType = KeyboardType.Text,
                    singleLine = false,
                    testTag = "notes_input"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Export Excel (This Trade) Button — right above "Save Execution & Psychology"
                OutlinedButton(
                    onClick = {
                        if (isFormValid) {
                            val currentTrade = buildCurrentTradeEntity()
                            ExcelExportManager.exportSingleTradeToExcel(context, currentTrade)
                        }
                    },
                    enabled = isFormValid,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, AccentIndigo),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AccentIndigo.copy(alpha = 0.14f),
                        contentColor = TextPrimary,
                        disabledContainerColor = ObsidianSurfaceElevated,
                        disabledContentColor = TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("export_this_trade_excel_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileDownload,
                        contentDescription = null,
                        tint = AccentIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Export Excel (This Trade)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary Save Execution & Psychology Button
                Button(
                    onClick = {
                        if (isFormValid) {
                            val newTrade = buildCurrentTradeEntity()
                            viewModel.saveTrade(newTrade)
                        }
                    },
                    enabled = isFormValid && !isLockoutActive && !isTiltActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DisciplineTint,
                        contentColor = ObsidianBackground,
                        disabledContainerColor = if (isLockoutActive || isTiltActive) LeakRed.copy(alpha = 0.25f) else ObsidianGlassBorder,
                        disabledContentColor = if (isLockoutActive || isTiltActive) LeakRed else TextSecondary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_trade_button")
                ) {
                    Icon(
                        imageVector = if (isLockoutActive || isTiltActive) Icons.Outlined.Shield else Icons.Default.Save,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLockoutActive || isTiltActive) "SUBMISSION LOCKED (TILT PROTOCOL ACTIVE)" else "Save Execution & Psychology",
                        fontSize = 14.sp,
                        fontFamily = if (isLockoutActive || isTiltActive) FontFamily.Monospace else FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(96.dp)) }
    }

    // Exit Reason Native Sheet Modal
    if (showExitReasonSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExitReasonSheet = false },
            sheetState = exitSheetState,
            containerColor = ObsidianSurface,
            scrimColor = ObsidianBackground.copy(alpha = 0.7f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .testTag("exit_reason_sheet")
            ) {
                Text(
                    text = "SELECT EXIT REASON",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                exitReasonOptions.forEach { option ->
                    val isSelected = exitReason == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) DisciplineTint.copy(alpha = 0.15f) else ObsidianGlassBorder.copy(alpha = 0.5f))
                            .clickable {
                                exitReason = option
                                if (option.contains("Panic", ignoreCase = true) ||
                                    option.contains("Fear", ignoreCase = true) ||
                                    option.contains("Hope", ignoreCase = true)
                                ) {
                                    isPlanFollowed = false
                                }
                                showExitReasonSheet = false
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DisciplineTint else TextPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        if (isSelected) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = DisciplineTint)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // State of Mind Native Sheet Modal
    if (showStateOfMindSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStateOfMindSheet = false },
            sheetState = stateOfMindSheetState,
            containerColor = ObsidianSurface,
            scrimColor = ObsidianBackground.copy(alpha = 0.7f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .testTag("state_of_mind_sheet")
            ) {
                Text(
                    text = "SELECT PSYCHOLOGICAL STATE",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                psychologicalStatesList.forEach { stateItem ->
                    val isSelected = stateOfMind == stateItem
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) AccentIndigo.copy(alpha = 0.2f) else ObsidianGlassBorder.copy(alpha = 0.5f))
                            .clickable {
                                stateOfMind = stateItem
                                showStateOfMindSheet = false
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stateItem,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) AccentIndigo else TextPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        if (isSelected) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = AccentIndigo)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AddTradeSectionCard(
    testTag: String,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val clickMod = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(22.dp))
            .then(clickMod)
            .padding(18.dp)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun AddTradeSectionHeader(
    title: String,
    onInfoClick: () -> Unit,
    infoDescription: String,
    icon: ImageVector? = null,
    iconTint: Color = DisciplineTint,
    titleColor: Color = TextSecondary,
    trailingBadge: (@Composable () -> Unit)? = null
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
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = title,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (trailingBadge != null) {
                trailingBadge()
            }
            InfoIconButton(
                onClick = onInfoClick,
                tint = if (icon != null) iconTint else TextSecondary,
                modifier = Modifier.size(32.dp),
                contentDescription = infoDescription
            )
        }
    }
}

@Composable
private fun AddTradeLabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    singleLine: Boolean = true,
    accentColor: Color = DisciplineTint
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            textStyle = TextStyle(
                fontSize = 14.sp,
                fontFamily = if (keyboardType == KeyboardType.Text) FontFamily.Default else FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = ObsidianGlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = ObsidianSurfaceElevated,
                unfocusedContainerColor = ObsidianSurfaceElevated
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

private data class MistakeBadgeData(
    val title: String,
    val subtitle: String,
    val isActive: Boolean,
    val testTag: String,
    val onToggle: () -> Unit
)

private fun showHighContrastDateTimePicker(
    context: android.content.Context,
    initialMillis: Long,
    onDateTimeSelected: (Long) -> Unit
) {
    val cal = Calendar.getInstance().apply { timeInMillis = initialMillis }
    val dateDialog = DatePickerDialog(
        context,
        android.R.style.Theme_Material_Light_Dialog_Alert,
        { _, year, month, day ->
            val timeDialog = TimePickerDialog(
                context,
                android.R.style.Theme_Material_Light_Dialog_Alert,
                { _, hour, min ->
                    val newCal = Calendar.getInstance().apply {
                        set(year, month, day, hour, min)
                    }
                    onDateTimeSelected(newCal.timeInMillis)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            )
            timeDialog.setOnShowListener {
                timeDialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE)?.apply {
                    setTextColor(android.graphics.Color.parseColor("#059669"))
                    text = "OK"
                }
                timeDialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE)?.apply {
                    setTextColor(android.graphics.Color.parseColor("#DC2626"))
                    text = "CANCEL"
                }
            }
            timeDialog.show()
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    )
    dateDialog.setOnShowListener {
        dateDialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE)?.apply {
            setTextColor(android.graphics.Color.parseColor("#059669"))
            text = "NEXT"
        }
        dateDialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE)?.apply {
            setTextColor(android.graphics.Color.parseColor("#DC2626"))
            text = "CANCEL"
        }
    }
    dateDialog.show()
}
