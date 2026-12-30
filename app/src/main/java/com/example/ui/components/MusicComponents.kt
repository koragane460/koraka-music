package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.roundToInt
import coil.compose.AsyncImage
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KorakaSurfaceStyle
import com.example.ui.theme.LocalIsKorakaDark
import com.example.ui.theme.LocalKorakaSurfaceStyle
import com.example.ui.theme.korakaBorderBrush
import com.example.ui.theme.korakaContainerBrush
import java.util.Locale

@Composable
fun TrackRowItem(
    track: MusicTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    onAddClick: (() -> Unit)? = null,
    rank: Int? = null,
    showSourceBadge: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val surfaceStyle = LocalKorakaSurfaceStyle.current
    val rowCorner = when (surfaceStyle) {
        KorakaSurfaceStyle.LIQUID_GLASS -> 16.dp
        KorakaSurfaceStyle.NORMAL -> 10.dp
        KorakaSurfaceStyle.DEFAULT -> 13.dp
    }
    val thumbSize = if (compact) 42.dp else 50.dp
    val vertPad = if (compact) 6.dp else 9.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(rowCorner))
            .background(korakaContainerBrush(isAccent = isCurrent))
            .border(
                width = if (isCurrent) 1.dp else 0.75.dp,
                brush = korakaBorderBrush(isAccent = isCurrent),
                shape = RoundedCornerShape(rowCorner)
            )
            .clickable(onClick = onClick)
            .testTag("track_row_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = vertPad),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (rank != null) {
                Box(
                    modifier = Modifier.width(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (rank < 10) "0$rank" else "$rank",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = if (rank <= 3) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (rank <= 3) cs.primary else cs.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            Box(
                modifier = Modifier
                    .size(thumbSize)
                    .clip(RoundedCornerShape(10.dp))
                    .background(cs.surfaceVariant)
                    .border(0.6.dp, cs.outlineVariant, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (track.artworkUrl.isNotBlank()) {
                    AsyncImage(
                        model = track.artworkUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (isCurrent && isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniEqualizerBars(barColor = Color.White, maxHeightDp = 14)
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCurrent) cs.primary else cs.onSurface,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (showSourceBadge && !compact) {
                        Text(
                            text = track.sourceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = cs.primary,
                            maxLines = 1
                        )
                    }
                }
                if (!compact && (track.durationMs > 0L || track.genre.isNotBlank())) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        if (track.durationMs > 0L) {
                            Text(
                                text = formatDurationMs(track.durationMs),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = cs.onSurfaceVariant.copy(alpha = 0.72f)
                            )
                        }
                        if (track.genre.isNotBlank()) {
                            Text(
                                text = if (track.durationMs > 0L) "· ${track.genre}" else track.genre,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onLikeClick,
                modifier = Modifier.testTag("like_btn_${track.id}")
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Sukai lagu",
                    tint = if (isLiked) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier.size(19.dp)
                )
            }

            if (onAddClick != null) {
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier.testTag("add_btn_${track.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah ke playlist",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TrackSquareCard(
    track: MusicTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .width(146.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("track_card_${track.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(cs.surfaceVariant)
                .border(
                    if (isCurrent) 1.5.dp else 0.75.dp,
                    if (isCurrent) cs.primary else cs.outlineVariant,
                    RoundedCornerShape(12.dp)
                )
        ) {
            AsyncImage(
                model = track.artworkUrl,
                contentDescription = track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.52f)
                        )
                    )
            )
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isCurrent && isPlaying) cs.primary else Color.Black.copy(alpha = 0.72f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isCurrent && isPlaying) {
                    MiniEqualizerBars(barColor = cs.onPrimary, maxHeightDp = 12)
                } else {
                    Icon(
                        imageVector = if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Putar",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = track.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (isCurrent) cs.primary else cs.onBackground,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ArtistCircleCard(
    artist: MusicArtist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .width(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(cs.surfaceVariant)
                .border(1.dp, cs.outlineVariant, CircleShape)
                .padding(2.dp)
        ) {
            AsyncImage(
                model = artist.pictureUrl,
                contentDescription = artist.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.titleSmall,
            color = cs.onBackground,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (artist.fanCount > 0) {
            Text(
                text = if (artist.fanCount >= 1_000_000) {
                    String.format(Locale.US, "%.1fM", artist.fanCount / 1_000_000f)
                } else "${artist.fanCount / 1_000}K",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = cs.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    playerState: PlayerState,
    onBarClick: () -> Unit,
    onLyricsClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsKorakaDark.current
    val surfaceStyle = LocalKorakaSurfaceStyle.current
    val isGlass = surfaceStyle == KorakaSurfaceStyle.LIQUID_GLASS
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 52.dp.toPx() }
    var rawDragY by remember(track.id) { mutableFloatStateOf(0f) }
    val dragOffsetY by animateFloatAsState(
        targetValue = rawDragY,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
        label = "mini_dismiss_drag_y"
    )
    val dismissAlpha = (1f - (dragOffsetY / (dismissThresholdPx * 2.2f))).coerceIn(0.35f, 1f)

    val totalDur = if (playerState.durationMs > 0L) playerState.durationMs else playerState.fullDurationMs
    val progress = if (totalDur > 0L) {
        (playerState.positionMs.toFloat() / totalDur.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val thumbScale by animateFloatAsState(
        targetValue = if (playerState.isPlaying) 1.0f else 0.94f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
        label = "mini_thumb_scale"
    )

    val containerBg = when {
        isGlass && isDark -> cs.surfaceVariant.copy(alpha = 0.95f)
        isGlass -> Color.White.copy(alpha = 0.96f)
        else -> cs.surfaceVariant
    }
    val miniCorner = when (surfaceStyle) {
        KorakaSurfaceStyle.LIQUID_GLASS -> 24.dp
        KorakaSurfaceStyle.NORMAL -> 12.dp
        KorakaSurfaceStyle.DEFAULT -> 18.dp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .offset { IntOffset(0, dragOffsetY.roundToInt()) }
            .graphicsLayer { alpha = dismissAlpha }
            .then(
                if (onDismiss != null) {
                    Modifier.pointerInput(track.id) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (rawDragY > dismissThresholdPx) {
                                    rawDragY = 0f
                                    onDismiss()
                                } else {
                                    rawDragY = 0f
                                }
                            },
                            onDragCancel = { rawDragY = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                val next = (rawDragY + dragAmount).coerceAtLeast(0f)
                                rawDragY = next
                            }
                        )
                    }
                } else Modifier
            )
            .korakaHoverScale(hoverScale = 1.012f, liftOffset = 2.dp)
            .clip(RoundedCornerShape(miniCorner))
            .background(containerBg)
            .border(
                width = 0.9.dp,
                color = if (isGlass) cs.onSurface.copy(alpha = if (isDark) 0.16f else 0.11f) else cs.outlineVariant,
                shape = RoundedCornerShape(miniCorner)
            )
            .clickable(onClick = onBarClick)
            .testTag("mini_player_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .scale(thumbScale)
                        .clip(RoundedCornerShape(10.dp))
                        .background(cs.surface)
                        .border(0.6.dp, cs.outlineVariant, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = track.artworkUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (playerState.isPlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            MiniEqualizerBars(barColor = Color.White, maxHeightDp = 12)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = playerState.errorMessage ?: track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (playerState.errorMessage != null) cs.error else cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onLyricsClick,
                    modifier = Modifier.testTag("mini_lyrics_button")
                ) {
                    KorakaLyricsIcon(
                        tint = cs.onSurfaceVariant,
                        size = 18.dp,
                        active = false
                    )
                }
                if (playerState.isBuffering) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = cs.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onPlayPauseClick,
                        modifier = Modifier.testTag("mini_play_pause")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(cs.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Putar atau jeda",
                                tint = cs.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier.testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Lagu berikutnya",
                        tint = cs.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            // Hairline precision progress rail
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = cs.outlineVariant.copy(alpha = 0.55f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height
                )
                val endX = size.width * progress
                if (endX > 1f) {
                    drawLine(
                        color = cs.primary,
                        start = Offset(0f, size.height / 2f),
                        end = Offset(endX, size.height / 2f),
                        strokeWidth = size.height,
                        cap = StrokeCap.Butt
                    )
                }
            }
        }
    }
}

@Composable
fun MiniEqualizerBars(
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    maxHeightDp: Int = 18
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(370), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        modifier = modifier.height(maxHeightDp.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((maxHeightDp.dp * fraction).coerceAtLeast(3.dp))
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun CompactMiniPlayerPill(
    playerState: PlayerState,
    onBarClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsKorakaDark.current
    val surfaceStyle = LocalKorakaSurfaceStyle.current
    val isGlass = surfaceStyle == KorakaSurfaceStyle.LIQUID_GLASS

    val totalDur = if (playerState.durationMs > 0L) playerState.durationMs else playerState.fullDurationMs
    val progress = if (totalDur > 0L) {
        (playerState.positionMs.toFloat() / totalDur.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(
                when {
                    isGlass && isDark -> cs.surfaceVariant.copy(alpha = 0.88f)
                    isGlass -> Color.White.copy(alpha = 0.92f)
                    else -> cs.surfaceVariant
                }
            )
            .border(
                0.9.dp,
                if (isGlass) cs.onSurface.copy(alpha = if (isDark) 0.18f else 0.12f) else cs.outlineVariant,
                RoundedCornerShape(29.dp)
            )
            .clickable(onClick = onBarClick)
            .testTag("compact_mini_player_pill")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 7.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(cs.surface)
                    .border(0.6.dp, cs.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = track.artworkUrl,
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (playerState.isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.38f)),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniEqualizerBars(barColor = Color.White, maxHeightDp = 12)
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                if (playerState.isBuffering) {
                    CircularProgressIndicator(
                        color = cs.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    CircularProgressIndicator(
                        progress = { progress },
                        color = cs.primary,
                        trackColor = cs.outlineVariant.copy(alpha = 0.5f),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    IconButton(onClick = onPlayPauseClick) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Putar atau jeda",
                            tint = cs.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
