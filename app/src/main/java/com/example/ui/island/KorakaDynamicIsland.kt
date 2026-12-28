package com.example.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.JetBrainsMono
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Interactive Dynamic Island capsule shared by BOTH the real system overlay service
 * and the live interactive Settings preview.
 *
 * Features:
 * - Compact pill with spinning cassette/vinyl poster disc, crisp single-line title & mm:ss timer
 * - Tap to morph smoothly (bouncy spring) into an expanded mini control card
 * - Swipe UP from bottom-to-top in either compact or expanded state to stop playback & dismiss with bounce
 */
@Composable
fun KorakaDynamicIslandCard(
    snapshot: DynamicIslandSnapshot,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onPlayPause: () -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onStopTotal: () -> Unit,
    onOpenApp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val style = snapshot.style
    val bgColor = remember(style.backgroundHex) { parseSafeColor(style.backgroundHex, Color(0xFF0E1014)) }
    val accentColor = remember(style.accentHex) { parseSafeColor(style.accentHex, Color(0xFF6FA888)) }
    val isLightBg = bgColor.luminance() > 0.55f
    val fgPrimary = if (isLightBg) Color(0xFF111317) else Color.White
    val fgMuted = if (isLightBg) Color(0xFF525864) else Color.White.copy(alpha = 0.68f)
    val borderColor = if (isLightBg) Color.Black.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.42f)

    val sizeScale = when (style.sizePreset) {
        "Kecil" -> 0.88f
        "Besar" -> 1.12f
        else -> 1.0f
    }

    val spinDurationMs = when (style.spinSpeed) {
        "Lambat" -> 9000
        "Cepat" -> 3200
        else -> 5800
    }

    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(snapshot.trackId, snapshot.hasTrack) {
        if (snapshot.hasTrack) {
            dismissed = false
            dragOffsetY.snapTo(0f)
        }
    }

    // Keep subtle bounce entrance whenever appearing or changing expanded mode
    val dismissThresholdPx = -120f
    val dragProgress = (abs(dragOffsetY.value.coerceAtMost(0f)) / abs(dismissThresholdPx)).coerceIn(0f, 1f)
    val cardAlpha = (1f - dragProgress * 0.65f).coerceIn(0.25f, 1f)

    if (dismissed) return

    Column(
        modifier = modifier
            .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
            .graphicsLayer {
                alpha = cardAlpha
                val shrink = 1f - (dragProgress * 0.08f)
                scaleX = shrink
                scaleY = shrink
            }
            .pointerInput(expanded) {
                var accumY = 0f
                detectVerticalDragGestures(
                    onDragStart = { accumY = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        accumY = (accumY + dragAmount).coerceIn(-360f, 24f)
                        scope.launch { dragOffsetY.snapTo(accumY) }
                    },
                    onDragEnd = {
                        if (accumY <= dismissThresholdPx) {
                            scope.launch {
                                dragOffsetY.animateTo(
                                    targetValue = -420f,
                                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f)
                                )
                                dismissed = true
                                onStopTotal()
                            }
                        } else {
                            scope.launch {
                                dragOffsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                (scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f)
                ) + fadeIn(tween(150))) togetherWith
                    (scaleOut(
                        targetScale = 0.90f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f)
                    ) + fadeOut(tween(110)))
            },
            label = "dynamic_island_morph"
        ) { isExpanded ->
            if (!isExpanded) {
                // COMPACT PILL: Single tidy horizontal row — spinning cassette-poster disc + 1-line title + timer
                val pillHeight = (44f * sizeScale).dp
                val discSize = (32f * sizeScale).dp
                val minWidth = (188f * sizeScale).dp
                val maxWidth = (292f * sizeScale).dp

                Surface(
                    color = bgColor.copy(alpha = style.opacity.coerceIn(0.65f, 1f)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .widthIn(min = minWidth, max = maxWidth)
                        .height(pillHeight)
                        .shadow(elevation = 10.dp, shape = RoundedCornerShape(50), clip = false)
                        .border(0.9.dp, borderColor, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable { onExpandedChange(true) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 7.dp, end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        SpinningCassettePosterDisc(
                            artworkUrl = snapshot.artworkUrl,
                            isPlaying = snapshot.isPlaying && !snapshot.hasError,
                            accentColor = accentColor,
                            spinDurationMs = spinDurationMs,
                            size = discSize
                        )

                        // Title + Time strictly 1-line each so capsule NEVER grows downward
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = snapshot.title.ifBlank { "Koraka" },
                                color = fgPrimary,
                                fontSize = (12.5f * sizeScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (style.showTime) {
                                Text(
                                    text = formatShortTime(snapshot.positionMs),
                                    color = accentColor,
                                    fontFamily = JetBrainsMono,
                                    fontSize = (10.5f * sizeScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        if (snapshot.hasError) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Coba lagi",
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size((17f * sizeScale).dp)
                            )
                        } else {
                            MiniEqualizerWave(
                                isPlaying = snapshot.isPlaying,
                                color = accentColor
                            )
                        }
                    }
                }
            } else {
                // EXPANDED CARD: Sleek mini control deck with spinning cassette-poster, progress bar & 48dp controls
                val cardWidth = (316f * sizeScale.coerceAtMost(1.06f)).dp
                val artSize = (54f * sizeScale).dp
                val progress = if (snapshot.durationMs > 0L) {
                    (snapshot.positionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Surface(
                    color = bgColor.copy(alpha = style.opacity.coerceIn(0.65f, 1f)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .width(cardWidth)
                        .shadow(elevation = 16.dp, shape = RoundedCornerShape(28.dp), clip = false)
                        .border(1.dp, borderColor, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Row: Cassette-Poster Art + Title/Artist + Collapse
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenApp() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SpinningCassettePosterDisc(
                                artworkUrl = snapshot.artworkUrl,
                                isPlaying = snapshot.isPlaying && !snapshot.hasError,
                                accentColor = accentColor,
                                spinDurationMs = spinDurationMs,
                                size = artSize
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = snapshot.title.ifBlank { "Koraka Music" },
                                    color = fgPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = snapshot.artist.ifBlank { "Sedang diputar" },
                                    color = fgMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onExpandedChange(false) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Perkecil Dynamic Island",
                                    tint = fgMuted
                                )
                            }
                        }

                        // Thin live progress bar + optional mm:ss timer
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(fgPrimary.copy(alpha = 0.14f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(accentColor)
                                )
                            }
                            if (style.showTime) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = formatShortTime(snapshot.positionMs),
                                        color = fgMuted,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = if (snapshot.durationMs > 0L) formatShortTime(snapshot.durationMs) else "--:--",
                                        color = fgMuted,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        // Transport Controls Row (all 48dp minimum touch targets!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPrevious,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Sebelumnya",
                                    tint = fgPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            IconButton(
                                onClick = if (snapshot.hasError) onRetry else onPlayPause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (snapshot.hasError) Color(0xFFFF6B6B) else accentColor)
                            ) {
                                when {
                                    snapshot.isBuffering -> CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    snapshot.hasError -> Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Coba lagi",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    else -> Icon(
                                        imageVector = if (snapshot.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Putar atau jeda",
                                        tint = if (accentColor.luminance() > 0.55f) Color(0xFF0E1014) else Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onNext,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Berikutnya",
                                    tint = fgPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    scope.launch {
                                        dragOffsetY.animateTo(
                                            targetValue = -380f,
                                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f)
                                        )
                                        dismissed = true
                                        onStopTotal()
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hentikan musik",
                                    tint = Color(0xFFFF6B6B),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Subtle swipe-up handle bar
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(34.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(fgMuted.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }

        // Dynamic hint chip appearing only while user drags upward to stop music
        if (dragProgress > 0.14f) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (dragProgress >= 0.92f) "Lepas untuk hentikan total" else "Tarik ke atas untuk berhenti",
                color = Color(0xFFFF6B6B),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .alpha(dragProgress)
            )
        }
    }
}

/**
 * Spinning hybrid cassette-reel & vinyl disc merging the album poster inside a glossy rotating reel.
 */
@Composable
fun SpinningCassettePosterDisc(
    artworkUrl: String,
    isPlaying: Boolean,
    accentColor: Color,
    spinDurationMs: Int = 5800,
    size: Dp = 32.dp
) {
    val infinite = rememberInfiniteTransition(label = "cassette_spin")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spinDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_angle"
    )
    var frozenAngle by remember { mutableFloatStateOf(0f) }
    val appliedAngle = if (isPlaying) {
        frozenAngle = spinAngle
        spinAngle
    } else frozenAngle

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF1A1D22))
            .rotate(appliedAngle),
        contentAlignment = Alignment.Center
    ) {
        if (artworkUrl.isNotBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(size * 0.48f)
            )
        }
        // Subtle cassette-vinyl groove ring + spindle hub drawn right over the rotating poster
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                color = Color.Black.copy(alpha = 0.55f),
                radius = r - 1.dp.toPx(),
                style = Stroke(width = 2.dp.toPx())
            )
            // Cassette notch highlights
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.White.copy(alpha = 0.35f), Color.Transparent, Color.White.copy(alpha = 0.25f), Color.Transparent)
                ),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 1.2.dp.toPx())
            )
            // Center spindle hole + tiny cassette teeth
            drawCircle(
                color = Color(0xFF0E1014),
                radius = r * 0.24f
            )
            drawCircle(
                color = accentColor,
                radius = r * 0.24f,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(center.x - r * 0.08f, center.y - r * 0.2f),
                size = Size(r * 0.16f, r * 0.07f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

@Composable
private fun MiniEqualizerWave(
    isPlaying: Boolean,
    color: Color
) {
    val infinite = rememberInfiniteTransition(label = "mini_eq")
    val bar1 by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(460, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val bar2 by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val bar3 by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.height(14.dp)
    ) {
        val h1 = if (isPlaying) bar1 else 0.3f
        val h2 = if (isPlaying) bar2 else 0.55f
        val h3 = if (isPlaying) bar3 else 0.3f
        listOf(h1, h2, h3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((13f * fraction).dp.coerceAtLeast(3.dp))
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

private fun formatShortTime(epochMs: Long): String {
    val totalSec = (epochMs / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return "%d:%02d".format(m, s)
}

fun parseSafeColor(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex.trim()))
}.getOrDefault(fallback)
