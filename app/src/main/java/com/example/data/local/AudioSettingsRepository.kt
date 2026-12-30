package com.example.data.local

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MusicArtist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private val Context.audioDataStore: DataStore<Preferences> by preferencesDataStore(name = "koraka_audio_settings")

private val supportedLangCodes = setOf(
    "id", "en", "ja", "ko", "ms", "th", "vi", "tl", "zh", "zh-tw",
    "hi", "ar", "es", "fr", "de", "pt", "it", "ru", "tr", "nl", "pl", "sv", "el", "uk"
)

fun resolveDeviceLanguageCode(): String {
    val loc = Locale.getDefault()
    val tag = "${loc.language.lowercase()}-${loc.country.lowercase()}"
    return when {
        tag == "zh-tw" || tag == "zh-hk" -> "zh-TW"
        loc.language.lowercase() == "in" -> "id" // legacy Android Java locale code for Indonesian
        loc.language.lowercase() in supportedLangCodes -> loc.language.lowercase()
        else -> "en"
    }
}

@Immutable
data class AudioSettings(
    // Audio & Playback
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val playerVolume: Float = 1.0f,
    val autoPlayNext: Boolean = true,
    val skipSilence: Boolean = false,
    val audioFadeTransition: Boolean = true,
    val repeatDefaultMode: String = "Mati", // Mati, Semua, Satu
    val inAppYoutubePlayer: Boolean = true,
    val bassBoostStrength: Int = 0, // 0..1000
    val virtualizerStrength: Int = 0, // 0..1000
    val equalizerPreset: String = "Flat", // Flat, Bass, Vocal, Night, Pop, Rock
    val streamQuality: String = "Tinggi", // Hemat, Otomatis, Tinggi
    val prioritizeFullDuration: Boolean = true,
    // Account & Cloud
    val autoSyncCloud: Boolean = true,
    val customGreetingName: String = "",
    val customAvatarUri: String = "",
    // Display & Interface
    val showHomeGreeting: Boolean = true,
    val showHomeAvatar: Boolean = true,
    val showSourceBadges: Boolean = false,
    val showChartRanks: Boolean = true,
    val autoOpenPlayer: Boolean = false,
    val collapseNavOnScroll: Boolean = true,
    val posterGlassEffect: Boolean = true,
    val compactTrackDensity: Boolean = false,
    val accentPalette: String = "Sage", // Sage, Slate, Brass, Ink
    // Lyrics
    val lyricsFontScale: String = "Normal", // Normal, Besar, Ekstra
    val autoScrollLyrics: Boolean = true,
    val showLyricTimestamps: Boolean = false,
    val showLyricTranslation: Boolean = false,
    val lyricTranslationLang: String = "Indonesia",
    val lyricSweepEffect: Boolean = true,
    val lyricAlignment: String = "Kiri", // Kiri, Tengah
    val defaultLyricOffsetMs: Long = 0L,
    // Catalog & Region
    val catalogRegion: String = "Global",
    val dataSaverMode: Boolean = false,
    val showArtistStories: Boolean = true,
    // Appearance, Language & Onboarding
    val onboardingCompleted: Boolean = false,
    val appLanguageCode: String = resolveDeviceLanguageCode(),
    val themeMode: String = "Gelap", // Gelap, Terang, Otomatis
    val uiSurfaceStyle: String = "Liquid Glass", // Liquid Glass, Normal, Default
    // Dynamic Island Overlay
    val dynamicIslandEnabled: Boolean = true,
    val dynamicIslandColorHex: String = "#08090B",
    val dynamicIslandAccentHex: String = "#6FA888",
    val dynamicIslandSize: String = "Normal", // Kecil, Normal, Besar
    val dynamicIslandSpinSpeed: String = "Normal", // Lambat, Normal, Cepat
    val dynamicIslandShowTime: Boolean = true,
    val dynamicIslandOpacity: Float = 0.99f,
    // Updates & Repo
    val githubRepoSlug: String = "",
    val autoCheckUpdates: Boolean = true,
    // Utilities
    val hapticFeedbackEnabled: Boolean = true,
    val stopAfterCurrentTrack: Boolean = false,
    val lastSyncTimeMs: Long = 0L,
    // Streaks (Daily Listening & Friend Chat)
    val dailyStreakDays: Int = 1,
    val lastStreakEpochDay: Long = 0L,
    val friendStreaksMap: Map<String, Int> = emptyMap(),
    // Library & Provider Preferences
    val preferredAudioProvider: String = "auto",
    val skipArtistDeleteConfirm: Boolean = false
)

