package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

@Immutable
data class KorakaLanguage(
    val code: String,
    val name: String,
    val nativeName: String,
    val country: String,
    val flag: String
)

val supportedLanguages: List<KorakaLanguage> = listOf(
    KorakaLanguage("id", "Indonesian", "Bahasa Indonesia", "Indonesia", "🇮🇩"),
    KorakaLanguage("en", "English", "English", "United States / Global", "🇺🇸"),
    KorakaLanguage("ja", "Japanese", "日本語", "Japan", "🇯🇵"),
    KorakaLanguage("ko", "Korean", "한국어", "South Korea", "🇰🇷"),
    KorakaLanguage("ms", "Malay", "Bahasa Melayu", "Malaysia", "🇲🇾"),
    KorakaLanguage("th", "Thai", "ภาษาไทย", "Thailand", "🇹🇭"),
    KorakaLanguage("vi", "Vietnamese", "Tiếng Việt", "Vietnam", "🇻🇳"),
    KorakaLanguage("tl", "Filipino", "Tagalog", "Philippines", "🇵🇭"),
    KorakaLanguage("zh", "Chinese (Simplified)", "简体中文", "China", "🇨🇳"),
    KorakaLanguage("zh-TW", "Chinese (Traditional)", "繁體中文", "Taiwan", "🇹🇼"),
    KorakaLanguage("hi", "Hindi", "हिन्दी", "India", "🇮🇳"),
    KorakaLanguage("ar", "Arabic", "العربية", "Saudi Arabia", "🇸🇦"),
    KorakaLanguage("es", "Spanish", "Español", "Spain / LatAm", "🇪🇸"),
    KorakaLanguage("fr", "French", "Français", "France", "🇫🇷"),
    KorakaLanguage("de", "German", "Deutsch", "Germany", "🇩🇪"),
    KorakaLanguage("pt", "Portuguese", "Português", "Portugal / Brazil", "🇧🇷"),
    KorakaLanguage("it", "Italian", "Italiano", "Italy", "🇮🇹"),
    KorakaLanguage("ru", "Russian", "Русский", "Russia", "🇷🇺"),
    KorakaLanguage("tr", "Turkish", "Türkçe", "Türkiye", "🇹🇷"),
    KorakaLanguage("nl", "Dutch", "Nederlands", "Netherlands", "🇳🇱"),
    KorakaLanguage("pl", "Polish", "Polski", "Poland", "🇵🇱"),
    KorakaLanguage("sv", "Swedish", "Svenska", "Sweden", "🇸🇪"),
    KorakaLanguage("el", "Greek", "Ελληνικά", "Greece", "🇬🇷"),
    KorakaLanguage("uk", "Ukrainian", "Українська", "Ukraine", "🇺🇦")
)

fun findKorakaLanguage(code: String): KorakaLanguage =
    supportedLanguages.firstOrNull { it.code.equals(code, ignoreCase = true) }
        ?: supportedLanguages.first { it.code == "en" }

/**
 * English is the base default so non-Indonesian locales never fall back to Indonesian strings.
 */
/**
 * Compact immutable localization table backed by Map<String, String> so we never exceed
 * the JVM/ART 255-parameter constructor limit (which caused ClassFormatError on startup).
 */
