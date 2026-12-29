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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.InterFamily
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Dimensional iPhone-inspired Dynamic Island capsule shared by the floating overlay
 * service and the interactive Settings preview.
 *
 * - Compact: Rounded-square poster + 1-line title + timer + live equalizer wave
 * - Expanded: Ambient tinted album artwork backdrop, glowing rim highlight, large poster,
 *   live waveform badge, elevated quoted synced lyric line (fade + slide-up), sleek
 *   progress bar with live dot thumb, and tactile centered Prev / Play-Pause / Next controls
 * - Free 2D dragging:
 *   • Pull UP past threshold -> bounce dismiss & stop total
 *   • Pull DOWN generously -> smooth elastic room; while compact, expands smoothly!
 *   • Drag LEFT / RIGHT -> slides freely horizontally across screen; hard flick stops & dismisses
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
    onDragDelta: ((dx: Float, dy: Float) -> Unit)? = null,
    onDragRelease: ((totalDx: Float, totalDy: Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val style = snapshot.style
    val bgColor = remember(style.backgroundHex) { parseSafeColor(style.backgroundHex, Color(0xFF08090B)) }
    val accentColor = remember(style.accentHex) { parseSafeColor(style.accentHex, Color(0xFF6FA888)) }
    val isLightBg = bgColor.luminance() > 0.58f
    val fgPrimary = if (isLightBg) Color(0xFF0E1014) else Color.White
    val fgMuted = if (isLightBg) Color(0xFF525864) else Color.White.copy(alpha = 0.65f)
    val rimColor = if (isLightBg) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.18f)
    val solidAlpha = style.opacity.coerceIn(0.86f, 1.0f)

    val sizeScale = when (style.sizePreset) {
        "Kecil" -> 0.90f
        "Besar" -> 1.08f
        else -> 1.0f
    }

    val morphSpring = spring<Dp>(
        dampingRatio = 0.78f,
        stiffness = 380f
    )

    val hasLyricContent = snapshot.currentLyricLine.isNotBlank()
    val targetWidth = if (expanded) (340f * sizeScale.coerceAtMost(1.04f)).dp else (252f * sizeScale).dp
    val targetHeight = if (expanded) {
        if (hasLyricContent) (226f * sizeScale.coerceAtMost(1.04f)).dp else (188f * sizeScale.coerceAtMost(1.04f)).dp
    } else {
        (46f * sizeScale).dp
    }
    val targetCorner = if (expanded) 34.dp else 23.dp

    val animatedWidth by animateDpAsState(targetValue = targetWidth, animationSpec = morphSpring, label = "di_w")
    val animatedHeight by animateDpAsState(targetValue = targetHeight, animationSpec = morphSpring, label = "di_h")
    val animatedCorner by animateDpAsState(targetValue = targetCorner, animationSpec = morphSpring, label = "di_c")

    val scope = rememberCoroutineScope()
    val localDragX = remember { Animatable(0f) }
    val localDragY = remember { Animatable(0f) }
    var totalDragX by remember { mutableStateOf(0f) }
    var totalDragY by remember { mutableStateOf(0f) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(snapshot.trackId, snapshot.hasTrack) {
        if (snapshot.hasTrack) {
            dismissed = false
            localDragX.snapTo(0f)
            localDragY.snapTo(0f)
            totalDragX = 0f
            totalDragY = 0f
        }
    }

    val dismissUpPx = -125f
    val dismissSidePx = 220f
    val expandDownPx = 64f
    val useWindowDrag = onDragDelta != null

    val effX = if (useWindowDrag) totalDragX else localDragX.value
    val effY = if (useWindowDrag) totalDragY else localDragY.value

    val upProgress = (abs(effY.coerceAtMost(0f)) / abs(dismissUpPx)).coerceIn(0f, 1f)
    val sideProgress = (abs(effX) / dismissSidePx).coerceIn(0f, 1f)
    val dismissProgress = maxOf(upProgress, sideProgress)
    val cardAlpha = (1f - dismissProgress * 0.62f).coerceIn(0.28f, 1f)

    if (dismissed) return

    Column(
        modifier = modifier
            .graphicsLayer {
                if (!useWindowDrag) {
                    translationX = localDragX.value
                    translationY = localDragY.value
                }
                alpha = cardAlpha
                val shrink = 1f - (dismissProgress * 0.06f)
                scaleX = shrink
                scaleY = shrink
            }
            .pointerInput(expanded, useWindowDrag) {
                var accumX = 0f
                var accumY = 0f
                detectDragGestures(
                    onDragStart = {
                        accumX = 0f
                        accumY = 0f
                        totalDragX = 0f
                        totalDragY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumX += dragAmount.x
                        accumY += dragAmount.y
                        if (useWindowDrag) {
                            totalDragX = accumX
                            totalDragY = accumY
                            onDragDelta?.invoke(dragAmount.x, dragAmount.y)
                        } else {
                            val clampedX = accumX.coerceIn(-120f, 120f)
                            val clampedY = accumY.coerceIn(-140f, 160f)
                            scope.launch {
                                localDragX.snapTo(clampedX)
                                localDragY.snapTo(clampedY)
                            }
                        }
                    },
                    onDragEnd = {
                        val shouldDismiss = accumY <= dismissUpPx || abs(accumX) >= dismissSidePx
                        val shouldExpandFromPull = !expanded && accumY >= expandDownPx && abs(accumX) < 100f
                        totalDragX = 0f
                        totalDragY = 0f
                        if (useWindowDrag) {
                            onDragRelease?.invoke(accumX, accumY)
                        }
                        when {
                            shouldDismiss -> {
                                if (!useWindowDrag) {
                                    scope.launch {
                                        if (accumY <= dismissUpPx) {
                                            localDragY.animateTo(-360f, spring(dampingRatio = 0.8f, stiffness = 480f))
                                        } else {
                                            localDragX.animateTo(if (accumX > 0) 420f else -420f, spring(dampingRatio = 0.8f, stiffness = 480f))
                                        }
                                        dismissed = true
                                        onStopTotal()
                                    }
                                } else {
                                    dismissed = true
                                    onStopTotal()
                                }
                            }
                            shouldExpandFromPull -> {
                                onExpandedChange(true)
                                if (!useWindowDrag) {
                                    scope.launch {
                                        localDragX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                                        localDragY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                                    }
                                }
                            }
                            else -> {
                                if (!useWindowDrag) {
                                    scope.launch {
                                        localDragX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                                        localDragY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                                    }
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        totalDragX = 0f
                        totalDragY = 0f
                        onDragRelease?.invoke(0f, 0f)
                        if (!useWindowDrag) {
                            scope.launch {
                                localDragX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                                localDragY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                            }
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
                    elevation = if (expanded) 26.dp else 14.dp,
                    shape = pillShape,
                    clip = false,
                    ambientColor = accentColor.copy(alpha = 0.35f),
                    spotColor = Color.Black
                )
                .border(
                    width = if (expanded) 1.dp else 0.75.dp,
                    brush = if (expanded) {
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = if (isLightBg) 0.35f else 0.24f),
                                accentColor.copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    } else {
                        Brush.linearGradient(listOf(rimColor, rimColor))
                    },
                    shape = pillShape
                )
                .clip(pillShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !expanded
                ) { onExpandedChange(true) }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Rich blurred ambient album backdrop inside expanded card for premium depth
                if (expanded && snapshot.artworkUrl.isNotBlank() && !isLightBg) {
                    AsyncImage(
                        model = snapshot.artworkUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.26f,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.18f)
                            .blur(24.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (expanded && !isLightBg) {
                                Brush.verticalGradient(
                                    0f to bgColor.copy(alpha = 0.56f),
                                    0.55f to bgColor.copy(alpha = 0.78f),
                                    1f to bgColor.copy(alpha = 0.94f)
                                )
                            } else {
                                Brush.verticalGradient(
                                    if (isLightBg) listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                                    else listOf(Color.White.copy(alpha = 0.06f), Color.Transparent)
                                )
                            }
                        )
                )

                AnimatedContent(
                    targetState = expanded,
                    transitionSpec = {
                        fadeIn(tween(durationMillis = 190, delayMillis = 40)) togetherWith
                            fadeOut(tween(durationMillis = 110))
                    },
                    label = "di_content_crossfade"
                ) { isExpanded ->
                    if (!isExpanded) {
                        // COMPACT PILL
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 8.dp, end = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            DynamicIslandPoster(
                                artworkUrl = snapshot.artworkUrl,
                                accentColor = accentColor,
                                size = (30f * sizeScale).dp,
                                cornerRadius = (9f * sizeScale).dp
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
                                MiniEqualizerWave(isPlaying = snapshot.isPlaying, color = accentColor)
                            }
                        }
                    } else {
                        // EXPANDED DIMENSIONAL iPhone-STYLE ISLAND
                        val progress = if (snapshot.durationMs > 0L) {
                            (snapshot.positionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top Row: Elevated Poster + Title/Artist + Wave + Collapse
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onOpenApp() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            ambientColor = accentColor.copy(alpha = 0.5f),
                                            spotColor = Color.Black
                                        )
                                ) {
                                    DynamicIslandPoster(
                                        artworkUrl = snapshot.artworkUrl,
                                        accentColor = accentColor,
                                        size = 54.dp,
                                        cornerRadius = 14.dp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = snapshot.title.ifBlank { "Koraka Music" },
                                        color = fgPrimary,
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MiniEqualizerWave(isPlaying = snapshot.isPlaying, color = accentColor)
                                        Text(
                                            text = snapshot.artist.ifBlank { "Sedang diputar" },
                                            color = fgMuted,
                                            fontFamily = InterFamily,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onExpandedChange(false) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(fgPrimary.copy(alpha = 0.08f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = "Perkecil Dynamic Island",
                                        tint = fgPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // Elevated Lyric Pill Zone
                            if (hasLyricContent) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(fgPrimary.copy(alpha = if (isLightBg) 0.06f else 0.08f))
                                        .border(0.6.dp, fgPrimary.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedContent(
                                        targetState = snapshot.currentLyricLine.trim(),
                                        transitionSpec = {
                                            (slideInVertically(tween(300)) { (it * 0.6f).toInt() } + fadeIn(tween(280))) togetherWith
                                                (slideOutVertically(tween(200)) { -(it * 0.5f).toInt() } + fadeOut(tween(160)))
                                        },
                                        label = "di_lyric_line"
                                    ) { line ->
                                        val isInst = line == "♪" || line == "♫" || line == "🎵" || line == "🎶" ||
                                            line.equals("[instrumental]", ignoreCase = true) ||
                                            line.equals("instrumental", ignoreCase = true)
                                        if (isInst) {
                                            Box(
                                                modifier = Modifier.fillMaxWidth(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MusicNote,
                                                    contentDescription = "Instrumental",
                                                    tint = fgPrimary.copy(alpha = 0.92f),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "\"$line\"",
                                                color = fgPrimary.copy(alpha = 0.94f),
                                                fontFamily = InterFamily,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                fontStyle = FontStyle.Italic,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                lineHeight = 16.5.sp,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            // Glowing Slim Progress Bar with Dot Thumb
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(fgPrimary.copy(alpha = 0.16f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(accentColor.copy(alpha = 0.75f), accentColor)
                                                )
                                            )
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

                            // Tactile Elevated Transport Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onPrevious,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(fgPrimary.copy(alpha = 0.08f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipPrevious,
                                        contentDescription = "Sebelumnya",
                                        tint = fgPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                                IconButton(
                                    onClick = if (snapshot.hasError) onRetry else onPlayPause,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = CircleShape,
                                            ambientColor = accentColor.copy(alpha = 0.55f),
                                            spotColor = accentColor.copy(alpha = 0.45f)
                                        )
                                        .clip(CircleShape)
                                        .background(if (snapshot.hasError) Color(0xFFFF6B6B) else accentColor)
                                ) {
                                    when {
                                        snapshot.isBuffering -> CircularProgressIndicator(
                                            color = if (accentColor.luminance() > 0.55f) Color(0xFF08090B) else Color.White,
                                            strokeWidth = 2.2.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        snapshot.hasError -> Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Coba lagi",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        else -> Icon(
                                            imageVector = if (snapshot.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Putar atau jeda",
                                            tint = if (accentColor.luminance() > 0.55f) Color(0xFF08090B) else Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                                IconButton(
                                    onClick = onNext,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(fgPrimary.copy(alpha = 0.08f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "Berikutnya",
                                        tint = fgPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dynamic gesture hint chip when dragging to dismiss
        if (dismissProgress > 0.16f) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    upProgress >= 0.90f || sideProgress >= 0.90f -> "Lepas untuk berhenti total"
                    sideProgress > upProgress -> "Geser samping untuk tutup"
                    else -> "Tarik ke atas untuk berhenti"
                },
                color = Color(0xFFFF6B6B),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.86f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .alpha(dismissProgress)
            )
        }
    }
}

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
            .border(0.6.dp, Color.White.copy(alpha = 0.18f), shape),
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
