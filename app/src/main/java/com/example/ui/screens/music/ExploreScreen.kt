package com.example.ui.screens.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.ArtistCircleCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrackRowItem
import com.example.ui.components.TrackSquareCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaHasWallpaper
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.viewmodel.MusicHomeUiState

private data class ExploreGenreCard(
    val title: String,
    val subtitle: String,
    val query: String,
    val accentBar: Color
)

private val exploreGenres = listOf(
    ExploreGenreCard("Pop Indonesia", "Rilisan lokal & lagu populer", "Pop Indonesia", Color(0xFF4F6B5D)),
    ExploreGenreCard("Indie & Alternatif", "Vokal hangat & gitar bersih", "Indie", Color(0xFF526273)),
    ExploreGenreCard("Lo-Fi Study", "Beat halus untuk fokus kerja", "Lo-Fi", Color(0xFF6B5E4C)),
    ExploreGenreCard("Jazz Lounge", "Klasik & nu-jazz santai", "Jazz", Color(0xFF5B5568)),
    ExploreGenreCard("R&B / Soul", "Groove modern & melodi lembut", "RnB", Color(0xFF6B4F4F)),
    ExploreGenreCard("Electronic", "Ambient synth & tempo malam", "Electronic", Color(0xFF485A6B)),
    ExploreGenreCard("Akustik", "Sesi unplugged & gitar solo", "Acoustic", Color(0xFF53665A)),
    ExploreGenreCard("Rock Klasik", "Anthem gitar lintas era", "Rock", Color(0xFF49545C)),
    ExploreGenreCard("K-Pop", "Rilisan pop Korea teratas", "K-Pop", Color(0xFF645460)),
    ExploreGenreCard("Hip-Hop", "Beat berat & lirik tajam", "Hip Hop", Color(0xFF5D5A47))
)

@Composable
fun ExploreScreen(
    uiState: MusicHomeUiState,
    likedIds: Set<String>,
    playerState: PlayerState,
    compactRows: Boolean = false,
    onOpenGenre: (title: String, subtitle: String, query: String) -> Unit,
    onOpenAiCurator: () -> Unit,
    onPlayMoodMix: (String) -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onLikeTrack: (MusicTrack) -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onArtistClick: (MusicArtist) -> Unit,
    showSourceBadges: Boolean = false,
    onOpenStudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val hasWallpaper = LocalKorakaHasWallpaper.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(if (hasWallpaper) Color.Transparent else cs.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 176.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "EXPLORE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 2.sp
                    ),
                    color = cs.primary
                )
                Text(
                    text = strings.navExplore,
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Genre interaktif, kurasi AI, dan studio poster musik",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Featured Tools Row: AI Curator + Poster Studio
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = cs.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.85.dp, cs.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAiCurator)
                        .testTag("explore_ai_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(cs.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kurasi AI Gemini", style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold)
                            Text("Racik playlist berdasarkan mood, energi & era", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = cs.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, cs.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenStudio)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = cs.primary, modifier = Modifier.size(19.dp))
                            Column {
                                Text("Poster Studio", style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text("Maks 4 kartu lagu", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }

                    Surface(
                        color = cs.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, cs.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val pool = (uiState.globalChart + uiState.regionalChart).shuffled()
                                pool.firstOrNull()?.let { onPlayTrack(it, pool) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(19.dp))
                            Column {
                                Text("Putar Acak", style = MaterialTheme.typography.titleSmall, color = cs.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text("Mix harian cepat", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Interactive Genre Directory
        item {
            SectionHeader(
                title = "Genre & Suasana",
                subtitle = "Ketuk kartu untuk membuka lagu & artis genre tersebut"
            )
        }
        items(exploreGenres.chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { card ->
                    Surface(
                        color = cs.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, cs.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onOpenGenre(card.title, card.subtitle, card.query)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(card.accentBar)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = card.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Artists
        if (uiState.topArtists.isNotEmpty()) {
            item {
                SectionHeader(title = "Artis Pilihan")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.topArtists.take(12), key = { i, a -> "exp_art_${i}_${a.id}" }) { _, artist ->
                        ArtistCircleCard(artist = artist, onClick = { onArtistClick(artist) })
                    }
                }
            }
        }

        // Regional Spotlight Shelf
        if (uiState.regionalChart.isNotEmpty()) {
            item {
                SectionHeader(title = "Sedang Naik Daun")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.regionalChart.take(12), key = { i, t -> "exp_reg_${i}_${t.id}" }) { _, track ->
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

        // Global Top 10
        if (uiState.globalChart.isNotEmpty()) {
            item {
                SectionHeader(title = strings.homeGlobal)
            }
            itemsIndexed(uiState.globalChart.take(10), key = { i, t -> "exp_glob_${i}_${t.id}" }) { idx, track ->
                TrackRowItem(
                    track = track,
                    isCurrent = playerState.currentTrack?.id == track.id,
                    isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                    isLiked = track.id in likedIds,
                    rank = idx + 1,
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
