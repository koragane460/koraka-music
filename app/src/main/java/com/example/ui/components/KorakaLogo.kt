package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalIsKorakaDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val KorakaIconBgHex = Color(0xFF141A1A)
private val KorakaIconSageHex = Color(0xFF8FB8A0)
private val KorakaIconIvoryHex = Color(0xFFF4F3EE)

/**
 * Reusable squircle badge rendering the official Koraka APK launcher icon so
 * the home screen icon, splash screen, welcome hero, and login card match 1:1.
 */
@Composable
fun KorakaAppIconBadge(
    size: Dp = 72.dp,
    cornerRatio: Float = 0.24f,
    showHairlineBorder: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * cornerRatio)
    val isDark = LocalIsKorakaDark.current
    val borderColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)
    Image(
        painter = painterResource(id = R.drawable.koraka_app_icon),
        contentDescription = "Koraka Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(KorakaIconBgHex)
            .then(
                if (showHairlineBorder) Modifier.border(1.dp, borderColor, shape) else Modifier
            )
    )
}

/**
 * Architectural Koraka monogram mirroring the new APK icon:
 * Sculptural hollow "K" stem + sweeping concentric acoustic wave arcs + sage dot + play-wedge.
 */
@Composable
fun KorakaLogoMark(
    size: Dp = 44.dp,
    animated: Boolean = true,
    drawProgress: Float = 1f,
    tintOverride: Color? = null,
    accentOverride: Color? = null,
    modifier: Modifier = Modifier
) {
    val primary = accentOverride ?: MaterialTheme.colorScheme.primary
    val ink = tintOverride ?: MaterialTheme.colorScheme.onBackground

    val pulseTransition = rememberInfiniteTransition(label = "koraka_wave_pulse")
    val wavePulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = drawProgress.coerceIn(0f, 1f)

        val strokeW = (w * 0.12f).coerceAtLeast(2.4f)

        // Bold solid main vertical stem of the "K"
        val stemPath = Path().apply {
            moveTo(w * 0.26f, h * 0.14f)
            lineTo(w * 0.26f, h * 0.86f)
        }
        drawPath(
            path = stemPath,
            color = ink,
            style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Round)
        )

        // Upper diagonal branch of "K" extending cleanly upward-right
        val upperLeg = Path().apply {
            moveTo(w * 0.64f, h * 0.20f)
            lineTo(w * 0.26f, h * 0.52f)
        }
        drawPath(
            path = upperLeg,
            color = ink,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Lower sweeping acoustic curve branch of "K" with sage accent
        val lowerLeg = Path().apply {
            moveTo(w * 0.42f, h * 0.45f)
            cubicTo(
                w * 0.72f, h * 0.45f,
                w * 0.82f, h * 0.76f,
                w * 0.68f, h * 0.86f
            )
        }
        drawPath(
            path = lowerLeg,
            color = primary,
            style = Stroke(width = strokeW * 1.05f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Polished accent sound dot
        val dotScale = if (animated) 0.94f + 0.12f * wavePulse else 1f
        drawCircle(
            color = primary,
            radius = w * 0.075f * dotScale,
            center = Offset(w * 0.74f, h * 0.28f)
        )
    }
}

/**
 * Crisp minimal lyrics bar glyph matching the editorial typography system.
 */
@Composable
fun KorakaLyricsIcon(
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 20.dp,
    active: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val barH = h * 0.115f
        val corner = CornerRadius(barH / 2f, barH / 2f)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.2f),
            size = Size(w * 0.76f, barH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = if (active) accent else tint.copy(alpha = 0.72f),
            topLeft = Offset(w * 0.12f, h * 0.45f),
            size = Size(w * 0.56f, barH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = tint.copy(alpha = if (active) 0.9f else 0.48f),
            topLeft = Offset(w * 0.12f, h * 0.7f),
            size = Size(w * 0.36f, barH),
            cornerRadius = corner
        )
        drawCircle(
            color = if (active) accent else tint.copy(alpha = 0.72f),
            radius = barH * 0.58f,
            center = Offset(w * 0.78f, h * 0.755f)
        )
    }
}

/**
 * Official-icon-matched Koraka Splash:
 * Choreographs the exact architectural geometry of `koraka_app_icon.png`:
 * 1) hollow ivory "K" vertical stem,
 * 2) sweeping concentric acoustic wave arcs ending in the diagonal play foot,
 * 3) sage-green inner acoustic dot,
 * 4) sage-green hollow play-wedge at top-right,
 * then crossfades seamlessly into the exact official `R.drawable.koraka_app_icon` artwork.
 */
