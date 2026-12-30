package com.example.ui

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AudioSettingsRepository
import com.example.data.model.MusicPlaylist
import com.example.data.model.MusicTrack
import com.example.data.remote.AiMusicRecommendationService
import com.example.data.remote.AiTrackSuggestion
import com.example.data.remote.GitHubUpdateChecker
import com.example.data.repository.CloudSyncRepository
import com.example.data.repository.MusicRepository
import com.example.data.repository.SocialChatRepository
import com.example.ui.components.CompactMiniPlayerPill
import com.example.ui.components.DailyStreakGuideSheet
import com.example.ui.components.FriendStreakGuideSheet
import com.example.ui.components.KorakaPersistentYouTubeHost
import com.example.ui.components.KorakaSplashOverlay
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.screens.music.AccountScreen
import com.example.ui.screens.music.AiCuratorScreen
import com.example.ui.screens.music.CollectionDetailScreen
import com.example.ui.screens.music.GenreDetailModal
import com.example.ui.screens.music.MusicHomeScreen
import com.example.ui.screens.music.MusicLibraryScreen
import com.example.ui.screens.music.MusicSearchScreen
import com.example.ui.screens.music.NowPlayingScreen
import com.example.ui.screens.music.SettingsActions
import com.example.ui.screens.onboarding.WelcomeOnboardingScreen
import com.example.ui.screens.social.AddFriendScreen
import com.example.ui.screens.social.ChatConversationScreen
import com.example.ui.screens.social.FriendsHubScreen
import com.example.ui.screens.social.KorakaStoryComposerScreen
import com.example.ui.screens.social.KorakaStoryViewerOverlay
import com.example.ui.screens.studio.PosterStudioScreen
import com.example.ui.auth.KorakaAuthValidation
import com.example.ui.screens.music.KorakaRecapOverlay
import com.example.ui.theme.KorakaSurfaceStyle
import com.example.ui.theme.KorakaTheme
import com.example.ui.theme.LocalIsKorakaDark
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.theme.LocalKorakaSurfaceStyle
import com.example.ui.theme.findKorakaLanguage
import com.example.ui.viewmodel.MusicViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class MusicTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    SEARCH(R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
    FRIENDS(R.string.nav_friends, Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_friends"),
    LIBRARY(R.string.nav_library, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library"),
    ACCOUNT(R.string.nav_account, Icons.Rounded.Person, Icons.Outlined.Person, "nav_account")
}

@Composable
fun KorakaApp(
    repository: MusicRepository,
    audioSettingsRepository: AudioSettingsRepository,
    cloudSyncRepository: CloudSyncRepository,
    socialChatRepository: SocialChatRepository,
    aiMusicService: AiMusicRecommendationService,
    gitHubUpdateChecker: GitHubUpdateChecker
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: MusicViewModel = viewModel(
        factory = MusicViewModel.Factory(
            application = application,
            repository = repository,
            audioSettingsRepository = audioSettingsRepository,
            cloudSyncRepository = cloudSyncRepository,
            socialChatRepository = socialChatRepository,
            aiMusicService = aiMusicService,
            gitHubUpdateChecker = gitHubUpdateChecker
        )
    )

    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val activeAudioProvider by viewModel.activeAudioProvider.collectAsStateWithLifecycle()
    val lyricsState by viewModel.lyricsState.collectAsStateWithLifecycle()
    val isLyricsLoading by viewModel.isLyricsLoading.collectAsStateWithLifecycle()
    val isTranslatingLyrics by viewModel.isTranslatingLyrics.collectAsStateWithLifecycle()
    val audioSettings by viewModel.audioSettings.collectAsStateWithLifecycle()
    val accountState by viewModel.accountState.collectAsStateWithLifecycle()
    val likedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
    val historyTracks by viewModel.historyTracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val followedArtists by viewModel.followedArtists.collectAsStateWithLifecycle()
    val localTracks by viewModel.localTracks.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val songResults by viewModel.songResults.collectAsStateWithLifecycle()
    val albumResults by viewModel.albumResults.collectAsStateWithLifecycle()
    val artistResults by viewModel.artistResults.collectAsStateWithLifecycle()
    val collectionDetail by viewModel.collectionDetail.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val isAiResponding by viewModel.isAiResponding.collectAsStateWithLifecycle()
    val aiResolvingTrackTitle by viewModel.aiResolvingTrackTitle.collectAsStateWithLifecycle()
    val genreDetailState by viewModel.genreDetailState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val friendsList by viewModel.friendsList.collectAsStateWithLifecycle()
    val incomingFriendRequests by viewModel.incomingFriendRequests.collectAsStateWithLifecycle()
    val suggestedUsers by viewModel.suggestedUsers.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val pendingStoryUploads by viewModel.pendingStoryUploads.collectAsStateWithLifecycle()
    val userSearchResults by viewModel.userSearchResults.collectAsStateWithLifecycle()
    val activeChatFriend by viewModel.activeChatFriend.collectAsStateWithLifecycle()
    val activeChatRoom by viewModel.activeChatRoom.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val socialNotice by viewModel.socialNotice.collectAsStateWithLifecycle()
    val friendStreaks by viewModel.friendStreaks.collectAsStateWithLifecycle()
    val focusMinutesRemaining by viewModel.focusMinutesRemaining.collectAsStateWithLifecycle()

    var showDailyStreakGuide by remember { mutableStateOf(false) }
    var friendStreakGuideTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var showStoryComposer by remember { mutableStateOf(false) }
    var showRecap by remember { mutableStateOf(false) }
    var activeStoryAuthorUid by remember { mutableStateOf<String?>(null) }
    var showSplash by remember { mutableStateOf(true) }
    var hasPromptedNotifications by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.markNotifSplashPrompted()
        com.example.ui.notifications.KorakaNotificationHelper.ensureChannels(context)
    }

    LaunchedEffect(showSplash, audioSettings.autoSyncCloud, audioSettings.onboardingCompleted) {
        if (!showSplash && audioSettings.autoSyncCloud && audioSettings.onboardingCompleted) {
            viewModel.runSilentSignIn(context)
        }
    }

    LaunchedEffect(showSplash, audioSettings.notifSplashPrompted) {
        if (!showSplash && !audioSettings.notifSplashPrompted && !hasPromptedNotifications) {
            hasPromptedNotifications = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !com.example.ui.notifications.KorakaNotificationHelper.hasNotificationPermission(context)
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.markNotifSplashPrompted()
                com.example.ui.notifications.KorakaNotificationHelper.ensureChannels(context)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, accountState.user?.uid) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.setPresenceOnline(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.setPresenceOnline(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Silent GitHub Releases update check when configured
    LaunchedEffect(showSplash, audioSettings.autoCheckUpdates, audioSettings.githubRepoSlug) {
        if (!showSplash && audioSettings.autoCheckUpdates && audioSettings.githubRepoSlug.isNotBlank()) {
            viewModel.checkGitHubUpdate(audioSettings.githubRepoSlug, silent = true)
        }
    }

    val likedIds = remember(likedTracks) { likedTracks.map { it.id }.toSet() }
    val followedArtistIds = remember(followedArtists) { followedArtists.map { it.id }.toSet() }
    val friendUidSet = remember(friendsList) { friendsList.filter { it.isAddedFriend }.map { it.friendUid }.toSet() }
    val effectiveGreetingName = KorakaAuthValidation.resolveAccountDisplayName(
        user = accountState.user,
        customGreetingName = audioSettings.customGreetingName,
        fallback = ""
    )
    val effectiveAvatarUrl = audioSettings.customAvatarUri.ifBlank {
        accountState.user?.photoUrl?.toString().orEmpty()
    }

    var activeTab by remember { mutableStateOf(MusicTab.HOME) }
    var showDetail by remember { mutableStateOf(false) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var openOnLyrics by remember { mutableStateOf(false) }
    var pendingPlaylistTrack by remember { mutableStateOf<MusicTrack?>(null) }
    var isHomeScrollCollapsed by remember { mutableStateOf(false) }
    var showAiCurator by remember { mutableStateOf(false) }
    var showAddFriend by remember { mutableStateOf(false) }
    var isAccountFullscreenSubpage by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab, showDetail) {
        if (activeTab != MusicTab.HOME || showDetail) {
            isHomeScrollCollapsed = false
        }
        if (activeTab != MusicTab.ACCOUNT || showDetail) {
            isAccountFullscreenSubpage = false
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun showToast(message: String) {
        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
    }

    LaunchedEffect(socialNotice) {
        socialNotice?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSocialNotice()
        }
    }

    fun openExternalUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            showToast("Unable to open link")
        }
    }

    var showStudio by remember { mutableStateOf(false) }
    var studioTrack by remember { mutableStateOf<MusicTrack?>(null) }
    var studioLyricLine by remember { mutableStateOf<String?>(null) }

    val openStudio: (MusicTrack?, String?) -> Unit = { track, lyric ->
        studioTrack = track ?: playerState.currentTrack ?: homeState.fullAudioTracks.firstOrNull() ?: homeState.globalChart.firstOrNull()
        studioLyricLine = lyric
        showStudio = true
    }

    val hasWallpaper = audioSettings.customWallpaperEnabled && audioSettings.customWallpaperUri.isNotBlank()

    KorakaTheme(
        themeMode = audioSettings.themeMode,
        surfaceStyle = audioSettings.uiSurfaceStyle,
        accentPalette = audioSettings.accentPalette,
        languageCode = audioSettings.appLanguageCode,
        hasCustomWallpaper = hasWallpaper
    ) {
        val cs = MaterialTheme.colorScheme
        val strings = LocalKorakaStrings.current
        val surfaceStyle = LocalKorakaSurfaceStyle.current
        val isDark = LocalIsKorakaDark.current
        val isLiquidGlass = surfaceStyle == KorakaSurfaceStyle.LIQUID_GLASS

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(cs.background)
        ) {
            val wallpaperUri = remember(audioSettings.customWallpaperUri) {
                if (hasWallpaper) runCatching { Uri.parse(audioSettings.customWallpaperUri) }.getOrNull() else null
            }
            if (wallpaperUri != null) {
                AsyncImage(
                    model = wallpaperUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isDark) Color.Black.copy(alpha = 0.44f)
                            else Color.White.copy(alpha = 0.22f)
                        )
                )
            }
            val isWideScreen = maxWidth >= 600.dp

            val playAndMaybeOpen: (MusicTrack, List<MusicTrack>) -> Unit = { track, queue ->
                viewModel.playTrack(track, queue)
                val willPlayYtFull = !track.isFullTrack && audioSettings.inAppYoutubePlayer && viewModel.isYouTubeApiConfigured
                if (audioSettings.autoOpenPlayer || willPlayYtFull) {
                    openOnLyrics = false
                    showNowPlaying = true
                }
            }

            val settingsActions = remember(
                viewModel,
                context,
                accountState.isOwner,
                audioSettings.autoCheckUpdates,
                audioSettings.githubRepoSlug,
                strings
            ) {
                SettingsActions(
                    onGoogleSignIn = { viewModel.signInWithGoogle(context) },
                    onSignOut = { viewModel.signOut(context) },
                    onSyncNow = { viewModel.syncWithCloud(silent = false) },
                    onSpeedChange = viewModel::setPlaybackSpeed,
                    onPitchChange = viewModel::setPlaybackPitch,
                    onVolumeChange = viewModel::setPlayerVolume,
                    onAutoNextChange = viewModel::setAutoPlayNext,
                    onSkipSilenceChange = viewModel::setSkipSilence,
                    onBassBoostChange = viewModel::setBassBoostStrength,
                    onVirtualizerChange = viewModel::setVirtualizerStrength,
                    onEqPresetChange = viewModel::setEqualizerPreset,
                    onStreamQualityChange = viewModel::setStreamQuality,
                    onPrioritizeFullChange = viewModel::setPrioritizeFullDuration,
                    onAutoSyncChange = viewModel::setAutoSyncCloud,
                    onCustomGreetingChange = { name ->
                        viewModel.setCustomGreetingName(name)
                        showToast(strings.actionSave)
                    },
                    onShowHomeGreetingChange = viewModel::setShowHomeGreeting,
                    onShowHomeAvatarChange = viewModel::setShowHomeAvatar,
                    onShowSourceBadgesChange = viewModel::setShowSourceBadges,
                    onShowChartRanksChange = viewModel::setShowChartRanks,
                    onAutoOpenPlayerChange = viewModel::setAutoOpenPlayer,
                    onLyricsFontScaleChange = viewModel::setLyricsFontScale,
                    onAutoScrollLyricsChange = viewModel::setAutoScrollLyrics,
                    onShowLyricTimestampsChange = viewModel::setShowLyricTimestamps,
                    onDefaultLyricOffsetChange = viewModel::setDefaultLyricOffsetMs,
                    onCatalogRegionChange = { region ->
                        viewModel.setCatalogRegion(region)
                        showToast("${strings.settingsCatalog}: $region")
                    },
                    onDataSaverChange = viewModel::setDataSaverMode,
                    onHapticChange = viewModel::setHapticFeedbackEnabled,
                    onShowLyricTranslationChange = viewModel::setShowLyricTranslation,
                    onLyricTranslationLangChange = viewModel::setLyricTranslationLang,
                    onLyricSweepEffectChange = viewModel::setLyricSweepEffect,
                    onLyricAlignmentChange = viewModel::setLyricAlignment,
                    onCollapseNavOnScrollChange = viewModel::setCollapseNavOnScroll,
                    onPosterGlassEffectChange = viewModel::setPosterGlassEffect,
                    onAudioFadeTransitionChange = viewModel::setAudioFadeTransition,
                    onRepeatDefaultModeChange = viewModel::setRepeatDefaultMode,
                    onInAppYoutubePlayerChange = viewModel::setInAppYoutubePlayer,
                    onShowArtistStoriesChange = viewModel::setShowArtistStories,
                    onStopAfterCurrentTrackChange = viewModel::setStopAfterCurrentTrack,
                    onResetAudioPreferences = {
                        viewModel.resetAudioPreferences()
                        showToast(strings.actionDone)
                    },
                    onResetAllPreferences = {
                        viewModel.resetAllPreferences()
                        showToast(strings.actionDone)
                    },
                    onClearLocalTracks = {
                        viewModel.clearLocalTracks()
                        showToast(strings.actionClear)
                    },
                    onSleepTimerSelect = { mins ->
                        viewModel.setSleepTimer(mins)
                        showToast(if (mins != null) "${strings.playerSleepTimer}: ${mins}m" else "${strings.playerSleepTimer}: ${strings.playerSleepOff}")
                    },
                    onClearHistory = {
                        viewModel.clearHistory()
                        showToast(strings.actionClear)
                    },
                    onAppLanguageCodeChange = { code ->
                        viewModel.setAppLanguageCode(code)
                        val chosen = findKorakaLanguage(code)
                        showToast("${chosen.flag} ${chosen.nativeName}")
                    },
                    onThemeModeChange = viewModel::setThemeMode,
                    onUiSurfaceStyleChange = viewModel::setUiSurfaceStyle,
                    onAccentPaletteChange = viewModel::setAccentPalette,
                    onCompactDensityChange = viewModel::setCompactTrackDensity,
                    onGithubRepoSlugChange = { slug ->
                        if (accountState.isOwner) {
                            viewModel.saveOwnerGithubConfig(slug, audioSettings.autoCheckUpdates)
                        }
                    },
                    onAutoCheckUpdatesChange = { enabled ->
                        if (accountState.isOwner) {
                            viewModel.saveOwnerGithubConfig(audioSettings.githubRepoSlug, enabled)
                        }
                    },
                    onCheckUpdateNow = { slug -> viewModel.checkGitHubUpdate(slug, silent = false) },
                    onUpdateCustomAvatar = { uri ->
                        viewModel.updateCustomAvatarFromPicker(uri)
                        showToast(strings.settingsPhotoUpdated)
                    },
                    onResetCustomAvatar = {
                        viewModel.clearCustomAvatar()
                        showToast(strings.settingsPhotoReset)
                    },
                    onDynamicIslandEnabledChange = viewModel::setDynamicIslandEnabled,
                    onDynamicIslandColorChange = viewModel::setDynamicIslandColorHex,
                    onDynamicIslandAccentChange = viewModel::setDynamicIslandAccentHex,
                    onDynamicIslandSizeChange = viewModel::setDynamicIslandSize,
                    onDynamicIslandSpinSpeedChange = viewModel::setDynamicIslandSpinSpeed,
                    onDynamicIslandShowTimeChange = viewModel::setDynamicIslandShowTime,
                    onDynamicIslandOpacityChange = viewModel::setDynamicIslandOpacity,
                    onPreferredAudioProviderChange = viewModel::setPreferredAudioProvider,
                    onPickCustomWallpaper = { uri ->
                        viewModel.importCustomWallpaperFromUri(context, uri)
                        showToast("Wallpaper diperbarui")
                    },
                    onToggleCustomWallpaper = viewModel::setCustomWallpaperEnabled,
                    onClearCustomWallpaper = {
                        viewModel.clearCustomWallpaper()
                        showToast("Wallpaper dihapus")
                    },
                    onPublishInfoPost = { body ->
                        viewModel.publishInfoPost(body)
                        showToast("Info dipublikasikan")
                    },
                    onToggleInfoReaction = viewModel::toggleInfoPostReaction,
                    onAddInfoComment = { postId, body ->
                        viewModel.addInfoPostComment(postId, body)
                        showToast("Komentar dikirim")
                    }
                )
            }

            val mainContent: @Composable () -> Unit = {
                if (showDetail) {
                    CollectionDetailScreen(
                        detail = collectionDetail,
                        likedIds = likedIds,
                        playerState = playerState,
                        isArtistFollowed = collectionDetail.artist?.id in followedArtistIds,
                        showArtistStories = audioSettings.showArtistStories,
                        onToggleFollowArtist = { artist ->
                            val wasFollowed = artist.id in followedArtistIds
                            viewModel.toggleFollowArtist(artist)
                            showToast("${if (wasFollowed) strings.actionUnfollow else strings.actionFollowing}: ${artist.name}")
                        },
                        onAlbumClick = { album -> viewModel.openAlbumDetail(album) },
                        onBack = { showDetail = false },
                        onPlayTrack = playAndMaybeOpen,
                        onLikeTrack = { viewModel.toggleLike(it) },
                        onAddToPlaylist = { pendingPlaylistTrack = it },
                        onRemoveFromPlaylist = { playlistId, trackId ->
                            viewModel.removeTrackFromPlaylist(playlistId, trackId)
                            showToast(strings.actionDone)
                        }
                    )
                } else {
                    when (activeTab) {
                        MusicTab.HOME -> MusicHomeScreen(
                            uiState = homeState,
                            history = historyTracks,
                            likedIds = likedIds,
                            playerState = playerState,
                            compactRows = audioSettings.compactTrackDensity,
                            onRefresh = viewModel::loadHomeFeed,
                            onOpenSearch = { activeTab = MusicTab.SEARCH },
                            onOpenAiCurator = { showAiCurator = true },
                            onOpenGenre = viewModel::openGenreDetail,
                            onMoodSelect = viewModel::selectMood,
                            onPlayMoodMix = viewModel::playMoodMix,
                            onPlayTrack = playAndMaybeOpen,
                            onPlayTrackWithLyrics = { track, queue ->
                                viewModel.playTrack(track, queue)
                                openOnLyrics = true
                                showNowPlaying = true
                            },
                            onLikeTrack = viewModel::toggleLike,
                            onAddToPlaylist = { pendingPlaylistTrack = it },
                            onArtistClick = { artist ->
                                viewModel.openArtistDetail(artist)
                                showDetail = true
                            },
                            userDisplayName = effectiveGreetingName.ifBlank { null },
                            userPhotoUrl = effectiveAvatarUrl.ifBlank { null },
                            showGreeting = audioSettings.showHomeGreeting,
                            showHomeAvatar = audioSettings.showHomeAvatar,
                            showSourceBadges = audioSettings.showSourceBadges,
                            showChartRanks = audioSettings.showChartRanks,
                            regionLabel = audioSettings.catalogRegion,
                            onOpenAccount = { activeTab = MusicTab.ACCOUNT },
                            onScrollCollapsedChange = { collapsed ->
                                if (audioSettings.collapseNavOnScroll) {
                                    isHomeScrollCollapsed = collapsed
                                }
                            },
                            dailyStreakDays = audioSettings.dailyStreakDays,
                            focusMinutesRemaining = focusMinutesRemaining,
                            onOpenDailyStreakGuide = { showDailyStreakGuide = true },
                            onAlbumClick = { album ->
                                viewModel.openAlbumDetail(album)
                                showDetail = true
                            },
                            onToggleFocusTimer = viewModel::setFocusTimer
                        )

                        MusicTab.SEARCH -> {
                            val searchTrending = remember(
                                homeState.regionalChart,
                                homeState.fullAudioTracks,
                                homeState.globalChart
                            ) {
                                (homeState.regionalChart + homeState.fullAudioTracks + homeState.globalChart)
                                    .distinctBy { it.id }
                                    .take(12)
                            }
                            MusicSearchScreen(
                                query = searchQuery,
                                activeFilter = searchFilter,
                                recentSearches = recentSearches,
                                trendingTracks = searchTrending,
                                songResults = songResults,
                                albumResults = albumResults,
                                artistResults = artistResults,
                                likedIds = likedIds,
                                playerState = playerState,
                                compactRows = audioSettings.compactTrackDensity,
                            onQueryChange = viewModel::onSearchQueryChange,
                            onQuickSearch = viewModel::quickSearch,
                            onOpenGenre = viewModel::openGenreDetail,
                            onOpenAiCurator = { showAiCurator = true },
                            onFilterChange = viewModel::onSearchFilterChange,
                            onRetry = { viewModel.performSearch(immediate = true) },
                            onPlayTrack = playAndMaybeOpen,
                            onLikeTrack = viewModel::toggleLike,
                            onAddToPlaylist = { pendingPlaylistTrack = it },
                            onAlbumClick = { album ->
                                viewModel.openAlbumDetail(album)
                                showDetail = true
                            },
                            onArtistClick = { artist ->
                                viewModel.openArtistDetail(artist)
                                showDetail = true
                            },
                                showSourceBadges = audioSettings.showSourceBadges
                            )
                        }

                        MusicTab.FRIENDS -> FriendsHubScreen(
                            accountState = accountState,
                            ownPhotoUrl = effectiveAvatarUrl,
                            friends = friendsList,
                            onOpenAddFriend = { showAddFriend = true },
                            onOpenChat = { friend -> viewModel.openChat(friend) },
                            onRemoveFriend = { uid ->
                                viewModel.removeFriend(uid)
                                showToast(strings.friendsRemove)
                            },
                            onCopyIdFeedback = ::showToast,
                            onRetryKorakaId = viewModel::retryEnsureKorakaId,
                            incomingRequests = incomingFriendRequests,
                            onAcceptRequest = viewModel::acceptFriendRequest,
                            onDeclineRequest = viewModel::declineFriendRequest,
                            stories = stories,
                            pendingStoryUploads = pendingStoryUploads,
                            onAddStory = { showStoryComposer = true },
                            onOpenAuthorStories = { authorUid -> activeStoryAuthorUid = authorUid },
                            friendStreaks = friendStreaks,
                            onOpenFriendStreakGuide = { friend, days ->
                                val label = friend.friendName.ifBlank { friend.friendKorakaId }
                                friendStreakGuideTarget = label to days
                            }
                        )

                        MusicTab.LIBRARY -> {
                            val combinedCharts = remember(homeState.regionalChart, homeState.globalChart) {
                                (homeState.regionalChart + homeState.globalChart).distinctBy { it.id }.take(25)
                            }
                            MusicLibraryScreen(
                                likedTracks = likedTracks,
                                playlists = playlists,
                                localTracks = localTracks,
                                historyTracks = historyTracks,
                                followedArtists = followedArtists,
                                playerState = playerState,
                                compactRows = audioSettings.compactTrackDensity,
                                onExploreClick = { activeTab = MusicTab.SEARCH },
                                onOpenAiCurator = { showAiCurator = true },
                                onImportLocalAudio = { uris ->
                                    viewModel.importLocalAudioFiles(uris)
                                    showToast("${strings.libImportLocal}: ${uris.size}")
                                },
                                onShuffleFavorites = viewModel::playShuffleFavorites,
                                onPlayTrack = playAndMaybeOpen,
                                onLikeTrack = viewModel::toggleLike,
                                onAddToPlaylist = { pendingPlaylistTrack = it },
                                onCreatePlaylist = { name, desc ->
                                    viewModel.createPlaylist(name, desc)
                                    showToast("${strings.libNewPlaylist}: $name")
                                },
                                onOpenPlaylist = { playlist ->
                                    viewModel.openPlaylistDetail(playlist)
                                    showDetail = true
                                },
                                onDeletePlaylist = { id ->
                                    viewModel.deletePlaylist(id)
                                    showToast(strings.actionDone)
                                },
                                onClearHistory = {
                                    viewModel.clearHistory()
                                    showToast(strings.actionClear)
                                },
                                onArtistClick = { artist ->
                                    viewModel.openArtistDetail(artist)
                                    showDetail = true
                                },
                                onUnfollowArtist = { artist ->
                                    viewModel.toggleFollowArtist(artist)
                                    showToast("${strings.actionUnfollow}: ${artist.name}")
                                },
                                skipArtistDeleteConfirm = audioSettings.skipArtistDeleteConfirm,
                                onSetSkipArtistDeleteConfirm = viewModel::setSkipArtistDeleteConfirm,
                                onClearAllArtists = {
                                    viewModel.clearAllFollowedArtists()
                                    showToast(strings.actionClear)
                                },
                                onOpenStudio = { openStudio(playerState.currentTrack, null) },
                                topCharts = combinedCharts,
                                dailyStreakDays = audioSettings.dailyStreakDays,
                                audioSettings = audioSettings,
                                onOpenRecap = { showRecap = true },
                                onShareTastePassport = { payload ->
                                    if (payload.startsWith("Salin:")) {
                                        showToast("Paspor Musik berhasil disalin")
                                    } else {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, payload)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Paspor Koraka"))
                                        }
                                    }
                                }
                            )
                        }

                        MusicTab.ACCOUNT -> AccountScreen(
                            accountState = accountState,
                            audioSettings = audioSettings,
                            updateState = updateState,
                            likedCount = likedTracks.size,
                            playlistCount = playlists.size,
                            localCount = localTracks.size,
                            historyCount = historyTracks.size,
                            sleepTimerMinutes = playerState.sleepTimerMinutes,
                            isYouTubeApiConfigured = viewModel.isYouTubeApiConfigured,
                            actions = settingsActions,
                            onFullscreenSubpageChange = { isAccountFullscreenSubpage = it }
                        )
                    }
                }
            }

            if (!showSplash && isWideScreen) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (!isAccountFullscreenSubpage) {
                        NavigationRail(
                        containerColor = cs.surface,
                        contentColor = cs.onSurfaceVariant,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        MusicTab.entries.forEach { tab ->
                            val selected = !showDetail && activeTab == tab
                            val tabLabel = tabLabelFor(tab, strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    showDetail = false
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = {
                                    Text(text = tabLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = cs.primary,
                                    selectedTextColor = cs.primary,
                                    indicatorColor = cs.primaryContainer,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            mainContent()
                        }
                        if (playerState.currentTrack != null && !showNowPlaying && !isAccountFullscreenSubpage) {
                            MiniPlayerBar(
                                playerState = playerState,
                                onBarClick = {
                                    openOnLyrics = false
                                    showNowPlaying = true
                                },
                                onLyricsClick = {
                                    openOnLyrics = true
                                    showNowPlaying = true
                                },
                                onPlayPauseClick = viewModel::togglePlayPause,
                                onNextClick = viewModel::skipNext,
                                onDismiss = viewModel::stopAndDismissPlayback
                            )
                        }
                    }
                }
            } else if (!showSplash) {
                val isDockCollapsed = isHomeScrollCollapsed && audioSettings.collapseNavOnScroll && activeTab == MusicTab.HOME && !showDetail
                Box(modifier = Modifier.fillMaxSize()) {
                    mainContent()

                    if (!isAccountFullscreenSubpage) {
                        AnimatedContent(
                        targetState = isDockCollapsed,
                        transitionSpec = {
                            val bounceSlideIn = slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = 360f
                                ),
                                initialOffsetY = { (it * 0.85f).toInt() }
                            )
                            val bounceScaleIn = scaleIn(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = 380f
                                ),
                                initialScale = 0.78f
                            )
                            val bounceFadeIn = fadeIn(tween(180))
                            val hopOut = slideOutVertically(
                                animationSpec = tween(150),
                                targetOffsetY = { (it * 0.48f).toInt() }
                            ) + scaleOut(tween(150), targetScale = 0.86f) + fadeOut(tween(130))

                            (bounceSlideIn + bounceScaleIn + bounceFadeIn) togetherWith hopOut
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        label = "morph_bottom_dock"
                    ) { collapsed ->
                        if (collapsed) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (playerState.currentTrack != null && !showNowPlaying) {
                                    CompactMiniPlayerPill(
                                        playerState = playerState,
                                        onBarClick = {
                                            openOnLyrics = false
                                            showNowPlaying = true
                                        },
                                        onPlayPauseClick = viewModel::togglePlayPause,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }

                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isLiquidGlass && isDark -> cs.surfaceVariant.copy(alpha = 0.88f)
                                                isLiquidGlass -> Color.White.copy(alpha = 0.92f)
                                                else -> cs.surfaceVariant
                                            }
                                        )
                                        .border(
                                            0.9.dp,
                                            if (isLiquidGlass) cs.onSurface.copy(alpha = 0.16f) else cs.outlineVariant,
                                            CircleShape
                                        )
                                        .clickable { isHomeScrollCollapsed = false }
                                        .testTag("expand_nav_circle_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Tampilkan navigasi",
                                        tint = cs.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (playerState.currentTrack != null && !showNowPlaying) {
                                    MiniPlayerBar(
                                        playerState = playerState,
                                        onBarClick = {
                                            openOnLyrics = false
                                            showNowPlaying = true
                                        },
                                        onLyricsClick = {
                                            openOnLyrics = true
                                            showNowPlaying = true
                                        },
                                        onPlayPauseClick = viewModel::togglePlayPause,
                                        onNextClick = viewModel::skipNext,
                                        onDismiss = viewModel::stopAndDismissPlayback
                                    )
                                }

                                // Unified Draggable Pill Navigation Dock for BOTH Liquid Glass & Normal/Default modes
                                DraggablePillNavBar(
                                    activeTab = activeTab,
                                    isDetailOpen = showDetail,
                                    isLiquidGlass = isLiquidGlass,
                                    isDark = isDark,
                                    hapticsEnabled = audioSettings.hapticFeedbackEnabled,
                                    onTabSelect = { tab ->
                                        showDetail = false
                                        activeTab = tab
                                    }
                                )
                            }
                        }
                    }
                    }
                }
            }

            // Full-Screen Add Friend Overlay
            if (!showSplash) {
                AnimatedVisibility(
                    visible = showAddFriend,
                    enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                ) {
                    AddFriendScreen(
                        currentKorakaId = accountState.korakaId,
                        searchResults = userSearchResults,
                        existingFriendUids = friendUidSet,
                        onBack = { showAddFriend = false },
                        onSearch = viewModel::searchUsers,
                        onAddAndChat = { profile ->
                            showAddFriend = false
                            viewModel.addFriendAndOpenChat(profile)
                        },
                        suggestedUsers = suggestedUsers,
                        onSendFriendRequest = viewModel::sendFriendRequest,
                        onCopyIdFeedback = ::showToast,
                        onRefreshSuggestions = viewModel::loadSuggestedUsers
                    )
                }

                // Full-Screen Real-Time Chat Screen
                AnimatedVisibility(
                    visible = activeChatFriend != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    activeChatFriend?.let { friend ->
                    val chatStreakDays = friendStreaks[friend.friendUid] ?: 0
                    val friendHasStory = stories.any { it.isActive() && it.authorUid == friend.friendUid }
                    ChatConversationScreen(
                        currentUid = accountState.user?.uid.orEmpty(),
                        friend = friend,
                        room = activeChatRoom,
                        messages = activeChatMessages,
                        currentlyPlayingTrack = playerState.currentTrack,
                        onBack = viewModel::closeChat,
                        onSendMessage = viewModel::sendChatMessage,
                        onTypingChange = viewModel::setChatTyping,
                        onPlaySharedTrack = { shared ->
                            viewModel.playAiSuggestion(
                                AiTrackSuggestion(
                                    title = shared.title,
                                    artist = shared.artist,
                                    genre = shared.genre,
                                    year = "",
                                    vibeTag = "",
                                    reason = "",
                                    energyLevel = "",
                                    searchQuery = "${shared.title} ${shared.artist}".trim()
                                ),
                                useRemix = false
                            )
                            showToast("${strings.actionPlay}: ${shared.title}")
                        },
                        friendStreakDays = chatStreakDays,
                        onOpenFriendStreakGuide = {
                            val label = friend.friendName.ifBlank { friend.friendKorakaId }
                            friendStreakGuideTarget = label to chatStreakDays
                        },
                        friendHasStory = friendHasStory,
                        onOpenFriendStory = {
                            if (friendHasStory) activeStoryAuthorUid = friend.friendUid
                        }
                    )
                }
            }

            // Full-screen Now Playing Player
            AnimatedVisibility(
                visible = showNowPlaying && playerState.currentTrack != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                val currentTrack = playerState.currentTrack
                NowPlayingScreen(
                    playerState = playerState,
                    lyrics = lyricsState,
                    isLyricsLoading = isLyricsLoading,
                    isTranslatingLyrics = isTranslatingLyrics,
                    isLiked = currentTrack != null && currentTrack.id in likedIds,
                    startOnLyrics = openOnLyrics,
                    lyricsFontScale = audioSettings.lyricsFontScale,
                    autoScrollLyrics = audioSettings.autoScrollLyrics,
                    showLyricTimestamps = audioSettings.showLyricTimestamps,
                    showLyricTranslation = audioSettings.showLyricTranslation,
                    lyricTranslationLang = audioSettings.lyricTranslationLang,
                    lyricSweepEffect = audioSettings.lyricSweepEffect,
                    lyricAlignment = audioSettings.lyricAlignment,
                    posterGlassEffect = audioSettings.posterGlassEffect,
                    inAppYoutubePlayer = audioSettings.inAppYoutubePlayer,
                    activeAudioProvider = activeAudioProvider,
                    preferredAudioProvider = audioSettings.preferredAudioProvider,
                    onSelectPreferredProvider = viewModel::setPreferredAudioProvider,
                    onYouTubePlaybackActive = viewModel::setYouTubePlaybackActive,
                    onYouTubeProgress = viewModel::onYouTubeProgress,
                    onYouTubeEnded = viewModel::onYouTubeEnded,
                    onFallbackToAudio = { viewModel.fallbackToAudioPreview(autoPlay = true) },
                    onToggleTranslation = viewModel::setShowLyricTranslation,
                    onClose = {
                        com.example.ui.components.KorakaYouTubeBridge.updateSlot(null, false)
                        showNowPlaying = false
                        openOnLyrics = false
                    },
                    onPlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::skipNext,
                    onPrevious = viewModel::skipPrevious,
                    onSeek = viewModel::seekTo,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeatMode,
                    onToggleLike = viewModel::toggleLike,
                    onAddToPlaylist = { pendingPlaylistTrack = it },
                    onPlayQueueItem = { track -> viewModel.playTrack(track, playerState.queue) },
                    onSetSleepTimer = viewModel::setSleepTimer,
                    onSetLyricSyncMode = viewModel::setLyricSyncMode,
                    onToggleLyricClock = viewModel::toggleLyricClock,
                    onSeekLyricTo = viewModel::seekLyricTo,
                    onAdjustLyricOffset = viewModel::adjustLyricOffset,
                    onJumpLyricToChorus = viewModel::jumpLyricToChorus,
                    onResetLyricTiming = viewModel::resetLyricTiming,
                    onOpenStudio = { tr, line ->
                        com.example.ui.components.KorakaYouTubeBridge.updateSlot(null, false)
                        openStudio(tr, line)
                    },
                    onRetryPlayback = viewModel::retryCurrentTrack,
                    onRemoveFromQueue = viewModel::removeFromQueue,
                    onSwitchProvider = viewModel::switchPlaybackProvider,
                    onTryNextYtCandidate = viewModel::tryNextYouTubeCandidate,
                    focusMinutesRemaining = focusMinutesRemaining,
                    onArtistClick = { tr ->
                        com.example.ui.components.KorakaYouTubeBridge.updateSlot(null, false)
                        viewModel.openArtistFromTrack(tr)
                        showNowPlaying = false
                        showDetail = true
                    },
                    onQueueSimilarTracks = viewModel::queueSimilarTracks,
                    onSetFocusTimer = viewModel::setFocusTimer
                )
            }

            // Single persistent YouTube IFrame host kept alive across NowPlaying, Poster, Lyrics, and Dynamic Island!
            LaunchedEffect(showNowPlaying, showAiCurator, showStudio, genreDetailState.isOpen, showAddFriend, activeChatFriend) {
                if (!showNowPlaying || showAiCurator || showStudio || genreDetailState.isOpen || showAddFriend || activeChatFriend != null) {
                    com.example.ui.components.KorakaYouTubeBridge.updateSlot(null, false)
                }
            }
            KorakaPersistentYouTubeHost(modifier = Modifier)

            // Interactive Genre Detail Modal
            AnimatedVisibility(
                visible = genreDetailState.isOpen,
                enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
            ) {
                GenreDetailModal(
                    state = genreDetailState,
                    playerState = playerState,
                    likedIds = likedIds,
                    compactRows = audioSettings.compactTrackDensity,
                    onBack = viewModel::closeGenreDetail,
                    onPlayTrack = playAndMaybeOpen,
                    onToggleLike = viewModel::toggleLike,
                    onAddToPlaylist = { pendingPlaylistTrack = it },
                    onOpenArtist = { artist ->
                        viewModel.openArtistDetail(artist)
                        showDetail = true
                    }
                )
            }

            // Claude-style Conversational AI Music Chat Overlay
            AnimatedVisibility(
                visible = showAiCurator,
                enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
            ) {
                AiCuratorScreen(
                    messages = aiChatMessages,
                    isResponding = isAiResponding,
                    resolvingTrackTitle = aiResolvingTrackTitle,
                    onBack = { showAiCurator = false },
                    onSendMessage = viewModel::sendAiChatMessage,
                    onNewChat = viewModel::clearAiChat,
                    onPlaySuggestion = { suggestion, useRemix ->
                        viewModel.playAiSuggestion(suggestion, useRemix)
                        showToast("${strings.actionPlay}: ${suggestion.title}")
                    },
                    onAddToPlaylist = { suggestion ->
                        viewModel.resolveAiSuggestionForPlaylist(suggestion) { track ->
                            pendingPlaylistTrack = track
                        }
                    }
                )
            }

            // Interactive Koraka Poster Studio Overlay
            AnimatedVisibility(
                visible = showStudio,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                val pool = remember(playerState.currentTrack, homeState, likedTracks, historyTracks) {
                    (listOfNotNull(playerState.currentTrack) + homeState.fullAudioTracks + homeState.regionalChart + homeState.globalChart + likedTracks + historyTracks)
                        .distinctBy { it.id }
                }
                PosterStudioScreen(
                    availableTracks = pool,
                    initialTrack = studioTrack,
                    initialLyricLine = studioLyricLine,
                    currentLyrics = lyricsState,
                    onClose = { showStudio = false },
                    onMessage = ::showToast
                )
            }
            }

            // One-time Welcome Onboarding Screen (4 welcome steps + native Google Sign-In with skip)
            if (!showSplash && !audioSettings.onboardingCompleted) {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = audioSettings.appLanguageCode,
                    selectedThemeMode = audioSettings.themeMode,
                    selectedSurfaceStyle = audioSettings.uiSurfaceStyle,
                    selectedAccentPalette = audioSettings.accentPalette,
                    posterGlassEffect = audioSettings.posterGlassEffect,
                    compactTrackDensity = audioSettings.compactTrackDensity,
                    lyricsFontScale = audioSettings.lyricsFontScale,
                    lyricSweepEffect = audioSettings.lyricSweepEffect,
                    dynamicIslandEnabled = audioSettings.dynamicIslandEnabled,
                    accountState = accountState,
                    onLanguageSelect = viewModel::setAppLanguageCode,
                    onThemeSelect = viewModel::setThemeMode,
                    onSurfaceSelect = viewModel::setUiSurfaceStyle,
                    onAccentSelect = viewModel::setAccentPalette,
                    onPosterGlassChange = viewModel::setPosterGlassEffect,
                    onCompactDensityChange = viewModel::setCompactTrackDensity,
                    onLyricsFontScaleChange = viewModel::setLyricsFontScale,
                    onLyricSweepChange = viewModel::setLyricSweepEffect,
                    onDynamicIslandChange = viewModel::setDynamicIslandEnabled,
                    onGoogleSignIn = { viewModel.signInWithGoogle(context) },
                    onEmailSignIn = { email, pass ->
                        viewModel.signInWithEmail(email, pass, isIndo = strings.actionClose.equals("Tutup", ignoreCase = true))
                    },
                    onEmailRegister = { email, pass, confirm ->
                        viewModel.registerWithEmail(email, pass, confirm, isIndo = strings.actionClose.equals("Tutup", ignoreCase = true))
                    },
                    onSendPhoneOtp = { phone, onSent ->
                        val activity = context.findActivity()
                        if (activity != null) {
                            viewModel.sendPhoneOtp(
                                activity = activity,
                                e164Phone = phone,
                                isIndo = strings.actionClose.equals("Tutup", ignoreCase = true),
                                onCodeSent = onSent
                            )
                        } else {
                            showToast("Gagal membuka verifikasi nomor HP di layar ini.")
                        }
                    },
                    onVerifyPhoneOtp = { verificationId, code ->
                        viewModel.verifyPhoneOtp(
                            verificationId = verificationId,
                            smsCode = code,
                            isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)
                        )
                    },
                    onRequestPasswordReset = { email, onSuccess ->
                        viewModel.requestPasswordReset(
                            email = email,
                            isIndo = strings.actionClose.equals("Tutup", ignoreCase = true),
                            onSuccess = onSuccess
                        )
                    },
                    onVerifyEmailCode = { entered, expected, onSuccess ->
                        viewModel.verifyEmailCodeAndReload(
                            enteredCode = entered,
                            expectedCode = expected,
                            isIndo = strings.actionClose.equals("Tutup", ignoreCase = true),
                            onVerifiedSuccess = onSuccess
                        )
                    },
                    onCheckEmailVerifiedOnResume = { onVerified ->
                        viewModel.checkEmailVerifiedOnResume(onVerified)
                    },
                    onComplete = { viewModel.setOnboardingCompleted(true) }
                )
            }

            // 24h Multi-Media Story Composer & TikTok-Style Editor
            if (showStoryComposer) {
                val storyMusicPool = remember(
                    playerState.currentTrack,
                    homeState.fullAudioTracks,
                    homeState.regionalChart,
                    homeState.globalChart,
                    likedTracks,
                    historyTracks
                ) {
                    (listOfNotNull(playerState.currentTrack) +
                        homeState.fullAudioTracks +
                        homeState.regionalChart +
                        homeState.globalChart +
                        likedTracks +
                        historyTracks).distinctBy { it.id }
                }
                KorakaStoryComposerScreen(
                    currentTrack = playerState.currentTrack,
                    persistedMedia = audioSettings.persistedStoryMedia,
                    availableTracks = storyMusicPool,
                    favoriteTrackIds = audioSettings.storyFavoriteTrackIds,
                    recentTrackIds = audioSettings.storyRecentTrackIds,
                    onPersistNewMedia = { uris, isVid ->
                        viewModel.addPersistedStoryMedia(context, uris, isVid)
                    },
                    onToggleFavoriteTrack = viewModel::toggleStoryFavoriteTrack,
                    onRecordRecentTrack = viewModel::recordStoryRecentTrack,
                    onPublishDrafts = { drafts ->
                        viewModel.publishStoryDrafts(drafts)
                        showStoryComposer = false
                    },
                    onDismiss = { showStoryComposer = false }
                )
            }

            // Full-Screen Koraka Music Recap Overlay
            if (showRecap) {
                KorakaRecapOverlay(
                    userName = effectiveGreetingName.ifBlank { "Pendengar Koraka" },
                    audioSettings = audioSettings,
                    likedTracks = likedTracks,
                    historyTracks = historyTracks,
                    localTracks = localTracks,
                    followedArtists = followedArtists,
                    onShareRecap = { recapSummary ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, recapSummary)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Koraka Recap"))
                        }
                    },
                    onClose = { showRecap = false }
                )
            }

            // Full-Screen 24h Story Viewer Overlay (N (+M) pending upload progress)
            activeStoryAuthorUid?.let { authorUid ->
                val resolvedUid = accountState.user?.uid.orEmpty().ifBlank { "local_user" }
                val isSelf = authorUid == resolvedUid || authorUid == "local_user"
                val authorStories = remember(stories, authorUid, isSelf, resolvedUid) {
                    stories.filter { s ->
                        s.isActive() && if (isSelf) {
                            s.authorUid == resolvedUid || s.authorUid == "local_user"
                        } else {
                            s.authorUid == authorUid
                        }
                    }.sortedBy { it.createdAtMs }
                }
                KorakaStoryViewerOverlay(
                    stories = authorStories,
                    currentUid = resolvedUid,
                    pendingUploads = if (isSelf) pendingStoryUploads else emptyList(),
                    onClose = { activeStoryAuthorUid = null },
                    onDeleteStory = { id -> viewModel.deleteStory(id) },
                    onRecordStoryView = { id -> viewModel.recordStoryView(id) },
                    onToggleStoryLike = { id -> viewModel.toggleStoryLike(id) },
                    onReplyStory = { story, replyText -> viewModel.replyToStory(story, replyText) }
                )
            }

            // Animated Koraka Logo Launch Sequence
            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut(tween(280))
            ) {
                KorakaSplashOverlay(onFinished = { showSplash = false })
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isWideScreen) 84.dp else 148.dp)
            )
        }

        // GitHub Release Update Modal
        if (updateState.showDialog && updateState.release != null) {
            UpdateAvailableDialog(
                release = updateState.release!!,
                onDismiss = viewModel::dismissUpdateDialog,
                onDownloadClick = { url ->
                    viewModel.dismissUpdateDialog()
                    openExternalUrl(url)
                }
            )
        }

        pendingPlaylistTrack?.let { track ->
            AddToPlaylistSheet(
                track = track,
                playlists = playlists,
                onSelectPlaylist = { playlist ->
                    viewModel.addTrackToPlaylist(playlist.id, track)
                    pendingPlaylistTrack = null
                    showToast("${strings.libAddToPlaylistTitle}: ${playlist.name}")
                },
                onCreatePlaylist = { name ->
                    viewModel.createPlaylist(name)
                    showToast("${strings.libNewPlaylist}: $name")
                },
                onDismiss = { pendingPlaylistTrack = null }
            )
        }

        if (showDailyStreakGuide) {
            DailyStreakGuideSheet(
                currentDays = audioSettings.dailyStreakDays,
                onDismiss = { showDailyStreakGuide = false }
            )
        }

        friendStreakGuideTarget?.let { (friendName, streakDays) ->
            FriendStreakGuideSheet(
                friendName = friendName,
                currentDays = streakDays,
                onDismiss = { friendStreakGuideTarget = null }
            )
        }
    }
}

