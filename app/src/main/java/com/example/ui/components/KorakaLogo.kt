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
 * Pure unboxed architectural Koraka Splash:
 * Choreographs the exact geometry of the Koraka monogram directly on the solid
 * edge-to-edge canvas (ZERO bitmap square edge, ZERO crossfade jump):
 * 1) hollow ivory "K" vertical stem,
 * 2) sweeping concentric acoustic wave arcs ending in the diagonal play foot,
 * 3) sage-green inner acoustic dot,
 * 4) sage-green hollow triangular play-wedge pointing upper-right.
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
    val finishGlow = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.92f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val springSpec = spring<Float>(dampingRatio = 0.72f, stiffness = 240f)

        launch {
            logoScale.animateTo(1.03f, tween(520, easing = FastOutSlowInEasing))
            logoScale.animateTo(1.0f, spring(dampingRatio = 0.78f, stiffness = 220f))
        }
        launch {
            stemAnim.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(140)
            waveAnim.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
        launch {
            delay(300)
            dotAnim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 300f))
        }
        launch {
            delay(360)
            wedgeAnim.animateTo(1f, springSpec)
        }
        delay(640)
        finishGlow.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        finishGlow.animateTo(0.25f, tween(340, easing = FastOutSlowInEasing))
        exitAlpha.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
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
                .size(220.dp)
                .scale(logoScale.value),
            contentAlignment = Alignment.Center
        ) {
            // Ultra-soft multi-stop radial ambient glow (zero circular edge banding)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowAlpha = (0.14f * waveAnim.value + 0.10f * finishGlow.value).coerceIn(0f, 0.24f)
                drawRect(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        0.0f to sageColor.copy(alpha = glowAlpha),
                        0.45f to sageColor.copy(alpha = glowAlpha * 0.42f),
                        0.78f to sageColor.copy(alpha = glowAlpha * 0.10f),
                        1.0f to Color.Transparent,
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.55f
                    )
                )
            }

            // Pure vector monogram matching the exact proportions of koraka_app_icon.png
            Canvas(modifier = Modifier.size(168.dp)) {
                val w = size.width
                val h = size.height
                val sw = w * 0.044f

                // 1. Hollow ivory vertical "K" stem
                val sP = stemAnim.value
                if (sP > 0f) {
                    val leftX = w * 0.28f
                    val rightX = w * 0.39f
                    val topY = h * 0.23f
                    val botY = topY + h * 0.54f * sP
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

                // 2. Two sweeping concentric acoustic wave arcs ending in the diagonal play foot
                val wP = waveAnim.value
                if (wP > 0f) {
                    val innerArc = Path().apply {
                        moveTo(w * 0.295f, h * 0.58f)
                        cubicTo(
                            w * 0.365f, h * 0.415f,
                            w * 0.535f, h * 0.455f,
                            w * 0.50f, h * 0.665f
                        )
                    }
                    drawPath(
                        path = innerArc,
                        color = ivoryColor.copy(alpha = wP),
                        style = Stroke(width = sw * 1.18f, cap = StrokeCap.Butt, join = StrokeJoin.Round)
                    )

                    val outerArc = Path().apply {
                        moveTo(w * 0.41f, h * 0.395f)
                        cubicTo(
                            w * 0.565f, h * 0.395f,
                            w * 0.645f, h * 0.56f,
                            w * 0.575f, h * 0.725f
                        )
                        lineTo(w * 0.685f, h * 0.725f)
                    }
                    drawPath(
                        path = outerArc,
                        color = ivoryColor.copy(alpha = wP),
                        style = Stroke(width = sw * 1.18f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
                    )
                }

                // 3. Sage-green solid inner dot nestled under the acoustic arch
                val dP = dotAnim.value
                if (dP > 0f) {
                    val dotCenter = Offset(w * 0.45f, h * 0.585f)
                    if (finishGlow.value > 0f) {
                        drawCircle(
                            color = sageColor.copy(alpha = 0.22f * finishGlow.value),
                            radius = w * 0.075f * (0.9f + finishGlow.value * 0.25f),
                            center = dotCenter
                        )
                    }
                    drawCircle(
                        color = sageColor.copy(alpha = dP),
                        radius = w * 0.043f * dP,
                        center = dotCenter
                    )
                }

                // 4. Sage-green hollow triangular play-wedge pointing upper-right
                val tP = wedgeAnim.value
                if (tP > 0f) {
                    val slideOffset = (1f - tP) * w * 0.08f
                    val wedgePath = Path().apply {
                        moveTo(w * 0.51f + slideOffset, h * 0.325f - slideOffset)
                        lineTo(w * 0.71f + slideOffset, h * 0.245f - slideOffset)
                        lineTo(w * 0.62f + slideOffset, h * 0.385f - slideOffset)
                        close()
                    }
                    drawPath(
                        path = wedgePath,
                        color = sageColor.copy(alpha = tP),
                        style = Stroke(width = sw * 0.94f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
                    )
                }
            }
        }
    }
}
