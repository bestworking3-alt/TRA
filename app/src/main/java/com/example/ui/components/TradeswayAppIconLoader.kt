package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ObsidianBackground

/**
 * Trader Mind & Candlestick Emblem (matching user's Capture.PNG).
 * Human head profile, anatomical brain, stock candlestick chart, and futuristic cybernetic HUD rings.
 */
@Composable
fun TraderMindEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 230.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mind_icon_anim")

    // Smooth Breathing Pulse Animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Subtle Glowing Halo Alpha Oscillation
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    // Subtle Background Arc Rotation
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(pulseScale),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Cyan Circular Aura Backdrop
        Box(
            modifier = Modifier
                .size(size * 0.95f)
                .rotate(rotationAngle)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00E5FF).copy(alpha = haloAlpha * 0.35f),
                            Color(0xFF0284C7).copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Exact Trader Mind & Candlestick Vector Emblem (from Capture.PNG)
        Image(
            painter = painterResource(id = R.drawable.ic_trader_mind_candlestick),
            contentDescription = "Trader Psychology Loading",
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        )
    }
}

/**
 * Full-Screen Action & Tab Loading Overlay:
 * Strictly displays the Trader Mind Candlestick image with ZERO text, as requested.
 */
@Composable
fun ActionIconLoadingOverlay(
    isVisible: Boolean,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(250)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground.copy(alpha = 0.95f))
                .clickable { onDismiss() } // tap to bypass if needed
                .testTag("app_icon_loading_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // ZERO TEXT — PURE MIND CANDLESTICK IMAGE ANIMATING
            TraderMindEmblem(
                size = 230.dp,
                modifier = Modifier.testTag("mind_candlestick_loader_image")
            )
        }
    }
}
