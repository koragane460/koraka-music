package com.example.ui.screens.music

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AudioProviderOption
import com.example.data.model.KorakaAudioProviders
import com.example.data.model.LyricSyncMode
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.data.model.RepeatMode
import com.example.data.model.TrackLyrics
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.components.KorakaLyricsIcon
import com.example.ui.components.KorakaWebViewHealth
import com.example.ui.components.KorakaYouTubeBridge
import com.example.ui.components.QualityBadge
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.theme.KorakaCardSurface
import com.example.ui.theme.KorakaCoral
import com.example.ui.theme.KorakaCyan
import com.example.ui.theme.KorakaElevatedSurface
import com.example.ui.theme.KorakaGold
import com.example.ui.theme.KorakaObsidian
import com.example.ui.theme.KorakaOutline
import com.example.ui.theme.KorakaTextMuted
import com.example.ui.theme.KorakaTextPrimary
import com.example.ui.theme.KorakaTextSecondary
import kotlinx.coroutines.delay

internal object KorakaLyricSweepMath {
    fun findActiveLyricIndex(positionMs: Long, timestamps: List<Long>): Int {
        if (positionMs <= 0L || timestamps.isEmpty()) return -1
        return timestamps.indexOfLast { it <= positionMs }
    }

    fun computeVocalDurationMs(
        lineText: String,
        lineStartMs: Long,
        nextLineStartMs: Long
    ): Long {
        val gapMs = (nextLineStartMs - lineStartMs).coerceAtLeast(650L)
        val clean = lineText.trim()
        if (clean.isEmpty()) return gapMs.coerceAtMost(2_800L)
        val nonSpaceChars = clean.count { !it.isWhitespace() }
        val wordCount = clean.split(Regex("\\s+")).count { it.isNotBlank() }
        val estimatedPhraseMs = (nonSpaceChars * 64L + wordCount * 95L + 300L).coerceIn(1_050L, 4_500L)
        return minOf(gapMs, estimatedPhraseMs).coerceAtLeast(650L)
    }

    fun computeLineSweepProgress(
        positionMs: Long,
        lineStartMs: Long,
        nextLineStartMs: Long,
        lineText: String
    ): Float {
        if (positionMs <= lineStartMs) return 0f
        val vocalDur = computeVocalDurationMs(lineText, lineStartMs, nextLineStartMs)
        return ((positionMs - lineStartMs).toFloat() / vocalDur.toFloat()).coerceIn(0f, 1f)
    }
}

