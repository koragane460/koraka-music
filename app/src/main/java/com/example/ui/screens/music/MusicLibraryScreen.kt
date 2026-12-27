package com.example.ui.screens.music

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MusicArtist
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings

private enum class LibraryDrawer {
    NONE, LIKED, PLAYLISTS, LOCAL, HISTORY, ARTISTS, STATS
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

    var expandedKey by remember { mutableStateOf<String?>(null) }
    var activeView by remember { mutableStateOf(LibraryDrawer.LIKED) }
    var sortAlpha by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportLocalAudio(uris)
            activeView = LibraryDrawer.LOCAL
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Editorial Header + Compact Count Row
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "LIBRARY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 2.sp
                    ),
                    color = cs.primary
                )
                Text(
                    text = strings.libTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${likedTracks.size} suka · ${playlists.size} playlist · ${followedArtists.size} artis · ${localTracks.size} lokal",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = cs.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Wide Horizontal Expandable Action Rows (8 useful rows with sub-buttons!)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Lagu Disukai
                WideExpandableActionRow(
                    icon = Icons.Rounded.Favorite,
                    title = "Lagu Disukai",
                    subtitle = "${likedTracks.size} lagu tersimpan",
                    expanded = expandedKey == "liked",
                    active = activeView == LibraryDrawer.LIKED,
                    onToggle = {
                        expandedKey = if (expandedKey == "liked") null else "liked"
                        activeView = LibraryDrawer.LIKED
                    }
                ) {
                    SubActionChip("Putar Semua", Icons.Rounded.PlayArrow) {
                        displayedLiked.firstOrNull()?.let { onPlayTrack(it, displayedLiked) }
                    }
                    SubActionChip("Putar Acak", Icons.Rounded.Shuffle) { onShuffleFavorites() }
                    SubActionChip(
                        label = if (sortAlpha) "Urut: A–Z" else "Urut: Terbaru",
                        icon = Icons.Rounded.SortByAlpha
                    ) { sortAlpha = !sortAlpha }
                }

                // 2. Playlist Pribadi
                WideExpandableActionRow(
                    icon = Icons.Rounded.QueueMusic,
                    title = "Playlist Pribadi",
                    subtitle = "${playlists.size} koleksi buatan sendiri",
                    expanded = expandedKey == "playlists",
                    active = activeView == LibraryDrawer.PLAYLISTS,
                    onToggle = {
                        expandedKey = if (expandedKey == "playlists") null else "playlists"
                        activeView = LibraryDrawer.PLAYLISTS
                    }
                ) {
                    SubActionChip("Buat Playlist Baru", Icons.Rounded.Add) { showCreatePlaylistDialog = true }
                    SubActionChip("Lihat Semua", Icons.Rounded.ChevronRight) { activeView = LibraryDrawer.PLAYLISTS }
                }

                // 3. File Audio Perangkat
                WideExpandableActionRow(
                    icon = Icons.Rounded.FolderOpen,
                    title = "File Audio HP",
                    subtitle = "${localTracks.size} file lokal diimpor",
                    expanded = expandedKey == "local",
                    active = activeView == LibraryDrawer.LOCAL,
                    onToggle = {
                        expandedKey = if (expandedKey == "local") null else "local"
                        activeView = LibraryDrawer.LOCAL
                    }
                ) {
                    SubActionChip("Impor Audio", Icons.Rounded.Add) {
                        audioPicker.launch(arrayOf("audio/*"))
                    }
                    SubActionChip("Putar Acak", Icons.Rounded.Shuffle) {
                        val s = localTracks.shuffled()
                        s.firstOrNull()?.let { onPlayTrack(it, s) }
                    }
                }

                // 4. Riwayat Putar
                WideExpandableActionRow(
                    icon = Icons.Rounded.History,
                    title = "Riwayat Putar",
                    subtitle = "${historyTracks.size} lagu baru didengar",
                    expanded = expandedKey == "history",
                    active = activeView == LibraryDrawer.HISTORY,
                    onToggle = {
                        expandedKey = if (expandedKey == "history") null else "history"
                        activeView = LibraryDrawer.HISTORY
                    }
                ) {
                    SubActionChip("Putar Ulang", Icons.Rounded.PlayArrow) {
                        historyTracks.firstOrNull()?.let { onPlayTrack(it, historyTracks) }
                    }
                    SubActionChip("Bersihkan", Icons.Rounded.DeleteOutline) { onClearHistory() }
                }

                // 5. Artis Diikuti
                WideExpandableActionRow(
                    icon = Icons.Rounded.Person,
                    title = "Artis Diikuti",
                    subtitle = "${followedArtists.size} profil favorit",
                    expanded = expandedKey == "artists",
                    active = activeView == LibraryDrawer.ARTISTS,
                    onToggle = {
                        expandedKey = if (expandedKey == "artists") null else "artists"
                        activeView = LibraryDrawer.ARTISTS
                    }
                ) {
                    SubActionChip("Lihat Daftar", Icons.Rounded.ChevronRight) { activeView = LibraryDrawer.ARTISTS }
                    SubActionChip("Jelajah Artis", Icons.Rounded.Add) { onExploreClick() }
                }

                // 6. Kurasi AI Gemini
                WideExpandableActionRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Kurasi AI Gemini",
                    subtitle = "Buat rekomendasi dari selera koleksimu",
                    expanded = expandedKey == "ai",
                    active = false,
                    onToggle = {
                        expandedKey = if (expandedKey == "ai") null else "ai"
                    }
                ) {
                    SubActionChip("Buka Kurator AI", Icons.Rounded.AutoAwesome) { onOpenAiCurator() }
                    SubActionChip("Cari Manual", Icons.Rounded.ChevronRight) { onExploreClick() }
                }

                // 7. Poster Studio
                WideExpandableActionRow(
                    icon = Icons.Rounded.AutoFixHigh,
                    title = "Poster Studio",
                    subtitle = "Tata 1–4 kartu lagu di atas foto",
                    expanded = expandedKey == "studio",
                    active = false,
                    onToggle = {
                        expandedKey = if (expandedKey == "studio") null else "studio"
                    }
                ) {
                    SubActionChip("Buka Studio", Icons.Rounded.AutoFixHigh) { onOpenStudio() }
                    SubActionChip("Dari Lagu Aktif", Icons.Rounded.PlayArrow) { onOpenStudio() }
                }

                // 8. Ringkasan Statistik
                WideExpandableActionRow(
                    icon = Icons.Rounded.BarChart,
                    title = "Ringkasan Koleksi",
                    subtitle = "Lihat distribusi musikmu",
                    expanded = expandedKey == "stats",
                    active = activeView == LibraryDrawer.STATS,
                    onToggle = {
                        expandedKey = if (expandedKey == "stats") null else "stats"
                        activeView = LibraryDrawer.STATS
                    }
                ) {
                    SubActionChip("Tampilkan", Icons.Rounded.BarChart) { activeView = LibraryDrawer.STATS }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(
                color = cs.outlineVariant,
                thickness = 0.75.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Dynamic Content Section below the wide expandable rows
        when (activeView) {
            LibraryDrawer.LIKED, LibraryDrawer.NONE -> {
                item {
                    SectionLabel("Lagu Disukai (${displayedLiked.size})")
                }
                if (displayedLiked.isEmpty()) {
                    item { EmptyLibraryNote("Belum ada lagu disukai. Ketuk ikon hati pada lagu mana pun.") }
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

            LibraryDrawer.PLAYLISTS -> {
                item {
                    SectionLabel("Playlist (${playlists.size})")
                }
                if (playlists.isEmpty()) {
                    item { EmptyLibraryNote("Belum ada playlist. Buka baris Playlist Pribadi lalu pilih Buat Playlist Baru.") }
                } else {
                    items(playlists, key = { "lib_pl_${it.id}" }) { pl ->
                        Surface(
                            color = cs.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.75.dp, cs.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenPlaylist(pl) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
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
                                    Text("${pl.trackCount} lagu", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus playlist", tint = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            LibraryDrawer.LOCAL -> {
                item { SectionLabel("File Audio HP (${localTracks.size})") }
                if (localTracks.isEmpty()) {
                    item { EmptyLibraryNote("Belum ada file lokal. Gunakan tombol Impor Audio untuk memilih lagu dari perangkat.") }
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

            LibraryDrawer.HISTORY -> {
                item { SectionLabel("Riwayat Putar (${historyTracks.size})") }
                if (historyTracks.isEmpty()) {
                    item { EmptyLibraryNote("Riwayat putar masih kosong.") }
                } else {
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

            LibraryDrawer.ARTISTS -> {
                item { SectionLabel("Artis Diikuti (${followedArtists.size})") }
                if (followedArtists.isEmpty()) {
                    item { EmptyLibraryNote("Belum ada artis yang diikuti. Buka profil artis lalu ketuk Ikuti.") }
                } else {
                    items(followedArtists, key = { "lib_art_${it.id}" }) { artist ->
                        Surface(
                            color = cs.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.75.dp, cs.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(12.dp))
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
                                    Text("${artist.albumCount} album", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                                TextButton(onClick = { onUnfollowArtist(artist) }) {
                                    Text("Berhenti", color = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            LibraryDrawer.STATS -> {
                item {
                    SectionLabel("Statistik Koleksi")
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatLine("Total Lagu Disukai", "${likedTracks.size}")
                        StatLine("Total Playlist", "${playlists.size}")
                        StatLine("Artis Diikuti", "${followedArtists.size}")
                        StatLine("Riwayat Diputar", "${historyTracks.size}")
                        StatLine("Audio Lokal", "${localTracks.size}")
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
private fun WideExpandableActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    active: Boolean,
    onToggle: () -> Unit,
    subActions: @Composable () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = if (active) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (active || expanded) 1.dp else 0.75.dp,
            color = if (active || expanded) cs.primary.copy(alpha = 0.45f) else cs.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(cs.background)
                        .border(0.7.dp, cs.outlineVariant, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (active || expanded) cs.primary else cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Tutup opsi" else "Lihat opsi",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    HorizontalDivider(color = cs.outlineVariant, thickness = 0.65.dp)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                subActions()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, cs.outlineVariant),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier.height(40.dp)
    ) {
        Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = cs.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun EmptyLibraryNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun StatLine(label: String, value: String) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.75.dp, cs.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = { Text("Playlist Baru", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama playlist") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Deskripsi (opsional)") },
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
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
