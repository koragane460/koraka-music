package com.example.ui.screens.music

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.KorakaCardSurface
import com.example.ui.theme.KorakaCoral
import com.example.ui.theme.KorakaCyan
import com.example.ui.theme.KorakaElevatedSurface
import com.example.ui.theme.KorakaEmerald
import com.example.ui.theme.KorakaGold
import com.example.ui.theme.KorakaObsidian
import com.example.ui.theme.KorakaOutline
import com.example.ui.theme.KorakaTextMuted
import com.example.ui.theme.KorakaTextPrimary
import com.example.ui.theme.KorakaTextSecondary
import com.example.ui.viewmodel.CollectionDetailState
import java.util.Locale

@Composable
fun CollectionDetailScreen(
    detail: CollectionDetailState,
    likedIds: Set<String>,
    playerState: PlayerState,
    isArtistFollowed: Boolean = false,
    showArtistStories: Boolean = true,
    onToggleFollowArtist: (MusicArtist) -> Unit = {},
    onAlbumClick: (MusicAlbum) -> Unit = {},
    onBack: () -> Unit,
    onPlayTrack: (MusicTrack, List<MusicTrack>) -> Unit,
    onLikeTrack: (MusicTrack) -> Unit,
    onAddToPlaylist: (MusicTrack) -> Unit,
    onRemoveFromPlaylist: ((Long, String) -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val strings = com.example.ui.theme.LocalKorakaStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rich Glass Hero Card
            item {
                if (detail.isArtist) {
                    ArtistHeroHeader(
                        detail = detail,
                        isFollowed = isArtistFollowed,
                        onToggleFollow = { detail.artist?.let(onToggleFollowArtist) },
                        onPlayAll = {
                            if (detail.tracks.isNotEmpty()) {
                                onPlayTrack(detail.tracks.first(), detail.tracks)
                            }
                        },
                        onShuffleAll = {
                            if (detail.tracks.isNotEmpty()) {
                                val shuffled = detail.tracks.shuffled()
                                onPlayTrack(shuffled.first(), shuffled)
                            }
                        }
                    )
                } else {
                    StandardCollectionHero(
                        detail = detail,
                        onPlayAll = {
                            if (detail.tracks.isNotEmpty()) {
                                onPlayTrack(detail.tracks.first(), detail.tracks)
                            }
                        }
                    )
                }
            }

            // Artist Story / Highlights strip built from real top releases & albums
            if (detail.isArtist && showArtistStories && (detail.tracks.isNotEmpty() || detail.albums.isNotEmpty())) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = strings.artistHighlights,
                            subtitle = strings.artistTopSongs
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(detail.tracks.take(6), key = { i, t -> "story_t_${i}_${t.id}" }) { _, track ->
                                StoryHighlightRing(
                                    imageUrl = track.artworkUrl,
                                    label = track.title,
                                    isLive = playerState.currentTrack?.id == track.id && playerState.isPlaying,
                                    onClick = { onPlayTrack(track, detail.tracks) }
                                )
                            }
                            itemsIndexed(detail.albums.take(4), key = { i, a -> "story_a_${i}_${a.id}" }) { _, album ->
                                StoryHighlightRing(
                                    imageUrl = album.artworkUrl,
                                    label = album.title,
                                    isLive = false,
                                    accentColors = listOf(KorakaGold, KorakaCoral),
                                    onClick = { onAlbumClick(album) }
                                )
                            }
                        }
                    }
                }
            }

            // Artist Albums Shelf
            if (detail.isArtist && detail.albums.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = com.example.ui.theme.LocalKorakaStrings.current.artistAlbums)
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(detail.albums, key = { i, a -> "art_alb_${i}_${a.id}" }) { _, album ->
                                ArtistAlbumCard(album = album, onClick = { onAlbumClick(album) })
                            }
                        }
                    }
                }
            }

            // Real-data About ("Tentang") Section for Artist
            if (detail.isArtist && !detail.isLoading) {
                item {
                    ArtistAboutCard(detail = detail)
                }
            }

            // Tracks Section Header
            if (detail.isArtist && detail.tracks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = strings.artistTopSongs,
                        subtitle = "${detail.tracks.size} ${strings.songsUnit}"
                    )
                }
            }

            if (detail.isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator(color = KorakaCoral) }
                }
            } else {
                itemsIndexed(detail.tracks, key = { i, t -> "cd_${i}_${t.id}" }) { idx, track ->
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TrackRowItem(
                            track = track,
                            rank = idx + 1,
                            isCurrent = playerState.currentTrack?.id == track.id,
                            isPlaying = playerState.isPlaying,
                            isLiked = track.id in likedIds,
                            onClick = { onPlayTrack(track, detail.tracks) },
                            onLikeClick = { onLikeTrack(track) },
                            onAddClick = if (detail.playlistId == null) {
                                { onAddToPlaylist(track) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                        if (detail.playlistId != null && onRemoveFromPlaylist != null) {
                            IconButton(
                                onClick = { onRemoveFromPlaylist(detail.playlistId, track.id) }
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus dari playlist",
                                    tint = KorakaTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(12.dp)
                .background(KorakaCardSurface.copy(alpha = 0.78f), CircleShape)
                .border(0.8.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                .align(Alignment.TopStart)
                .testTag("collection_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.actionBack,
                tint = KorakaTextPrimary
            )
        }
    }
}

@Composable
private fun ArtistHeroHeader(
    detail: CollectionDetailState,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(430.dp)
            .background(KorakaObsidian)
    ) {
        // Sharp full-bleed artist portrait framed at TopCenter (no muddy blur!)
        if (detail.imageUrl.isNotBlank()) {
            AsyncImage(
                model = detail.imageUrl,
                contentDescription = detail.title,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(KorakaCoral.copy(alpha = 0.45f), KorakaObsidian, KorakaCyan.copy(alpha = 0.3f))
                        )
                    )
            )
        }

        // Top subtle scrim for crisp back & verified badge legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0f to KorakaObsidian.copy(alpha = 0.62f),
                        1f to Color.Transparent
                    )
                )
        )

        // Cinematic bottom gradient fading cleanly into KorakaObsidian
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.42f to KorakaObsidian.copy(alpha = 0.62f),
                        0.76f to KorakaObsidian.copy(alpha = 0.92f),
                        1f to KorakaObsidian
                    )
                )
        )

        // Subtle hairline divider at bottom of portrait hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.75.dp)
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.14f))
        )

        // Bold Magazine-Cover Identity & Actions anchored straight onto the portrait fade (no floating corner badge!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val strings = com.example.ui.theme.LocalKorakaStrings.current
            val verifiedInlineId = "verified_badge"
            val annotatedArtistTitle = buildAnnotatedString {
                append(detail.title)
                append(" ")
                appendInlineContent(verifiedInlineId, "[verified]")
            }
            val inlineContent = mapOf(
                verifiedInlineId to InlineTextContent(
                    Placeholder(
                        width = 28.sp,
                        height = 28.sp,
                        placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = strings.artistVerified,
                        tint = Color(0xFF1D9BF0),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                    )
                }
            )
            Text(
                text = annotatedArtistTitle,
                inlineContent = inlineContent,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            // Crisp inline stat strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${formatFollowerCount(detail.fanCount)} ${strings.artistFollowers}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold
                )
                if (detail.albumCount > 0) {
                    Text("·", color = Color.White.copy(alpha = 0.45f))
                    Text(
                        text = "${detail.albumCount} ${strings.albumsUnit}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                if (detail.tracks.isNotEmpty()) {
                    Text("·", color = Color.White.copy(alpha = 0.45f))
                    Text(
                        text = "${detail.tracks.size} ${strings.songsUnit}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.actionPlay, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }

                Surface(
                    color = if (isFollowed) KorakaEmerald.copy(alpha = 0.2f) else KorakaObsidian.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(50.dp)
                        .border(
                            1.1.dp,
                            if (isFollowed) KorakaEmerald else Color.White.copy(alpha = 0.42f),
                            RoundedCornerShape(16.dp)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onToggleFollow)
                        .testTag("artist_follow_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isFollowed) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = if (isFollowed) KorakaEmerald else Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFollowed) strings.actionFollowing else strings.actionFollow,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isFollowed) KorakaEmerald else Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onShuffleAll,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(KorakaObsidian.copy(alpha = 0.72f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                ) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Acak lagu artis",
                        tint = KorakaCyan,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StandardCollectionHero(
    detail: CollectionDetailState,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit = onPlayAll
) {
    val cs = MaterialTheme.colorScheme
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
    ) {
        if (detail.imageUrl.isNotBlank()) {
            AsyncImage(
                model = detail.imageUrl,
                contentDescription = detail.title,
                contentScale = ContentScale.Crop,
                alpha = 0.58f,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(22.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to KorakaObsidian.copy(alpha = 0.35f),
                        0.65f to KorakaObsidian.copy(alpha = 0.80f),
                        1f to cs.background
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(KorakaElevatedSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                ) {
                    if (detail.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = detail.imageUrl,
                            contentDescription = detail.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Rounded.Album,
                            contentDescription = null,
                            tint = KorakaCyan,
                            modifier = Modifier.align(Alignment.Center).size(44.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = KorakaTextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = detail.subtitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = KorakaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (detail.metaLine.isNotBlank()) {
                        Text(
                            text = detail.metaLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
            if (detail.tracks.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlayAll,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cs.primary,
                            contentColor = cs.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.actionPlayAll, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Surface(
                        color = KorakaObsidian.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.25f)),
                        onClick = onShuffleAll,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.actionShuffle, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryHighlightRing(
    imageUrl: String,
    label: String,
    isLive: Boolean,
    accentColors: List<Color> = listOf(KorakaCoral, KorakaCyan),
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(78.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(if (isLive) listOf(KorakaEmerald, KorakaCyan, KorakaEmerald) else accentColors + accentColors.first()))
                .padding(2.5.dp)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(KorakaObsidian)
                    .border(2.dp, KorakaObsidian, CircleShape)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = KorakaTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ArtistAlbumCard(album: MusicAlbum, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = album.artworkUrl,
            contentDescription = album.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(126.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(KorakaElevatedSurface)
                .border(0.8.dp, KorakaOutline, RoundedCornerShape(14.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = album.title,
            style = MaterialTheme.typography.labelLarge,
            color = KorakaTextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (album.trackCount > 0) "${album.trackCount} ${com.example.ui.theme.LocalKorakaStrings.current.songsUnit}" else "Album",
            style = MaterialTheme.typography.labelSmall,
            color = KorakaTextMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun StatBadge(label: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(0.7.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun ArtistAboutCard(detail: CollectionDetailState) {
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    val topGenre = detail.tracks.firstOrNull { it.genre.isNotBlank() }?.genre
    val topTrack = detail.tracks.firstOrNull()?.title
    val summary = buildString {
        append("${detail.title} · ${formatFollowerCount(detail.fanCount)} ${strings.artistFollowers}")
        if (detail.albumCount > 0) append(" · ${detail.albumCount} ${strings.albumsUnit}")
        if (!topGenre.isNullOrBlank()) append(" · $topGenre")
        if (!topTrack.isNullOrBlank()) append(" · \"${topTrack}\"")
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("artist_about_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = strings.artistAbout,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = Color(0xFF1D9BF0),
                    modifier = Modifier.size(18.dp)
                )
            }
            if (detail.isBioLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.artistBiographyLoading,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = detail.artistBio.ifBlank { summary },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AboutStatChip(
                    value = formatFollowerCount(detail.fanCount),
                    label = strings.artistFollowers,
                    accent = KorakaCoral,
                    modifier = Modifier.weight(1f)
                )
                AboutStatChip(
                    value = "${detail.albumCount}",
                    label = strings.albumsUnit.replaceFirstChar { it.uppercase() },
                    accent = KorakaCyan,
                    modifier = Modifier.weight(1f)
                )
                AboutStatChip(
                    value = "${detail.tracks.size}",
                    label = strings.songsUnit.replaceFirstChar { it.uppercase() },
                    accent = KorakaGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AboutStatChip(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

private fun formatFollowerCount(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000f)
    n >= 1_000 -> "${n / 1_000}K"
    else -> "$n"
}
