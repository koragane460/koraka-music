package com.example.ui.screens.music

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.local.AudioSettings
import com.example.data.model.KorakaAudioProviders
import com.example.ui.components.IosIconBadge
import com.example.ui.components.KorakaLegalDialog
import com.example.ui.components.KorakaLegalDoc
import com.example.ui.theme.KorakaCardSurface
import com.example.ui.theme.KorakaCoral
import com.example.ui.theme.KorakaCyan
import com.example.ui.theme.KorakaElevatedSurface
import com.example.ui.theme.KorakaEmerald
import com.example.ui.theme.KorakaGold
import com.example.ui.theme.KorakaObsidian
import com.example.ui.theme.KorakaOutline
import com.example.ui.theme.KorakaOutlineSubtle
import com.example.ui.theme.KorakaTextMuted
import com.example.ui.theme.KorakaTextPrimary
import com.example.ui.theme.KorakaTextSecondary
import com.example.ui.viewmodel.AccountUiState

private val speedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
private val pitchOptions = listOf(0.85f to "Rendah", 1.0f to "Normal", 1.15f to "Tinggi")
private val eqPresets = listOf("Flat", "Bass", "Vocal", "Night", "Pop", "Rock")
private val streamQualityOptions = listOf("Hemat", "Otomatis", "Tinggi")
private val lyricsScaleOptions = listOf("Normal", "Besar", "Ekstra")
private val lyricsOffsetOptions = listOf(-2000L to "-2d", -1000L to "-1d", 0L to "0d", 1000L to "+1d", 2000L to "+2d")
private val regionOptions = listOf("Indonesia", "Global", "Jepang", "Korea", "Barat")
private val sleepOptions = listOf(null to "Mati", 10 to "10m", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m", 90 to "90m")
private val translationLangOptions = listOf("Indonesia", "English", "Jepang", "Korea")
private val alignmentOptions = listOf("Kiri", "Tengah")
private val repeatOptions = listOf("Mati", "Semua", "Satu")

data class SettingsActions(
    val onGoogleSignIn: () -> Unit,
    val onSignOut: () -> Unit,
    val onSyncNow: () -> Unit,
    val onSpeedChange: (Float) -> Unit,
    val onPitchChange: (Float) -> Unit,
    val onVolumeChange: (Float) -> Unit,
    val onAutoNextChange: (Boolean) -> Unit,
    val onSkipSilenceChange: (Boolean) -> Unit,
    val onBassBoostChange: (Int) -> Unit,
    val onVirtualizerChange: (Int) -> Unit,
    val onEqPresetChange: (String) -> Unit,
    val onStreamQualityChange: (String) -> Unit,
    val onPrioritizeFullChange: (Boolean) -> Unit,
    val onAutoSyncChange: (Boolean) -> Unit,
    val onCustomGreetingChange: (String) -> Unit,
    val onShowHomeGreetingChange: (Boolean) -> Unit,
    val onShowHomeAvatarChange: (Boolean) -> Unit,
    val onShowSourceBadgesChange: (Boolean) -> Unit,
    val onShowChartRanksChange: (Boolean) -> Unit,
    val onAutoOpenPlayerChange: (Boolean) -> Unit,
    val onLyricsFontScaleChange: (String) -> Unit,
    val onAutoScrollLyricsChange: (Boolean) -> Unit,
    val onShowLyricTimestampsChange: (Boolean) -> Unit,
    val onDefaultLyricOffsetChange: (Long) -> Unit,
    val onCatalogRegionChange: (String) -> Unit,
    val onDataSaverChange: (Boolean) -> Unit,
    val onHapticChange: (Boolean) -> Unit,
    val onShowLyricTranslationChange: (Boolean) -> Unit,
    val onLyricTranslationLangChange: (String) -> Unit,
    val onLyricSweepEffectChange: (Boolean) -> Unit,
    val onLyricAlignmentChange: (String) -> Unit,
    val onCollapseNavOnScrollChange: (Boolean) -> Unit,
    val onPosterGlassEffectChange: (Boolean) -> Unit,
    val onAudioFadeTransitionChange: (Boolean) -> Unit,
    val onRepeatDefaultModeChange: (String) -> Unit,
    val onInAppYoutubePlayerChange: (Boolean) -> Unit,
    val onShowArtistStoriesChange: (Boolean) -> Unit,
    val onStopAfterCurrentTrackChange: (Boolean) -> Unit,
    val onResetAudioPreferences: () -> Unit,
    val onResetAllPreferences: () -> Unit,
    val onClearLocalTracks: () -> Unit,
    val onSleepTimerSelect: (Int?) -> Unit,
    val onClearHistory: () -> Unit,
    val onAppLanguageCodeChange: (String) -> Unit = {},
    val onThemeModeChange: (String) -> Unit = {},
    val onUiSurfaceStyleChange: (String) -> Unit = {},
    val onAccentPaletteChange: (String) -> Unit = {},
    val onCompactDensityChange: (Boolean) -> Unit = {},
    val onGithubRepoSlugChange: (String) -> Unit = {},
    val onAutoCheckUpdatesChange: (Boolean) -> Unit = {},
    val onCheckUpdateNow: (String) -> Unit = {},
    val onUpdateCustomAvatar: (Uri) -> Unit = {},
    val onResetCustomAvatar: () -> Unit = {},
    val onDynamicIslandEnabledChange: (Boolean) -> Unit = {},
    val onDynamicIslandColorChange: (String) -> Unit = {},
    val onDynamicIslandAccentChange: (String) -> Unit = {},
    val onDynamicIslandSizeChange: (String) -> Unit = {},
    val onDynamicIslandSpinSpeedChange: (String) -> Unit = {},
    val onDynamicIslandShowTimeChange: (Boolean) -> Unit = {},
    val onDynamicIslandOpacityChange: (Float) -> Unit = {},
    val onPreferredAudioProviderChange: (String) -> Unit = {},
    val onPickCustomWallpaper: (Uri) -> Unit = {},
    val onToggleCustomWallpaper: (Boolean) -> Unit = {},
    val onClearCustomWallpaper: () -> Unit = {},
    val onPublishInfoPost: (String) -> Unit = {},
    val onToggleInfoReaction: (postId: String, emoji: String) -> Unit = { _, _ -> },
    val onAddInfoComment: (postId: String, body: String) -> Unit = { _, _ -> }
)

@Composable
internal fun AccountGoogleSubPage(
    accountState: AccountUiState,
    audioSettings: AudioSettings,
    likedCount: Int,
    playlistCount: Int,
    actions: SettingsActions,
    onOpenDeviceGoogleSettings: () -> Unit
) {
    val user = accountState.user
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    val cs = MaterialTheme.colorScheme
    var greetingDraft by remember(audioSettings.customGreetingName) {
        mutableStateOf(audioSettings.customGreetingName)
    }
    val hasCustomAvatar = audioSettings.customAvatarUri.isNotBlank()
    val effectiveAvatarModel: Any? = if (hasCustomAvatar) audioSettings.customAvatarUri else user?.photoUrl
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri ->
        if (pickedUri != null) {
            actions.onUpdateCustomAvatar(pickedUri)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("account_avatar_picker_btn")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(KorakaElevatedSurface)
                                    .border(1.5.dp, if (user != null || hasCustomAvatar) KorakaEmerald else KorakaOutline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (effectiveAvatarModel != null) {
                                    AsyncImage(
                                        model = effectiveAvatarModel,
                                        contentDescription = strings.settingsChangePhoto,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = KorakaTextSecondary, modifier = Modifier.size(40.dp))
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary)
                                    .border(1.5.dp, cs.surface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = strings.settingsChangePhoto,
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (user != null) {
                                        com.example.ui.auth.KorakaAuthValidation.resolveAccountDisplayName(
                                            user = user,
                                            customGreetingName = audioSettings.customGreetingName,
                                            fallback = strings.settingsAccount
                                        )
                                    } else strings.settingsNotSignedIn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KorakaTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (accountState.korakaId.isNotBlank()) {
                                    com.example.ui.screens.social.KorakaIdBadge(
                                        korakaId = accountState.korakaId,
                                        isOwner = accountState.isOwner
                                    )
                                }
                            }
                            Text(user?.email ?: strings.settingsProfileSignInSub, style = MaterialTheme.typography.bodySmall, color = KorakaTextSecondary)
                            if (user != null) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = KorakaEmerald, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        if (accountState.isOwner) "Owner · ${accountState.korakaId}" else accountState.korakaId.ifBlank { user.uid.take(8) },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KorakaEmerald
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, KorakaOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("change_profile_photo_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = cs.primary, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.settingsChangePhoto, color = KorakaTextPrimary, maxLines = 1)
                        }
                        if (hasCustomAvatar) {
                            OutlinedButton(
                                onClick = actions.onResetCustomAvatar,
                                border = BorderStroke(1.dp, KorakaOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reset_profile_photo_btn")
                            ) {
                                Text(strings.settingsResetPhoto, color = KorakaTextSecondary, maxLines = 1)
                            }
                        }
                    }

                    if (user == null) {
                        Button(
                            onClick = actions.onGoogleSignIn,
                            enabled = !accountState.isAuthLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = KorakaCoral),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("google_sign_in_btn")
                        ) {
                            if (accountState.isAuthLoading) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.onboardingConnecting)
                            } else {
                                Text(strings.onboardingGoogleBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onOpenDeviceGoogleSettings,
                                border = BorderStroke(1.dp, KorakaOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Kelola Akun", color = KorakaTextPrimary) }
                            OutlinedButton(
                                onClick = actions.onSignOut,
                                border = BorderStroke(1.dp, KorakaCoral.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("google_sign_out_btn")
                            ) {
                                Icon(Icons.Rounded.Logout, contentDescription = null, tint = KorakaCoral, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Keluar", color = KorakaCoral)
                            }
                        }
                    }

                    if (accountState.syncMessage != null) {
                        Text(accountState.syncMessage, style = MaterialTheme.typography.bodySmall, color = if (accountState.isError) KorakaCoral else KorakaEmerald)
                    }
                }
            }
        }

        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Nama Sapaan di Beranda", style = MaterialTheme.typography.titleSmall, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = greetingDraft,
                            onValueChange = { greetingDraft = it },
                            placeholder = { Text(user?.displayName?.substringBefore(" ") ?: "Sobat Koraka") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KorakaCyan, unfocusedBorderColor = KorakaOutline),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { actions.onCustomGreetingChange(greetingDraft) },
                            colors = ButtonDefaults.buttonColors(containerColor = KorakaCyan, contentColor = KorakaObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(52.dp)
                        ) { Text("Simpan", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        item {
            SettingsGroupCard {
                SettingsToggleRow(Icons.Rounded.CloudSync, KorakaCyan, "Sinkronisasi Otomatis", "Cadangkan otomatis saat membuka Koraka", audioSettings.autoSyncCloud, actions.onAutoSyncChange)
                GroupDivider()
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = KorakaCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Terakhir: ${accountState.lastSyncLabel}", style = MaterialTheme.typography.bodySmall, color = KorakaTextSecondary)
                        }
                        Text("$likedCount suka • $playlistCount playlist", style = MaterialTheme.typography.labelSmall, color = KorakaTextMuted)
                    }
                    Button(
                        onClick = actions.onSyncNow,
                        enabled = !accountState.isSyncing && user != null,
                        colors = ButtonDefaults.buttonColors(containerColor = KorakaCyan, contentColor = KorakaObsidian),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("cloud_sync_now_btn")
                    ) {
                        if (accountState.isSyncing) {
                            CircularProgressIndicator(color = KorakaObsidian, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyinkronkan…", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sinkronkan Sekarang", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AudioSubPage(
    audioSettings: AudioSettings,
    isYouTubeApiConfigured: Boolean = false,
    actions: SettingsActions
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.Speed, KorakaCoral, "Kecepatan Putar")
                    speedOptions.chunked(3).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { spd ->
                                OptionChip("${spd}x", kotlin.math.abs(audioSettings.playbackSpeed - spd) < 0.01f, KorakaCoral, { actions.onSpeedChange(spd) }, Modifier.weight(1f))
                            }
                        }
                    }
                    HorizontalDivider(color = KorakaOutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Pitch Suara", style = MaterialTheme.typography.titleSmall, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pitchOptions.forEach { (p, label) ->
                            OptionChip(label, kotlin.math.abs(audioSettings.playbackPitch - p) < 0.02f, KorakaCyan, { actions.onPitchChange(p) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.GraphicEq, KorakaCyan, "Preset Equalizer")
                    eqPresets.chunked(3).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { preset ->
                                OptionChip(preset, audioSettings.equalizerPreset == preset, KorakaCyan, { actions.onEqPresetChange(preset) }, Modifier.weight(1f))
                            }
                        }
                    }
                    HorizontalDivider(color = KorakaOutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    SliderRow("Bass Boost", "${audioSettings.bassBoostStrength / 10}%", audioSettings.bassBoostStrength.toFloat(), 0f..1000f, KorakaCyan) { actions.onBassBoostChange(it.toInt()) }
                    SliderRow("Virtualizer / Surround", "${audioSettings.virtualizerStrength / 10}%", audioSettings.virtualizerStrength.toFloat(), 0f..1000f, MaterialTheme.colorScheme.primary) { actions.onVirtualizerChange(it.toInt()) }
                    SliderRow("Volume Pemutar", "${(audioSettings.playerVolume * 100).toInt()}%", audioSettings.playerVolume, 0.1f..1f, KorakaEmerald) { actions.onVolumeChange(it) }
                }
            }
        }

        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.VolumeUp, KorakaEmerald, "Kualitas Streaming")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        streamQualityOptions.forEach { q ->
                            OptionChip(q, audioSettings.streamQuality == q, KorakaEmerald, { actions.onStreamQualityChange(q) }, Modifier.weight(1f))
                        }
                    }
                }
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.GraphicEq, KorakaCoral, "Putar Otomatis Berikutnya", "Lanjut otomatis saat lagu berakhir", audioSettings.autoPlayNext, actions.onAutoNextChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.SurroundSound, KorakaGold, "Lewati Bagian Hening", "Pangkas jeda sunyi antar lagu", audioSettings.skipSilence, actions.onSkipSilenceChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.GraphicEq, KorakaCyan, "Transisi Audio Halus", "Fade ringan saat berpindah lagu", audioSettings.audioFadeTransition, actions.onAudioFadeTransitionChange)
                GroupDivider()
                SettingsToggleRow(
                    Icons.Rounded.OpenInNew,
                    Color(0xFFEF4444),
                    "Pemutar YouTube di Koraka",
                    if (isYouTubeApiConfigured) "YOUTUBE_API_KEY aktif • Video & Mirror siap diputar" else "Pencarian bawaan & Full Audio Mirror aktif (tanpa API key)",
                    audioSettings.inAppYoutubePlayer,
                    actions.onInAppYoutubePlayerChange
                )
                GroupDivider()
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mode Ulangi Bawaan", style = MaterialTheme.typography.titleSmall, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeatOptions.forEach { mode ->
                            OptionChip(mode, audioSettings.repeatDefaultMode == mode, KorakaCyan, { actions.onRepeatDefaultModeChange(mode) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.GraphicEq, KorakaEmerald, "Provider Audio Utama")
                    Text(
                        text = "Pilih sumber musik pilihanmu. Filter anti-remix & anti-phonk aktif otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KorakaTextMuted
                    )
                    KorakaAudioProviders.all.forEachIndexed { idx, provider ->
                        val isSelected = audioSettings.preferredAudioProvider.equals(provider.id, ignoreCase = true)
                        val accent = if (provider.isRecommended) KorakaEmerald else KorakaCyan
                        if (idx > 0) {
                            HorizontalDivider(color = KorakaOutlineSubtle)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) accent.copy(alpha = 0.10f) else Color.Transparent)
                                .clickable { actions.onPreferredAudioProviderChange(provider.id) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = provider.title,
                                tint = if (isSelected) accent else KorakaTextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = provider.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = KorakaTextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = provider.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = provider.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KorakaTextMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LyricsSettingsSubPage(audioSettings: AudioSettings, actions: SettingsActions) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.Lyrics, KorakaCyan, "Ukuran Teks Lirik")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        lyricsScaleOptions.forEach { scale ->
                            OptionChip(scale, audioSettings.lyricsFontScale == scale, KorakaCyan, { actions.onLyricsFontScaleChange(scale) }, Modifier.weight(1f))
                        }
                    }
                    HorizontalDivider(color = KorakaOutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Offset Sinkronisasi Bawaan", style = MaterialTheme.typography.titleSmall, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        lyricsOffsetOptions.forEach { (ms, label) ->
                            OptionChip(label, audioSettings.defaultLyricOffsetMs == ms, KorakaCoral, { actions.onDefaultLyricOffsetChange(ms) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsToggleRow(Icons.Rounded.GraphicEq, KorakaCyan, "Gulir Lirik Otomatis", "Ikuti baris aktif secara langsung", audioSettings.autoScrollLyrics, actions.onAutoScrollLyricsChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.Lyrics, KorakaCoral, "Efek Sapuan Kiri ke Kanan", "Warna putih bergerak sesuai kecepatan lagu", audioSettings.lyricSweepEffect, actions.onLyricSweepEffectChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.Timer, KorakaGold, "Tampilkan Waktu Baris", "Lihat detik timestamp pada lirik aktif", audioSettings.showLyricTimestamps, actions.onShowLyricTimestampsChange)
                GroupDivider()
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Perataan Teks Lirik", style = MaterialTheme.typography.titleSmall, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        alignmentOptions.forEach { align ->
                            OptionChip(align, audioSettings.lyricAlignment == align, KorakaCoral, { actions.onLyricAlignmentChange(align) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsToggleRow(Icons.Rounded.Public, Color(0xFF3B82F6), "Terjemahan Lirik", "Tampilkan teks terjemahan kecil di bawah lirik asli", audioSettings.showLyricTranslation, actions.onShowLyricTranslationChange)
                GroupDivider()
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bahasa Terjemahan", style = MaterialTheme.typography.titleSmall, color = KorakaTextPrimary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        translationLangOptions.forEach { lang ->
                            OptionChip(lang, audioSettings.lyricTranslationLang == lang, KorakaCyan, { actions.onLyricTranslationLangChange(lang) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DisplaySubPage(audioSettings: AudioSettings, actions: SettingsActions) {
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    val themeChoices = listOf(
        "Gelap" to strings.themeDark,
        "Terang" to strings.themeLight,
        "Otomatis" to strings.themeSystem
    )
    val surfaceChoices = listOf(
        "Liquid Glass" to strings.surfaceGlass,
        "Normal" to strings.surfaceNormal,
        "Default" to strings.surfaceDefault
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val cs = MaterialTheme.colorScheme
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionIconLabel(Icons.Rounded.Palette, cs.primary, strings.settingsDisplay)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        themeChoices.forEach { (key, label) ->
                            OptionChip(
                                label = label,
                                selected = audioSettings.themeMode.equals(key, ignoreCase = true),
                                accent = cs.primary,
                                onClick = { actions.onThemeModeChange(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        surfaceChoices.forEach { (key, label) ->
                            OptionChip(
                                label = label,
                                selected = audioSettings.uiSurfaceStyle.equals(key, ignoreCase = true),
                                accent = cs.primary,
                                onClick = { actions.onUiSurfaceStyleChange(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant)
                    Text(
                        text = "Palet Aksen",
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.example.ui.theme.KorakaAccentPalette.entries.forEach { palette ->
                            val isSelected = audioSettings.accentPalette.equals(palette.label, ignoreCase = true)
                            OptionChip(
                                label = palette.label,
                                selected = isSelected,
                                accent = palette.darkPrimary,
                                onClick = { actions.onAccentPaletteChange(palette.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        item {
            val cs = MaterialTheme.colorScheme
            SettingsGroupCard {
                SettingsToggleRow(Icons.Rounded.FormatListNumbered, cs.primary, "Mode Daftar Padat", "Tampilkan lebih banyak baris lagu sekaligus", audioSettings.compactTrackDensity, actions.onCompactDensityChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.AccountCircle, Color(0xFF526273), "Sapaan di Beranda", "Tampilkan salam waktu di bagian atas", audioSettings.showHomeGreeting, actions.onShowHomeGreetingChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.AccountCircle, Color(0xFF5B6470), "Foto Profil di Beranda", "Tampilkan avatar Google di pojok atas", audioSettings.showHomeAvatar, actions.onShowHomeAvatarChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.Palette, Color(0xFF53665A), "Label Sumber Lagu", "Tampilkan label kecil sumber katalog", audioSettings.showSourceBadges, actions.onShowSourceBadgesChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.FormatListNumbered, Color(0xFF6B5E4C), "Nomor Peringkat Chart", "Tampilkan angka 01–10 pada tangga lagu", audioSettings.showChartRanks, actions.onShowChartRanksChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.OpenInNew, cs.primary, "Buka Pemutar Otomatis", "Langsung tampil penuh saat memutar lagu", audioSettings.autoOpenPlayer, actions.onAutoOpenPlayerChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.Palette, Color(0xFF526273), "Bingkai Kaca Poster", "Efek bingkai tipis pada poster layar penuh", audioSettings.posterGlassEffect, actions.onPosterGlassEffectChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.FormatListNumbered, Color(0xFF53665A), "Ciutkan Navigasi Saat Scroll", "Ringkas pill & mini-player saat gulir ke bawah", audioSettings.collapseNavOnScroll, actions.onCollapseNavOnScrollChange)
            }
        }
        item {
            val cs = MaterialTheme.colorScheme
            val wallpaperPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) actions.onPickCustomWallpaper(uri)
            }
            val hasWallpaper = audioSettings.customWallpaperUri.isNotBlank()
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionIconLabel(Icons.Rounded.Image, KorakaCyan, "Latar Belakang Aplikasi (Wallpaper)")
                    Text(
                        text = "Pasang foto rasio 9:16 secara tajam tanpa blur di belakang layar utama aplikasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    if (hasWallpaper) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AsyncImage(
                                model = audioSettings.customWallpaperUri,
                                contentDescription = "Pratinjau Wallpaper 9:16",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(64.dp)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, cs.primary.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (audioSettings.customWallpaperEnabled) "Wallpaper Aktif" else "Wallpaper Nonaktif",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Switch(
                                        checked = audioSettings.customWallpaperEnabled,
                                        onCheckedChange = actions.onToggleCustomWallpaper,
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = KorakaEmerald)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("pick_wallpaper_btn")
                                    ) {
                                        Text("Ganti Foto", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = actions.onClearCustomWallpaper,
                                        border = BorderStroke(1.dp, KorakaCoral.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(48.dp).testTag("reset_wallpaper_btn")
                                    ) {
                                        Text("Reset", color = KorakaCoral)
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_wallpaper_btn")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pilih Foto Wallpaper 9:16", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LanguageSettingsSubPage(audioSettings: AudioSettings, actions: SettingsActions) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) com.example.ui.theme.supportedLanguages
        else com.example.ui.theme.supportedLanguages.filter {
            it.name.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.country.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val strings = com.example.ui.theme.LocalKorakaStrings.current
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.settingsLanguageSearch) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth().testTag("language_search_input")
            )
        }
        item {
            SettingsGroupCard {
                filtered.forEachIndexed { idx, lang ->
                    val selected = audioSettings.appLanguageCode.equals(lang.code, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (selected) KorakaCyan.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable { actions.onAppLanguageCodeChange(lang.code) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("lang_item_${lang.code}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = lang.flag, style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) KorakaCyan else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${lang.name} • ${lang.country}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(KorakaCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", color = KorakaObsidian, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    if (idx < filtered.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 60.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun CatalogRegionSubPage(audioSettings: AudioSettings, actions: SettingsActions) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.Public, Color(0xFF10B981), "Wilayah Chart & Rekomendasi")
                    regionOptions.chunked(3).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { region ->
                                OptionChip(region, audioSettings.catalogRegion == region, KorakaEmerald, { actions.onCatalogRegionChange(region) }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsToggleRow(Icons.Rounded.GraphicEq, KorakaEmerald, "Prioritaskan Durasi Penuh", "Urutkan lagu full dari Audius lebih dulu", audioSettings.prioritizeFullDuration, actions.onPrioritizeFullChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.DataSaverOn, KorakaGold, "Mode Hemat Data", "Kurangi beban pemuatan katalog otomatis", audioSettings.dataSaverMode, actions.onDataSaverChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.AccountCircle, Color(0xFF526273), "Highlight / Story Artis", "Tampilkan ring sorotan rilis di halaman artis", audioSettings.showArtistStories, actions.onShowArtistStoriesChange)
            }
        }
    }
}

@Composable
internal fun TimerFeedbackSubPage(audioSettings: AudioSettings, sleepTimerMinutes: Int?, actions: SettingsActions) {
    val context = LocalContext.current
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    val cs = MaterialTheme.colorScheme
    val lifecycleOwner = LocalLifecycleOwner.current

    var notifGranted by remember {
        mutableStateOf(com.example.ui.notifications.KorakaNotificationHelper.hasNotificationPermission(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifGranted = com.example.ui.notifications.KorakaNotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted || com.example.ui.notifications.KorakaNotificationHelper.hasNotificationPermission(context)
    }

    fun openNotificationSystemSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", context.packageName, null)
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.NotificationsActive, KorakaCyan, strings.settingsNotif)
                    Text(
                        text = if (notifGranted) strings.settingsNotifEnabled else strings.settingsNotifDisabled,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (notifGranted) KorakaEmerald else cs.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = KorakaCyan, contentColor = KorakaObsidian),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("allow_notif_btn")
                            ) {
                                Text(strings.settingsNotifAllowBtn, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        OutlinedButton(
                            onClick = ::openNotificationSystemSettings,
                            border = BorderStroke(1.dp, cs.outline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("open_notif_settings_btn")
                        ) {
                            Text(strings.settingsNotifOpenSettings, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionIconLabel(Icons.Rounded.Bedtime, Color(0xFFF59E0B), "Timer Tidur")
                    sleepOptions.chunked(4).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (mins, label) ->
                                OptionChip(label, sleepTimerMinutes == mins, KorakaGold, { actions.onSleepTimerSelect(mins) }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsToggleRow(Icons.Rounded.Vibration, KorakaCoral, "Umpan Balik Getar", "Getaran halus saat menekan tombol utama", audioSettings.hapticFeedbackEnabled, actions.onHapticChange)
                GroupDivider()
                SettingsToggleRow(Icons.Rounded.Bedtime, KorakaGold, "Berhenti Setelah Lagu Ini", "Jeda otomatis ketika lagu aktif berakhir", audioSettings.stopAfterCurrentTrack, actions.onStopAfterCurrentTrackChange)
            }
        }
    }
}

@Composable
internal fun StoragePrivacySubPage(
    likedCount: Int,
    playlistCount: Int,
    localCount: Int,
    historyCount: Int,
    actions: SettingsActions
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StorageStatPill("Suka", likedCount, Modifier.weight(1f))
                    StorageStatPill("Playlist", playlistCount, Modifier.weight(1f))
                    StorageStatPill("File HP", localCount, Modifier.weight(1f))
                    StorageStatPill("Riwayat", historyCount, Modifier.weight(1f))
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsActionRow(Icons.Rounded.DeleteSweep, KorakaCoral, "Bersihkan Riwayat Putar", "$historyCount lagu tersimpan di riwayat", actions.onClearHistory)
                GroupDivider()
                SettingsActionRow(Icons.Rounded.Storage, KorakaGold, "Kosongkan Daftar File HP", "Tidak menghapus file asli di perangkat", actions.onClearLocalTracks)
                GroupDivider()
                SettingsActionRow(Icons.Rounded.RestartAlt, KorakaCyan, "Reset Setelan Audio", "Kembalikan kecepatan, pitch, EQ & bass", actions.onResetAudioPreferences)
                GroupDivider()
                SettingsActionRow(Icons.Rounded.RestartAlt, Color(0xFFEF4444), "Reset Semua Setelan", "Kembalikan semua preferensi ke bawaan", actions.onResetAllPreferences)
            }
        }
    }
}

@Composable
internal fun AboutHelpSubPage() {
    val cs = MaterialTheme.colorScheme
    var activeLegalDoc by remember { mutableStateOf<KorakaLegalDoc?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    com.example.ui.components.KorakaAppIconBadge(size = 42.dp, cornerRatio = 0.25f)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Koraka",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Versi ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · ExoPlayer & Firebase",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                GroupDivider()
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    IosIconBadge(Icons.Rounded.Security, cs.primary, size = 36.dp, iconSize = 20.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Sumber Katalog & Lisensi",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "• Audius & File HP: streaming full durasi langsung di dalam Koraka.\n• Deezer & YouTube: katalog global, artis, album, & video resmi.\n• LRCLIB & lyrics.ovh: database lirik tersinkron.\n• Gemini (Firebase AI Logic): kurasi & rekomendasi personal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    badgeColor = cs.primary,
                    title = "Kebijakan Privasi",
                    subtitle = "Cara Koraka mengelola data akun, izin, & layanan pihak ketiga",
                    onClick = { activeLegalDoc = KorakaLegalDoc.PRIVACY_POLICY }
                )
                GroupDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.Description,
                    badgeColor = Color(0xFF526273),
                    title = "Ketentuan Layanan",
                    subtitle = "Aturan penggunaan, hak cipta media, & Poster Studio",
                    onClick = { activeLegalDoc = KorakaLegalDoc.TERMS_OF_SERVICE }
                )
            }
        }
    }

    activeLegalDoc?.let { doc ->
        KorakaLegalDialog(doc = doc, onDismiss = { activeLegalDoc = null })
    }
}

@Composable
internal fun UpdatesGitHubSubPage(
    audioSettings: AudioSettings,
    updateState: com.example.ui.viewmodel.GitHubUpdateUiState,
    actions: SettingsActions
) {
    val cs = MaterialTheme.colorScheme
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    var repoDraft by remember(audioSettings.githubRepoSlug) {
        mutableStateOf(audioSettings.githubRepoSlug)
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.settingsUpdates,
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.primary
                    )
                    Text(
                        text = "Koraka v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = com.example.ui.theme.JetBrainsMono
                        ),
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = cs.outlineVariant, thickness = 0.75.dp)
                    Text(
                        text = "owner/repository",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strings.settingsUpdatesSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = repoDraft,
                        onValueChange = { repoDraft = it },
                        placeholder = { Text("username/koraka-music") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("github_repo_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { actions.onGithubRepoSlugChange(repoDraft.trim()) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(strings.actionSave, color = cs.onSurface)
                        }
                        Button(
                            onClick = {
                                actions.onGithubRepoSlugChange(repoDraft.trim())
                                actions.onCheckUpdateNow(repoDraft.trim())
                            },
                            enabled = !updateState.isChecking,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("check_update_btn")
                        ) {
                            if (updateState.isChecking) {
                                CircularProgressIndicator(
                                    color = cs.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(strings.actionRefresh, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (!updateState.statusMessage.isNullOrBlank()) {
                        Text(
                            text = updateState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (updateState.isError) cs.error else cs.primary
                        )
                    }
                }
            }
        }
        item {
            SettingsGroupCard {
                SettingsToggleRow(
                    icon = Icons.Rounded.Sync,
                    badgeColor = cs.primary,
                    title = "Auto-check on launch",
                    subtitle = strings.settingsUpdatesSub,
                    checked = audioSettings.autoCheckUpdates,
                    onCheckedChange = actions.onAutoCheckUpdatesChange
                )
            }
        }
    }
}

// Reusable Settings primitives (adapts cleanly to Dark/Light & Liquid Glass/Normal/Default)
@Composable
internal fun SettingsGroupCard(content: @Composable () -> Unit) {
    val surfaceStyle = com.example.ui.theme.LocalKorakaSurfaceStyle.current
    val corner = when (surfaceStyle) {
        com.example.ui.theme.KorakaSurfaceStyle.LIQUID_GLASS -> 22.dp
        com.example.ui.theme.KorakaSurfaceStyle.NORMAL -> 12.dp
        com.example.ui.theme.KorakaSurfaceStyle.DEFAULT -> 18.dp
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .background(com.example.ui.theme.korakaContainerBrush(isAccent = false))
            .border(
                width = if (surfaceStyle == com.example.ui.theme.KorakaSurfaceStyle.LIQUID_GLASS) 1.dp else 0.8.dp,
                brush = com.example.ui.theme.korakaBorderBrush(isAccent = false),
                shape = RoundedCornerShape(corner)
            )
    ) { Column(modifier = Modifier.fillMaxWidth()) { content() } }
}

@Composable
internal fun GroupDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 60.dp))
}

@Composable
internal fun SettingsNavRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 13.dp).testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IosIconBadge(icon = icon, backgroundColor = badgeColor, size = 34.dp, iconSize = 19.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsActionRow(icon: ImageVector, badgeColor: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IosIconBadge(icon = icon, backgroundColor = badgeColor, size = 34.dp, iconSize = 19.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsToggleRow(icon: ImageVector, badgeColor: Color, title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IosIconBadge(icon = icon, backgroundColor = badgeColor, size = 34.dp, iconSize = 19.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = KorakaEmerald))
    }
}

@Composable
private fun SectionIconLabel(icon: ImageVector, color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IosIconBadge(icon, color, size = 28.dp, iconSize = 16.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SliderRow(label: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, accent: Color, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range, colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh))
    }
}

@Composable
private fun StorageStatPill(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$count", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(48.dp)
            .border(if (selected) 1.2.dp else 0.8.dp, if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun InfoBoardSubPage(
    accountState: AccountUiState,
    audioSettings: AudioSettings,
    actions: SettingsActions,
    openedPostId: String? = null,
    onOpenPost: (String?) -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val posts = audioSettings.infoPosts
    var draftPost by remember { mutableStateOf("") }
    var draftComment by remember(openedPostId) { mutableStateOf("") }
    var showNewPostComposer by remember { mutableStateOf(false) }

    val activePost = openedPostId?.let { targetId -> posts.firstOrNull { it.id == targetId } }
    if (openedPostId != null && activePost != null) {
        val labelName = com.example.ui.auth.KorakaAuthValidation.resolveAccountDisplayName(
            user = accountState.user,
            customGreetingName = audioSettings.customGreetingName,
            fallback = "Pendengar"
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "opened_post_body") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoPostHeaderRow(post = activePost)
                    Text(
                        text = activePost.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onBackground,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                    )
                    Text(
                        text = formatInfoRelativeTime(activePost.createdAtMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                    InfoReactionRow(
                        post = activePost,
                        onToggleReaction = { emoji -> actions.onToggleInfoReaction(activePost.id, emoji) }
                    )
                }
            }

            item(key = "inline_comment_composer") {
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftComment,
                            onValueChange = { draftComment = it },
                            placeholder = { Text("Tulis info atau komentar sebagai $labelName…") },
                            maxLines = 4,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = cs.primary,
                                unfocusedBorderColor = cs.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("info_comment_input")
                        )
                        androidx.compose.material3.IconButton(
                            onClick = {
                                if (draftComment.isNotBlank()) {
                                    actions.onAddInfoComment(activePost.id, draftComment.trim())
                                    draftComment = ""
                                }
                            },
                            enabled = draftComment.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (draftComment.isNotBlank()) cs.primary else cs.surfaceContainerHigh)
                                .testTag("info_comment_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Kirim komentar info",
                                tint = if (draftComment.isNotBlank()) cs.onPrimary else cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
            }

            item(key = "comments_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Komentar Pengguna (${activePost.comments.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (activePost.comments.isEmpty()) {
                item(key = "comments_empty") {
                    Text(
                        text = "Belum ada komentar lain. Jadilah yang pertama menulis tanggapan di atas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            } else {
                items(activePost.comments, key = { it.id }) { comment ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = comment.authorName.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.onBackground,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (comment.isVerified) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Terverifikasi",
                                            tint = Color(0xFF1D9BF0),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    if (comment.authorHandle.isNotBlank()) {
                                        Text(
                                            text = comment.authorHandle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Text(
                                text = formatInfoRelativeTime(comment.createdAtMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Text(
                            text = comment.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onBackground,
                            modifier = Modifier.padding(start = 42.dp)
                        )
                    }
                    HorizontalDivider(
                        color = cs.outlineVariant.copy(alpha = 0.28f),
                        modifier = Modifier.padding(start = 60.dp, end = 18.dp)
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
    ) {
        item(key = "info_feed_top_compose") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = cs.surfaceContainerHigh.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showNewPostComposer = !showNewPostComposer }
                        .testTag("info_toggle_new_post_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showNewPostComposer) "Tutup kolom postingan baru" else "Buat postingan info baru…",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (showNewPostComposer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftPost,
                            onValueChange = { draftPost = it },
                            placeholder = { Text("Tulis postingan info komunitas…") },
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = cs.primary,
                                unfocusedBorderColor = cs.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("info_post_input")
                        )
                        androidx.compose.material3.IconButton(
                            onClick = {
                                if (draftPost.isNotBlank()) {
                                    actions.onPublishInfoPost(draftPost.trim())
                                    draftPost = ""
                                    showNewPostComposer = false
                                }
                            },
                            enabled = draftPost.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (draftPost.isNotBlank()) cs.primary else cs.surfaceContainerHigh)
                                .testTag("info_post_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Kirim postingan",
                                tint = if (draftPost.isNotBlank()) cs.onPrimary else cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
        }

        items(posts, key = { it.id }) { post ->
            var hasOverflow by remember(post.id, post.body) { mutableStateOf(false) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPost(post.id) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoPostHeaderRow(post = post)
                Text(
                    text = post.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onBackground,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result -> hasOverflow = result.hasVisualOverflow }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (hasOverflow) {
                        Text(
                            text = "… Baca selengkapnya",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Text(
                        text = "${post.comments.size} komentar • Buka",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                InfoReactionRow(
                    post = post,
                    onToggleReaction = { emoji -> actions.onToggleInfoReaction(post.id, emoji) }
                )
            }
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
        }
    }
}

@Composable
private fun InfoPostHeaderRow(post: com.example.data.local.KorakaInfoPost) {
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(cs.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = post.authorName.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = cs.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (post.isVerified) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Terverifikasi",
                        tint = Color(0xFF1D9BF0),
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (post.authorHandle.isNotBlank()) {
                    Text(
                        text = post.authorHandle,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = formatInfoRelativeTime(post.createdAtMs),
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoReactionRow(
    post: com.example.data.local.KorakaInfoPost,
    onToggleReaction: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val emojis = listOf("🔥", "❤️", "🎵", "👏")
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        emojis.forEach { emoji ->
            val reacted = emoji in post.myReactions
            val count = post.reactionCounts[emoji] ?: 0
            Surface(
                color = if (reacted) cs.primary.copy(alpha = 0.2f) else cs.surfaceVariant.copy(alpha = 0.65f),
                shape = CircleShape,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (reacted) cs.primary else cs.outlineVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .clip(CircleShape)
                    .clickable { onToggleReaction(emoji) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(emoji, style = MaterialTheme.typography.labelMedium)
                    if (count > 0) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reacted) cs.primary else cs.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private fun formatInfoRelativeTime(createdAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val diffSec = ((nowMs - createdAtMs).coerceAtLeast(0L)) / 1000L
    return when {
        diffSec < 60L -> "${diffSec.coerceAtLeast(1L)} detik yang lalu"
        diffSec < 3600L -> "${diffSec / 60L} menit yang lalu"
        diffSec < 86_400L -> "${diffSec / 3600L} jam yang lalu"
        diffSec < 2_592_000L -> "${diffSec / 86_400L} hari yang lalu"
        else -> "${diffSec / 2_592_000L} bulan yang lalu"
    }
}