@Composable
fun NowPlayingScreen(
    playerState: PlayerState,
    lyrics: TrackLyrics?,
    isLyricsLoading: Boolean,
    isTranslatingLyrics: Boolean = false,
    isLiked: Boolean,
    startOnLyrics: Boolean = false,
    lyricsFontScale: String = "Normal",
    autoScrollLyrics: Boolean = true,
    showLyricTimestamps: Boolean = false,
    showLyricTranslation: Boolean = false,
    lyricTranslationLang: String = "Indonesia",
    lyricSweepEffect: Boolean = true,
    lyricAlignment: String = "Kiri",
    posterGlassEffect: Boolean = true,
    inAppYoutubePlayer: Boolean = true,
    activeAudioProvider: String = "direct",
    preferredAudioProvider: String = KorakaAudioProviders.AUTO,
    onSelectPreferredProvider: (String) -> Unit = {},
    onYouTubePlaybackActive: (Boolean) -> Unit = {},
    onYouTubeProgress: (Long, Long, Boolean) -> Unit = { _, _, _ -> },
    onYouTubeEnded: () -> Unit = {},
    onFallbackToAudio: () -> Unit = {},
    onToggleTranslation: (Boolean) -> Unit = {},
    onClose: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (MusicTrack) -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onPlayQueueItem: (MusicTrack) -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onSetLyricSyncMode: (LyricSyncMode) -> Unit,
    onToggleLyricClock: () -> Unit,
    onSeekLyricTo: (Long) -> Unit,
    onAdjustLyricOffset: (Long) -> Unit,
    onJumpLyricToChorus: () -> Unit,
    onResetLyricTiming: () -> Unit,
    onOpenStudio: (MusicTrack, String?) -> Unit = { _, _ -> },
    onRetryPlayback: () -> Unit = onPlayPause,
    onRemoveFromQueue: (Int) -> Unit = {},
    onSwitchProvider: (String) -> Unit = {},
    onTryNextYtCandidate: () -> Unit = {},
    focusMinutesRemaining: Int? = null,
    onArtistClick: (MusicTrack) -> Unit = {},
    onQueueSimilarTracks: (MusicTrack) -> Unit = {},
    onSetFocusTimer: (Int?) -> Unit = {}
) {
    BackHandler(onBack = onClose)
    val track = playerState.currentTrack ?: return
    val context = LocalContext.current
    val strings = LocalKorakaStrings.current
    val ytState by KorakaYouTubeBridge.state.collectAsState()

    val trackYtIds = remember(track.youtubeVideoId, track.youtubeFallbackIds) {
        (listOfNotNull(track.youtubeVideoId) + track.youtubeFallbackIds).filter { it.isNotBlank() }
    }
    val isCurrentYtActive = ytState.activeVideoId.isNotBlank() &&
        ytState.activeVideoId in trackYtIds &&
        !ytState.hasFailedAll

    var showLyrics by remember(startOnLyrics) { mutableStateOf(startOnLyrics) }
    val canShowYtVideo = inAppYoutubePlayer && !track.youtubeVideoId.isNullOrBlank() && !KorakaWebViewHealth.rendererCrashed
    // Always open fullscreen NowPlaying on the official Poster first; user can switch to Video YT anytime.
    var showVideoPlayer by remember(track.id) { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showTimerSheet by remember { mutableStateOf(false) }
    var showVideoUnavailableSheet by remember { mutableStateOf(false) }
    var showProviderSheet by remember { mutableStateOf(false) }

    val isFullYtPlaying = isCurrentYtActive && (ytState.isPlaying || ytState.positionMs > 0L)
    val showYtStage = showVideoPlayer && !showLyrics && canShowYtVideo && !ytState.hasFailedAll

    // Only manage the visual cutout slot — NEVER pause or stop the persistent YouTube stream!
    DisposableEffect(showYtStage, track.id) {
        if (!showYtStage) {
            KorakaYouTubeBridge.updateSlot(null, false)
        }
        onDispose {
            KorakaYouTubeBridge.updateSlot(null, false)
        }
    }

    val audioProgress = if (playerState.durationMs > 0L) {
        (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KorakaObsidian)
    ) {
        // Crisp Ambient Backdrop (subtle blur — retains vivid album colors without muddy fog!)
        if (track.artworkUrl.isNotBlank()) {
            AsyncImage(
                model = track.artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (posterGlassEffect) 0.5f else 0.28f,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.08f)
                    .blur(if (posterGlassEffect) 18.dp else 12.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to KorakaObsidian.copy(alpha = 0.54f),
                        0.38f to KorakaObsidian.copy(alpha = 0.68f),
                        0.72f to KorakaObsidian.copy(alpha = 0.9f),
                        1f to KorakaObsidian
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal Koraka Top Bar with crisp rounded icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(KorakaObsidian.copy(alpha = 0.5f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .testTag("close_now_playing")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Tutup pemutar",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showProviderSheet = true }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("player_provider_switcher")
                ) {
                    val ytActuallyPlaying = isFullYtPlaying || (activeAudioProvider == "youtube" && isCurrentYtActive && ytState.positionMs > 0L)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = when {
                                showLyrics -> strings.playerLyrics.uppercase()
                                ytActuallyPlaying -> "FULL • YOUTUBE"
                                activeAudioProvider == "mirror" -> "FULL • MIRROR"
                                track.isFullTrack && playerState.durationMs > 35_000L -> "FULL • ${track.sourceLabel.uppercase()}"
                                !track.isFullTrack && playerState.durationMs in 1..35_000L -> "PREVIEW 30D"
                                else -> strings.playerNowPlaying.uppercase()
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ytActuallyPlaying || activeAudioProvider == "mirror") Color(0xFF34D399) else if (showLyrics) KorakaGold else KorakaCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = strings.providerSheetTitle,
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = when {
                            isCurrentYtActive && !ytActuallyPlaying && playerState.isBuffering -> "Memuat YouTube…"
                            ytActuallyPlaying -> strings.providerYtFullSub
                            activeAudioProvider == "mirror" -> strings.providerMirrorSub
                            track.isFullTrack && playerState.durationMs > 35_000L -> "${track.sourceLabel} · Full"
                            else -> strings.providerSheetSub
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ytActuallyPlaying || activeAudioProvider == "mirror" || (track.isFullTrack && playerState.durationMs > 35_000L)) Color(0xFF34D399) else KorakaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { showInfoSheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Info lagu",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            if (canShowYtVideo && !showLyrics) {
                Row(
                    modifier = Modifier
                        .padding(top = 4.dp, bottom = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModePill("Poster", !showVideoPlayer) {
                        // Hide visual cutout ONLY — YouTube audio keeps playing uninterrupted!
                        showVideoPlayer = false
                        KorakaYouTubeBridge.updateSlot(null, false)
                    }
                    ModePill("Video YT", showVideoPlayer) {
                        showVideoPlayer = true
                        if (!isCurrentYtActive) {
                            onSwitchProvider("youtube")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Stage: Keep official YouTube player VISIBLE when active (even alongside synced lyrics!)
            val openExternalYt: () -> Unit = {
                val targetUrl = if (!track.youtubeVideoId.isNullOrBlank()) {
                    "https://music.youtube.com/watch?v=${track.youtubeVideoId}"
                } else track.ytMusicSearchUrl
                if (targetUrl.isNotBlank()) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                    }
                }
            }

            if (!isFullYtPlaying && !track.isFullTrack && track.sourceLabel != "File HP") {
                Surface(
                    color = KorakaCoral.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(0.75.dp, KorakaCoral.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .padding(bottom = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            if (canShowYtVideo) {
                                showLyrics = false
                                showVideoPlayer = true
                            } else {
                                showVideoUnavailableSheet = true
                            }
                        }
                        .testTag("player_full_version_chip")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SmartDisplay,
                            contentDescription = null,
                            tint = KorakaCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (canShowYtVideo) "Putar Video Full" else "Preview 30d • Buka Versi Full",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val stageKey = when {
                    showLyrics -> "lyrics"
                    showYtStage -> "video"
                    else -> "poster"
                }
                AnimatedContent(
                    targetState = stageKey,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "stage_crossfade"
                ) { stage ->
                    when (stage) {
                        "video" -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                // 16:9 transparent cutout — KorakaPersistentYouTubeHost glides live WebView into these exact coordinates!
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                                        .onGloballyPositioned { coords ->
                                            if (showYtStage) {
                                                KorakaYouTubeBridge.updateSlot(coords.boundsInRoot(), true)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (track.artworkUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = track.artworkUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            alpha = 0.25f,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    if (!isCurrentYtActive || (!ytState.isPlaying && ytState.positionMs == 0L)) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = KorakaCoral,
                                                strokeWidth = 2.6.dp,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Text(
                                                text = "Memuat YouTube Full…",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.14f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { showProviderSheet = true }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SwapHoriz,
                                                contentDescription = null,
                                                tint = KorakaCyan,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Ganti Sumber / Kandidat",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "lyrics" -> {
                            AutoFollowLyricsPanel(
                                track = track,
                                lyrics = lyrics,
                                isLoading = isLyricsLoading,
                                isTranslating = isTranslatingLyrics,
                                playerState = playerState,
                                lyricsFontScale = lyricsFontScale,
                                autoScrollLyrics = autoScrollLyrics,
                                showTranslation = showLyricTranslation,
                                translationLang = lyricTranslationLang,
                                sweepEffect = lyricSweepEffect,
                                alignmentMode = lyricAlignment,
                                onToggleTranslation = onToggleTranslation,
                                onSeekLyric = onSeekLyricTo,
                                onSendLineToStudio = { lineText -> onOpenStudio(track, lineText) },
                                onShareLine = { lineText ->
                                    val shareText = "\"$lineText\"\n— ${track.title} (${track.artist})\n${track.ytMusicSearchUrl}"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(intent, "Bagikan Lirik"))
                                    }
                                },
                                onOpenYtMusic = openExternalYt
                            )
                        }
                        else -> {
                            GlassArtworkShowcase(
                                trackId = track.id,
                                artworkUrl = track.artworkUrl,
                                title = track.title,
                                isPlaying = playerState.isPlaying,
                                glassEnabled = posterGlassEffect,
                                onSwipeNext = onNext,
                                onSwipePrevious = onPrevious,
                                swipeHint = strings.playerSwipeHint,
                                onTapForLyrics = { showLyrics = true }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = KorakaTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = track.sourceLabel != "File HP") {
                                onArtistClick(track)
                            }
                            .padding(vertical = 2.dp)
                            .testTag("player_artist_btn")
                    ) {
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KorakaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (track.sourceLabel != "File HP") {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Artis Terverifikasi",
                                tint = Color(0xFF3897F0),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = { onToggleLike(track) }, modifier = Modifier.testTag("player_like_btn")) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Sukai lagu",
                        tint = if (isLiked) KorakaCoral else KorakaTextPrimary
                    )
                }
                IconButton(onClick = { onAddToPlaylist(track) }, modifier = Modifier.testTag("player_add_playlist_btn")) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah ke playlist",
                        tint = KorakaTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Audio Progress Slider
            Slider(
                value = audioProgress,
                onValueChange = { fraction ->
                    if (playerState.durationMs > 0L) {
                        onSeek((fraction * playerState.durationMs).toLong())
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = KorakaCoral,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDurationMs(playerState.positionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = KorakaTextSecondary
                )
                val honestDurationText = when {
                    !isFullYtPlaying && !track.isFullTrack && playerState.durationMs in 1..35_000L ->
                        "${formatDurationMs(playerState.durationMs)} • Preview"
                    playerState.durationMs > 0L -> formatDurationMs(playerState.durationMs)
                    else -> "--:--"
                }
                Text(
                    text = honestDurationText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!isFullYtPlaying && !track.isFullTrack && playerState.durationMs in 1..35_000L) KorakaCoral else KorakaTextSecondary
                )
            }

            if (playerState.errorMessage != null) {
                Text(
                    text = playerState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = KorakaCoral,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Playback Transport Controls with luminous Play/Pause halo & active indicator dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Acak",
                            tint = if (playerState.isShuffle) KorakaCoral else KorakaTextMuted,
                            modifier = Modifier.size(23.dp)
                        )
                        if (playerState.isShuffle) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(KorakaCoral)
                            )
                        }
                    }
                }
                IconButton(onClick = onPrevious) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Sebelumnya",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
                val playHaloScale by animateFloatAsState(
                    targetValue = if (playerState.isPlaying) 1.06f else 0.96f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 280f),
                    label = "play_halo_scale"
                )
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .scale(playHaloScale)
                            .clip(CircleShape)
                            .border(
                                0.85.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = if (playerState.isPlaying) 0.4f else 0.14f),
                                CircleShape
                            )
                    )
                    val showRetry = (playerState.hasPlaybackError || playerState.errorMessage != null) && !playerState.isBuffering
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(if (showRetry) KorakaCoral else MaterialTheme.colorScheme.primary)
                            .border(0.9.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = if (showRetry) onRetryPlayback else onPlayPause)
                            .testTag(if (showRetry) "full_retry_btn" else "full_play_pause_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            playerState.isBuffering -> CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(26.dp)
                            )
                            showRetry -> Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Coba putar ulang",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            else -> Icon(
                                imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Putar atau jeda",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Berikutnya",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = onCycleRepeat) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (playerState.repeatMode == RepeatMode.ONE) {
                                Icons.Rounded.RepeatOne
                            } else Icons.Rounded.Repeat,
                            contentDescription = "Ulangi",
                            tint = if (playerState.repeatMode != RepeatMode.OFF) KorakaCyan else KorakaTextMuted,
                            modifier = Modifier.size(23.dp)
                        )
                        if (playerState.repeatMode != RepeatMode.OFF) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(KorakaCyan)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Balanced 2-Row Centered Bottom Actions:
            // Row 1: Lirik • Studio • Video
            // Row 2: Antrean (N) • Timer (centered neatly underneath — no tall narrow box!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (showLyrics) KorakaCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.09f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(46.dp)
                            .border(
                                0.8.dp,
                                if (showLyrics) KorakaCyan.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                                RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showLyrics = !showLyrics }
                            .testTag("player_lyrics_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            KorakaLyricsIcon(
                                tint = if (showLyrics) KorakaCyan else Color.White,
                                size = 18.dp,
                                active = showLyrics
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = strings.actionLyrics,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (showLyrics) KorakaCyan else KorakaTextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                    ActionPill(
                        icon = Icons.Rounded.AutoAwesome,
                        label = strings.actionStudio,
                        active = false,
                        onClick = { onOpenStudio(track, lyrics?.syncedLines?.firstOrNull()?.text) }
                    )
                    if (track.sourceLabel != "File HP") {
                        ActionPill(
                            icon = Icons.Rounded.SmartDisplay,
                            label = strings.actionVideo,
                            active = showYtStage,
                            onClick = {
                                if (canShowYtVideo) {
                                    showLyrics = false
                                    val nextShow = !showVideoPlayer
                                    showVideoPlayer = nextShow
                                    if (!nextShow) {
                                        KorakaYouTubeBridge.updateSlot(null, false)
                                    } else if (!isCurrentYtActive) {
                                        onSwitchProvider("youtube")
                                    }
                                } else {
                                    showProviderSheet = true
                                }
                            }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ActionPill(
                        icon = Icons.Rounded.QueueMusic,
                        label = "${strings.actionQueue} (${playerState.queue.size})",
                        active = showQueueSheet,
                        onClick = { showQueueSheet = true }
                    )
                    if (track.sourceLabel != "File HP") {
                        ActionPill(
                            icon = Icons.Rounded.Radio,
                            label = "Serupa",
                            active = false,
                            onClick = { onQueueSimilarTracks(track) }
                        )
                    }
                    ActionPill(
                        icon = if (focusMinutesRemaining != null) Icons.Rounded.Timer else Icons.Rounded.Bedtime,
                        label = playerState.sleepTimerMinutes?.let { "${it}m" }
                            ?: focusMinutesRemaining?.let { "Fokus ${it}m" }
                            ?: strings.actionTimer,
                        active = playerState.sleepTimerMinutes != null || focusMinutesRemaining != null,
                        onClick = { showTimerSheet = true }
                    )
                }
            }
        }
    }

    if (showInfoSheet) {
        TrackInfoBottomSheet(
            track = track,
            onOpenYtMusic = {
                val url = if (!track.youtubeVideoId.isNullOrBlank()) {
                    "https://music.youtube.com/watch?v=${track.youtubeVideoId}"
                } else track.ytMusicSearchUrl
                if (url.isNotBlank()) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
            },
            onDismiss = { showInfoSheet = false }
        )
    }

    if (showQueueSheet) {
        QueueBottomSheet(
            queue = playerState.queue,
            currentId = track.id,
            isPlaying = playerState.isPlaying,
            isShuffle = playerState.isShuffle,
            repeatMode = playerState.repeatMode,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onRemoveIndex = onRemoveFromQueue,
            onSelect = {
                onPlayQueueItem(it)
                showQueueSheet = false
            },
            onDismiss = { showQueueSheet = false }
        )
    }

    if (showTimerSheet) {
        SleepTimerSheet(
            selectedMinutes = playerState.sleepTimerMinutes,
            focusMinutes = focusMinutesRemaining,
            onSelect = {
                onSetSleepTimer(it)
                showTimerSheet = false
            },
            onSelectFocus = {
                onSetFocusTimer(it)
                showTimerSheet = false
            },
            onDismiss = { showTimerSheet = false }
        )
    }

    if (showVideoUnavailableSheet) {
        VideoUnavailableSheet(
            track = track,
            onTryMirror = {
                showVideoUnavailableSheet = false
                showVideoPlayer = false
                KorakaYouTubeBridge.updateSlot(null, false)
                onSwitchProvider("mirror")
            },
            onOpenYtMusic = {
                showVideoUnavailableSheet = false
                val url = if (!track.youtubeVideoId.isNullOrBlank()) {
                    "https://music.youtube.com/watch?v=${track.youtubeVideoId}"
                } else track.ytMusicSearchUrl
                if (url.isNotBlank()) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
            },
            onDismiss = { showVideoUnavailableSheet = false }
        )
    }

    if (showProviderSheet) {
        ProviderSwitcherSheet(
            track = track,
            activeProvider = if (isFullYtPlaying) "youtube" else activeAudioProvider,
            preferredProvider = preferredAudioProvider,
            candidateCount = ytState.candidates.size,
            onSelectProvider = { providerId ->
                showProviderSheet = false
                onSelectPreferredProvider(providerId)
                when (providerId) {
                    KorakaAudioProviders.YOUTUBE_OFFICIAL -> {
                        showLyrics = false
                        showVideoPlayer = true
                        onSwitchProvider("youtube")
                    }
                    KorakaAudioProviders.PIPED_AUDIO -> {
                        showVideoPlayer = false
                        KorakaYouTubeBridge.updateSlot(null, false)
                        onSwitchProvider("piped")
                    }
                    KorakaAudioProviders.INVIDIOUS_AUDIO -> {
                        showVideoPlayer = false
                        KorakaYouTubeBridge.updateSlot(null, false)
                        onSwitchProvider("invidious")
                    }
                    KorakaAudioProviders.DEEZER_CATALOG -> {
                        showVideoPlayer = false
                        KorakaYouTubeBridge.updateSlot(null, false)
                        onSwitchProvider("deezer")
                    }
                    KorakaAudioProviders.LOCAL_FILE -> {
                        showVideoPlayer = false
                        KorakaYouTubeBridge.updateSlot(null, false)
                        onSwitchProvider("local")
                    }
                    else -> {
                        showVideoPlayer = canShowYtVideo
                        onSwitchProvider("auto")
                    }
                }
            },
            onTryNextCandidate = {
                showProviderSheet = false
                onTryNextYtCandidate()
            },
            onOpenYtMusic = {
                showProviderSheet = false
                val url = if (!track.youtubeVideoId.isNullOrBlank()) {
                    "https://music.youtube.com/watch?v=${track.youtubeVideoId}"
                } else track.ytMusicSearchUrl
                if (url.isNotBlank()) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
            },
            onDismiss = { showProviderSheet = false }
        )
    }
}

@Composable
private fun GlassArtworkShowcase(
    trackId: String,
    artworkUrl: String,
    title: String,
    isPlaying: Boolean,
    glassEnabled: Boolean,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit,
    swipeHint: String,
    onTapForLyrics: () -> Unit
) {
    val posterScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.94f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 260f),
        label = "poster_breathe"
    )
    var rawDragX by remember(trackId) { mutableStateOf(0f) }
    val animatedDragX by animateFloatAsState(
        targetValue = rawDragX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
        label = "swipe_drag_x"
    )
    val swipeAlpha = (1f - (kotlin.math.abs(animatedDragX) / 520f)).coerceIn(0.45f, 1f)
    val showNextHint = animatedDragX < -55f
    val showPrevHint = animatedDragX > 55f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp)
            .pointerInput(trackId) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            rawDragX < -130f -> onSwipeNext()
                            rawDragX > 130f -> onSwipePrevious()
                        }
                        rawDragX = 0f
                    },
                    onDragCancel = { rawDragX = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        rawDragX = (rawDragX + dragAmount).coerceIn(-320f, 320f)
                    }
                )
            }
            .clickable(onClick = onTapForLyrics),
        contentAlignment = Alignment.Center
    ) {
        val idealSize = minOf(maxWidth * 0.94f, maxHeight * 0.92f)

        // Edge skip visual hints when swiping
        if (showPrevHint) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(KorakaCyan.copy(alpha = 0.25f))
                    .border(1.dp, KorakaCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = Color.White)
            }
        }
        if (showNextHint) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(KorakaCoral.copy(alpha = 0.25f))
                    .border(1.dp, KorakaCoral, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color.White)
            }
        }

        if (glassEnabled && artworkUrl.isNotBlank()) {
            // Subtle architectural backing plate angled behind for physical stacked depth
            Box(
                modifier = Modifier
                    .size(idealSize * 0.96f)
                    .graphicsLayer {
                        rotationZ = -4.2f + (animatedDragX * 0.015f)
                        translationX = -10f + (animatedDragX * 0.4f)
                        translationY = 12f
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(KorakaCardSurface.copy(alpha = 0.85f))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(KorakaCoral.copy(alpha = 0.55f), KorakaCyan.copy(alpha = 0.45f))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            )
            // Soft ambient tinted glow under poster
            Box(
                modifier = Modifier
                    .size(idealSize * 1.04f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                KorakaCoral.copy(alpha = if (isPlaying) 0.24f else 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Main ultra-sharp full-resolution album poster with smooth swipe glide
        Box(
            modifier = Modifier
                .size(idealSize)
                .graphicsLayer {
                    translationX = animatedDragX
                    rotationZ = (animatedDragX / 36f).coerceIn(-9f, 9f)
                    alpha = swipeAlpha
                    scaleX = posterScale
                    scaleY = posterScale
                }
                .clip(RoundedCornerShape(24.dp))
                .background(KorakaCardSurface)
                .border(
                    width = 1.1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.58f),
                            Color.White.copy(alpha = 0.14f),
                            KorakaCyan.copy(alpha = 0.48f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (glassEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                0f to Color.White.copy(alpha = 0.14f),
                                0.18f to Color.Transparent,
                                1f to Color.Transparent
                            )
                        )
                )
            }
        }

        Text(
            text = swipeHint,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.42f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)
        )
    }
}

