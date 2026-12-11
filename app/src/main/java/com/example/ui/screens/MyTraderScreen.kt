package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import kotlinx.coroutines.delay

private data class ActiveArchetype(
    val title: String,
    val badge: String,
    val summary: String,
    val accent: Color
)

private data class ArchetypeRowItem(
    val title: String,
    val evidence: String,
    val countLabel: String,
    val rupeeImpact: String,
    val accent: Color,
    val isDominant: Boolean
)

@Composable
fun MyTraderScreen(
    viewModel: TradeViewModel,
    modifier: Modifier = Modifier
) {
    val trades by viewModel.trades.collectAsState()
    val disciplineIndex by viewModel.disciplineIndex.collectAsState()
    val startingCapital by viewModel.startingCapital.collectAsState()
    val riskPct by viewModel.riskPercentPerTrade.collectAsState()
    val dailyLossLimit by viewModel.dailyLossLimit.collectAsState()
    val dailyQuotaLimit by viewModel.dailyQuotaLimit.collectAsState()
    val isLockoutEnabled by viewModel.isTerminalLockoutEnabled.collectAsState()
    val tradingRules by viewModel.userRules.collectAsState()

    val totalNetPnL = remember(trades) { trades.sumOf { it.netPnL } }
    val liveBalance = startingCapital + totalNetPnL

    // Step-by-step Capital & Risk Form State
    var capitalInput by remember(startingCapital) { mutableStateOf(String.format("%.0f", startingCapital)) }
    var riskSlider by remember(riskPct) { mutableFloatStateOf(riskPct.toFloat().coerceIn(0.5f, 5.0f)) }
    var dailyLossInput by remember(dailyLossLimit) { mutableStateOf(String.format("%.0f", dailyLossLimit)) }
    var showSavedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(showSavedBanner) {
        if (showSavedBanner) {
            delay(2000L)
            showSavedBanner = false
        }
    }

    // Position Size Calculator State
    var calcCapitalText by remember(startingCapital) { mutableStateOf(String.format("%.0f", startingCapital)) }
    var calcRiskPctText by remember(riskPct) { mutableStateOf(String.format("%.1f", riskPct)) }
    var calcSlPointsText by remember { mutableStateOf("20") }

    // Custom Rule Dialog & Reset Dialog State
    var showAddRuleDialog by remember { mutableStateOf(false) }
    var newRuleText by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }

    val activeArchetype = remember(trades, disciplineIndex) {
        detectActiveArchetype(trades, disciplineIndex)
    }

    val previewCapital = capitalInput.toDoubleOrNull() ?: startingCapital
    val previewRiskPerTrade = previewCapital * (riskSlider.toDouble() / 100.0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 16.dp)
            .testTag("my_trader_screen_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // Screen Title
        item {
            Column {
                Text(
                    text = "My Trader Profile",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "Simple risk setup, sizing tool & personal trading rules.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        // 1. SINGLE ACTIVE TRADER ARCHETYPE CARD (No 5-card clutter)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, activeArchetype.accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("active_trader_archetype_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(activeArchetype.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Psychology,
                                    contentDescription = null,
                                    tint = activeArchetype.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "CURRENT TRADER ARCHETYPE",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = activeArchetype.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = activeArchetype.accent
                                )
                            }
                        }

                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.FUNC_TRADER_ARCHETYPE) },
                            tint = activeArchetype.accent,
                            contentDescription = "Trader Archetype Info"
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = activeArchetype.summary,
                        fontSize = 12.sp,
                        color = TextPrimary,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatMiniPill(label = activeArchetype.badge, tint = activeArchetype.accent)
                        StatMiniPill(label = "$disciplineIndex% Discipline", tint = DisciplineTint)
                        StatMiniPill(label = "${trades.size} Trades", tint = AccentIndigo)
                    }
                }
            }
        }

        // 1B. THE 5 BEHAVIORAL ARCHETYPES BREAKDOWN (Requested by user with (i) button)
        item {
            val earlyTrades = trades.filter { it.isEarlyEntry }
            val chaserTrades = trades.filter { it.isFomo || it.isChased }
            val profitGiverTrades = trades.filter { it.peakProfitSurrendered > 0 || it.isSlMoved }
            val revengeTrades = trades.filter { it.isRevenge || it.isExtraTrade }
            val ruleFollowerTrades = trades.filter { it.isDisciplined }

            val archetypesList = listOf(
                ArchetypeRowItem(
                    title = "THE RULE FOLLOWER",
                    evidence = "100% adherence to planned entry, Stop Loss, and position sizing.",
                    countLabel = "${ruleFollowerTrades.size} Pure Trades",
                    rupeeImpact = "Protected: +₹${String.format("%,.0f", ruleFollowerTrades.filter { it.netPnL > 0 }.sumOf { it.netPnL })}",
                    accent = DisciplineTint,
                    isDominant = activeArchetype.title.contains("Rule Follower", ignoreCase = true)
                ),
                ArchetypeRowItem(
                    title = "THE EARLY ENTRANT",
                    evidence = "Jumping into setups 1–3 minutes before candle closure confirmation.",
                    countLabel = "${earlyTrades.size} Incidents",
                    rupeeImpact = "-₹${String.format("%,.0f", earlyTrades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) })}",
                    accent = AccentIndigo,
                    isDominant = activeArchetype.title.contains("Early Entrant", ignoreCase = true)
                ),
                ArchetypeRowItem(
                    title = "THE CHASER",
                    evidence = "Entering extended candles outside predetermined entry zones (FOMO).",
                    countLabel = "${chaserTrades.size} Incidents",
                    rupeeImpact = "-₹${String.format("%,.0f", chaserTrades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) })}",
                    accent = WarningAmber,
                    isDominant = activeArchetype.title.contains("Chaser", ignoreCase = true)
                ),
                ArchetypeRowItem(
                    title = "THE PROFIT GIVER",
                    evidence = "Allowing open MTM gains to reverse or shifting Stop Loss wider.",
                    countLabel = "${profitGiverTrades.size} Incidents",
                    rupeeImpact = "-₹${String.format("%,.0f", profitGiverTrades.sumOf { it.peakProfitSurrendered + if (it.netPnL < 0) kotlin.math.abs(it.netPnL) else 0.0 })}",
                    accent = WarningAmber,
                    isDominant = activeArchetype.title.contains("Profit Giver", ignoreCase = true)
                ),
                ArchetypeRowItem(
                    title = "THE REVENGE TRADER",
                    evidence = "Aggressive re-entry or over-trading immediately following a loss.",
                    countLabel = "${revengeTrades.size} Incidents",
                    rupeeImpact = "-₹${String.format("%,.0f", revengeTrades.filter { it.netPnL < 0 }.sumOf { kotlin.math.abs(it.netPnL) })}",
                    accent = LeakRed,
                    isDominant = activeArchetype.title.contains("Revenge", ignoreCase = true)
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("five_behavioral_archetypes_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Psychology,
                                contentDescription = null,
                                tint = AccentIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "THE 5 BEHAVIORAL ARCHETYPES",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 1.sp
                            )
                        }
                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.FUNC_TRADER_ARCHETYPE) },
                            tint = AccentIndigo,
                            contentDescription = "The 5 Behavioral Archetypes Info"
                        )
                    }

                    archetypesList.forEach { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (item.isDominant) item.accent.copy(alpha = 0.12f)
                                    else ObsidianSurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (item.isDominant) item.accent.copy(alpha = 0.5f) else ObsidianGlassBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (item.isDominant) item.accent else TextPrimary
                                        )
                                        if (item.isDominant) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            StatMiniPill(label = "ACTIVE", tint = item.accent)
                                        }
                                    }
                                    Text(
                                        text = item.countLabel,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = item.accent
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.evidence,
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Cumulative Impact",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = item.rupeeImpact,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = item.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. SIMPLE STEP-BY-STEP CAPITAL & RISK SETUP (Synced to Home Screen)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("capital_risk_setup_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = DisciplineTint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "CAPITAL & RISK SETUP",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Live Balance: ₹${String.format("%,.0f", liveBalance)}",
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (liveBalance >= startingCapital) DisciplineTint else LeakRed
                                )
                            }
                        }

                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.TAB_MY_TRADER) },
                            contentDescription = "Capital & Risk Setup Info"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Step 1: Starting Capital
                    StepLabel(step = "1", title = "Trading Capital (₹)")
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = capitalInput,
                        onValueChange = { capitalInput = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("e.g. 100000", color = TextSecondary) },
                        colors = darkFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("starting_capital_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Step 2: Risk Per Trade %
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepLabel(step = "2", title = "Risk Per Trade")
                        Text(
                            text = "${String.format("%.1f", riskSlider)}%  (Max ₹${String.format("%,.0f", previewRiskPerTrade)})",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarningAmber
                        )
                    }
                    Slider(
                        value = riskSlider,
                        onValueChange = { riskSlider = it },
                        valueRange = 0.5f..5.0f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = WarningAmber,
                            activeTrackColor = WarningAmber,
                            inactiveTrackColor = ObsidianGlassBorder
                        ),
                        modifier = Modifier.testTag("risk_percent_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Step 3: Daily Loss Limit & Daily Trade Quota
                    StepLabel(step = "3", title = "Daily Safety Limits")
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = dailyLossInput,
                            onValueChange = { dailyLossInput = it },
                            label = { Text("Daily Loss Limit ₹", color = TextSecondary, fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = darkFieldColors(),
                            modifier = Modifier.weight(1.2f).testTag("daily_loss_limit_input")
                        )

                        // Inline Daily Trade Quota Stepper
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(14.dp))
                                .padding(vertical = 8.dp, horizontal = 6.dp)
                        ) {
                            Text(text = "Max Trades/Day", fontSize = 10.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease quota",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianGlassBorder)
                                        .clickable { viewModel.setDailyQuota(dailyQuotaLimit - 1) }
                                        .padding(4.dp)
                                )
                                Text(
                                    text = "$dailyQuotaLimit",
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DisciplineTint
                                )
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase quota",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianGlassBorder)
                                        .clickable { viewModel.setDailyQuota(dailyQuotaLimit + 1) }
                                        .padding(4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Save Risk Settings Button
                    Button(
                        onClick = {
                            val cap = capitalInput.toDoubleOrNull()?.coerceAtLeast(1000.0) ?: startingCapital
                            val dLimit = dailyLossInput.toDoubleOrNull()?.coerceAtLeast(100.0) ?: dailyLossLimit
                            viewModel.updateCapitalArchitecture(
                                startingCap = cap,
                                riskPct = riskSlider.toDouble(),
                                dailyLoss = dLimit,
                                maxTrades = dailyQuotaLimit,
                                lockoutEnabled = isLockoutEnabled
                            )
                            showSavedBanner = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DisciplineTint,
                            contentColor = ObsidianBackground
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_risk_settings_btn")
                    ) {
                        Icon(
                            imageVector = if (showSavedBanner) Icons.Outlined.CheckCircle else Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showSavedBanner) "Risk Settings Synced to Home" else "Save Risk Settings",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // 3. POSITION SIZE RISK CALCULATOR
        item {
            val cCap = calcCapitalText.toDoubleOrNull() ?: 0.0
            val cRisk = calcRiskPctText.toDoubleOrNull() ?: 0.0
            val cSl = calcSlPointsText.toDoubleOrNull() ?: 0.0
            val maxRiskInr = cCap * (cRisk / 100.0)
            val safeQty = if (cSl > 0.0) (maxRiskInr / cSl).toInt() else 0

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("position_size_calculator_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = AccentIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "POSITION SIZE CALCULATOR",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 1.sp
                            )
                        }

                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.FUNC_RISK_CALCULATOR) },
                            tint = AccentIndigo,
                            contentDescription = "Position Size Calculator Info"
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = calcCapitalText,
                            onValueChange = { calcCapitalText = it },
                            label = { Text("Capital ₹", color = TextSecondary, fontSize = 10.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = darkFieldColors(),
                            modifier = Modifier.weight(1.2f).testTag("calc_capital_input")
                        )
                        OutlinedTextField(
                            value = calcRiskPctText,
                            onValueChange = { calcRiskPctText = it },
                            label = { Text("Risk %", color = TextSecondary, fontSize = 10.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = darkFieldColors(),
                            modifier = Modifier.weight(0.9f).testTag("calc_risk_input")
                        )
                        OutlinedTextField(
                            value = calcSlPointsText,
                            onValueChange = { calcSlPointsText = it },
                            label = { Text("SL Pts", color = TextSecondary, fontSize = 10.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = darkFieldColors(),
                            modifier = Modifier.weight(0.9f).testTag("calc_sl_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarningAmber.copy(alpha = 0.12f))
                                .border(1.dp, WarningAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(text = "Max Risk Allowed", fontSize = 10.sp, color = TextSecondary)
                                Text(
                                    text = "₹${String.format("%,.0f", maxRiskInr)}",
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = WarningAmber
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DisciplineTint.copy(alpha = 0.12f))
                                .border(1.dp, DisciplineTint.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(text = "Safe Quantity", fontSize = 10.sp, color = TextSecondary)
                                Text(
                                    text = "$safeQty units",
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DisciplineTint,
                                    modifier = Modifier.testTag("calc_safe_qty_output")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. MY NON-NEGOTIABLE TRADING RULES (+ ADD CUSTOM RULE & DELETE)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("non_negotiable_rules_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Outlined.Checklist,
                                contentDescription = null,
                                tint = DisciplineTint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MY TRADING RULES (${tradingRules.size})",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 1.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InfoIconButton(
                                onClick = { viewModel.showInfo(InfoTopic.FUNC_TRADING_RULES) },
                                contentDescription = "Trading Rules Info"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DisciplineTint)
                                    .clickable { showAddRuleDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("add_custom_rule_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Custom Rule",
                                        tint = ObsidianBackground,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Add Rule",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ObsidianBackground
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (tradingRules.isEmpty()) {
                        Text(
                            text = "No rules yet. Tap + Add Rule to write your personal trading discipline checklist.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        tradingRules.forEachIndexed { index, rule ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (rule.isCompleted) DisciplineTint.copy(alpha = 0.12f)
                                        else ObsidianSurfaceElevated
                                    )
                                    .border(
                                        1.dp,
                                        if (rule.isCompleted) DisciplineTint.copy(alpha = 0.4f) else ObsidianGlassBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { viewModel.toggleRule(index) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("trading_rule_row_$index"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (rule.isCompleted) DisciplineTint else Color.Transparent)
                                        .border(
                                            1.5.dp,
                                            if (rule.isCompleted) DisciplineTint else TextSecondary,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (rule.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = ObsidianBackground,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = rule.title,
                                    fontSize = 13.sp,
                                    fontWeight = if (rule.isCompleted) FontWeight.Bold else FontWeight.Medium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = { viewModel.removeRule(index) },
                                    modifier = Modifier.size(32.dp).testTag("delete_rule_btn_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete Rule",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. CLEAN JOURNAL DATA & RESET CARD (Zero technical jargon)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, LeakRed.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
                    .padding(18.dp)
                    .testTag("journal_reset_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "JOURNAL DATA & FRESH START",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${trades.size} trade(s) saved privately on this device.",
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }

                        InfoIconButton(
                            onClick = { viewModel.showInfo(InfoTopic.FUNC_FACTORY_RESET) },
                            tint = LeakRed,
                            contentDescription = "Reset Journal Info"
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (trades.size < 20) {
                        Button(
                            onClick = { viewModel.loadDummyTrades() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentIndigo.copy(alpha = 0.18f),
                                contentColor = AccentIndigo
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .border(1.dp, AccentIndigo.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .testTag("my_trader_add_dummy_trades_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Add 20 Dummy Trades (Sample Data)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LeakRed.copy(alpha = 0.16f),
                            contentColor = LeakRed
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .border(1.dp, LeakRed.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .testTag("reset_journal_zero_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Remove Dummy / Reset Journal to Zero",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(96.dp)) }
    }

    // Add Custom Rule Dialog
    if (showAddRuleDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddRuleDialog = false
                newRuleText = ""
            },
            containerColor = ObsidianSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Add Personal Trading Rule",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Write a clear, non-negotiable rule to follow before placing any trade.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newRuleText,
                        onValueChange = { newRuleText = it },
                        placeholder = { Text("e.g. No trading between 12 PM - 1:30 PM", color = TextSecondary) },
                        singleLine = false,
                        maxLines = 3,
                        colors = darkFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("new_rule_text_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newRuleText.isNotBlank()) {
                            viewModel.addRule(newRuleText)
                            newRuleText = ""
                            showAddRuleDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DisciplineTint,
                        contentColor = ObsidianBackground
                    ),
                    modifier = Modifier.testTag("confirm_add_rule_btn")
                ) {
                    Text("Add Rule", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddRuleDialog = false
                    newRuleText = ""
                }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Reset Journal Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ObsidianSurface,
            title = {
                Text(
                    text = "Reset Journal to Zero?",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LeakRed
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all logged trades and reset your discipline score to a fresh 0-trade starting state.",
                    fontSize = 13.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        viewModel.resetJournalToZero()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LeakRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_reset_journal_btn")
                ) {
                    Text("Yes, Reset All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun StepLabel(step: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(DisciplineTint.copy(alpha = 0.18f))
                .border(1.dp, DisciplineTint.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = DisciplineTint
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun StatMiniPill(label: String, tint: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = tint
        )
    }
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DisciplineTint,
    unfocusedBorderColor = ObsidianGlassBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = DisciplineTint
)

private fun detectActiveArchetype(trades: List<TradeEntity>, disciplineIndex: Int): ActiveArchetype {
    if (trades.isEmpty()) {
        return ActiveArchetype(
            title = "The Rule Follower (Baseline)",
            badge = "Clean Slate",
            summary = "Log trades honestly in Add Trade. Tradesway automatically identifies your dominant behavioral archetype from real executions.",
            accent = DisciplineTint
        )
    }
    val revengeCount = trades.count { it.isRevenge || it.isExtraTrade }
    val chaseCount = trades.count { it.isFomo || it.isChased }
    val earlyCount = trades.count { it.isEarlyEntry }
    val givebackCount = trades.count { it.peakProfitSurrendered > 0 || it.isSlMoved }

    return when {
        revengeCount >= 2 -> ActiveArchetype(
            title = "The Revenge Trader",
            badge = "High Tilt Risk",
            summary = "Tendency to re-enter impulsively or overtrade after losses. Enforce strict daily trade quotas and tilt timeouts.",
            accent = LeakRed
        )
        chaseCount >= 2 -> ActiveArchetype(
            title = "The FOMO Chaser",
            badge = "Impulse Entry",
            summary = "Frequent entries on extended green/red candles outside planned zones. Wait for pullbacks or skip the move.",
            accent = WarningAmber
        )
        earlyCount >= 2 -> ActiveArchetype(
            title = "The Early Entrant",
            badge = "Premature Trigger",
            summary = "Jumping in before candle close confirmation. Wait for full candle closure before clicking buy/sell.",
            accent = AccentIndigo
        )
        givebackCount >= 2 -> ActiveArchetype(
            title = "The Profit Giver",
            badge = "Exit Vulnerability",
            summary = "Surrendering open MTM profits or shifting Stop Loss wider. Trail stops systematically and lock targets.",
            accent = WarningAmber
        )
        disciplineIndex >= 80 -> ActiveArchetype(
            title = "The Rule Follower",
            badge = "Elite Discipline",
            summary = "Consistent rule adherence with minimal emotional interference. Protect this statistical edge through steady sizing.",
            accent = DisciplineTint
        )
        else -> ActiveArchetype(
            title = "The Developing Disciplinarian",
            badge = "In Calibration",
            summary = "Building consistent execution habits. Review your white Behaviour Report to eliminate your top 1–2 leaks.",
            accent = AccentIndigo
        )
    }
}
