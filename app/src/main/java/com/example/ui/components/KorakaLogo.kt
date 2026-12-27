package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.LocalIsKorakaDark
import com.example.ui.theme.SoraFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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

        val stemP = (p / 0.45f).coerceIn(0f, 1f)
        val waveP = ((p - 0.18f) / 0.55f).coerceIn(0f, 1f)
        val accentP = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f)

        val strokeW = (w * 0.085f).coerceAtLeast(1.8f)

        // Left architectural hollow K stem
        if (stemP > 0f) {
            val stemX = w * 0.24f
            val stemW = w * 0.18f
            val topY = h * 0.16f
            val stemH = h * 0.68f * stemP
            drawRoundRect(
                color = ink,
                topLeft = Offset(stemX, topY),
                size = Size(stemW, stemH),
                cornerRadius = CornerRadius(w * 0.015f, w * 0.015f),
                style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Miter)
            )
        }

        // Inner curved acoustic wave arc forming lower K leg
        if (waveP > 0f) {
            val outerArc = Path().apply {
                moveTo(w * 0.46f, h * 0.30f)
                cubicTo(
                    w * 0.68f, h * 0.33f,
                    w * 0.72f, h * 0.62f,
                    w * 0.62f, h * 0.76f
                )
                lineTo(w * 0.76f, h * 0.83f)
            }
            drawPath(
                path = outerArc,
                color = ink.copy(alpha = waveP),
                style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
            )

            val innerArc = Path().apply {
                moveTo(w * 0.34f, h * 0.56f)
                cubicTo(
                    w * 0.48f, h * 0.38f,
                    w * 0.60f, h * 0.52f,
                    w * 0.54f, h * 0.74f
                )
            }
            drawPath(
                path = innerArc,
                color = ink.copy(alpha = waveP * (if (animated) (0.78f + 0.22f * wavePulse) else 0.95f)),
                style = Stroke(width = strokeW * 0.95f, cap = StrokeCap.Square, join = StrokeJoin.Round)
            )
        }

        // Sage accent upper play-wedge
        if (accentP > 0f) {
            val wedge = Path().apply {
                moveTo(w * 0.52f, h * 0.24f)
                lineTo(w * 0.76f, h * 0.16f)
                lineTo(w * 0.62f, h * 0.35f)
                close()
            }
            drawPath(
                path = wedge,
                color = primary.copy(alpha = accentP),
                style = Stroke(
                    width = strokeW * 0.72f,
                    join = StrokeJoin.Miter
                )
            )
            // Center sage acoustic dot
            val dotScale = if (animated) 0.92f + 0.14f * wavePulse else 1f
            drawCircle(
                color = primary.copy(alpha = accentP),
                radius = w * 0.056f * accentP * dotScale,
                center = Offset(w * 0.45f, h * 0.60f)
            )
        }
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
 * Multi-stage animated Koraka launch splash:
 * 1. Expanding hairline soundwave rings centered behind the icon.
 * 2. Sculpted #141A1A squircle tile springs into center while the K monogram draws in.
 * 3. Smoothly morphs/crossfades into the crisp official APK launcher icon mark.
 * 4. Bold Sora "KORAKA" wordmark & IBM Plex Mono subtitle slide up & track cleanly.
 * 5. Calm fade out into the app. Tap anywhere to skip.
 */
