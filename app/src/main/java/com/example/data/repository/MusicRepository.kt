package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.LikedTrackEntity
import com.example.data.local.ListeningHistoryEntity
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.model.KorakaAudioProviders
import com.example.data.model.LyricLine
import com.example.data.model.LyricSearchHit
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.model.TrackLyrics
import com.example.BuildConfig
import com.example.data.remote.AudiusApiService
import com.example.data.remote.AudiusTrackDto
import com.example.data.remote.DeezerApiService
import com.example.data.remote.DeezerTrackDto
import com.example.data.remote.LrcLibApiService
import com.example.data.remote.LrcLibTrackDto
import com.example.data.remote.LyricsOvhApiService
import com.example.data.remote.LyricsTranslator
import com.example.data.remote.YouTubeDataApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

class MusicRepository(
    private val deezerApi: DeezerApiService,
    private val audiusApi: AudiusApiService,
    private val lrcLibApi: LrcLibApiService,
    private val lyricsOvhApi: LyricsOvhApiService,
    private val youTubeApi: YouTubeDataApiService,
    private val lyricsTranslator: LyricsTranslator,
    private val dao: MusicDao,
    private val okHttpClient: OkHttpClient
) {
    val likedTracksFlow: Flow<List<MusicTrack>> = dao.observeLikedTracks().map { list ->
        list.map { it.toDomain() }
    }

    val historyFlow: Flow<List<MusicTrack>> = dao.observeHistory().map { list ->
        list.map { it.toDomain() }
    }

    val playlistsFlow: Flow<List<MusicPlaylist>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistTracks()
    ) { playlists, allTracks ->
        val grouped = allTracks.groupBy { it.playlistId }
        playlists.map { p ->
            val tracks = grouped[p.id].orEmpty()
            MusicPlaylist(
                id = p.id,
                name = p.name,
                description = p.description,
                coverUrl = p.coverUrl.ifBlank { tracks.firstOrNull()?.artworkUrl.orEmpty() },
                trackCount = tracks.size,
                createdAt = p.createdAt
            )
        }
    }

    fun observePlaylistTracks(playlistId: Long): Flow<List<MusicTrack>> =
        dao.observePlaylistTracks(playlistId).map { list -> list.map { it.toDomain() } }

    suspend fun toggleLike(track: MusicTrack, currentlyLiked: Boolean) {
        if (currentlyLiked) {
            dao.deleteLiked(track.id)
        } else {
            dao.insertLiked(track.toLikedEntity())
        }
    }

    suspend fun upsertLikedFromCloud(tracks: List<MusicTrack>) {
        tracks.forEach { track ->
            dao.insertLiked(track.toLikedEntity())
        }
    }

    suspend fun mergePlaylistsFromCloud(remotePlaylists: List<MusicPlaylist>) {
        val existingNames = dao.observePlaylists().first().map { it.name.lowercase().trim() }.toSet()
        remotePlaylists.forEach { remote ->
            if (remote.name.lowercase().trim() !in existingNames) {
                dao.insertPlaylist(
                    PlaylistEntity(
                        name = remote.name.trim(),
                        description = remote.description.trim(),
                        coverUrl = remote.coverUrl,
                        createdAt = remote.createdAt
                    )
                )
            }
        }
    }

    suspend fun recordPlay(track: MusicTrack) {
        dao.upsertHistory(track.toHistoryEntity())
    }

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun createPlaylist(name: String, description: String = ""): Long {
        return dao.insertPlaylist(
            PlaylistEntity(name = name.trim(), description = description.trim())
        )
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deleteAllTracksFromPlaylist(playlistId)
        dao.deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, track: MusicTrack) {
        dao.insertTrackIntoPlaylist(
            PlaylistTrackEntity(
                playlistId = playlistId,
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                album = track.album,
                artworkUrl = track.artworkUrl,
                previewUrl = track.previewUrl,
                durationMs = track.durationMs,
                genre = track.genre,
                releaseDate = track.releaseDate,
                appleMusicUrl = null,
                ytMusicSearchUrl = track.ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(track.title, track.artist) },
                sourceLabel = track.sourceLabel
            )
        )
        if (track.artworkUrl.isNotBlank()) {
            dao.setPlaylistCoverIfEmpty(playlistId, track.artworkUrl)
        }
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    /**
     * Fetches REAL full-duration tracks from Audius (free, legal, no API key required).
     */
    suspend fun fetchAudiusTrending(genre: String? = null): Result<List<MusicTrack>> = runCatching {
        audiusApi.getTrendingTracks(genre = genre, limit = 20).data
            .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 35 }
            .map { it.toDomain() }
    }

    suspend fun searchAudiusTracks(query: String): Result<List<MusicTrack>> = runCatching {
        audiusApi.searchTracks(query = query, limit = 25).data
            .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 30 }
            .map { it.toDomain() }
    }

    /**
     * Reads user-selected local audio files (MP3/M4A/FLAC/WAV) via zero-permission Document Picker.
     */
    suspend fun resolveLocalAudioTracks(context: Context, uris: List<Uri>): List<MusicTrack> =
        withContext(Dispatchers.IO) {
            uris.mapNotNull { uri ->
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    var title: String? = null
                    var artist: String? = null
                    var album: String? = null
                    var durationMs = 0L
                    try {
                        retriever.setDataSource(context, uri)
                        title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                        artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                        album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                        durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                            ?.toLongOrNull() ?: 0L
                    } catch (_: Exception) {
                        // Fall back to display name
                    } finally {
                        runCatching { retriever.release() }
                    }

                    val fallbackName = queryDisplayName(context, uri)
                        .substringBeforeLast(".")
                        .replace("_", " ")
                        .ifBlank { "Audio Lokal" }

                    val finalTitle = title?.takeIf { it.isNotBlank() } ?: fallbackName
                    val finalArtist = artist?.takeIf { it.isNotBlank() } ?: "File Perangkat"

                    MusicTrack(
                        id = "local_${uri.toString().hashCode()}",
                        title = finalTitle,
                        artist = finalArtist,
                        album = album.orEmpty(),
                        artworkUrl = "",
                        previewUrl = uri.toString(),
                        durationMs = durationMs,
                        genre = "Lokal",
                        appleMusicUrl = null,
                        ytMusicSearchUrl = buildYtMusicSearchUrl(finalTitle, finalArtist),
                        sourceLabel = "File HP",
                        isFullTrack = true
                    )
                }.getOrNull()
            }
        }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (c.moveToFirst() && idx >= 0) c.getString(idx) else ""
            }.orEmpty()
        }.getOrDefault("")
    }

    suspend fun fetchRegionalTrendingTracks(query: String = "lagu indonesia hits"): Result<List<MusicTrack>> = runCatching {
        val ytTracks = if (isYouTubeApiConfigured()) {
            searchYouTubeFullTracks(query = "$query trending official", limit = 12)
        } else emptyList()
        val deezerTracks = runCatching {
            deezerApi.searchTracks(query = query, limit = 18).data.map { it.toDomain() }
        }.getOrDefault(emptyList())
        val audiusTracks = if (ytTracks.size + deezerTracks.size < 8) {
            runCatching {
                audiusApi.searchTracks(query = query, limit = 12).data
                    .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 45 }
                    .filterNot { KorakaAudioProviders.isUnwantedSearchDerivative(it.title.orEmpty(), it.user?.name.orEmpty(), query) }
                    .map { it.toDomain() }
            }.getOrDefault(emptyList())
        } else emptyList()
        val merged = (ytTracks + deezerTracks + audiusTracks)
            .distinctBy { "${cleanSongTitle(it.title).lowercase()}_${cleanArtistName(it.artist).lowercase()}" }
            .take(24)
        enrichTracksWithOfficialMetadata(merged, maxLookups = 12)
    }

    suspend fun fetchDeezerGlobalChart(): Result<List<MusicTrack>> = runCatching {
        val ytTracks = if (isYouTubeApiConfigured()) {
            searchYouTubeFullTracks(query = "global top hits music official audio 2025", limit = 12)
        } else emptyList()
        val deezerTracks = runCatching {
            deezerApi.getGlobalChart(limit = 22).tracks?.data.orEmpty().map { it.toDomain() }
        }.getOrDefault(emptyList())
        val audiusTracks = if (ytTracks.size + deezerTracks.size < 12) {
            runCatching {
                audiusApi.getTrendingTracks(genre = null, limit = 16).data
                    .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 45 }
                    .map { it.toDomain() }
            }.getOrDefault(emptyList())
        } else emptyList()
        val merged = (ytTracks + deezerTracks + audiusTracks)
            .distinctBy { "${cleanSongTitle(it.title).lowercase()}_${cleanArtistName(it.artist).lowercase()}" }
            .take(26)
        enrichTracksWithOfficialMetadata(merged, maxLookups = 12)
    }

    suspend fun fetchDeezerTopArtists(): Result<List<MusicArtist>> = runCatching {
        val resp = deezerApi.getGlobalChart(limit = 15)
        resp.artists?.data.orEmpty().map {
            MusicArtist(
                id = it.id.toString(),
                name = it.name,
                pictureUrl = it.pictureBig ?: it.pictureMedium.orEmpty(),
                fanCount = it.nbFan,
                albumCount = it.nbAlbum,
                sourceLabel = "Koraka"
            )
        }
    }

    suspend fun fetchGenreTracks(term: String): Result<List<MusicTrack>> = runCatching {
        val ytMatches = if (isYouTubeApiConfigured()) {
            searchYouTubeFullTracks(query = "$term popular hits official audio", limit = 12)
        } else emptyList()
        val deezerMatches = runCatching {
            deezerApi.searchTracks(query = term, limit = 20).data.map { it.toDomain() }
        }.getOrDefault(emptyList())
        val audiusMatches = runCatching {
            audiusApi.searchTracks(query = term, limit = 14).data
                .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 45 }
                .map { it.toDomain() }
        }.getOrDefault(emptyList())
        (ytMatches + audiusMatches + deezerMatches)
            .distinctBy { "${cleanSongTitle(it.title).lowercase()}_${cleanArtistName(it.artist).lowercase()}" }
            .take(28)
    }

    suspend fun searchSongs(query: String): Result<List<MusicTrack>> = runCatching {
        val cleanQuery = query.trim()
        val ytMatches = if (isYouTubeApiConfigured()) {
            searchYouTubeFullTracks(query = cleanQuery, limit = 14)
        } else emptyList()
        // Restore Deezer catalog so NO songs ever disappear, while keeping YT/Audius full tracks ranked first
        val deezerMatches = runCatching {
            deezerApi.searchTracks(query = cleanQuery, limit = 22).data.map { it.toDomain() }
        }.getOrDefault(emptyList())
        val audiusMatches = if (ytMatches.size + deezerMatches.size < 8) {
            runCatching {
                audiusApi.searchTracks(query = cleanQuery, limit = 10).data
                    .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 45 }
                    .filterNot {
                        KorakaAudioProviders.isUnwantedSearchDerivative(
                            it.title.orEmpty(),
                            (it.user?.name ?: it.user?.handle).orEmpty(),
                            cleanQuery
                        )
                    }
                    .map { it.toDomain() }
            }.getOrDefault(emptyList())
        } else emptyList()

        val qLower = cleanQuery.lowercase()
        val ranked = (ytMatches + deezerMatches + audiusMatches)
            .filterNot {
                KorakaAudioProviders.isUnwantedSearchDerivative(it.title, it.artist, cleanQuery) &&
                    it.sourceLabel.equals("Audius", ignoreCase = true)
            }
            .distinctBy { "${cleanSongTitle(it.title).lowercase()}_${cleanArtistName(it.artist).lowercase()}" }
            .sortedByDescending { track ->
                val t = track.title.lowercase()
                val a = track.artist.lowercase()
                var score = 0
                if (track.youtubeVideoId != null) score += 52
                if (track.sourceLabel.equals("Deezer", ignoreCase = true)) score += 34
                if (track.sourceLabel.equals("Audius", ignoreCase = true)) score -= 18
                if (track.isFullTrack && track.youtubeVideoId != null) score += 18
                if (t == qLower) score += 95
                else if (t.startsWith(qLower)) score += 62
                else if (t.contains(qLower)) score += 35
                if (a.contains(qLower)) score += 26
                if (a.contains("topic")) score += 22
                if (t.contains("official") || t.contains("audio")) score += 16
                if (KorakaAudioProviders.isUnwantedSearchDerivative(t, a, qLower)) {
                    score -= 90
                }
                score
            }
            .take(30)
        enrichTracksWithOfficialMetadata(ranked, maxLookups = 14)
    }

    private suspend fun searchYouTubeFullTracks(query: String, limit: Int = 16): List<MusicTrack> {
        if (!isYouTubeApiConfigured()) return emptyList()
        val apiKey = BuildConfig.YOUTUBE_API_KEY.trim()
        return runCatching {
            youTubeApi.searchVideos(
                query = "$query official audio",
                apiKey = apiKey,
                videoEmbeddable = "true",
                videoSyndicated = "true",
                maxResults = limit.coerceIn(5, 25)
            ).items.mapNotNull { item ->
                val vid = item.id?.videoId?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val rawTitle = decodeHtmlEntities(item.snippet?.title.orEmpty().trim())
                if (rawTitle.isBlank()) return@mapNotNull null
                val channel = sanitizeArtistDisplay(
                    decodeHtmlEntities(item.snippet?.channelTitle.orEmpty())
                ).ifBlank { "Artis" }
                val thumb = item.snippet?.thumbnails?.high?.url
                    ?: item.snippet?.thumbnails?.medium?.url
                    ?: item.snippet?.thumbnails?.default?.url
                    ?: "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                val parsedParts = rawTitle.split(" - ", limit = 2)
                val parsedArtistCandidate = if (parsedParts.size == 2) sanitizeArtistDisplay(parsedParts[0]) else ""
                val artist = if (parsedParts.size == 2 && parsedArtistCandidate.isNotBlank() && !channel.equals(parsedArtistCandidate, ignoreCase = true)) {
                    parsedArtistCandidate
                } else channel
                val title = if (parsedParts.size == 2) {
                    cleanSongTitle(parsedParts[1].trim())
                } else cleanSongTitle(rawTitle)

                MusicTrack(
                    id = "yt_$vid",
                    title = title,
                    artist = artist,
                    album = "",
                    artworkUrl = thumb,
                    previewUrl = null,
                    durationMs = 0L,
                    genre = "",
                    releaseDate = "",
                    appleMusicUrl = null,
                    ytMusicSearchUrl = "https://music.youtube.com/watch?v=$vid",
                    sourceLabel = "YouTube",
                    isFullTrack = true,
                    youtubeVideoId = vid,
                    youtubeFallbackIds = emptyList()
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun fetchTrendingAlbums(): Result<List<MusicAlbum>> = runCatching {
        val chartAlbums = runCatching {
            deezerApi.getGlobalChart(limit = 18).albums?.data.orEmpty().map { dto ->
                MusicAlbum(
                    id = dto.id.toString(),
                    title = dto.title,
                    artist = dto.artist?.name.orEmpty(),
                    artworkUrl = dto.coverXl ?: dto.coverBig ?: dto.coverMedium.orEmpty(),
                    trackCount = dto.nbTracks,
                    releaseDate = "",
                    genre = "Populer",
                    sourceLabel = "Deezer"
                )
            }
        }.getOrDefault(emptyList())
        if (chartAlbums.isNotEmpty()) {
            chartAlbums.distinctBy { it.id }.take(16)
        } else {
            searchAlbums("top hits").getOrDefault(emptyList()).take(16)
        }
    }

    suspend fun fetchSimilarTracks(track: MusicTrack): Result<List<MusicTrack>> = runCatching {
        val primaryArtist = cleanArtistName(track.artist)
        val fromArtist = if (!track.artistId.isNullOrBlank()) {
            runCatching { fetchArtistTopTracks(track.artistId).getOrDefault(emptyList()) }.getOrDefault(emptyList())
        } else emptyList()
        val query = listOf(track.genre.trim(), primaryArtist).filter { it.isNotBlank() }.joinToString(" ")
            .ifBlank { cleanSongTitle(track.title) }
        val byQuery = runCatching {
            deezerApi.searchTracks(query = query, limit = 15).data.map { it.toDomain() }
        }.getOrDefault(emptyList())
        val merged = (fromArtist + byQuery)
            .filter {
                it.id != track.id &&
                    !cleanSongTitle(it.title).equals(cleanSongTitle(track.title), ignoreCase = true)
            }
            .distinctBy { "${cleanSongTitle(it.title).lowercase()}_${cleanArtistName(it.artist).lowercase()}" }
            .take(12)
        enrichTracksWithOfficialMetadata(merged, maxLookups = 4)
    }

    suspend fun resolveArtistForTrack(track: MusicTrack): MusicArtist? {
        if (!track.artistId.isNullOrBlank()) {
            fetchArtistDetail(track.artistId).getOrNull()?.let { return it }
        }
        val cleaned = cleanArtistName(sanitizeArtistDisplay(track.artist))
        if (cleaned.isBlank()) return null
        return searchArtists(cleaned).getOrNull()?.firstOrNull()
    }

    private suspend fun enrichTracksWithOfficialMetadata(
        tracks: List<MusicTrack>,
        maxLookups: Int = 12
    ): List<MusicTrack> = coroutineScope {
        if (tracks.isEmpty()) return@coroutineScope emptyList()
        var lookupsRemaining = maxLookups
        tracks.map { track ->
            val needsOfficial = track.sourceLabel != "File HP" && (
                track.artworkUrl.isBlank() ||
                    track.artworkUrl.contains("ytimg.com", ignoreCase = true) ||
                    track.artistId.isNullOrBlank()
                )
            if (needsOfficial && lookupsRemaining > 0) {
                lookupsRemaining--
                async(Dispatchers.IO) {
                    val qTitle = cleanSongTitle(track.title)
                    val qArtist = cleanArtistName(sanitizeArtistDisplay(track.artist))
                    val match = runCatching {
                        val candidates = deezerApi.searchTracks(
                            query = "$qTitle $qArtist".trim(),
                            limit = 4
                        ).data
                        candidates.firstOrNull { dto ->
                            val dt = dto.title.lowercase()
                            val da = dto.artist?.name.orEmpty().lowercase()
                            val qt = qTitle.lowercase()
                            val qa = qArtist.lowercase()
                            (dt.contains(qt) || qt.contains(dt)) && (qa.length < 2 || da.contains(qa) || qa.contains(da) || dt.contains(qa))
                        } ?: candidates.firstOrNull { dto ->
                            val dt = dto.title.lowercase()
                            val qt = qTitle.lowercase()
                            dt.contains(qt) || qt.contains(dt)
                        }
                    }.getOrNull()

                    val sanitizedArtist = sanitizeArtistDisplay(track.artist)
                    if (match != null) {
                        val officialArt = match.album?.coverXl
                            ?: match.album?.coverBig
                            ?: match.album?.coverMedium
                        val officialArtist = match.artist?.name?.takeIf { it.isNotBlank() } ?: sanitizedArtist
                        track.copy(
                            title = cleanSongTitle(track.title),
                            artist = officialArtist,
                            album = track.album.ifBlank { match.album?.title.orEmpty() },
                            artworkUrl = if (!officialArt.isNullOrBlank()) officialArt else track.artworkUrl,
                            durationMs = if (track.durationMs > 0L) track.durationMs else match.duration * 1000L,
                            artistId = track.artistId ?: match.artist?.id?.toString(),
                            albumId = track.albumId ?: match.album?.id?.toString()
                        )
                    } else {
                        track.copy(
                            title = cleanSongTitle(track.title),
                            artist = sanitizedArtist
                        )
                    }
                }
            } else {
                async {
                    if (track.sourceLabel == "File HP") track
                    else track.copy(artist = sanitizeArtistDisplay(track.artist))
                }
            }
        }.awaitAll()
    }

    suspend fun searchAlbums(query: String): Result<List<MusicAlbum>> = runCatching {
        deezerApi.searchAlbums(query = query, limit = 20).data.map { dto ->
            MusicAlbum(
                id = dto.id.toString(),
                title = dto.title,
                artist = dto.artist?.name.orEmpty(),
                artworkUrl = dto.coverXl ?: dto.coverBig ?: dto.coverMedium.orEmpty(),
                trackCount = dto.nbTracks,
                releaseDate = "",
                genre = "",
                sourceLabel = "Deezer"
            )
        }
    }

    suspend fun searchArtists(query: String): Result<List<MusicArtist>> = runCatching {
        deezerApi.searchArtists(query = query, limit = 18).data.map {
            MusicArtist(
                id = it.id.toString(),
                name = it.name,
                pictureUrl = it.pictureBig ?: it.pictureMedium.orEmpty(),
                fanCount = it.nbFan,
                albumCount = it.nbAlbum,
                sourceLabel = "Deezer"
            )
        }
    }

    suspend fun fetchAlbumTracks(albumId: String): Result<List<MusicTrack>> = runCatching {
        deezerApi.getAlbumTracks(albumId = albumId, limit = 50).data.map { it.toDomain() }
    }

    suspend fun fetchArtistTopTracks(artistId: String): Result<List<MusicTrack>> = runCatching {
        deezerApi.getArtistTopTracks(artistId = artistId, limit = 20).data.map { it.toDomain() }
    }

    suspend fun fetchArtistDetail(artistId: String): Result<MusicArtist> = runCatching {
        val dto = deezerApi.getArtistDetail(artistId)
        MusicArtist(
            id = dto.id.toString(),
            name = dto.name,
            pictureUrl = dto.pictureBig ?: dto.pictureMedium.orEmpty(),
            fanCount = dto.nbFan,
            albumCount = dto.nbAlbum,
            sourceLabel = "Deezer"
        )
    }

    suspend fun fetchArtistAlbums(artistId: String): Result<List<MusicAlbum>> = runCatching {
        deezerApi.getArtistAlbums(artistId = artistId, limit = 15).data.map { dto ->
            MusicAlbum(
                id = dto.id.toString(),
                title = dto.title,
                artist = dto.artist?.name.orEmpty(),
                artworkUrl = dto.coverXl ?: dto.coverBig ?: dto.coverMedium.orEmpty(),
                trackCount = dto.nbTracks,
                releaseDate = "",
                genre = "",
                sourceLabel = "Deezer"
            )
        }
    }

    private val ytVideoCandidatesCache = java.util.Collections.synchronizedMap(mutableMapOf<String, List<String>>())
    private val fullAudioMirrorCache = java.util.Collections.synchronizedMap(mutableMapOf<String, String>())
    private val failedMirrorHosts = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    @Volatile private var preferredHealthyHost: String? = null
    private val artistBioCache = java.util.Collections.synchronizedMap(mutableMapOf<String, String>())

    private val fastMirrorClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .callTimeout(3200, java.util.concurrent.TimeUnit.MILLISECONDS)
            .connectTimeout(2200, java.util.concurrent.TimeUnit.MILLISECONDS)
            .readTimeout(2800, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()
    }

    fun isYouTubeApiConfigured(): Boolean {
        val key = BuildConfig.YOUTUBE_API_KEY.trim()
        return key.isNotEmpty() && !key.startsWith("YOUR_") && key != "MY_YOUTUBE_API_KEY"
    }

    suspend fun resolveYouTubeVideoId(track: MusicTrack): String? {
        return resolveYouTubeVideoCandidates(track).firstOrNull()
    }

    suspend fun resolveYouTubeVideoCandidates(track: MusicTrack): List<String> {
        val preset = listOfNotNull(track.youtubeVideoId?.takeIf { it.isNotBlank() }) + track.youtubeFallbackIds
        if (preset.isNotEmpty()) return preset.distinct()

        val cacheKey = "${track.title.lowercase().trim()}|${track.artist.lowercase().trim()}"
        ytVideoCandidatesCache[cacheKey]?.let { return it }

        val cleanTitle = cleanSongTitle(track.title)
        val cleanArtist = cleanArtistName(track.artist)
        val scored = java.util.concurrent.ConcurrentHashMap<String, Int>()

        val requestedLower = cleanTitle.lowercase()
        val cleanTitleTokens = requestedLower.split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }
        val cleanArtistTokens = cleanArtist.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }

        fun scoreCandidate(vid: String, rawTitle: String, rawChannel: String, baseBonus: Int) {
            if (vid.isBlank()) return
            val title = rawTitle.lowercase()
            val channel = rawChannel.lowercase()
            var score = baseBonus
            if (channel.contains("topic")) score += 55
            if (title.contains("official audio") || title.contains("audio")) score += 30
            if (title.contains("lyric") || title.contains("lirik")) score += 16

            // Strong title matching (exact phrase + word-by-word coverage)
            val matchedTitleTokens = cleanTitleTokens.count { title.contains(it) }
            if (requestedLower.isNotBlank() && title.contains(requestedLower)) {
                score += 26
            } else if (cleanTitleTokens.isNotEmpty()) {
                val ratio = matchedTitleTokens.toFloat() / cleanTitleTokens.size
                if (ratio < 0.6f) score -= 55
                else score += (ratio * 18).toInt()
            }

            // Strong artist matching
            val artistMatched = cleanArtist.isNotBlank() && (
                title.contains(cleanArtist.lowercase()) ||
                    channel.contains(cleanArtist.lowercase()) ||
                    (cleanArtistTokens.isNotEmpty() && cleanArtistTokens.all { title.contains(it) || channel.contains(it) })
                )
            if (artistMatched) score += 28 else if (cleanArtist.isNotBlank()) score -= 30

            // Strictly avoid remixes, drum covers, edits, sped-up, slowed, etc. unless the track itself asks for it
            val remixOrAlterWords = listOf(
                "remix", "mashup", "bootleg", "flip", "rework", "edit", "drum", "drums",
                "drum cover", "percussion", "phonk", "drill", "trap", "nightcore", "bass boosted",
                "8d", "reverb", "slowed", "sped up", "speed up", "karaoke", "cover",
                "instrumental", "reaction", "shorts", "1 hour", "live", "unplugged", "acoustic"
            )
            for (word in remixOrAlterWords) {
                if (title.contains(word) && !requestedLower.contains(word)) {
                    score -= 75
                }
            }

            if (channel.contains("vevo")) score -= 14
            if (title.contains("official music video") || title.contains("official video") || title.contains(" mv")) score -= 10
            scored.compute(vid) { _, existing ->
                if (existing == null || score > existing) score else existing
            }
        }

        if (isYouTubeApiConfigured()) {
            val apiKey = BuildConfig.YOUTUBE_API_KEY.trim()
            suspend fun searchOfficialAndScore(query: String, bonus: Int) {
                runCatching {
                    val items = youTubeApi.searchVideos(
                        query = query,
                        apiKey = apiKey,
                        videoEmbeddable = "true",
                        videoSyndicated = "true",
                        maxResults = 10
                    ).items
                    items.forEachIndexed { idx, item ->
                        val vid = item.id?.videoId?.takeIf { it.isNotBlank() } ?: return@forEachIndexed
                        scoreCandidate(
                            vid = vid,
                            rawTitle = item.snippet?.title.orEmpty(),
                            rawChannel = item.snippet?.channelTitle.orEmpty(),
                            baseBonus = bonus + (10 - idx).coerceAtLeast(0)
                        )
                    }
                }
            }
            searchOfficialAndScore("$cleanTitle $cleanArtist official audio", bonus = 10)
            if (scored.size < 3) {
                searchOfficialAndScore("$cleanTitle $cleanArtist lyrics", bonus = 0)
            }
        }

        // Fast parallel keyless Piped / Invidious search fallback (max ~3s instead of sequential 25s stalls)
        if (scored.isEmpty()) {
            withContext(Dispatchers.IO) {
                val query = Uri.encode("$cleanTitle $cleanArtist official audio".trim())
                val pipedInstances = listOf(
                    "https://pipedapi.kavin.rocks",
                    "https://pipedapi.adminforge.de",
                    "https://api.piped.private.coffee",
                    "https://pipedapi.ducks.party"
                )
                val invidiousInstances = listOf(
                    "https://invidious.nerdvpn.de",
                    "https://inv.nadeko.net",
                    "https://invidious.jing.rocks",
                    "https://yewtu.be"
                )
                coroutineScope {
                    val pipedJobs = pipedInstances.map { host ->
                        async {
                            runCatching {
                                val req = Request.Builder()
                                    .url("$host/search?q=$query&filter=music_songs")
                                    .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Koraka/1.0")
                                    .build()
                                fastMirrorClient.newCall(req).execute().use { resp ->
                                    if (!resp.isSuccessful) return@use
                                    val body = resp.body?.string().orEmpty()
                                    val arr = JSONObject(body).optJSONArray("items") ?: JSONArray()
                                    for (i in 0 until minOf(arr.length(), 8)) {
                                        val item = arr.optJSONObject(i) ?: continue
                                        val rawUrl = item.optString("url")
                                        val vid = extractYouTubeIdFromPath(rawUrl) ?: continue
                                        val dur = item.optLong("duration", 0L)
                                        if (dur in 1..40) continue
                                        scoreCandidate(
                                            vid = vid,
                                            rawTitle = item.optString("title"),
                                            rawChannel = item.optString("uploaderName"),
                                            baseBonus = 8 + (8 - i).coerceAtLeast(0)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val invJobs = invidiousInstances.map { host ->
                        async {
                            runCatching {
                                val req = Request.Builder()
                                    .url("$host/api/v1/search?q=$query&type=video")
                                    .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Koraka/1.0")
                                    .build()
                                fastMirrorClient.newCall(req).execute().use { resp ->
                                    if (!resp.isSuccessful) return@use
                                    val body = resp.body?.string().orEmpty()
                                    val arr = JSONArray(body)
                                    for (i in 0 until minOf(arr.length(), 8)) {
                                        val item = arr.optJSONObject(i) ?: continue
                                        val vid = item.optString("videoId")
                                        val dur = item.optLong("lengthSeconds", 0L)
                                        if (vid.isBlank() || (dur in 1..40)) continue
                                        scoreCandidate(
                                            vid = vid,
                                            rawTitle = item.optString("title"),
                                            rawChannel = item.optString("author"),
                                            baseBonus = 6 + (8 - i).coerceAtLeast(0)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    (pipedJobs + invJobs).awaitAll()
                }
            }
        }

        val ranked = scored.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(6)

        if (ranked.isNotEmpty()) {
            ytVideoCandidatesCache[cacheKey] = ranked
        }
        return ranked
    }

    private fun extractYouTubeIdFromPath(path: String): String? {
        if (path.isBlank()) return null
        val qIdx = path.indexOf("v=")
        if (qIdx >= 0) {
            return path.substring(qIdx + 2).substringBefore("&").takeIf { it.length >= 6 }
        }
        val slash = path.substringAfterLast("/").substringBefore("?")
        return slash.takeIf { it.length in 8..16 }
    }

    suspend fun resolveFullAudioMirrorUrl(
        track: MusicTrack,
        preferSource: String = "auto"
    ): String? = withContext(Dispatchers.IO) {
        val cacheKey = "${preferSource}|${track.id}|${track.title.lowercase().trim()}|${track.artist.lowercase().trim()}"
        fullAudioMirrorCache[cacheKey]?.let { return@withContext it }

        val pipedHosts = listOf(
            "https://pipedapi.kavin.rocks",
            "https://pipedapi.adminforge.de",
            "https://api.piped.private.coffee",
            "https://pipedapi.ducks.party",
            "https://pipedapi.nosebs.ru"
        )
        val invidiousHosts = listOf(
            "https://invidious.nerdvpn.de",
            "https://inv.nadeko.net",
            "https://invidious.jing.rocks",
            "https://yewtu.be"
        )

        fun orderedHosts(base: List<String>): List<String> {
            val healthy = base.filter { it !in failedMirrorHosts }
            val pool = healthy.ifEmpty {
                failedMirrorHosts.removeAll(base.toSet())
                base
            }
            val pref = preferredHealthyHost
            return if (pref != null && pref in pool) {
                listOf(pref) + pool.filter { it != pref }
            } else pool
        }

        fun fetchPipedStreamSync(host: String, vid: String): String? {
            return runCatching {
                val req = Request.Builder()
                    .url("$host/streams/$vid")
                    .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Koraka/1.0")
                    .build()
                fastMirrorClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        failedMirrorHosts.add(host)
                        return@use null
                    }
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val streams = json.optJSONArray("audioStreams") ?: return@use null
                    var bestUrl: String? = null
                    var bestScore = -1
                    for (i in 0 until streams.length()) {
                        val s = streams.optJSONObject(i) ?: continue
                        val url = s.optString("url")
                        if (!url.startsWith("http")) continue
                        val mime = s.optString("mimeType").lowercase()
                        val bitrate = s.optInt("bitrate", 0)
                        val mimeBonus = if (mime.contains("mp4") || mime.contains("m4a")) 500_000 else 0
                        val score = mimeBonus + bitrate
                        if (score > bestScore) {
                            bestScore = score
                            bestUrl = url
                        }
                    }
                    if (!bestUrl.isNullOrBlank()) preferredHealthyHost = host
                    bestUrl
                }
            }.onFailure {
                failedMirrorHosts.add(host)
            }.getOrNull()
        }

        fun fetchInvidiousStreamSync(host: String, vid: String): String? {
            return runCatching {
                val req = Request.Builder()
                    .url("$host/api/v1/videos/$vid")
                    .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Koraka/1.0")
                    .build()
                fastMirrorClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        failedMirrorHosts.add(host)
                        return@use null
                    }
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val formats = json.optJSONArray("adaptiveFormats") ?: return@use null
                    var bestUrl: String? = null
                    var bestScore = -1
                    for (i in 0 until formats.length()) {
                        val s = formats.optJSONObject(i) ?: continue
                        val type = s.optString("type").lowercase()
                        if (!type.startsWith("audio/")) continue
                        val url = s.optString("url")
                        if (!url.startsWith("http")) continue
                        val bitrate = s.optInt("bitrate", 0)
                        val mimeBonus = if (type.contains("mp4")) 500_000 else 0
                        val score = mimeBonus + bitrate
                        if (score > bestScore) {
                            bestScore = score
                            bestUrl = url
                        }
                    }
                    if (!bestUrl.isNullOrBlank()) preferredHealthyHost = host
                    bestUrl
                }
            }.onFailure {
                failedMirrorHosts.add(host)
            }.getOrNull()
        }

        suspend fun raceFirstValidStream(tasks: List<suspend () -> String?>): String? {
            if (tasks.isEmpty()) return null
            return coroutineScope {
                val winner = kotlinx.coroutines.CompletableDeferred<String?>()
                val jobs = tasks.map { block ->
                    async {
                        val result = runCatching { block() }.getOrNull()
                        if (!result.isNullOrBlank()) {
                            winner.complete(result)
                        }
                        result
                    }
                }
                val watcher = async {
                    jobs.awaitAll()
                    if (!winner.isCompleted) winner.complete(null)
                }
                val winningUrl = winner.await()
                jobs.forEach { it.cancel() }
                watcher.cancel()
                winningUrl
            }
        }

        val candidatesDef = async { resolveYouTubeVideoCandidates(track).take(2) }
        val audiusDef = async {
            val cleanTitle = cleanSongTitle(track.title)
            val cleanArtist = cleanArtistName(track.artist)
            if (preferSource.equals("piped", true) || preferSource.equals("invidious", true)) {
                null
            } else {
                runCatching {
                    audiusApi.searchTracks(query = "$cleanTitle $cleanArtist", limit = 5).data
                        .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 45 }
                        .firstOrNull { candidate ->
                            !KorakaAudioProviders.isLikelyRemixOrMismatch(
                                candidateTitle = candidate.title.orEmpty(),
                                candidateArtist = (candidate.user?.name ?: candidate.user?.handle).orEmpty(),
                                requestedTitle = cleanTitle,
                                requestedArtist = cleanArtist
                            )
                        }?.toDomain()?.previewUrl
                }.getOrNull()
            }
        }

        val candidates = candidatesDef.await()
        if (candidates.isNotEmpty()) {
            val firstVid = candidates.first()
            val primaryTasks = when {
                preferSource.equals("invidious", ignoreCase = true) ->
                    orderedHosts(invidiousHosts).take(4).map { host -> suspend { fetchInvidiousStreamSync(host, firstVid) } }
                preferSource.equals("piped", ignoreCase = true) ->
                    orderedHosts(pipedHosts).take(4).map { host -> suspend { fetchPipedStreamSync(host, firstVid) } }
                else ->
                    orderedHosts(pipedHosts).take(3).map { host -> suspend { fetchPipedStreamSync(host, firstVid) } } +
                        orderedHosts(invidiousHosts).take(3).map { host -> suspend { fetchInvidiousStreamSync(host, firstVid) } }
            }
            val fastWinner = raceFirstValidStream(primaryTasks)
            if (!fastWinner.isNullOrBlank()) {
                fullAudioMirrorCache[cacheKey] = fastWinner
                return@withContext fastWinner
            }

            candidates.getOrNull(1)?.let { secondVid ->
                val secondaryTasks = orderedHosts(pipedHosts).take(2).map { host -> suspend { fetchPipedStreamSync(host, secondVid) } } +
                    orderedHosts(invidiousHosts).take(2).map { host -> suspend { fetchInvidiousStreamSync(host, secondVid) } }
                val secondWinner = raceFirstValidStream(secondaryTasks)
                if (!secondWinner.isNullOrBlank()) {
                    fullAudioMirrorCache[cacheKey] = secondWinner
                    return@withContext secondWinner
                }
            }
        }

        val audiusUrl = audiusDef.await()
        if (!audiusUrl.isNullOrBlank()) {
            fullAudioMirrorCache[cacheKey] = audiusUrl
            return@withContext audiusUrl
        }
        null
    }

    suspend fun fetchArtistBiography(artistName: String, langCode: String): String = withContext(Dispatchers.IO) {
        val cleanName = cleanArtistName(artistName).trim()
        if (cleanName.isBlank()) return@withContext ""
        val normLang = when (val lc = langCode.lowercase()) {
            "zh-tw" -> "zh"
            "tl" -> "tl"
            else -> lc.substringBefore("-").ifBlank { "en" }
        }
        val cacheKey = "$normLang|${cleanName.lowercase()}"
        artistBioCache[cacheKey]?.let { return@withContext it }

        fun queryWikiSummary(wikiLang: String, title: String): Pair<String, Boolean>? {
            return runCatching {
                val encoded = Uri.encode(title.replace(" ", "_"))
                val req = Request.Builder()
                    .url("https://$wikiLang.wikipedia.org/api/rest_v1/page/summary/$encoded")
                    .header("User-Agent", "KorakaMusicApp/1.0 (https://koraka.app)")
                    .build()
                okHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val type = json.optString("type")
                    val extract = json.optString("extract").trim()
                    if (extract.isBlank()) return@use null
                    extract to (type == "disambiguation")
                }
            }.getOrNull()
        }

        fun searchWikiTitle(wikiLang: String, query: String): String? {
            return runCatching {
                val encoded = Uri.encode(query)
                val req = Request.Builder()
                    .url("https://$wikiLang.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=3&format=json")
                    .header("User-Agent", "KorakaMusicApp/1.0 (https://koraka.app)")
                    .build()
                okHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val arr = json.optJSONObject("query")?.optJSONArray("search") ?: return@use null
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val snippet = item.optString("snippet").lowercase()
                        val title = item.optString("title").trim()
                        if (title.isBlank()) continue
                        if (snippet.contains("musician") || snippet.contains("singer") || snippet.contains("band") ||
                            snippet.contains("penyanyi") || snippet.contains("musisi") || snippet.contains("album") ||
                            snippet.contains("songwriter") || snippet.contains("rapper") || snippet.contains("artist")
                        ) {
                            return@use title
                        }
                    }
                    arr.optJSONObject(0)?.optString("title")?.takeIf { it.isNotBlank() }
                }
            }.getOrNull()
        }

        val langsToTry = listOf(normLang, "en").distinct()
        for (lang in langsToTry) {
            val direct = queryWikiSummary(lang, cleanName)
            val chosenExtract = when {
                direct != null && !direct.second -> direct.first
                else -> {
                    val searchedTitle = searchWikiTitle(lang, "$cleanName musician singer band")
                        ?: searchWikiTitle(lang, cleanName)
                    val searchedSummary = searchedTitle?.let { queryWikiSummary(lang, it) }
                    searchedSummary?.takeIf { !it.second }?.first
                }
            }
            if (!chosenExtract.isNullOrBlank()) {
                artistBioCache[cacheKey] = chosenExtract
                return@withContext chosenExtract
            }
        }
        ""
    }

    suspend fun translateLyricsLines(
        cacheKey: String,
        lines: List<String>,
        targetLangLabel: String
    ): List<String> = lyricsTranslator.translateLines(cacheKey, lines, targetLangLabel)

    suspend fun resolvePlayableTrack(track: MusicTrack): MusicTrack {
        if (track.isFullTrack && !track.previewUrl.isNullOrBlank()) return track

        // Try upgrading non-full catalog tracks ONLY when Audius has a verified non-remix exact title + artist match
        if (!track.isFullTrack && track.sourceLabel != "File HP" && track.sourceLabel != "Deezer") {
            val cleanTitle = cleanSongTitle(track.title)
            val cleanArtist = cleanArtistName(track.artist)
            val audiusUpgrade = runCatching {
                audiusApi.searchTracks(query = "$cleanTitle $cleanArtist", limit = 6).data
                    .filter { it.isStreamable && !it.id.isNullOrBlank() && it.duration > 45 }
                    .firstOrNull { candidate ->
                        val ct = candidate.title.orEmpty()
                        val ca = (candidate.user?.name ?: candidate.user?.handle).orEmpty()
                        !KorakaAudioProviders.isLikelyRemixOrMismatch(
                            candidateTitle = ct,
                            candidateArtist = ca,
                            requestedTitle = cleanTitle,
                            requestedArtist = cleanArtist
                        )
                    }
            }.getOrNull()

            if (audiusUpgrade != null) {
                val upgraded = audiusUpgrade.toDomain()
                return track.copy(
                    previewUrl = upgraded.previewUrl,
                    durationMs = if (track.durationMs > 45_000L) track.durationMs else upgraded.durationMs,
                    artworkUrl = track.artworkUrl.ifBlank { upgraded.artworkUrl },
                    ytMusicSearchUrl = track.ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(track.title, track.artist) },
                    sourceLabel = "Audius",
                    isFullTrack = true
                )
            }
        }

        if (!track.previewUrl.isNullOrBlank() && !track.artworkUrl.contains("ytimg.com", ignoreCase = true) && track.artworkUrl.isNotBlank()) {
            return track
        }

        val cleanTitle = cleanSongTitle(track.title)
        val cleanArtist = cleanArtistName(track.artist)
        val deezerMatch = runCatching {
            deezerApi.searchTracks(query = "$cleanTitle $cleanArtist", limit = 5)
                .data.firstOrNull { !it.album?.coverXl.isNullOrBlank() || !it.album?.coverBig.isNullOrBlank() || !it.preview.isNullOrBlank() }
        }.getOrNull()

        if (deezerMatch != null) {
            val officialArt = deezerMatch.album?.coverXl
                ?: deezerMatch.album?.coverBig
                ?: deezerMatch.album?.coverMedium
            val officialArtist = deezerMatch.artist?.name?.takeIf { it.isNotBlank() }
                ?: sanitizeArtistDisplay(track.artist)
            return track.copy(
                artist = officialArtist,
                artistId = track.artistId ?: deezerMatch.artist?.id?.toString(),
                albumId = track.albumId ?: deezerMatch.album?.id?.toString(),
                previewUrl = track.previewUrl ?: deezerMatch.preview,
                artworkUrl = if (!officialArt.isNullOrBlank() && (track.artworkUrl.isBlank() || track.artworkUrl.contains("ytimg.com", ignoreCase = true))) {
                    officialArt
                } else track.artworkUrl,
                album = track.album.ifBlank { deezerMatch.album?.title.orEmpty() },
                durationMs = if (track.durationMs > 0L) track.durationMs else (deezerMatch.duration * 1000L),
                ytMusicSearchUrl = track.ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(track.title, officialArtist) }
            )
        }

        return track.copy(
            ytMusicSearchUrl = track.ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(track.title, track.artist) }
        )
    }

    suspend fun searchLyricsCatalog(query: String): Result<List<LyricSearchHit>> = runCatching {
        lrcLibApi.searchLyricsByQuery(query = query.trim())
            .filter { !it.syncedLyrics.isNullOrBlank() || !it.plainLyrics.isNullOrBlank() }
            .distinctBy { it.id ?: it.hashCode().toLong() }
            .take(15)
            .map { dto ->
                val title = dto.trackName.orEmpty().ifBlank { query }
                val artist = dto.artistName.orEmpty().ifBlank { "Artis" }
                val built = buildTrackLyrics(dto, ((dto.duration ?: 0.0) * 1000.0).toLong())
                LyricSearchHit(
                    id = dto.id ?: dto.hashCode().toLong(),
                    title = title,
                    artist = artist,
                    album = dto.albumName.orEmpty(),
                    durationMs = built.durationMs,
                    hasSynced = !dto.syncedLyrics.isNullOrBlank(),
                    lyrics = built,
                    ytMusicSearchUrl = buildYtMusicSearchUrl(title, artist)
                )
            }
            .sortedByDescending { it.hasSynced }
    }

    suspend fun fetchLyrics(track: MusicTrack): TrackLyrics? {
        val cleanTitle = cleanSongTitle(track.title)
        val primaryArtist = cleanArtistName(track.artist)
        val rawTitleNoParens = track.title.replace(Regex("\\(.*?\\)"), "").replace(Regex("\\[.*?]"), "").trim()
        val durationSec = (track.durationMs / 1000L).toInt().takeIf { it > 30 }

        val candidates = mutableListOf<LrcLibTrackDto>()

        // Stage 1: exact LRCLIB lookup
        runCatching {
            lrcLibApi.getExactLyrics(
                trackName = cleanTitle,
                artistName = primaryArtist,
                albumName = track.album.takeIf { it.isNotBlank() },
                durationSec = durationSec
            )
        }.getOrNull()?.let { candidates.add(it) }

        val exactSynced = candidates.firstOrNull { !it.syncedLyrics.isNullOrBlank() }
        if (exactSynced != null) {
            return buildTrackLyrics(exactSynced, track.durationMs)
        }

        // Stage 2: exact LRCLIB without album/duration constraints
        runCatching {
            lrcLibApi.getExactLyrics(
                trackName = cleanTitle,
                artistName = primaryArtist,
                albumName = null,
                durationSec = null
            )
        }.getOrNull()?.let { candidates.add(it) }

        // Stage 3: search by track + artist
        runCatching {
            lrcLibApi.searchLyrics(trackName = cleanTitle, artistName = primaryArtist)
        }.getOrDefault(emptyList()).let { candidates.addAll(it) }

        // Stage 4: fuzzy combined query
        if (candidates.none { !it.syncedLyrics.isNullOrBlank() }) {
            runCatching {
                lrcLibApi.searchLyricsByQuery(query = "$cleanTitle $primaryArtist")
            }.getOrDefault(emptyList()).let { candidates.addAll(it) }
        }

        // Stage 5: stripped title without artist (helps for remix/Indo/K-Pop/J-Pop entries)
        if (candidates.none { !it.syncedLyrics.isNullOrBlank() && !it.plainLyrics.isNullOrBlank() }) {
            val titleQuery = rawTitleNoParens.ifBlank { cleanTitle }
            runCatching {
                lrcLibApi.searchLyricsByQuery(query = titleQuery)
            }.getOrDefault(emptyList()).let { candidates.addAll(it) }
        }

        val normTitle = cleanTitle.lowercase().trim()
        val normArtist = primaryArtist.lowercase().trim()
        val artistTokens = normArtist.split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }

        val bestLrc = candidates
            .filter { !it.syncedLyrics.isNullOrBlank() || !it.plainLyrics.isNullOrBlank() || it.instrumental }
            .distinctBy { it.id ?: it.hashCode().toLong() }
            .map { dto -> dto to scoreLyricCandidate(dto, cleanTitle, primaryArtist, durationSec) }
            .filter { (dto, score) ->
                val t = cleanSongTitle(dto.trackName.orEmpty()).lowercase().trim()
                val a = cleanArtistName(dto.artistName.orEmpty()).lowercase().trim()
                val exactTitle = normTitle.isNotEmpty() && t == normTitle
                val looseTitle = normTitle.length >= 4 && (t.contains(normTitle) || normTitle.contains(t))
                val artistMatches = normArtist.length >= 2 && (
                    a == normArtist ||
                        a.contains(normArtist) ||
                        normArtist.contains(a) ||
                        (artistTokens.isNotEmpty() && artistTokens.count { a.contains(it) } >= artistTokens.size)
                    )
                val durationOk = durationSec == null || dto.duration == null || dto.duration <= 0.0 ||
                    abs(dto.duration - durationSec) <= 22.0
                durationOk && ((exactTitle && artistMatches) || (looseTitle && artistMatches && score >= 90))
            }
            .maxByOrNull { it.second }
            ?.first

        if (bestLrc != null) {
            return buildTrackLyrics(bestLrc, track.durationMs)
        }

        // Stage 6: Secondary free fallback via Lyrics.ovh
        val ovhRaw = runCatching {
            lyricsOvhApi.getLyrics(artist = primaryArtist, title = cleanTitle).lyrics
        }.getOrNull() ?: runCatching {
            if (rawTitleNoParens.isNotBlank() && rawTitleNoParens != cleanTitle) {
                lyricsOvhApi.getLyrics(artist = primaryArtist, title = rawTitleNoParens).lyrics
            } else null
        }.getOrNull()

        if (!ovhRaw.isNullOrBlank()) {
            val cleanedPlain = ovhRaw.replace("\r\n", "\n").replace(Regex("\n{3,}"), "\n\n").trim()
            val plainLines = cleanedPlain.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (plainLines.isNotEmpty()) {
                val effectiveDur = if (track.durationMs > 35_000L) track.durationMs else 210_000L
                val usable = (effectiveDur - 12_000L).coerceAtLeast(30_000L)
                val stepMs = (usable / plainLines.size).coerceAtLeast(1_600L)
                val estLines = plainLines.mapIndexed { idx, line ->
                    LyricLine(timestampMs = 5_000L + idx * stepMs, text = line)
                }
                return TrackLyrics(
                    plainLyrics = cleanedPlain,
                    syncedLines = estLines,
                    instrumental = false,
                    isEstimatedTiming = true,
                    durationMs = maxOf(effectiveDur, estLines.last().timestampMs + 6_000L),
                    suggestedChorusOffsetMs = detectChorusOffsetMs(estLines, effectiveDur),
                    sourceLabel = "Lyrics.ovh"
                )
            }
        }

        return null
    }

    private fun buildTrackLyrics(dto: LrcLibTrackDto, fallbackDurationMs: Long): TrackLyrics {
        val dtoDurationMs = ((dto.duration ?: 0.0) * 1000.0).toLong()
        val effectiveDurationMs = when {
            fallbackDurationMs > 35_000L -> fallbackDurationMs
            dtoDurationMs > 35_000L -> dtoDurationMs
            else -> 210_000L
        }

        val parsedSynced = parseLrcLyrics(dto.syncedLyrics.orEmpty())
        val isEstimated: Boolean
        val finalLines: List<LyricLine>

        if (parsedSynced.isNotEmpty()) {
            finalLines = parsedSynced
            isEstimated = false
        } else {
            val plainLines = dto.plainLyrics
                .orEmpty()
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            finalLines = if (plainLines.isNotEmpty()) {
                val usableDuration = (effectiveDurationMs - 10_000L).coerceAtLeast(30_000L)
                val stepMs = (usableDuration / plainLines.size).coerceAtLeast(1_500L)
                plainLines.mapIndexed { idx, line ->
                    LyricLine(timestampMs = 5_000L + idx * stepMs, text = line)
                }
            } else emptyList()
            isEstimated = plainLines.isNotEmpty()
        }

        val lastTimestamp = finalLines.lastOrNull()?.timestampMs ?: 0L
        val finalDuration = maxOf(effectiveDurationMs, lastTimestamp + 6_000L)

        return TrackLyrics(
            plainLyrics = dto.plainLyrics.orEmpty(),
            syncedLines = finalLines,
            instrumental = dto.instrumental,
            isEstimatedTiming = isEstimated,
            durationMs = finalDuration,
            suggestedChorusOffsetMs = detectChorusOffsetMs(finalLines, finalDuration),
            sourceLabel = "LRCLIB"
        )
    }

    private fun detectChorusOffsetMs(lines: List<LyricLine>, totalDurationMs: Long): Long {
        if (lines.size < 6) return (totalDurationMs * 0.25f).toLong().coerceAtLeast(0L)
        val counts = lines.groupingBy { it.text.lowercase().trim() }.eachCount()
        val repeatedCandidate = lines.firstOrNull { line ->
            val key = line.text.lowercase().trim()
            key.length >= 10 && (counts[key] ?: 0) >= 2 && line.timestampMs >= 25_000L
        }
        return repeatedCandidate?.timestampMs
            ?: lines.getOrNull((lines.size * 0.3f).toInt())?.timestampMs
            ?: 30_000L
    }

    private fun scoreLyricCandidate(
        dto: LrcLibTrackDto,
        cleanTitle: String,
        cleanArtist: String,
        durationSec: Int?
    ): Int {
        var score = 0
        if (!dto.syncedLyrics.isNullOrBlank()) score += 120
        else if (!dto.plainLyrics.isNullOrBlank()) score += 30
        if (dto.instrumental) score += 5

        val t = dto.trackName.orEmpty().lowercase()
        val a = dto.artistName.orEmpty().lowercase()
        val qt = cleanTitle.lowercase()
        val qa = cleanArtist.lowercase()

        if (t == qt) score += 50
        else if (t.contains(qt) || qt.contains(t)) score += 25

        if (a == qa) score += 40
        else if (a.contains(qa) || qa.contains(a)) score += 22

        if (durationSec != null && dto.duration != null && dto.duration > 0) {
            val diff = abs(dto.duration - durationSec)
            when {
                diff <= 2.0 -> score += 60
                diff <= 5.0 -> score += 35
                diff <= 12.0 -> score += 10
                diff > 45.0 -> score -= 110
                diff > 20.0 -> score -= 65
            }
        }
        val unwantedVariants = listOf(
            "live", "remix", "mashup", "drum", "flip", "edit", "drill", "trap",
            "sped up", "slowed", "reverb", "cover", "karaoke", "acoustic", "instrumental", "8d"
        )
        for (variant in unwantedVariants) {
            if (t.contains(variant) && !qt.contains(variant)) {
                score -= 75
            }
        }
        return score
    }

    private fun decodeHtmlEntities(raw: String): String {
        return raw
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }

    private fun sanitizeArtistDisplay(raw: String): String {
        val decoded = decodeHtmlEntities(raw)
        return decoded
            .replace(Regex("\\s*-\\s*Topic\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bVEVO\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bOfficial(?:\\s+Channel|\\s+Music|\\s+Artist|\\s+Audio)?\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bChannel\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bRecords?\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bEntertainment\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bLyrics?\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\(.*?\\)"), "")
            .replace(Regex("\\[.*?]"), "")
            .replace(Regex("[|\\u2022]+.*$"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { decoded.trim() }
    }

    private fun cleanSongTitle(raw: String): String {
        val decoded = decodeHtmlEntities(raw)
        return decoded
            .replace(Regex("\\((?:feat\\.|ft\\.|with|prod\\.|remix|live|acoustic|remaster|radio edit|official.*|lyrics?|lirik|audio|mv|hd|4k).*?\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\[.*?]"), "")
            .replace(Regex("\\s+-\\s+(?:single|remaster.*|live.*|acoustic.*|radio edit.*|from .*|ver\\.?.*|version.*|official.*)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { decoded.trim() }
    }

    private fun cleanArtistName(raw: String): String {
        return raw
            .split(",", "&", "feat.", "ft.", " x ", " X ")
            .firstOrNull()
            ?.trim()
            .orEmpty()
            .ifBlank { raw.trim() }
    }

    private fun parseLrcLyrics(lrc: String): List<LyricLine> {
        if (lrc.isBlank()) return emptyList()
        val tagRegex = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")
        val result = mutableListOf<LyricLine>()

        lrc.lineSequence().forEach { rawLine ->
            val tags = tagRegex.findAll(rawLine).toList()
            if (tags.isEmpty()) return@forEach
            val text = rawLine.replace(tagRegex, "").trim()
            if (text.isEmpty() || text.startsWith("[")) return@forEach

            tags.forEach { match ->
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val frac = match.groupValues[3]
                val ms = when (frac.length) {
                    1 -> (frac.toLongOrNull() ?: 0L) * 100L
                    2 -> (frac.toLongOrNull() ?: 0L) * 10L
                    3 -> frac.toLongOrNull() ?: 0L
                    else -> 0L
                }
                result.add(LyricLine(min * 60_000L + sec * 1000L + ms, text))
            }
        }
        return result.sortedBy { it.timestampMs }
    }

    private fun AudiusTrackDto.toDomain(): MusicTrack {
        val safeId = id.orEmpty()
        val safeTitle = title.orEmpty().ifBlank { "Untitled" }
        val artistName = user?.name ?: user?.handle ?: "Audius Artist"
        val art = artwork?.large ?: artwork?.medium ?: artwork?.small.orEmpty()
        return MusicTrack(
            id = "audius_$safeId",
            title = safeTitle,
            artist = artistName,
            album = genre.orEmpty(),
            artworkUrl = art,
            previewUrl = "https://api.audius.co/v1/tracks/$safeId/stream?app_name=KorakaMusic",
            durationMs = duration * 1000L,
            genre = genre.orEmpty(),
            releaseDate = releaseDate?.take(10).orEmpty(),
            appleMusicUrl = null,
            ytMusicSearchUrl = buildYtMusicSearchUrl(safeTitle, artistName),
            sourceLabel = "Audius",
            artistId = user?.id,
            isFullTrack = true
        )
    }

    private fun DeezerTrackDto.toDomain(): MusicTrack {
        val artistName = artist?.name.orEmpty()
        return MusicTrack(
            id = "deezer_$id",
            title = title,
            artist = artistName,
            album = album?.title.orEmpty(),
            artworkUrl = album?.coverXl ?: album?.coverBig ?: album?.coverMedium.orEmpty(),
            previewUrl = preview,
            durationMs = duration * 1000L,
            appleMusicUrl = null,
            ytMusicSearchUrl = buildYtMusicSearchUrl(title, artistName),
            sourceLabel = "Deezer",
            artistId = artist?.id?.toString(),
            albumId = album?.id?.toString(),
            isFullTrack = false
        )
    }

    private fun buildYtMusicSearchUrl(title: String, artist: String): String {
        val encoded = Uri.encode("$title $artist".trim())
        return "https://music.youtube.com/search?q=$encoded"
    }

    private fun MusicTrack.toLikedEntity() = LikedTrackEntity(
        id, title, artist, album, artworkUrl, previewUrl, durationMs,
        genre, releaseDate, null, ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(title, artist) },
        if (sourceLabel == "Apple Music") "Deezer" else sourceLabel,
        System.currentTimeMillis()
    )

    private fun MusicTrack.toHistoryEntity() = ListeningHistoryEntity(
        id, title, artist, album, artworkUrl, previewUrl, durationMs,
        genre, releaseDate, null, ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(title, artist) },
        if (sourceLabel == "Apple Music") "Deezer" else sourceLabel,
        System.currentTimeMillis()
    )

    private fun LikedTrackEntity.toDomain(): MusicTrack {
        val cleanSource = if (sourceLabel == "Apple Music") "Deezer" else sourceLabel
        return MusicTrack(
            id, title, artist, album, artworkUrl, previewUrl, durationMs,
            genre, releaseDate, null, ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(title, artist) },
            cleanSource,
            isFullTrack = cleanSource == "Audius" || cleanSource == "File HP"
        )
    }

    private fun ListeningHistoryEntity.toDomain(): MusicTrack {
        val cleanSource = if (sourceLabel == "Apple Music") "Deezer" else sourceLabel
        return MusicTrack(
            id, title, artist, album, artworkUrl, previewUrl, durationMs,
            genre, releaseDate, null, ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(title, artist) },
            cleanSource,
            isFullTrack = cleanSource == "Audius" || cleanSource == "File HP"
        )
    }

    private fun PlaylistTrackEntity.toDomain(): MusicTrack {
        val cleanSource = if (sourceLabel == "Apple Music") "Deezer" else sourceLabel
        return MusicTrack(
            trackId, title, artist, album, artworkUrl, previewUrl, durationMs,
            genre, releaseDate, null, ytMusicSearchUrl.ifBlank { buildYtMusicSearchUrl(title, artist) },
            cleanSource,
            isFullTrack = cleanSource == "Audius" || cleanSource == "File HP"
        )
    }
}