/**
 * Sleek pill navigation bar with a smooth draggable active thumb indicator.
 * Used across BOTH Liquid Glass and Normal/Default surface modes.
 */
@Composable
private fun DraggablePillNavBar(
    activeTab: MusicTab,
    isDetailOpen: Boolean,
    isLiquidGlass: Boolean,
    isDark: Boolean,
    hapticsEnabled: Boolean,
    onTabSelect: (MusicTab) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabs = MusicTab.entries
    val selectedIdx = tabs.indexOf(activeTab).coerceAtLeast(0)

    var isDragging by remember { mutableStateOf(false) }
    var dragIndexFloat by remember { mutableFloatStateOf(selectedIdx.toFloat()) }

    val settledIndex by animateFloatAsState(
        targetValue = selectedIdx.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
        label = "pill_thumb_index"
    )
    val visualIndex = if (isDragging) dragIndexFloat else settledIndex

    val thumbScale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.07f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pill_thumb_scale"
    )

    val rainbowShift by rememberInfiniteTransition(label = "glass_rainbow_pill").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glass_rainbow_shift"
    )

    val containerBg = when {
        isLiquidGlass && isDark -> cs.surfaceVariant.copy(alpha = 0.94f)
        isLiquidGlass -> Color.White.copy(alpha = 0.94f)
        else -> cs.surfaceVariant
    }
    val containerBorder = if (isLiquidGlass) {
        cs.onSurface.copy(alpha = if (isDark) 0.18f else 0.12f)
    } else {
        cs.outlineVariant
    }

    val currentActiveTab by rememberUpdatedState(activeTab)
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val currentOnTabSelect by rememberUpdatedState(onTabSelect)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(containerBg)
            .border(0.9.dp, containerBorder, RoundedCornerShape(32.dp))
            .padding(5.dp)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val tabWidthDp = maxWidth / tabs.size
        val tabWidthPx = (totalWidthPx / tabs.size).coerceAtLeast(1f)
        val currentTabWidthPx by rememberUpdatedState(tabWidthPx)

        // Draggable active pill thumb sliding smoothly beneath the tab icons (soft blended translucent theme pill)
        if (!isDetailOpen) {
            val thumbModifier = Modifier
                .offset {
                    IntOffset(x = (visualIndex * tabWidthPx).roundToInt(), y = 0)
                }
                .width(tabWidthDp)
                .fillMaxHeight()
                .scale(thumbScale)
                .clip(RoundedCornerShape(27.dp))
            if (isLiquidGlass) {
                val shiftOffset = rainbowShift * 90f
                val liquidGlow = Brush.linearGradient(
                    colors = listOf(
                        cs.primary.copy(alpha = if (isDark) 0.24f else 0.16f),
                        cs.secondary.copy(alpha = if (isDark) 0.16f else 0.10f),
                        cs.primary.copy(alpha = if (isDark) 0.20f else 0.12f)
                    ),
                    start = androidx.compose.ui.geometry.Offset(shiftOffset, 0f),
                    end = androidx.compose.ui.geometry.Offset(shiftOffset + 140f, 80f)
                )
                Box(
                    modifier = thumbModifier
                        .background(liquidGlow)
                        .border(
                            width = if (isDragging) 1.1.dp else 0.85.dp,
                            color = cs.primary.copy(alpha = if (isDragging) 0.48f else 0.24f),
                            shape = RoundedCornerShape(27.dp)
                        )
                )
            } else {
                Box(
                    modifier = thumbModifier
                        .background(cs.primaryContainer.copy(alpha = 0.92f))
                        .border(
                            0.75.dp,
                            cs.primary.copy(alpha = if (isDragging) 0.44f else 0.22f),
                            RoundedCornerShape(27.dp)
                        )
                )
            }
        }

        // Interactive Row supporting BOTH tap & uninterrupted smooth left/right drag across tabs
        Row(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(tabs.size) {
                    try {
                        var lastHapticTab = tabs.indexOf(currentActiveTab).coerceAtLeast(0)
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                val widthPx = currentTabWidthPx.coerceAtLeast(1f)
                                val idx = (startOffset.x / widthPx - 0.5f)
                                    .coerceIn(0f, (tabs.size - 1).toFloat())
                                dragIndexFloat = idx
                                lastHapticTab = idx.roundToInt().coerceIn(0, tabs.lastIndex)
                                isDragging = true
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val widthPx = currentTabWidthPx.coerceAtLeast(1f)
                                val clamped = (change.position.x / widthPx - 0.5f)
                                    .coerceIn(0f, (tabs.size - 1).toFloat())
                                dragIndexFloat = clamped
                                val snapped = clamped.roundToInt().coerceIn(0, tabs.lastIndex)
                                if (snapped != lastHapticTab) {
                                    lastHapticTab = snapped
                                    if (currentHapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    currentOnTabSelect(tabs[snapped])
                                }
                            },
                            onDragEnd = {
                                val snapped = dragIndexFloat.roundToInt().coerceIn(0, tabs.lastIndex)
                                isDragging = false
                                currentOnTabSelect(tabs[snapped])
                            },
                            onDragCancel = {
                                isDragging = false
                            }
                        )
                    } finally {
                        isDragging = false
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            val highlightedIdx = if (isDragging) dragIndexFloat.roundToInt().coerceIn(0, tabs.lastIndex) else selectedIdx
            tabs.forEachIndexed { index, tab ->
                val selected = !isDetailOpen && index == highlightedIdx
                val tabLabel = tabLabelFor(tab, strings)
                val tint = if (selected) cs.primary else cs.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (hapticsEnabled && tab != activeTab) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onTabSelect(tab)
                        }
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tabLabel,
                            tint = tint,
                            modifier = Modifier.size(if (selected) 22.dp else 20.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun tabLabelFor(tab: MusicTab, strings: com.example.ui.theme.KorakaStrings): String = when (tab) {
    MusicTab.HOME -> strings.navHome
    MusicTab.SEARCH -> strings.navSearch
    MusicTab.FRIENDS -> strings.navFriends
    MusicTab.LIBRARY -> strings.navLibrary
    MusicTab.ACCOUNT -> strings.navAccount
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToPlaylistSheet(
    track: MusicTrack,
    playlists: List<MusicPlaylist>,
    onSelectPlaylist: (MusicPlaylist) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    var newName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.libAddToPlaylistTitle,
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${track.title} — ${track.artist}",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text(strings.libNewPlaylistPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName.trim())
                            newName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("quick_create_playlist_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.actionCreate)
                }
            }

            if (playlists.isEmpty()) {
                Text(
                    text = strings.libNoPlaylistSheetNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((playlists.size * 66).coerceAtMost(280).dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(0.75.dp, cs.outlineVariant, RoundedCornerShape(12.dp))
                                .background(cs.surfaceVariant)
                                .clickable { onSelectPlaylist(playlist) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cs.background),
                                contentAlignment = Alignment.Center
                            ) {
                                if (playlist.coverUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = playlist.coverUrl,
                                        contentDescription = playlist.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.QueueMusic,
                                        contentDescription = null,
                                        tint = cs.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${playlist.trackCount} ${strings.songsUnit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
