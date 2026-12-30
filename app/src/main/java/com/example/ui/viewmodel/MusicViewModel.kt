package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.data.local.AudioSettings
import com.example.data.local.AudioSettingsRepository
import com.example.data.model.LyricSearchHit
import com.example.data.model.LyricSyncMode
import com.example.data.model.MusicAlbum
import com.example.data.model.MusicArtist
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.model.PlayerState
import com.example.data.model.RepeatMode
import com.example.data.model.SearchFilter
import com.example.data.model.TrackLyrics
import com.example.data.model.UiState
import com.example.data.remote.AiChatTurnInput
import com.example.data.remote.AiMusicRecommendationService
import com.example.data.remote.AiRecommendationResult
import com.example.data.remote.AiTrackSuggestion
import com.example.data.remote.GitHubReleaseInfo
import com.example.data.remote.GitHubUpdateChecker
import com.example.data.repository.ChatMessageItem
import com.example.data.repository.ChatRoomState
import com.example.data.repository.CloudSyncRepository
import com.example.data.repository.FriendListItem
import com.example.data.repository.FriendRequestItem
import com.example.data.repository.KorakaUserProfile
import com.example.data.repository.MusicRepository
import com.example.data.repository.SocialChatRepository
import android.app.Activity
import android.content.Intent
import com.example.data.local.KorakaInfoPost
import com.example.data.local.KorakaPersistedStoryMedia
import com.example.data.model.KorakaAudioProviders
import com.example.ui.auth.KorakaAuthValidation
import com.example.ui.auth.registerWithEmailPassword
import com.example.ui.auth.reloadAndCheckEmailVerified
import com.example.ui.auth.requestPhoneOtpCode
import com.example.ui.auth.sendPasswordResetEmail
import com.example.ui.auth.signInWithEmailPassword
import com.example.ui.auth.signInWithPhoneCredential
import com.example.ui.auth.verifyPhoneOtpCredential
import com.example.ui.screens.social.KorakaStoryItem
import com.example.ui.screens.social.KorakaStoryViewer
import com.example.ui.screens.social.PendingStoryUpload
import com.example.ui.screens.social.STORY_TTL_MS
import com.example.ui.screens.social.StorySlideDraft
import org.json.JSONArray
import org.json.JSONObject
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signInWithGoogleInteractive
import com.example.ui.auth.signOutGoogle
import com.example.ui.components.KorakaYouTubeBridge
import com.example.ui.island.DynamicIslandStyleConfig
import com.example.ui.island.KorakaPlaybackBridge
import com.example.ui.notifications.KorakaNotificationHelper
import com.example.ui.theme.korakaStringsFor
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MusicHomeUiState(
    val isLoading: Boolean = true,
    val isMoodLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedMood: String = "Pop Indonesia",
    val fullAudioTracks: List<MusicTrack> = emptyList(),
    val regionalChart: List<MusicTrack> = emptyList(),
    val globalChart: List<MusicTrack> = emptyList(),
    val topAlbums: List<MusicAlbum> = emptyList(),
    val topArtists: List<MusicArtist> = emptyList(),
    val moodTracks: List<MusicTrack> = emptyList()
)

data class CollectionDetailState(
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String = "",
    val isLoading: Boolean = false,
    val tracks: List<MusicTrack> = emptyList(),
    val playlistId: Long? = null,
    val metaLine: String = "",
    val isArtist: Boolean = false,
    val artist: MusicArtist? = null,
    val albums: List<MusicAlbum> = emptyList(),
    val fanCount: Int = 0,
    val albumCount: Int = 0,
    val artistBio: String = "",
    val isBioLoading: Boolean = false
)

data class AccountUiState(
    val user: FirebaseUser? = null,
    val korakaId: String = "",
    val korakaNumber: Int = 0,
    val isOwner: Boolean = false,
    val isKorakaIdLoading: Boolean = false,
    val korakaIdError: String? = null,
    val isAuthLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSyncLabel: String = "",
    val syncMessage: String? = null,
    val isError: Boolean = false
)

data class AiChatMessageItem(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val suggestions: List<AiTrackSuggestion> = emptyList(),
    val isError: Boolean = false
)

sealed interface AiCuratorUiState {
    data object Idle : AiCuratorUiState
    data object Loading : AiCuratorUiState
    data class Success(val result: AiRecommendationResult) : AiCuratorUiState
    data class Error(val message: String) : AiCuratorUiState
}

data class GenreDetailState(
    val isOpen: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val query: String = "",
    val isLoading: Boolean = false,
    val tracks: List<MusicTrack> = emptyList(),
    val artists: List<MusicArtist> = emptyList(),
    val errorMessage: String? = null
)

data class GitHubUpdateUiState(
    val isChecking: Boolean = false,
    val release: GitHubReleaseInfo? = null,
    val statusMessage: String? = null,
    val isError: Boolean = false,
    val showDialog: Boolean = false
)

