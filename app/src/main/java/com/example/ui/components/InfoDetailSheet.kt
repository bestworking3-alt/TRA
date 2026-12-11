package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.info.InfoContentRepository
import com.example.ui.info.InfoTopic
import com.example.ui.theme.DisciplineTint
import com.example.ui.theme.LeakRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianGlassBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

/**
 * Reusable Info (i) Button with touch target >= 48x48dp.
 */
@Composable
fun InfoIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = DisciplineTint,
    contentDescription: String = "Feature Information"
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(onClick = onClick)
            .testTag("info_icon_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f))
                .border(1.dp, tint.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Comprehensive Dual-Language (English / हिन्दी) Info Modal Dialog.
 */
@Composable
fun InfoDetailDialog(
    topic: InfoTopic?,
    language: String, // "EN" or "HI"
    onLanguageToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (topic == null) return

    val data = InfoContentRepository.getTopicData(topic)
    val isHindi = language.equals("HI", ignoreCase = true)

    val currentTitle = if (isHindi) data.hiTitle else data.enTitle
    val currentCategory = if (isHindi) data.hiCategory else data.enCategory
    val currentWhatItDoes = if (isHindi) data.hiWhatItDoes else data.enWhatItDoes
    val currentHowToUse = if (isHindi) data.hiHowToUse else data.enHowToUse
    val currentDataFields = if (isHindi) data.hiDataFields else data.enDataFields
    val currentProTips = if (isHindi) data.hiProTips else data.enProTips

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.2.dp, ObsidianGlassBorder, RoundedCornerShape(24.dp))
                    .testTag("info_detail_dialog"),
                color = ObsidianSurface
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar with Category, Language Toggle and Close Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianCard)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(DisciplineTint.copy(alpha = 0.16f))
                                .border(1.dp, DisciplineTint.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentCategory,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = DisciplineTint,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // English / Hindi Language Toggle Switch
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(ObsidianBackground)
                                .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(20.dp))
                                .padding(3.dp)
                                .testTag("info_language_toggle_row")
                        ) {
                            // EN Pill
                            val enBg by animateColorAsState(
                                targetValue = if (!isHindi) DisciplineTint else Color.Transparent,
                                animationSpec = tween(200),
                                label = "en_bg"
                            )
                            val enText = if (!isHindi) ObsidianBackground else TextSecondary
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(enBg)
                                    .clickable { onLanguageToggle("EN") }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("lang_toggle_en"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🇬🇧 English",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = enText
                                )
                            }

                            // HI Pill
                            val hiBg by animateColorAsState(
                                targetValue = if (isHindi) DisciplineTint else Color.Transparent,
                                animationSpec = tween(200),
                                label = "hi_bg"
                            )
                            val hiText = if (isHindi) ObsidianBackground else TextSecondary
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(hiBg)
                                    .clickable { onLanguageToggle("HI") }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("lang_toggle_hi"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🇮🇳 हिन्दी",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = hiText
                                )
                            }
                        }

                        // Close Button (>= 48x48dp touch target)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_info_dialog")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Scrollable Info Content
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        // Title
                        item {
                            Text(
                                text = currentTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                lineHeight = 24.sp,
                                modifier = Modifier.testTag("info_modal_title")
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Section 1: What it does (यह क्या करता है)
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ObsidianCard)
                                    .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = DisciplineTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "यह फंक्शन क्या करता है?" else "WHAT DOES THIS FUNCTION DO?",
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DisciplineTint,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentWhatItDoes,
                                        fontSize = 13.sp,
                                        color = TextPrimary,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Section 2: How to use (इसको उपयोग करने का तरीका)
                        item {
                            Text(
                                text = if (isHindi) "उपयोग करने का तरीका (Step-by-Step)" else "HOW TO USE (STEP-BY-STEP)",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        itemsIndexed(currentHowToUse) { index, step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(DisciplineTint.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DisciplineTint
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step,
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Section 3: Data & Input Fields (डेटा कैसे भरें और पैरामीटर्स)
                        if (currentDataFields.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (isHindi) "डेटा कैसे भरें और पैरामीटर्स" else "DATA FIELDS & PARAMETER DEFINITIONS",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            itemsIndexed(currentDataFields) { _, fieldPair ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianBackground)
                                        .border(1.dp, ObsidianGlassBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = fieldPair.first,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = DisciplineTint
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = fieldPair.second,
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Section 4: Pro Tips / Psychology Rule (ट्रेडर अनुशासन नियम)
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                WarningAmber.copy(alpha = 0.16f),
                                                DisciplineTint.copy(alpha = 0.12f)
                                            )
                                        )
                                    )
                                    .border(1.2.dp, WarningAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isHindi) "ट्रेडर अनुशासन एवं मनोविज्ञान नियम" else "TRADER DISCIPLINE & PSYCHOLOGY RULE",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = WarningAmber,
                                            letterSpacing = 0.5.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentProTips,
                                            fontSize = 12.sp,
                                            color = TextPrimary,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Bottom Understood Button
                        item {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DisciplineTint,
                                    contentColor = ObsidianBackground
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("info_understood_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "समझ गया (CLOSE)" else "GOT IT, CLOSE",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}
