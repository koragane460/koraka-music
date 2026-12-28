package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String = "",
    val previewUrl: String? = null,
    val durationMs: Long = 0L,
    val genre: String = "",
    val releaseDate: String = "",
    val appleMusicUrl: String? = null,
    val ytMusicSearchUrl: String = "",
    val sourceLabel: String = "Deezer",
    val trackNumber: Int? = null,
    val artistId: String? = null,
    val albumId: String? = null,
    val isFullTrack: Boolean = false,
    val youtubeVideoId: String? = null,
    val youtubeFallbackIds: List<String> = emptyList()
)

@Immutable
data class MusicAlbum(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String = "",
    val trackCount: Int = 0,
    val releaseDate: String = "",
    val genre: String = "",
    val sourceLabel: String = "Deezer"
)

@Immutable
data class MusicArtist(
    val id: String,
    val name: String,
    val pictureUrl: String = "",
    val fanCount: Int = 0,
    val albumCount: Int = 0,
    val sourceLabel: String = "Deezer"
)

@Immutable
data class LyricLine(
    val timestampMs: Long,
    val text: String
)

@Immutable
data class TrackLyrics(
    val plainLyrics: String = "",
    val syncedLines: List<LyricLine> = emptyList(),
    val instrumental: Boolean = false,
    val isEstimatedTiming: Boolean = false,
    val durationMs: Long = 0L,
    val suggestedChorusOffsetMs: Long = 0L,
    val sourceLabel: String = "LRCLIB",
    val translatedLines: List<String> = emptyList(),
    val translationLang: String = ""
)

@Immutable
data class LyricSearchHit(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val hasSynced: Boolean,
    val lyrics: TrackLyrics,
    val ytMusicSearchUrl: String
)

@Immutable
data class MusicPlaylist(
    val id: Long,
    val name: String,
    val description: String = "",
    val coverUrl: String = "",
    val trackCount: Int = 0,
    val createdAt: Long = 0L
)

enum class RepeatMode { OFF, ALL, ONE }

enum class LyricSyncMode(val label: String) {
    FULL_KARAOKE("Full Karaoke"),
    FOLLOW_AUDIO("Ikuti Audio")
}

enum class SearchFilter(val label: String) {
    SONGS("Lagu"),
    ALBUMS("Album"),
    ARTISTS("Artis")
}

@Immutable
data class PlayerState(
    val currentTrack: MusicTrack? = null,
    val queue: List<MusicTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val fullDurationMs: Long = 0L,
    val lyricPositionMs: Long = 0L,
    val lyricOffsetMs: Long = 0L,
    val lyricSyncMode: LyricSyncMode = LyricSyncMode.FOLLOW_AUDIO,
    val isLyricClockRunning: Boolean = false,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sleepTimerMinutes: Int? = null,
    val errorMessage: String? = null,
    val hasPlaybackError: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