class AudioSettingsRepository(private val context: Context) {
    private object Keys {
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val PLAYBACK_PITCH = floatPreferencesKey("playback_pitch")
        val PLAYER_VOLUME = floatPreferencesKey("player_volume")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val SKIP_SILENCE = booleanPreferencesKey("skip_silence")
        val AUDIO_FADE = booleanPreferencesKey("audio_fade_transition")
        val REPEAT_DEFAULT = stringPreferencesKey("repeat_default_mode")
        val IN_APP_YOUTUBE = booleanPreferencesKey("in_app_youtube_player")
        val BASS_BOOST = intPreferencesKey("bass_boost_strength")
        val VIRTUALIZER = intPreferencesKey("virtualizer_strength")
        val EQ_PRESET = stringPreferencesKey("equalizer_preset")
        val STREAM_QUALITY = stringPreferencesKey("stream_quality")
        val PRIORITIZE_FULL = booleanPreferencesKey("prioritize_full_duration")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync_cloud")
        val CUSTOM_GREETING = stringPreferencesKey("custom_greeting_name")
        val CUSTOM_AVATAR_URI = stringPreferencesKey("custom_avatar_uri")
        val SHOW_HOME_GREETING = booleanPreferencesKey("show_home_greeting")
        val SHOW_HOME_AVATAR = booleanPreferencesKey("show_home_avatar")
        val SHOW_SOURCE_BADGES = booleanPreferencesKey("show_source_badges")
        val SHOW_CHART_RANKS = booleanPreferencesKey("show_chart_ranks")
        val AUTO_OPEN_PLAYER = booleanPreferencesKey("auto_open_player")
        val COLLAPSE_NAV_SCROLL = booleanPreferencesKey("collapse_nav_on_scroll")
        val POSTER_GLASS_EFFECT = booleanPreferencesKey("poster_glass_effect")
        val COMPACT_DENSITY = booleanPreferencesKey("compact_track_density")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val LYRICS_FONT_SCALE = stringPreferencesKey("lyrics_font_scale")
        val AUTO_SCROLL_LYRICS = booleanPreferencesKey("auto_scroll_lyrics")
        val SHOW_LYRIC_TIMESTAMPS = booleanPreferencesKey("show_lyric_timestamps")
        val SHOW_LYRIC_TRANSLATION = booleanPreferencesKey("show_lyric_translation")
        val LYRIC_TRANSLATION_LANG = stringPreferencesKey("lyric_translation_lang")
        val LYRIC_SWEEP_EFFECT = booleanPreferencesKey("lyric_sweep_effect")
        val LYRIC_ALIGNMENT = stringPreferencesKey("lyric_alignment")
        val DEFAULT_LYRIC_OFFSET_MS = stringPreferencesKey("default_lyric_offset_ms")
        val CATALOG_REGION = stringPreferencesKey("catalog_region")
        val DATA_SAVER = booleanPreferencesKey("data_saver_mode")
        val SHOW_ARTIST_STORIES = booleanPreferencesKey("show_artist_stories")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
        val STOP_AFTER_TRACK = booleanPreferencesKey("stop_after_current_track")
        val LAST_SYNC_MS = stringPreferencesKey("last_sync_ms")
        val FOLLOWED_ARTISTS_JSON = stringPreferencesKey("followed_artists_json")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val APP_LANGUAGE_CODE = stringPreferencesKey("app_language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UI_SURFACE_STYLE = stringPreferencesKey("ui_surface_style")
        val GITHUB_REPO_SLUG = stringPreferencesKey("github_repo_slug")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val DI_ENABLED = booleanPreferencesKey("di_enabled")
        val DI_COLOR_HEX = stringPreferencesKey("di_color_hex")
        val DI_ACCENT_HEX = stringPreferencesKey("di_accent_hex")
        val DI_SIZE = stringPreferencesKey("di_size")
        val DI_SPIN_SPEED = stringPreferencesKey("di_spin_speed")
        val DI_SHOW_TIME = booleanPreferencesKey("di_show_time")
        val DI_OPACITY = floatPreferencesKey("di_opacity")
        val DAILY_STREAK_DAYS = intPreferencesKey("daily_streak_days")
        val LAST_STREAK_EPOCH_DAY = stringPreferencesKey("last_streak_epoch_day")
        val FRIEND_STREAKS_JSON = stringPreferencesKey("friend_streaks_json")
        val PREFERRED_AUDIO_PROVIDER = stringPreferencesKey("preferred_audio_provider")
        val SKIP_ARTIST_DELETE_CONFIRM = booleanPreferencesKey("skip_artist_delete_confirm")
    }

