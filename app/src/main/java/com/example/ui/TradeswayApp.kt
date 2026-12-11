package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EmergencyTiltGuardOverlay
import com.example.ui.components.FloatingBottomBar
import com.example.ui.components.HeaderBar
import com.example.ui.components.InfoDetailDialog
import com.example.ui.info.InfoTopic
import com.example.ui.screens.AddTradeScreen
import com.example.ui.screens.BehaviourScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyTraderScreen
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TradeswayApp(
    viewModel: TradeViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val disciplineIndex by viewModel.disciplineIndex.collectAsState()
    val isTiltActive by viewModel.isTiltGuardActive.collectAsState()
    val isTiltOverridden by viewModel.isTiltOverridden.collectAsState()
    val remainingSeconds by viewModel.tiltRemainingSeconds.collectAsState()

    // Dual-Language Info System States
    val currentInfoTopic by viewModel.currentInfoTopic.collectAsState()
    val infoLanguage by viewModel.infoLanguage.collectAsState()

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    val isBehaviourLightTheme = selectedTab == 3
    val rootBackground = if (isBehaviourLightTheme) androidx.compose.ui.graphics.Color(0xFFF8FAFC) else ObsidianBackground

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("tradesway_main_scaffold"),
        containerColor = rootBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(rootBackground)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Mobile Status Header with Active Tab Info (i) Trigger
                HeaderBar(
                    disciplineIndex = disciplineIndex,
                    isLightTheme = isBehaviourLightTheme,
                    onInfoClick = {
                        val topic = when (selectedTab) {
                            0 -> InfoTopic.TAB_HOME
                            1 -> InfoTopic.TAB_ADD_TRADE
                            2 -> InfoTopic.TAB_HISTORY
                            3 -> InfoTopic.TAB_BEHAVIOUR
                            4 -> InfoTopic.TAB_MY_TRADER
                            else -> InfoTopic.TAB_HOME
                        }
                        viewModel.showInfo(topic)
                    }
                )

                // [PROMPT NO. 23/24] Persistent Emergency Tilt Banner when minimized
                AnimatedVisibility(
                    visible = isTiltActive && !isTiltOverridden,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(LeakRed.copy(alpha = 0.22f))
                            .border(1.2.dp, LeakRed, RoundedCornerShape(14.dp))
                            .clickable { viewModel.openTiltModal() }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("tilt_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(LeakRed.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = LeakRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "EMERGENCY TILT GUARD ACTIVE",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LeakRed,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "Reset timeout: $formattedTime • Tap to open protocol",
                                        fontSize = 10.sp,
                                        color = if (isBehaviourLightTheme) androidx.compose.ui.graphics.Color(0xFF0F172A) else TextPrimary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LeakRed)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = formattedTime,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Viewport Content (Instant Smooth Tab Switching)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_transition"
                    ) { tabIndex ->
                        when (tabIndex) {
                            0 -> HomeScreen(
                                viewModel = viewModel,
                                onNavigateToAdd = { viewModel.selectTab(1) },
                                onNavigateToHistory = { viewModel.selectTab(2) },
                                onNavigateToMyTrader = { viewModel.selectTab(4) }
                            )
                            1 -> AddTradeScreen(viewModel = viewModel)
                            2 -> HistoryScreen(
                                viewModel = viewModel,
                                onNavigateToAdd = { viewModel.selectTab(1) }
                            )
                            3 -> BehaviourScreen(viewModel = viewModel)
                            4 -> MyTraderScreen(viewModel = viewModel)
                            else -> HomeScreen(
                                viewModel = viewModel,
                                onNavigateToAdd = { viewModel.selectTab(1) },
                                onNavigateToHistory = { viewModel.selectTab(2) },
                                onNavigateToMyTrader = { viewModel.selectTab(4) }
                            )
                        }
                    }
                }
            }

            // Suspended Apple Floating Glass Bottom Bar
            FloatingBottomBar(
                selectedIndex = selectedTab,
                onTabSelected = { viewModel.selectTab(it) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // [USER REQUEST] Comprehensive Dual-Language (English / हिन्दी) Info Modal Dialog
            InfoDetailDialog(
                topic = currentInfoTopic,
                language = infoLanguage,
                onLanguageToggle = { viewModel.setInfoLanguage(it) },
                onDismiss = { viewModel.dismissInfo() }
            )

            // [PROMPT NO. 23/24] Full-Screen Emergency Tilt Guard & Lockout Modal
            EmergencyTiltGuardOverlay(viewModel = viewModel)
        }
    }
}