@Composable
fun KorakaSplashOverlay(
    onFinished: () -> Unit
) {
    val bg = Color(0xFF0F1414)
    val ivoryColor = Color(0xFFF2F1EC)
    val sageColor = Color(0xFF8FB8A0)

    val stemAnim = remember { Animatable(0f) }
    val waveAnim = remember { Animatable(0f) }
    val dotAnim = remember { Animatable(0f) }
    val wedgeAnim = remember { Animatable(0f) }
    val iconCrossfade = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.90f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val springSpec = spring<Float>(dampingRatio = 0.72f, stiffness = 240f)

        launch {
            logoScale.animateTo(1.03f, tween(480, easing = FastOutSlowInEasing))
            logoScale.animateTo(1.0f, spring(dampingRatio = 0.78f, stiffness = 220f))
        }
        launch {
            stemAnim.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        }
        launch {
            delay(130)
            waveAnim.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            delay(280)
            dotAnim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 320f))
        }
        launch {
            delay(340)
            wedgeAnim.animateTo(1f, springSpec)
        }
        delay(620)
        iconCrossfade.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        delay(420)
        exitAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(bg)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(210.dp)
                .scale(logoScale.value),
            contentAlignment = Alignment.Center
        ) {
            // Subtle breathing sage ambient glow directly behind the icon mark
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowAlpha = (0.14f * (waveAnim.value + iconCrossfade.value * 0.4f)).coerceIn(0f, 0.22f)
                drawCircle(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(sageColor.copy(alpha = glowAlpha), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.56f
                    )
                )
            }

            // Vector-matched geometric build mirroring koraka_app_icon.png
            Canvas(
                modifier = Modifier
                    .size(164.dp)
                    .alpha(1f - iconCrossfade.value)
            ) {
                val w = size.width
                val h = size.height
                val sw = w * 0.048f

                // 1. Hollow ivory vertical "K" stem (top-left to bottom-left)
                val sP = stemAnim.value
                if (sP > 0f) {
                    val leftX = w * 0.28f
                    val rightX = w * 0.39f
                    val topY = h * 0.24f
                    val botY = topY + h * 0.52f * sP
                    val stemPath = Path().apply {
                        moveTo(leftX, botY)
                        lineTo(leftX, topY)
                        lineTo(rightX, topY)
                        lineTo(rightX, botY)
                        close()
                    }
                    drawPath(
                        path = stemPath,
                        color = ivoryColor.copy(alpha = sP),
                        style = Stroke(width = sw, cap = StrokeCap.Square, join = StrokeJoin.Miter)
                    )
                }

                // 2. Two sweeping concentric acoustic wave arcs curving from stem to diagonal foot
                val wP = waveAnim.value
                if (wP > 0f) {
                    val innerArc = Path().apply {
                        moveTo(w * 0.30f, h * 0.57f)
                        cubicTo(
                            w * 0.37f, h * 0.42f,
                            w * 0.53f, h * 0.46f,
                            w * 0.50f, h * 0.66f
                        )
                    }
                    drawPath(
                        path = innerArc,
                        color = ivoryColor.copy(alpha = wP),
                        style = Stroke(width = sw * 1.15f, cap = StrokeCap.Butt, join = StrokeJoin.Round)
                    )

                    val outerArc = Path().apply {
                        moveTo(w * 0.41f, h * 0.40f)
                        cubicTo(
                            w * 0.56f, h * 0.40f,
                            w * 0.64f, h * 0.56f,
                            w * 0.57f, h * 0.72f
                        )
                        lineTo(w * 0.68f, h * 0.72f)
                    }
                    drawPath(
                        path = outerArc,
                        color = ivoryColor.copy(alpha = wP),
                        style = Stroke(width = sw * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
                    )
                }

                // 3. Sage-green solid inner dot nestled under the acoustic arch
                val dP = dotAnim.value
                if (dP > 0f) {
                    drawCircle(
                        color = sageColor.copy(alpha = dP),
                        radius = w * 0.042f * dP,
                        center = Offset(w * 0.45f, h * 0.58f)
                    )
                }

                // 4. Sage-green hollow triangular play-wedge pointing upper-right
                val tP = wedgeAnim.value
                if (tP > 0f) {
                    val slideOffset = (1f - tP) * w * 0.09f
                    val wedgePath = Path().apply {
                        moveTo(w * 0.51f + slideOffset, h * 0.33f - slideOffset)
                        lineTo(w * 0.71f + slideOffset, h * 0.25f - slideOffset)
                        lineTo(w * 0.62f + slideOffset, h * 0.39f - slideOffset)
                        close()
                    }
                    drawPath(
                        path = wedgePath,
                        color = sageColor.copy(alpha = tP),
                        style = Stroke(width = sw * 0.92f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
                    )
                }
            }

            // Final pixel-perfect lock into the official launcher icon artwork (zero box border)
            Image(
                painter = painterResource(id = R.drawable.koraka_app_icon),
                contentDescription = "Koraka",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(180.dp)
                    .alpha(iconCrossfade.value)
            )
        }
    }
}