class MusicViewModel(
    application: Application,
    private val repository: MusicRepository,
    private val audioSettingsRepository: AudioSettingsRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    private val socialChatRepository: SocialChatRepository,
    private val aiMusicService: AiMusicRecommendationService,
    private val gitHubUpdateChecker: GitHubUpdateChecker
) : AndroidViewModel(application) {

    private val exoPlayer: ExoPlayer = buildHardenedExoPlayer(application)

    @OptIn(UnstableApi::class)
    private fun buildHardenedExoPlayer(context: Context): ExoPlayer {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")
            .setConnectTimeoutMs(20_000)
            .setReadTimeoutMs(20_000)
            .setAllowCrossProtocolRedirects(true)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(25_000, 60_000, 2_500, 5_000)
            .build()
        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .setLoadControl(loadControl)
            .build()
    }

    private var bassBoost: BassBoost? = null
    private var equalizer: Equalizer? = null
    private var virtualizer: Virtualizer? = null
    private var attachedAudioSessionId: Int = 0

    private val _activeAudioProvider = MutableStateFlow("direct")
    val activeAudioProvider: StateFlow<String> = _activeAudioProvider.asStateFlow()

    private val _homeState = MutableStateFlow(MusicHomeUiState())
    val homeState: StateFlow<MusicHomeUiState> = _homeState.asStateFlow()

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _lyricsState = MutableStateFlow<TrackLyrics?>(null)
    val lyricsState: StateFlow<TrackLyrics?> = _lyricsState.asStateFlow()

    private val _isLyricsLoading = MutableStateFlow(false)
    val isLyricsLoading: StateFlow<Boolean> = _isLyricsLoading.asStateFlow()

    // Audio Settings (DataStore)
    val audioSettings: StateFlow<AudioSettings> = audioSettingsRepository.settingsFlow
        .catch { emit(AudioSettings()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioSettings())

    private fun isFirebaseReady(): Boolean =
        FirebaseApp.getApps(getApplication()).isNotEmpty()

    private fun safeCurrentUser(): FirebaseUser? =
        if (isFirebaseReady()) runCatching { Firebase.auth.currentUser }.getOrNull() else null

    // Account & Cloud Sync (Firebase)
    private val _accountState = MutableStateFlow(AccountUiState(user = safeCurrentUser()))
    val accountState: StateFlow<AccountUiState> = _accountState.asStateFlow()

    // Library (Room)
    val likedTracks: StateFlow<List<MusicTrack>> = repository.likedTracksFlow
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyTracks: StateFlow<List<MusicTrack>> = repository.historyFlow
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<MusicPlaylist>> = repository.playlistsFlow
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followedArtists: StateFlow<List<MusicArtist>> = audioSettingsRepository.followedArtistsFlow
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isTranslatingLyrics = MutableStateFlow(false)
    val isTranslatingLyrics: StateFlow<Boolean> = _isTranslatingLyrics.asStateFlow()

    private val _localTracks = MutableStateFlow<List<MusicTrack>>(emptyList())
    val localTracks: StateFlow<List<MusicTrack>> = _localTracks.asStateFlow()

    val isYouTubeApiConfigured: Boolean
        get() = repository.isYouTubeApiConfigured()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter.SONGS)
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    private val _recentSearches = MutableStateFlow(
        listOf("Lo-Fi", "Electronic", "Pop", "Tulus", "Bernadya", "Chill")
    )
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _songResults = MutableStateFlow<UiState<List<MusicTrack>>>(UiState.Success(emptyList()))
    val songResults: StateFlow<UiState<List<MusicTrack>>> = _songResults.asStateFlow()

    private val _albumResults = MutableStateFlow<UiState<List<MusicAlbum>>>(UiState.Success(emptyList()))
    val albumResults: StateFlow<UiState<List<MusicAlbum>>> = _albumResults.asStateFlow()

    private val _artistResults = MutableStateFlow<UiState<List<MusicArtist>>>(UiState.Success(emptyList()))
    val artistResults: StateFlow<UiState<List<MusicArtist>>> = _artistResults.asStateFlow()

    // Lyrics Hub (Tab 3)
    private val _lyricsHubQuery = MutableStateFlow("")
    val lyricsHubQuery: StateFlow<String> = _lyricsHubQuery.asStateFlow()

    private val _lyricsHubResults = MutableStateFlow<UiState<List<LyricSearchHit>>>(UiState.Success(emptyList()))
    val lyricsHubResults: StateFlow<UiState<List<LyricSearchHit>>> = _lyricsHubResults.asStateFlow()

    private val _selectedLyricsHit = MutableStateFlow<LyricSearchHit?>(null)
    val selectedLyricsHit: StateFlow<LyricSearchHit?> = _selectedLyricsHit.asStateFlow()

    // Detail (Album / Artist / Playlist)
    private val _collectionDetail = MutableStateFlow(CollectionDetailState())
    val collectionDetail: StateFlow<CollectionDetailState> = _collectionDetail.asStateFlow()

    // AI Curator & Chat (Firebase AI Logic Gemini)
    private val _aiCuratorState = MutableStateFlow<AiCuratorUiState>(AiCuratorUiState.Idle)
    val aiCuratorState: StateFlow<AiCuratorUiState> = _aiCuratorState.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessageItem>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessageItem>> = _aiChatMessages.asStateFlow()

    private val _isAiResponding = MutableStateFlow(false)
    val isAiResponding: StateFlow<Boolean> = _isAiResponding.asStateFlow()

    private val _aiResolvingTrackTitle = MutableStateFlow<String?>(null)
    val aiResolvingTrackTitle: StateFlow<String?> = _aiResolvingTrackTitle.asStateFlow()

    // Social Friends & Real-Time Chat
    private val _friendsList = MutableStateFlow<List<FriendListItem>>(emptyList())
    val friendsList: StateFlow<List<FriendListItem>> = _friendsList.asStateFlow()

    private val _incomingFriendRequests = MutableStateFlow<List<FriendRequestItem>>(emptyList())
    val incomingFriendRequests: StateFlow<List<FriendRequestItem>> = _incomingFriendRequests.asStateFlow()

    private val _suggestedUsers = MutableStateFlow<List<KorakaUserProfile>>(emptyList())
    val suggestedUsers: StateFlow<List<KorakaUserProfile>> = _suggestedUsers.asStateFlow()

    private val _stories = MutableStateFlow<List<KorakaStoryItem>>(emptyList())
    val stories: StateFlow<List<KorakaStoryItem>> = _stories.asStateFlow()

    private val _pendingStoryUploads = MutableStateFlow<List<PendingStoryUpload>>(emptyList())
    val pendingStoryUploads: StateFlow<List<PendingStoryUpload>> = _pendingStoryUploads.asStateFlow()

    private val _userSearchResults = MutableStateFlow<UiState<List<KorakaUserProfile>>>(UiState.Success(emptyList()))
    val userSearchResults: StateFlow<UiState<List<KorakaUserProfile>>> = _userSearchResults.asStateFlow()

    private val _activeChatFriend = MutableStateFlow<FriendListItem?>(null)
    val activeChatFriend: StateFlow<FriendListItem?> = _activeChatFriend.asStateFlow()

    private val _activeChatRoom = MutableStateFlow<ChatRoomState?>(null)
    val activeChatRoom: StateFlow<ChatRoomState?> = _activeChatRoom.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<List<ChatMessageItem>>(emptyList())
    val activeChatMessages: StateFlow<List<ChatMessageItem>> = _activeChatMessages.asStateFlow()

    private val _socialNotice = MutableStateFlow<String?>(null)
    val socialNotice: StateFlow<String?> = _socialNotice.asStateFlow()

    private val _liveFriendStreaks = MutableStateFlow<Map<String, Int>>(emptyMap())
    val friendStreaks: StateFlow<Map<String, Int>> = combine(
        audioSettings,
        _liveFriendStreaks
    ) { settings, live ->
        val merged = settings.friendStreaksMap.toMutableMap()
        live.forEach { (uid, days) ->
            merged[uid] = maxOf(merged[uid] ?: 0, days)
        }
        merged
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _focusMinutesRemaining = MutableStateFlow<Int?>(null)
    val focusMinutesRemaining: StateFlow<Int?> = _focusMinutesRemaining.asStateFlow()

    // Interactive Genre Detail
    private val _genreDetailState = MutableStateFlow(GenreDetailState())
    val genreDetailState: StateFlow<GenreDetailState> = _genreDetailState.asStateFlow()

    // GitHub Release Update Checker
    private val _updateState = MutableStateFlow(GitHubUpdateUiState())
    val updateState: StateFlow<GitHubUpdateUiState> = _updateState.asStateFlow()

    private var searchJob: Job? = null
    private var lyricsHubJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var focusTimerJob: Job? = null
    private var playlistTracksJob: Job? = null
    private var lyricsJob: Job? = null
    private var translateJob: Job? = null
    private var aiJob: Job? = null
    private var genreJob: Job? = null
    private var profileJob: Job? = null
    private var friendsJob: Job? = null
    private var friendRequestsJob: Job? = null
    private var appConfigJob: Job? = null
    private var chatRoomJob: Job? = null
    private var chatMessagesJob: Job? = null
    private var peerProfileJob: Job? = null
    private var userSearchJob: Job? = null
    private var silentSignInJob: Job? = null
    private var lastLyricTickMs: Long = 0L
    private var hasSeededFriendsForNotif: Boolean = false
    private val knownFriendMessageTimestamps = mutableMapOf<String, Long>()
    private var lastNotifiedUpdateTag: String? = null
    private var autoRetryCount: Int = 0
    private var lastRetriedTrackId: String? = null
    private var autoRetryJob: Job? = null
    private var autoSyncJob: Job? = null
    private var lastAutoSyncAttemptMs: Long = 0L
    private var lastBridgeTickKey: String = ""
    private var listeningMsAccumulator: Long = 0L
    private var onlineMsAccumulator: Long = 0L
    private var isAppForegrounded: Boolean = true
    private var lastStatsFlushMs: Long = 0L
    private var lastYtTickWallMs: Long = 0L

    @Volatile
    private var isYouTubeActive: Boolean = false
    private var loadedExoTrackId: String? = null
    private val mirrorFallbackTriedIds = mutableSetOf<String>()

    private val storiesPrefs by lazy {
        getApplication<Application>().getSharedPreferences("koraka_stories_v1", Context.MODE_PRIVATE)
    }

    private val demoChatPrefs by lazy {
        getApplication<Application>().getSharedPreferences("koraka_demo_chat_v1", Context.MODE_PRIVATE)
    }

    private val chatMediaPrefs by lazy {
        getApplication<Application>().getSharedPreferences("koraka_chat_media_v1", Context.MODE_PRIVATE)
    }

    init {
        runCatching { KorakaNotificationHelper.ensureChannels(application) }
        setupDynamicIslandBridge()
        setupPlayerListener()
        observeAudioSettings()
        startProgressTicker()
        loadHomeFeed()
        runCatching { loadPersistedStories() }
        _suggestedUsers.value = listOf(demoFriendProfile())
        runCatching { refreshDemoFriendInListIfJoined() }
        viewModelScope.launch {
            runCatching {
                audioSettingsRepository.ensureFirstJoinedRecorded()
                audioSettingsRepository.recordDailyListeningStreak()
            }
        }
        safeCurrentUser()?.uid?.let { uid ->
            startSocialObservers(uid)
        }
    }

    private fun setupDynamicIslandBridge() {
        KorakaPlaybackBridge.onPlayPause = { togglePlayPause() }
        KorakaPlaybackBridge.onRetry = { retryCurrentTrack() }
        KorakaPlaybackBridge.onNext = { skipNext() }
        KorakaPlaybackBridge.onPrevious = { skipPrevious() }
        KorakaPlaybackBridge.onStopTotal = { stopPlaybackTotal() }

        KorakaYouTubeBridge.onProgress = { posMs, durMs, isPlaying, isBuffering ->
            if (isYouTubeActive) {
                onYouTubeProgress(posMs, durMs, isPlaying, isBuffering)
            }
        }
        KorakaYouTubeBridge.onEnded = {
            if (isYouTubeActive) {
                onYouTubeEnded()
            }
        }
        KorakaYouTubeBridge.onAllCandidatesFailed = {
            if (isYouTubeActive) {
                fallbackToAudioPreview(autoPlay = true)
            }
        }
    }

    private fun resolveActiveLyricLine(state: PlayerState): String {
        val lyrics = _lyricsState.value ?: return ""
        val lines = lyrics.syncedLines
        if (lines.isEmpty()) return ""
        val targetMs = when (state.lyricSyncMode) {
            LyricSyncMode.FOLLOW_AUDIO -> {
                if (state.positionMs <= 0L) return ""
                (state.positionMs + state.lyricOffsetMs).coerceAtLeast(0L)
            }
            LyricSyncMode.FULL_KARAOKE -> {
                if (state.lyricPositionMs <= 0L) return ""
                state.lyricPositionMs
            }
        }
        var bestText = ""
        for (i in lines.indices) {
            if (lines[i].timestampMs <= targetMs) {
                bestText = lines[i].text
            } else {
                break
            }
        }
        val trimmed = bestText.trim()
        val isInstrumentalMarker = trimmed.isBlank() ||
            trimmed.equals("♪", ignoreCase = true) ||
            trimmed == "🎵" ||
            trimmed == "🎶" ||
            trimmed.equals("[instrumental]", ignoreCase = true) ||
            trimmed.equals("(instrumental)", ignoreCase = true) ||
            trimmed.equals("instrumental", ignoreCase = true)
        return if (isInstrumentalMarker) "♪" else trimmed
    }

    private fun syncBridgeFromState(
        state: PlayerState = _playerState.value,
        settings: AudioSettings = audioSettings.value
    ) {
        val tr = state.currentTrack
        val effectiveDur = maxOf(state.durationMs, state.fullDurationMs)
        val style = DynamicIslandStyleConfig(
            enabled = settings.dynamicIslandEnabled,
            backgroundHex = settings.dynamicIslandColorHex,
            accentHex = settings.dynamicIslandAccentHex,
            sizePreset = settings.dynamicIslandSize,
            spinSpeed = settings.dynamicIslandSpinSpeed,
            showTime = settings.dynamicIslandShowTime,
            opacity = settings.dynamicIslandOpacity.coerceIn(0.80f, 1.0f)
        )
        val activeLyric = if (tr != null) resolveActiveLyricLine(state) else ""
        KorakaPlaybackBridge.updateSnapshot {
            it.copy(
                hasTrack = tr != null,
                trackId = tr?.id.orEmpty(),
                title = tr?.title.orEmpty(),
                artist = tr?.artist.orEmpty(),
                artworkUrl = tr?.artworkUrl.orEmpty(),
                currentLyricLine = activeLyric,
                positionMs = state.positionMs,
                durationMs = effectiveDur,
                isPlaying = state.isPlaying,
                isBuffering = state.isBuffering,
                hasError = state.hasPlaybackError || state.errorMessage != null,
                style = style
            )
        }
    }

    @OptIn(UnstableApi::class)
    private fun observeAudioSettings() {
        viewModelScope.launch {
            audioSettings.collect { settings ->
                runCatching {
                    exoPlayer.setPlaybackParameters(PlaybackParameters(settings.playbackSpeed, settings.playbackPitch))
                    exoPlayer.volume = settings.playerVolume.coerceIn(0.1f, 1.0f)
                    exoPlayer.skipSilenceEnabled = settings.skipSilence
                }
                applyAudioEffects(settings)
                syncBridgeFromState(settings = settings)
                if (!settings.dynamicIslandEnabled) {
                    KorakaPlaybackBridge.syncOverlayService(getApplication(), showWhenBackgrounded = false)
                }
                if (settings.lastSyncTimeMs > 0L) {
                    runCatching {
                        val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                        _accountState.update {
                            it.copy(lastSyncLabel = fmt.format(Date(settings.lastSyncTimeMs)))
                        }
                    }
                }
            }
        }
    }

    private fun ensureAudioEffectsAttached() {
        val sessionId = runCatching { exoPlayer.audioSessionId }.getOrDefault(0)
        if (sessionId == 0 || sessionId == attachedAudioSessionId) return
        releaseAudioEffects()
        attachedAudioSessionId = sessionId
        runCatching {
            bassBoost = BassBoost(0, sessionId).apply { enabled = true }
        }
        runCatching {
            equalizer = Equalizer(0, sessionId).apply { enabled = true }
        }
        runCatching {
            virtualizer = Virtualizer(0, sessionId).apply { enabled = true }
        }
        applyAudioEffects(audioSettings.value)
    }

    private fun applyAudioEffects(settings: AudioSettings) {
        runCatching {
            bassBoost?.let { bb ->
                if (bb.strengthSupported) {
                    bb.setStrength(settings.bassBoostStrength.coerceIn(0, 1000).toShort())
                }
                bb.enabled = settings.bassBoostStrength > 0
            }
        }
        runCatching {
            virtualizer?.let { vz ->
                if (vz.strengthSupported) {
                    vz.setStrength(settings.virtualizerStrength.coerceIn(0, 1000).toShort())
                }
                vz.enabled = settings.virtualizerStrength > 0
            }
        }
        runCatching {
            equalizer?.let { eq ->
                val bands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val min = range.getOrNull(0)?.toInt() ?: -1500
                val max = range.getOrNull(1)?.toInt() ?: 1500
                for (i in 0 until bands) {
                    val freqHz = eq.getCenterFreq(i.toShort()) / 1000
                    val level = when (settings.equalizerPreset) {
                        "Bass" -> when {
                            freqHz <= 150 -> (max * 0.65f).toInt()
                            freqHz <= 400 -> (max * 0.35f).toInt()
                            else -> 0
                        }
                        "Vocal" -> when {
                            freqHz in 500..3000 -> (max * 0.5f).toInt()
                            freqHz <= 150 -> (min * 0.15f).toInt()
                            else -> 0
                        }
                        "Night" -> when {
                            freqHz <= 200 -> (min * 0.25f).toInt()
                            freqHz >= 4000 -> (min * 0.3f).toInt()
                            else -> (max * 0.15f).toInt()
                        }
                        "Pop" -> when {
                            freqHz <= 150 -> (max * 0.25f).toInt()
                            freqHz in 800..2500 -> (max * 0.35f).toInt()
                            freqHz >= 6000 -> (max * 0.3f).toInt()
                            else -> 0
                        }
                        "Rock" -> when {
                            freqHz <= 200 -> (max * 0.45f).toInt()
                            freqHz in 500..1500 -> (min * 0.15f).toInt()
                            freqHz >= 4000 -> (max * 0.4f).toInt()
                            else -> 0
                        }
                        else -> 0
                    }
                    eq.setBandLevel(i.toShort(), level.coerceIn(min, max).toShort())
                }
            }
        }
    }

    private fun releaseAudioEffects() {
        runCatching { bassBoost?.release() }
        runCatching { equalizer?.release() }
        runCatching { virtualizer?.release() }
        bassBoost = null
        equalizer = null
        virtualizer = null
        attachedAudioSessionId = 0
    }

    private fun setupPlayerListener() {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    ensureAudioEffectsAttached()
                    autoRetryCount = 0
                }
                _playerState.update {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        hasPlaybackError = if (playbackState == Player.STATE_READY) false else it.hasPlaybackError,
                        errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage,
                        durationMs = if (playbackState == Player.STATE_READY) {
                            exoPlayer.duration.coerceAtLeast(0L)
                        } else it.durationMs
                    )
                }
                syncBridgeFromState()
                if (playbackState == Player.STATE_ENDED) {
                    onTrackEnded()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playerState.update {
                    it.copy(
                        isPlaying = isPlaying,
                        hasPlaybackError = if (isPlaying) false else it.hasPlaybackError
                    )
                }
                syncBridgeFromState()
            }

            override fun onPlayerError(error: PlaybackException) {
                val track = _playerState.value.currentTrack
                val trackId = track?.id
                if (!trackId.isNullOrBlank() && lastRetriedTrackId == trackId && autoRetryCount < 1 && exoPlayer.mediaItemCount > 0) {
                    autoRetryCount += 1
                    _playerState.update {
                        it.copy(
                            isBuffering = true,
                            hasPlaybackError = false,
                            errorMessage = null
                        )
                    }
                    syncBridgeFromState()
                    autoRetryJob?.cancel()
                    autoRetryJob = viewModelScope.launch {
                        delay(650)
                        if (_playerState.value.currentTrack?.id == trackId && !isYouTubeActive) {
                            runCatching {
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                                exoPlayer.play()
                            }
                        }
                    }
                    return
                }
                if (track != null && !trackId.isNullOrBlank() && mirrorFallbackTriedIds.add(trackId)) {
                    autoRetryJob?.cancel()
                    autoRetryJob = viewModelScope.launch {
                        _playerState.update {
                            it.copy(isBuffering = true, hasPlaybackError = false, errorMessage = null)
                        }
                        syncBridgeFromState()
                        val mirrorUrl = runCatching { repository.resolveFullAudioMirrorUrl(track) }.getOrNull()
                        if (!mirrorUrl.isNullOrBlank() && _playerState.value.currentTrack?.id == trackId && !isYouTubeActive) {
                            _activeAudioProvider.value = "mirror"
                            loadedExoTrackId = trackId
                            runCatching {
                                exoPlayer.setMediaItem(MediaItem.fromUri(mirrorUrl))
                                exoPlayer.setPlaybackParameters(
                                    PlaybackParameters(
                                        audioSettings.value.playbackSpeed,
                                        audioSettings.value.playbackPitch
                                    )
                                )
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                            }.onSuccess {
                                return@launch
                            }
                        }
                        _playerState.update {
                            it.copy(
                                isBuffering = false,
                                isPlaying = false,
                                hasPlaybackError = true,
                                errorMessage = "Audio terhenti karena koneksi. Ketuk tombol ulangi."
                            )
                        }
                        syncBridgeFromState()
                    }
                    return
                }
                _playerState.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        hasPlaybackError = true,
                        errorMessage = "Audio terhenti karena koneksi. Ketuk tombol ulangi."
                    )
                }
                syncBridgeFromState()
            }
        })
    }

    private fun startProgressTicker() {
        viewModelScope.launch {
            lastLyricTickMs = System.currentTimeMillis()
            while (true) {
                val now = System.currentTimeMillis()
                val delta = (now - lastLyricTickMs).coerceIn(0L, 1000L)
                lastLyricTickMs = now

                if (isYouTubeActive) {
                    delay(120)
                    continue
                }

                val current = _playerState.value
                val playerPlaying = runCatching { exoPlayer.isPlaying }.getOrDefault(false)
                if (isAppForegrounded) {
                    onlineMsAccumulator += delta
                }
                if (playerPlaying) {
                    listeningMsAccumulator += delta
                }
                if (now - lastStatsFlushMs >= 5_000L && (listeningMsAccumulator >= 1_000L || onlineMsAccumulator >= 3_000L)) {
                    val listenChunk = listeningMsAccumulator
                    val onlineChunk = onlineMsAccumulator
                    val trackForStat = current.currentTrack
                    listeningMsAccumulator = 0L
                    onlineMsAccumulator = 0L
                    lastStatsFlushMs = now
                    viewModelScope.launch {
                        if (onlineChunk > 0L) audioSettingsRepository.addAppOnlineDuration(onlineChunk)
                        if (listenChunk > 0L) {
                            audioSettingsRepository.addListeningDuration(listenChunk)
                            if (trackForStat != null) {
                                audioSettingsRepository.recordTrackPlayStat(
                                    trackId = trackForStat.id,
                                    title = trackForStat.title,
                                    artist = trackForStat.artist,
                                    artworkUrl = trackForStat.artworkUrl,
                                    incrementCount = false,
                                    addMs = listenChunk
                                )
                            }
                        }
                    }
                }
                val audioPos = if (playerPlaying || current.isBuffering) {
                    runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(current.positionMs)
                } else current.positionMs
                val audioDur = runCatching { exoPlayer.duration.coerceAtLeast(current.durationMs) }.getOrDefault(current.durationMs)
                val fullDur = current.fullDurationMs.coerceAtLeast(audioDur)

                val nextLyricPos = when (current.lyricSyncMode) {
                    LyricSyncMode.FOLLOW_AUDIO -> {
                        (audioPos + current.lyricOffsetMs).coerceIn(0L, fullDur.coerceAtLeast(1L))
                    }
                    LyricSyncMode.FULL_KARAOKE -> {
                        if (current.isLyricClockRunning && fullDur > 0L) {
                            (current.lyricPositionMs + delta).coerceAtMost(fullDur)
                        } else current.lyricPositionMs
                    }
                }

                val stillRunning = if (
                    current.lyricSyncMode == LyricSyncMode.FULL_KARAOKE &&
                    current.isLyricClockRunning &&
                    fullDur > 0L &&
                    nextLyricPos >= fullDur
                ) false else current.isLyricClockRunning

                if (playerPlaying ||
                    current.isBuffering ||
                    current.isLyricClockRunning ||
                    current.lyricSyncMode == LyricSyncMode.FOLLOW_AUDIO && nextLyricPos != current.lyricPositionMs
                ) {
                    _playerState.update {
                        it.copy(
                            positionMs = audioPos,
                            durationMs = audioDur,
                            lyricPositionMs = nextLyricPos,
                            isLyricClockRunning = stillRunning
                        )
                    }
                    val tickKey = "${current.currentTrack?.id}|${audioPos / 400}|${current.isPlaying}|${current.isBuffering}|${current.hasPlaybackError}"
                    if (tickKey != lastBridgeTickKey) {
                        lastBridgeTickKey = tickKey
                        syncBridgeFromState()
                    }
                }
                delay(80)
            }
        }
    }

    fun setYouTubePlaybackActive(active: Boolean) {
        isYouTubeActive = active
        if (active) {
            runCatching {
                exoPlayer.playWhenReady = false
                exoPlayer.pause()
            }
            _playerState.update { it.copy(isBuffering = false, errorMessage = null) }
        }
    }

    fun fallbackToAudioPreview(autoPlay: Boolean = true) {
        val current = _playerState.value.currentTrack ?: return
        isYouTubeActive = false
        val hasLoadedItem = loadedExoTrackId == current.id && runCatching { exoPlayer.mediaItemCount > 0 }.getOrDefault(false)
        if (hasLoadedItem) {
            if (autoPlay) {
                runCatching {
                    exoPlayer.playWhenReady = true
                    exoPlayer.play()
                }
            }
            _playerState.update { it.copy(errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _playerState.update { it.copy(isBuffering = true, errorMessage = null, positionMs = 0L) }
            val resolved = runCatching {
                if (!current.previewUrl.isNullOrBlank()) current else repository.resolvePlayableTrack(current)
            }.getOrDefault(current)

            // Try full-duration Piped/Invidious audio mirror BEFORE falling back to 30s preview
            val mirrorUrl = if (audioSettings.value.prioritizeFullDuration) {
                runCatching { repository.resolveFullAudioMirrorUrl(resolved) }.getOrNull()
            } else null

            val streamUrl = mirrorUrl ?: resolved.previewUrl
            if (streamUrl.isNullOrBlank()) {
                _activeAudioProvider.value = "direct"
                _playerState.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        hasPlaybackError = true,
                        errorMessage = "Audio stream tidak tersedia saat ini. Lirik tetap ditampilkan."
                    )
                }
                return@launch
            }
            _activeAudioProvider.value = if (!mirrorUrl.isNullOrBlank()) "mirror" else "direct"
            val effectiveTrack = if (!mirrorUrl.isNullOrBlank()) {
                resolved.copy(isFullTrack = true)
            } else {
                resolved
            }
            loadedExoTrackId = effectiveTrack.id
            val exoOk = runCatching {
                exoPlayer.setMediaItem(MediaItem.fromUri(streamUrl))
                exoPlayer.setPlaybackParameters(
                    PlaybackParameters(
                        audioSettings.value.playbackSpeed,
                        audioSettings.value.playbackPitch
                    )
                )
                exoPlayer.prepare()
                exoPlayer.playWhenReady = autoPlay
            }.isSuccess
            _playerState.update {
                it.copy(
                    currentTrack = effectiveTrack,
                    isBuffering = if (exoOk) it.isBuffering else false,
                    hasPlaybackError = !exoOk,
                    errorMessage = if (exoOk) null else "Gagal memuat stream audio."
                )
            }
            syncBridgeFromState()
        }
    }

    fun onYouTubeProgress(positionMs: Long, durationMs: Long, isPlaying: Boolean, isBuffering: Boolean = false) {
        if (!isYouTubeActive) return
        val nowWall = System.currentTimeMillis()
        if (isPlaying && lastYtTickWallMs > 0L) {
            val deltaYt = (nowWall - lastYtTickWallMs).coerceIn(0L, 1200L)
            listeningMsAccumulator += deltaYt
            if (nowWall - lastStatsFlushMs >= 5_000L && listeningMsAccumulator >= 1_000L) {
                val chunk = listeningMsAccumulator
                val onlineChunk = onlineMsAccumulator
                val tr = _playerState.value.currentTrack
                listeningMsAccumulator = 0L
                onlineMsAccumulator = 0L
                lastStatsFlushMs = nowWall
                viewModelScope.launch {
                    if (onlineChunk > 0L) audioSettingsRepository.addAppOnlineDuration(onlineChunk)
                    audioSettingsRepository.addListeningDuration(chunk)
                    if (tr != null) {
                        audioSettingsRepository.recordTrackPlayStat(
                            trackId = tr.id,
                            title = tr.title,
                            artist = tr.artist,
                            artworkUrl = tr.artworkUrl,
                            incrementCount = false,
                            addMs = chunk
                        )
                    }
                }
            }
        }
        lastYtTickWallMs = nowWall
        _playerState.update { current ->
            val effectiveDur = if (durationMs > 0L) durationMs else current.durationMs
            // Strictly gate lyric advancement until actual playback starts (position > 0 or playing)
            val safeLyricPos = if (isPlaying && positionMs > 0L) {
                (positionMs + current.lyricOffsetMs).coerceIn(0L, effectiveDur.coerceAtLeast(1L))
            } else {
                if (positionMs == 0L) 0L else current.lyricPositionMs
            }
            current.copy(
                positionMs = positionMs,
                durationMs = effectiveDur,
                fullDurationMs = if (effectiveDur > 35_000L) maxOf(effectiveDur, current.fullDurationMs) else current.fullDurationMs,
                lyricPositionMs = safeLyricPos,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                hasPlaybackError = false,
                errorMessage = null
            )
        }
        val stateNow = _playerState.value
        val tickKey = "${stateNow.currentTrack?.id}|${positionMs / 350}|$isPlaying|$isBuffering|false"
        if (tickKey != lastBridgeTickKey) {
            lastBridgeTickKey = tickKey
            syncBridgeFromState(stateNow)
        }
    }

    fun onYouTubeEnded() {
        if (!isYouTubeActive) return
        onTrackEnded()
    }

    fun loadHomeFeed() {
        viewModelScope.launch {
            _homeState.update { it.copy(isLoading = true, errorMessage = null) }
            val regionQuery = when (audioSettings.value.catalogRegion) {
                "Jepang" -> "jpop anime hits"
                "Korea" -> "kpop hits"
                "Barat" -> "pop hits billboard"
                "Global" -> "top global hits"
                else -> "pop indonesia hits"
            }
            val fullAudioDef = async { repository.fetchAudiusTrending() }
            val regionalDef = async { repository.fetchRegionalTrendingTracks(regionQuery) }
            val globalDef = async { repository.fetchDeezerGlobalChart() }
            val albumsDef = async { repository.fetchTrendingAlbums() }
            val artistsDef = async { repository.fetchDeezerTopArtists() }
            val moodDef = async { repository.fetchGenreTracks(_homeState.value.selectedMood) }

            val fullAudio = fullAudioDef.await().getOrDefault(emptyList())
            val regional = regionalDef.await().getOrDefault(emptyList())
            val global = globalDef.await().getOrDefault(emptyList())
            val albums = albumsDef.await().getOrDefault(emptyList())
            val artists = artistsDef.await().getOrDefault(emptyList())
            val mood = moodDef.await().getOrDefault(emptyList())

            val err = if (fullAudio.isEmpty() && regional.isEmpty() && global.isEmpty() && mood.isEmpty()) {
                "Katalog musik belum dapat dimuat. Periksa koneksi internet."
            } else null

            val saver = audioSettings.value.dataSaverMode
            _homeState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = err,
                    fullAudioTracks = if (saver) fullAudio.take(6) else fullAudio,
                    regionalChart = if (saver) regional.take(6) else regional,
                    globalChart = if (saver) global.take(5) else global,
                    topAlbums = if (saver) albums.take(6) else albums,
                    topArtists = if (saver) artists.take(6) else artists,
                    moodTracks = if (saver) mood.take(5) else mood
                )
            }
        }
    }

    private fun startSocialObservers(uid: String) {
        if (!isFirebaseReady()) return
        profileJob?.cancel()
        friendsJob?.cancel()
        friendRequestsJob?.cancel()
        appConfigJob?.cancel()

        val cached = socialChatRepository.getCachedUserProfile(uid)
        _accountState.update {
            it.copy(
                korakaId = cached?.korakaId ?: it.korakaId,
                korakaNumber = cached?.korakaNumber ?: it.korakaNumber,
                isOwner = cached?.isOwner ?: it.isOwner,
                isKorakaIdLoading = cached == null,
                korakaIdError = null
            )
        }
        viewModelScope.launch {
            socialChatRepository.ensureCurrentUserProfile()
                .onSuccess { profile ->
                    _accountState.update {
                        it.copy(
                            korakaId = profile.korakaId,
                            korakaNumber = profile.korakaNumber,
                            isOwner = profile.isOwner,
                            isKorakaIdLoading = false,
                            korakaIdError = null
                        )
                    }
                }
                .onFailure { err ->
                    val raw = err.message.orEmpty()
                    val friendly = when {
                        raw.contains("NOT_FOUND", ignoreCase = true) ||
                            raw.contains("database", ignoreCase = true) ->
                            "Firestore (default) belum diaktifkan di Firebase Console."
                        raw.contains("PERMISSION_DENIED", ignoreCase = true) ->
                            "Akses Firestore ditolak. Periksa Firestore Rules di Firebase Console."
                        raw.contains("UNAVAILABLE", ignoreCase = true) ||
                            raw.contains("network", ignoreCase = true) ->
                            "Koneksi gagal. Ketuk muat ulang untuk mengambil Koraka ID."
                        else -> "Koraka ID belum termuat. Ketuk muat ulang."
                    }
                    _accountState.update {
                        it.copy(
                            isKorakaIdLoading = false,
                            korakaIdError = friendly
                        )
                    }
                }
            socialChatRepository.markIncomingChatsDelivered(uid)
        }

        profileJob = viewModelScope.launch {
            socialChatRepository.observeCurrentUserProfile(uid)
                .catch { }
                .collect { profile ->
                    if (profile != null) {
                        _accountState.update {
                            it.copy(
                                korakaId = profile.korakaId,
                                korakaNumber = profile.korakaNumber,
                                isOwner = profile.isOwner,
                                isKorakaIdLoading = false,
                                korakaIdError = null
                            )
                        }
                    }
                }
        }

        friendsJob = viewModelScope.launch {
            socialChatRepository.observeFriendsAndChats(uid)
                .catch { }
                .collect { list ->
                    val mergedWithDemo = mergeWithDemoFriend(list)
                    _friendsList.value = mergedWithDemo
                    if (!hasSeededFriendsForNotif) {
                        hasSeededFriendsForNotif = true
                        list.forEach { friend ->
                            knownFriendMessageTimestamps[friend.friendUid] = friend.lastMessageAtMs
                        }
                    } else {
                        val strings = korakaStringsFor(audioSettings.value.appLanguageCode)
                        list.forEach { friend ->
                            val prevTs = knownFriendMessageTimestamps[friend.friendUid] ?: 0L
                            if (friend.lastMessageAtMs > prevTs &&
                                friend.lastSenderUid == friend.friendUid &&
                                _activeChatFriend.value?.friendUid != friend.friendUid
                            ) {
                                KorakaNotificationHelper.notifyFriendMessage(
                                    context = getApplication(),
                                    friendUid = friend.friendUid,
                                    friendName = friend.friendName,
                                    korakaId = friend.friendKorakaId,
                                    messageText = friend.lastMessage,
                                    fallbackText = strings.notifNewMessageFallback
                                )
                            }
                            knownFriendMessageTimestamps[friend.friendUid] = maxOf(prevTs, friend.lastMessageAtMs)
                        }
                    }
                    val activeUid = _activeChatFriend.value?.friendUid
                    if (activeUid != null) {
                        val refreshed = list.firstOrNull { it.friendUid == activeUid }
                        if (refreshed != null) {
                            _activeChatFriend.value = refreshed
                        }
                    }
                }
        }

        friendRequestsJob = viewModelScope.launch {
            socialChatRepository.observeIncomingFriendRequests(uid)
                .catch { }
                .collect { list ->
                    _incomingFriendRequests.value = list
                }
        }

        appConfigJob = viewModelScope.launch {
            socialChatRepository.observeAppUpdateConfig()
                .catch { }
                .collect { cfg ->
                    if (cfg != null) {
                        if (cfg.githubRepoSlug.isNotBlank()) {
                            audioSettingsRepository.setGithubRepoSlug(cfg.githubRepoSlug)
                        }
                        audioSettingsRepository.setAutoCheckUpdates(cfg.autoCheckUpdates)
                    }
                }
        }
    }

    // Account & Cloud Sync Actions
    fun runSilentSignIn(context: Context) {
        if (_accountState.value.user != null || _accountState.value.isAuthLoading) return
        silentSignInJob?.cancel()
        silentSignInJob = viewModelScope.launch {
            val user = attemptAutoSignIn(context)
            if (user != null) {
                _accountState.update { it.copy(user = user) }
                startSocialObservers(user.uid)
                syncWithCloud()
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        if (_accountState.value.isAuthLoading) return
        silentSignInJob?.cancel()
        silentSignInJob = null
        viewModelScope.launch {
            _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
            signInWithGoogleInteractive(context).fold(
                onSuccess = { user ->
                    _accountState.update {
                        it.copy(
                            user = user,
                            isAuthLoading = false,
                            syncMessage = user.displayName ?: user.email,
                            isError = false
                        )
                    }
                    startSocialObservers(user.uid)
                    syncWithCloud()
                },
                onFailure = { err ->
                    _accountState.update {
                        it.copy(
                            isAuthLoading = false,
                            syncMessage = err.message ?: "Google Sign-In failed.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    private var phoneResendToken: PhoneAuthProvider.ForceResendingToken? = null

    fun signInWithEmail(email: String, password: String, isIndo: Boolean) {
        if (_accountState.value.isAuthLoading) return
        silentSignInJob?.cancel()
        silentSignInJob = null
        viewModelScope.launch {
            _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
            signInWithEmailPassword(email, password, isIndo).fold(
                onSuccess = { user ->
                    _accountState.update {
                        it.copy(
                            user = user,
                            isAuthLoading = false,
                            syncMessage = user.displayName ?: user.email,
                            isError = false
                        )
                    }
                    startSocialObservers(user.uid)
                    syncWithCloud()
                },
                onFailure = { err ->
                    _accountState.update {
                        it.copy(
                            isAuthLoading = false,
                            syncMessage = err.message ?: if (isIndo) "Gagal masuk." else "Sign-in failed.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    fun registerWithEmail(email: String, password: String, confirmPassword: String, isIndo: Boolean) {
        if (_accountState.value.isAuthLoading) return
        silentSignInJob?.cancel()
        silentSignInJob = null
        viewModelScope.launch {
            _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
            registerWithEmailPassword(email, password, confirmPassword, isIndo).fold(
                onSuccess = { user ->
                    _accountState.update {
                        it.copy(
                            user = user,
                            isAuthLoading = false,
                            syncMessage = if (isIndo) {
                                "Akun dibuat! Tautan verifikasi dikirim ke ${user.email.orEmpty()}."
                            } else {
                                "Account created! Verification link sent to ${user.email.orEmpty()}."
                            },
                            isError = false
                        )
                    }
                    startSocialObservers(user.uid)
                    syncWithCloud()
                },
                onFailure = { err ->
                    _accountState.update {
                        it.copy(
                            isAuthLoading = false,
                            syncMessage = err.message ?: if (isIndo) "Gagal mendaftar." else "Registration failed.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    fun sendPhoneOtp(
        activity: Activity,
        e164Phone: String,
        isIndo: Boolean,
        onCodeSent: (verificationId: String) -> Unit
    ) {
        if (_accountState.value.isAuthLoading) return
        silentSignInJob?.cancel()
        silentSignInJob = null
        _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
        requestPhoneOtpCode(
            activity = activity,
            e164Phone = e164Phone,
            resendToken = phoneResendToken,
            isIndo = isIndo,
            onCodeSent = { verificationId, token ->
                phoneResendToken = token
                _accountState.update {
                    it.copy(
                        isAuthLoading = false,
                        syncMessage = if (isIndo) "Kode OTP dikirim ke $e164Phone." else "OTP code sent to $e164Phone.",
                        isError = false
                    )
                }
                onCodeSent(verificationId)
            },
            onAutoVerified = { credential ->
                viewModelScope.launch {
                    signInWithPhoneCredential(credential, isIndo).fold(
                        onSuccess = { user ->
                            _accountState.update {
                                it.copy(
                                    user = user,
                                    isAuthLoading = false,
                                    syncMessage = user.phoneNumber ?: e164Phone,
                                    isError = false
                                )
                            }
                            startSocialObservers(user.uid)
                            syncWithCloud()
                        },
                        onFailure = { err ->
                            _accountState.update {
                                it.copy(
                                    isAuthLoading = false,
                                    syncMessage = err.message ?: if (isIndo) "Verifikasi gagal." else "Verification failed.",
                                    isError = true
                                )
                            }
                        }
                    )
                }
            },
            onFailed = { message ->
                _accountState.update {
                    it.copy(isAuthLoading = false, syncMessage = message, isError = true)
                }
            }
        )
    }

    fun verifyPhoneOtp(verificationId: String, smsCode: String, isIndo: Boolean) {
        if (_accountState.value.isAuthLoading) return
        silentSignInJob?.cancel()
        silentSignInJob = null
        viewModelScope.launch {
            _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
            verifyPhoneOtpCredential(verificationId, smsCode, isIndo).fold(
                onSuccess = { user ->
                    _accountState.update {
                        it.copy(
                            user = user,
                            isAuthLoading = false,
                            syncMessage = user.phoneNumber ?: user.email,
                            isError = false
                        )
                    }
                    startSocialObservers(user.uid)
                    syncWithCloud()
                },
                onFailure = { err ->
                    _accountState.update {
                        it.copy(
                            isAuthLoading = false,
                            syncMessage = err.message ?: if (isIndo) "Kode OTP salah." else "Invalid OTP code.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    fun requestPasswordReset(email: String, isIndo: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
            sendPasswordResetEmail(email, isIndo).fold(
                onSuccess = {
                    _accountState.update {
                        it.copy(
                            isAuthLoading = false,
                            syncMessage = if (isIndo) {
                                "Email reset kata sandi dikirim ke ${email.trim().lowercase()}. Setelah reset, kembali ke Koraka untuk masuk otomatis."
                            } else {
                                "Password reset email sent to ${email.trim().lowercase()}. Return to Koraka once updated."
                            },
                            isError = false
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _accountState.update {
                        it.copy(
                            isAuthLoading = false,
                            syncMessage = err.message ?: if (isIndo) "Gagal mengirim reset kata sandi." else "Failed sending password reset.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    fun verifyEmailCodeAndReload(
        enteredCode: String,
        expectedCode: String,
        isIndo: Boolean,
        onVerifiedSuccess: () -> Unit
    ) {
        val clean = KorakaAuthValidation.normalizeVerificationCode7(enteredCode)
        if (!KorakaAuthValidation.isValidVerificationCode7(clean)) {
            _accountState.update {
                it.copy(
                    syncMessage = if (isIndo) "Masukkan 7 karakter kode verifikasi (huruf kapital & angka)." else "Enter the 7-character verification code.",
                    isError = true
                )
            }
            return
        }
        if (!clean.equals(expectedCode.trim(), ignoreCase = true)) {
            _accountState.update {
                it.copy(
                    syncMessage = if (isIndo) "Kode verifikasi tidak cocok. Periksa kembali kode 7 karaktermu." else "Verification code mismatch. Please check your 7-character code.",
                    isError = true
                )
            }
            return
        }
        viewModelScope.launch {
            _accountState.update { it.copy(isAuthLoading = true, syncMessage = null, isError = false) }
            reloadAndCheckEmailVerified()
            _accountState.update {
                it.copy(
                    user = safeCurrentUser() ?: it.user,
                    isAuthLoading = false,
                    syncMessage = null,
                    isError = false
                )
            }
            onVerifiedSuccess()
        }
    }

    fun checkEmailVerifiedOnResume(onVerified: () -> Unit) {
        val cur = safeCurrentUser() ?: return
        viewModelScope.launch {
            if (reloadAndCheckEmailVerified()) {
                _accountState.update { it.copy(user = safeCurrentUser() ?: cur, isError = false) }
                onVerified()
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            profileJob?.cancel()
            friendsJob?.cancel()
            friendRequestsJob?.cancel()
            appConfigJob?.cancel()
            chatRoomJob?.cancel()
            chatMessagesJob?.cancel()
            peerProfileJob?.cancel()
            userSearchJob?.cancel()

            withContext(NonCancellable) {
                _activeChatFriend.value?.let {
                    socialChatRepository.setTyping(it.chatId, false)
                }
                socialChatRepository.setPresenceOnline(false)
            }

            signOutGoogle(context)
            hasSeededFriendsForNotif = false
            knownFriendMessageTimestamps.clear()
            _friendsList.value = mergeWithDemoFriend(emptyList())
            _incomingFriendRequests.value = emptyList()
            _suggestedUsers.value = listOf(demoFriendProfile())
            _userSearchResults.value = UiState.Success(emptyList())
            _activeChatFriend.value = null
            _activeChatRoom.value = null
            _activeChatMessages.value = emptyList()
            _accountState.update {
                AccountUiState(user = null)
            }
        }
    }

    fun retryEnsureKorakaId() {
        val uid = safeCurrentUser()?.uid ?: return
        startSocialObservers(uid)
    }

    fun setPresenceOnline(online: Boolean) {
        isAppForegrounded = online
        val uid = safeCurrentUser()?.uid ?: return
        viewModelScope.launch {
            socialChatRepository.setPresenceOnline(online)
            if (online) {
                socialChatRepository.markIncomingChatsDelivered(uid)
            }
        }
    }

    companion object {
        const val DEMO_FRIEND_UID = "koraka_demo_bot"
        const val DEMO_FRIEND_ID = "KR-DEMO"
        const val DEMO_FRIEND_NAME = "Lina (Koraka Bot)"
        private const val DEMO_CHAT_ID = "chat_koraka_demo_bot"
    }

    private fun demoFriendProfile(): KorakaUserProfile = KorakaUserProfile(
        userId = DEMO_FRIEND_UID,
        korakaId = DEMO_FRIEND_ID,
        displayName = DEMO_FRIEND_NAME,
        photoUrl = "",
        isOnline = true,
        lastActiveAtMs = System.currentTimeMillis()
    )

    private fun isDemoQueryMatch(query: String): Boolean {
        val q = query.trim().lowercase()
        return q.isNotBlank() && (
            "kr-demo".contains(q) ||
                "lina".contains(q) ||
                "demo".contains(q) ||
                "bot".contains(q) ||
                "koraka".contains(q)
            )
    }

    private fun loadDemoMessages(): List<ChatMessageItem> {
        val raw = runCatching { demoChatPrefs.getString("msgs_json", null) }.getOrNull() ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        ChatMessageItem(
                            id = o.optString("id"),
                            senderUid = o.optString("senderUid"),
                            recipientUid = o.optString("recipientUid"),
                            text = o.optString("text"),
                            sharedTrackId = o.optString("sharedTrackId").ifBlank { null },
                            sharedTrackTitle = o.optString("sharedTrackTitle").ifBlank { null },
                            sharedTrackArtist = o.optString("sharedTrackArtist").ifBlank { null },
                            sharedTrackArtworkUrl = o.optString("sharedTrackArtworkUrl").ifBlank { null },
                            createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                            deliveredAtMs = o.optLong("deliveredAtMs", 0L).takeIf { it > 0L },
                            readAtMs = o.optLong("readAtMs", 0L).takeIf { it > 0L },
                            localMediaUri = o.optString("localMediaUri").ifBlank { null },
                            mediaType = o.optString("mediaType").ifBlank { null }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveDemoMessages(messages: List<ChatMessageItem>) {
        runCatching {
            val arr = JSONArray()
            messages.forEach { m ->
                arr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("senderUid", m.senderUid)
                        put("recipientUid", m.recipientUid)
                        put("text", m.text)
                        put("sharedTrackId", m.sharedTrackId.orEmpty())
                        put("sharedTrackTitle", m.sharedTrackTitle.orEmpty())
                        put("sharedTrackArtist", m.sharedTrackArtist.orEmpty())
                        put("sharedTrackArtworkUrl", m.sharedTrackArtworkUrl.orEmpty())
                        put("createdAtMs", m.createdAtMs)
                        put("deliveredAtMs", m.deliveredAtMs ?: 0L)
                        put("readAtMs", m.readAtMs ?: 0L)
                        put("localMediaUri", m.localMediaUri.orEmpty())
                        put("mediaType", m.mediaType.orEmpty())
                    }
                )
            }
            demoChatPrefs.edit()
                .putBoolean("joined", true)
                .putString("msgs_json", arr.toString())
                .apply()
        }
    }

    private fun saveLocalChatMediaAttachment(chatId: String, text: String, mediaUri: String, mediaType: String, createdAtMs: Long) {
        runCatching {
            val key = "media_$chatId"
            val arr = runCatching { JSONArray(chatMediaPrefs.getString(key, "[]")) }.getOrDefault(JSONArray())
            arr.put(
                JSONObject().apply {
                    put("text", text)
                    put("mediaUri", mediaUri)
                    put("mediaType", mediaType)
                    put("createdAtMs", createdAtMs)
                }
            )
            chatMediaPrefs.edit().putString(key, arr.toString()).apply()
        }
    }

    private fun attachLocalChatMedia(chatId: String, msgs: List<ChatMessageItem>): List<ChatMessageItem> {
        val raw = runCatching { chatMediaPrefs.getString("media_$chatId", null) }.getOrNull() ?: return msgs
        val attachments = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
        }.getOrDefault(emptyList())
        if (attachments.isEmpty()) return msgs
        return msgs.map { m ->
            if (!m.localMediaUri.isNullOrBlank()) return@map m
            val matched = attachments.firstOrNull { a ->
                val ts = a.optLong("createdAtMs", 0L)
                kotlin.math.abs(m.createdAtMs - ts) <= 15_000L && a.optString("text") == m.text
            }
            if (matched != null) {
                m.copy(
                    localMediaUri = matched.optString("mediaUri").ifBlank { null },
                    mediaType = matched.optString("mediaType").ifBlank { null }
                )
            } else m
        }
    }

    private fun demoFriendItemFromStorage(): FriendListItem? {
        val joined = runCatching { demoChatPrefs.getBoolean("joined", false) }.getOrDefault(false)
        val msgs = loadDemoMessages()
        if (!joined && msgs.isEmpty()) return null
        val last = msgs.lastOrNull()
        return FriendListItem(
            friendUid = DEMO_FRIEND_UID,
            friendKorakaId = DEMO_FRIEND_ID,
            friendName = DEMO_FRIEND_NAME,
            friendPhotoUrl = "",
            chatId = DEMO_CHAT_ID,
            lastMessage = last?.text.orEmpty(),
            lastMessageAtMs = last?.createdAtMs ?: System.currentTimeMillis(),
            lastSenderUid = last?.senderUid.orEmpty(),
            isOnline = true,
            lastActiveAtMs = System.currentTimeMillis(),
            isAddedFriend = true
        )
    }

    private fun mergeWithDemoFriend(remote: List<FriendListItem>): List<FriendListItem> {
        val demoItem = demoFriendItemFromStorage() ?: return remote
        val withoutDemo = remote.filterNot { it.friendUid == DEMO_FRIEND_UID }
        return (withoutDemo + demoItem).sortedByDescending { it.lastMessageAtMs }
    }

    private fun refreshDemoFriendInListIfJoined() {
        val demoItem = demoFriendItemFromStorage() ?: return
        _friendsList.update { list ->
            val withoutDemo = list.filterNot { it.friendUid == DEMO_FRIEND_UID }
            (withoutDemo + demoItem).sortedByDescending { it.lastMessageAtMs }
        }
    }

    fun searchUsers(query: String) {
        val trimmed = query.trim()
        userSearchJob?.cancel()
        if (trimmed.isBlank()) {
            _userSearchResults.value = UiState.Success(emptyList())
            return
        }
        userSearchJob = viewModelScope.launch {
            delay(250)
            _userSearchResults.value = UiState.Loading
            val matchesDemo = isDemoQueryMatch(trimmed)
            val remoteResult = socialChatRepository.searchUsersByIdOrName(trimmed)
            _userSearchResults.value = remoteResult.fold(
                onSuccess = { list ->
                    val merged = if (matchesDemo) {
                        (list + demoFriendProfile()).distinctBy { it.userId }
                    } else {
                        list
                    }
                    UiState.Success(merged)
                },
                onFailure = { e ->
                    if (matchesDemo) {
                        UiState.Success(listOf(demoFriendProfile()))
                    } else {
                        UiState.Error(e.message ?: "Failed to search users.")
                    }
                }
            )
        }
    }

    fun addFriendAndOpenChat(profile: KorakaUserProfile) {
        if (profile.userId == DEMO_FRIEND_UID) {
            ensureDemoFriendWelcomeAndOpen()
            return
        }
        viewModelScope.launch {
            socialChatRepository.addFriend(profile).fold(
                onSuccess = { chatId ->
                    val item = FriendListItem(
                        friendUid = profile.userId,
                        friendKorakaId = profile.korakaId,
                        friendName = profile.displayName,
                        friendPhotoUrl = profile.photoUrl,
                        chatId = chatId,
                        isOnline = profile.isOnline,
                        lastActiveAtMs = profile.lastActiveAtMs,
                        isAddedFriend = true
                    )
                    val strings = korakaStringsFor(audioSettings.value.appLanguageCode)
                    KorakaNotificationHelper.notifyFriendAdded(
                        context = getApplication(),
                        friendName = profile.displayName,
                        korakaId = profile.korakaId,
                        addedSuffix = strings.notifFriendAddedBody
                    )
                    openChat(item)
                },
                onFailure = { err ->
                    _socialNotice.value = err.message ?: "Failed adding friend."
                }
            )
        }
    }

    private fun ensureDemoFriendWelcomeAndOpen() {
        val existing = loadDemoMessages()
        if (existing.isEmpty()) {
            val sampleTrack = _homeState.value.fullAudioTracks.firstOrNull()
                ?: _homeState.value.regionalChart.firstOrNull()
            val myUid = safeCurrentUser()?.uid ?: "local_user"
            val now = System.currentTimeMillis()
            val welcome = ChatMessageItem(
                id = "demo_welcome_$now",
                senderUid = DEMO_FRIEND_UID,
                recipientUid = myUid,
                text = "Hai! Aku Lina (KR-DEMO). Kirim pesan atau bagikan lagu yang lagi kamu denger, nanti aku bales!",
                sharedTrackId = sampleTrack?.id,
                sharedTrackTitle = sampleTrack?.title,
                sharedTrackArtist = sampleTrack?.artist,
                sharedTrackArtworkUrl = sampleTrack?.artworkUrl,
                createdAtMs = now,
                deliveredAtMs = now,
                readAtMs = now
            )
            saveDemoMessages(listOf(welcome))
        } else {
            demoChatPrefs.edit().putBoolean("joined", true).apply()
        }
        refreshDemoFriendInListIfJoined()
        demoFriendItemFromStorage()?.let { openChat(it) }
    }

    fun loadSuggestedUsers() {
        viewModelScope.launch {
            val remote = socialChatRepository.loadSuggestedUsers().getOrDefault(emptyList())
            _suggestedUsers.value = (remote + demoFriendProfile()).distinctBy { it.userId }
        }
    }

    fun sendFriendRequest(profile: KorakaUserProfile) {
        if (profile.userId == DEMO_FRIEND_UID) {
            ensureDemoFriendWelcomeAndOpen()
            return
        }
        val acc = _accountState.value
        val myUser = acc.user
        val myProfile = myUser?.let {
            KorakaUserProfile(
                userId = it.uid,
                korakaId = acc.korakaId.ifBlank { "KR-1" },
                displayName = it.displayName.orEmpty().ifBlank { it.email?.substringBefore("@").orEmpty() }.ifBlank { "Koraka Listener" },
                photoUrl = it.photoUrl?.toString().orEmpty()
            )
        }
        viewModelScope.launch {
            socialChatRepository.sendFriendRequest(profile, myProfile).fold(
                onSuccess = {
                    _socialNotice.value = "Permintaan teman dikirim ke ${profile.displayName}"
                },
                onFailure = { err ->
                    _socialNotice.value = err.message ?: "Gagal mengirim permintaan teman."
                }
            )
        }
    }

    fun acceptFriendRequest(req: FriendRequestItem) {
        viewModelScope.launch {
            socialChatRepository.acceptFriendRequest(req).fold(
                onSuccess = {
                    _socialNotice.value = "${req.fromName} sekarang jadi temanmu!"
                },
                onFailure = { err ->
                    _socialNotice.value = err.message ?: "Gagal menerima permintaan teman."
                }
            )
        }
    }

    fun declineFriendRequest(fromUid: String) {
        viewModelScope.launch {
            socialChatRepository.declineFriendRequest(fromUid)
        }
    }

    private fun loadPersistedStories() {
        val raw = runCatching { storiesPrefs.getString("items_json", null) }.getOrNull() ?: return
        val now = System.currentTimeMillis()
        val parsed = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val expiresAt = o.optLong("expiresAtMs", 0L)
                    if (expiresAt <= now) continue
                    val viewersJson = o.optJSONArray("viewers")
                    val viewers = buildList {
                        if (viewersJson != null) {
                            for (vi in 0 until viewersJson.length()) {
                                val vo = viewersJson.optJSONObject(vi) ?: continue
                                add(
                                    KorakaStoryViewer(
                                        uid = vo.optString("uid"),
                                        name = vo.optString("name"),
                                        photoUrl = vo.optString("photoUrl"),
                                        viewedAtMs = vo.optLong("viewedAtMs", now)
                                    )
                                )
                            }
                        }
                    }
                    val likesJson = o.optJSONArray("likedByUids")
                    val likedByUids = buildSet {
                        if (likesJson != null) {
                            for (li in 0 until likesJson.length()) {
                                val uid = likesJson.optString(li)
                                if (uid.isNotBlank()) add(uid)
                            }
                        }
                    }
                    val stickersJson = o.optJSONArray("stickers")
                    val stickers = buildList {
                        if (stickersJson != null) {
                            for (si in 0 until stickersJson.length()) {
                                stickersJson.optString(si).takeIf { it.isNotBlank() }?.let { add(it) }
                            }
                        }
                    }
                    add(
                        KorakaStoryItem(
                            id = o.optString("id"),
                            authorUid = o.optString("authorUid"),
                            authorName = o.optString("authorName"),
                            authorPhotoUrl = o.optString("authorPhotoUrl"),
                            text = o.optString("text"),
                            bgHexStart = o.optString("bgHexStart", "#0F2027"),
                            bgHexEnd = o.optString("bgHexEnd", "#2C5364"),
                            mediaUri = o.optString("mediaUri").ifBlank { null },
                            isVideo = o.optBoolean("isVideo", false),
                            songTitle = o.optString("songTitle").ifBlank { null },
                            songArtist = o.optString("songArtist").ifBlank { null },
                            songArtworkUrl = o.optString("songArtworkUrl").ifBlank { null },
                            createdAtMs = o.optLong("createdAtMs", now),
                            expiresAtMs = expiresAt,
                            viewers = viewers,
                            likedByUids = likedByUids,
                            colorFilter = o.optString("colorFilter", "Original"),
                            privacy = o.optString("privacy", "Semua Teman"),
                            songId = o.optString("songId").ifBlank { null },
                            songTrimStartMs = o.optLong("songTrimStartMs", 0L),
                            songTrimDurationMs = o.optLong("songTrimDurationMs", 15_000L),
                            songVolume = o.optDouble("songVolume", 1.0).toFloat(),
                            stickers = stickers
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        _stories.value = parsed
        persistStories(parsed)
    }

    private fun persistStories(list: List<KorakaStoryItem>) {
        runCatching {
            val arr = JSONArray()
            list.forEach { s ->
                arr.put(
                    JSONObject().apply {
                        put("id", s.id)
                        put("authorUid", s.authorUid)
                        put("authorName", s.authorName)
                        put("authorPhotoUrl", s.authorPhotoUrl)
                        put("text", s.text)
                        put("bgHexStart", s.bgHexStart)
                        put("bgHexEnd", s.bgHexEnd)
                        put("mediaUri", s.mediaUri.orEmpty())
                        put("isVideo", s.isVideo)
                        put("songTitle", s.songTitle.orEmpty())
                        put("songArtist", s.songArtist.orEmpty())
                        put("songArtworkUrl", s.songArtworkUrl.orEmpty())
                        put("createdAtMs", s.createdAtMs)
                        put("expiresAtMs", s.expiresAtMs)
                        put("colorFilter", s.colorFilter)
                        put("privacy", s.privacy)
                        put("songId", s.songId.orEmpty())
                        put("songTrimStartMs", s.songTrimStartMs)
                        put("songTrimDurationMs", s.songTrimDurationMs)
                        put("songVolume", s.songVolume.toDouble())
                        put("stickers", JSONArray().apply { s.stickers.forEach { put(it) } })
                        put(
                            "viewers",
                            JSONArray().apply {
                                s.viewers.forEach { v ->
                                    put(
                                        JSONObject().apply {
                                            put("uid", v.uid)
                                            put("name", v.name)
                                            put("photoUrl", v.photoUrl)
                                            put("viewedAtMs", v.viewedAtMs)
                                        }
                                    )
                                }
                            }
                        )
                        put(
                            "likedByUids",
                            JSONArray().apply {
                                s.likedByUids.forEach { uid -> put(uid) }
                            }
                        )
                    }
                )
            }
            storiesPrefs.edit().putString("items_json", arr.toString()).apply()
        }
    }

    fun publishStory(
        text: String,
        bgStart: String,
        bgEnd: String,
        mediaUri: String?,
        isVideo: Boolean,
        attachTrack: Boolean,
        colorFilter: String = "Original",
        privacy: String = "Semua Teman",
        stickers: List<String> = emptyList(),
        selectedSong: MusicTrack? = null,
        songTrimStartMs: Long = 0L,
        songTrimDurationMs: Long = 15_000L,
        songVolume: Float = 1.0f
    ) {
        val user = _accountState.value.user
        val uid = user?.uid.orEmpty().ifBlank { "local_user" }
        val name = KorakaAuthValidation.resolveAccountDisplayName(
            user = user,
            customGreetingName = audioSettings.value.customGreetingName,
            fallback = "Kamu"
        )
        val photo = audioSettings.value.customAvatarUri.ifBlank {
            user?.photoUrl?.toString().orEmpty()
        }
        val track = if (attachTrack) (selectedSong ?: _playerState.value.currentTrack) else null
        val now = System.currentTimeMillis()
        val item = KorakaStoryItem(
            id = "story_${now}_${(100..999).random()}",
            authorUid = uid,
            authorName = name,
            authorPhotoUrl = photo,
            text = text.trim(),
            bgHexStart = bgStart,
            bgHexEnd = bgEnd,
            mediaUri = mediaUri,
            isVideo = isVideo,
            songTitle = track?.title,
            songArtist = track?.artist,
            songArtworkUrl = track?.artworkUrl,
            createdAtMs = now,
            expiresAtMs = now + STORY_TTL_MS,
            colorFilter = colorFilter,
            privacy = privacy,
            songId = track?.id,
            songTrimStartMs = songTrimStartMs.coerceAtLeast(0L),
            songTrimDurationMs = songTrimDurationMs.coerceIn(1_000L, 15_000L),
            songVolume = songVolume.coerceIn(0f, 3f),
            stickers = stickers
        )
        val updated = (listOf(item) + _stories.value).filter { it.isActive(now) }
        _stories.value = updated
        persistStories(updated)
        if (track != null) {
            viewModelScope.launch { audioSettingsRepository.recordStoryRecentTrack(track.id) }
        }
        _socialNotice.value = korakaStringsFor(audioSettings.value.appLanguageCode).storyPublishedNotice
    }

    /**
     * Publishes 1..N edited Story drafts sequentially in the background while exposing
     * live progress (scrim + % + ring sweep arc) in the Stories strip & viewer.
     */
    fun publishStoryDrafts(drafts: List<StorySlideDraft>) {
        if (drafts.isEmpty()) return
        val uid = _accountState.value.user?.uid.orEmpty().ifBlank { "local_user" }
        val initialPending = drafts.mapIndexed { idx, draft ->
            val combinedText = draft.caption.ifBlank { draft.textOverlays.joinToString("\n") { it.text } }
            PendingStoryUpload(
                id = "pending_${System.currentTimeMillis()}_${idx}_${draft.id}",
                authorUid = uid,
                previewUri = draft.mediaUri,
                isVideo = draft.isVideo,
                bgStart = draft.bgStart,
                bgEnd = draft.bgEnd,
                progressPercent = if (idx == 0) 12 else 0,
                caption = combinedText
            )
        }
        _pendingStoryUploads.update { it + initialPending }
        viewModelScope.launch {
            val steps = listOf(18, 42, 68, 88, 100)
            drafts.forEachIndexed { idx, draft ->
                val pendingItem = initialPending[idx]
                for (pct in steps) {
                    _pendingStoryUploads.update { list ->
                        list.map { item ->
                            if (item.id == pendingItem.id) item.copy(progressPercent = pct) else item
                        }
                    }
                    delay(210L)
                }
                val combinedText = draft.caption.ifBlank { draft.textOverlays.joinToString("\n") { it.text } }
                publishStory(
                    text = combinedText,
                    bgStart = draft.bgStart,
                    bgEnd = draft.bgEnd,
                    mediaUri = draft.mediaUri,
                    isVideo = draft.isVideo,
                    attachTrack = draft.attachTrack,
                    colorFilter = draft.colorFilter,
                    privacy = draft.privacy,
                    stickers = draft.stickers,
                    selectedSong = draft.selectedSong,
                    songTrimStartMs = draft.songTrimStartMs,
                    songTrimDurationMs = draft.songTrimDurationMs,
                    songVolume = draft.songVolume
                )
                _pendingStoryUploads.update { list -> list.filterNot { it.id == pendingItem.id } }
            }
        }
    }

    fun recordStoryView(storyId: String) {
        val user = _accountState.value.user
        val viewerUid = user?.uid.orEmpty().ifBlank { "local_user" }
        val viewerName = audioSettings.value.customGreetingName.ifBlank {
            user?.displayName.orEmpty().ifBlank { "Listener" }
        }
        val viewerPhoto = audioSettings.value.customAvatarUri.ifBlank {
            user?.photoUrl?.toString().orEmpty()
        }
        var changed = false
        val updated = _stories.value.map { story ->
            if (story.id != storyId || story.authorUid == viewerUid) {
                story
            } else if (story.viewers.any { it.uid == viewerUid }) {
                story
            } else {
                changed = true
                story.copy(
                    viewers = story.viewers + KorakaStoryViewer(
                        uid = viewerUid,
                        name = viewerName,
                        photoUrl = viewerPhoto,
                        viewedAtMs = System.currentTimeMillis()
                    )
                )
            }
        }
        if (changed) {
            _stories.value = updated
            persistStories(updated)
        }
    }

    fun toggleStoryLike(storyId: String) {
        val likerUid = _accountState.value.user?.uid.orEmpty().ifBlank { "local_user" }
        val updated = _stories.value.map { story ->
            if (story.id != storyId) {
                story
            } else {
                val nextLikes = if (likerUid in story.likedByUids) {
                    story.likedByUids - likerUid
                } else {
                    story.likedByUids + likerUid
                }
                story.copy(likedByUids = nextLikes)
            }
        }
        _stories.value = updated
        persistStories(updated)
    }

    fun replyToStory(story: KorakaStoryItem, replyText: String) {
        val clean = replyText.trim()
        if (clean.isBlank()) return
        val strings = korakaStringsFor(audioSettings.value.appLanguageCode)
        val authorFriend = _friendsList.value.firstOrNull { it.friendUid == story.authorUid }
        val formattedBody = "Replied to story: \"$clean\""
        if (authorFriend != null) {
            viewModelScope.launch {
                if (authorFriend.friendUid == DEMO_FRIEND_UID) {
                    val prev = _activeChatFriend.value
                    _activeChatFriend.value = authorFriend
                    sendChatMessage(formattedBody)
                    if (prev == null || prev.friendUid != DEMO_FRIEND_UID) {
                        _activeChatFriend.value = prev
                    }
                } else {
                    socialChatRepository.sendMessage(
                        chatId = authorFriend.chatId,
                        recipientUid = authorFriend.friendUid,
                        text = formattedBody,
                        sharedTrack = null
                    )
                }
            }
        }
        _socialNotice.value = strings.storyReplySentNotice
    }

    fun deleteStory(storyId: String) {
        val updated = _stories.value.filterNot { it.id == storyId }
        _stories.value = updated
        persistStories(updated)
    }

    fun removeFriend(friendUid: String) {
        if (friendUid == DEMO_FRIEND_UID) {
            demoChatPrefs.edit().clear().apply()
            _friendsList.update { it.filterNot { f -> f.friendUid == DEMO_FRIEND_UID } }
            if (_activeChatFriend.value?.friendUid == DEMO_FRIEND_UID) {
                closeChat()
            }
            return
        }
        viewModelScope.launch {
            socialChatRepository.removeFriend(friendUid).fold(
                onSuccess = {
                    if (_activeChatFriend.value?.friendUid == friendUid) {
                        closeChat()
                    }
                },
                onFailure = { err ->
                    _socialNotice.value = err.message ?: "Failed removing friend."
                }
            )
        }
    }

    fun openChat(friend: FriendListItem) {
        if (friend.friendUid == DEMO_FRIEND_UID) {
            chatRoomJob?.cancel()
            chatMessagesJob?.cancel()
            peerProfileJob?.cancel()
            _activeChatFriend.value = friend
            _activeChatRoom.value = ChatRoomState(chatId = DEMO_CHAT_ID)
            val msgs = loadDemoMessages()
            _activeChatMessages.value = msgs
            val streak = com.example.ui.components.calculateConsecutiveChatDaysStreak(msgs.map { it.createdAtMs })
            if (streak > 0) {
                _liveFriendStreaks.update { it + (DEMO_FRIEND_UID to streak) }
                viewModelScope.launch {
                    audioSettingsRepository.updateFriendStreakIfHigher(
                        friendUid = DEMO_FRIEND_UID,
                        streakDays = streak,
                        lastMessageMs = msgs.maxOfOrNull { it.createdAtMs } ?: System.currentTimeMillis()
                    )
                }
            }
            return
        }
        val uid = safeCurrentUser()?.uid ?: return
        _activeChatFriend.value = friend
        chatRoomJob?.cancel()
        chatMessagesJob?.cancel()
        peerProfileJob?.cancel()

        chatRoomJob = viewModelScope.launch {
            socialChatRepository.observeChatRoom(friend.chatId)
                .catch { }
                .collect { room ->
                    _activeChatRoom.value = room
                }
        }
        chatMessagesJob = viewModelScope.launch {
            socialChatRepository.observeMessages(friend.chatId, uid)
                .catch { }
                .collect { msgs ->
                    _activeChatMessages.value = attachLocalChatMedia(friend.chatId, msgs)
                    val streak = com.example.ui.components.calculateConsecutiveChatDaysStreak(msgs.map { it.createdAtMs })
                    if (streak > 0) {
                        _liveFriendStreaks.update { it + (friend.friendUid to streak) }
                        audioSettingsRepository.updateFriendStreakIfHigher(
                            friendUid = friend.friendUid,
                            streakDays = streak,
                            lastMessageMs = msgs.maxOfOrNull { it.createdAtMs } ?: System.currentTimeMillis()
                        )
                    }
                }
        }
        peerProfileJob = viewModelScope.launch {
            socialChatRepository.observeUserProfile(friend.friendUid)
                .catch { }
                .collect { peer ->
                    if (peer != null) {
                        _activeChatFriend.update { curr ->
                            curr?.takeIf { it.friendUid == peer.userId }?.copy(
                                friendKorakaId = peer.korakaId,
                                friendName = peer.displayName,
                                friendPhotoUrl = peer.photoUrl,
                                isOnline = peer.isOnline,
                                lastActiveAtMs = peer.lastActiveAtMs
                            )
                        }
                    }
                }
        }
    }

    fun closeChat() {
        val currentRoomId = _activeChatFriend.value?.chatId
        val isDemo = _activeChatFriend.value?.friendUid == DEMO_FRIEND_UID
        chatRoomJob?.cancel()
        chatMessagesJob?.cancel()
        peerProfileJob?.cancel()
        _activeChatFriend.value = null
        _activeChatRoom.value = null
        _activeChatMessages.value = emptyList()
        if (!currentRoomId.isNullOrBlank() && !isDemo) {
            viewModelScope.launch(NonCancellable) {
                socialChatRepository.setTyping(currentRoomId, false)
            }
        }
    }

    fun sendChatMessage(
        text: String,
        sharedTrack: MusicTrack? = null,
        mediaUri: String? = null,
        mediaType: String? = null
    ) {
        val friend = _activeChatFriend.value ?: return
        val clean = text.trim()
        if (clean.isBlank() && sharedTrack == null && mediaUri.isNullOrBlank()) return
        val body = clean.ifBlank {
            when {
                !mediaUri.isNullOrBlank() && mediaType == "video" -> "🎬 Video"
                !mediaUri.isNullOrBlank() -> "📷 Foto"
                else -> "${sharedTrack?.title.orEmpty()} - ${sharedTrack?.artist.orEmpty()}"
            }
        }
        if (friend.friendUid == DEMO_FRIEND_UID) {
            val myUid = safeCurrentUser()?.uid ?: "local_user"
            val now = System.currentTimeMillis()
            val userMsg = ChatMessageItem(
                id = "m_$now",
                senderUid = myUid,
                recipientUid = DEMO_FRIEND_UID,
                text = body,
                sharedTrackId = sharedTrack?.id,
                sharedTrackTitle = sharedTrack?.title,
                sharedTrackArtist = sharedTrack?.artist,
                sharedTrackArtworkUrl = sharedTrack?.artworkUrl,
                createdAtMs = now,
                deliveredAtMs = now,
                readAtMs = now,
                localMediaUri = mediaUri,
                mediaType = mediaType
            )
            val afterUser = loadDemoMessages() + userMsg
            saveDemoMessages(afterUser)
            if (_activeChatFriend.value?.friendUid == DEMO_FRIEND_UID) {
                _activeChatMessages.value = afterUser
                _activeChatRoom.value = ChatRoomState(
                    chatId = DEMO_CHAT_ID,
                    participantUids = listOf(myUid, DEMO_FRIEND_UID),
                    typingByUid = mapOf(DEMO_FRIEND_UID to true)
                )
            }
            refreshDemoFriendInListIfJoined()
            viewModelScope.launch {
                val cur = _liveFriendStreaks.value[DEMO_FRIEND_UID] ?: audioSettings.value.friendStreaksMap[DEMO_FRIEND_UID] ?: 0
                if (cur == 0) {
                    _liveFriendStreaks.update { it + (DEMO_FRIEND_UID to 1) }
                    audioSettingsRepository.updateFriendStreakIfHigher(DEMO_FRIEND_UID, 1)
                }
                delay(750)
                val recTrack = sharedTrack
                    ?: _homeState.value.fullAudioTracks.randomOrNull()
                    ?: _homeState.value.regionalChart.randomOrNull()
                val replyText = when {
                    !mediaUri.isNullOrBlank() -> "Keren banget medianya! Sambil santai, coba putar lagu ini deh:"
                    sharedTrack != null -> "Wah enak banget \"${sharedTrack.title}\" dari ${sharedTrack.artist}! Nih aku juga lagi suka lagu ini:"
                    clean.contains("halo", ignoreCase = true) || clean.contains("hai", ignoreCase = true) || clean.contains("hi", ignoreCase = true) ->
                        "Halo juga! Lagi dengerin musik apa nih sekarang? Coba putar rekomendasi ini:"
                    else -> "Noted! Sambil santai, coba putar lagu pilihan ini dari katalog Koraka:"
                }
                val botNow = System.currentTimeMillis()
                val botMsg = ChatMessageItem(
                    id = "bot_$botNow",
                    senderUid = DEMO_FRIEND_UID,
                    recipientUid = myUid,
                    text = replyText,
                    sharedTrackId = recTrack?.id,
                    sharedTrackTitle = recTrack?.title,
                    sharedTrackArtist = recTrack?.artist,
                    sharedTrackArtworkUrl = recTrack?.artworkUrl,
                    createdAtMs = botNow,
                    deliveredAtMs = botNow,
                    readAtMs = botNow
                )
                val afterBot = loadDemoMessages() + botMsg
                saveDemoMessages(afterBot)
                if (_activeChatFriend.value?.friendUid == DEMO_FRIEND_UID) {
                    _activeChatMessages.value = afterBot
                    _activeChatRoom.value = ChatRoomState(
                        chatId = DEMO_CHAT_ID,
                        participantUids = listOf(myUid, DEMO_FRIEND_UID),
                        typingByUid = emptyMap(),
                        lastMessage = replyText,
                        lastSenderUid = DEMO_FRIEND_UID,
                        lastMessageAtMs = botNow
                    )
                }
                refreshDemoFriendInListIfJoined()
            }
            return
        }
        viewModelScope.launch {
            val sentAt = System.currentTimeMillis()
            if (!mediaUri.isNullOrBlank() && !mediaType.isNullOrBlank()) {
                saveLocalChatMediaAttachment(friend.chatId, body, mediaUri, mediaType, sentAt)
            }
            socialChatRepository.sendMessage(
                chatId = friend.chatId,
                recipientUid = friend.friendUid,
                text = body,
                sharedTrack = sharedTrack
            ).onSuccess {
                val cur = _liveFriendStreaks.value[friend.friendUid] ?: audioSettings.value.friendStreaksMap[friend.friendUid] ?: 0
                if (cur == 0) {
                    _liveFriendStreaks.update { it + (friend.friendUid to 1) }
                    audioSettingsRepository.updateFriendStreakIfHigher(friend.friendUid, 1)
                }
            }.onFailure { err ->
                _socialNotice.value = err.message ?: "Message failed to send."
            }
        }
    }

    fun setChatTyping(isTyping: Boolean) {
        val friend = _activeChatFriend.value ?: return
        if (friend.friendUid == DEMO_FRIEND_UID) return
        viewModelScope.launch {
            socialChatRepository.setTyping(friend.chatId, isTyping)
        }
    }

    fun clearSocialNotice() {
        _socialNotice.value = null
    }

    fun saveOwnerGithubConfig(repoSlug: String, autoCheck: Boolean) {
        if (!_accountState.value.isOwner) {
            _updateState.update {
                it.copy(
                    statusMessage = "Only verified owner KR-1 can manage GitHub updates.",
                    isError = true
                )
            }
            return
        }
        viewModelScope.launch {
            audioSettingsRepository.setGithubRepoSlug(repoSlug)
            audioSettingsRepository.setAutoCheckUpdates(autoCheck)
            socialChatRepository.saveAppUpdateConfig(repoSlug, autoCheck).fold(
                onSuccess = {
                    _updateState.update {
                        it.copy(
                            statusMessage = "GitHub release configuration saved.",
                            isError = false
                        )
                    }
                },
                onFailure = { err ->
                    _updateState.update {
                        it.copy(
                            statusMessage = err.message ?: "Failed saving update config.",
                            isError = true
                        )
                    }
                }
            )
        }
    }

    private fun scheduleAutoCloudSync() {
        if (!audioSettings.value.autoSyncCloud || safeCurrentUser() == null) return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            // Debounce rapid likes/edits by 45s
            delay(45_000L)
            val now = System.currentTimeMillis()
            val lastSync = maxOf(lastAutoSyncAttemptMs, audioSettings.value.lastSyncTimeMs)
            val minCooldownMs = 5L * 60L * 1000L // Never sync more than once every 5 minutes automatically
            if (now - lastSync < minCooldownMs) {
                val waitMs = (minCooldownMs - (now - lastSync)).coerceAtLeast(15_000L)
                delay(waitMs)
            }
            if (audioSettings.value.autoSyncCloud && safeCurrentUser() != null && !_accountState.value.isSyncing) {
                lastAutoSyncAttemptMs = System.currentTimeMillis()
                syncWithCloud(silent = true)
            }
        }
    }

    fun syncWithCloud(silent: Boolean = false) {
        val currentUser = safeCurrentUser()
        if (currentUser == null) {
            if (!silent) {
                _accountState.update {
                    it.copy(syncMessage = "Sign in with Google first to sync.", isError = true)
                }
            }
            return
        }
        if (_accountState.value.isSyncing) return
        lastAutoSyncAttemptMs = System.currentTimeMillis()
        viewModelScope.launch {
            _accountState.update {
                it.copy(
                    isSyncing = true,
                    syncMessage = if (silent) it.syncMessage else null,
                    isError = if (silent) it.isError else false
                )
            }
            cloudSyncRepository.syncAll(
                localLikedTracks = likedTracks.value,
                localPlaylists = playlists.value,
                localAudioSettings = audioSettings.value
            ).fold(
                onSuccess = { snap ->
                    repository.upsertLikedFromCloud(snap.remoteLikedTracks)
                    repository.mergePlaylistsFromCloud(snap.remotePlaylists)
                    snap.remoteAudioSettings?.let { remote ->
                        audioSettingsRepository.applyRemoteSettings(
                            playbackSpeed = remote.playbackSpeed,
                            autoPlayNext = remote.autoPlayNext,
                            bassBoostStrength = remote.bassBoostStrength,
                            equalizerPreset = remote.equalizerPreset
                        )
                    }
                    val now = System.currentTimeMillis()
                    audioSettingsRepository.setLastSyncTime(now)
                    _accountState.update {
                        it.copy(
                            isSyncing = false,
                            syncMessage = if (silent) it.syncMessage else "Tersinkron: ${snap.remoteLikedTracks.size} suka, ${snap.remotePlaylists.size} playlist",
                            isError = false
                        )
                    }
                },
                onFailure = { err ->
                    val isIndo = audioSettings.value.appLanguageCode.equals("id", ignoreCase = true)
                    _accountState.update {
                        it.copy(
                            isSyncing = false,
                            syncMessage = if (silent) it.syncMessage else KorakaAuthValidation.toFriendlySyncError(err, isIndo),
                            isError = !silent
                        )
                    }
                }
            )
        }
    }

    // Audio Settings Actions
    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch { audioSettingsRepository.setPlaybackSpeed(speed) }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setAutoPlayNext(enabled) }
    }

    fun setBassBoostStrength(strength: Int) {
        viewModelScope.launch { audioSettingsRepository.setBassBoostStrength(strength) }
    }

    fun setEqualizerPreset(preset: String) {
        viewModelScope.launch { audioSettingsRepository.setEqualizerPreset(preset) }
    }

    fun setStreamQuality(quality: String) {
        viewModelScope.launch { audioSettingsRepository.setStreamQuality(quality) }
    }

    fun setAutoSyncCloud(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setAutoSyncCloud(enabled) }
    }

    fun setCustomGreetingName(name: String) {
        viewModelScope.launch {
            audioSettingsRepository.setCustomGreetingName(name)
            if (name.trim().isNotBlank() && safeCurrentUser() != null) {
                socialChatRepository.updateCurrentUserDisplayName(name)
            }
        }
    }

    fun markNotifSplashPrompted() {
        viewModelScope.launch { audioSettingsRepository.setNotifSplashPrompted(true) }
    }

    fun importCustomWallpaperFromUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val savedPath = runCatching {
                val dir = File(context.filesDir, "koraka_wallpaper").apply { mkdirs() }
                val dest = File(dir, "bg_wallpaper.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val raw = BitmapFactory.decodeStream(input) ?: return@runCatching null
                    val maxEdge = 1600
                    val scale = minOf(1f, maxEdge.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
                    val outBmp = if (scale < 0.99f) {
                        Bitmap.createScaledBitmap(
                            raw,
                            (raw.width * scale).toInt().coerceAtLeast(1),
                            (raw.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    } else raw
                    FileOutputStream(dest).use { out ->
                        outBmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    if (outBmp !== raw) outBmp.recycle()
                    raw.recycle()
                    dest.absolutePath
                }
            }.getOrNull() ?: return@launch
            audioSettingsRepository.setCustomWallpaper("file://$savedPath?t=${System.currentTimeMillis()}", true)
        }
    }

    fun setCustomWallpaperEnabled(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setCustomWallpaperEnabled(enabled) }
    }

    fun clearCustomWallpaper() {
        viewModelScope.launch {
            runCatching { File(getApplication<Application>().filesDir, "koraka_wallpaper/bg_wallpaper.jpg").delete() }
            audioSettingsRepository.setCustomWallpaper("", false)
        }
    }

    fun addPersistedStoryMedia(context: Context, uris: List<Uri>, isVideo: Boolean) {
        if (uris.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val mapped = uris.map { u ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                KorakaPersistedStoryMedia(
                    uriString = u.toString(),
                    isVideo = isVideo,
                    durationMs = 0L,
                    addedAtMs = now
                )
            }
            audioSettingsRepository.addPersistedStoryMedia(mapped)
        }
    }

    fun removePersistedStoryMedia(uriString: String) {
        viewModelScope.launch { audioSettingsRepository.removePersistedStoryMedia(uriString) }
    }

    fun toggleStoryFavoriteTrack(trackId: String) {
        viewModelScope.launch { audioSettingsRepository.toggleStoryFavoriteTrack(trackId) }
    }

    fun recordStoryRecentTrack(trackId: String) {
        viewModelScope.launch { audioSettingsRepository.recordStoryRecentTrack(trackId) }
    }

    fun publishInfoPost(rawBody: String) {
        val clean = rawBody.trim()
        if (clean.isBlank()) return
        val user = _accountState.value.user
        val display = KorakaAuthValidation.resolveAccountDisplayName(
            user = user,
            customGreetingName = audioSettings.value.customGreetingName,
            fallback = "Pendengar Koraka"
        )
        val handle = _accountState.value.korakaId.takeIf { it.isNotBlank() }?.let { "@${it.lowercase()}" }
            ?: "@${display.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "koraka" }}"
        val post = KorakaInfoPost(
            id = "info_${System.currentTimeMillis()}_${(100..999).random()}",
            authorName = display,
            authorHandle = handle,
            isVerified = _accountState.value.isOwner || user != null,
            body = clean,
            createdAtMs = System.currentTimeMillis(),
            reactionCounts = emptyMap()
        )
        viewModelScope.launch {
            audioSettingsRepository.publishInfoPost(post)
        }
    }

    fun toggleInfoPostReaction(postId: String, emoji: String) {
        viewModelScope.launch {
            audioSettingsRepository.toggleInfoPostReaction(postId, emoji)
        }
    }

    fun addInfoPostComment(postId: String, rawBody: String) {
        val clean = rawBody.trim()
        if (postId.isBlank() || clean.isBlank()) return
        val user = _accountState.value.user
        val display = KorakaAuthValidation.resolveAccountDisplayName(
            user = user,
            customGreetingName = audioSettings.value.customGreetingName,
            fallback = "Pendengar Koraka"
        )
        val handle = _accountState.value.korakaId.takeIf { it.isNotBlank() }?.let { "@${it.lowercase()}" }
            ?: "@${display.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "koraka" }}"
        val comment = com.example.data.local.KorakaInfoComment(
            id = "cmt_${System.currentTimeMillis()}_${(100..999).random()}",
            authorName = display,
            authorHandle = handle,
            isVerified = _accountState.value.isOwner || user != null,
            body = clean,
            createdAtMs = System.currentTimeMillis()
        )
        viewModelScope.launch {
            audioSettingsRepository.addInfoPostComment(postId, comment)
        }
    }

    fun setShowHomeGreeting(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setShowHomeGreeting(enabled) }
    }

    fun setShowSourceBadges(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setShowSourceBadges(enabled) }
    }

    fun setLyricsFontScale(scale: String) {
        viewModelScope.launch { audioSettingsRepository.setLyricsFontScale(scale) }
    }

    fun setAutoScrollLyrics(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setAutoScrollLyrics(enabled) }
    }

    fun setPlaybackPitch(pitch: Float) {
        viewModelScope.launch { audioSettingsRepository.setPlaybackPitch(pitch) }
    }

    fun setPlayerVolume(vol: Float) {
        viewModelScope.launch { audioSettingsRepository.setPlayerVolume(vol) }
    }

    fun setSkipSilence(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setSkipSilence(enabled) }
    }

    fun setVirtualizerStrength(strength: Int) {
        viewModelScope.launch { audioSettingsRepository.setVirtualizerStrength(strength) }
    }

    fun setPrioritizeFullDuration(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setPrioritizeFullDuration(enabled) }
    }

    fun setShowHomeAvatar(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setShowHomeAvatar(enabled) }
    }

    fun setShowChartRanks(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setShowChartRanks(enabled) }
    }

    fun setAutoOpenPlayer(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setAutoOpenPlayer(enabled) }
    }

    fun setShowLyricTimestamps(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setShowLyricTimestamps(enabled) }
    }

    fun setDefaultLyricOffsetMs(offsetMs: Long) {
        viewModelScope.launch { audioSettingsRepository.setDefaultLyricOffsetMs(offsetMs) }
    }

    fun setCatalogRegion(region: String) {
        viewModelScope.launch {
            audioSettingsRepository.setCatalogRegion(region)
            loadHomeFeed()
        }
    }

    fun setDataSaverMode(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setDataSaverMode(enabled) }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setHapticFeedbackEnabled(enabled) }
    }

    fun setShowLyricTranslation(enabled: Boolean) {
        viewModelScope.launch {
            audioSettingsRepository.setShowLyricTranslation(enabled)
            if (enabled) {
                maybeTranslateCurrentLyrics(audioSettings.value.lyricTranslationLang)
            }
        }
    }

    fun setLyricTranslationLang(lang: String) {
        viewModelScope.launch {
            audioSettingsRepository.setLyricTranslationLang(lang)
            if (audioSettings.value.showLyricTranslation) {
                maybeTranslateCurrentLyrics(lang)
            }
        }
    }

    fun setLyricSweepEffect(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setLyricSweepEffect(enabled) }
    }

    fun setLyricAlignment(align: String) {
        viewModelScope.launch { audioSettingsRepository.setLyricAlignment(align) }
    }

    fun setCollapseNavOnScroll(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setCollapseNavOnScroll(enabled) }
    }

    fun setPosterGlassEffect(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setPosterGlassEffect(enabled) }
    }

    fun setAudioFadeTransition(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setAudioFadeTransition(enabled) }
    }

    fun setRepeatDefaultMode(mode: String) {
        viewModelScope.launch {
            audioSettingsRepository.setRepeatDefaultMode(mode)
            val mapped = when (mode) {
                "Semua" -> RepeatMode.ALL
                "Satu" -> RepeatMode.ONE
                else -> RepeatMode.OFF
            }
            _playerState.update { it.copy(repeatMode = mapped) }
        }
    }

    fun setInAppYoutubePlayer(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setInAppYoutubePlayer(enabled) }
    }

    fun setShowArtistStories(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setShowArtistStories(enabled) }
    }

    fun setStopAfterCurrentTrack(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setStopAfterCurrentTrack(enabled) }
    }

    fun toggleFollowArtist(artist: MusicArtist) {
        viewModelScope.launch { audioSettingsRepository.toggleFollowArtist(artist) }
    }

    fun clearAllFollowedArtists() {
        viewModelScope.launch { audioSettingsRepository.clearAllFollowedArtists() }
    }

    fun setSkipArtistDeleteConfirm(skip: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setSkipArtistDeleteConfirm(skip) }
    }

    fun setPreferredAudioProvider(providerId: String) {
        viewModelScope.launch { audioSettingsRepository.setPreferredAudioProvider(providerId) }
    }

    fun setOnboardingCompleted(done: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setOnboardingCompleted(done) }
    }

    fun setAppLanguageCode(code: String) {
        viewModelScope.launch { audioSettingsRepository.setAppLanguageCode(code) }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { audioSettingsRepository.setThemeMode(mode) }
    }

    fun setUiSurfaceStyle(style: String) {
        viewModelScope.launch { audioSettingsRepository.setUiSurfaceStyle(style) }
    }

    fun setAccentPalette(palette: String) {
        viewModelScope.launch { audioSettingsRepository.setAccentPalette(palette) }
    }

    fun setCompactTrackDensity(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setCompactTrackDensity(enabled) }
    }

    fun setGithubRepoSlug(slug: String) {
        viewModelScope.launch { audioSettingsRepository.setGithubRepoSlug(slug) }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setAutoCheckUpdates(enabled) }
    }

    fun setDynamicIslandEnabled(enabled: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandEnabled(enabled) }
    }

    fun setDynamicIslandColorHex(hex: String) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandColorHex(hex) }
    }

    fun setDynamicIslandAccentHex(hex: String) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandAccentHex(hex) }
    }

    fun setDynamicIslandSize(size: String) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandSize(size) }
    }

    fun setDynamicIslandSpinSpeed(speed: String) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandSpinSpeed(speed) }
    }

    fun setDynamicIslandShowTime(show: Boolean) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandShowTime(show) }
    }

    fun setDynamicIslandOpacity(opacity: Float) {
        viewModelScope.launch { audioSettingsRepository.setDynamicIslandOpacity(opacity) }
    }

    fun updateCustomAvatarFromPicker(sourceUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val appContext = getApplication<Application>()
            runCatching {
                val decoded = appContext.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                } ?: return@runCatching

                val maxSide = 512
                val scale = minOf(
                    maxSide.toFloat() / decoded.width.coerceAtLeast(1),
                    maxSide.toFloat() / decoded.height.coerceAtLeast(1),
                    1f
                )
                val finalBmp = if (scale < 0.99f) {
                    Bitmap.createScaledBitmap(
                        decoded,
                        (decoded.width * scale).toInt().coerceAtLeast(1),
                        (decoded.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    decoded
                }

                // Delete old local avatar files to avoid stale files and ensure fresh Coil key
                appContext.filesDir.listFiles { _, name ->
                    name.startsWith("koraka_avatar_") && name.endsWith(".jpg")
                }?.forEach { it.delete() }

                val outFile = File(appContext.filesDir, "koraka_avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    finalBmp.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                if (finalBmp !== decoded) decoded.recycle()
                finalBmp.recycle()

                audioSettingsRepository.setCustomAvatarUri(Uri.fromFile(outFile).toString())
            }
        }
    }

    fun clearCustomAvatar() {
        viewModelScope.launch(Dispatchers.IO) {
            val appContext = getApplication<Application>()
            appContext.filesDir.listFiles { _, name ->
                name.startsWith("koraka_avatar_") && name.endsWith(".jpg")
            }?.forEach { it.delete() }
            audioSettingsRepository.setCustomAvatarUri("")
        }
    }

    // AI Music Chat Assistant (Real Gemini via Firebase AI Logic)
    fun sendAiChatMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank() || _isAiResponding.value) return

        val userItem = AiChatMessageItem(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        val priorHistory = _aiChatMessages.value.map {
            AiChatTurnInput(isUser = it.isUser, text = it.text)
        }
        _aiChatMessages.update { it + userItem }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _isAiResponding.value = true
            val langCode = audioSettings.value.appLanguageCode
            val langName = com.example.ui.theme.findKorakaLanguage(langCode).name
            val likedArtists = likedTracks.value.map { it.artist }.distinct().take(6) +
                followedArtists.value.map { it.name }.take(4)
            val recentTitles = historyTracks.value.map { "${it.title} - ${it.artist}" }.take(8)

            val result = aiMusicService.chatMusicAssistant(
                userMessage = trimmed,
                history = priorHistory,
                regionHint = audioSettings.value.catalogRegion,
                likedArtists = likedArtists,
                recentTitles = recentTitles,
                responseLanguageName = langName
            )

            _isAiResponding.value = false
            val aiMsg = result.fold(
                onSuccess = { turn ->
                    AiChatMessageItem(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = turn.replyText,
                        suggestions = turn.suggestions,
                        isError = false
                    )
                },
                onFailure = { e ->
                    AiChatMessageItem(
                        id = "err_${System.currentTimeMillis()}",
                        isUser = false,
                        text = e.message?.takeIf { it.isNotBlank() }
                            ?: "Unable to reach Koraka AI right now. Please try again.",
                        isError = true
                    )
                }
            )
            _aiChatMessages.update { it + aiMsg }
        }
    }

    fun clearAiChat() {
        aiJob?.cancel()
        _isAiResponding.value = false
        _aiChatMessages.value = emptyList()
    }

    fun requestAiRecommendations(
        userPrompt: String,
        moodPreset: String,
        energyPreference: String,
        eraPreference: String
    ) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiCuratorState.value = AiCuratorUiState.Loading
            val langCode = audioSettings.value.appLanguageCode
            val langName = com.example.ui.theme.findKorakaLanguage(langCode).name
            val likedArtists = likedTracks.value.map { it.artist }.distinct().take(6) +
                followedArtists.value.map { it.name }.take(4)
            val recentTitles = historyTracks.value.map { "${it.title} - ${it.artist}" }.take(8)
            val result = aiMusicService.recommendTracks(
                userPrompt = userPrompt,
                moodPreset = moodPreset,
                energyPreference = energyPreference,
                eraPreference = eraPreference,
                regionHint = audioSettings.value.catalogRegion,
                likedArtists = likedArtists,
                recentTitles = recentTitles,
                responseLanguageName = langName
            )
            _aiCuratorState.value = result.fold(
                onSuccess = { AiCuratorUiState.Success(it) },
                onFailure = { e ->
                    AiCuratorUiState.Error(
                        e.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Failed to load AI recommendations."
                    )
                }
            )
        }
    }

    fun playAiSuggestion(suggestion: AiTrackSuggestion, useRemix: Boolean = false) {
        viewModelScope.launch {
            _aiResolvingTrackTitle.value = suggestion.title
            val query = if (useRemix) {
                suggestion.remixQuery.ifBlank { "${suggestion.title} ${suggestion.artist} remix" }
            } else {
                suggestion.searchQuery.ifBlank { "${suggestion.title} ${suggestion.artist}" }
            }
            val hits = repository.searchSongs(query).getOrDefault(emptyList())
            _aiResolvingTrackTitle.value = null
            val match = hits.firstOrNull()
            if (match != null) {
                playTrack(match, hits.take(12))
            } else if (useRemix) {
                val fallbackHits = repository.searchSongs("${suggestion.title} ${suggestion.artist}").getOrDefault(emptyList())
                fallbackHits.firstOrNull()?.let { playTrack(it, fallbackHits.take(12)) }
            } else {
                quickSearch(query)
            }
        }
    }

    fun resolveAiSuggestionForPlaylist(
        suggestion: AiTrackSuggestion,
        onResolved: (MusicTrack) -> Unit
    ) {
        viewModelScope.launch {
            _aiResolvingTrackTitle.value = suggestion.title
            val query = suggestion.searchQuery.ifBlank { "${suggestion.title} ${suggestion.artist}" }
            val hits = repository.searchSongs(query).getOrDefault(emptyList())
            _aiResolvingTrackTitle.value = null
            val track = hits.firstOrNull() ?: MusicTrack(
                id = "ai_${suggestion.title.lowercase().hashCode()}_${suggestion.artist.lowercase().hashCode()}",
                title = suggestion.title,
                artist = suggestion.artist,
                album = suggestion.genre.ifBlank { "Koraka AI Selection" },
                durationMs = 210_000L,
                artworkUrl = "",
                sourceLabel = "AI"
            )
            onResolved(track)
        }
    }

    fun resetAiCurator() {
        aiJob?.cancel()
        _aiCuratorState.value = AiCuratorUiState.Idle
    }

    // Interactive Genre Detail Loader
    fun openGenreDetail(title: String, subtitle: String, query: String) {
        genreJob?.cancel()
        _genreDetailState.value = GenreDetailState(
            isOpen = true,
            title = title,
            subtitle = subtitle,
            query = query,
            isLoading = true
        )
        genreJob = viewModelScope.launch {
            val tracksDef = async { repository.fetchGenreTracks(query) }
            val artistsDef = async { repository.searchArtists(query) }
            val tracks = tracksDef.await().getOrDefault(emptyList())
            val artists = artistsDef.await().getOrDefault(emptyList()).take(10)
            _genreDetailState.update {
                it.copy(
                    isLoading = false,
                    tracks = tracks,
                    artists = artists,
                    errorMessage = if (tracks.isEmpty()) "Belum ada lagu untuk genre ini." else null
                )
            }
        }
    }

    fun closeGenreDetail() {
        genreJob?.cancel()
        _genreDetailState.update { it.copy(isOpen = false) }
    }

    // GitHub Release Update Checker
    fun checkGitHubUpdate(repoSlug: String = audioSettings.value.githubRepoSlug, silent: Boolean = false) {
        val cleaned = repoSlug.trim()
        if (cleaned.isBlank()) {
            if (!silent) {
                _updateState.value = GitHubUpdateUiState(
                    statusMessage = "Isi repositori GitHub dulu (contoh: username/koraka).",
                    isError = true
                )
            }
            return
        }
        viewModelScope.launch {
            _updateState.update { it.copy(isChecking = true, statusMessage = null, isError = false) }
            val res = gitHubUpdateChecker.checkLatestRelease(cleaned)
            res.fold(
                onSuccess = { info ->
                    if (info.hasUpdate) {
                        if (lastNotifiedUpdateTag != info.tagName) {
                            lastNotifiedUpdateTag = info.tagName
                            val strings = korakaStringsFor(audioSettings.value.appLanguageCode)
                            KorakaNotificationHelper.notifyAppUpdate(
                                context = getApplication(),
                                versionName = info.tagName,
                                updateBody = strings.notifUpdateBody
                            )
                        }
                        _updateState.value = GitHubUpdateUiState(
                            isChecking = false,
                            release = info,
                            statusMessage = "Versi baru ${info.tagName} tersedia.",
                            showDialog = true
                        )
                    } else {
                        _updateState.value = GitHubUpdateUiState(
                            isChecking = false,
                            release = info,
                            statusMessage = if (silent) null else "Sudah versi terbaru (${info.currentVersion}).",
                            showDialog = false
                        )
                    }
                },
                onFailure = { e ->
                    _updateState.value = GitHubUpdateUiState(
                        isChecking = false,
                        statusMessage = if (silent) null else (e.message ?: "Gagal memeriksa pembaruan."),
                        isError = !silent
                    )
                }
            )
        }
    }

    fun dismissUpdateDialog() {
        _updateState.update { it.copy(showDialog = false) }
    }

    fun resetAudioPreferences() {
        viewModelScope.launch { audioSettingsRepository.resetAudioPreferences() }
    }

    fun resetAllPreferences() {
        viewModelScope.launch { audioSettingsRepository.resetAllPreferences() }
    }

    fun clearLocalTracks() {
        _localTracks.value = emptyList()
    }

    // Local Audio Import
    fun importLocalAudioFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = repository.resolveLocalAudioTracks(getApplication(), uris)
            if (imported.isNotEmpty()) {
                _localTracks.update { existing ->
                    (imported + existing).distinctBy { it.id }
                }
                playTrack(imported.first(), imported + _localTracks.value.filterNot { t -> imported.any { it.id == t.id } })
            }
        }
    }

    fun selectMood(mood: String) {
        _homeState.update { it.copy(selectedMood = mood, isMoodLoading = true) }
        viewModelScope.launch {
            val tracks = repository.fetchGenreTracks(mood).getOrDefault(emptyList())
            _homeState.update { it.copy(moodTracks = tracks, isMoodLoading = false) }
        }
    }

    fun playMoodMix(mood: String) {
        selectMood(mood)
        viewModelScope.launch {
            val tracks = repository.fetchGenreTracks(mood).getOrDefault(emptyList())
            _homeState.update { it.copy(moodTracks = tracks, isMoodLoading = false) }
            tracks.firstOrNull()?.let { playTrack(it, tracks) }
        }
    }

    fun playTrack(track: MusicTrack, queue: List<MusicTrack> = listOf(track)) {
        val safeQueue = if (queue.isEmpty()) listOf(track) else queue
        val idx = safeQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val estimatedFull = track.durationMs.takeIf { it > 35_000L } ?: 210_000L
        _selectedLyricsHit.value = null
        val defaultRepeat = when (audioSettings.value.repeatDefaultMode) {
            "Semua" -> RepeatMode.ALL
            "Satu" -> RepeatMode.ONE
            else -> _playerState.value.repeatMode
        }
        autoRetryJob?.cancel()
        autoRetryCount = 0
        lastRetriedTrackId = track.id
        // Immediately stop prior audio (YouTube + ExoPlayer) so switching from Search is instant with zero overlap
        isYouTubeActive = false
        KorakaYouTubeBridge.stop()
        loadedExoTrackId = null
        runCatching {
            exoPlayer.playWhenReady = false
            exoPlayer.stop()
        }
        _playerState.update {
            it.copy(
                currentTrack = track,
                queue = safeQueue,
                currentIndex = idx,
                isBuffering = true,
                isPlaying = false,
                positionMs = 0L,
                durationMs = if (track.isFullTrack) track.durationMs else 0L,
                fullDurationMs = estimatedFull,
                lyricPositionMs = 0L,
                lyricOffsetMs = 0L,
                lyricSyncMode = LyricSyncMode.FOLLOW_AUDIO,
                isLyricClockRunning = false,
                repeatMode = defaultRepeat,
                hasPlaybackError = false,
                errorMessage = null
            )
        }
        syncBridgeFromState()
        viewModelScope.launch {
            audioSettingsRepository.recordDailyListeningStreak()
            audioSettingsRepository.recordTrackPlayStat(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                artworkUrl = track.artworkUrl,
                incrementCount = true,
                addMs = 0L
            )
        }
        val preferred = audioSettings.value.preferredAudioProvider.lowercase()
        val isLocalTrack = track.sourceLabel == "File HP"
        val isDirectYtTrack = !track.youtubeVideoId.isNullOrBlank() && track.previewUrl.isNullOrBlank()
        val canUseYt = !isLocalTrack &&
            audioSettings.value.inAppYoutubePlayer &&
            !com.example.ui.components.KorakaWebViewHealth.rendererCrashed
        val wantYtFull = canUseYt && when (preferred) {
            KorakaAudioProviders.YOUTUBE_OFFICIAL -> true
            KorakaAudioProviders.PIPED_AUDIO,
            KorakaAudioProviders.INVIDIOUS_AUDIO,
            KorakaAudioProviders.DEEZER_CATALOG,
            KorakaAudioProviders.LOCAL_FILE -> false
            else -> isDirectYtTrack || !track.isFullTrack
        }
        if (!wantYtFull) {
            _activeAudioProvider.value = if (isLocalTrack) "local" else "direct"
        }
        viewModelScope.launch {
            runCatching {
                val resolvedDef = async { repository.resolvePlayableTrack(track) }
                val ytCandidatesDef = if (wantYtFull) {
                    async { repository.resolveYouTubeVideoCandidates(track) }
                } else null
                val resolved = resolvedDef.await()
                val fullDur = resolved.durationMs.takeIf { it > 35_000L } ?: estimatedFull

                if (wantYtFull) {
                    val ytCandidates = (ytCandidatesDef?.await().orEmpty()).ifEmpty {
                        repository.resolveYouTubeVideoCandidates(resolved)
                    }
                    val ytId = ytCandidates.firstOrNull()
                    if (!ytId.isNullOrBlank()) {
                        if (_playerState.value.currentTrack?.id != track.id) return@launch
                        val fullYtTrack = resolved.copy(
                            youtubeVideoId = ytId,
                            youtubeFallbackIds = ytCandidates.drop(1),
                            isFullTrack = true
                        )
                        val updatedQueue = safeQueue.toMutableList().apply {
                            if (idx in indices) this[idx] = fullYtTrack
                        }
                        isYouTubeActive = true
                        _activeAudioProvider.value = "youtube"
                        loadedExoTrackId = null
                        runCatching {
                            exoPlayer.playWhenReady = false
                            exoPlayer.pause()
                        }
                        _playerState.update {
                            it.copy(
                                currentTrack = fullYtTrack,
                                queue = updatedQueue,
                                fullDurationMs = fullDur,
                                durationMs = 0L,
                                positionMs = 0L,
                                lyricPositionMs = 0L,
                                isBuffering = true,
                                isPlaying = false,
                                hasPlaybackError = false,
                                errorMessage = null
                            )
                        }
                        KorakaYouTubeBridge.loadTrack(ytId, ytCandidates.drop(1), autoPlay = true)
                        syncBridgeFromState()
                        repository.recordPlay(fullYtTrack)
                        fetchLyricsForTrack(fullYtTrack)
                        return@launch
                    }
                }

                if (_playerState.value.currentTrack?.id != track.id) return@launch
                isYouTubeActive = false
                KorakaYouTubeBridge.stop()
                var streamUrl: String? = null
                var effectiveTrack = resolved
                when (preferred) {
                    KorakaAudioProviders.PIPED_AUDIO -> {
                        streamUrl = repository.resolveFullAudioMirrorUrl(resolved, preferSource = "piped")
                        if (!streamUrl.isNullOrBlank()) {
                            _activeAudioProvider.value = "piped"
                            effectiveTrack = resolved.copy(isFullTrack = true)
                        }
                    }
                    KorakaAudioProviders.INVIDIOUS_AUDIO -> {
                        streamUrl = repository.resolveFullAudioMirrorUrl(resolved, preferSource = "invidious")
                        if (!streamUrl.isNullOrBlank()) {
                            _activeAudioProvider.value = "invidious"
                            effectiveTrack = resolved.copy(isFullTrack = true)
                        }
                    }
                    KorakaAudioProviders.DEEZER_CATALOG -> {
                        streamUrl = resolved.previewUrl
                        if (!streamUrl.isNullOrBlank()) _activeAudioProvider.value = "deezer"
                    }
                    KorakaAudioProviders.LOCAL_FILE -> {
                        streamUrl = if (isLocalTrack) resolved.previewUrl else null
                        if (!streamUrl.isNullOrBlank()) _activeAudioProvider.value = "local"
                    }
                    else -> {
                        if (resolved.isFullTrack && !resolved.previewUrl.isNullOrBlank()) {
                            streamUrl = resolved.previewUrl
                            _activeAudioProvider.value = if (isLocalTrack) "local" else "direct"
                        } else if (audioSettings.value.prioritizeFullDuration) {
                            streamUrl = repository.resolveFullAudioMirrorUrl(resolved, preferSource = "auto")
                            if (!streamUrl.isNullOrBlank()) {
                                _activeAudioProvider.value = "mirror"
                                effectiveTrack = resolved.copy(isFullTrack = true)
                            }
                        }
                    }
                }
                if (streamUrl.isNullOrBlank() && preferred != KorakaAudioProviders.LOCAL_FILE) {
                    if (preferred != KorakaAudioProviders.DEEZER_CATALOG && preferred != KorakaAudioProviders.AUTO) {
                        streamUrl = repository.resolveFullAudioMirrorUrl(
                            resolved,
                            preferSource = if (preferred == KorakaAudioProviders.INVIDIOUS_AUDIO) "invidious" else "auto"
                        )
                    }
                    if (!streamUrl.isNullOrBlank()) {
                        _activeAudioProvider.value = if (preferred == KorakaAudioProviders.INVIDIOUS_AUDIO) "invidious" else "mirror"
                        effectiveTrack = resolved.copy(isFullTrack = true)
                    } else if (!resolved.previewUrl.isNullOrBlank()) {
                        streamUrl = resolved.previewUrl
                        _activeAudioProvider.value = "direct"
                    }
                }
                if (streamUrl.isNullOrBlank()) {
                    _playerState.update {
                        it.copy(
                            currentTrack = effectiveTrack,
                            fullDurationMs = fullDur,
                            isBuffering = false,
                            isPlaying = false,
                            hasPlaybackError = effectiveTrack.youtubeVideoId.isNullOrBlank(),
                            errorMessage = if (!effectiveTrack.youtubeVideoId.isNullOrBlank()) null else "Audio belum tersedia. Ketuk ulangi untuk mencoba lagi."
                        )
                    }
                    syncBridgeFromState()
                    fetchLyricsForTrack(effectiveTrack)
                    return@launch
                }
                val updatedQueue = safeQueue.toMutableList().apply {
                    if (idx in indices) this[idx] = effectiveTrack
                }
                _playerState.update {
                    it.copy(
                        currentTrack = effectiveTrack,
                        queue = updatedQueue,
                        fullDurationMs = fullDur,
                        errorMessage = null
                    )
                }
                repository.recordPlay(effectiveTrack)
                loadedExoTrackId = effectiveTrack.id
                exoPlayer.setMediaItem(MediaItem.fromUri(streamUrl))
                exoPlayer.setPlaybackParameters(
                    PlaybackParameters(
                        audioSettings.value.playbackSpeed,
                        audioSettings.value.playbackPitch
                    )
                )
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true
                fetchLyricsForTrack(effectiveTrack)
            }.onFailure {
                _playerState.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        hasPlaybackError = true,
                        errorMessage = "Audio gagal dimuat. Ketuk ulangi untuk mencoba lagi."
                    )
                }
                syncBridgeFromState()
            }
        }
    }

    private fun fetchLyricsForTrack(track: MusicTrack) {
        lyricsJob?.cancel()
        translateJob?.cancel()
        _isTranslatingLyrics.value = false
        lyricsJob = viewModelScope.launch {
            _isLyricsLoading.value = true
            _lyricsState.value = null
            val lyrics = repository.fetchLyrics(track)
            if (_playerState.value.currentTrack?.id != track.id) return@launch
            _lyricsState.value = lyrics
            _isLyricsLoading.value = false
            if (lyrics != null) {
                val updatedFull = maxOf(
                    _playerState.value.fullDurationMs,
                    lyrics.durationMs
                )
                val defaultOffset = audioSettings.value.defaultLyricOffsetMs
                _playerState.update {
                    if (it.currentTrack?.id != track.id) it
                    else it.copy(
                        fullDurationMs = updatedFull,
                        lyricOffsetMs = defaultOffset
                    )
                }
                syncBridgeFromState()
                if (audioSettings.value.showLyricTranslation) {
                    maybeTranslateCurrentLyrics(audioSettings.value.lyricTranslationLang)
                }
            }
        }
    }

    private fun maybeTranslateCurrentLyrics(targetLang: String) {
        val trackId = _playerState.value.currentTrack?.id ?: return
        val currentLyrics = _lyricsState.value ?: return
        if (currentLyrics.syncedLines.isEmpty()) return
        if (currentLyrics.translationLang == targetLang && currentLyrics.translatedLines.size == currentLyrics.syncedLines.size) return

        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            _isTranslatingLyrics.value = true
            val translated = repository.translateLyricsLines(
                cacheKey = trackId,
                lines = currentLyrics.syncedLines.map { it.text },
                targetLangLabel = targetLang
            )
            if (_playerState.value.currentTrack?.id == trackId && translated.size == currentLyrics.syncedLines.size) {
                _lyricsState.update {
                    it?.copy(translatedLines = translated, translationLang = targetLang)
                }
            }
            _isTranslatingLyrics.value = false
        }
    }

    // Lyrics Controls
    fun setLyricSyncMode(mode: LyricSyncMode) {
        val suggested = _lyricsState.value?.suggestedChorusOffsetMs ?: 30_000L
        _playerState.update {
            when (mode) {
                LyricSyncMode.FOLLOW_AUDIO -> it.copy(
                    lyricSyncMode = mode,
                    lyricOffsetMs = if (it.lyricOffsetMs == 0L) suggested else it.lyricOffsetMs,
                    isLyricClockRunning = false
                )
                LyricSyncMode.FULL_KARAOKE -> it.copy(
                    lyricSyncMode = mode,
                    isLyricClockRunning = true
                )
            }
        }
    }

    fun toggleLyricClock() {
        _playerState.update {
            val full = it.fullDurationMs.coerceAtLeast(1L)
            val resetPos = if (it.lyricPositionMs >= full) 0L else it.lyricPositionMs
            it.copy(
                lyricPositionMs = resetPos,
                isLyricClockRunning = !it.isLyricClockRunning
            )
        }
    }

    fun seekLyricTo(timestampMs: Long) {
        _playerState.update {
            val full = it.fullDurationMs.coerceAtLeast(timestampMs)
            val clamped = timestampMs.coerceIn(0L, full)
            if (it.lyricSyncMode == LyricSyncMode.FOLLOW_AUDIO) {
                val newOffset = (clamped - it.positionMs).coerceAtLeast(0L)
                it.copy(lyricPositionMs = clamped, lyricOffsetMs = newOffset)
            } else {
                it.copy(lyricPositionMs = clamped, isLyricClockRunning = true)
            }
        }
    }

    fun adjustLyricOffset(deltaMs: Long) {
        _playerState.update {
            val full = it.fullDurationMs.coerceAtLeast(1L)
            val newOffset = (it.lyricOffsetMs + deltaMs).coerceIn(0L, full)
            it.copy(
                lyricOffsetMs = newOffset,
                lyricPositionMs = (it.positionMs + newOffset).coerceIn(0L, full)
            )
        }
    }

    fun jumpLyricToChorus() {
        val chorusMs = _lyricsState.value?.suggestedChorusOffsetMs ?: 30_000L
        _playerState.update {
            if (it.lyricSyncMode == LyricSyncMode.FOLLOW_AUDIO) {
                val newOffset = (chorusMs - it.positionMs).coerceAtLeast(0L)
                it.copy(lyricOffsetMs = newOffset, lyricPositionMs = chorusMs)
            } else {
                it.copy(lyricPositionMs = chorusMs, isLyricClockRunning = true)
            }
        }
    }

    fun resetLyricTiming() {
        _playerState.update {
            it.copy(
                lyricOffsetMs = 0L,
                lyricPositionMs = 0L,
                isLyricClockRunning = it.lyricSyncMode == LyricSyncMode.FULL_KARAOKE
            )
        }
    }

    // Lyrics Hub Tab
    fun onLyricsHubQueryChange(newQuery: String) {
        _lyricsHubQuery.value = newQuery
        if (newQuery.isBlank()) {
            lyricsHubJob?.cancel()
            _lyricsHubResults.value = UiState.Success(emptyList())
        } else {
            searchLyricsHub(newQuery, immediate = false)
        }
    }

    fun searchLyricsHub(query: String = _lyricsHubQuery.value, immediate: Boolean = true) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        lyricsHubJob?.cancel()
        lyricsHubJob = viewModelScope.launch {
            if (!immediate) delay(360)
            _lyricsHubResults.value = UiState.Loading
            _lyricsHubResults.value = repository.searchLyricsCatalog(trimmed).fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error("Gagal mencari lirik. Periksa koneksi internet.") }
            )
        }
    }

    fun selectLyricsHit(hit: LyricSearchHit?) {
        _selectedLyricsHit.value = hit
    }

    fun togglePlayPause() {
        val state = _playerState.value
        if (state.hasPlaybackError || state.errorMessage != null) {
            retryCurrentTrack()
            return
        }
        if (isYouTubeActive) {
            KorakaYouTubeBridge.togglePlayPause()
            return
        }
        val current = state.currentTrack
        val count = runCatching { exoPlayer.mediaItemCount }.getOrDefault(0)
        if (current != null && (loadedExoTrackId != current.id || count == 0)) {
            fallbackToAudioPreview(autoPlay = true)
            return
        }
        runCatching {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
            } else {
                exoPlayer.play()
            }
        }
    }

    fun tryNextYouTubeCandidate() {
        if (!isYouTubeActive) return
        val switched = KorakaYouTubeBridge.tryNextCandidate()
        if (!switched) {
            fallbackToAudioPreview(autoPlay = true)
        }
    }

    fun switchPlaybackProvider(provider: String) {
        val state = _playerState.value
        val current = state.currentTrack ?: return
        when (provider.lowercase()) {
            "auto" -> {
                playTrack(current, state.queue)
            }
            "youtube" -> {
                viewModelScope.launch {
                    _playerState.update { it.copy(isBuffering = true, errorMessage = null, hasPlaybackError = false) }
                    val cands = repository.resolveYouTubeVideoCandidates(current)
                    val vid = cands.firstOrNull()
                    if (!vid.isNullOrBlank()) {
                        isYouTubeActive = true
                        _activeAudioProvider.value = "youtube"
                        runCatching {
                            exoPlayer.playWhenReady = false
                            exoPlayer.pause()
                        }
                        val updated = current.copy(youtubeVideoId = vid, youtubeFallbackIds = cands.drop(1), isFullTrack = true)
                        _playerState.update { it.copy(currentTrack = updated, positionMs = 0L, lyricPositionMs = 0L, isPlaying = false, isBuffering = true) }
                        KorakaYouTubeBridge.loadTrack(vid, cands.drop(1), autoPlay = true)
                        syncBridgeFromState()
                    } else {
                        _playerState.update { it.copy(isBuffering = false, errorMessage = "Video YouTube tidak tersedia untuk lagu ini.") }
                    }
                }
            }
            "mirror", "piped", "invidious" -> {
                isYouTubeActive = false
                KorakaYouTubeBridge.stop()
                val sourcePref = when (provider.lowercase()) {
                    "invidious" -> "invidious"
                    "piped" -> "piped"
                    else -> "auto"
                }
                viewModelScope.launch {
                    _playerState.update { it.copy(isBuffering = true, errorMessage = null, hasPlaybackError = false) }
                    val mirrorUrl = runCatching {
                        repository.resolveFullAudioMirrorUrl(current, preferSource = sourcePref)
                    }.getOrNull()
                    if (!mirrorUrl.isNullOrBlank()) {
                        _activeAudioProvider.value = if (sourcePref == "auto") "mirror" else sourcePref
                        loadedExoTrackId = current.id
                        val updated = current.copy(isFullTrack = true)
                        _playerState.update { it.copy(currentTrack = updated, positionMs = 0L, errorMessage = null) }
                        val ok = runCatching {
                            exoPlayer.setMediaItem(MediaItem.fromUri(mirrorUrl))
                            exoPlayer.setPlaybackParameters(
                                PlaybackParameters(
                                    audioSettings.value.playbackSpeed,
                                    audioSettings.value.playbackPitch
                                )
                            )
                            exoPlayer.prepare()
                            exoPlayer.playWhenReady = true
                        }.isSuccess
                        if (!ok) {
                            fallbackToAudioPreview(autoPlay = true)
                        } else {
                            syncBridgeFromState()
                        }
                    } else {
                        fallbackToAudioPreview(autoPlay = true)
                    }
                }
            }
            "local" -> {
                isYouTubeActive = false
                KorakaYouTubeBridge.stop()
                _activeAudioProvider.value = "local"
                if (current.sourceLabel == "File HP" && !current.previewUrl.isNullOrBlank()) {
                    loadedExoTrackId = current.id
                    runCatching {
                        exoPlayer.setMediaItem(MediaItem.fromUri(current.previewUrl))
                        exoPlayer.prepare()
                        exoPlayer.playWhenReady = true
                    }
                } else {
                    _playerState.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "Pilih lagu dari Koleksi → File HP untuk mode offline."
                        )
                    }
                }
            }
            "preview", "audius", "direct", "deezer" -> {
                isYouTubeActive = false
                KorakaYouTubeBridge.stop()
                _activeAudioProvider.value = if (provider.equals("deezer", ignoreCase = true)) "deezer" else "direct"
                fallbackToAudioPreview(autoPlay = true)
            }
        }
    }

    fun retryCurrentTrack() {
        val state = _playerState.value
        val current = state.currentTrack ?: return
        autoRetryJob?.cancel()
        autoRetryCount = 0
        lastRetriedTrackId = current.id
        _playerState.update {
            it.copy(
                isBuffering = true,
                hasPlaybackError = false,
                errorMessage = null
            )
        }
        syncBridgeFromState()
        if (isYouTubeActive && !current.youtubeVideoId.isNullOrBlank()) {
            KorakaYouTubeBridge.loadTrack(current.youtubeVideoId, current.youtubeFallbackIds, autoPlay = true)
        } else if (!isYouTubeActive && loadedExoTrackId == current.id && runCatching { exoPlayer.mediaItemCount > 0 }.getOrDefault(false)) {
            val resumePos = state.positionMs.coerceAtLeast(0L)
            runCatching {
                exoPlayer.prepare()
                if (resumePos > 0L) exoPlayer.seekTo(resumePos)
                exoPlayer.playWhenReady = true
                exoPlayer.play()
            }.onFailure {
                playTrack(current, state.queue)
            }
        } else {
            playTrack(current, state.queue)
        }
    }

    fun stopPlaybackTotal() {
        autoRetryJob?.cancel()
        sleepTimerJob?.cancel()
        isYouTubeActive = false
        KorakaYouTubeBridge.stop()
        loadedExoTrackId = null
        runCatching {
            exoPlayer.playWhenReady = false
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
        _playerState.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                isLyricClockRunning = false,
                hasPlaybackError = false,
                errorMessage = null,
                positionMs = 0L,
                lyricPositionMs = 0L
            )
        }
        KorakaPlaybackBridge.clearTrack()
        KorakaPlaybackBridge.syncOverlayService(getApplication(), showWhenBackgrounded = false)
    }

    /**
     * Stops playback completely AND clears the active track so MiniPlayerBar dismisses cleanly.
     */
    fun stopAndDismissPlayback() {
        stopPlaybackTotal()
        _playerState.update {
            it.copy(
                currentTrack = null,
                queue = emptyList(),
                currentIndex = 0
            )
        }
    }

    fun removeFromQueue(index: Int) {
        _playerState.update { state ->
            if (index !in state.queue.indices) return@update state
            val updated = state.queue.toMutableList().apply { removeAt(index) }
            if (updated.isEmpty()) {
                return@update state.copy(queue = emptyList(), currentIndex = 0)
            }
            val newIndex = when {
                index < state.currentIndex -> state.currentIndex - 1
                index == state.currentIndex -> state.currentIndex.coerceAtMost(updated.lastIndex)
                else -> state.currentIndex
            }
            state.copy(queue = updated, currentIndex = newIndex)
        }
    }

    fun seekTo(positionMs: Long) {
        val safe = positionMs.coerceAtLeast(0L)
        if (isYouTubeActive) {
            KorakaYouTubeBridge.seekTo(safe)
        } else {
            runCatching { exoPlayer.seekTo(safe) }
        }
        _playerState.update { it.copy(positionMs = safe) }
    }

    fun skipNext() {
        val state = _playerState.value
        if (state.queue.isEmpty()) return
        val nextIndex = if (state.isShuffle && state.queue.size > 1) {
            state.queue.indices.filter { it != state.currentIndex }.random()
        } else {
            (state.currentIndex + 1) % state.queue.size
        }
        playTrack(state.queue[nextIndex], state.queue)
    }

    fun skipPrevious() {
        val state = _playerState.value
        if (state.positionMs > 3000L) {
            seekTo(0L)
            return
        }
        if (state.queue.isEmpty()) return
        val prevIndex = if (state.currentIndex - 1 < 0) state.queue.lastIndex else state.currentIndex - 1
        playTrack(state.queue[prevIndex], state.queue)
    }

    private fun onTrackEnded() {
        val state = _playerState.value
        if (audioSettings.value.stopAfterCurrentTrack) {
            runCatching { exoPlayer.pause() }
            return
        }
        val autoNext = audioSettings.value.autoPlayNext
        when (state.repeatMode) {
            RepeatMode.ONE -> {
                runCatching {
                    exoPlayer.seekTo(0L)
                    exoPlayer.play()
                }
            }
            RepeatMode.ALL -> {
                if (autoNext) {
                    skipNext()
                }
            }
            RepeatMode.OFF -> {
                if (autoNext && state.currentIndex < state.queue.lastIndex) {
                    skipNext()
                }
            }
        }
    }

    fun toggleShuffle() {
        _playerState.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun cycleRepeatMode() {
        _playerState.update {
            val next = when (it.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            it.copy(repeatMode = next)
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        _playerState.update { it.copy(sleepTimerMinutes = minutes) }
        if (minutes != null && minutes > 0) {
            sleepTimerJob = viewModelScope.launch {
                delay(minutes * 60_000L)
                runCatching { exoPlayer.pause() }
                if (isYouTubeActive) KorakaYouTubeBridge.pause()
                _playerState.update { it.copy(sleepTimerMinutes = null, isLyricClockRunning = false) }
            }
        }
    }

    fun setFocusTimer(minutes: Int?) {
        focusTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _focusMinutesRemaining.value = null
            return
        }
        _focusMinutesRemaining.value = minutes
        _socialNotice.value = "Mode Fokus aktif ($minutes menit). Semangat!"
        focusTimerJob = viewModelScope.launch {
            var remaining = minutes
            while (remaining > 0) {
                delay(60_000L)
                remaining--
                _focusMinutesRemaining.value = if (remaining > 0) remaining else null
            }
            _socialNotice.value = "Sesi Fokus selesai! Waktunya istirahat sejenak."
        }
    }

    fun queueSimilarTracks(track: MusicTrack) {
        viewModelScope.launch {
            _socialNotice.value = "Mencari lagu serupa untuk ${track.title}..."
            val similar = repository.fetchSimilarTracks(track).getOrDefault(emptyList())
            if (similar.isEmpty()) {
                _socialNotice.value = "Belum ditemukan lagu serupa yang cocok saat ini."
                return@launch
            }
            var addedCount = 0
            _playerState.update { st ->
                val existingIds = st.queue.map { it.id }.toSet()
                val toAdd = similar.filter { it.id !in existingIds }
                addedCount = toAdd.size
                st.copy(queue = st.queue + toAdd)
            }
            _socialNotice.value = if (addedCount > 0) {
                "Ditambahkan $addedCount lagu serupa ke antrean"
            } else {
                "Semua lagu serupa sudah ada di antrean"
            }
        }
    }

    fun openArtistFromTrack(track: MusicTrack) {
        playlistTracksJob?.cancel()
        val cleanArtist = track.artist.ifBlank { "Artis" }
        _collectionDetail.value = CollectionDetailState(
            title = cleanArtist,
            subtitle = "Memuat profil artis...",
            imageUrl = track.artworkUrl,
            isLoading = true,
            isArtist = true,
            isBioLoading = true
        )
        viewModelScope.launch {
            val resolved = repository.resolveArtistForTrack(track)
            if (resolved != null) {
                openArtistDetail(resolved)
            } else {
                val tracksDef = async { repository.searchSongs(cleanArtist).getOrDefault(emptyList()) }
                val bioDef = async { repository.fetchArtistBiography(cleanArtist, audioSettings.value.appLanguageCode) }
                val tracks = tracksDef.await()
                val bio = bioDef.await()
                _collectionDetail.update {
                    it.copy(
                        isLoading = false,
                        subtitle = "Artis Koraka",
                        tracks = tracks.ifEmpty { listOf(track) },
                        metaLine = "${tracks.size.coerceAtLeast(1)} Lagu",
                        artistBio = bio,
                        isBioLoading = false
                    )
                }
            }
        }
    }

    // Search
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        if (newQuery.isBlank()) {
            searchJob?.cancel()
            _songResults.value = UiState.Success(emptyList())
            _albumResults.value = UiState.Success(emptyList())
            _artistResults.value = UiState.Success(emptyList())
        } else {
            performSearch(newQuery, immediate = false)
        }
    }

    fun onSearchFilterChange(filter: SearchFilter) {
        _searchFilter.value = filter
        if (_searchQuery.value.isNotBlank()) {
            performSearch(_searchQuery.value, immediate = true)
        }
    }

    fun quickSearch(query: String) {
        _searchQuery.value = query
        performSearch(query, immediate = true)
    }

    fun performSearch(query: String = _searchQuery.value, immediate: Boolean = false) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) delay(320)
            _recentSearches.update { list ->
                (listOf(trimmed) + list.filterNot { it.equals(trimmed, ignoreCase = true) }).take(8)
            }
            when (_searchFilter.value) {
                SearchFilter.SONGS -> {
                    _songResults.value = UiState.Loading
                    _songResults.value = repository.searchSongs(trimmed).fold(
                        onSuccess = { UiState.Success(it) },
                        onFailure = { UiState.Error("Gagal mencari lagu.") }
                    )
                }
                SearchFilter.ALBUMS -> {
                    _albumResults.value = UiState.Loading
                    _albumResults.value = repository.searchAlbums(trimmed).fold(
                        onSuccess = { UiState.Success(it) },
                        onFailure = { UiState.Error("Gagal mencari album.") }
                    )
                }
                SearchFilter.ARTISTS -> {
                    _artistResults.value = UiState.Loading
                    _artistResults.value = repository.searchArtists(trimmed).fold(
                        onSuccess = { UiState.Success(it) },
                        onFailure = { UiState.Error("Gagal mencari artis.") }
                    )
                }
            }
        }
    }

    // Collection Detail Loaders
    fun openAlbumDetail(album: MusicAlbum) {
        playlistTracksJob?.cancel()
        _collectionDetail.value = CollectionDetailState(
            title = album.title,
            subtitle = album.artist,
            imageUrl = album.artworkUrl,
            isLoading = true,
            metaLine = listOfNotNull(
                album.genre.takeIf { it.isNotBlank() },
                album.releaseDate.take(4).takeIf { it.isNotBlank() },
                "${album.trackCount} Lagu".takeIf { album.trackCount > 0 }
            ).joinToString(" • ")
        )
        viewModelScope.launch {
            val tracks = repository.fetchAlbumTracks(album.id).getOrDefault(emptyList())
            _collectionDetail.update { it.copy(isLoading = false, tracks = tracks) }
        }
    }

    fun openArtistDetail(artist: MusicArtist) {
        playlistTracksJob?.cancel()
        _collectionDetail.value = CollectionDetailState(
            title = artist.name,
            subtitle = "Artis Terverifikasi",
            imageUrl = artist.pictureUrl,
            isLoading = true,
            isArtist = true,
            artist = artist,
            fanCount = artist.fanCount,
            albumCount = artist.albumCount,
            metaLine = "${formatCount(artist.fanCount)} Pengikut • ${artist.albumCount} Album",
            artistBio = "",
            isBioLoading = true
        )
        viewModelScope.launch {
            val detailDef = async { repository.fetchArtistDetail(artist.id) }
            val tracksDef = async { repository.fetchArtistTopTracks(artist.id) }
            val albumsDef = async { repository.fetchArtistAlbums(artist.id) }
            val bioDef = async { repository.fetchArtistBiography(artist.name, audioSettings.value.appLanguageCode) }
            val freshArtist = detailDef.await().getOrNull() ?: artist
            val tracks = tracksDef.await().getOrDefault(emptyList())
            val albums = albumsDef.await().getOrDefault(emptyList())
            val bio = bioDef.await()
            _collectionDetail.update {
                it.copy(
                    isLoading = false,
                    title = freshArtist.name.ifBlank { artist.name },
                    imageUrl = freshArtist.pictureUrl.ifBlank { artist.pictureUrl },
                    artist = freshArtist,
                    fanCount = maxOf(freshArtist.fanCount, artist.fanCount),
                    albumCount = maxOf(freshArtist.albumCount, albums.size),
                    tracks = tracks,
                    albums = albums,
                    metaLine = "${formatCount(maxOf(freshArtist.fanCount, artist.fanCount))} Pengikut • ${maxOf(freshArtist.albumCount, albums.size)} Album",
                    artistBio = bio,
                    isBioLoading = false
                )
            }
        }
    }

    fun openPlaylistDetail(playlist: MusicPlaylist) {
        playlistTracksJob?.cancel()
        _collectionDetail.value = CollectionDetailState(
            title = playlist.name,
            subtitle = playlist.description.ifBlank { "Playlist Pribadi" },
            imageUrl = playlist.coverUrl,
            isLoading = true,
            playlistId = playlist.id,
            metaLine = "${playlist.trackCount} Lagu"
        )
        playlistTracksJob = viewModelScope.launch {
            repository.observePlaylistTracks(playlist.id)
                .catch { _collectionDetail.update { state -> state.copy(isLoading = false) } }
                .collect { tracks ->
                    _collectionDetail.update {
                        it.copy(
                            isLoading = false,
                            tracks = tracks,
                            metaLine = "${tracks.size} Lagu",
                            imageUrl = it.imageUrl.ifBlank { tracks.firstOrNull()?.artworkUrl.orEmpty() }
                        )
                    }
                }
        }
    }

    // Favorites & Playlists
    fun toggleLike(track: MusicTrack) {
        val isLiked = likedTracks.value.any { it.id == track.id }
        viewModelScope.launch {
            repository.toggleLike(track, isLiked)
            scheduleAutoCloudSync()
        }
    }

    fun playShuffleFavorites() {
        val list = likedTracks.value
        if (list.isEmpty()) return
        val shuffled = list.shuffled()
        _playerState.update { it.copy(isShuffle = true) }
        playTrack(shuffled.first(), shuffled)
    }

    fun createPlaylist(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(name, description)
            scheduleAutoCloudSync()
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            scheduleAutoCloudSync()
        }
    }

    fun addTrackToPlaylist(playlistId: Long, track: MusicTrack) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlistId, track)
            scheduleAutoCloudSync()
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, trackId)
            scheduleAutoCloudSync()
        }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    override fun onCleared() {
        autoRetryJob?.cancel()
        autoSyncJob?.cancel()
        sleepTimerJob?.cancel()
        focusTimerJob?.cancel()
        lyricsJob?.cancel()
        releaseAudioEffects()
        runCatching { exoPlayer.release() }
        super.onCleared()
    }

    private fun formatCount(n: Int): String = when {
        n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000f)
        n >= 1_000 -> String.format(Locale.US, "%.1fK", n / 1_000f)
        else -> "$n"
    }

    class Factory(
        private val application: Application,
        private val repository: MusicRepository,
        private val audioSettingsRepository: AudioSettingsRepository,
        private val cloudSyncRepository: CloudSyncRepository,
        private val socialChatRepository: SocialChatRepository,
        private val aiMusicService: AiMusicRecommendationService,
        private val gitHubUpdateChecker: GitHubUpdateChecker
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MusicViewModel(
                application,
                repository,
                audioSettingsRepository,
                cloudSyncRepository,
                socialChatRepository,
                aiMusicService,
                gitHubUpdateChecker
            ) as T
        }
    }
}