@Immutable
class KorakaStrings internal constructor(
    internal val overrides: Map<String, String> = emptyMap(),
    private val cacheKey: String = "custom"
) {
    private fun get(key: String, fallback: String): String = overrides[key] ?: fallback

    fun withOverrides(vararg pairs: Pair<String, String>): KorakaStrings =
        KorakaStrings(overrides + pairs.toMap(), "${cacheKey}_ext")

    override fun equals(other: Any?): Boolean =
        this === other || (other is KorakaStrings && cacheKey == other.cacheKey && overrides == other.overrides)

    override fun hashCode(): Int = 31 * cacheKey.hashCode() + overrides.hashCode()
    val navHome: String get() = get("navHome", "Home")
    val navSearch: String get() = get("navSearch", "Search")
    val navFriends: String get() = get("navFriends", "Friends")
    val navExplore: String get() = get("navExplore", "Explore")
    val navLibrary: String get() = get("navLibrary", "Library")
    val navAccount: String get() = get("navAccount", "Settings")
    val greetMorning: String get() = get("greetMorning", "Good morning")
    val greetAfternoon: String get() = get("greetAfternoon", "Good afternoon")
    val greetEvening: String get() = get("greetEvening", "Good evening")
    val greetNight: String get() = get("greetNight", "Good night")
    val homePopular: String get() = get("homePopular", "Popular")
    val homeFullAudioSub: String get() = get("homeFullAudioSub", "Full-length audio ready to play")
    val homeRecent: String get() = get("homeRecent", "Recently Played")
    val homeRegional: String get() = get("homeRegional", "Trending")
    val homeArtists: String get() = get("homeArtists", "Top Artists")
    val homeGlobal: String get() = get("homeGlobal", "Global Charts")
    val homeTopTenSub: String get() = get("homeTopTenSub", "Current top 10 worldwide")
    val homeMoods: String get() = get("homeMoods", "Moods & Genres")
    val homeSpotlight: String get() = get("homeSpotlight", "Spotlight")
    val homeSpotlightSub: String get() = get("homeSpotlightSub", "Notable releases playing right now")
    val homeAiTitle: String get() = get("homeAiTitle", "Koraka AI Assistant")
    val homeAiSub: String get() = get("homeAiSub", "Chat for songs, remixes, and tailored mixes")
    val homeGenreTitle: String get() = get("homeGenreTitle", "Browse by Genre")
    val homeGenreSub: String get() = get("homeGenreSub", "Tap any style to open tracks and artists")
    val actionPlay: String get() = get("actionPlay", "Play")
    val actionPlayAll: String get() = get("actionPlayAll", "Play All")
    val actionShuffle: String get() = get("actionShuffle", "Shuffle")
    val actionLyrics: String get() = get("actionLyrics", "Lyrics")
    val actionVideo: String get() = get("actionVideo", "Video")
    val actionTimer: String get() = get("actionTimer", "Timer")
    val actionQueue: String get() = get("actionQueue", "Queue")
    val actionStudio: String get() = get("actionStudio", "Studio")
    val actionFollow: String get() = get("actionFollow", "Follow")
    val actionFollowing: String get() = get("actionFollowing", "Following")
    val actionUnfollow: String get() = get("actionUnfollow", "Unfollow")
    val actionTranslate: String get() = get("actionTranslate", "Translate")
    val actionSearch: String get() = get("actionSearch", "Search songs, artists, or albums")
    val actionBack: String get() = get("actionBack", "Back")
    val actionSkip: String get() = get("actionSkip", "Skip")
    val actionNext: String get() = get("actionNext", "Continue")
    val actionStart: String get() = get("actionStart", "Get Started")
    val actionSave: String get() = get("actionSave", "Save")
    val actionCancel: String get() = get("actionCancel", "Cancel")
    val actionCreate: String get() = get("actionCreate", "Create")
    val actionClear: String get() = get("actionClear", "Clear")
    val actionShare: String get() = get("actionShare", "Share")
    val actionRetry: String get() = get("actionRetry", "Retry")
    val actionClose: String get() = get("actionClose", "Close")
    val actionDone: String get() = get("actionDone", "Done")
    val actionRefresh: String get() = get("actionRefresh", "Refresh")
    val songsUnit: String get() = get("songsUnit", "songs")
    val albumsUnit: String get() = get("albumsUnit", "albums")
    val searchSongs: String get() = get("searchSongs", "Songs")
    val searchAlbums: String get() = get("searchAlbums", "Albums")
    val searchArtists: String get() = get("searchArtists", "Artists")
    val searchRecent: String get() = get("searchRecent", "Recent Searches")
    val searchExploreGenre: String get() = get("searchExploreGenre", "Genres & Collections")
    val searchExploreGenreSub: String get() = get("searchExploreGenreSub", "Tap a category to explore curated tracks and artists")
    val searchAiTitle: String get() = get("searchAiTitle", "Describe a mood with Koraka AI")
    val searchAiSub: String get() = get("searchAiSub", "Ask for songs, remixes, or late-night soundtracks")
    val libTitle: String get() = get("libTitle", "Library")
    val libLiked: String get() = get("libLiked", "Liked")
    val libLikedSongs: String get() = get("libLikedSongs", "Liked Songs")
    val libPlaylists: String get() = get("libPlaylists", "Playlists")
    val libLocal: String get() = get("libLocal", "Device")
    val libHistory: String get() = get("libHistory", "History")
    val libArtists: String get() = get("libArtists", "Artists")
    val libStats: String get() = get("libStats", "Overview")
    val libNewPlaylist: String get() = get("libNewPlaylist", "New Playlist")
    val libImportLocal: String get() = get("libImportLocal", "Import Audio")
    val libSortAz: String get() = get("libSortAz", "Sort: A-Z")
    val libSortRecent: String get() = get("libSortRecent", "Sort: Recent")
    val libPlaylistDescHint: String get() = get("libPlaylistDescHint", "Description (optional)")
    val libPlaylistNameHint: String get() = get("libPlaylistNameHint", "Playlist name")
    val libEmptyLiked: String get() = get("libEmptyLiked", "No liked songs yet. Tap the heart icon on any track.")
    val libEmptyPlaylists: String get() = get("libEmptyPlaylists", "No playlists yet. Create one to organize your favorite tracks.")
    val libEmptyLocal: String get() = get("libEmptyLocal", "No local audio files imported yet.")
    val libEmptyHistory: String get() = get("libEmptyHistory", "Your listening history is still empty.")
    val libEmptyArtists: String get() = get("libEmptyArtists", "Not following any artists yet.")
    val libAddToPlaylistTitle: String get() = get("libAddToPlaylistTitle", "Add to Playlist")
    val libNewPlaylistPlaceholder: String get() = get("libNewPlaylistPlaceholder", "New playlist...")
    val libNoPlaylistSheetNote: String get() = get("libNoPlaylistSheetNote", "No playlists yet. Create one above, then tap to add this song.")
    val friendsTitle: String get() = get("friendsTitle", "Friends & Chat")
    val friendsSubtitle: String get() = get("friendsSubtitle", "Real-time messaging and music sharing")
    val friendsYourIdLabel: String get() = get("friendsYourIdLabel", "Your Koraka ID")
    val friendsCopiedId: String get() = get("friendsCopiedId", "Koraka ID copied")
    val friendsAddBtn: String get() = get("friendsAddBtn", "Add Friend")
    val friendsAddTitle: String get() = get("friendsAddTitle", "Find Friends")
    val friendsSearchHint: String get() = get("friendsSearchHint", "Search Koraka ID (e.g. KR-2) or name...")
    val friendsSearchPrompt: String get() = get("friendsSearchPrompt", "Enter a Koraka ID like KR-2 or a friend's name to connect.")
    val friendsSearchEmpty: String get() = get("friendsSearchEmpty", "No matching Koraka account found.")
    val friendsEmptyTitle: String get() = get("friendsEmptyTitle", "No friends added yet")
    val friendsEmptySub: String get() = get("friendsEmptySub", "Tap Add Friend to find listeners by Koraka ID or name and start chatting.")
    val friendsRemove: String get() = get("friendsRemove", "Remove")
    val friendsRemoveTitle: String get() = get("friendsRemoveTitle", "Remove Friend")
    val friendsRemoveConfirm: String get() = get("friendsRemoveConfirm", "Remove this friend from your list?")
    val friendsOnline: String get() = get("friendsOnline", "Online")
    val friendsOffline: String get() = get("friendsOffline", "Offline")
    val friendsTyping: String get() = get("friendsTyping", "Typing...")
    val friendsLastSeen: String get() = get("friendsLastSeen", "Last active")
    val friendsMsgPlaceholder: String get() = get("friendsMsgPlaceholder", "Write a message...")
    val friendsSharePlaying: String get() = get("friendsSharePlaying", "Send current track")
    val friendsTapToPlay: String get() = get("friendsTapToPlay", "Tap to play track")
    val friendsAddedLabel: String get() = get("friendsAddedLabel", "Friend")
    val friendsNewIncoming: String get() = get("friendsNewIncoming", "New chat")
    val friendsStartChatHint: String get() = get("friendsStartChatHint", "Say hello and share music together.")
    val aiTitle: String get() = get("aiTitle", "Koraka AI")
    val aiSubtitle: String get() = get("aiSubtitle", "Music Companion")
    val aiEmptyTitle: String get() = get("aiEmptyTitle", "Ask anything about music")
    val aiEmptySub: String get() = get("aiEmptySub", "Describe a feeling, occasion, tempo, or genre. Koraka AI picks at least 5 real songs ready to play or remix.")
    val aiStarter1: String get() = get("aiStarter1", "Recommend heartbreak songs for a rainy midnight drive")
    val aiStarter2: String get() = get("aiStarter2", "Acoustic indie tracks for calm morning coffee")
    val aiStarter3: String get() = get("aiStarter3", "High-energy electronic remixes for running")
    val aiStarter4: String get() = get("aiStarter4", "Smooth late-night R&B and neo-soul songs")
    val aiPlaceholder: String get() = get("aiPlaceholder", "Ask for songs, vibes, or remixes...")
    val aiThinking: String get() = get("aiThinking", "Selecting tracks...")
    val aiPlayBtn: String get() = get("aiPlayBtn", "Play")
    val aiRemixBtn: String get() = get("aiRemixBtn", "Remix")
    val aiAddPlaylistBtn: String get() = get("aiAddPlaylistBtn", "+ Playlist")
    val aiNewChat: String get() = get("aiNewChat", "New chat")
    val artistAbout: String get() = get("artistAbout", "About")
    val artistVerified: String get() = get("artistVerified", "Verified Artist")
    val artistFollowers: String get() = get("artistFollowers", "followers")
    val artistAlbums: String get() = get("artistAlbums", "Albums & Singles")
    val artistTopSongs: String get() = get("artistTopSongs", "Top Tracks")
    val artistHighlights: String get() = get("artistHighlights", "Highlights")
    val playerNowPlaying: String get() = get("playerNowPlaying", "Now Playing")
    val playerLyrics: String get() = get("playerLyrics", "Lyrics")
    val playerVideoLyrics: String get() = get("playerVideoLyrics", "Video & Lyrics")
    val playerSwipeHint: String get() = get("playerSwipeHint", "Swipe left or right to skip")
    val playerYtUnavailable: String get() = get("playerYtUnavailable", "Video embedding restricted here")
    val playerFallbackAudio: String get() = get("playerFallbackAudio", "Play Audio")
    val playerOpenYtMusic: String get() = get("playerOpenYtMusic", "Open in YouTube Music")
    val playerTrackInfo: String get() = get("playerTrackInfo", "Track Info")
    val playerQueueTitle: String get() = get("playerQueueTitle", "Playback Queue")
    val playerSleepTimer: String get() = get("playerSleepTimer", "Sleep Timer")
    val playerSleepOff: String get() = get("playerSleepOff", "Off")
    val settingsTitle: String get() = get("settingsTitle", "Settings")
    val settingsProfileSignIn: String get() = get("settingsProfileSignIn", "Sign in with Google")
    val settingsProfileSignInSub: String get() = get("settingsProfileSignInSub", "Sync likes, playlists, friends, and Koraka ID")
    val settingsConnected: String get() = get("settingsConnected", "Connected")
    val settingsNotSignedIn: String get() = get("settingsNotSignedIn", "Not signed in")
    val settingsAccount: String get() = get("settingsAccount", "Account & Google")
    val settingsChangePhoto: String get() = get("settingsChangePhoto", "Change Photo")
    val settingsResetPhoto: String get() = get("settingsResetPhoto", "Use Google Photo")
    val settingsPhotoUpdated: String get() = get("settingsPhotoUpdated", "Profile photo updated")
    val settingsPhotoReset: String get() = get("settingsPhotoReset", "Profile photo restored")
    val settingsAudio: String get() = get("settingsAudio", "Audio & Playback")
    val settingsLyrics: String get() = get("settingsLyrics", "Lyrics & Translation")
    val settingsDisplay: String get() = get("settingsDisplay", "Appearance & Theme")
    val settingsLanguage: String get() = get("settingsLanguage", "Language & Country")
    val settingsCatalog: String get() = get("settingsCatalog", "Catalog & Region")
    val settingsTimer: String get() = get("settingsTimer", "Sleep Timer, Haptics & Alerts")
    val settingsNotif: String get() = get("settingsNotif", "Notifications")
    val settingsNotifSub: String get() = get("settingsNotifSub", "Friend messages, shared tracks, & update alerts")
    val settingsNotifEnabled: String get() = get("settingsNotifEnabled", "Notifications active for friend messages & updates")
    val settingsNotifDisabled: String get() = get("settingsNotifDisabled", "Notifications are currently disabled")
    val settingsNotifAllowBtn: String get() = get("settingsNotifAllowBtn", "Allow Notifications")
    val settingsNotifOpenSettings: String get() = get("settingsNotifOpenSettings", "Notification Settings")
    val notifFriendAddedBody: String get() = get("notifFriendAddedBody", "added to your Friends list")
    val notifNewMessageFallback: String get() = get("notifNewMessageFallback", "Sent you a new message")
    val notifUpdateBody: String get() = get("notifUpdateBody", "New Koraka release is ready to download")
    val settingsStorage: String get() = get("settingsStorage", "Storage & Privacy")
    val settingsUpdates: String get() = get("settingsUpdates", "GitHub Updates")
    val settingsUpdatesSub: String get() = get("settingsUpdatesSub", "Owner-only release repository & APK checks")
    val settingsUpdatesOwnerLocked: String get() = get("settingsUpdatesOwnerLocked", "Restricted to verified owner KR-1")
    val settingsAbout: String get() = get("settingsAbout", "About & Legal")
    val settingsLanguageSearch: String get() = get("settingsLanguageSearch", "Search language or country...")
    val themeDark: String get() = get("themeDark", "Dark")
    val themeLight: String get() = get("themeLight", "Light")
    val themeSystem: String get() = get("themeSystem", "Auto")
    val surfaceGlass: String get() = get("surfaceGlass", "Liquid Glass")
    val surfaceNormal: String get() = get("surfaceNormal", "Normal")
    val surfaceDefault: String get() = get("surfaceDefault", "Default")
    val onboardingTagline: String get() = get("onboardingTagline", "Music is your way.")
    val onboardingSub: String get() = get("onboardingSub", "Discover favorites, follow synced lyrics, chat with friends, and craft music posters.")
    val onboardingLangTitle: String get() = get("onboardingLangTitle", "Choose Your Language")
    val onboardingLangSub: String get() = get("onboardingLangSub", "The whole interface adapts immediately to your language.")
    val onboardingLookTitle: String get() = get("onboardingLookTitle", "Style Your Look")
    val onboardingLookSub: String get() = get("onboardingLookSub", "Pick dark, light, or liquid glass surfaces.")
    val onboardingGoogleTitle: String get() = get("onboardingGoogleTitle", "Sign In to Koraka")
    val onboardingGoogleSub: String get() = get("onboardingGoogleSub", "Connect your Google account for your Koraka ID, cloud playlists, and chat.")
    val onboardingGoogleBtn: String get() = get("onboardingGoogleBtn", "Continue with Google")
    val onboardingSkipHome: String get() = get("onboardingSkipHome", "Enter Koraka")
    val studioTitle: String get() = get("studioTitle", "Poster Studio")
    val studioCardsSubtitle: String get() = get("studioCardsSubtitle", "Drag & adjust 3D cards")
    val studioUploadPhoto: String get() = get("studioUploadPhoto", "Background")
    val studioReplacePhoto: String get() = get("studioReplacePhoto", "Change BG")
    val studioPickSong: String get() = get("studioPickSong", "Songs")
    val studioPickLyric: String get() = get("studioPickLyric", "Lyric")
    val studioEditLyric: String get() = get("studioEditLyric", "Edit Lyric")
    val studioLayerFront: String get() = get("studioLayerFront", "In Front")
    val studioLayerBack: String get() = get("studioLayerBack", "Behind")
    val studioLayerSplit: String get() = get("studioLayerSplit", "Split")
    val studioTabStyle: String get() = get("studioTabStyle", "Style")
    val studioTabTransform: String get() = get("studioTabTransform", "3D & Pos")
    val studioTabLayer: String get() = get("studioTabLayer", "Layer")
    val studioTabMotion: String get() = get("studioTabMotion", "Motion")
    val studioTabColor: String get() = get("studioTabColor", "Color")
    val studioSubjectCutoutReady: String get() = get("studioSubjectCutoutReady", "Subject cutout ready")
    val studioSubjectCutoutHint: String get() = get("studioSubjectCutoutHint", "Pick a photo with a person or subject to place cards behind")
    val onboardingGoogleWebBtn: String get() = get("onboardingGoogleWebBtn", "Google Browser Sign-In (No SHA-1)")
    val onboardingConnecting: String get() = get("onboardingConnecting", "Connecting...")
    val onboardingChipLyrics: String get() = get("onboardingChipLyrics", "Synced Lyrics")
    val onboardingChipSocial: String get() = get("onboardingChipSocial", "Friends & Chat")
    val onboardingChipStudio: String get() = get("onboardingChipStudio", "Poster Studio")
    val onboardingBadgeLanguage: String get() = get("onboardingBadgeLanguage", "LANGUAGE")
    val onboardingBadgeLook: String get() = get("onboardingBadgeLook", "APPEARANCE")
    val onboardingPreviewTitle: String get() = get("onboardingPreviewTitle", "Koraka Preview")
    val onboardingThemeLabel: String get() = get("onboardingThemeLabel", "Theme Mode")
    val onboardingSurfaceLabel: String get() = get("onboardingSurfaceLabel", "Surface Style")
    val onboardingAccentLabel: String get() = get("onboardingAccentLabel", "Accent Color")
    val onboardingPrivacyLink: String get() = get("onboardingPrivacyLink", "Privacy Policy")
    val onboardingTermsLink: String get() = get("onboardingTermsLink", "Terms of Service")
    val timeJustNow: String get() = get("timeJustNow", "Just now")
    val timeMinutesAgoFmt: String get() = get("timeMinutesAgoFmt", "%dm ago")
    val timeHoursAgoFmt: String get() = get("timeHoursAgoFmt", "%dh ago")
    val storyTitleCreate: String get() = get("storyTitleCreate", "Create 24h Story")
    val storyTextPlaceholder: String get() = get("storyTextPlaceholder", "Write a caption, lyric, or mood...")
    val storyPickPhoto: String get() = get("storyPickPhoto", "Photo")
    val storyPickVideo: String get() = get("storyPickVideo", "Video")
    val storyRemoveMedia: String get() = get("storyRemoveMedia", "Remove")
    val storyAttachTrack: String get() = get("storyAttachTrack", "Include Now Playing track")
    val storyPublish: String get() = get("storyPublish", "Post Story")
    val storyDeleteTitle: String get() = get("storyDeleteTitle", "Delete Story?")
    val storyDeleteConfirm: String get() = get("storyDeleteConfirm", "This story will be deleted permanently and no longer visible.")
    val storyDeleteBtn: String get() = get("storyDeleteBtn", "Delete")
    val storyViewersTitle: String get() = get("storyViewersTitle", "Viewed by")
    val storyNoViewersYet: String get() = get("storyNoViewersYet", "No viewers yet")
    val storyReplyPlaceholder: String get() = get("storyReplyPlaceholder", "Send a reply...")
    val storyPublishedNotice: String get() = get("storyPublishedNotice", "Story posted for 24h!")
    val storyReplySentNotice: String get() = get("storyReplySentNotice", "Reply sent")
    val storyYourStoryLabel: String get() = get("storyYourStoryLabel", "Your Story")
    val storyViewCountFmt: String get() = get("storyViewCountFmt", "%d views")
    val streakDailyTitleFmt: String get() = get("streakDailyTitleFmt", "Your streak is %d days")
    val streakDailySub: String get() = get("streakDailySub", "Listen daily to evolve your flame gradient")
    val streakFriendTitleFmt: String get() = get("streakFriendTitleFmt", "Chat streak: %d days")
    val streakFriendSub: String get() = get("streakFriendSub", "Send a message or song daily with %s")
    val streakGuideTitle: String get() = get("streakGuideTitle", "Flame Tiers")
    val homePopularSubtitle: String get() = get("homePopularSubtitle", "Trending & full tracks ready to play")
    val searchHeroTitle: String get() = get("searchHeroTitle", "Search")
    val searchHeroSubtitle: String get() = get("searchHeroSubtitle", "Find songs, artists, albums, or trending hits")
    val searchTrendingNow: String get() = get("searchTrendingNow", "Trending Now")
    val searchResultsTopNote: String get() = get("searchResultsTopNote", "Sorted by popularity")
    val providerSheetTitle: String get() = get("providerSheetTitle", "Audio & Video Source")
    val providerSheetSub: String get() = get("providerSheetSub", "Switch source directly if playback stalls or fails.")
    val providerYtFullTitle: String get() = get("providerYtFullTitle", "YouTube Full (In-App)")
    val providerYtFullSub: String get() = get("providerYtFullSub", "Full duration · Keeps running when minimized")
    val providerMirrorTitle: String get() = get("providerMirrorTitle", "Full Audio Mirror")
    val providerMirrorSub: String get() = get("providerMirrorSub", "Full-duration audio stream without video")
    val providerDirectTitle: String get() = get("providerDirectTitle", "Audius / Preview Audio")
    val providerDirectSub: String get() = get("providerDirectSub", "Direct catalog audio stream")
    val providerYtMusicTitle: String get() = get("providerYtMusicTitle", "Open in YouTube Music")
    val providerYtMusicSub: String get() = get("providerYtMusicSub", "Continue in the official YouTube Music app")
    val providerTryAltYt: String get() = get("providerTryAltYt", "Try Another YouTube Video")
    val artistBiographyLoading: String get() = get("artistBiographyLoading", "Loading biography...")
    val friendsIdShareHint: String get() = get("friendsIdShareHint", "Share this ID with friends")
    val friendsIdLoading: String get() = get("friendsIdLoading", "Loading Koraka ID...")
    val friendsRequestsTitle: String get() = get("friendsRequestsTitle", "Friend Requests")
    val friendsChatsTitle: String get() = get("friendsChatsTitle", "Chats")
    val friendsSuggestedTitle: String get() = get("friendsSuggestedTitle", "Koraka Listeners")
    val friendsFindSub: String get() = get("friendsFindSub", "Search instantly by Koraka ID or name")
    val friendsAccept: String get() = get("friendsAccept", "Accept")
    val friendsDecline: String get() = get("friendsDecline", "Decline")
    val friendsChatNow: String get() = get("friendsChatNow", "Chat")
    val friendsRequested: String get() = get("friendsRequested", "Sent")
    val settingsGoogleWebFallbackBtn: String get() = get("settingsGoogleWebFallbackBtn", "Sign in via Google Browser (No SHA-1)")
    val homeFocusTitle: String get() = get("homeFocusTitle", "Focus & Study Mode")
    val homeFocusSub: String get() = get("homeFocusSub", "Pomodoro timer while listening to music")
    val homeFocusRemainingFmt: String get() = get("homeFocusRemainingFmt", "%dm remaining")
    val homeTopAlbumsTitle: String get() = get("homeTopAlbumsTitle", "Featured Albums & Releases")
    val homeTopAlbumsSub: String get() = get("homeTopAlbumsSub", "Curated albums from popular artists")
}
private val englishStrings = KorakaStrings(emptyMap(), "en")
private val indonesianStrings = KorakaStrings(
    mapOf(
        "navHome" to "Beranda",
        "navSearch" to "Cari",
        "navFriends" to "Teman",
        "navExplore" to "Jelajah",
        "navLibrary" to "Koleksi",
        "navAccount" to "Setelan",
        "greetMorning" to "Selamat pagi",
        "greetAfternoon" to "Selamat siang",
        "greetEvening" to "Selamat sore",
        "greetNight" to "Selamat malam",
        "homePopular" to "Populer",
        "homeFullAudioSub" to "Lagu audio penuh siap diputar",
        "homeRecent" to "Baru Diputar",
        "homeRegional" to "Hits",
        "homeArtists" to "Artis Populer",
        "homeGlobal" to "Tangga Global",
        "homeTopTenSub" to "10 besar dunia saat ini",
        "homeMoods" to "Suasana & Genre",
        "homeSpotlight" to "Sorotan",
        "homeSpotlightSub" to "Rilisan pilihan yang sedang menonjol",
        "homeAiTitle" to "Asisten Musik AI",
        "homeAiSub" to "Ngobrol cari lagu, remix, dan rekomendasi pribadi",
        "homeGenreTitle" to "Jelajahi Genre",
        "homeGenreSub" to "Ketuk kategori untuk membuka lagu dan artis",
        "actionPlay" to "Putar",
        "actionPlayAll" to "Putar Semua",
        "actionShuffle" to "Acak",
        "actionLyrics" to "Lirik",
        "actionVideo" to "Video",
        "actionTimer" to "Timer",
        "actionQueue" to "Antrean",
        "actionStudio" to "Studio",
        "actionFollow" to "Ikuti",
        "actionFollowing" to "Mengikuti",
        "actionUnfollow" to "Berhenti",
        "actionTranslate" to "Terjemah",
        "actionSearch" to "Cari lagu, artis, atau album",
        "actionBack" to "Kembali",
        "actionSkip" to "Lewati",
        "actionNext" to "Lanjut",
        "actionStart" to "Mulai Sekarang",
        "actionSave" to "Simpan",
        "actionCancel" to "Batal",
        "actionCreate" to "Buat",
        "actionClear" to "Bersihkan",
        "actionShare" to "Bagikan",
        "actionRetry" to "Coba Lagi",
        "actionClose" to "Tutup",
        "actionDone" to "Selesai",
        "actionRefresh" to "Segarkan",
        "songsUnit" to "lagu",
        "albumsUnit" to "album",
        "searchSongs" to "Lagu",
        "searchAlbums" to "Album",
        "searchArtists" to "Artis",
        "searchRecent" to "Pencarian Terakhir",
        "searchExploreGenre" to "Genre & Koleksi",
        "searchExploreGenreSub" to "Ketuk genre untuk melihat lagu dan artis pilihan",
        "searchAiTitle" to "Cari musik lewat obrolan AI",
        "searchAiSub" to "Minta lagu, remix, atau playlist sesuai suasana hatimu",
        "libTitle" to "Koleksi",
        "libLiked" to "Suka",
        "libLikedSongs" to "Lagu Disukai",
        "libPlaylists" to "Playlist",
        "libLocal" to "File HP",
        "libHistory" to "Riwayat",
        "libArtists" to "Artis",
        "libStats" to "Ringkasan",
        "libNewPlaylist" to "Playlist Baru",
        "libImportLocal" to "Impor Audio",
        "libSortAz" to "Urut: A-Z",
        "libSortRecent" to "Urut: Terbaru",
        "libPlaylistDescHint" to "Deskripsi (opsional)",
        "libPlaylistNameHint" to "Nama playlist",
        "libEmptyLiked" to "Belum ada lagu disukai. Ketuk ikon hati pada lagu mana pun.",
        "libEmptyPlaylists" to "Belum ada playlist. Buat playlist untuk merapikan lagu favoritmu.",
        "libEmptyLocal" to "Belum ada file audio lokal yang diimpor.",
        "libEmptyHistory" to "Riwayat putar masih kosong.",
        "libEmptyArtists" to "Belum ada artis yang diikuti.",
        "libAddToPlaylistTitle" to "Tambah ke Playlist",
        "libNewPlaylistPlaceholder" to "Playlist baru...",
        "libNoPlaylistSheetNote" to "Belum ada playlist. Buat di atas lalu ketuk untuk menambahkan lagu.",
        "friendsTitle" to "Teman & Obrolan",
        "friendsSubtitle" to "Chat real-time dan berbagi lagu",
        "friendsYourIdLabel" to "ID Koraka Kamu",
        "friendsCopiedId" to "ID Koraka disalin",
        "friendsAddBtn" to "Tambah Teman",
        "friendsAddTitle" to "Cari Teman",
        "friendsSearchHint" to "Cari ID Koraka (misal KR-2) atau nama...",
        "friendsSearchPrompt" to "Masukkan ID seperti KR-2 atau nama teman untuk terhubung.",
        "friendsSearchEmpty" to "Pengguna Koraka tidak ditemukan.",
        "friendsEmptyTitle" to "Belum ada teman",
        "friendsEmptySub" to "Ketuk Tambah Teman untuk mencari lewat ID Koraka atau nama lalu mulai chat.",
        "friendsRemove" to "Hapus",
        "friendsRemoveTitle" to "Hapus Teman",
        "friendsRemoveConfirm" to "Hapus teman ini dari daftar?",
        "friendsOnline" to "Online",
        "friendsOffline" to "Offline",
        "friendsTyping" to "Mengetik...",
        "friendsLastSeen" to "Terakhir aktif",
        "friendsMsgPlaceholder" to "Tulis pesan...",
        "friendsSharePlaying" to "Kirim lagu yang diputar",
        "friendsTapToPlay" to "Ketuk untuk putar lagu",
        "friendsAddedLabel" to "Teman",
        "friendsNewIncoming" to "Pesan baru",
        "friendsStartChatHint" to "Sapa temanmu dan bagikan lagu favorit.",
        "aiTitle" to "Koraka AI",
        "aiSubtitle" to "Asisten Musik",
        "aiEmptyTitle" to "Tanya apa saja soal musik",
        "aiEmptySub" to "Ceritakan perasaan, suasana, atau genre. AI akan merespons dan memilihkan minimal 5 lagu siap putar atau remix.",
        "aiStarter1" to "Lagu yang enak didengar pas galau malam-malam apa ya?",
        "aiStarter2" to "Rekomendasi lagu indie akustik buat nemenin ngopi pagi",
        "aiStarter3" to "Lagu remix elektronik yang enak buat lari atau workout",
        "aiStarter4" to "Pilihan lagu R&B santai sebelum tidur",
        "aiPlaceholder" to "Tanya lagu, suasana, atau versi remix...",
        "aiThinking" to "Memilih lagu...",
        "aiPlayBtn" to "Putar",
        "aiRemixBtn" to "Remix",
        "aiAddPlaylistBtn" to "+ Playlist",
        "aiNewChat" to "Chat baru",
        "artistAbout" to "Tentang",
        "artistVerified" to "Artis Terverifikasi",
        "artistFollowers" to "pengikut",
        "artistAlbums" to "Album & Single",
        "artistTopSongs" to "Lagu Teratas",
        "artistHighlights" to "Sorotan",
        "playerNowPlaying" to "Diputar",
        "playerLyrics" to "Lirik",
        "playerVideoLyrics" to "Video & Lirik",
        "playerSwipeHint" to "Geser kiri/kanan untuk ganti lagu",
        "playerYtUnavailable" to "Video dibatasi untuk pemutaran di sini",
        "playerFallbackAudio" to "Putar Audio",
        "playerOpenYtMusic" to "Buka di YouTube Music",
        "playerTrackInfo" to "Info & Detail Lagu",
        "playerQueueTitle" to "Antrean Putar",
        "playerSleepTimer" to "Timer Tidur",
        "playerSleepOff" to "Nonaktif",
        "settingsTitle" to "Setelan",
        "settingsProfileSignIn" to "Masuk ke Akun Google",
        "settingsProfileSignInSub" to "Sinkronisasi favorit, playlist, teman & ID Koraka",
        "settingsConnected" to "Terhubung",
        "settingsNotSignedIn" to "Belum masuk",
        "settingsAccount" to "Akun & Google",
        "settingsChangePhoto" to "Ganti Foto",
        "settingsResetPhoto" to "Foto Google",
        "settingsPhotoUpdated" to "Foto profil diperbarui",
        "settingsPhotoReset" to "Foto dikembalikan ke Google",
        "settingsAudio" to "Audio & Pemutaran",
        "settingsLyrics" to "Lirik & Terjemahan",
        "settingsDisplay" to "Tampilan & Tema",
        "settingsLanguage" to "Bahasa & Negara",
        "settingsCatalog" to "Katalog & Wilayah",
        "settingsTimer" to "Timer, Getar & Notifikasi",
        "settingsNotif" to "Notifikasi",
        "settingsNotifSub" to "Pesan teman, lagu yang dibagikan, & info pembaruan",
        "settingsNotifEnabled" to "Notifikasi aktif untuk pesan teman & pembaruan",
        "settingsNotifDisabled" to "Izin notifikasi belum aktif",
        "settingsNotifAllowBtn" to "Izinkan Notifikasi",
        "settingsNotifOpenSettings" to "Pengaturan HP",
        "notifFriendAddedBody" to "ditambahkan ke daftar Teman",
        "notifNewMessageFallback" to "Mengirim pesan baru",
        "notifUpdateBody" to "Pembaruan baru Koraka siap diunduh",
        "settingsStorage" to "Data & Privasi",
        "settingsUpdates" to "Pembaruan GitHub",
        "settingsUpdatesSub" to "Kelola rilis APK GitHub khusus pemilik KR-1",
        "settingsUpdatesOwnerLocked" to "Khusus pemilik terverifikasi KR-1",
        "settingsAbout" to "Tentang & Lisensi",
        "settingsLanguageSearch" to "Cari bahasa atau negara...",
        "themeDark" to "Gelap",
        "themeLight" to "Terang",
        "themeSystem" to "Otomatis",
        "surfaceGlass" to "Liquid Glass",
        "surfaceNormal" to "Normal",
        "surfaceDefault" to "Default",
        "onboardingTagline" to "Musik adalah caramu.",
        "onboardingSub" to "Temukan lagu favorit, ikuti lirik real-time, chat teman, dan buat poster musik.",
        "onboardingLangTitle" to "Pilih Bahasamu",
        "onboardingLangSub" to "Semua teks aplikasi langsung menyesuaikan bahasamu.",
        "onboardingLookTitle" to "Atur Tampilan",
        "onboardingLookSub" to "Pilih tema gelap, terang, atau kaca cair.",
        "onboardingGoogleTitle" to "Masuk ke Koraka",
        "onboardingGoogleSub" to "Hubungkan akun Google untuk mendapatkan ID Koraka, cloud playlist, dan chat teman.",
        "onboardingGoogleBtn" to "Lanjut dengan Google",
        "onboardingSkipHome" to "Masuk ke Koraka",
        "studioTitle" to "Poster Studio",
        "studioCardsSubtitle" to "Geser & atur kartu 3D",
        "studioUploadPhoto" to "Foto Latar",
        "studioReplacePhoto" to "Ganti Latar",
        "studioPickSong" to "Lagu",
        "studioPickLyric" to "Lirik",
        "studioEditLyric" to "Edit Lirik",
        "studioLayerFront" to "Di Depan",
        "studioLayerBack" to "Di Belakang",
        "studioLayerSplit" to "Split",
        "studioTabStyle" to "Gaya",
        "studioTabTransform" to "3D & Posisi",
        "studioTabLayer" to "Layer",
        "studioTabMotion" to "Gerak",
        "studioTabColor" to "Warna",
        "studioSubjectCutoutReady" to "Potongan subjek siap",
        "studioSubjectCutoutHint" to "Pilih foto dengan subjek agar kartu dapat berada di belakang",
        "onboardingGoogleWebBtn" to "Masuk Google via Browser (Tanpa SHA-1)",
        "onboardingConnecting" to "Menghubungkan...",
        "onboardingChipLyrics" to "Lirik Sinkron",
        "onboardingChipSocial" to "Teman & Chat",
        "onboardingChipStudio" to "Poster Studio",
        "onboardingBadgeLanguage" to "BAHASA",
        "onboardingBadgeLook" to "TAMPILAN",
        "onboardingPreviewTitle" to "Pratinjau Koraka",
        "onboardingThemeLabel" to "Mode Tema",
        "onboardingSurfaceLabel" to "Gaya Permukaan",
        "onboardingAccentLabel" to "Warna Aksen",
        "onboardingPrivacyLink" to "Kebijakan Privasi",
        "onboardingTermsLink" to "Ketentuan Layanan",
        "timeJustNow" to "Baru saja",
        "timeMinutesAgoFmt" to "%d menit lalu",
        "timeHoursAgoFmt" to "%d jam lalu",
        "storyTitleCreate" to "Buat Story 24 Jam",
        "storyTextPlaceholder" to "Tulis cerita, lirik, atau suasana...",
        "storyPickPhoto" to "Foto",
        "storyPickVideo" to "Video",
        "storyRemoveMedia" to "Hapus",
        "storyAttachTrack" to "Sertakan Lagu Diputar",
        "storyPublish" to "Posting Story",
        "storyDeleteTitle" to "Hapus Story?",
        "storyDeleteConfirm" to "Story ini akan dihapus permanen dan tidak lagi tampil.",
        "storyDeleteBtn" to "Hapus",
        "storyViewersTitle" to "Dilihat oleh",
        "storyNoViewersYet" to "Belum ada yang melihat",
        "storyReplyPlaceholder" to "Kirim balasan...",
        "storyPublishedNotice" to "Story tayang 24 jam!",
        "storyReplySentNotice" to "Balasan story terkirim",
        "storyYourStoryLabel" to "Story Kamu",
        "storyViewCountFmt" to "%d dilihat",
        "streakDailyTitleFmt" to "Streak-mu selama %d hari",
        "streakDailySub" to "Putar lagu setiap hari agar nyala apimu terus berevolusi",
        "streakFriendTitleFmt" to "Streak chat selama %d hari",
        "streakFriendSub" to "Sapa atau kirim lagu setiap hari bersama %s",
        "streakGuideTitle" to "Tingkatan Api Streak",
        "homePopularSubtitle" to "Lagu populer & trending siap diputar",
        "searchHeroTitle" to "Cari",
        "searchHeroSubtitle" to "Temukan lagu, artis, album, atau hits terpopuler",
        "searchTrendingNow" to "Lagi Trending",
        "searchResultsTopNote" to "Urutan terpopuler",
        "providerSheetTitle" to "Sumber Audio & Video",
        "providerSheetSub" to "Ganti sumber langsung jika pemutaran error atau lambat.",
        "providerYtFullTitle" to "YouTube Full (In-App)",
        "providerYtFullSub" to "Durasi penuh · Tetap jalan saat minimize",
        "providerMirrorTitle" to "Full Audio Mirror",
        "providerMirrorSub" to "Stream audio durasi penuh tanpa video",
        "providerDirectTitle" to "Audius / Preview Audio",
        "providerDirectSub" to "Putar audio langsung dari katalog",
        "providerYtMusicTitle" to "Buka di YouTube Music",
        "providerYtMusicSub" to "Lanjutkan di aplikasi resmi YouTube Music",
        "providerTryAltYt" to "Coba Kandidat Video YT Lain",
        "artistBiographyLoading" to "Memuat biografi artis...",
        "friendsIdShareHint" to "Bagikan ID ini ke teman",
        "friendsIdLoading" to "Memuat Koraka ID...",
        "friendsRequestsTitle" to "Permintaan Teman",
        "friendsChatsTitle" to "Obrolan",
        "friendsSuggestedTitle" to "Pengguna Koraka",
        "friendsFindSub" to "Cari instan lewat Koraka ID atau nama",
        "friendsAccept" to "Terima",
        "friendsDecline" to "Tolak",
        "friendsChatNow" to "Chat",
        "friendsRequested" to "Terkirim",
        "settingsGoogleWebFallbackBtn" to "Masuk Google Browser (Tanpa SHA-1)",
        "homeFocusTitle" to "Mode Fokus & Belajar",
        "homeFocusSub" to "Timer Pomodoro sambil dengar musik",
        "homeFocusRemainingFmt" to "Sisa %dm aktif",
        "homeTopAlbumsTitle" to "Album Pilihan & Rilis Artis",
        "homeTopAlbumsSub" to "Album terkurasi dari artis populer"
    ),
    "id"
)

