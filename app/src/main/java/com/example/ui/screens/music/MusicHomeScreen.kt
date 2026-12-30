package com.example.ui.screens.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.ArtistCircleCard
import com.example.ui.components.DailyStreakHomeBanner
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.KorakaEditorialGenreCard
import com.example.ui.components.KorakaFullBleedHeroHeader
import com.example.ui.components.KorakaLogoMark
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrackRowItem
import com.example.ui.components.TrackSquareCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaHasWallpaper
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.viewmodel.MusicHomeUiState
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.foundation.layout.aspectRatio
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.Calendar

private data class HomeGenreTile(
    val code: String,
    val title: String,
    val query: String,
    val accent: Color,
    val vibe: String
)

private val homeGenreTiles = listOf(
    HomeGenreTile("01", "Pop", "Pop", Color(0xFF4F8E6E), "Mainstream & Hits"),
    HomeGenreTile("02", "Indie", "Indie", Color(0xFF5A80A8), "Indie & Warm"),
    HomeGenreTile("03", "Lo-Fi", "Lo-Fi", Color(0xFFB08A54), "Chill & Focus"),
    HomeGenreTile("04", "Jazz", "Jazz", Color(0xFF836EA8), "Midnight Acoustic"),
    HomeGenreTile("05", "R&B", "RnB", Color(0xFFB56666), "Groove & Soul"),
    HomeGenreTile("06", "Electronic", "Electronic", Color(0xFF4B899E), "Synth & Energy")
)

private val homeMoodOptions = listOf(
    "Pop", "Lo-Fi", "Indie", "Jazz", "Acoustic", "R&B", "Rock", "Classical", "K-Pop", "Electronic"
)

