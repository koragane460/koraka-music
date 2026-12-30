package com.example.ui.screens.music

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MusicArtist
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.KorakaFullBleedHeroHeader
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings

import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.ui.components.KorakaTieredFlame
import com.example.ui.components.formatDailyStreakBracket
import com.example.ui.components.resolveDailyStreakTier
import androidx.compose.foundation.lazy.itemsIndexed

private enum class LibraryTab {
    LIKED, CHARTS, PLAYLISTS, LOCAL, HISTORY, ARTISTS, STATS
}

@Composable
fun MusicLibraryScreen(
    likedTracks: List<MusicTrack>,
    playlists: List<MusicPlaylist>,
    localTracks: List<MusicTrack>,
    historyTracks: List<MusicTrack>,
    followedArtists: List<MusicArtist>,
    playerState: PlayerState,
    compactRows: Boolean = false,
    onExploreClick: () -> Unit,
    onOpenAiCurator: () -> Unit,
    onImportLocalAudio: (List<android.net.Uri>) -> Unit,
    onShuffleFavorites: () -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onLikeTrack: (MusicTrack) -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onOpenPlaylist: (MusicPlaylist) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onArtistClick: (MusicArtist) -> Unit,
    onUnfollowArtist: (MusicArtist) -> Unit,
    onOpenStudio: () -> Unit,
    topCharts: List<MusicTrack> = emptyList(),
    dailyStreakDays: Int = 1,
    skipArtistDeleteConfirm: Boolean = false,
    onSetSkipArtistDeleteConfirm: (Boolean) -> Unit = {},
    onClearAllArtists: () -> Unit = {},
    onShareTastePassport: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current

    var activeTab by remember { mutableStateOf(LibraryTab.LIKED) }
    var sortAlpha by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var pendingDeleteArtist by remember { mutableStateOf<MusicArtist?>(null) }
    var showClearAllArtistsDialog by remember { mutableStateOf(false) }
    var dontAskAgainChecked by remember { mutableStateOf(false) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportLocalAudio(uris)
            activeTab = LibraryTab.LOCAL
        }
    }

    val displayedLiked = remember(likedTracks, sortAlpha) {
        if (sortAlpha) likedTracks.sortedBy { it.title.lowercase() } else likedTracks
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(bottom = 196.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Full-bleed edge-to-edge Hero Header with sleek circular Create Playlist button
        item {
            KorakaFullBleedHeroHeader(
                imageRes = R.drawable.img_header_library,
                eyebrow = "KOLEKSI PRIBADI",
                title = strings.libTitle,
                subtitle = "${likedTracks.size} ${strings.songsUnit} · ${playlists.size} ${strings.libPlaylists.lowercase()} · ${followedArtists.size} ${strings.libArtists.lowercase()}",
                height = 178.dp,
                trailingContent = {
                    IconButton(
                        onClick = { showCreatePlaylistDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                            .testTag("library_new_playlist_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.libNewPlaylist,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            )
        }

        // Featured Liked Songs Hero Card (balanced modern card layout)
        item {
            Surface(
                color = cs.surfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.85.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val heroCover = displayedLiked.firstOrNull()?.artworkUrl.orEmpty()
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.primaryContainer)
                                .border(0.8.dp, cs.primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (heroCover.isNotBlank()) {
                                AsyncImage(
                                    model = heroCover,
                                    contentDescription = strings.libLikedSongs,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = cs.primary, modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.libLikedSongs,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${likedTracks.size} ${strings.songsUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { displayedLiked.firstOrNull()?.let { onPlayTrack(it, displayedLiked) } },
                            enabled = displayedLiked.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.actionPlayAll, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onShuffleFavorites,
                            enabled = displayedLiked.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            border = BorderStroke(0.85.dp, cs.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.actionShuffle, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Quick Tools Strip (Import, Studio, AI, Sort)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    LibraryToolPill(Icons.Rounded.FolderOpen, strings.libImportLocal) {
                        audioPicker.launch(arrayOf("audio/*"))
                    }
                }
                item {
                    LibraryToolPill(Icons.Rounded.AutoFixHigh, strings.studioTitle) {
                        onOpenStudio()
                    }
                }
                item {
                    LibraryToolPill(Icons.Rounded.AutoAwesome, strings.aiTitle) {
                        onOpenAiCurator()
                    }
                }
                item {
                    LibraryToolPill(
                        icon = Icons.Rounded.SortByAlpha,
                        label = if (sortAlpha) strings.libSortAz else strings.libSortRecent
                    ) {
                        sortAlpha = !sortAlpha
                    }
                }
            }
        }

        // Segmented Category Filter Pills
        item {
            val tabItems = listOf(
                LibraryTab.LIKED to "${strings.libLiked} (${likedTracks.size})",
                LibraryTab.CHARTS to "Top Charts (${topCharts.size})",
                LibraryTab.PLAYLISTS to "${strings.libPlaylists} (${playlists.size})",
                LibraryTab.LOCAL to "${strings.libLocal} (${localTracks.size})",
                LibraryTab.HISTORY to "${strings.libHistory} (${historyTracks.size})",
                LibraryTab.ARTISTS to "${strings.libArtists} (${followedArtists.size})",
                LibraryTab.STATS to strings.libStats
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabItems) { (tab, label) ->
                    val selected = activeTab == tab
                    Surface(
                        color = if (selected) cs.primary else cs.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.75.dp, if (selected) cs.primary else cs.outlineVariant),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeTab = tab }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) cs.onPrimary else cs.onSurface,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Active Tab Content
        when (activeTab) {
            LibraryTab.LIKED -> {
                if (displayedLiked.isEmpty()) {
                    item { EmptyLibraryNote(strings.libEmptyLiked) }
                } else {
                    itemsIndexed(displayedLiked, key = { i, t -> "lib_like_${i}_${t.id}" }) { _, track ->
                        TrackRowItem(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            isLiked = true,
                            compact = compactRows,
                            onClick = { onPlayTrack(track, displayedLiked) },
                            onLikeClick = { onLikeTrack(track) },
                            onAddClick = { onAddToPlaylist(track) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            LibraryTab.CHARTS -> {
                if (topCharts.isEmpty()) {
                    item { EmptyLibraryNote("Tangga lagu Koraka sedang disiapkan. Tarik ulang beranda atau buka Pencarian.") }
                } else {
                    itemsIndexed(topCharts, key = { i, t -> "lib_chart_${i}_${t.id}" }) { idx, track ->
                        TrackRowItem(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            isLiked = likedTracks.any { it.id == track.id },
                            rank = idx + 1,
                            compact = compactRows,
                            onClick = { onPlayTrack(track, topCharts) },
                            onLikeClick = { onLikeTrack(track) },
                            onAddClick = { onAddToPlaylist(track) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            LibraryTab.PLAYLISTS -> {
                if (playlists.isEmpty()) {
                    item { EmptyLibraryNote(strings.libEmptyPlaylists) }
                } else {
                    itemsIndexed(playlists, key = { i, p -> "lib_pl_${i}_${p.id}" }) { _, pl ->
                        Surface(
                            color = cs.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.75.dp, cs.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenPlaylist(pl) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cs.background),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (pl.coverUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = pl.coverUrl,
                                            contentDescription = pl.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = cs.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${pl.trackCount} ${strings.songsUnit}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.actionClear, tint = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            LibraryTab.LOCAL -> {
                if (localTracks.isEmpty()) {
                    item { EmptyLibraryNote(strings.libEmptyLocal) }
                } else {
                    itemsIndexed(localTracks, key = { i, t -> "lib_loc_${i}_${t.id}" }) { _, track ->
                        TrackRowItem(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            isLiked = false,
                            compact = compactRows,
                            onClick = { onPlayTrack(track, localTracks) },
                            onLikeClick = { onLikeTrack(track) },
                            onAddClick = { onAddToPlaylist(track) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            LibraryTab.HISTORY -> {
                if (historyTracks.isEmpty()) {
                    item { EmptyLibraryNote(strings.libEmptyHistory) }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LibraryToolPill(Icons.Rounded.PlayArrow, "Putar") {
                                historyTracks.firstOrNull()?.let { onPlayTrack(it, historyTracks) }
                            }
                            LibraryToolPill(Icons.Rounded.Shuffle, "Acak") {
                                val shuffled = historyTracks.shuffled()
                                shuffled.firstOrNull()?.let { onPlayTrack(it, shuffled) }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                color = cs.errorContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.75.dp, cs.error.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onClearHistory)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = cs.error, modifier = Modifier.size(18.dp))
                                    Text(strings.actionClear, style = MaterialTheme.typography.labelLarge, color = cs.error, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    itemsIndexed(historyTracks, key = { i, t -> "lib_his_${i}_${t.id}" }) { _, track ->
                        TrackRowItem(
                            track = track,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                            isLiked = likedTracks.any { it.id == track.id },
                            compact = compactRows,
                            onClick = { onPlayTrack(track, historyTracks) },
                            onLikeClick = { onLikeTrack(track) },
                            onAddClick = { onAddToPlaylist(track) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            LibraryTab.ARTISTS -> {
                if (followedArtists.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EmptyLibraryNote(strings.libEmptyArtists)
                            OutlinedButton(
                                onClick = onExploreClick,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(strings.navSearch)
                            }
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Tahan artis untuk menghapus",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                            Surface(
                                color = cs.errorContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.75.dp, cs.error.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showClearAllArtistsDialog = true }
                                    .testTag("lib_artists_clear_all_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = cs.error, modifier = Modifier.size(18.dp))
                                    Text("Hapus Semua", style = MaterialTheme.typography.labelLarge, color = cs.error, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    val artistRows = followedArtists.chunked(2)
                    itemsIndexed(artistRows, key = { i, pair -> "lib_art_row_${i}_${pair.first().id}" }) { _, pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            pair.forEach { artist ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .combinedClickable(
                                            onClick = { onArtistClick(artist) },
                                            onLongClick = {
                                                if (skipArtistDeleteConfirm) {
                                                    onUnfollowArtist(artist)
                                                } else {
                                                    dontAskAgainChecked = false
                                                    pendingDeleteArtist = artist
                                                }
                                            }
                                        )
                                        .padding(vertical = 12.dp, horizontal = 8.dp)
                                        .testTag("lib_artist_card_${artist.id}"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AsyncImage(
                                        model = artist.pictureUrl,
                                        contentDescription = artist.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(132.dp)
                                            .clip(CircleShape)
                                            .background(cs.surfaceVariant)
                                            .border(1.2.dp, cs.outlineVariant, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = artist.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "${artist.albumCount} ${strings.albumsUnit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            LibraryTab.STATS -> {
                item {
                    RichLibraryStatsDashboard(
                        likedTracks = likedTracks,
                        playlists = playlists,
                        localTracks = localTracks,
                        historyTracks = historyTracks,
                        followedArtists = followedArtists,
                        dailyStreakDays = dailyStreakDays,
                        onShareTastePassport = onShareTastePassport
                    )
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onCreate = { name, desc ->
                onCreatePlaylist(name, desc)
                showCreatePlaylistDialog = false
            },
            onDismiss = { showCreatePlaylistDialog = false }
        )
    }

    pendingDeleteArtist?.let { artist ->
        AlertDialog(
            onDismissRequest = { pendingDeleteArtist = null },
            containerColor = cs.surface,
            title = { Text("Hapus ${artist.name}?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Artis ini akan berhenti diikuti dari koleksimu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { dontAskAgainChecked = !dontAskAgainChecked }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = dontAskAgainChecked,
                            onCheckedChange = { dontAskAgainChecked = it }
                        )
                        Text(
                            text = "Jangan ingatkan saya lagi",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dontAskAgainChecked) onSetSkipArtistDeleteConfirm(true)
                        onUnfollowArtist(artist)
                        pendingDeleteArtist = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = cs.error, contentColor = cs.onError)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteArtist = null }) {
                    Text(strings.actionCancel)
                }
            }
        )
    }

    if (showClearAllArtistsDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllArtistsDialog = false },
            containerColor = cs.surface,
            title = { Text("Hapus Semua Artis?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Semua (${followedArtists.size}) artis yang kamu ikuti akan dihapus dari koleksi.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllArtists()
                        showClearAllArtistsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = cs.error, contentColor = cs.onError)
                ) {
                    Text("Hapus Semua")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllArtistsDialog = false }) {
                    Text(strings.actionCancel)
                }
            }
        )
    }
}

@Composable
private fun LibraryToolPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.75.dp, cs.outlineVariant),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(17.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = cs.onSurface, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
private fun EmptyLibraryNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
    )
}

@Composable
private fun StatLine(label: String, value: String) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.75.dp, cs.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                color = cs.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CreatePlaylistDialog(
    onCreate: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = { Text(strings.libNewPlaylist, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.libPlaylistNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(strings.libPlaylistDescHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), desc.trim()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("create_playlist_confirm_btn")
            ) {
                Text(strings.actionSave)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.actionCancel) }
        }
    )
}

@Composable
private fun RichLibraryStatsDashboard(
    likedTracks: List<MusicTrack>,
    playlists: List<MusicPlaylist>,
    localTracks: List<MusicTrack>,
    historyTracks: List<MusicTrack>,
    followedArtists: List<MusicArtist>,
    dailyStreakDays: Int = 1,
    onShareTastePassport: (String) -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val streakTier = resolveDailyStreakTier(dailyStreakDays)
    val allTracks = remember(likedTracks, historyTracks, localTracks) {
        (likedTracks + historyTracks + localTracks).distinctBy { it.id }
    }
    val totalDurationMs = remember(allTracks) {
        allTracks.sumOf { if (it.durationMs > 0L) it.durationMs else 210_000L }
    }
    val totalMinutes = remember(totalDurationMs) { (totalDurationMs / 60_000L).toInt() }
    val hours = totalMinutes / 60
    val remMinutes = totalMinutes % 60
    val timeHeadline = if (hours > 0) "${hours}j ${remMinutes}m" else "${totalMinutes}m"

    val topGenres = remember(allTracks) {
        allTracks
            .map { it.genre.trim().ifBlank { "Pop & Umum" } }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }
    val topArtists = remember(allTracks) {
        allTracks
            .filter { it.artist.isNotBlank() }
            .groupingBy { it.artist.trim() }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }
    val sourceBreakdown = remember(allTracks) {
        val total = allTracks.size.coerceAtLeast(1)
        allTracks
            .map { tr ->
                when {
                    tr.id.startsWith("local_") || tr.sourceLabel.contains("HP", ignoreCase = true) || tr.sourceLabel.contains("Local", ignoreCase = true) -> "File HP"
                    tr.sourceLabel.contains("YouTube", ignoreCase = true) || tr.sourceLabel.contains("YT", ignoreCase = true) -> "YouTube Music"
                    tr.sourceLabel.contains("Deezer", ignoreCase = true) -> "Deezer"
                    else -> "Apple Music / Lainnya"
                }
            }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { Triple(it.key, it.value, it.value.toFloat() / total.toFloat()) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Listening Time Card
        Surface(
            color = cs.primaryContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ESTIMASI WAKTU DENGAR",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = cs.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeHeadline,
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Dari ${allTracks.size} lagu unik di suka, riwayat, & file lokal kamu",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Koraka Music Taste Passport Card (Copy / Share Summary)
        val topGenreLabel = topGenres.firstOrNull()?.key ?: "Pop"
        val topArtistLabel = topArtists.firstOrNull()?.key ?: (followedArtists.firstOrNull()?.name ?: "Artis Pilihan")
        val passportText = buildString {
            appendLine("Paspor Musik Koraka")
            appendLine("• Streak Dengar: $dailyStreakDays hari (${formatDailyStreakBracket(dailyStreakDays)} · ${streakTier.title})")
            appendLine("• Waktu Dengar: $timeHeadline (${allTracks.size} lagu)")
            appendLine("• Genre Favorit: $topGenreLabel")
            appendLine("• Artis Teratas: $topArtistLabel")
        }.trim()
        Surface(
            color = cs.surfaceVariant.copy(alpha = 0.8f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.9.dp, streakTier.colors.last().copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                        KorakaTieredFlame(
                            colors = streakTier.colors,
                            level = streakTier.level,
                            size = 30.dp,
                            animated = true
                        )
                        Column {
                            Text(
                                text = "Paspor Selera Musik",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Streak $dailyStreakDays hari · Top: $topArtistLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = streakTier.colors.last(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(passportText))
                                onShareTastePassport("Salin:${passportText}")
                            },
                            modifier = Modifier.testTag("passport_copy_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Salin Paspor", tint = cs.primary)
                        }
                        IconButton(
                            onClick = { onShareTastePassport(passportText) },
                            modifier = Modifier.testTag("passport_share_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Bagikan Paspor", tint = cs.primary)
                        }
                    }
                }
            }
        }

        // 2x2 Bento Stat Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBentoCard("Lagu Disukai", "${likedTracks.size}", "Tersimpan", Modifier.weight(1f))
            StatBentoCard("Playlist", "${playlists.size}", "Koleksi", Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBentoCard("Riwayat Putar", "${historyTracks.size}", "Terakhir", Modifier.weight(1f))
            StatBentoCard("Artis & File HP", "${followedArtists.size}/${localTracks.size}", "Ikuti / Lokal", Modifier.weight(1f))
        }

        // Top Genres Horizontal Bar Chart
        if (topGenres.isNotEmpty()) {
            val maxGenreCount = topGenres.first().value.coerceAtLeast(1)
            Surface(
                color = cs.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.75.dp, cs.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Genre Teratas",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    topGenres.forEach { (genre, count) ->
                        val ratio = (count.toFloat() / maxGenreCount.toFloat()).coerceIn(0.08f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$count lagu",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = cs.primary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(cs.background.copy(alpha = 0.7f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(cs.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top Artists Ranked List
        if (topArtists.isNotEmpty()) {
            Surface(
                color = cs.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.75.dp, cs.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Artis Teratas",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    topArtists.forEachIndexed { idx, (artist, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == 0) cs.primary else cs.background),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                    color = if (idx == 0) cs.onPrimary else cs.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurface,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${count}x",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = cs.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Audio Source Breakdown
        if (sourceBreakdown.isNotEmpty()) {
            Surface(
                color = cs.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.75.dp, cs.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sumber Audio",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    sourceBreakdown.forEach { (source, count, ratio) ->
                        val pct = (ratio * 100f).toInt()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(source, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                                Text(
                                    text = "$pct% ($count)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(cs.background.copy(alpha = 0.7f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceIn(0.05f, 1f))
                                        .height(7.dp)
                                        .clip(CircleShape)
                                        .background(cs.secondary)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (allTracks.isEmpty()) {
            EmptyLibraryNote("Mulai putar atau sukai beberapa lagu untuk melihat statistik musik lengkapmu di sini.")
        }
    }
}

@Composable
private fun StatBentoCard(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant.copy(alpha = 0.72f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, cs.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMono),
                color = cs.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = cs.primary
            )
        }
    }
}