    val settingsFlow: Flow<AudioSettings> = context.audioDataStore.data.map { prefs ->
        val deviceLang = resolveDeviceLanguageCode()
        AudioSettings(
            playbackSpeed = (prefs[Keys.PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.75f, 2.0f),
            playbackPitch = (prefs[Keys.PLAYBACK_PITCH] ?: 1.0f).coerceIn(0.85f, 1.15f),
            playerVolume = (prefs[Keys.PLAYER_VOLUME] ?: 1.0f).coerceIn(0.1f, 1.0f),
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            skipSilence = prefs[Keys.SKIP_SILENCE] ?: false,
            audioFadeTransition = prefs[Keys.AUDIO_FADE] ?: true,
            repeatDefaultMode = prefs[Keys.REPEAT_DEFAULT] ?: "Mati",
            inAppYoutubePlayer = prefs[Keys.IN_APP_YOUTUBE] ?: true,
            bassBoostStrength = (prefs[Keys.BASS_BOOST] ?: 0).coerceIn(0, 1000),
            virtualizerStrength = (prefs[Keys.VIRTUALIZER] ?: 0).coerceIn(0, 1000),
            equalizerPreset = prefs[Keys.EQ_PRESET] ?: "Flat",
            streamQuality = prefs[Keys.STREAM_QUALITY] ?: "Tinggi",
            prioritizeFullDuration = prefs[Keys.PRIORITIZE_FULL] ?: true,
            autoSyncCloud = prefs[Keys.AUTO_SYNC] ?: true,
            customGreetingName = prefs[Keys.CUSTOM_GREETING].orEmpty(),
            customAvatarUri = prefs[Keys.CUSTOM_AVATAR_URI].orEmpty(),
            showHomeGreeting = prefs[Keys.SHOW_HOME_GREETING] ?: true,
            showHomeAvatar = prefs[Keys.SHOW_HOME_AVATAR] ?: true,
            showSourceBadges = prefs[Keys.SHOW_SOURCE_BADGES] ?: false,
            showChartRanks = prefs[Keys.SHOW_CHART_RANKS] ?: true,
            autoOpenPlayer = prefs[Keys.AUTO_OPEN_PLAYER] ?: false,
            collapseNavOnScroll = prefs[Keys.COLLAPSE_NAV_SCROLL] ?: true,
            posterGlassEffect = prefs[Keys.POSTER_GLASS_EFFECT] ?: true,
            compactTrackDensity = prefs[Keys.COMPACT_DENSITY] ?: false,
            accentPalette = prefs[Keys.ACCENT_PALETTE] ?: "Sage",
            lyricsFontScale = prefs[Keys.LYRICS_FONT_SCALE] ?: "Normal",
            autoScrollLyrics = prefs[Keys.AUTO_SCROLL_LYRICS] ?: true,
            showLyricTimestamps = prefs[Keys.SHOW_LYRIC_TIMESTAMPS] ?: false,
            showLyricTranslation = prefs[Keys.SHOW_LYRIC_TRANSLATION] ?: false,
            lyricTranslationLang = prefs[Keys.LYRIC_TRANSLATION_LANG] ?: "Indonesia",
            lyricSweepEffect = prefs[Keys.LYRIC_SWEEP_EFFECT] ?: true,
            lyricAlignment = prefs[Keys.LYRIC_ALIGNMENT] ?: "Kiri",
            defaultLyricOffsetMs = prefs[Keys.DEFAULT_LYRIC_OFFSET_MS]?.toLongOrNull() ?: 0L,
            catalogRegion = prefs[Keys.CATALOG_REGION] ?: "Global",
            dataSaverMode = prefs[Keys.DATA_SAVER] ?: false,
            showArtistStories = prefs[Keys.SHOW_ARTIST_STORIES] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            stopAfterCurrentTrack = prefs[Keys.STOP_AFTER_TRACK] ?: false,
            lastSyncTimeMs = prefs[Keys.LAST_SYNC_MS]?.toLongOrNull() ?: 0L,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            appLanguageCode = prefs[Keys.APP_LANGUAGE_CODE] ?: deviceLang,
            themeMode = prefs[Keys.THEME_MODE] ?: "Gelap",
            uiSurfaceStyle = prefs[Keys.UI_SURFACE_STYLE] ?: "Liquid Glass",
            githubRepoSlug = prefs[Keys.GITHUB_REPO_SLUG].orEmpty(),
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            dynamicIslandEnabled = prefs[Keys.DI_ENABLED] ?: true,
            dynamicIslandColorHex = prefs[Keys.DI_COLOR_HEX] ?: "#08090B",
            dynamicIslandAccentHex = prefs[Keys.DI_ACCENT_HEX] ?: "#6FA888",
            dynamicIslandSize = prefs[Keys.DI_SIZE] ?: "Normal",
            dynamicIslandSpinSpeed = prefs[Keys.DI_SPIN_SPEED] ?: "Normal",
            dynamicIslandShowTime = prefs[Keys.DI_SHOW_TIME] ?: true,
            dynamicIslandOpacity = (prefs[Keys.DI_OPACITY] ?: 0.99f).coerceIn(0.80f, 1.0f),
            dailyStreakDays = (prefs[Keys.DAILY_STREAK_DAYS] ?: 1).coerceAtLeast(1),
            lastStreakEpochDay = prefs[Keys.LAST_STREAK_EPOCH_DAY]?.toLongOrNull() ?: 0L,
            friendStreaksMap = parseFriendStreaks(prefs[Keys.FRIEND_STREAKS_JSON].orEmpty()),
            preferredAudioProvider = prefs[Keys.PREFERRED_AUDIO_PROVIDER] ?: "auto",
            skipArtistDeleteConfirm = prefs[Keys.SKIP_ARTIST_DELETE_CONFIRM] ?: false
        )
    }

    val followedArtistsFlow: Flow<List<MusicArtist>> = context.audioDataStore.data.map { prefs ->
        parseFollowedArtists(prefs[Keys.FOLLOWED_ARTISTS_JSON].orEmpty())
    }

    suspend fun toggleFollowArtist(artist: MusicArtist): Boolean {
        var nowFollowing = false
        context.audioDataStore.edit { prefs ->
            val current = parseFollowedArtists(prefs[Keys.FOLLOWED_ARTISTS_JSON].orEmpty()).toMutableList()
            val existingIdx = current.indexOfFirst { it.id == artist.id }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
                nowFollowing = false
            } else {
                current.add(0, artist)
                nowFollowing = true
            }
            prefs[Keys.FOLLOWED_ARTISTS_JSON] = encodeFollowedArtists(current)
        }
        return nowFollowing
    }