@Composable
fun MusicHomeScreen(
    uiState: MusicHomeUiState,
    history: List<MusicTrack>,
    likedIds: Set<String>,
    playerState: PlayerState,
    compactRows: Boolean = false,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAiCurator: () -> Unit,
    onOpenGenre: (title: String, subtitle: String, query: String) -> Unit,
    onMoodSelect: (String) -> Unit,
    onPlayMoodMix: (String) -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onPlayTrackWithLyrics: (MusicTrack, List<MusicTrack>) -> Unit,
    onLikeTrack: (MusicTrack) -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onArtistClick: (MusicArtist) -> Unit,
    userDisplayName: String? = null,
    userPhotoUrl: String? = null,
    showGreeting: Boolean = true,
    showHomeAvatar: Boolean = true,
    showSourceBadges: Boolean = false,
    showChartRanks: Boolean = true,
    regionLabel: String = "Global",
    onOpenAccount: () -> Unit = {},
    onScrollCollapsedChange: (Boolean) -> Unit = {},
    dailyStreakDays: Int = 1,
    focusMinutesRemaining: Int? = null,
    onOpenDailyStreakGuide: () -> Unit = {},
    onAlbumClick: (MusicAlbum) -> Unit = {},
    onToggleFocusTimer: (Int?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val hasWallpaper = LocalKorakaHasWallpaper.current
    val listState = rememberLazyListState()

    val greeting by remember(strings) {
        derivedStateOf {
            val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (h) {
                in 4..10 -> strings.greetMorning
                in 11..14 -> strings.greetAfternoon
                in 15..18 -> strings.greetEvening
                else -> strings.greetNight
            }
        }
    }

    LaunchedEffect(listState) {
        var prevIndex = 0
        var prevOffset = 0
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect { (idx, off) ->
                val isScrollingDown = idx > prevIndex || (idx == prevIndex && off > prevOffset + 24)
                val isScrollingUp = idx < prevIndex || (idx == prevIndex && off < prevOffset - 18)
                when {
                    idx == 0 && off < 40 -> onScrollCollapsedChange(false)
                    isScrollingDown && (idx >= 1 || off > 120) -> onScrollCollapsedChange(true)
                    isScrollingUp -> onScrollCollapsedChange(false)
                }
                prevIndex = idx
                prevOffset = off
            }
    }

    val spotlightTracks = remember(uiState.regionalChart, uiState.fullAudioTracks) {
        (uiState.regionalChart.take(4) + uiState.fullAudioTracks.take(4)).distinctBy { it.id }.take(6)
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(if (hasWallpaper) Color.Transparent else cs.background),
        contentPadding = PaddingValues(bottom = 176.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Full-bleed edge-to-edge Hero Header with overlaid masthead controls
        item {
            KorakaFullBleedHeroHeader(
                imageRes = R.drawable.img_header_home,
                eyebrow = "KORAKA · ${regionLabel.uppercase()}",
                title = strings.homePopular,
                subtitle = strings.homeFullAudioSub,
                height = 192.dp,
                onClick = onOpenAiCurator,
                topOverlay = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            KorakaLogoMark(size = 28.dp, animated = false)
                            Column {
                                if (showGreeting) {
                                    val namePart = userDisplayName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() }
                                    Text(
                                        text = if (namePart != null) "$greeting, $namePart" else greeting,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = "KORAKA",
                                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = regionLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        letterSpacing = 1.4.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = onOpenSearch,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.36f))
                                    .testTag("home_search_btn")
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = strings.navSearch, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.36f))
                                    .testTag("home_refresh_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = strings.actionRefresh, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(22.dp))
                            }
                            if (showHomeAvatar && !userPhotoUrl.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onOpenAccount),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = userPhotoUrl,
                                        contentDescription = strings.settingsAccount,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .border(1.2.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }

        // Daily Listening Streak Banner (weekly bracket + multi-tier color flame + info guide)
        item {
            DailyStreakHomeBanner(
                streakDays = dailyStreakDays,
                onOpenGuide = onOpenDailyStreakGuide
            )
        }

        // Loading / Error States
        if (uiState.isLoading && uiState.regionalChart.isEmpty() && uiState.globalChart.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = cs.primary, strokeWidth = 2.dp)
                }
            }
        } else if (!uiState.errorMessage.isNullOrBlank() && uiState.regionalChart.isEmpty()) {
            item {
                ErrorStateBanner(message = uiState.errorMessage, onRetry = onRefresh)
            }
        }

        // Prominent Browse Genres Box Grid near Top (balanced editorial layout)
        item {
            SectionHeader(
                title = strings.homeGenreTitle,
                subtitle = strings.homeGenreSub
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                homeGenreTiles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { genre ->
                            KorakaEditorialGenreCard(
                                code = genre.code,
                                title = genre.title,
                                vibeTag = genre.vibe,
                                accent = genre.accent,
                                usePlayBadge = true,
                                onClick = {
                                    onOpenGenre(genre.title, strings.homeGenreSub, genre.query)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // AI Music Assistant Entry Card
        item {
            Surface(
                color = cs.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.85.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenAiCurator)
                    .testTag("home_ai_curator_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(cs.primaryContainer)
                            .border(0.75.dp, cs.primary.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.homeAiTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = strings.homeAiSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant
                    )
                }
            }
        }

        // Featured Official Square Releases (replaced 16:9 YouTube thumbnail box with clean 1:1 album artwork)
        if (spotlightTracks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.homeSpotlight,
                    subtitle = strings.homeSpotlightSub
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(spotlightTracks, key = { i, t -> "spot_${i}_${t.id}" }) { _, track ->
                        TrackSquareCard(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            onClick = { onPlayTrack(track, spotlightTracks) },
                            badgeText = strings.homeSpotlight
                        )
                    }
                }
            }
        }

        // Quick Focus / Pomodoro Timer Bar
        item {
            Surface(
                color = cs.surfaceVariant.copy(alpha = 0.68f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (focusMinutesRemaining != null) cs.primary else cs.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Column {
                            Text(
                                text = strings.homeFocusTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = focusMinutesRemaining?.let {
                                    String.format(java.util.Locale.getDefault(), strings.homeFocusRemainingFmt, it)
                                } ?: strings.homeFocusSub,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (focusMinutesRemaining != null) cs.primary else cs.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(25 to "25m", 45 to "45m").forEach { (mins, lbl) ->
                            val active = focusMinutesRemaining != null && focusMinutesRemaining in (mins - 24)..mins
                            Surface(
                                color = if (active) cs.primary else cs.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.7.dp, if (active) cs.primary else cs.outlineVariant),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onToggleFocusTimer(if (focusMinutesRemaining != null) null else mins)
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 11.dp)
                                ) {
                                    Text(
                                        text = if (focusMinutesRemaining != null && active) strings.actionClose else lbl,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                        color = if (active) cs.onPrimary else cs.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recently Played Shelf
        if (history.isNotEmpty()) {
            item {
                SectionHeader(title = strings.homeRecent)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(history.take(12), key = { i, t -> "hist_${i}_${t.id}" }) { _, track ->
                        TrackSquareCard(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            onClick = { onPlayTrack(track, history) }
                        )
                    }
                }
            }
        }

        // Popular Full Audio Shelf
        if (uiState.fullAudioTracks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.homePopular,
                    subtitle = strings.homeFullAudioSub
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.fullAudioTracks.take(14), key = { i, t -> "full_${i}_${t.id}" }) { _, track ->
                        TrackSquareCard(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            onClick = { onPlayTrack(track, uiState.fullAudioTracks) }
                        )
                    }
                }
            }
        }

        // Regional Hits Shelf
        if (uiState.regionalChart.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "${strings.homeRegional} · $regionLabel",
                    actionText = strings.actionPlay,
                    onActionClick = {
                        uiState.regionalChart.firstOrNull()?.let { onPlayTrack(it, uiState.regionalChart) }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.regionalChart.take(14), key = { i, t -> "reg_${i}_${t.id}" }) { _, track ->
                        TrackSquareCard(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            onClick = { onPlayTrack(track, uiState.regionalChart) }
                        )
                    }
                }
            }
        }

        // Top Albums Shelf
        if (uiState.topAlbums.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.homeTopAlbumsTitle,
                    subtitle = strings.homeTopAlbumsSub
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.topAlbums.take(14), key = { i, a -> "alb_${i}_${a.id}" }) { _, album ->
                        Column(
                            modifier = Modifier
                                .width(146.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAlbumClick(album) }
                                .testTag("home_album_${album.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cs.surfaceVariant)
                                    .border(0.75.dp, cs.outlineVariant, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (album.artworkUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = album.artworkUrl,
                                        contentDescription = album.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Album,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(7.dp))
                            Text(
                                text = album.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onBackground,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = album.artist.ifBlank { strings.searchAlbums },
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Top Artists
        if (uiState.topArtists.isNotEmpty()) {
            item {
                SectionHeader(title = strings.homeArtists)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.topArtists.take(12), key = { i, a -> "art_${i}_${a.id}" }) { _, artist ->
                        ArtistCircleCard(
                            artist = artist,
                            onClick = { onArtistClick(artist) }
                        )
                    }
                }
            }
        }

        // Interactive Mood Selector & Tracks
        item {
            SectionHeader(
                title = strings.homeMoods,
                actionText = strings.actionPlayAll,
                onActionClick = { onPlayMoodMix(uiState.selectedMood) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(homeMoodOptions) { mood ->
                    val selected = mood == uiState.selectedMood
                    Surface(
                        color = if (selected) cs.primary else cs.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.75.dp, if (selected) cs.primary else cs.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onMoodSelect(mood) }
                    ) {
                        Text(
                            text = mood,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) cs.onPrimary else cs.onSurface,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (uiState.isMoodLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = cs.primary, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                }
            }
        } else if (uiState.moodTracks.isNotEmpty()) {
            itemsIndexed(uiState.moodTracks.take(6), key = { i, t -> "mood_${i}_${t.id}" }) { _, track ->
                TrackRowItem(
                    track = track,
                    isCurrent = playerState.currentTrack?.id == track.id,
                    isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                    isLiked = track.id in likedIds,
                    showSourceBadge = showSourceBadges,
                    compact = compactRows,
                    onClick = { onPlayTrack(track, uiState.moodTracks) },
                    onLikeClick = { onLikeTrack(track) },
                    onAddClick = { onAddToPlaylist(track) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Global Chart Dense List
        if (uiState.globalChart.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.homeGlobal,
                    subtitle = strings.homeTopTenSub
                )
            }
            itemsIndexed(uiState.globalChart.take(10), key = { i, t -> "glob_${i}_${t.id}" }) { idx, track ->
                TrackRowItem(
                    track = track,
                    isCurrent = playerState.currentTrack?.id == track.id,
                    isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                    isLiked = track.id in likedIds,
                    rank = if (showChartRanks) idx + 1 else null,
                    showSourceBadge = showSourceBadges,
                    compact = compactRows,
                    onClick = { onPlayTrack(track, uiState.globalChart) },
                    onLikeClick = { onLikeTrack(track) },
                    onAddClick = { onAddToPlaylist(track) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
