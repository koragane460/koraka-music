package com.example

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.ui.screens.music.MusicHomeScreen
import com.example.ui.theme.KorakaTheme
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
}
