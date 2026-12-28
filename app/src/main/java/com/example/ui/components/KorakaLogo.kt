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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.draw.rotate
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
 * Creative Sliced-Logo Splash:
 * Zero text, zero background ripples or particles — exclusively the Koraka logo
 * cleanly cut into 4 interlocking geometric diagonal shards that buoyantly float,
 * rotate, and spring-lock into the unified squircle icon before fading into the app.
 */
@Composable
fun KorakaSplashOverlay(
    onFinished: () -> Unit
) {
    val isDark = LocalIsKorakaDark.current
    val bg = if (isDark) KorakaIconBgHex else MaterialTheme.colorScheme.background
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.koraka_app_icon)
    } else {
        null
    }

    // 4 interlocking diagonal polygon slices (with ~1.2% overlap to prevent hairline seams on lock)
    val shardShapes = remember {
        listOf(
            // Piece 0: Upper-left vertical stem sector
            GenericShape { s, _ ->
                moveTo(0f, 0f)
                lineTo(s.width * 0.56f, 0f)
                lineTo(s.width * 0.43f, s.height * 0.58f)
                lineTo(0f, s.height * 0.65f)
                close()
            },
            // Piece 1: Upper-right sage play-wedge sector
            GenericShape { s, _ ->
                moveTo(s.width * 0.54f, 0f)
                lineTo(s.width, 0f)
                lineTo(s.width, s.height * 0.45f)
                lineTo(s.width * 0.41f, s.height * 0.59f)
                close()
            },
            // Piece 2: Lower-left anchor & inner dot sector
            GenericShape { s, _ ->
                moveTo(0f, s.height * 0.63f)
                lineTo(s.width * 0.43f, s.height * 0.56f)
                lineTo(s.width * 0.59f, s.height)
                lineTo(0f, s.height)
                close()
            },
            // Piece 3: Lower-right sweeping arc leg sector
            GenericShape { s, _ ->
                moveTo(s.width * 0.41f, s.height * 0.57f)
                lineTo(s.width, s.height * 0.43f)
                lineTo(s.width, s.height)
                lineTo(s.width * 0.57f, s.height)
                close()
            }
        )
    }

    // Initial buoyant scatter offsets (dp) and tilt angles (deg) for each shard
    val shardStartOffsets = remember {
        listOf(
            Offset(-38f, -32f),
            Offset(42f, -26f),
            Offset(-30f, 38f),
            Offset(36f, 34f)
        )
    }
    val shardStartRotations = remember { listOf(-15f, 14f, 11f, -13f) }

    val p0 = remember { Animatable(0f) }
    val p1 = remember { Animatable(0f) }
    val p2 = remember { Animatable(0f) }
    val p3 = remember { Animatable(0f) }
    val shardProgresses = remember { listOf(p0, p1, p2, p3) }

    val shardAlpha = remember { Animatable(0f) }
    val lockSolidAlpha = remember { Animatable(0f) }
    val lockPulseScale = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            shardAlpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
        val springSpec = spring<Float>(
            dampingRatio = 0.62f,
            stiffness = 195f
        )
        // Buoyant staggered assembly of the 4 cut logo shards
        shardProgresses.forEachIndexed { idx, anim ->
            launch {
                delay(idx * 65L)
                anim.animateTo(1f, springSpec)
            }
        }
        delay(760)
        // Seamless lock into crisp un-sliced squircle icon with subtle settle pulse
        launch { lockSolidAlpha.animateTo(1f, tween(180, easing = FastOutSlowInEasing)) }
        lockPulseScale.animateTo(1.045f, tween(140, easing = FastOutSlowInEasing))
        lockPulseScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 280f))

        delay(260)
        exitAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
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
        val logoSize = 118.dp
        val squircleShape = RoundedCornerShape(29.dp)
        val borderColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)

        Box(
            modifier = Modifier
                .size(logoSize)
                .scale(lockPulseScale.value),
            contentAlignment = Alignment.Center
        ) {
            // Render the 4 cut logo shards assembling buoyantly into the squircle
            shardShapes.forEachIndexed { idx, sliceShape ->
                val t = shardProgresses[idx].value
                val inv = 1f - t
                val off = shardStartOffsets[idx]
                val rot = shardStartRotations[idx] * inv
                val shardScale = 0.86f + 0.14f * t

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(shardAlpha.value * (1f - lockSolidAlpha.value * 0.92f))
                        .offset {
                            IntOffset(
                                x = (off.x * inv).dp.roundToPx(),
                                y = (off.y * inv).dp.roundToPx()
                            )
                        }
                        .rotate(rot)
                        .scale(shardScale)
                        .clip(sliceShape)
                        .clip(squircleShape)
                ) {
                    AsyncImage(
                        model = R.drawable.koraka_app_icon,
                        contentDescription = if (idx == 0) "Koraka" else null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Unified crisp Koraka squircle icon upon shard lock
            if (lockSolidAlpha.value > 0f) {
                AsyncImage(
                    model = R.drawable.koraka_app_icon,
                    contentDescription = "Koraka",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(lockSolidAlpha.value)
                        .clip(squircleShape)
                        .border(1.dp, borderColor, squircleShape)
                )
            }
        }
    }
}
