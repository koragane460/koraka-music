package com.example

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.components.DailyStreakGuideSheet
import com.example.ui.components.DailyStreakHomeBanner
import com.example.ui.screens.music.CollectionDetailScreen
import com.example.ui.screens.music.MusicHomeScreen
import com.example.ui.screens.music.NowPlayingScreen
import com.example.ui.screens.studio.PosterStudioScreen
import com.example.ui.theme.KorakaTheme
import com.example.ui.viewmodel.CollectionDetailState
import com.example.ui.viewmodel.MusicHomeUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KorakaScreenStabilityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_handlesDuplicateTrackAlbumAndArtistIds_withoutCrashing() {
        val dupTrack = MusicTrack(
            id = "dup_track_1",
            title = "Magnolia",
            artist = "Laufey",
            album = "A Matter of Time",
            durationMs = 210_000L,
            artworkUrl = ""
        )
        val dupAlbum = MusicAlbum(
            id = "dup_album_1",
            title = "Everything I Know About Love",
            artist = "Laufey"
        )
        val dupArtist = MusicArtist(
            id = "dup_artist_1",
            name = "Laufey"
        )
        val homeState = MusicHomeUiState(
            isLoading = false,
            fullAudioTracks = listOf(dupTrack, dupTrack),
            regionalChart = listOf(dupTrack, dupTrack),
            globalChart = listOf(dupTrack, dupTrack),
            topAlbums = listOf(dupAlbum, dupAlbum),
            topArtists = listOf(dupArtist, dupArtist),
            moodTracks = listOf(dupTrack, dupTrack)
        )

        composeRule.setContent {
            KorakaTheme {
                MusicHomeScreen(
                    uiState = homeState,
                    history = listOf(dupTrack, dupTrack),
                    likedIds = emptySet(),
                    playerState = PlayerState(currentTrack = dupTrack),
                    onRefresh = {},
                    onOpenSearch = {},
                    onOpenAiCurator = {},
                    onOpenGenre = { _, _, _ -> },
                    onMoodSelect = {},
                    onPlayMoodMix = {},
                    onPlayTrack = { _, _ -> },
                    onPlayTrackWithLyrics = { _, _ -> },
                    onLikeTrack = {},
                    onAddToPlaylist = {},
                    onArtistClick = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun nowPlayingScreen_rendersAllProvidersWithoutCrashing() {
        val track = MusicTrack(
            id = "np_1",
            title = "Magnolia",
            artist = "Magnolia Celebration",
            album = "Fantasia",
            durationMs = 205_000L,
            isFullTrack = true,
            sourceLabel = "YouTube"
        )
        composeRule.setContent {
            KorakaTheme {
                NowPlayingScreen(
                    playerState = PlayerState(currentTrack = track, isPlaying = false, queue = listOf(track)),
                    lyrics = null,
                    isLyricsLoading = false,
                    isLiked = false,
                    activeAudioProvider = "mirror",
                    onClose = {},
                    onPlayPause = {},
                    onNext = {},
                    onPrevious = {},
                    onSeek = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    onToggleLike = {},
                    onAddToPlaylist = {},
                    onPlayQueueItem = {},
                    onSetSleepTimer = {},
                    onSetLyricSyncMode = {},
                    onToggleLyricClock = {},
                    onSeekLyricTo = {},
                    onAdjustLyricOffset = {},
                    onJumpLyricToChorus = {},
                    onResetLyricTiming = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun streakBannerAndGuide_renderUnboxedChainWithoutCrashing() {
        composeRule.setContent {
            KorakaTheme {
                DailyStreakHomeBanner(streakDays = 35, onOpenGuide = {})
                DailyStreakGuideSheet(currentDays = 35, onDismiss = {})
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun collectionDetailArtist_rendersInlineVerifiedAndBioWithoutCrashing() {
        val artist = MusicArtist(id = "art_1", name = "Magnolia Celebration", fanCount = 86, albumCount = 9)
        val track = MusicTrack(id = "t_art", title = "Magnolia", artist = "Magnolia Celebration", durationMs = 190_000L)
        composeRule.setContent {
            KorakaTheme {
                CollectionDetailScreen(
                    detail = CollectionDetailState(
                        title = "Magnolia Celebration",
                        isArtist = true,
                        artist = artist,
                        tracks = listOf(track),
                        fanCount = 86,
                        albumCount = 9,
                        artistBio = "Magnolia Celebration adalah proyek musik indie atmosferik."
                    ),
                    likedIds = emptySet(),
                    playerState = PlayerState(),
                    onBack = {},
                    onPlayTrack = { _, _ -> },
                    onLikeTrack = {},
                    onAddToPlaylist = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun posterStudio_renders916CanvasWithoutCrashing() {
        val track = MusicTrack(id = "ps_1", title = "Secret Door", artist = "Arctic Monkeys", durationMs = 223_000L)
        composeRule.setContent {
            KorakaTheme {
                PosterStudioScreen(
                    availableTracks = listOf(track),
                    initialTrack = track,
                    initialLyricLine = "Fools on parade",
                    onClose = {},
                    onMessage = {}
                )
            }
        }
        composeRule.waitForIdle()
    }
}