@Composable
private fun ModePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) KorakaCoral else Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else KorakaTextSecondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AutoFollowLyricsPanel(
    track: MusicTrack,
    lyrics: TrackLyrics?,
    isLoading: Boolean,
    isTranslating: Boolean,
    playerState: PlayerState,
    lyricsFontScale: String,
    autoScrollLyrics: Boolean,
    showTranslation: Boolean,
    translationLang: String,
    sweepEffect: Boolean,
    alignmentMode: String,
    onToggleTranslation: (Boolean) -> Unit,
    onSeekLyric: (Long) -> Unit,
    onSendLineToStudio: (String) -> Unit = {},
    onShareLine: (String) -> Unit,
    onOpenYtMusic: () -> Unit
) {
    val textAlign = if (alignmentMode == "Tengah") TextAlign.Center else TextAlign.Start
    val colAlign = if (alignmentMode == "Tengah") Alignment.CenterHorizontally else Alignment.Start

    // Spotify-style borderless lyrics floating directly on the ambient album backdrop (NO card/box/border!)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        // Minimal floating Translate toggle only (no boxed duration/offset header clutter)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                color = if (showTranslation) KorakaCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    0.8.dp,
                    if (showTranslation) KorakaCyan.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.22f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleTranslation(!showTranslation) }
                    .testTag("lyrics_translate_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(
                            color = KorakaCyan,
                            strokeWidth = 1.8.dp,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Terjemahkan lirik",
                            tint = if (showTranslation) KorakaCyan else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showTranslation) translationLang else "Terjemah",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showTranslation) KorakaCyan else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Full-bleed Spotify-style lyrics body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = KorakaCyan)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Mencari lirik lengkap…", style = MaterialTheme.typography.bodySmall, color = KorakaTextSecondary)
                    }
                }
                lyrics == null || (lyrics.syncedLines.isEmpty() && lyrics.plainLyrics.isBlank() && !lyrics.instrumental) -> {
                    Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Lirik belum ditemukan untuk lagu ini.",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(onClick = onOpenYtMusic, border = BorderStroke(1.dp, KorakaCyan)) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = KorakaCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buka di YouTube Music", color = KorakaCyan)
                            }
                        }
                    }
                }
                lyrics.instrumental -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Instrumental",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Instrumental",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
                else -> {
                    // 60fps smooth clock interpolator between player ticks — pauses cleanly during buffering/pause
                    var smoothLyricPosMs by remember(track.id) { mutableLongStateOf(playerState.lyricPositionMs) }
                    LaunchedEffect(track.id, playerState.lyricPositionMs, playerState.isPlaying, playerState.isBuffering) {
                        val anchorPos = playerState.lyricPositionMs
                        smoothLyricPosMs = anchorPos
                        if (playerState.isPlaying && !playerState.isBuffering && anchorPos > 0L) {
                            val startNanos = withFrameNanos { it }
                            while (true) {
                                val nowNanos = withFrameNanos { it }
                                val deltaMs = ((nowNanos - startNanos) / 1_000_000L).coerceIn(0L, 420L)
                                smoothLyricPosMs = anchorPos + deltaMs
                            }
                        }
                    }

                    val lineTimestamps = remember(lyrics.syncedLines) { lyrics.syncedLines.map { it.timestampMs } }
                    val activeIdx = KorakaLyricSweepMath.findActiveLyricIndex(smoothLyricPosMs, lineTimestamps)
                    val listState = rememberLazyListState()

                    LaunchedEffect(activeIdx, lyrics.syncedLines.size, autoScrollLyrics) {
                        if (autoScrollLyrics && activeIdx >= 0 && lyrics.syncedLines.isNotEmpty()) {
                            val target = (activeIdx - if (showTranslation) 1 else 2).coerceAtLeast(0)
                            listState.animateScrollToItem(target)
                        }
                    }

                    // Keep camera centered on active sung line whenever translation is toggled ON/OFF or translated lines finish loading
                    LaunchedEffect(showTranslation, isTranslating, lyrics.translatedLines.size) {
                        if (activeIdx >= 0 && lyrics.syncedLines.isNotEmpty()) {
                            delay(55)
                            val target = (activeIdx - if (showTranslation) 1 else 2).coerceAtLeast(0)
                            listState.animateScrollToItem(target)
                        }
                    }

                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(lyrics.syncedLines) { idx, line ->
                            val isActive = idx == activeIdx
                            val isPast = activeIdx >= 0 && idx < activeIdx
                            val isInstrumental = isInstrumentalLyricLine(line.text)
                            val nextTs = lyrics.syncedLines.getOrNull(idx + 1)?.timestampMs ?: (line.timestampMs + 4_000L)
                            val lineProgress = when {
                                isPast -> 1f
                                isActive -> KorakaLyricSweepMath.computeLineSweepProgress(
                                    positionMs = smoothLyricPosMs,
                                    lineStartMs = line.timestampMs,
                                    nextLineStartMs = nextTs,
                                    lineText = line.text
                                )
                                else -> 0f
                            }
                            val translatedLine = if (showTranslation && !isInstrumental) {
                                lyrics.translatedLines.getOrNull(idx)
                                    ?.takeIf { it.isNotBlank() && !it.equals(line.text, ignoreCase = true) }
                            } else null

                            val activeStyle = when (lyricsFontScale) {
                                "Ekstra" -> if (isActive) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium
                                "Besar" -> if (isActive) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineSmall
                                else -> if (isActive) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge
                            }

                            val scale by animateFloatAsState(
                                targetValue = if (isActive) 1.03f else 1f,
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f),
                                label = "lyric_scale"
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(scale)
                                    .clickable { onSeekLyric(line.timestampMs) }
                                    .padding(vertical = if (isActive) 6.dp else 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = colAlign
                                ) {
                                    when {
                                        isInstrumental -> {
                                            InstrumentalLyricNote(
                                                isActive = isActive,
                                                isPast = isPast
                                            )
                                        }
                                        isActive && sweepEffect -> {
                                            MultiLineSweepLyricText(
                                                text = line.text,
                                                style = activeStyle.copy(fontWeight = FontWeight.ExtraBold),
                                                textAlign = textAlign,
                                                progress = lineProgress
                                            )
                                        }
                                        else -> {
                                            Text(
                                                text = line.text,
                                                style = activeStyle,
                                                color = when {
                                                    isActive -> Color.White
                                                    isPast -> Color.White.copy(alpha = 0.34f)
                                                    else -> Color.White.copy(alpha = 0.48f)
                                                },
                                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                                                textAlign = textAlign
                                            )
                                        }
                                    }
                                    if (!translatedLine.isNullOrBlank()) {
                                        Text(
                                            text = translatedLine,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isActive) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.46f),
                                            textAlign = textAlign,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                                if (isActive && !isInstrumental) {
                                    IconButton(onClick = { onSendLineToStudio(line.text) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Buat Poster Lirik",
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { onShareLine(line.text) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Bagikan kutipan lirik",
                                            tint = Color.White.copy(alpha = 0.85f),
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
}

private fun isInstrumentalLyricLine(raw: String): Boolean {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return true
    val lower = trimmed.lowercase()
    return lower == "♪" ||
        lower == "♫" ||
        lower == "🎵" ||
        lower == "🎶" ||
        lower == "♪ ♪" ||
        lower == "♪♪" ||
        lower == "[instrumental]" ||
        lower == "(instrumental)" ||
        lower == "instrumental" ||
        lower == "[music]" ||
        lower == "(music)" ||
        lower == "music" ||
        trimmed.all { it == '♪' || it == '♫' || it == '♬' || it == '♩' || it.isWhitespace() }
}

@Composable
private fun InstrumentalLyricNote(
    isActive: Boolean,
    isPast: Boolean
) {
    val pulse = if (isActive) {
        val infinite = rememberInfiniteTransition(label = "inst_note_pulse")
        val value by infinite.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Reverse
            ),
            label = "inst_note_scale"
        )
        value
    } else 1f
    val tint = when {
        isActive -> Color.White
        isPast -> Color.White.copy(alpha = 0.34f)
        else -> Color.White.copy(alpha = 0.48f)
    }
    Icon(
        imageVector = Icons.Rounded.MusicNote,
        contentDescription = "Instrumental",
        tint = tint,
        modifier = Modifier
            .size(if (isActive) 28.dp else 22.dp)
            .scale(pulse)
    )
}

/**
 * Apple Music / Spotify-style sequential multi-line lyric sweep:
 * Sweeps bright white smoothly left-to-right on line 1 while keeping line 1 solid white,
 * then continues smoothly onto line 2, line 3, etc. without erasing earlier lines.
 */
@Composable
private fun MultiLineSweepLyricText(
    text: String,
    style: TextStyle,
    textAlign: TextAlign,
    progress: Float
) {
    var layoutResult by remember(text, style) { mutableStateOf<TextLayoutResult?>(null) }
    val clamped = progress.coerceIn(0f, 1f)

    Box {
        // Dimmed base lyric text
        Text(
            text = text,
            style = style,
            color = Color.White.copy(alpha = 0.36f),
            textAlign = textAlign,
            onTextLayout = { layoutResult = it }
        )
        // Solid bright white overlay revealed smoothly line-by-line (keeps previous lines lit!)
        Text(
            text = text,
            style = style,
            color = Color.White,
            textAlign = textAlign,
            modifier = Modifier.drawWithContent {
                val layout = layoutResult
                if (layout == null || layout.lineCount <= 0) {
                    clipRect(right = size.width * clamped) {
                        this@drawWithContent.drawContent()
                    }
                    return@drawWithContent
                }
                val lineWidths = FloatArray(layout.lineCount) { i ->
                    (layout.getLineRight(i) - layout.getLineLeft(i)).coerceAtLeast(1f)
                }
                val totalWidth = lineWidths.sum().coerceAtLeast(1f)
                var remainingPx = clamped * totalWidth

                for (i in 0 until layout.lineCount) {
                    if (remainingPx <= 0f) break
                    val lineLeft = layout.getLineLeft(i)
                    val lineTop = layout.getLineTop(i)
                    val lineBottom = layout.getLineBottom(i)
                    val lineW = lineWidths[i]
                    val sweepW = remainingPx.coerceIn(0f, lineW)
                    clipRect(
                        left = (lineLeft - 2f).coerceAtLeast(0f),
                        top = (lineTop - 2f).coerceAtLeast(0f),
                        right = lineLeft + sweepW + 2f,
                        bottom = lineBottom + 2f
                    ) {
                        this@drawWithContent.drawContent()
                    }
                    remainingPx -= lineW
                }
            }
        )
    }
}

@Composable
private fun SmallSyncChip(
    label: String,
    accent: Color = KorakaTextPrimary,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .border(0.7.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (active) KorakaCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .height(46.dp)
            .border(0.8.dp, if (active) KorakaCyan.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 15.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) KorakaCyan else KorakaTextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) KorakaCyan else KorakaTextSecondary,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrackInfoBottomSheet(
    track: MusicTrack,
    onOpenYtMusic: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = KorakaCardSurface
    ) {
        val strings = com.example.ui.theme.LocalKorakaStrings.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(strings.playerTrackInfo, style = MaterialTheme.typography.titleLarge, color = KorakaTextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QualityBadge(label = track.sourceLabel, accentColor = KorakaCyan)
                if (track.genre.isNotBlank()) QualityBadge(label = track.genre, accentColor = KorakaCoral)
            }
            InfoRow("Title", track.title)
            InfoRow("Artist", track.artist)
            if (track.album.isNotBlank()) InfoRow("Album", track.album)
            if (track.releaseDate.isNotBlank()) InfoRow("Release", track.releaseDate.take(10))
            if (track.durationMs > 0L) InfoRow("Duration", formatDurationMs(track.durationMs))

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onOpenYtMusic,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.playerOpenYtMusic)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = KorakaTextMuted)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = KorakaTextPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QueueBottomSheet(
    queue: List<MusicTrack>,
    currentId: String,
    isPlaying: Boolean = false,
    isShuffle: Boolean = false,
    repeatMode: RepeatMode = RepeatMode.OFF,
    onToggleShuffle: () -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onRemoveIndex: (Int) -> Unit = {},
    onSelect: (MusicTrack) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = KorakaCardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        val strings = com.example.ui.theme.LocalKorakaStrings.current
        val currentIdx = queue.indexOfFirst { it.id == currentId }
        val currentTrack = queue.getOrNull(currentIdx)
        val upNext = if (currentIdx >= 0) queue.drop(currentIdx + 1) else queue.filterNot { it.id == currentId }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with count pill & quick Shuffle/Repeat controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = strings.playerQueueTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = KorakaTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${queue.size} lagu dalam antrean",
                        style = MaterialTheme.typography.bodySmall,
                        color = KorakaTextMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isShuffle) KorakaCoral.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Acak antrean",
                            tint = if (isShuffle) KorakaCoral else KorakaTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onCycleRepeat,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (repeatMode != RepeatMode.OFF) KorakaCyan.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
                    ) {
                        Icon(
                            imageVector = if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Mode ulang",
                            tint = if (repeatMode != RepeatMode.OFF) KorakaCyan else KorakaTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Highlighted Now Playing Card
            if (currentTrack != null) {
                Surface(
                    color = KorakaCoral.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(0.9.dp, KorakaCoral.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = currentTrack.artworkUrl,
                            contentDescription = currentTrack.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "SEDANG DIPUTAR",
                                style = MaterialTheme.typography.labelSmall,
                                color = KorakaCoral,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentTrack.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = KorakaTextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentTrack.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = KorakaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.Pause,
                            contentDescription = null,
                            tint = KorakaCoral,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Up Next List (generous, airy, zero overlapping!)
            Text(
                text = if (upNext.isEmpty()) "Tidak ada lagu berikutnya" else "Berikutnya (${upNext.size})",
                style = MaterialTheme.typography.labelLarge,
                color = KorakaTextSecondary,
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(upNext, key = { i, t -> "upnext_${i}_${t.id}" }) { offsetIdx, t ->
                    val realIndex = if (currentIdx >= 0) currentIdx + 1 + offsetIdx else queue.indexOfFirst { it.id == t.id }
                    Surface(
                        color = Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(t) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${offsetIdx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = KorakaTextMuted,
                                modifier = Modifier.width(22.dp)
                            )
                            AsyncImage(
                                model = t.artworkUrl,
                                contentDescription = t.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = t.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KorakaTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOf(
                                        t.artist,
                                        if (t.durationMs > 0L) formatDurationMs(t.durationMs) else ""
                                    ).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KorakaTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (realIndex >= 0) {
                                IconButton(
                                    onClick = { onRemoveIndex(realIndex) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus dari antrean",
                                        tint = KorakaTextMuted,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SleepTimerSheet(
    selectedMinutes: Int?,
    focusMinutes: Int? = null,
    onSelect: (Int?) -> Unit,
    onSelectFocus: (Int?) -> Unit = {},
    onDismiss: () -> Unit
) {
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    val options = listOf(null to strings.playerSleepOff, 10 to "10 min", 15 to "15 min", 30 to "30 min", 60 to "60 min")
    val focusOptions = listOf(null to "Matikan Mode Fokus", 25 to "Pomodoro Fokus • 25 min", 45 to "Deep Work • 45 min")
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KorakaCardSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text(strings.playerSleepTimer, style = MaterialTheme.typography.titleLarge, color = KorakaTextPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            options.forEach { (mins, label) ->
                val selected = selectedMinutes == mins
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(mins) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) KorakaCyan else KorakaTextPrimary
                    )
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = KorakaCyan)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Mode Fokus & Belajar", style = MaterialTheme.typography.titleMedium, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            focusOptions.forEach { (mins, label) ->
                val selected = focusMinutes == mins
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectFocus(mins) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected && mins != null) KorakaCoral else KorakaTextPrimary
                    )
                    if (selected && mins != null) Icon(Icons.Rounded.Check, contentDescription = null, tint = KorakaCoral)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoUnavailableSheet(
    track: MusicTrack,
    onTryMirror: () -> Unit,
    onOpenYtMusic: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalKorakaStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KorakaCardSurface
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SmartDisplay,
                    contentDescription = null,
                    tint = KorakaCoral,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = strings.providerSheetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = KorakaTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "\"${track.title}\" — ${strings.providerSheetSub}",
                style = MaterialTheme.typography.bodyMedium,
                color = KorakaTextSecondary
            )
            Button(
                onClick = onTryMirror,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.providerMirrorTitle, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onOpenYtMusic,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.85.dp, KorakaCoral.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = KorakaCoral, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.providerYtMusicTitle, color = KorakaCoral, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.24f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(strings.actionClose, color = KorakaTextPrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderSwitcherSheet(
    track: MusicTrack,
    activeProvider: String,
    preferredProvider: String,
    candidateCount: Int,
    onSelectProvider: (String) -> Unit,
    onTryNextCandidate: () -> Unit,
    onOpenYtMusic: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalKorakaStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KorakaCardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.providerSheetTitle,
                style = MaterialTheme.typography.titleLarge,
                color = KorakaTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Pilih sumber audio utama. Semua sumber disaring dari remix/phonk palsu.",
                style = MaterialTheme.typography.bodySmall,
                color = KorakaTextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))

            KorakaAudioProviders.all.forEach { option: AudioProviderOption ->
                val isSelected = preferredProvider.equals(option.id, ignoreCase = true) ||
                    (option.id == KorakaAudioProviders.PIPED_AUDIO && activeProvider == "mirror" && preferredProvider == KorakaAudioProviders.AUTO)
                val accent = when (option.id) {
                    KorakaAudioProviders.AUTO -> Color(0xFF34D399)
                    KorakaAudioProviders.YOUTUBE_OFFICIAL -> KorakaCoral
                    KorakaAudioProviders.PIPED_AUDIO -> KorakaCyan
                    KorakaAudioProviders.INVIDIOUS_AUDIO -> Color(0xFF60A5FA)
                    KorakaAudioProviders.DEEZER_CATALOG -> KorakaGold
                    else -> Color(0xFFA78BFA)
                }
                val icon = when (option.id) {
                    KorakaAudioProviders.AUTO -> Icons.Rounded.AutoAwesome
                    KorakaAudioProviders.YOUTUBE_OFFICIAL -> Icons.Rounded.SmartDisplay
                    KorakaAudioProviders.PIPED_AUDIO -> Icons.Rounded.Radio
                    KorakaAudioProviders.INVIDIOUS_AUDIO -> Icons.Rounded.Headphones
                    KorakaAudioProviders.DEEZER_CATALOG -> Icons.Rounded.GraphicEq
                    else -> Icons.Rounded.MusicNote
                }
                ProviderOptionRow(
                    icon = icon,
                    title = option.title,
                    subtitle = option.subtitle,
                    badge = option.badge,
                    accent = accent,
                    selected = isSelected,
                    onClick = { onSelectProvider(option.id) }
                )
            }

            if (activeProvider == "youtube" || candidateCount > 1 || !track.youtubeVideoId.isNullOrBlank()) {
                ProviderOptionRow(
                    icon = Icons.Rounded.Refresh,
                    title = strings.providerTryAltYt,
                    subtitle = if (candidateCount > 1) "$candidateCount kandidat tersedia" else track.title,
                    badge = "YT Lain",
                    accent = KorakaCyan,
                    selected = false,
                    onClick = onTryNextCandidate
                )
            }

            ProviderOptionRow(
                icon = Icons.Rounded.OpenInNew,
                title = strings.providerYtMusicTitle,
                subtitle = strings.providerYtMusicSub,
                badge = "Eksternal",
                accent = Color.White,
                selected = false,
                onClick = onOpenYtMusic
            )
        }
    }
}

@Composable
private fun ProviderOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.85.dp, if (selected) accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = KorakaTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = KorakaTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
        }
    }
}

