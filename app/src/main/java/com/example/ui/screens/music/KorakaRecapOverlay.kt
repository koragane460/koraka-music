package com.example.ui.screens.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.AudioSettings
import com.example.data.local.TrackPlayCountStat
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.ui.components.KorakaLogoMark
import com.example.ui.components.KorakaTieredFlame
import com.example.ui.components.formatDailyStreakBracket
import com.example.ui.components.resolveDailyStreakTier
import com.example.ui.theme.JetBrainsMono
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val RECAP_SLIDE_COUNT = 6
private const val RECAP_SLIDE_DURATION_MS = 5_500L

@Composable
fun KorakaRecapOverlay(
    userName: String,
    audioSettings: AudioSettings,
    likedTracks: List<MusicTrack>,
    historyTracks: List<MusicTrack>,
    localTracks: List<MusicTrack>,
    followedArtists: List<MusicArtist>,
    onShareRecap: (String) -> Unit,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onClose)

        val cs = MaterialTheme.colorScheme
        var slideIndex by remember { mutableIntStateOf(0) }
        var isPaused by remember { mutableStateOf(false) }
        var progress by remember(slideIndex) { mutableFloatStateOf(0f) }

        val allTracks = remember(likedTracks, historyTracks, localTracks) {
            (likedTracks + historyTracks + localTracks).distinctBy { it.id }
        }
        val estimatedTracksDurationMs = remember(allTracks) {
            allTracks.sumOf { if (it.durationMs > 0L) it.durationMs else 210_000L }
        }
        val effectiveListeningMs = remember(audioSettings.totalListeningMs, estimatedTracksDurationMs) {
            if (audioSettings.totalListeningMs > 0L) audioSettings.totalListeningMs else estimatedTracksDurationMs
        }
        val effectiveOnlineMs = remember(audioSettings.totalAppOnlineMs, effectiveListeningMs) {
            maxOf(audioSettings.totalAppOnlineMs, (effectiveListeningMs * 1.15f).toLong())
        }
        val monthlyData = remember(audioSettings.monthlyListeningMs, effectiveListeningMs) {
            val raw = audioSettings.monthlyListeningMs
            if (raw.size == 12 && raw.any { it > 0L }) raw
            else {
                val monthNow = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH).coerceIn(0, 11)
                List(12) { idx -> if (idx == monthNow) effectiveListeningMs else 0L }
            }
        }
        val topPlayedTracks = remember(audioSettings.trackPlayStats, historyTracks, likedTracks) {
            if (audioSettings.trackPlayStats.isNotEmpty()) {
                audioSettings.trackPlayStats.take(5)
            } else {
                (historyTracks + likedTracks).distinctBy { it.id }.take(5).mapIndexed { idx, t ->
                    TrackPlayCountStat(
                        trackId = t.id,
                        title = t.title,
                        artist = t.artist,
                        artworkUrl = t.artworkUrl,
                        playCount = (5 - idx).coerceAtLeast(1),
                        totalMs = t.durationMs.coerceAtLeast(180_000L)
                    )
                }
            }
        }
        val topGenre = remember(allTracks) {
            allTracks.map { it.genre.trim().ifBlank { "Pop & Umum" } }
                .groupingBy { it }
                .eachCount()
                .maxByOrNull { it.value }?.key ?: "Pop & Indie"
        }
        val topArtist = remember(allTracks, followedArtists) {
            allTracks.filter { it.artist.isNotBlank() }
                .groupingBy { it.artist.trim() }
                .eachCount()
                .maxByOrNull { it.value }?.key
                ?: followedArtists.firstOrNull()?.name
                ?: "Artis Favorit"
        }
        val joinedDateLabel = remember(audioSettings.firstJoinedEpochMs) {
            val ts = if (audioSettings.firstJoinedEpochMs > 0L) audioSettings.firstJoinedEpochMs else System.currentTimeMillis()
            SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(ts))
        }
        val personaTitle = remember(allTracks, topGenre, audioSettings.dailyStreakDays) {
            val genreCount = allTracks.map { it.genre.trim().ifBlank { "Pop" } }.distinct().size
            when {
                audioSettings.dailyStreakDays >= 14 -> "Ritual Melodi Harian"
                genreCount >= 6 -> "Genre Explorer"
                topGenre.contains("Lo-Fi", ignoreCase = true) || topGenre.contains("Jazz", ignoreCase = true) -> "Night Owl Audiophile"
                topGenre.contains("Rock", ignoreCase = true) || topGenre.contains("Hip", ignoreCase = true) -> "High-Energy Pulse"
                else -> "Chart Chaser"
            }
        }
        val streakTier = resolveDailyStreakTier(audioSettings.dailyStreakDays)

        // Auto-advance timer (pauses cleanly when holding)
        LaunchedEffect(slideIndex, isPaused) {
            var lastNs = withFrameNanos { it }
            while (progress < 1f) {
                val nowNs = withFrameNanos { it }
                val deltaMs = (nowNs - lastNs) / 1_000_000f
                lastNs = nowNs
                if (!isPaused) {
                    progress = (progress + (deltaMs / RECAP_SLIDE_DURATION_MS)).coerceAtMost(1f)
                }
            }
            if (slideIndex < RECAP_SLIDE_COUNT - 1) {
                slideIndex += 1
            } else {
                isPaused = true
            }
        }

        val bgGradients = remember {
            listOf(
                listOf(Color(0xFF0A1412), Color(0xFF15322A), Color(0xFF0B0E11)),
                listOf(Color(0xFF0C1524), Color(0xFF1B3A4B), Color(0xFF0A0D14)),
                listOf(Color(0xFF1B1226), Color(0xFF392054), Color(0xFF0D0A14)),
                listOf(Color(0xFF211216), Color(0xFF4B1E2E), Color(0xFF0E090C)),
                listOf(Color(0xFF111C18), Color(0xFF234D41), Color(0xFF0A0F0E)),
                listOf(Color(0xFF1E140B), Color(0xFF472812), Color(0xFF0E0A07))
            )
        }
        val activeGradient = bgGradients[slideIndex.coerceIn(0, bgGradients.lastIndex)]

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(activeGradient))
                .pointerInput(slideIndex) {
                    detectTapGestures(
                        onPress = {
                            isPaused = true
                            tryAwaitRelease()
                            isPaused = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                if (slideIndex > 0) {
                                    slideIndex -= 1
                                } else {
                                    progress = 0f
                                }
                            } else {
                                if (slideIndex < RECAP_SLIDE_COUNT - 1) {
                                    slideIndex += 1
                                } else {
                                    onClose()
                                }
                            }
                        }
                    )
                }
        ) {
            // Top HUD: ONLY segmented progress bars + clean X close button (ZERO avatar/name/3-dot menu)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (idx in 0 until RECAP_SLIDE_COUNT) {
                        val barFill = when {
                            idx < slideIndex -> 1f
                            idx == slideIndex -> progress
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barFill)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .testTag("recap_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup Recap",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Center Slide Content
            AnimatedContent(
                targetState = slideIndex,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 92.dp, bottom = 36.dp)
                    .navigationBarsPadding(),
                label = "recap_slide_content"
            ) { currentSlide ->
                when (currentSlide) {
                    0 -> RecapSlideIntro(
                        userName = userName.ifBlank { "Pendengar Koraka" },
                        joinedDateLabel = joinedDateLabel,
                        uniqueTrackCount = allTracks.size
                    )

                    1 -> RecapSlideListeningAndOnline(
                        listeningMs = effectiveListeningMs,
                        onlineMs = effectiveOnlineMs,
                        allTracks = allTracks
                    )

                    2 -> RecapSlideMonthlyChart(
                        monthlyMs = monthlyData
                    )

                    3 -> RecapSlideTopSongs(
                        topSongs = topPlayedTracks
                    )

                    4 -> RecapSlideArtistGenrePersona(
                        topArtist = topArtist,
                        topGenre = topGenre,
                        personaTitle = personaTitle,
                        followedArtistsCount = followedArtists.size
                    )

                    else -> RecapSlideStreakAndShare(
                        userName = userName.ifBlank { "Pendengar Koraka" },
                        streakDays = audioSettings.dailyStreakDays,
                        streakTierTitle = streakTier.title,
                        streakColors = streakTier.colors,
                        streakLevel = streakTier.level,
                        listeningMs = effectiveListeningMs,
                        topArtist = topArtist,
                        topGenre = topGenre,
                        personaTitle = personaTitle,
                        onShareRecap = onShareRecap
                    )
                }
            }
        }
    }
}