fun korakaStringsFor(code: String): KorakaStrings = when (code.lowercase()) {
    "id" -> indonesianStrings
    "en" -> englishStrings
    "ja" -> KorakaStrings(mapOf(
        "navHome" to "ホーム",
        "navSearch" to "検索",
        "navFriends" to "友達",
        "navExplore" to "見つける",
        "navLibrary" to "ライブラリ",
        "navAccount" to "設定",
        "greetMorning" to "おはよう",
        "greetAfternoon" to "こんにちは",
        "greetEvening" to "こんばんは",
        "greetNight" to "おやすみ",
        "homePopular" to "人気",
        "homeRecent" to "最近の再生",
        "homeRegional" to "急上昇",
        "homeArtists" to "人気アーティスト",
        "homeGlobal" to "グローバル",
        "homeMoods" to "ムード・ジャンル",
        "homeSpotlight" to "注目",
        "homeAiTitle" to "Koraka AI アシスタント",
        "homeGenreTitle" to "ジャンルから探す",
        "actionPlay" to "再生",
        "actionPlayAll" to "すべて再生",
        "actionShuffle" to "シャッフル",
        "actionLyrics" to "歌詞",
        "actionVideo" to "動画",
        "actionTimer" to "タイマー",
        "actionQueue" to "キュー",
        "actionStudio" to "スタジオ",
        "actionFollow" to "フォロー",
        "actionFollowing" to "フォロー中",
        "actionUnfollow" to "解除",
        "actionTranslate" to "翻訳",
        "actionSearch" to "曲・アーティスト・アルバムを検索",
        "actionBack" to "戻る",
        "actionSkip" to "スキップ",
        "actionNext" to "次へ",
        "actionStart" to "はじめる",
        "actionSave" to "保存",
        "actionCancel" to "キャンセル",
        "actionCreate" to "作成",
        "actionClear" to "消去",
        "actionShare" to "共有",
        "actionRetry" to "再試行",
        "actionClose" to "閉じる",
        "actionDone" to "完了",
        "actionRefresh" to "更新",
        "songsUnit" to "曲",
        "albumsUnit" to "アルバム",
        "searchSongs" to "曲",
        "searchAlbums" to "アルバム",
        "searchArtists" to "アーティスト",
        "searchRecent" to "最近の検索",
        "searchExploreGenre" to "ジャンル・コレクション",
        "aiTitle" to "Koraka AI",
        "aiPlayBtn" to "再生",
        "aiRemixBtn" to "Remix",
        "aiAddPlaylistBtn" to "+ リスト",
        "aiNewChat" to "新しいチャット",
        "libTitle" to "ライブラリ",
        "libLiked" to "いいね",
        "libLikedSongs" to "いいねした曲",
        "libPlaylists" to "プレイリスト",
        "libLocal" to "端末",
        "libHistory" to "履歴",
        "libArtists" to "アーティスト",
        "libStats" to "統計",
        "libNewPlaylist" to "新規作成",
        "libImportLocal" to "読込",
        "friendsTitle" to "友達とチャット",
        "friendsAddBtn" to "友達追加",
        "friendsAddTitle" to "友達を探す",
        "friendsOnline" to "オンライン",
        "friendsOffline" to "オフライン",
        "friendsTyping" to "入力中...",
        "friendsMsgPlaceholder" to "メッセージを入力...",
        "friendsRemove" to "削除",
        "artistAbout" to "プロフィール",
        "artistFollowers" to "フォロワー",
        "artistAlbums" to "アルバム",
        "artistTopSongs" to "人気曲",
        "playerNowPlaying" to "再生中",
        "playerLyrics" to "歌詞",
        "playerFallbackAudio" to "オーディオ再生",
        "settingsTitle" to "設定",
        "settingsAccount" to "アカウント",
        "settingsAudio" to "オーディオ",
        "settingsLyrics" to "歌詞と翻訳",
        "settingsDisplay" to "表示とテーマ",
        "settingsLanguage" to "言語と国",
        "settingsCatalog" to "地域",
        "settingsTimer" to "タイマー",
        "settingsStorage" to "データ管理",
        "settingsUpdates" to "GitHub 更新",
        "settingsAbout" to "アプリ情報",
        "themeDark" to "ダーク",
        "themeLight" to "ライト",
        "themeSystem" to "自動",
        "onboardingTagline" to "音楽はあなたらしく。",
        "onboardingGoogleBtn" to "Googleで続行",
        "onboardingSkipHome" to "Korakaへ",
        "studioTitle" to "ポスタースタジオ",
        "studioUploadPhoto" to "背景写真",
        "studioPickSong" to "曲を選択"
    ), "ja")
    "ko" -> KorakaStrings(mapOf(
        "navHome" to "홈",
        "navSearch" to "검색",
        "navFriends" to "친구",
        "navExplore" to "탐색",
        "navLibrary" to "보관함",
        "navAccount" to "설정",
        "greetMorning" to "좋은 아침이에요",
        "greetAfternoon" to "안녕하세요",
        "greetEvening" to "좋은 저녁이에요",
        "greetNight" to "편안한 밤 되세요",
        "homePopular" to "인기",
        "homeRecent" to "최근 재생",
        "homeRegional" to "트렌드",
        "homeArtists" to "인기 아티스트",
        "homeGlobal" to "글로벌 차트",
        "homeMoods" to "무드 및 장르",
        "homeSpotlight" to "주목할 곡",
        "homeAiTitle" to "Koraka AI 음악 비서",
        "homeGenreTitle" to "장르별 탐색",
        "actionPlay" to "재생",
        "actionPlayAll" to "전체 재생",
        "actionShuffle" to "셔플",
        "actionLyrics" to "가사",
        "actionVideo" to "비디오",
        "actionTimer" to "타이머",
        "actionQueue" to "재생목록",
        "actionStudio" to "스튜디오",
        "actionFollow" to "팔로우",
        "actionFollowing" to "팔로잉",
        "actionUnfollow" to "취소",
        "actionTranslate" to "번역",
        "actionSearch" to "곡, 아티스트, 앨범 검색",
        "actionBack" to "뒤로",
        "actionSkip" to "건너뛰기",
        "actionNext" to "다음",
        "actionStart" to "시작하기",
        "actionSave" to "저장",
        "actionCancel" to "취소",
        "actionCreate" to "만들기",
        "actionClear" to "지우기",
        "actionShare" to "공유",
        "actionRetry" to "다시 시도",
        "actionClose" to "닫기",
        "actionDone" to "완료",
        "songsUnit" to "곡",
        "albumsUnit" to "앨범",
        "searchSongs" to "곡",
        "searchAlbums" to "앨범",
        "searchArtists" to "아티스트",
        "searchRecent" to "최근 검색",
        "aiPlayBtn" to "재생",
        "aiRemixBtn" to "리믹스",
        "aiAddPlaylistBtn" to "+ 플레이리스트",
        "aiNewChat" to "새 채팅",
        "libTitle" to "보관함",
        "libLiked" to "좋아요",
        "libLikedSongs" to "좋아요 표시한 곡",
        "libPlaylists" to "플레이리스트",
        "libLocal" to "기기",
        "libHistory" to "기록",
        "libArtists" to "아티스트",
        "libStats" to "요약",
        "friendsTitle" to "친구 & 채팅",
        "friendsAddBtn" to "친구 추가",
        "friendsAddTitle" to "친구 찾기",
        "friendsOnline" to "온라인",
        "friendsOffline" to "오프라인",
        "friendsTyping" to "입력 중...",
        "friendsMsgPlaceholder" to "메시지 입력...",
        "friendsRemove" to "삭제",
        "artistAbout" to "소개",
        "artistFollowers" to "팔로워",
        "artistAlbums" to "앨범 & 싱글",
        "artistTopSongs" to "인기 곡",
        "playerNowPlaying" to "재생 중",
        "playerLyrics" to "가사",
        "settingsTitle" to "설정",
        "settingsAccount" to "계정",
        "settingsAudio" to "오디오",
        "settingsLyrics" to "가사 & 번역",
        "settingsDisplay" to "화면 & 테마",
        "settingsLanguage" to "언어 & 국가",
        "settingsCatalog" to "지역",
        "settingsTimer" to "타이머",
        "settingsStorage" to "저장공간",
        "settingsUpdates" to "GitHub 업데이트",
        "settingsAbout" to "정보",
        "themeDark" to "다크",
        "themeLight" to "라이트",
        "themeSystem" to "자동",
        "onboardingTagline" to "음악은 당신만의 방식.",
        "onboardingGoogleBtn" to "Google로 계속",
        "onboardingSkipHome" to "Koraka 시작",
        "studioTitle" to "포스터 스튜디오",
        "studioUploadPhoto" to "배경 사진",
        "studioPickSong" to "노래 선택"
    ), "ko")
    "ms" -> indonesianStrings.withOverrides(
        "navHome" to "Utama",
        "navSearch" to "Cari",
        "navFriends" to "Rakan",
        "navExplore" to "Teroka",
        "navLibrary" to "Koleksi",
        "navAccount" to "Tetapan",
        "homePopular" to "Popular",
        "homeRecent" to "Baru Dimainkan",
        "homeRegional" to "Terkini",
        "homeArtists" to "Artis Popular",
        "homeGlobal" to "Carta Global",
        "actionFollow" to "Ikut",
        "actionFollowing" to "Mengikuti",
        "friendsTitle" to "Rakan & Sembang",
        "friendsAddBtn" to "Tambah Rakan",
        "onboardingTagline" to "Muzik adalah caramu.",
        "onboardingLangTitle" to "Pilih Bahasa"
    )
    "es" -> KorakaStrings(mapOf(
        "navHome" to "Inicio",
        "navSearch" to "Buscar",
        "navFriends" to "Amigos",
        "navExplore" to "Explorar",
        "navLibrary" to "Biblioteca",
        "navAccount" to "Ajustes",
        "greetMorning" to "Buenos días",
        "greetAfternoon" to "Buenas tardes",
        "greetEvening" to "Buenas noches",
        "greetNight" to "Buenas noches",
        "homePopular" to "Populares",
        "homeRecent" to "Recientes",
        "homeRegional" to "Tendencias",
        "homeArtists" to "Artistas",
        "homeGlobal" to "Éxitos Globales",
        "homeMoods" to "Ambiente y Géneros",
        "homeSpotlight" to "Destacados",
        "actionPlay" to "Reproducir",
        "actionPlayAll" to "Todo",
        "actionShuffle" to "Aleatorio",
        "actionLyrics" to "Letra",
        "actionFollow" to "Seguir",
        "actionFollowing" to "Siguiendo",
        "actionTranslate" to "Traducir",
        "actionSearch" to "Buscar canciones o artistas",
        "actionBack" to "Atrás",
        "actionSkip" to "Omitir",
        "actionNext" to "Siguiente",
        "actionSave" to "Guardar",
        "actionCancel" to "Cancelar",
        "actionCreate" to "Crear",
        "actionShare" to "Compartir",
        "friendsTitle" to "Amigos y Chat",
        "friendsAddBtn" to "Añadir Amigo",
        "friendsTyping" to "Escribiendo...",
        "libTitle" to "Biblioteca",
        "libLiked" to "Favoritas",
        "libPlaylists" to "Playlists",
        "libLocal" to "Local",
        "libHistory" to "Historial",
        "libArtists" to "Artistas",
        "settingsTitle" to "Ajustes",
        "settingsAccount" to "Cuenta",
        "settingsAudio" to "Audio",
        "settingsLyrics" to "Letra y Traducción",
        "settingsDisplay" to "Tema y Apariencia",
        "settingsLanguage" to "Idioma y País",
        "settingsUpdates" to "Actualizaciones GitHub",
        "themeDark" to "Oscuro",
        "themeLight" to "Claro",
        "themeSystem" to "Auto",
        "onboardingTagline" to "La música a tu manera.",
        "studioTitle" to "Estudio de Póster"
    ), "es")
    "fr" -> KorakaStrings(mapOf(
        "navHome" to "Accueil",
        "navSearch" to "Rechercher",
        "navFriends" to "Amis",
        "navExplore" to "Explorer",
        "navLibrary" to "Bibliothèque",
        "navAccount" to "Réglages",
        "greetMorning" to "Bonjour",
        "greetAfternoon" to "Bon après-midi",
        "greetEvening" to "Bonsoir",
        "greetNight" to "Bonne nuit",
        "homePopular" to "Populaires",
        "homeRecent" to "Récents",
        "homeArtists" to "Artistes",
        "homeGlobal" to "Top Mondial",
        "actionPlay" to "Lire",
        "actionPlayAll" to "Tout lire",
        "actionShuffle" to "Aléatoire",
        "actionLyrics" to "Paroles",
        "actionFollow" to "Suivre",
        "actionFollowing" to "Abonné",
        "actionTranslate" to "Traduire",
        "actionSearch" to "Rechercher titres ou artistes",
        "actionBack" to "Retour",
        "actionSave" to "Enregistrer",
        "actionCancel" to "Annuler",
        "friendsTitle" to "Amis et Chat",
        "friendsAddBtn" to "Ajouter",
        "friendsTyping" to "Écrit...",
        "libTitle" to "Bibliothèque",
        "libLiked" to "Aimés",
        "libPlaylists" to "Playlists",
        "libLocal" to "Appareil",
        "libHistory" to "Historique",
        "libArtists" to "Artistes",
        "settingsTitle" to "Réglages",
        "settingsAccount" to "Compte",
        "settingsDisplay" to "Apparence",
        "settingsLanguage" to "Langue et Pays",
        "themeDark" to "Sombre",
        "themeLight" to "Clair",
        "themeSystem" to "Auto",
        "onboardingTagline" to "La musique à votre façon."
    ), "fr")
    "de" -> KorakaStrings(mapOf(
        "navHome" to "Start",
        "navSearch" to "Suche",
        "navFriends" to "Freunde",
        "navExplore" to "Entdecken",
        "navLibrary" to "Bibliothek",
        "navAccount" to "Einstell.",
        "greetMorning" to "Guten Morgen",
        "greetAfternoon" to "Guten Tag",
        "greetEvening" to "Guten Abend",
        "greetNight" to "Gute Nacht",
        "homePopular" to "Beliebt",
        "homeRecent" to "Zuletzt gespielt",
        "homeArtists" to "Künstler",
        "homeGlobal" to "Global Charts",
        "actionPlay" to "Abspielen",
        "actionPlayAll" to "Alle",
        "actionShuffle" to "Zufällig",
        "actionLyrics" to "Songtext",
        "actionFollow" to "Folgen",
        "actionFollowing" to "Gefolgt",
        "actionTranslate" to "Übersetzen",
        "actionSearch" to "Songs, Künstler oder Alben suchen",
        "actionBack" to "Zurück",
        "actionSave" to "Speichern",
        "actionCancel" to "Abbrechen",
        "friendsTitle" to "Freunde & Chat",
        "friendsAddBtn" to "Hinzufügen",
        "friendsTyping" to "Schreibt...",
        "libTitle" to "Bibliothek",
        "libLiked" to "Favoriten",
        "libPlaylists" to "Playlists",
        "libLocal" to "Gerät",
        "libHistory" to "Verlauf",
        "libArtists" to "Künstler",
        "settingsTitle" to "Einstellungen",
        "settingsDisplay" to "Darstellung",
        "settingsLanguage" to "Sprache & Land",
        "themeDark" to "Dunkel",
        "themeLight" to "Hell",
        "themeSystem" to "Auto",
        "onboardingTagline" to "Musik ist dein Weg."
    ), "de")
    "zh", "zh-tw" -> KorakaStrings(mapOf(
        "navHome" to "首页",
        "navSearch" to "搜索",
        "navFriends" to "好友",
        "navExplore" to "发现",
        "navLibrary" to "音乐库",
        "navAccount" to "设置",
        "greetMorning" to "早上好",
        "greetAfternoon" to "下午好",
        "greetEvening" to "晚上好",
        "greetNight" to "晚安",
        "homePopular" to "热门",
        "homeRecent" to "最近播放",
        "homeArtists" to "热门歌手",
        "homeGlobal" to "全球榜单",
        "homeMoods" to "心情与流派",
        "actionPlay" to "播放",
        "actionPlayAll" to "全部播放",
        "actionShuffle" to "随机",
        "actionLyrics" to "歌词",
        "actionFollow" to "关注",
        "actionFollowing" to "已关注",
        "actionTranslate" to "翻译",
        "actionSearch" to "搜索歌曲、歌手或专辑",
        "actionBack" to "返回",
        "actionSave" to "保存",
        "actionCancel" to "取消",
        "friendsTitle" to "好友聊天",
        "friendsAddBtn" to "添加好友",
        "friendsTyping" to "正在输入...",
        "libTitle" to "音乐库",
        "libLiked" to "喜欢",
        "libPlaylists" to "歌单",
        "libLocal" to "本地",
        "libHistory" to "历史",
        "libArtists" to "歌手",
        "settingsTitle" to "设置",
        "settingsDisplay" to "外观与主题",
        "settingsLanguage" to "语言与国家",
        "themeDark" to "深色",
        "themeLight" to "浅色",
        "themeSystem" to "自动",
        "onboardingTagline" to "音乐由你定义。",
        "studioTitle" to "海报工作室"
    ), "zhzhtw")
    "ar" -> KorakaStrings(mapOf(
        "navHome" to "الرئيسية",
        "navSearch" to "بحث",
        "navFriends" to "الأصدقاء",
        "navExplore" to "استكشاف",
        "navLibrary" to "المكتبة",
        "navAccount" to "الإعدادات",
        "greetMorning" to "صباح الخير",
        "greetAfternoon" to "مساء الخير",
        "greetEvening" to "مساء النور",
        "greetNight" to "ليلة سعيدة",
        "homePopular" to "شائع",
        "homeRecent" to "استمعت مؤخراً",
        "homeArtists" to "فنانون",
        "homeGlobal" to "العالمية",
        "actionPlay" to "تشغيل",
        "actionShuffle" to "عشوائي",
        "actionLyrics" to "كلمات",
        "actionFollow" to "متابعة",
        "actionFollowing" to "متابَع",
        "actionTranslate" to "ترجمة",
        "actionBack" to "رجوع",
        "actionSave" to "حفظ",
        "actionCancel" to "إلغاء",
        "friendsTitle" to "الأصدقاء والدردشة",
        "friendsAddBtn" to "إضافة صديق",
        "friendsTyping" to "يكتب...",
        "settingsTitle" to "الإعدادات",
        "settingsDisplay" to "المظهر",
        "settingsLanguage" to "اللغة والبلد",
        "themeDark" to "داكن",
        "themeLight" to "فاتح",
        "themeSystem" to "تلقائي",
        "onboardingTagline" to "الموسيقى بطريقتك."
    ), "ar")
    "th" -> KorakaStrings(mapOf(
        "navHome" to "หน้าแรก",
        "navSearch" to "ค้นหา",
        "navFriends" to "เพื่อน",
        "navExplore" to "สำรวจ",
        "navLibrary" to "คลัง",
        "navAccount" to "ตั้งค่า",
        "homePopular" to "ยอดนิยม",
        "homeArtists" to "ศิลปิน",
        "actionPlay" to "เล่น",
        "actionLyrics" to "เนื้อเพลง",
        "friendsTitle" to "เพื่อนและแชท",
        "friendsAddBtn" to "เพิ่มเพื่อน",
        "friendsTyping" to "กำลังพิมพ์...",
        "settingsTitle" to "ตั้งค่า",
        "settingsLanguage" to "ภาษาและประเทศ",
        "themeDark" to "มืด",
        "themeLight" to "สว่าง",
        "onboardingTagline" to "ดนตรีในแบบของคุณ"
    ), "th")
    "vi" -> KorakaStrings(mapOf(
        "navHome" to "Trang chủ",
        "navSearch" to "Tìm",
        "navFriends" to "Bạn bè",
        "navExplore" to "Khám phá",
        "navLibrary" to "Thư viện",
        "navAccount" to "Cài đặt",
        "homePopular" to "Phổ biến",
        "homeArtists" to "Nghệ sĩ",
        "actionPlay" to "Phát",
        "actionLyrics" to "Lời bài hát",
        "friendsTitle" to "Bạn bè & Trò chuyện",
        "friendsAddBtn" to "Thêm bạn",
        "friendsTyping" to "Đang nhập...",
        "settingsTitle" to "Cài đặt",
        "settingsLanguage" to "Ngôn ngữ & Quốc gia",
        "themeDark" to "Tối",
        "themeLight" to "Sáng",
        "onboardingTagline" to "Âm nhạc theo cách của bạn."
    ), "vi")
    "pt" -> KorakaStrings(mapOf(
        "navHome" to "Início",
        "navSearch" to "Buscar",
        "navFriends" to "Amigos",
        "navExplore" to "Explorar",
        "navLibrary" to "Biblioteca",
        "navAccount" to "Ajustes",
        "homePopular" to "Populares",
        "homeArtists" to "Artistas",
        "actionPlay" to "Tocar",
        "actionLyrics" to "Letra",
        "friendsTitle" to "Amigos e Chat",
        "friendsAddBtn" to "Adicionar",
        "friendsTyping" to "Digitando...",
        "settingsTitle" to "Ajustes",
        "settingsLanguage" to "Idioma e País",
        "themeDark" to "Escuro",
        "themeLight" to "Claro",
        "onboardingTagline" to "Música do seu jeito."
    ), "pt")
    "hi" -> KorakaStrings(mapOf(
        "navHome" to "होम",
        "navSearch" to "खोजें",
        "navFriends" to "दोस्त",
        "navExplore" to "एक्सप्लोर",
        "navLibrary" to "लाइब्रेरी",
        "navAccount" to "सेटिंग्स",
        "homePopular" to "लोकप्रिय",
        "homeArtists" to "कलाकार",
        "actionPlay" to "चलाएँ",
        "actionLyrics" to "बोल",
        "friendsTitle" to "दोस्त और चैट",
        "friendsAddBtn" to "दोस्त जोड़ें",
        "friendsTyping" to "लिख रहा है...",
        "settingsTitle" to "सेटिंग्स",
        "settingsLanguage" to "भाषा और देश",
        "themeDark" to "डार्क",
        "themeLight" to "लाइट",
        "onboardingTagline" to "संगीत आपके अंदाज़ में।"
    ), "hi")
    "ru" -> KorakaStrings(mapOf(
        "navHome" to "Главная",
        "navSearch" to "Поиск",
        "navFriends" to "Друзья",
        "navExplore" to "Обзор",
        "navLibrary" to "Медиатека",
        "navAccount" to "Настройки",
        "homePopular" to "Популярное",
        "homeArtists" to "Артисты",
        "actionPlay" to "Слушать",
        "actionLyrics" to "Текст",
        "friendsTitle" to "Друзья и чат",
        "friendsAddBtn" to "Добавить",
        "friendsTyping" to "Печатает...",
        "settingsTitle" to "Настройки",
        "settingsLanguage" to "Язык и страна",
        "themeDark" to "Тёмная",
        "themeLight" to "Светлая",
        "onboardingTagline" to "Музыка по-твоему."
    ), "ru")
    "tr" -> KorakaStrings(mapOf(
        "navHome" to "Ana Sayfa",
        "navSearch" to "Ara",
        "navFriends" to "Arkadaşlar",
        "navExplore" to "Keşfet",
        "navLibrary" to "Kitaplık",
        "navAccount" to "Ayarlar",
        "homePopular" to "Popüler",
        "homeArtists" to "Sanatçılar",
        "actionPlay" to "Çal",
        "actionLyrics" to "Sözler",
        "friendsTitle" to "Arkadaşlar ve Sohbet",
        "friendsAddBtn" to "Arkadaş Ekle",
        "friendsTyping" to "Yazıyor...",
        "settingsTitle" to "Ayarlar",
        "settingsLanguage" to "Dil ve Ülke",
        "themeDark" to "Koyu",
        "themeLight" to "Açık",
        "onboardingTagline" to "Müzik senin tarzın."
    ), "tr")
    "it" -> KorakaStrings(mapOf(
        "navHome" to "Home",
        "navSearch" to "Cerca",
        "navFriends" to "Amici",
        "navExplore" to "Esplora",
        "navLibrary" to "Libreria",
        "navAccount" to "Impostazioni",
        "homePopular" to "Popolari",
        "homeArtists" to "Artisti",
        "actionPlay" to "Riproduci",
        "actionLyrics" to "Testo",
        "friendsTitle" to "Amici e Chat",
        "friendsAddBtn" to "Aggiungi",
        "friendsTyping" to "Sta scrivendo...",
        "settingsTitle" to "Impostazioni",
        "settingsLanguage" to "Lingua e Paese",
        "themeDark" to "Scuro",
        "themeLight" to "Chiaro",
        "onboardingTagline" to "La musica a modo tuo."
    ), "it")
    "nl" -> KorakaStrings(mapOf(
        "navHome" to "Home",
        "navSearch" to "Zoeken",
        "navFriends" to "Vrienden",
        "navExplore" to "Ontdek",
        "navLibrary" to "Bibliotheek",
        "navAccount" to "Instellingen",
        "homePopular" to "Populair",
        "homeArtists" to "Artiesten",
        "actionPlay" to "Speel",
        "actionLyrics" to "Songtekst",
        "friendsTitle" to "Vrienden & Chat",
        "friendsAddBtn" to "Toevoegen",
        "friendsTyping" to "Aan het typen...",
        "settingsTitle" to "Instellingen",
        "settingsLanguage" to "Taal & Land",
        "themeDark" to "Donker",
        "themeLight" to "Licht",
        "onboardingTagline" to "Muziek op jouw manier."
    ), "nl")
    "pl" -> KorakaStrings(mapOf(
        "navHome" to "Start",
        "navSearch" to "Szukaj",
        "navFriends" to "Znajomi",
        "navExplore" to "Odkrywaj",
        "navLibrary" to "Biblioteka",
        "navAccount" to "Ustawienia",
        "homePopular" to "Popularne",
        "homeArtists" to "Artyści",
        "actionPlay" to "Odtwórz",
        "actionLyrics" to "Tekst",
        "friendsTitle" to "Znajomi i Czat",
        "friendsAddBtn" to "Dodaj",
        "friendsTyping" to "Pisze...",
        "settingsTitle" to "Ustawienia",
        "settingsLanguage" to "Język i kraj",
        "themeDark" to "Ciemny",
        "themeLight" to "Jasny",
        "onboardingTagline" to "Muzyka po Twojemu."
    ), "pl")
    "tl" -> KorakaStrings(mapOf(
        "navHome" to "Bahay",
        "navSearch" to "Hanap",
        "navFriends" to "Kaibigan",
        "navExplore" to "Tuklas",
        "navLibrary" to "Koleksyon",
        "navAccount" to "Settings",
        "homePopular" to "Sikat",
        "homeArtists" to "Mga Artist",
        "actionPlay" to "I-play",
        "actionLyrics" to "Lyrics",
        "friendsTitle" to "Mga Kaibigan at Chat",
        "friendsAddBtn" to "Magdagdag",
        "friendsTyping" to "Nagta-type...",
        "settingsTitle" to "Settings",
        "settingsLanguage" to "Wika at Bansa",
        "themeDark" to "Madilim",
        "themeLight" to "Maliwanag",
        "onboardingTagline" to "Musika sa sarili mong paraan."
    ), "tl")
    "sv" -> KorakaStrings(mapOf(
        "navHome" to "Hem",
        "navSearch" to "Sök",
        "navFriends" to "Vänner",
        "navExplore" to "Utforska",
        "navLibrary" to "Bibliotek",
        "navAccount" to "Inställn.",
        "homePopular" to "Populärt",
        "homeArtists" to "Artister",
        "actionPlay" to "Spela",
        "actionLyrics" to "Text",
        "friendsTitle" to "Vänner & Chatt",
        "friendsAddBtn" to "Lägg till",
        "friendsTyping" to "Skriver...",
        "settingsTitle" to "Inställningar",
        "settingsLanguage" to "Språk och land",
        "themeDark" to "Mörkt",
        "themeLight" to "Ljust",
        "onboardingTagline" to "Musik på ditt sätt."
    ), "sv")
    "el" -> KorakaStrings(mapOf(
        "navHome" to "Αρχική",
        "navSearch" to "Αναζήτηση",
        "navFriends" to "Φίλοι",
        "navExplore" to "Εξερεύνηση",
        "navLibrary" to "Βιβλιοθήκη",
        "navAccount" to "Ρυθμίσεις",
        "homePopular" to "Δημοφιλή",
        "homeArtists" to "Καλλιτέχνες",
        "actionPlay" to "Αναπαραγωγή",
        "actionLyrics" to "Στίχοι",
        "friendsTitle" to "Φίλοι & Συνομιλία",
        "friendsAddBtn" to "Προσθήκη",
        "friendsTyping" to "Πληκτρολογεί...",
        "settingsTitle" to "Ρυθμίσεις",
        "settingsLanguage" to "Γλώσσα και Χώρα",
        "themeDark" to "Σκούρο",
        "themeLight" to "Φωτεινό",
        "onboardingTagline" to "Η μουσική με τον τρόπο σου."
    ), "el")
    "uk" -> KorakaStrings(mapOf(
        "navHome" to "Головна",
        "navSearch" to "Пошук",
        "navFriends" to "Друзі",
        "navExplore" to "Огляд",
        "navLibrary" to "Бібліотека",
        "navAccount" to "Налаштув.",
        "homePopular" to "Популярне",
        "homeArtists" to "Виконавці",
        "actionPlay" to "Слухати",
        "actionLyrics" to "Текст",
        "friendsTitle" to "Друзі та Чат",
        "friendsAddBtn" to "Додати",
        "friendsTyping" to "Друкує...",
        "settingsTitle" to "Налаштування",
        "settingsLanguage" to "Мова та країна",
        "themeDark" to "Темна",
        "themeLight" to "Світла",
        "onboardingTagline" to "Музика по-твоєму."
    ), "uk")
    else -> englishStrings
}

val LocalKorakaStrings = compositionLocalOf { englishStrings }
