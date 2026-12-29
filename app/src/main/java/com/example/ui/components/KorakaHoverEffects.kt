package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tactile pointer hover lift + scale animation for desktop/tablet/DeX mouse & trackpad users.
 * On touch-only phones it stays completely lightweight with zero idle overhead.
 */
fun Modifier.korakaHoverScale(
    hoverScale: Float = 1.022f,
    liftOffset: Dp = 2.dp
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (isHovered) hoverScale else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "koraka_hover_scale"
    )
    val lift by animateDpAsState(
        targetValue = if (isHovered) -liftOffset else 0.dp,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 340f),
        label = "koraka_hover_lift"
    )
    this
        .hoverable(interactionSource = interactionSource)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationY = lift.toPx()
        }
}

/**
 * Gentle ambient floating hover motion for focal hero emblems (e.g. Koraka logo on Welcome/Login).
 */
fun Modifier.korakaFloatingHover(
    amplitude: Dp = 5.dp,
    durationMs: Int = 3000
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "koraka_float_hover")
    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val scale by transition.animateFloat(
        initialValue = 0.992f,
        targetValue = 1.016f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_scale"
    )
    this.graphicsLayer {
        translationY = (amplitude * progress).toPx()
        scaleX = scale
        scaleY = scale
    }
}
