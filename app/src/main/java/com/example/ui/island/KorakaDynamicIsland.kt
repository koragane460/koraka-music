package com.example.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.InterFamily
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Sleek iPhone-inspired Dynamic Island capsule shared by the real system overlay
 * service and the live interactive Settings preview.
 *
 * - Single continuously morphing Surface (spring-animated width, height, and corner radius)
 * - Clean rounded-square album poster (zero center hole)
 * - Expanded card: live quoted synced lyric line with smooth fade+slide-up transition,
 *   slim progress bar, and 3 centered transport buttons (NO X button)
 * - Swipe UP from bottom-to-top in either state to stop playback & dismiss with bounce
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
    val rawBg = remember(style.backgroundHex) { parseSafeColor(style.backgroundHex, Color(0xFF08090B)) }
    val bgColor = rawBg
    val accentColor = remember(style.accentHex) { parseSafeColor(style.accentHex, Color(0xFF6FA888)) }
    val isLightBg = bgColor.luminance() > 0.58f
    val fgPrimary = if (isLightBg) Color(0xFF0E1014) else Color.White
    val fgMuted = if (isLightBg) Color(0xFF525864) else Color.White.copy(alpha = 0.62f)
    val rimColor = if (isLightBg) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.12f)
    val solidAlpha = style.opacity.coerceIn(0.84f, 1.0f)

    val sizeScale = when (style.sizePreset) {
        "Kecil" -> 0.90f
        "Besar" -> 1.08f
        else -> 1.0f
    }

    val morphSpring = spring<Dp>(
        dampingRatio = 0.80f,
        stiffness = 380f
    )

    val targetWidth = if (expanded) (328f * sizeScale.coerceAtMost(1.04f)).dp else (248f * sizeScale).dp
    val hasLyricContent = snapshot.currentLyricLine.isNotBlank()
    val targetHeight = if (expanded) {
        if (hasLyricContent) (198f * sizeScale.coerceAtMost(1.05f)).dp else (172f * sizeScale.coerceAtMost(1.05f)).dp
    } else {
        (44f * sizeScale).dp
    }
    val targetCorner = if (expanded) 30.dp else 22.dp

    val animatedWidth by animateDpAsState(targetValue = targetWidth, animationSpec = morphSpring, label = "di_w")
    val animatedHeight by animateDpAsState(targetValue = targetHeight, animationSpec = morphSpring, label = "di_h")
    val animatedCorner by animateDpAsState(targetValue = targetCorner, animationSpec = morphSpring, label = "di_c")

    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(snapshot.trackId, snapshot.hasTrack) {
        if (snapshot.hasTrack) {
            dismissed = false
            dragOffsetY.snapTo(0f)
        }
    }

    val dismissThresholdPx = -120f
    val dragProgress = (abs(dragOffsetY.value.coerceAtMost(0f)) / abs(dismissThresholdPx)).coerceIn(0f, 1f)
    val cardAlpha = (1f - dragProgress * 0.65f).coerceIn(0.25f, 1f)

    if (dismissed) return

    Column(
        modifier = modifier
            .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
            .graphicsLayer {
                alpha = cardAlpha
                val shrink = 1f - (dragProgress * 0.06f)
                scaleX = shrink
                scaleY = shrink
            }
            .pointerInput(expanded) {
                var accumY = 0f
                detectVerticalDragGestures(
                    onDragStart = { accumY = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        accumY = (accumY + dragAmount).coerceIn(-360f, 20f)
                        scope.launch { dragOffsetY.snapTo(accumY) }
                    },
                    onDragEnd = {
                        if (accumY <= dismissThresholdPx) {
                            scope.launch {
                                dragOffsetY.animateTo(
                                    targetValue = -420f,
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 500f)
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
        val pillShape = RoundedCornerShape(animatedCorner)
        Surface(
            color = bgColor.copy(alpha = solidAlpha),
            shape = pillShape,
            modifier = Modifier
                .width(animatedWidth)
                .height(animatedHeight)
                .shadow(
                    elevation = if (expanded) 20.dp else 12.dp,
                    shape = pillShape,
                    clip = false,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                )
                .border(0.75.dp, rimColor, pillShape)
                .clip(pillShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !expanded
                ) { onExpandedChange(true) }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            if (isLightBg) {
                                listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)
                            } else {
                                listOf(Color.White.copy(alpha = 0.055f), Color.Transparent)
                            }
                        )
                    )
            ) {
                AnimatedContent(
                    targetState = expanded,
                    transitionSpec = {
                        fadeIn(tween(durationMillis = 190, delayMillis = 40)) togetherWith
                            fadeOut(tween(durationMillis = 110))
                    },
                    label = "di_content_crossfade"
                ) { isExpanded ->
                    if (!isExpanded) {
                        // COMPACT PILL: Rounded-square poster (no hole) + 1-line title + timer + sleek waveform
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 7.dp, end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            DynamicIslandPoster(
                                artworkUrl = snapshot.artworkUrl,
                                accentColor = accentColor,
                                size = (29f * sizeScale).dp,
                                cornerRadius = (8f * sizeScale).dp
                            )

                            Text(
                                text = snapshot.title.ifBlank { "Koraka" },
                                color = fgPrimary,
                                fontFamily = InterFamily,
                                fontSize = (12.5f * sizeScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (style.showTime) {
                                Text(
                                    text = formatShortTime(snapshot.positionMs),
                                    color = fgMuted,
                                    fontFamily = JetBrainsMono,
                                    fontSize = (10f * sizeScale).sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }

                            if (snapshot.hasError) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Coba lagi",
                                    tint = Color(0xFFFF6B6B),
                                    modifier = Modifier.size((16f * sizeScale).dp)
                                )
                            } else {
                                MiniEqualizerWave(
                                    isPlaying = snapshot.isPlaying,
                                    color = accentColor
                                )
                            }
                        }
                    } else {
                        // EXPANDED iPhone-STYLE ISLAND:
                        // Top: Rounded-square poster (no hole) + Title/Artist + Collapse chevron
                        // Mid: Animated quoted synced lyric line (fade + slide up from bottom)
                        // Bar: Slim progress bar + mm:ss timestamps
                        // Controls: 3 centered buttons (Prev | Play/Pause/Retry | Next) — NO X button!
                        val progress = if (snapshot.durationMs > 0L) {
                            (snapshot.positionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Header Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onOpenApp() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DynamicIslandPoster(
                                    artworkUrl = snapshot.artworkUrl,
                                    accentColor = accentColor,
                                    size = 46.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = snapshot.title.ifBlank { "Koraka Music" },
                                        color = fgPrimary,
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = snapshot.artist.ifBlank { "Sedang diputar" },
                                        color = fgMuted,
                                        fontFamily = InterFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal,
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
                                        tint = fgMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // Quoted Live Synced Lyric Line (smooth fade + slide up from bottom)
                            if (hasLyricContent) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedContent(
                                        targetState = snapshot.currentLyricLine.trim(),
                                        transitionSpec = {
                                            (slideInVertically(
                                                animationSpec = tween(320),
                                                initialOffsetY = { (it * 0.65f).toInt() }
                                            ) + fadeIn(tween(300))) togetherWith
                                                (slideOutVertically(
                                                    animationSpec = tween(220),
                                                    targetOffsetY = { -(it * 0.55f).toInt() }
                                                ) + fadeOut(tween(180)))
                                        },
                                        label = "di_lyric_line"
                                    ) { line ->
                                        Text(
                                            text = "\"$line\"",
                                            color = fgPrimary.copy(alpha = 0.92f),
                                            fontFamily = InterFamily,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontStyle = FontStyle.Italic,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 16.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            // Slim Progress Bar + Timestamps
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(fgPrimary.copy(alpha = 0.14f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .height(3.5.dp)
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

                            // Centered 3 Transport Buttons (Prev | Play/Pause/Retry | Next) — NO X button
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 4.dp),
                                horizontalArrangement = Arrangement.Center,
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
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(18.dp))

                                IconButton(
                                    onClick = if (snapshot.hasError) onRetry else onPlayPause,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (snapshot.hasError) Color(0xFFFF6B6B) else accentColor)
                                ) {
                                    when {
                                        snapshot.isBuffering -> CircularProgressIndicator(
                                            color = if (accentColor.luminance() > 0.55f) Color(0xFF08090B) else Color.White,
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
                                            tint = if (accentColor.luminance() > 0.55f) Color(0xFF08090B) else Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(18.dp))

                                IconButton(
                                    onClick = onNext,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "Berikutnya",
                                        tint = fgPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            // Subtle swipe-up grabber bar
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(end = 4.dp)
                                    .width(34.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(fgMuted.copy(alpha = 0.30f))
                            )
                        }
                    }
                }
            }
        }

        // Hint chip appears only when user drags upward to stop music
        if (dragProgress > 0.14f) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (dragProgress >= 0.90f) "Lepas untuk berhenti total" else "Tarik ke atas untuk berhenti",
                color = Color(0xFFFF6B6B),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .alpha(dragProgress)
            )
        }
    }
}

/**
 * Clean rounded-square album artwork poster — ZERO center holes or vinyl cutouts.
 */
@Composable
fun DynamicIslandPoster(
    artworkUrl: String,
    accentColor: Color,
    size: Dp = 30.dp,
    cornerRadius: Dp = 8.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF1A1D22))
            .border(0.6.dp, Color.White.copy(alpha = 0.16f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (artworkUrl.isNotBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(size * 0.50f)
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
