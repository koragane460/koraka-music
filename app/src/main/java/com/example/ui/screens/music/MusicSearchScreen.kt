package com.example.ui.screens.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.data.model.SearchFilter
import com.example.data.model.UiState
import com.example.ui.components.ArtistCircleCard
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.KorakaEditorialGenreCard
import com.example.ui.components.KorakaFullBleedHeroHeader
import com.example.ui.components.TrackRowItem
import com.example.ui.components.TrackSquareCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaHasWallpaper
import com.example.ui.theme.LocalKorakaStrings

private data class EditorialGenre(
    val code: String,
    val title: String,
    val query: String,
    val swatch: Color,
    val vibe: String
)

private val searchGenres = listOf(
    EditorialGenre("01", "Pop", "Pop", Color(0xFF4F8E6E), "Mainstream & Hits"),
    EditorialGenre("02", "Hip-Hop", "Hip Hop", Color(0xFF9C935B), "Beat & Flow"),
    EditorialGenre("03", "Indie", "Indie", Color(0xFF5A80A8), "Alternatif & Hangat"),
    EditorialGenre("04", "Lo-Fi", "Lo-Fi", Color(0xFFB08A54), "Santai & Fokus"),
    EditorialGenre("05", "R&B / Soul", "RnB", Color(0xFFB56666), "Groove & Soul"),
    EditorialGenre("06", "Rock", "Rock", Color(0xFF7B8C99), "Gitar & Energi"),
    EditorialGenre("07", "Jazz", "Jazz", Color(0xFF836EA8), "Midnight & Akustik"),
    EditorialGenre("08", "Acoustic", "Acoustic", Color(0xFF5E9475), "Intim & Alami"),
    EditorialGenre("09", "Electronic", "Electronic", Color(0xFF4B899E), "Synth & Club"),
    EditorialGenre("10", "K-Pop", "K-Pop", Color(0xFFA66F98), "Seoul & Dance"),
    EditorialGenre("11", "J-Pop", "J-Pop", Color(0xFF5C7FA6), "Tokyo & Melodi"),
    EditorialGenre("12", "Classical", "Classical", Color(0xFF8E8779), "Orkestra & Piano")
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
    trendingTracks: List<MusicTrack> = emptyList(),
    showSourceBadges: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val hasWallpaper = LocalKorakaHasWallpaper.current
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (hasWallpaper) Color.Transparent else cs.background),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (query.isBlank()) {
            KorakaFullBleedHeroHeader(
                imageRes = R.drawable.img_header_search,
                eyebrow = "KORAKA DISCOVER",
                title = strings.searchHeroTitle,
                subtitle = strings.searchHeroSubtitle,
                height = 148.dp
            )
        }

        Column(
            modifier = Modifier
                .then(if (query.isNotBlank()) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 16.dp)
                .padding(top = if (query.isBlank()) 0.dp else 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (query.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.searchHeroTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.searchResultsTopNote,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = cs.primary
                    )
                }
            }

            // Modern Floating Pill Search Bar
            Surface(
                color = cs.surfaceVariant.copy(alpha = if (isFocused) 1f else 0.88f),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(
                    width = if (isFocused) 1.4.dp else 0.9.dp,
                    brush = if (isFocused) {
                        Brush.horizontalGradient(listOf(cs.primary, cs.primary.copy(alpha = 0.55f)))
                    } else {
                        Brush.horizontalGradient(listOf(cs.outlineVariant, cs.outlineVariant))
                    }
                ),
                shadowElevation = if (isFocused) 4.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (isFocused) cs.primary else cs.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = strings.actionSearch,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = cs.onSurface,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(cs.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onRetry() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isFocused = it.isFocused }
                                .testTag("search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = strings.actionClear,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Sleek Segmented Filter Pills
            if (query.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SearchFilter.entries.forEach { filter ->
                        val active = filter == activeFilter
                        val label = when (filter) {
                            SearchFilter.SONGS -> strings.searchSongs
                            SearchFilter.ALBUMS -> strings.searchAlbums
                            SearchFilter.ARTISTS -> strings.searchArtists
                        }
                        Surface(
                            color = if (active) cs.primary else cs.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(
                                0.8.dp,
                                if (active) cs.primary else cs.outlineVariant.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onFilterChange(filter) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 184.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (query.isBlank()) {
                // Recent Search Chips right near the top if user searched before
                if (recentSearches.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.searchRecent,
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                recentSearches.take(6).forEach { term ->
                                    Surface(
                                        color = cs.surfaceVariant.copy(alpha = 0.8f),
                                        shape = RoundedCornerShape(20.dp),
                                        border = BorderStroke(0.75.dp, cs.outlineVariant),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onQuickSearch(term) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.History,
                                                contentDescription = null,
                                                tint = cs.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = term,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = cs.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Trending Full Songs Preview Shelf
                if (trendingTracks.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = strings.searchTrendingNow,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                itemsIndexed(trendingTracks.take(10), key = { i, t -> "trend_${i}_${t.id}" }) { _, track ->
                                    TrackSquareCard(
                                        track = track,
                                        isCurrent = playerState.currentTrack?.id == track.id,
                                        isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                                        onClick = { onPlayTrack(track, trendingTracks) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Editorial Genre Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.searchExploreGenre,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.searchExploreGenreSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                items(searchGenres.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { genre ->
                            KorakaEditorialGenreCard(
                                code = genre.code,
                                title = genre.title,
                                vibeTag = genre.vibe,
                                accent = genre.swatch,
                                usePlayBadge = false,
                                onClick = {
                                    onOpenGenre(genre.title, strings.searchExploreGenreSub, genre.query)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Subtle optional existing AI shortcut
                item {
                    Surface(
                        color = cs.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, cs.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAiCurator)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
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
            } else {
                when (activeFilter) {
                    SearchFilter.SONGS -> when (songResults) {
                        is UiState.Loading -> item { SearchLoadingSkeleton() }
                        is UiState.Error -> item { ErrorStateBanner(songResults.message, onRetry) }
                        is UiState.Success -> {
                            val list = songResults.data
                            if (list.isEmpty()) {
                                item {
                                    SearchEmptyState(query = query)
                                }
                            } else {
                                val topTrack = list.first()
                                val restTracks = list.drop(1)

                                // Prominent #1 Top Result Hero Card (e.g. Magnolia right at the top!)
                                item(key = "top_result_${topTrack.id}") {
                                    TopResultHeroCard(
                                        track = topTrack,
                                        isCurrent = playerState.currentTrack?.id == topTrack.id,
                                        isPlaying = playerState.isPlaying && playerState.currentTrack?.id == topTrack.id,
                                        onPlayClick = { onPlayTrack(topTrack, list) }
                                    )
                                }

                                if (restTracks.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = strings.searchResultsTopNote,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cs.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    itemsIndexed(restTracks, key = { i, t -> "sr_${i}_${t.id}" }) { _, track ->
                                        TrackRowItem(
                                            track = track,
                                            isCurrent = playerState.currentTrack?.id == track.id,
                                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                                            isLiked = track.id in likedIds,
                                            showSourceBadge = showSourceBadges,
                                            compact = compactRows,
                                            onClick = { onPlayTrack(track, list) },
                                            onLikeClick = { onLikeTrack(track) },
                                            onAddClick = { onAddToPlaylist(track) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SearchFilter.ALBUMS -> when (albumResults) {
                        is UiState.Loading -> item { SearchLoadingSkeleton() }
                        is UiState.Error -> item { ErrorStateBanner(albumResults.message, onRetry) }
                        is UiState.Success -> {
                            if (albumResults.data.isEmpty()) {
                                item { SearchEmptyState(query = query) }
                            } else {
                                itemsIndexed(albumResults.data, key = { i, a -> "alb_${i}_${a.id}" }) { _, album ->
                                    Surface(
                                        color = cs.surfaceVariant.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onAlbumClick(album) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = album.artworkUrl,
                                                contentDescription = album.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    album.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = cs.onSurface,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    album.artist,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = cs.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SearchFilter.ARTISTS -> when (artistResults) {
                        is UiState.Loading -> item { SearchLoadingSkeleton() }
                        is UiState.Error -> item { ErrorStateBanner(artistResults.message, onRetry) }
                        is UiState.Success -> {
                            if (artistResults.data.isEmpty()) {
                                item { SearchEmptyState(query = query) }
                            } else {
                                item {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
    }
}

@Composable
private fun TopResultHeroCard(
    track: MusicTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(cs.primary.copy(alpha = 0.65f), cs.outlineVariant)
            )
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onPlayClick)
            .testTag("search_top_result_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            cs.primary.copy(alpha = 0.16f),
                            cs.surfaceVariant
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = cs.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = LocalKorakaStrings.current.homeSpotlight.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            ),
                            color = cs.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = cs.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.6.dp, cs.outlineVariant)
                    ) {
                        Text(
                            text = if (track.youtubeVideoId != null) "YOUTUBE FULL" else "${track.sourceLabel.uppercase()} FULL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp
                            ),
                            color = cs.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = track.artworkUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(0.8.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCurrent) cs.primary else cs.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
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
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(cs.primary)
                            .testTag("search_top_play_btn")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = LocalKorakaStrings.current.actionPlay,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchEmptyState(query: String) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 44.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = cs.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(38.dp)
        )
        Text(
            text = "\"$query\"",
            style = MaterialTheme.typography.titleMedium,
            color = cs.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = strings.friendsSearchEmpty,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant
        )
    }
}

@Composable
private fun SearchLoadingSkeleton() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 2.5.dp)
    }
}
