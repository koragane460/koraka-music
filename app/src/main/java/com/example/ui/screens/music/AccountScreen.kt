package com.example.ui.screens.music

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AudioSettings
import com.example.ui.theme.KorakaCardSurface
import com.example.ui.theme.KorakaCoral
import com.example.ui.theme.KorakaCyan
import com.example.ui.theme.KorakaElevatedSurface
import com.example.ui.theme.KorakaEmerald
import com.example.ui.theme.KorakaObsidian
import com.example.ui.theme.KorakaOutline
import com.example.ui.theme.KorakaTextMuted
import com.example.ui.theme.KorakaTextPrimary
import com.example.ui.theme.KorakaTextSecondary
import com.example.ui.viewmodel.AccountUiState

import androidx.compose.material.icons.rounded.SystemUpdate
import com.example.BuildConfig
import com.example.ui.screens.social.KorakaIdBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.viewmodel.GitHubUpdateUiState

private enum class SettingsPage {
    MAIN,
    ACCOUNT,
    AUDIO,
    LYRICS,
    DISPLAY,
    DYNAMIC_ISLAND,
    LANGUAGE,
    CATALOG,
    TIMER,
    STORAGE,
    INFO,
    UPDATES,
    ABOUT
}

@Composable
fun AccountScreen(
    accountState: AccountUiState,
    audioSettings: AudioSettings,
    updateState: GitHubUpdateUiState = GitHubUpdateUiState(),
    likedCount: Int,
    playlistCount: Int,
    localCount: Int,
    historyCount: Int,
    sleepTimerMinutes: Int?,
    isYouTubeApiConfigured: Boolean = false,
    actions: SettingsActions,
    onFullscreenSubpageChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activePage by remember { mutableStateOf(SettingsPage.MAIN) }
    var openedInfoPostId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val strings = com.example.ui.theme.LocalKorakaStrings.current

    LaunchedEffect(activePage) {
        onFullscreenSubpageChange(activePage == SettingsPage.INFO)
        if (activePage != SettingsPage.INFO) {
            openedInfoPostId = null
        }
    }
    DisposableEffect(Unit) {
        onDispose { onFullscreenSubpageChange(false) }
    }

    val pageTitle = when (activePage) {
        SettingsPage.MAIN -> strings.settingsTitle
        SettingsPage.ACCOUNT -> strings.settingsAccount
        SettingsPage.AUDIO -> strings.settingsAudio
        SettingsPage.LYRICS -> strings.settingsLyrics
        SettingsPage.DISPLAY -> strings.settingsDisplay
        SettingsPage.DYNAMIC_ISLAND -> "Dynamic Island"
        SettingsPage.LANGUAGE -> strings.settingsLanguage
        SettingsPage.CATALOG -> strings.settingsCatalog
        SettingsPage.TIMER -> strings.settingsTimer
        SettingsPage.STORAGE -> strings.settingsStorage
        SettingsPage.INFO -> "Info Komunitas"
        SettingsPage.UPDATES -> strings.settingsUpdates
        SettingsPage.ABOUT -> strings.settingsAbout
    }

    BackHandler(enabled = activePage != SettingsPage.MAIN) {
        if (activePage == SettingsPage.INFO && openedInfoPostId != null) {
            openedInfoPostId = null
        } else {
            activePage = SettingsPage.MAIN
        }
    }

    val hasWallpaper = com.example.ui.theme.LocalKorakaHasWallpaper.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (hasWallpaper) Color.Transparent else MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (activePage == SettingsPage.MAIN) 16.dp else 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activePage != SettingsPage.MAIN) {
                IconButton(
                    onClick = {
                        if (activePage == SettingsPage.INFO && openedInfoPostId != null) {
                            openedInfoPostId = null
                        } else {
                            activePage = SettingsPage.MAIN
                        }
                    },
                    modifier = Modifier.testTag("settings_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                        contentDescription = strings.actionBack,
                        tint = cs.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                if (activePage == SettingsPage.MAIN) {
                    Text(
                        text = "SETTINGS",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = cs.primary
                    )
                }
                Text(
                    text = pageTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedContent(
            targetState = activePage,
            modifier = Modifier.fillMaxSize(),
            label = "settings_nav"
        ) { page ->
            when (page) {
                SettingsPage.MAIN -> SettingsMainHub(
                    accountState = accountState,
                    audioSettings = audioSettings,
                    likedCount = likedCount,
                    playlistCount = playlistCount,
                    historyCount = historyCount,
                    sleepTimerMinutes = sleepTimerMinutes,
                    onOpenPage = { activePage = it }
                )

                SettingsPage.ACCOUNT -> AccountGoogleSubPage(
                    accountState = accountState,
                    audioSettings = audioSettings,
                    likedCount = likedCount,
                    playlistCount = playlistCount,
                    actions = actions,
                    onOpenDeviceGoogleSettings = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
                        }
                    }
                )

                SettingsPage.AUDIO -> AudioSubPage(
                    audioSettings = audioSettings,
                    isYouTubeApiConfigured = isYouTubeApiConfigured,
                    actions = actions
                )

                SettingsPage.LYRICS -> LyricsSettingsSubPage(
                    audioSettings = audioSettings,
                    actions = actions
                )

                SettingsPage.DISPLAY -> DisplaySubPage(
                    audioSettings = audioSettings,
                    actions = actions
                )

                SettingsPage.DYNAMIC_ISLAND -> DynamicIslandSubPage(
                    audioSettings = audioSettings,
                    actions = actions
                )

                SettingsPage.LANGUAGE -> LanguageSettingsSubPage(
                    audioSettings = audioSettings,
                    actions = actions
                )

                SettingsPage.CATALOG -> CatalogRegionSubPage(
                    audioSettings = audioSettings,
                    actions = actions
                )

                SettingsPage.TIMER -> TimerFeedbackSubPage(
                    audioSettings = audioSettings,
                    sleepTimerMinutes = sleepTimerMinutes,
                    actions = actions
                )

                SettingsPage.STORAGE -> StoragePrivacySubPage(
                    likedCount = likedCount,
                    playlistCount = playlistCount,
                    localCount = localCount,
                    historyCount = historyCount,
                    actions = actions
                )

                SettingsPage.INFO -> InfoBoardSubPage(
                    accountState = accountState,
                    audioSettings = audioSettings,
                    actions = actions,
                    openedPostId = openedInfoPostId,
                    onOpenPost = { openedInfoPostId = it }
                )

                SettingsPage.UPDATES -> {
                    if (accountState.isOwner) {
                        UpdatesGitHubSubPage(
                            audioSettings = audioSettings,
                            updateState = updateState,
                            actions = actions
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.settingsUpdatesOwnerLocked,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }

                SettingsPage.ABOUT -> AboutHelpSubPage()
            }
        }
    }
}

@Composable
private fun SettingsMainHub(
    accountState: AccountUiState,
    audioSettings: AudioSettings,
    likedCount: Int,
    playlistCount: Int,
    historyCount: Int,
    sleepTimerMinutes: Int?,
    onOpenPage: (SettingsPage) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val user = accountState.user
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clean editorial profile card with Koraka ID badge
        item {
            Surface(
                color = cs.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.85.dp, cs.outlineVariant, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenPage(SettingsPage.ACCOUNT) }
                    .testTag("settings_profile_entry")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val effectiveAvatarModel: Any? = audioSettings.customAvatarUri.takeIf { it.isNotBlank() } ?: user?.photoUrl
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(cs.background)
                            .border(1.dp, if (user != null || effectiveAvatarModel != null) cs.primary else cs.outlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (effectiveAvatarModel != null) {
                            AsyncImage(
                                model = effectiveAvatarModel,
                                contentDescription = user?.displayName ?: strings.settingsAccount,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val resolvedName = if (user != null) {
                                com.example.ui.auth.KorakaAuthValidation.resolveAccountDisplayName(
                                    user = user,
                                    customGreetingName = audioSettings.customGreetingName,
                                    fallback = strings.settingsAccount
                                )
                            } else strings.settingsProfileSignIn
                            Text(
                                text = resolvedName,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (accountState.korakaId.isNotBlank()) {
                                KorakaIdBadge(
                                    korakaId = accountState.korakaId,
                                    isOwner = accountState.isOwner
                                )
                            }
                        }
                        Text(
                            text = user?.email ?: user?.phoneNumber ?: strings.settingsProfileSignInSub,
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

        // Group 1: Account & Audio
        item {
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.ManageAccounts,
                    badgeColor = cs.primary,
                    title = strings.settingsAccount,
                    subtitle = if (user != null) "${strings.settingsConnected} · ${accountState.korakaId.ifBlank { accountState.lastSyncLabel }}" else strings.settingsNotSignedIn,
                    onClick = { onOpenPage(SettingsPage.ACCOUNT) },
                    testTag = "settings_row_account"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.GraphicEq,
                    badgeColor = Color(0xFF526273),
                    title = strings.settingsAudio,
                    subtitle = "${audioSettings.equalizerPreset} · ${audioSettings.playbackSpeed}x · ${audioSettings.streamQuality}",
                    onClick = { onOpenPage(SettingsPage.AUDIO) },
                    testTag = "settings_row_audio"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Lyrics,
                    badgeColor = Color(0xFF6B5E4C),
                    title = strings.settingsLyrics,
                    subtitle = "${audioSettings.lyricTranslationLang} · ${audioSettings.lyricsFontScale}",
                    onClick = { onOpenPage(SettingsPage.LYRICS) },
                    testTag = "settings_row_lyrics"
                )
            }
        }

        // Group 2: Personalisasi, Bahasa & Katalog
        item {
            val strings = com.example.ui.theme.LocalKorakaStrings.current
            val currentLang = com.example.ui.theme.findKorakaLanguage(audioSettings.appLanguageCode)
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Palette,
                    badgeColor = cs.primary,
                    title = strings.settingsDisplay,
                    subtitle = "${audioSettings.themeMode} · ${audioSettings.uiSurfaceStyle} · ${audioSettings.accentPalette}",
                    onClick = { onOpenPage(SettingsPage.DISPLAY) },
                    testTag = "settings_row_display"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Layers,
                    badgeColor = Color(0xFF4ECDC4),
                    title = "Dynamic Island",
                    subtitle = "${if (audioSettings.dynamicIslandEnabled) "Aktif" else "Mati"} · ${audioSettings.dynamicIslandSize}",
                    onClick = { onOpenPage(SettingsPage.DYNAMIC_ISLAND) },
                    testTag = "settings_row_dynamic_island"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Public,
                    badgeColor = Color(0xFF53665A),
                    title = strings.settingsLanguage,
                    subtitle = "${currentLang.flag} ${currentLang.nativeName} · ${currentLang.country}",
                    onClick = { onOpenPage(SettingsPage.LANGUAGE) },
                    testTag = "settings_row_language"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Public,
                    badgeColor = Color(0xFF5B6470),
                    title = strings.settingsCatalog,
                    subtitle = "${audioSettings.catalogRegion}${if (audioSettings.prioritizeFullDuration) " · Prioritas Full" else ""}",
                    onClick = { onOpenPage(SettingsPage.CATALOG) },
                    testTag = "settings_row_catalog"
                )
            }
        }

        // Group 3: System, Owner-only GitHub Updates & About
        item {
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Bedtime,
                    badgeColor = Color(0xFF6B5E4C),
                    title = strings.settingsTimer,
                    subtitle = sleepTimerMinutes?.let { "$it min" } ?: strings.playerSleepOff,
                    onClick = { onOpenPage(SettingsPage.TIMER) },
                    testTag = "settings_row_timer"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Storage,
                    badgeColor = Color(0xFF526273),
                    title = strings.settingsStorage,
                    subtitle = "$likedCount ${strings.libLiked.lowercase()} · $playlistCount ${strings.libPlaylists.lowercase()} · $historyCount ${strings.libHistory.lowercase()}",
                    onClick = { onOpenPage(SettingsPage.STORAGE) },
                    testTag = "settings_row_storage"
                )
                if (accountState.isOwner) {
                    GroupDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.SystemUpdate,
                        badgeColor = cs.primary,
                        title = strings.settingsUpdates,
                        subtitle = audioSettings.githubRepoSlug.ifBlank { strings.settingsUpdatesSub },
                        onClick = { onOpenPage(SettingsPage.UPDATES) },
                        testTag = "settings_row_updates"
                    )
                }
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Campaign,
                    badgeColor = KorakaCyan,
                    title = "Info",
                    subtitle = "Update rilis, catatan resmi & diskusi komunitas",
                    onClick = { onOpenPage(SettingsPage.INFO) },
                    testTag = "settings_row_info"
                )
                GroupDivider()
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    badgeColor = Color(0xFF64748B),
                    title = strings.settingsAbout,
                    subtitle = "Koraka v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    onClick = { onOpenPage(SettingsPage.ABOUT) },
                    testTag = "settings_row_about"
                )
            }
        }
    }
}