@Composable
fun KorakaSplashOverlay(
    onFinished: () -> Unit
) {
    val isDark = LocalIsKorakaDark.current
    val bg = if (isDark) KorakaIconBgHex else MaterialTheme.colorScheme.background
    val ink = if (isDark) KorakaIconIvoryHex else MaterialTheme.colorScheme.onBackground
    val muted = ink.copy(alpha = 0.58f)
    val ringColor = if (isDark) KorakaIconSageHex else MaterialTheme.colorScheme.primary

    val badgeScale = remember { Animatable(0.72f) }
    val badgeAlpha = remember { Animatable(0f) }
    val drawProgress = remember { Animatable(0f) }
    val iconCrossfade = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0f) }
    val wordAlpha = remember { Animatable(0f) }
    val wordOffsetY = remember { Animatable(18f) }
    val wordTracking = remember { Animatable(14f) }
    val exitAlpha = remember { Animatable(1f) }

    val ambientSpin = rememberInfiniteTransition(label = "splash_ring_spin")
    val spinDeg by ambientSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "spin"
    )

    LaunchedEffect(Unit) {
        launch { badgeAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing)) }
        launch {
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = 220f
                )
            )
        }
        launch { drawProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing)) }
        launch { ringProgress.animateTo(1f, tween(1300, easing = FastOutSlowInEasing)) }

        delay(480)
        launch { iconCrossfade.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
        delay(120)
        launch { wordAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        launch { wordOffsetY.animateTo(0f, tween(420, easing = FastOutSlowInEasing)) }
        launch { wordTracking.animateTo(6.5f, tween(520, easing = FastOutSlowInEasing)) }

        delay(980)
        exitAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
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
        // Concentric acoustic ripple rings centered behind logo
        Canvas(modifier = Modifier.size(300.dp)) {
            val rp = ringProgress.value
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension * 0.48f

            listOf(0f, 0.22f, 0.44f).forEachIndexed { idx, delayOff ->
                val wave = ((rp - delayOff) / 0.56f).coerceIn(0f, 1f)
                if (wave > 0f && wave < 1f) {
                    val alpha = (1f - wave) * (0.28f - idx * 0.06f)
                    drawCircle(
                        color = ringColor.copy(alpha = alpha),
                        radius = maxR * (0.30f + 0.70f * wave),
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6f)
                    )
                }
            }

            // Subtle orbiting progress arc hugging the squircle badge
            if (rp > 0.1f) {
                val arcR = 68.dp.toPx()
                drawArc(
                    color = ringColor.copy(alpha = 0.36f * wordAlpha.value.coerceAtLeast(0.45f)),
                    startAngle = spinDeg - 45f,
                    sweepAngle = 78f * drawProgress.value,
                    useCenter = false,
                    topLeft = Offset(cx - arcR, cy - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated logo container: draws monogram strokes, then settles smoothly into exact APK icon
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .scale(badgeScale.value)
                    .alpha(badgeAlpha.value)
                    .clip(RoundedCornerShape(28.dp))
                    .background(KorakaIconBgHex)
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Stage 1: Stroke-drawn animated architectural K
                KorakaLogoMark(
                    size = 78.dp,
                    animated = true,
                    drawProgress = drawProgress.value,
                    tintOverride = KorakaIconIvoryHex,
                    accentOverride = KorakaIconSageHex,
                    modifier = Modifier.alpha(1f - iconCrossfade.value)
                )

                // Stage 2: Exact APK launcher icon crossfade + subtle scale settle
                Image(
                    painter = painterResource(id = R.drawable.koraka_app_icon),
                    contentDescription = "Koraka",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(iconCrossfade.value)
                        .scale(0.94f + 0.06f * iconCrossfade.value)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(wordAlpha.value)
                    .offset { IntOffset(0, wordOffsetY.value.dp.roundToPx()) }
            ) {
                Text(
                    text = "KORAKA",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = wordTracking.value.sp
                    ),
                    color = ink
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "AUDIO  •  LYRICS  •  STUDIO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = IbmPlexMonoFontFamily,
                        letterSpacing = 2.sp,
                        fontSize = 10.sp
                    ),
                    color = muted
                )
            }
        }

        // Subtle version & build stamp anchored cleanly at the bottom
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 26.dp)
                .alpha(wordAlpha.value * 0.85f)
        ) {
            Text(
                text = "v${BuildConfig.VERSION_NAME}  ·  BUILD ${BuildConfig.VERSION_CODE}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = IbmPlexMonoFontFamily,
                    letterSpacing = 1.6.sp,
                    fontSize = 10.sp
                ),
                color = ink.copy(alpha = 0.45f)
            )
        }
    }
}
