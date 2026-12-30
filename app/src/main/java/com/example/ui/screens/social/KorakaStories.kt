package com.example.ui.screens.social

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.data.model.MusicTrack
import com.example.ui.theme.KorakaStrings
import com.example.ui.theme.LocalKorakaStrings

const val STORY_TTL_MS = 24L * 60L * 60L * 1000L // Auto-expire after 24 hours
private const val STORY_VIEW_DURATION_MS = 6_500L

@Immutable
data class KorakaStoryViewer(
    val uid: String,
    val name: String,
    val photoUrl: String = "",
    val viewedAtMs: Long = System.currentTimeMillis()
)

@Immutable
data class KorakaStoryItem(
    val id: String,
    val authorUid: String,
    val authorName: String,
    val authorPhotoUrl: String,
    val text: String,
    val bgHexStart: String,
    val bgHexEnd: String,
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val songTitle: String? = null,
    val songArtist: String? = null,
    val songArtworkUrl: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val expiresAtMs: Long = System.currentTimeMillis() + STORY_TTL_MS,
    val viewers: List<KorakaStoryViewer> = emptyList(),
    val likedByUids: Set<String> = emptySet(),
    val colorFilter: String = "Original",
    val privacy: String = "Semua Teman",
    val songId: String? = null,
    val songTrimStartMs: Long = 0L,
    val songTrimDurationMs: Long = 15_000L,
    val songVolume: Float = 1.0f,
    val stickers: List<String> = emptyList()
) {
    fun isActive(nowMs: Long = System.currentTimeMillis()): Boolean = expiresAtMs > nowMs
}

private val storyGradientPresets = listOf(
    "#0F2027" to "#2C5364",
    "#3B1D5A" to "#C94B4B",
    "#134E5E" to "#71B280",
    "#1A1A2E" to "#E94560",
    "#0C0C0C" to "#3A3A3A",
    "#B24592" to "#F15F79",
    "#0F4C75" to "#3282B8"
)

private fun formatRelativeStoryTime(timestampMs: Long, strings: KorakaStrings): String {
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    return when {
        diffMs < 60_000L -> strings.timeJustNow
        diffMs < 3_600_000L -> {
            val mins = (diffMs / 60_000L).coerceAtLeast(1L)
            String.format(strings.timeMinutesAgoFmt, mins)
        }
        else -> {
            val hrs = (diffMs / 3_600_000L).coerceAtLeast(1L)
            String.format(strings.timeHoursAgoFmt, hrs)
        }
    }
}

/**
 * Horizontal Instagram/WhatsApp-style 24h Stories strip placed under the Koraka ID card.
 */