    suspend fun clearAllFollowedArtists() {
        context.audioDataStore.edit { prefs ->
            prefs[Keys.FOLLOWED_ARTISTS_JSON] = "[]"
        }
    }

    private fun parseFollowedArtists(raw: String): List<MusicArtist> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                MusicArtist(
                    id = obj.optString("id"),
                    name = obj.optString("name"),
                    pictureUrl = obj.optString("pictureUrl"),
                    fanCount = obj.optInt("fanCount", 0),
                    albumCount = obj.optInt("albumCount", 0),
                    sourceLabel = obj.optString("sourceLabel", "Deezer")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeFollowedArtists(list: List<MusicArtist>): String {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("pictureUrl", a.pictureUrl)
                    put("fanCount", a.fanCount)
                    put("albumCount", a.albumCount)
                    put("sourceLabel", a.sourceLabel)
                }
            )
        }
        return arr.toString()
    }

    suspend fun setPlaybackSpeed(speed: Float) = edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.75f, 2.0f) }
    suspend fun setPlaybackPitch(pitch: Float) = edit { it[Keys.PLAYBACK_PITCH] = pitch.coerceIn(0.85f, 1.15f) }
    suspend fun setPlayerVolume(vol: Float) = edit { it[Keys.PLAYER_VOLUME] = vol.coerceIn(0.1f, 1.0f) }
    suspend fun setAutoPlayNext(enabled: Boolean) = edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    suspend fun setSkipSilence(enabled: Boolean) = edit { it[Keys.SKIP_SILENCE] = enabled }
    suspend fun setAudioFadeTransition(enabled: Boolean) = edit { it[Keys.AUDIO_FADE] = enabled }
    suspend fun setRepeatDefaultMode(mode: String) = edit { it[Keys.REPEAT_DEFAULT] = mode }
    suspend fun setInAppYoutubePlayer(enabled: Boolean) = edit { it[Keys.IN_APP_YOUTUBE] = enabled }
    suspend fun setBassBoostStrength(strength: Int) = edit { it[Keys.BASS_BOOST] = strength.coerceIn(0, 1000) }
    suspend fun setVirtualizerStrength(strength: Int) = edit { it[Keys.VIRTUALIZER] = strength.coerceIn(0, 1000) }
    suspend fun setEqualizerPreset(preset: String) = edit { it[Keys.EQ_PRESET] = preset }
    suspend fun setStreamQuality(quality: String) = edit { it[Keys.STREAM_QUALITY] = quality }
    suspend fun setPrioritizeFullDuration(enabled: Boolean) = edit { it[Keys.PRIORITIZE_FULL] = enabled }
    suspend fun setAutoSyncCloud(enabled: Boolean) = edit { it[Keys.AUTO_SYNC] = enabled }
    suspend fun setCustomGreetingName(name: String) = edit { it[Keys.CUSTOM_GREETING] = name.trim().take(30) }
    suspend fun setCustomAvatarUri(uri: String) = edit { it[Keys.CUSTOM_AVATAR_URI] = uri.trim() }
    suspend fun setShowHomeGreeting(enabled: Boolean) = edit { it[Keys.SHOW_HOME_GREETING] = enabled }
    suspend fun setShowHomeAvatar(enabled: Boolean) = edit { it[Keys.SHOW_HOME_AVATAR] = enabled }
    suspend fun setShowSourceBadges(enabled: Boolean) = edit { it[Keys.SHOW_SOURCE_BADGES] = enabled }
    suspend fun setShowChartRanks(enabled: Boolean) = edit { it[Keys.SHOW_CHART_RANKS] = enabled }
    suspend fun setAutoOpenPlayer(enabled: Boolean) = edit { it[Keys.AUTO_OPEN_PLAYER] = enabled }
    suspend fun setCollapseNavOnScroll(enabled: Boolean) = edit { it[Keys.COLLAPSE_NAV_SCROLL] = enabled }
    suspend fun setPosterGlassEffect(enabled: Boolean) = edit { it[Keys.POSTER_GLASS_EFFECT] = enabled }
    suspend fun setCompactTrackDensity(enabled: Boolean) = edit { it[Keys.COMPACT_DENSITY] = enabled }
    suspend fun setAccentPalette(palette: String) = edit { it[Keys.ACCENT_PALETTE] = palette }
    suspend fun setLyricsFontScale(scale: String) = edit { it[Keys.LYRICS_FONT_SCALE] = scale }
    suspend fun setAutoScrollLyrics(enabled: Boolean) = edit { it[Keys.AUTO_SCROLL_LYRICS] = enabled }
    suspend fun setShowLyricTimestamps(enabled: Boolean) = edit { it[Keys.SHOW_LYRIC_TIMESTAMPS] = enabled }
    suspend fun setShowLyricTranslation(enabled: Boolean) = edit { it[Keys.SHOW_LYRIC_TRANSLATION] = enabled }
    suspend fun setLyricTranslationLang(lang: String) = edit { it[Keys.LYRIC_TRANSLATION_LANG] = lang }
    suspend fun setLyricSweepEffect(enabled: Boolean) = edit { it[Keys.LYRIC_SWEEP_EFFECT] = enabled }
    suspend fun setLyricAlignment(align: String) = edit { it[Keys.LYRIC_ALIGNMENT] = align }
    suspend fun setDefaultLyricOffsetMs(offsetMs: Long) = edit { it[Keys.DEFAULT_LYRIC_OFFSET_MS] = offsetMs.coerceIn(-5000L, 5000L).toString() }
    suspend fun setCatalogRegion(region: String) = edit { it[Keys.CATALOG_REGION] = region }
    suspend fun setDataSaverMode(enabled: Boolean) = edit { it[Keys.DATA_SAVER] = enabled }
    suspend fun setShowArtistStories(enabled: Boolean) = edit { it[Keys.SHOW_ARTIST_STORIES] = enabled }
    suspend fun setHapticFeedbackEnabled(enabled: Boolean) = edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    suspend fun setStopAfterCurrentTrack(enabled: Boolean) = edit { it[Keys.STOP_AFTER_TRACK] = enabled }
    suspend fun setLastSyncTime(timeMs: Long) = edit { it[Keys.LAST_SYNC_MS] = timeMs.toString() }
    suspend fun setOnboardingCompleted(done: Boolean) = edit { it[Keys.ONBOARDING_DONE] = done }
    suspend fun setAppLanguageCode(code: String) = edit { it[Keys.APP_LANGUAGE_CODE] = code }
    suspend fun setThemeMode(mode: String) = edit { it[Keys.THEME_MODE] = mode }
    suspend fun setUiSurfaceStyle(style: String) = edit { it[Keys.UI_SURFACE_STYLE] = style }
    suspend fun setGithubRepoSlug(slug: String) = edit { it[Keys.GITHUB_REPO_SLUG] = slug.trim() }
    suspend fun setAutoCheckUpdates(enabled: Boolean) = edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    suspend fun setDynamicIslandEnabled(enabled: Boolean) = edit { it[Keys.DI_ENABLED] = enabled }
    suspend fun setDynamicIslandColorHex(hex: String) = edit { it[Keys.DI_COLOR_HEX] = hex.trim() }
    suspend fun setDynamicIslandAccentHex(hex: String) = edit { it[Keys.DI_ACCENT_HEX] = hex.trim() }
    suspend fun setDynamicIslandSize(size: String) = edit { it[Keys.DI_SIZE] = size }
    suspend fun setDynamicIslandSpinSpeed(speed: String) = edit { it[Keys.DI_SPIN_SPEED] = speed }
    suspend fun setDynamicIslandShowTime(show: Boolean) = edit { it[Keys.DI_SHOW_TIME] = show }
    suspend fun setDynamicIslandOpacity(opacity: Float) = edit { it[Keys.DI_OPACITY] = opacity.coerceIn(0.80f, 1.0f) }
    suspend fun setPreferredAudioProvider(providerId: String) = edit { it[Keys.PREFERRED_AUDIO_PROVIDER] = providerId.ifBlank { "auto" } }
    suspend fun setSkipArtistDeleteConfirm(skip: Boolean) = edit { it[Keys.SKIP_ARTIST_DELETE_CONFIRM] = skip }

    suspend fun resetAudioPreferences() {
        context.audioDataStore.edit {
            it[Keys.PLAYBACK_SPEED] = 1.0f
            it[Keys.PLAYBACK_PITCH] = 1.0f
            it[Keys.PLAYER_VOLUME] = 1.0f
            it[Keys.AUTO_PLAY_NEXT] = true
            it[Keys.SKIP_SILENCE] = false
            it[Keys.AUDIO_FADE] = true
            it[Keys.REPEAT_DEFAULT] = "Mati"
            it[Keys.BASS_BOOST] = 0
            it[Keys.VIRTUALIZER] = 0
            it[Keys.EQ_PRESET] = "Flat"
            it[Keys.STREAM_QUALITY] = "Tinggi"
        }
    }

    suspend fun resetAllPreferences() {
        context.audioDataStore.edit { prefs ->
            val syncBackup = prefs[Keys.LAST_SYNC_MS]
            val followedBackup = prefs[Keys.FOLLOWED_ARTISTS_JSON]
            val repoBackup = prefs[Keys.GITHUB_REPO_SLUG]
            prefs.clear()
            if (syncBackup != null) prefs[Keys.LAST_SYNC_MS] = syncBackup
            if (followedBackup != null) prefs[Keys.FOLLOWED_ARTISTS_JSON] = followedBackup
            if (repoBackup != null) prefs[Keys.GITHUB_REPO_SLUG] = repoBackup
        }
    }

    suspend fun applyRemoteSettings(
        playbackSpeed: Float,
        autoPlayNext: Boolean,
        bassBoostStrength: Int,
        equalizerPreset: String
    ) {
        context.audioDataStore.edit {
            it[Keys.PLAYBACK_SPEED] = playbackSpeed.coerceIn(0.75f, 2.0f)
            it[Keys.AUTO_PLAY_NEXT] = autoPlayNext
            it[Keys.BASS_BOOST] = bassBoostStrength.coerceIn(0, 1000)
            it[Keys.EQ_PRESET] = equalizerPreset.ifBlank { "Flat" }
        }
    }

    private fun currentLocalEpochDay(): Long {
        val cal = java.util.Calendar.getInstance()
        val offset = cal.timeZone.getOffset(cal.timeInMillis)
        return (cal.timeInMillis + offset) / 86_400_000L
    }

    suspend fun recordDailyListeningStreak() {
        val today = currentLocalEpochDay()
        context.audioDataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_STREAK_EPOCH_DAY]?.toLongOrNull() ?: 0L
            val prevDays = (prefs[Keys.DAILY_STREAK_DAYS] ?: 0).coerceAtLeast(0)
            val newDays = when {
                lastDay <= 0L -> 1
                lastDay == today -> prevDays.coerceAtLeast(1)
                lastDay == today - 1L -> prevDays.coerceAtLeast(1) + 1
                else -> 1
            }
            prefs[Keys.DAILY_STREAK_DAYS] = newDays
            prefs[Keys.LAST_STREAK_EPOCH_DAY] = today.toString()
        }
    }

    suspend fun updateFriendStreakIfHigher(friendUid: String, streakDays: Int, lastMessageMs: Long = System.currentTimeMillis()) {
        if (friendUid.isBlank() || streakDays <= 0) return
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = lastMessageMs }
        val msgDay = (cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)) / 86_400_000L
        val today = currentLocalEpochDay()
        context.audioDataStore.edit { prefs ->
            val obj = runCatching {
                val raw = prefs[Keys.FRIEND_STREAKS_JSON].orEmpty()
                if (raw.isBlank()) JSONObject() else JSONObject(raw)
            }.getOrDefault(JSONObject())

            val existing = obj.optJSONObject(friendUid)
            val existingDays = existing?.optInt("days", 0) ?: 0
            val existingDay = existing?.optLong("lastDay", 0L) ?: 0L

            val effectiveDays = if (today - msgDay > 1L) 0 else maxOf(streakDays, if (today - existingDay <= 1L) existingDays else 0)
            if (effectiveDays > 0) {
                obj.put(
                    friendUid,
                    JSONObject().apply {
                        put("days", effectiveDays)
                        put("lastDay", maxOf(msgDay, existingDay))
                    }
                )
            } else {
                obj.remove(friendUid)
            }
            prefs[Keys.FRIEND_STREAKS_JSON] = obj.toString()
        }
    }

    private fun parseFriendStreaks(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        val today = currentLocalEpochDay()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val uid = keys.next()
                val entry = obj.optJSONObject(uid) ?: continue
                val days = entry.optInt("days", 0)
                val lastDay = entry.optLong("lastDay", 0L)
                if (days > 0 && today - lastDay <= 1L) {
                    result[uid] = days
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.audioDataStore.edit(block)
    }
}
