package com.example.ui.screens.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.data.model.SearchFilter
import com.example.data.model.UiState
import com.example.ui.components.ArtistCircleCard
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings

private data class EditorialGenre(
    val code: String,
    val title: String,
    val query: String,
    val swatch: Color
)

private val searchGenres = listOf(
    EditorialGenre("01", "Pop", "Pop", Color(0xFF4F6B5D)),
    EditorialGenre("02", "Indie", "Indie", Color(0xFF526273)),
    EditorialGenre("03", "Lo-Fi", "Lo-Fi", Color(0xFF6B5E4C)),
    EditorialGenre("04", "Jazz", "Jazz", Color(0xFF5B5568)),
    EditorialGenre("05", "R&B / Soul", "RnB", Color(0xFF6B4F4F)),
    EditorialGenre("06", "Rock", "Rock", Color(0xFF49545C)),
    EditorialGenre("07", "Hip-Hop", "Hip Hop", Color(0xFF5D5A47)),
    EditorialGenre("08", "Acoustic", "Acoustic", Color(0xFF53665A)),
    EditorialGenre("09", "Electronic", "Electronic", Color(0xFF485A6B)),
    EditorialGenre("10", "K-Pop", "K-Pop", Color(0xFF645460)),
    EditorialGenre("11", "J-Pop", "J-Pop", Color(0xFF4F5D6B)),
    EditorialGenre("12", "Classical", "Classical", Color(0xFF5E5A53))
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicSearchScreen(
    query: String,
    activeFilter: SearchFilter,
    recentSearches: List<String>,
    songResults: UiState<List<MusicTrack>>,
    albumResults: UiState<List<MusicAlbum>>,
    artistResults: UiState<List<MusicArtist>>,
    likedIds: Set<String>,
    playerState: PlayerState,
    compactRows: Boolean = false,
    onQueryChange: (String) -> Unit,
    onQuickSearch: (String) -> Unit,
    onOpenGenre: (title: String, subtitle: String, query: String) -> Unit,
    onOpenAiCurator: () -> Unit,
    onFilterChange: (SearchFilter) -> Unit,
    onRetry: () -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onLikeTrack: (MusicTrack) -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onAlbumClick: (MusicAlbum) -> Unit,
    onArtistClick: (MusicArtist) -> Unit,
    showSourceBadges: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = strings.navSearch,
                style = MaterialTheme.typography.headlineMedium,
                color = cs.onBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = strings.actionSearch,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.onSurfaceVariant)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = strings.actionClear, tint = cs.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onRetry() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cs.surfaceVariant,
                    unfocusedContainerColor = cs.surfaceVariant,
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )

            if (query.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SearchFilter.entries.forEach { filter ->
                        val active = filter == activeFilter
                        val label = when (filter) {
                            SearchFilter.SONGS -> strings.searchSongs
                            SearchFilter.ALBUMS -> strings.searchAlbums
                            SearchFilter.ARTISTS -> strings.searchArtists
                        }
                        Surface(
                            color = if (active) cs.primary else cs.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.75.dp, if (active) cs.primary else cs.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onFilterChange(filter) }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) cs.onPrimary else cs.onSurface,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 176.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (query.isBlank()) {
                // Genre & Collections Boxes right near the top
                item {
                    Text(
                        text = strings.searchExploreGenre,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strings.searchExploreGenreSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }

                items(searchGenres.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { genre ->
                            Surface(
                                color = cs.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.75.dp, cs.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onOpenGenre(genre.title, strings.searchExploreGenreSub, genre.query)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(genre.swatch)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = genre.code,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                            color = cs.onSurfaceVariant
                                        )
                                        Text(
                                            text = genre.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cs.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // AI Discovery Shortcut
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = cs.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.85.dp, cs.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenAiCurator)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cs.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.searchAiTitle, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold)
                                Text(strings.searchAiSub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant)
                        }
                    }
                }

                if (recentSearches.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.searchRecent,
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentSearches.forEach { term ->
                                Surface(
                                    color = cs.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.75.dp, cs.outlineVariant),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onQuickSearch(term) }
                                ) {
                                    Text(
                                        text = term,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cs.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                when (activeFilter) {
                    SearchFilter.SONGS -> when (songResults) {
                        is UiState.Loading -> item { LoadingRow() }
                        is UiState.Error -> item { ErrorStateBanner(songResults.message, onRetry) }
                        is UiState.Success -> items(songResults.data, key = { it.id }) { track ->
                            TrackRowItem(
                                track = track,
                                isCurrent = playerState.currentTrack?.id == track.id,
                                isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                                isLiked = track.id in likedIds,
                                showSourceBadge = showSourceBadges,
                                compact = compactRows,
                                onClick = { onPlayTrack(track, songResults.data) },
                                onLikeClick = { onLikeTrack(track) },
                                onAddClick = { onAddToPlaylist(track) }
                            )
                        }
                    }
                    SearchFilter.ALBUMS -> when (albumResults) {
                        is UiState.Loading -> item { LoadingRow() }
                        is UiState.Error -> item { ErrorStateBanner(albumResults.message, onRetry) }
                        is UiState.Success -> items(albumResults.data, key = { it.id }) { album ->
                            Surface(
                                color = cs.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.75.dp, cs.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onAlbumClick(album) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = album.artworkUrl,
                                        contentDescription = album.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(album.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(album.artist, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    SearchFilter.ARTISTS -> when (artistResults) {
                        is UiState.Loading -> item { LoadingRow() }
                        is UiState.Error -> item { ErrorStateBanner(artistResults.message, onRetry) }
                        is UiState.Success -> item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                artistResults.data.forEach { artist ->
                                    ArtistCircleCard(artist = artist, onClick = { onArtistClick(artist) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingRow() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
    }
}