@Composable
fun KorakaStoriesStrip(
    currentUid: String,
    ownPhotoUrl: String,
    ownName: String,
    stories: List<KorakaStoryItem>,
    onAddStory: () -> Unit,
    onOpenAuthorStories: (authorUid: String) -> Unit,
    pendingUploads: List<PendingStoryUpload> = emptyList(),
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val active = remember(stories) {
        val now = System.currentTimeMillis()
        stories.filter { it.isActive(now) }
    }
    // Strictly match current user against BOTH real UID and "local_user" so duplicate rings NEVER appear
    val selfIds = remember(currentUid) {
        setOf(currentUid.trim(), "local_user", "").filter { it.isNotBlank() }.toSet() + setOf("local_user")
    }
    val myStories = remember(active, selfIds, currentUid) {
        active.filter { it.authorUid in selfIds || (currentUid.isBlank() && it.authorName.equals("Kamu", ignoreCase = true)) }
            .sortedBy { it.createdAtMs }
    }
    val myStoryIds = remember(myStories) { myStories.map { it.id }.toSet() }
    val peerAuthors = remember(active, myStoryIds) {
        active
            .filterNot { it.id in myStoryIds }
            .groupBy { it.authorUid }
            .entries
            .sortedByDescending { entry -> entry.value.maxOfOrNull { it.createdAtMs } ?: 0L }
    }
    val activeUpload = pendingUploads.firstOrNull()
    val avgProgress = if (pendingUploads.isNotEmpty()) {
        (pendingUploads.sumOf { it.progressPercent } / pendingUploads.size).coerceIn(0, 100)
    } else 0
    val selfTargetUid = myStories.firstOrNull()?.authorUid ?: currentUid.ifBlank { "local_user" }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(76.dp)
                    .clickable {
                        if (myStories.isNotEmpty() || pendingUploads.isNotEmpty()) {
                            onOpenAuthorStories(selfTargetUid)
                        } else {
                            onAddStory()
                        }
                    }
                    .testTag("story_add_self_btn")
            ) {
                Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                    if (activeUpload != null) {
                        val sweep = (avgProgress / 100f).coerceIn(0.02f, 1f) * 360f
                        Canvas(modifier = Modifier.size(66.dp)) {
                            drawArc(
                                color = cs.outlineVariant.copy(alpha = 0.45f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = cs.primary,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .then(
                                when {
                                    activeUpload != null -> Modifier
                                    myStories.isNotEmpty() -> Modifier.border(
                                        2.5.dp,
                                        Brush.linearGradient(listOf(cs.primary, Color(0xFF38BDF8), Color(0xFF34D399))),
                                        CircleShape
                                    )
                                    else -> Modifier.border(1.2.dp, cs.outlineVariant, CircleShape)
                                }
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        val thumbModel: Any? = when {
                            !activeUpload?.previewUri.isNullOrBlank() -> activeUpload?.previewUri
                            ownPhotoUrl.isNotBlank() -> ownPhotoUrl
                            else -> null
                        }
                        if (thumbModel != null) {
                            AsyncImage(
                                model = thumbModel,
                                contentDescription = ownName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = ownName.take(1).uppercase().ifBlank { "K" },
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (activeUpload != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF4B5563).copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$avgProgress%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(cs.primary)
                            .border(2.dp, cs.background, CircleShape)
                            .clickable(onClick = onAddStory),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.storyTitleCreate,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                val labelText = when {
                    pendingUploads.isNotEmpty() && myStories.isNotEmpty() -> "${myStories.size} (+${pendingUploads.size})"
                    pendingUploads.isNotEmpty() -> "Posting $avgProgress%"
                    myStories.isNotEmpty() -> "${strings.storyYourStoryLabel} (${myStories.size})"
                    else -> strings.storyYourStoryLabel
                }
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        items(peerAuthors, key = { it.key }) { (authorUid, list) ->
            val latest = list.maxByOrNull { it.createdAtMs } ?: list.first()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onOpenAuthorStories(authorUid) }
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .border(
                            2.5.dp,
                            Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF8B5CF6))),
                            CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (latest.authorPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = latest.authorPhotoUrl,
                            contentDescription = latest.authorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = latest.authorName.take(1).uppercase().ifBlank { "F" },
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = latest.authorName.substringBefore(" "),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
internal fun KorakaStoryVideoPlayer(
    mediaUri: String,
    isPaused: Boolean,
    muted: Boolean = false,
    onDurationResolved: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val player = remember(mediaUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(mediaUri)))
            repeatMode = Player.REPEAT_MODE_ONE
            volume = if (muted) 0f else 1f
            prepare()
            playWhenReady = !isPaused
        }
    }

    LaunchedEffect(isPaused) {
        if (isPaused) player.pause() else player.play()
    }

    LaunchedEffect(muted) {
        player.volume = if (muted) 0f else 1f
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && player.duration > 1_000L) {
                    onDurationResolved(player.duration.coerceIn(4_000L, 30_000L))
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            runCatching { player.release() }
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                this.player = player
            }
        },
        update = { view ->
            if (view.player !== player) view.player = player
        },
        modifier = modifier
    )
}

/**
 * Full-screen WhatsApp-style 24h Story Viewer:
 * - Segmented progress bars synced cleanly (with real video playback for video stories)
 * - Relative timestamps ("Just now", "5m ago", "2h ago")
 * - Full-width translucent black WhatsApp caption bar
 * - Delete confirmation dialog for owner + viewers list sheet
 * - Quick reply box + Heart toggle for peers
 */
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KorakaStoryViewerOverlay(
    stories: List<KorakaStoryItem>,
    currentUid: String,
    onClose: () -> Unit,
    onDeleteStory: (String) -> Unit,
    onRecordStoryView: (String) -> Unit = {},
    onToggleStoryLike: (String) -> Unit = {},
    onReplyStory: (KorakaStoryItem, String) -> Unit = { _, _ -> },
    pendingUploads: List<PendingStoryUpload> = emptyList()
) {
    val totalSlides = stories.size + pendingUploads.size
    if (totalSlides == 0) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    val strings = LocalKorakaStrings.current
    val cs = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    val viewerKey = stories.firstOrNull()?.authorUid ?: pendingUploads.firstOrNull()?.authorUid ?: "self"
    var activeIndex by remember(viewerKey) { mutableIntStateOf(0) }
    val safeIndex = activeIndex.coerceIn(0, (totalSlides - 1).coerceAtLeast(0))
    val isPendingSlide = safeIndex >= stories.size
    val pendingSlide = if (isPendingSlide) pendingUploads.getOrNull(safeIndex - stories.size) else null
    val story = if (!isPendingSlide) stories[safeIndex] else (stories.lastOrNull() ?: KorakaStoryItem(
        id = pendingSlide?.id ?: "pending",
        authorUid = currentUid.ifBlank { "local_user" },
        authorName = "Kamu",
        authorPhotoUrl = "",
        text = pendingSlide?.caption.orEmpty(),
        bgHexStart = pendingSlide?.bgStart ?: "#0F2027",
        bgHexEnd = pendingSlide?.bgEnd ?: "#2C5364",
        mediaUri = pendingSlide?.previewUri,
        isVideo = pendingSlide?.isVideo == true
    ))

    var progress by remember(safeIndex, story.id, pendingSlide?.id) { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showViewersSheet by remember { mutableStateOf(false) }
    var isReplyFocused by remember { mutableStateOf(false) }
    var replyText by remember(story.id) { mutableStateOf("") }
    var durationMs by remember(story.id) { mutableIntStateOf(STORY_VIEW_DURATION_MS.toInt()) }

    val effectivePaused = isHolding || showDeleteDialog || showViewersSheet || isReplyFocused || replyText.isNotEmpty() || isPendingSlide
    val isOwner = isPendingSlide || story.authorUid == currentUid || story.authorUid == "local_user"
    val isLiked = currentUid in story.likedByUids

    LaunchedEffect(story.id, isPendingSlide) {
        if (!isPendingSlide) onRecordStoryView(story.id)
    }

    LaunchedEffect(safeIndex, story.id, effectivePaused, durationMs) {
        if (effectivePaused) return@LaunchedEffect
        val startNanos = withFrameNanos { it }
        val baseProgress = progress
        val targetDur = durationMs.coerceAtLeast(3_000).toFloat()
        while (progress < 1f) {
            val nowNanos = withFrameNanos { it }
            val elapsedMs = ((nowNanos - startNanos) / 1_000_000L).toFloat()
            val next = (baseProgress + elapsedMs / targetDur).coerceIn(0f, 1f)
            progress = next
            if (next >= 1f) {
                if (safeIndex < stories.lastIndex) {
                    activeIndex = safeIndex + 1
                    progress = 0f
                } else {
                    onClose()
                }
                break
            }
        }
    }

    val startCol = remember(story.bgHexStart) { safeHexColor(story.bgHexStart, Color(0xFF0F2027)) }
    val endCol = remember(story.bgHexEnd) { safeHexColor(story.bgHexEnd, Color(0xFF2C5364)) }
    val relativeTimeLabel = remember(story.createdAtMs, strings) {
        formatRelativeStoryTime(story.createdAtMs, strings)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(startCol, endCol)))
            .pointerInput(safeIndex, stories.size, effectivePaused) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        tryAwaitRelease()
                        isHolding = false
                    },
                    onTap = { offset ->
                        if (isReplyFocused) {
                            focusManager.clearFocus()
                            return@detectTapGestures
                        }
                        if (offset.x < size.width * 0.34f) {
                            if (safeIndex > 0) {
                                activeIndex = safeIndex - 1
                                progress = 0f
                            }
                        } else {
                            if (safeIndex < totalSlides - 1) {
                                activeIndex = safeIndex + 1
                                progress = 0f
                            } else {
                                onClose()
                            }
                        }
                    }
                )
            }
    ) {
        // Real Video or Photo background with optional Color Filter
        val storyMatrix = remember(story.colorFilter) {
            when (story.colorFilter) {
                "Mono" -> ColorMatrix().apply { setToSaturation(0f) }
                "Warm" -> ColorMatrix(
                    floatArrayOf(
                        1.10f, 0f, 0f, 0f, 10f,
                        0f, 1.02f, 0f, 0f, 4f,
                        0f, 0f, 0.88f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                "Cool" -> ColorMatrix(
                    floatArrayOf(
                        0.90f, 0f, 0f, 0f, 0f,
                        0f, 1.00f, 0f, 0f, 4f,
                        0f, 0f, 1.14f, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                "Vivid" -> ColorMatrix().apply { setToSaturation(1.38f) }
                "Night" -> ColorMatrix(
                    floatArrayOf(
                        0.82f, 0f, 0f, 0f, -8f,
                        0f, 0.86f, 0f, 0f, -4f,
                        0f, 0f, 1.04f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                else -> null
            }
        }
        if (!story.mediaUri.isNullOrBlank()) {
            if (story.isVideo) {
                KorakaStoryVideoPlayer(
                    mediaUri = story.mediaUri,
                    isPaused = effectivePaused,
                    muted = false,
                    onDurationResolved = { dur -> durationMs = dur.toInt() },
                    modifier = Modifier.fillMaxSize()
                )
                if (story.colorFilter != "Original") {
                    val tintOverlay = when (story.colorFilter) {
                        "Warm" -> Color(0x28FF9800)
                        "Cool" -> Color(0x282196F3)
                        "Mono" -> Color(0x38000000)
                        "Vivid" -> Color(0x18E91E63)
                        "Night" -> Color(0x420A192F)
                        else -> Color.Transparent
                    }
                    Box(modifier = Modifier.fillMaxSize().background(tintOverlay))
                }
            } else {
                AsyncImage(
                    model = Uri.parse(story.mediaUri),
                    contentDescription = story.text,
                    contentScale = ContentScale.Crop,
                    colorFilter = storyMatrix?.let { ColorFilter.colorMatrix(it) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
            )
        }

        if (isPendingSlide && pendingSlide != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF4B5563).copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${pendingSlide.progressPercent}%",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Mengunggah Story...",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Top Segmented Progress Bars + Author Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(totalSlides) { idx ->
                    val segProgress = when {
                        idx < safeIndex -> 1f
                        idx == safeIndex -> if (isPendingSlide && pendingSlide != null) (pendingSlide.progressPercent / 100f).coerceIn(0f, 1f) else progress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.30f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(segProgress)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (idx >= stories.size) cs.primary else Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (story.authorPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = story.authorPhotoUrl,
                            contentDescription = story.authorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = story.authorName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = story.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(relativeTimeLabel)
                            if (isOwner && story.privacy.isNotBlank()) {
                                append(" · ")
                                append(story.privacy)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                if (isOwner) {
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag("story_delete_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.storyDeleteBtn, tint = Color.White)
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("story_close_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.actionClose, tint = Color.White)
                }
            }
        }

        // Stickers rendered cleanly on canvas when added
        if (story.stickers.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 74.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                story.stickers.take(4).forEach { sticker ->
                    Text(text = sticker, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }

        // Pure text-only story renders bold centered typography
        if (story.text.isNotBlank() && story.mediaUri.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = story.text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom stack: Song Pill + WhatsApp Caption Strip + Owner Views / Peer Reply Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!story.songTitle.isNullOrBlank()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!story.songArtworkUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = story.songArtworkUrl,
                                    contentDescription = story.songTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                            }
                        }
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = story.songTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val trimSec = (story.songTrimDurationMs.coerceIn(1_000L, 15_000L) / 1000L)
                            Text(
                                text = buildString {
                                    append(story.songArtist.orEmpty())
                                    append(" · ")
                                    append("${trimSec}d")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
                    }
                }
            }

            // WhatsApp-style full-width translucent black caption bar when media is attached
            if (story.text.isNotBlank() && !story.mediaUri.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = story.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White,
                            lineHeight = 22.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Action Bar
            if (isOwner) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                        onClick = { showViewersSheet = true },
                        modifier = Modifier.testTag("story_viewers_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = strings.storyViewersTitle,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = String.format(strings.storyViewCountFmt, story.viewers.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { if (it.length <= 240) replyText = it },
                        placeholder = {
                            Text(
                                text = strings.storyReplyPlaceholder,
                                color = Color.White.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White.copy(alpha = 0.6f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                            focusedContainerColor = Color.White.copy(alpha = 0.12f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.10f),
                            cursorColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isReplyFocused = it.isFocused }
                            .testTag("story_reply_input")
                    )

                    if (replyText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                onReplyStory(story, replyText)
                                replyText = ""
                                focusManager.clearFocus()
                            },
                            modifier = Modifier.testTag("story_reply_send_btn")
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = strings.actionShare, tint = cs.primary)
                        }
                    }

                    IconButton(
                        onClick = { onToggleStoryLike(story.id) },
                        modifier = Modifier.testTag("story_like_btn")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like Story",
                            tint = if (isLiked) Color(0xFFFB7185) else Color.White
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = cs.surface,
            title = { Text(strings.storyDeleteTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.storyDeleteConfirm) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteStory(story.id)
                    }
                ) {
                    Text(strings.storyDeleteBtn, color = cs.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(strings.actionCancel)
                }
            }
        )
    }

    if (showViewersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showViewersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = cs.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = cs.primary)
                    Text(
                        text = "${strings.storyViewersTitle} (${story.viewers.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (story.viewers.isEmpty()) {
                    Text(
                        text = strings.storyNoViewersYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(story.viewers.sortedByDescending { it.viewedAtMs }, key = { it.uid }) { viewer ->
                            val isViewerLiked = viewer.uid in story.likedByUids
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(cs.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (viewer.photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = viewer.photoUrl,
                                            contentDescription = viewer.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = viewer.name.take(1).uppercase().ifBlank { "K" },
                                            color = cs.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(viewer.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = formatRelativeStoryTime(viewer.viewedAtMs, strings),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                                if (isViewerLiked) {
                                    Icon(
                                        Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = Color(0xFFFB7185),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen WhatsApp-style Story Composer supporting text, background gradient color,
 * attached Koraka song, and real Photo + Video playback preview.
 */
@Composable
fun KorakaStoryComposerSheet(
    currentTrack: MusicTrack?,
    onPublish: (text: String, bgStart: String, bgEnd: String, mediaUri: String?, isVideo: Boolean, attachTrack: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current

    var text by remember { mutableStateOf("") }
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var pickedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isVideo by remember { mutableStateOf(false) }
    var attachSong by remember { mutableStateOf(currentTrack != null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
            isVideo = mime.startsWith("video/", ignoreCase = true) ||
                uri.toString().contains("video", ignoreCase = true)
        }
    }

    val (bgStart, bgEnd) = storyGradientPresets[selectedPresetIdx]
    val canPublish = text.isNotBlank() || pickedMediaUri != null || (attachSong && currentTrack != null)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            safeHexColor(bgStart, Color(0xFF0F2027)),
                            safeHexColor(bgEnd, Color(0xFF2C5364))
                        )
                    )
                )
        ) {
            // Fullscreen Media Layer
            if (pickedMediaUri != null) {
                if (isVideo) {
                    KorakaStoryVideoPlayer(
                        mediaUri = pickedMediaUri.toString(),
                        isPaused = false,
                        muted = false,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = pickedMediaUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f))
                )
            } else {
                // Live centered text preview when no photo/video selected
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = text.ifBlank { strings.storyTextPlaceholder },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (text.isBlank()) Color.White.copy(alpha = 0.50f) else Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Top Fullscreen Toolbar (Close, Media Pickers, Song Toggle, Gradient Strip)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = CircleShape,
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.actionClose, tint = Color.White)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(50),
                            onClick = {
                                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(strings.storyPickPhoto, style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(50),
                            onClick = {
                                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(strings.storyPickVideo, style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }

                        if (pickedMediaUri != null) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.56f),
                                shape = CircleShape,
                                onClick = {
                                    pickedMediaUri = null
                                    isVideo = false
                                },
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.storyRemoveMedia, tint = Color(0xFFFB7185), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                if (pickedMediaUri == null) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(storyGradientPresets.size) { idx ->
                            val (s, e) = storyGradientPresets[idx]
                            val selected = idx == selectedPresetIdx
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(safeHexColor(s, Color.Black), safeHexColor(e, Color.Gray))))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedPresetIdx = idx }
                            )
                        }
                    }
                }
            }

            // Bottom WhatsApp-style translucent caption bar + attached song pill + post button
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (currentTrack != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.9.dp, if (attachSong) cs.primary else Color.White.copy(alpha = 0.25f)),
                        onClick = { attachSong = !attachSong },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = if (attachSong) cs.primary else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (attachSong) "${currentTrack.title} · ${currentTrack.artist}" else strings.storyAttachTrack,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Full-width translucent black WhatsApp-style caption bar + Publish button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= 220) text = it },
                        placeholder = {
                            Text(
                                text = strings.storyTextPlaceholder,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White.copy(alpha = 0.55f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
                            focusedContainerColor = Color.White.copy(alpha = 0.10f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                            cursorColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("story_composer_caption_input")
                    )

                    Button(
                        onClick = {
                            if (canPublish) {
                                onPublish(
                                    text.trim(),
                                    bgStart,
                                    bgEnd,
                                    pickedMediaUri?.toString(),
                                    isVideo,
                                    attachSong && currentTrack != null
                                )
                                onDismiss()
                            }
                        },
                        enabled = canPublish,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cs.primary,
                            contentColor = cs.onPrimary,
                            disabledContainerColor = Color.White.copy(alpha = 0.18f),
                            disabledContentColor = Color.White.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("story_publish_btn")
                    ) {
                        Icon(
                            Icons.Rounded.Send,
                            contentDescription = strings.storyPublish,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun safeHexColor(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)