@Composable
private fun RecapSlideIntro(
    userName: String,
    joinedDateLabel: String,
    uniqueTrackCount: Int
) {
    val animatedTracks by animateIntAsState(
        targetValue = uniqueTrackCount,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "recap_intro_tracks"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KorakaLogoMark(size = 76.dp, animated = true)
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "KORAKA RECAP",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMono,
                letterSpacing = 3.sp
            ),
            color = Color(0xFF7CE8C0),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Jejak Musik\n$userName",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        Surface(
            color = Color.White.copy(alpha = 0.10f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Bergabung sejak $joinedDateLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = "$animatedTracks lagu unik dijelajahi",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono),
                    color = Color(0xFF7CE8C0),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RecapSlideListeningAndOnline(
    listeningMs: Long,
    onlineMs: Long,
    allTracks: List<MusicTrack>
) {
    val listenMinutes = (listeningMs / 60_000L).toInt().coerceAtLeast(0)
    val onlineMinutes = (onlineMs / 60_000L).toInt().coerceAtLeast(0)
    val animatedListenMin by animateIntAsState(listenMinutes, tween(950), label = "listen_min")
    val animatedOnlineMin by animateIntAsState(onlineMinutes, tween(950), label = "online_min")
    val streamCount = remember(allTracks) {
        allTracks.count { !it.id.startsWith("local_") }.coerceAtLeast(if (allTracks.isEmpty()) 1 else 0)
    }
    val localCount = remember(allTracks) {
        allTracks.count { it.id.startsWith("local_") }
    }
    val totalCount = (streamCount + localCount).coerceAtLeast(1)
    val streamFraction by animateFloatAsState(
        targetValue = (streamCount.toFloat() / totalCount.toFloat()).coerceIn(0.08f, 1f),
        animationSpec = tween(950),
        label = "donut_stream"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "WAKTU DENGAR & ONLINE",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono, letterSpacing = 2.sp),
            color = Color(0xFF7DD3FC),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = formatDurationHoursMinutes(animatedListenMin),
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMono),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Total waktu mendengar musik",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.78f)
        )
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier.size(164.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 18.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                drawArc(
                    color = Color(0xFFF59E0B).copy(alpha = 0.78f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFF38BDF8),
                    startAngle = -90f,
                    sweepAngle = 360f * streamFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${(streamFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMono),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Streaming",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.74f)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Surface(
            color = Color.White.copy(alpha = 0.10f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Waktu Online di Koraka",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = formatDurationHoursMinutes(animatedOnlineMin),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = Color(0xFF7DD3FC),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RecapSlideMonthlyChart(monthlyMs: List<Long>) {
    val monthLabels = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Ags", "Sep", "Okt", "Nov", "Des")
    val safeMonthly = if (monthlyMs.size == 12) monthlyMs else List(12) { monthlyMs.getOrElse(it) { 0L } }
    val maxVal = (safeMonthly.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val peakIdx = safeMonthly.indices.maxByOrNull { safeMonthly[it] } ?: 0
    val peakMinutes = (safeMonthly[peakIdx] / 60_000L).toInt()
    val chartProgress by animateFloatAsState(1f, tween(950, easing = FastOutSlowInEasing), label = "recap_bars")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "RITME 12 BULAN",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono, letterSpacing = 2.sp),
            color = Color(0xFFD8B4FE),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bulan Puncak: ${monthLabels[peakIdx]}",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = formatDurationHoursMinutes(peakMinutes) + " aktivitas audio",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.78f)
        )
        Spacer(modifier = Modifier.height(28.dp))

        Surface(
            color = Color.White.copy(alpha = 0.08f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    val slotW = size.width / 12f
                    val barW = (slotW * 0.54f).coerceAtLeast(8.dp.toPx())
                    safeMonthly.forEachIndexed { idx, value ->
                        val ratio = if (value <= 0L) 0.07f else (value.toFloat() / maxVal.toFloat()).coerceIn(0.10f, 1f)
                        val barH = size.height * ratio * chartProgress
                        val x = idx * slotW + (slotW - barW) / 2f
                        val y = size.height - barH
                        drawRoundRect(
                            color = if (idx == peakIdx) Color(0xFFC084FC) else Color.White.copy(alpha = 0.35f),
                            topLeft = Offset(x, y),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    monthLabels.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp
                            ),
                            color = if (idx == peakIdx) Color(0xFFD8B4FE) else Color.White.copy(alpha = 0.65f),
                            fontWeight = if (idx == peakIdx) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapSlideTopSongs(topSongs: List<TrackPlayCountStat>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "TOP 5 LAGU PALING SERING DIPUTAR",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono, letterSpacing = 1.6.sp),
            color = Color(0xFFFDA4AF),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = topSongs.firstOrNull()?.title ?: "Lagu Pilihanmu",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(18.dp))

        if (topSongs.isEmpty()) {
            Surface(
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Putar beberapa lagu untuk mengisi tangga lagu pribadi di Koraka Recap.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                topSongs.forEachIndexed { idx, track ->
                    Surface(
                        color = if (idx == 0) Color(0xFFF43F5E).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.09f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (idx == 0) Color(0xFFFDA4AF).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                                color = if (idx == 0) Color(0xFFFDA4AF) else Color.White.copy(alpha = 0.72f),
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f)),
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
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist.ifBlank { "Artis Koraka" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.76f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${track.playCount}x",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                                color = Color(0xFFFDA4AF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapSlideArtistGenrePersona(
    topArtist: String,
    topGenre: String,
    personaTitle: String,
    followedArtistsCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "IDENTITAS AUDIO KAMU",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono, letterSpacing = 2.sp),
            color = Color(0xFF6EE7B7),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            color = Color.White.copy(alpha = 0.11f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFF6EE7B7).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF6EE7B7),
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = personaTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Artis #1: $topArtist\nGenre #1: $topGenre · $followedArtistsCount artis diikuti",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RecapSlideStreakAndShare(
    userName: String,
    streakDays: Int,
    streakTierTitle: String,
    streakColors: List<Color>,
    streakLevel: Int,
    listeningMs: Long,
    topArtist: String,
    topGenre: String,
    personaTitle: String,
    onShareRecap: (String) -> Unit
) {
    val totalMinutes = (listeningMs / 60_000L).toInt().coerceAtLeast(0)
    val shareSummary = buildString {
        appendLine("Koraka Recap · $userName")
        appendLine("• Persona: $personaTitle")
        appendLine("• Waktu Dengar: ${formatDurationHoursMinutes(totalMinutes)}")
        appendLine("• Artis #1: $topArtist · Genre #1: $topGenre")
        appendLine("• Daily Streak: $streakDays hari (${formatDailyStreakBracket(streakDays)} · $streakTierTitle)")
    }.trim()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KorakaTieredFlame(
            colors = streakColors,
            level = streakLevel,
            size = 86.dp,
            animated = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$streakDays Hari Streak",
            style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "$streakTierTitle · ${formatDailyStreakBracket(streakDays)}",
            style = MaterialTheme.typography.titleMedium,
            color = streakColors.last(),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Terus dengarkan musik setiap hari di Koraka untuk menaikkan level api streakmu!",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(26.dp))
        Button(
            onClick = { onShareRecap(shareSummary) },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("recap_share_btn")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Bagikan Recap Musik", fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatDurationHoursMinutes(totalMinutes: Int): String {
    val safe = totalMinutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return if (h > 0) "${h}j ${m}m" else "${m}m"
}
