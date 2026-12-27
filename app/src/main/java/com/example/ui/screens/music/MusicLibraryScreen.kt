package com.example.ui.screens.music

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MusicArtist
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings

private enum class LibraryTab {
    LIKED, PLAYLISTS, LOCAL, HISTORY, ARTISTS, STATS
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
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current

    var activeTab by remember { mutableStateOf(LibraryTab.LIKED) }
    var sortAlpha by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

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
            .background(cs.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 176.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Editorial Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.libTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = cs.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${likedTracks.size} ${strings.songsUnit} · ${playlists.size} ${strings.libPlaylists.lowercase()} · ${followedArtists.size} ${strings.libArtists.lowercase()}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = cs.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showCreatePlaylistDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.85.dp, cs.outlineVariant),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.libNewPlaylist, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { displayedLiked.firstOrNull()?.let { onPlayTrack(it, displayedLiked) } },
                            enabled = displayedLiked.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.actionPlayAll, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onShuffleFavorites,
                            enabled = displayedLiked.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.85.dp, cs.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.actionShuffle, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
                    items(displayedLiked, key = { "lib_like_${it.id}" }) { track ->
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

            LibraryTab.PLAYLISTS -> {
                if (playlists.isEmpty()) {
                    item { EmptyLibraryNote(strings.libEmptyPlaylists) }
                } else {
                    items(playlists, key = { "lib_pl_${it.id}" }) { pl ->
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
                    items(localTracks, key = { "lib_loc_${it.id}" }) { track ->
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
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onClearHistory) {
                                Text(strings.actionClear, color = cs.primary)
                            }
                        }
                    }
                    items(historyTracks, key = { "lib_his_${it.id}" }) { track ->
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
                    items(followedArtists, key = { "lib_art_${it.id}" }) { artist ->
                        Surface(
                            color = cs.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.75.dp, cs.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onArtistClick(artist) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = artist.pictureUrl,
                                    contentDescription = artist.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artist.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold)
                                    Text("${artist.albumCount} ${strings.albumsUnit}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                                TextButton(onClick = { onUnfollowArtist(artist) }) {
                                    Text(strings.actionUnfollow, color = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            LibraryTab.STATS -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatLine(strings.libLikedSongs, "${likedTracks.size}")
                        StatLine(strings.libPlaylists, "${playlists.size}")
                        StatLine(strings.libArtists, "${followedArtists.size}")
                        StatLine(strings.libHistory, "${historyTracks.size}")
                        StatLine(strings.libLocal, "${localTracks.size}")
                    }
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
