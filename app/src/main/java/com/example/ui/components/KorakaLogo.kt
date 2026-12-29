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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalIsKorakaDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val KorakaIconBgHex = Color(0xFF141A1A)

/**
 * Reusable squircle badge rendering the official Koraka APK launcher icon so
 * the home screen icon, welcome hero, and login card match 1:1.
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
 * Architectural Koraka monogram used in inline headers and top bars.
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
        val strokeW = (w * 0.12f).coerceAtLeast(2.4f)

        val stemPath = Path().apply {
            moveTo(w * 0.26f, h * 0.14f)
            lineTo(w * 0.26f, h * 0.86f)
        }
        drawPath(
            path = stemPath,
            color = ink,
            style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Round)
        )

        val upperLeg = Path().apply {
            moveTo(w * 0.64f, h * 0.20f)
            lineTo(w * 0.26f, h * 0.52f)
        }
        drawPath(
            path = upperLeg,
            color = ink,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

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
 * Exact mathematically centered unboxed Koraka Splash mirroring koraka_app_icon.png 1:1.
 * Every stroke thickness (0.038 in icon-space) and concentric arc radius shares a single
 * center around the sage inner dot (0.447, 0.544) with ZERO bitmap box or crossfade jump.
 */
@Composable
fun KorakaSplashOverlay(
    onFinished: () -> Unit
) {
    val bg = Color(0xFF0F1414)
    val ivoryColor = Color(0xFFF2F1EC)
    val sageColor = Color(0xFF8FB8A0)

    val stemAnim = remember { Animatable(0f) }
    val innerWaveAnim = remember { Animatable(0f) }
    val outerWaveAnim = remember { Animatable(0f) }
    val dotAnim = remember { Animatable(0f) }
    val wedgeAnim = remember { Animatable(0f) }
    val finishGlow = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.93f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val springSpec = spring<Float>(dampingRatio = 0.74f, stiffness = 240f)

        launch {
            logoScale.animateTo(1.03f, tween(520, easing = FastOutSlowInEasing))
            logoScale.animateTo(1.0f, spring(dampingRatio = 0.80f, stiffness = 220f))
        }
        launch {
            stemAnim.animateTo(1f, tween(310, easing = FastOutSlowInEasing))
        }
        launch {
            delay(130)
            innerWaveAnim.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
        }
        launch {
            delay(210)
            outerWaveAnim.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320)
            dotAnim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 310f))
        }
        launch {
            delay(380)
            wedgeAnim.animateTo(1f, springSpec)
        }
        delay(680)
        finishGlow.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        finishGlow.animateTo(0.22f, tween(320, easing = FastOutSlowInEasing))
        exitAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(bg)
            .testTag("koraka_splash_overlay")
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
            // Ultra-soft multi-stop radial ambient glow (no hard circle edge)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowAlpha = (0.14f * outerWaveAnim.value + 0.10f * finishGlow.value).coerceIn(0f, 0.24f)
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to sageColor.copy(alpha = glowAlpha),
                        0.45f to sageColor.copy(alpha = glowAlpha * 0.42f),
                        0.78f to sageColor.copy(alpha = glowAlpha * 0.10f),
                        1.0f to Color.Transparent,
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.56f
                    )
                )
            }

            // Pure vector monogram using exact pixel-measured icon coordinates mapped to fill canvas
            Canvas(modifier = Modifier.size(164.dp)) {
                val w = size.width
                val h = size.height
                // Icon bbox is x=[0.297, 0.701], y=[0.275, 0.723] -> center (0.499, 0.499)
                val mapScale = 1.92f
                fun mx(ix: Float): Float = ((ix - 0.499f) * mapScale + 0.5f) * w
                fun my(iy: Float): Float = ((iy - 0.499f) * mapScale + 0.5f) * h
                fun ms(len: Float): Float = len * mapScale * w

                // Shared exact geometric constants
                val stroke = ms(0.037f)
                val dotCx = mx(0.447f)
                val dotCy = my(0.544f)
                val innerMidR = ms(0.0765f)
                val outerMidR = ms(0.1475f)

                // 1. Hollow ivory vertical "K" pillar with exact stencil split on inner right side
                val sP = stemAnim.value
                if (sP > 0f) {
                    val left = mx(0.297f)
                    val right = mx(0.404f)
                    val innerL = mx(0.334f)
                    val innerR = mx(0.367f)
                    val top = my(0.275f)
                    val bottom = my(0.723f)
                    val topInner = my(0.312f)
                    val botInner = my(0.686f)
                    val curBottom = top + (bottom - top) * sP
                    val curInnerBot = topInner + (botInner - topInner) * sP

                    val stemPath = Path().apply {
                        fillType = PathFillType.EvenOdd
                        // Outer rectangle
                        moveTo(left, top)
                        lineTo(right, top)
                        lineTo(right, curBottom)
                        lineTo(left, curBottom)
                        close()
                        // Inner hollow slot (pure transparent EvenOdd cutout!)
                        if (curInnerBot > topInner) {
                            moveTo(innerL, topInner)
                            lineTo(innerR, topInner)
                            lineTo(innerR, curInnerBot)
                            lineTo(innerL, curInnerBot)
                            close()
                        }
                    }
                    // Diagonal stencil gap carved cleanly where the inner arch sweeps out of the stem
                    val clipOuter = Path().apply {
                        fillType = PathFillType.EvenOdd
                        addRect(Rect(0f, 0f, w, h))
                        if (innerWaveAnim.value > 0.05f) {
                            moveTo(mx(0.362f), my(0.452f))
                            lineTo(mx(0.415f), my(0.398f))
                            lineTo(mx(0.415f), my(0.578f))
                            lineTo(mx(0.362f), my(0.538f))
                            close()
                        }
                    }
                    clipPath(clipOuter) {
                        drawPath(
                            path = stemPath,
                            color = ivoryColor.copy(alpha = sP)
                        )
                    }
                }

                // 2. Inner concentric circular acoustic arc + exact tangent diagonal bridge into stem
                val iP = innerWaveAnim.value
                if (iP > 0f) {
                    val innerRect = Rect(
                        left = dotCx - innerMidR,
                        top = dotCy - innerMidR,
                        right = dotCx + innerMidR,
                        bottom = dotCy + innerMidR
                    )
                    // Start on the true circle at -135° (cos=-0.7071, sin=-0.7071) so the diagonal arm is 100% tangent!
                    val tanAngleRad = Math.toRadians(-135.0)
                    val tanX = dotCx + (innerMidR * kotlin.math.cos(tanAngleRad)).toFloat()
                    val tanY = dotCy + (innerMidR * kotlin.math.sin(tanAngleRad)).toFloat()
                    val armDx = tanX - mx(0.326f)
                    val armDy = tanY - my(0.556f)
                    val armProgress = (iP / 0.35f).coerceIn(0f, 1f)
                    val arcProgress = ((iP - 0.25f) / 0.75f).coerceIn(0f, 1f)

                    val innerBridge = Path().apply {
                        moveTo(mx(0.326f), my(0.556f))
                        lineTo(mx(0.326f) + armDx * armProgress, my(0.556f) + armDy * armProgress)
                        if (arcProgress > 0f) {
                            arcTo(
                                rect = innerRect,
                                startAngleDegrees = -135f,
                                sweepAngleDegrees = 183f * arcProgress,
                                forceMoveTo = false
                            )
                        }
                    }
                    drawPath(
                        path = innerBridge,
                        color = ivoryColor.copy(alpha = iP),
                        style = Stroke(width = stroke, cap = StrokeCap.Butt, join = StrokeJoin.Round)
                    )

                    // Clean stencil cut strictly on the right side of the stem (never touches left pillar bar)
                    val notchClip = Path().apply {
                        addRect(Rect(mx(0.342f), my(0.505f), mx(0.415f), my(0.625f)))
                    }
                    clipPath(notchClip) {
                        val lowerStub = Path().apply {
                            moveTo(mx(0.346f), my(0.594f))
                            lineTo(mx(0.410f), my(0.530f))
                        }
                        drawPath(
                            path = lowerStub,
                            color = bg.copy(alpha = iP * 0.99f),
                            style = Stroke(width = ms(0.022f), cap = StrokeCap.Butt)
                        )
                    }
                }

                // 3. Outer concentric circular acoustic arc terminating cleanly in the flat-bottomed chevron play foot
                val oP = outerWaveAnim.value
                if (oP > 0f) {
                    val outerRect = Rect(
                        left = dotCx - outerMidR,
                        top = dotCy - outerMidR,
                        right = dotCx + outerMidR,
                        bottom = dotCy + outerMidR
                    )
                    val outerArc = Path().apply {
                        arcTo(
                            rect = outerRect,
                            startAngleDegrees = -82f,
                            sweepAngleDegrees = 136f * oP,
                            forceMoveTo = true
                        )
                    }
                    drawPath(
                        path = outerArc,
                        color = ivoryColor.copy(alpha = oP),
                        style = Stroke(width = stroke, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
                    )

                    // Crisp bottom-right chevron play foot (exact polygon matching koraka_app_icon.png)
                    if (oP > 0.35f) {
                        val footP = ((oP - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        val footPath = Path().apply {
                            fillType = PathFillType.EvenOdd
                            moveTo(mx(0.530f), my(0.662f))
                            lineTo(mx(0.562f), my(0.723f))
                            lineTo(mx(0.701f), my(0.723f))
                            lineTo(mx(0.642f), my(0.635f))
                            lineTo(mx(0.616f), my(0.678f))
                            lineTo(mx(0.640f), my(0.690f))
                            lineTo(mx(0.588f), my(0.690f))
                            lineTo(mx(0.565f), my(0.646f))
                            close()
                        }
                        drawPath(
                            path = footPath,
                            color = ivoryColor.copy(alpha = footP)
                        )
                    }
                }

                // 4. Sage-green solid inner dot — exact concentric center (0.447, 0.544)
                val dP = dotAnim.value
                if (dP > 0f) {
                    if (finishGlow.value > 0f) {
                        drawCircle(
                            color = sageColor.copy(alpha = 0.24f * finishGlow.value),
                            radius = ms(0.056f) * (0.9f + finishGlow.value * 0.22f),
                            center = Offset(dotCx, dotCy)
                        )
                    }
                    drawCircle(
                        color = sageColor.copy(alpha = dP),
                        radius = ms(0.025f) * dP,
                        center = Offset(dotCx, dotCy)
                    )
                }

                // 5. Sage-green hollow triangular play-wedge pointing upper-right (exact EvenOdd polygon)
                val tP = wedgeAnim.value
                if (tP > 0f) {
                    val shift = (1f - tP) * ms(0.036f)
                    val wedgePath = Path().apply {
                        fillType = PathFillType.EvenOdd
                        // Outer polygon
                        moveTo(mx(0.541f) + shift, my(0.275f) - shift)
                        lineTo(mx(0.701f) + shift, my(0.275f) - shift)
                        lineTo(mx(0.594f) + shift, my(0.396f) - shift)
                        lineTo(mx(0.502f) + shift, my(0.326f) - shift)
                        close()
                        // Inner hollow triangle cutout (pure transparent EvenOdd!)
                        moveTo(mx(0.564f) + shift, my(0.313f) - shift)
                        lineTo(mx(0.618f) + shift, my(0.313f) - shift)
                        lineTo(mx(0.590f) + shift, my(0.345f) - shift)
                        close()
                    }
                    drawPath(
                        path = wedgePath,
                        color = sageColor.copy(alpha = tP)
                    )
                }
            }
        }
    }
}
