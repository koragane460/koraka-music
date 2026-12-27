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
        ?: supportedLanguages.first()

@Immutable
data class KorakaStrings(
    val navHome: String = "Beranda",
    val navSearch: String = "Cari",
    val navExplore: String = "Jelajah",
    val navLibrary: String = "Koleksi",
    val navAccount: String = "Setelan",
    val greetMorning: String = "Selamat pagi",
    val greetAfternoon: String = "Selamat siang",
    val greetEvening: String = "Selamat sore",
    val greetNight: String = "Selamat malam",
    val homePopular: String = "Populer",
    val homeRecent: String = "Baru Diputar",
    val homeRegional: String = "Hits",
    val homeArtists: String = "Artis Populer",
    val homeGlobal: String = "Tangga Global",
    val homeMoods: String = "Suasana",
    val actionPlay: String = "Putar",
    val actionPlayAll: String = "Putar Semua",
    val actionShuffle: String = "Acak",
    val actionLyrics: String = "Lirik",
    val actionVideo: String = "Video",
    val actionTimer: String = "Timer",
    val actionQueue: String = "Antrean",
    val actionStudio: String = "Studio",
    val actionFollow: String = "Ikuti",
    val actionFollowing: String = "Mengikuti",
    val actionTranslate: String = "Terjemah",
    val actionSearch: String = "Cari lagu, artis, atau album",
    val actionBack: String = "Kembali",
    val actionSkip: String = "Lewati",
    val actionNext: String = "Lanjut",
    val actionStart: String = "Mulai Sekarang",
    val actionSave: String = "Simpan",
    val actionShare: String = "Bagikan",
    val actionRetry: String = "Coba Lagi",
    val libTitle: String = "Koleksi",
    val libLiked: String = "Suka",
    val libPlaylists: String = "Playlist",
    val libLocal: String = "File HP",
    val libHistory: String = "Riwayat",
    val libArtists: String = "Artis",
    val libNewPlaylist: String = "Playlist",
    val libImportLocal: String = "Impor HP",
    val artistAbout: String = "Tentang",
    val artistFollowers: String = "pengikut",
    val artistAlbums: String = "Album & Single",
    val artistTopSongs: String = "Lagu Teratas",
    val artistHighlights: String = "Sorotan",
    val playerNowPlaying: String = "Diputar",
    val playerLyrics: String = "Lirik",
    val playerVideoLyrics: String = "Video & Lirik",
    val playerSwipeHint: String = "Geser kiri/kanan untuk ganti lagu",
    val playerYtUnavailable: String = "Video dibatasi untuk pemutaran di sini",
    val playerFallbackAudio: String = "Putar Audio",
    val playerOpenYtMusic: String = "YouTube Music",
    val settingsTitle: String = "Setelan",
    val settingsAccount: String = "Akun & Google",
    val settingsAudio: String = "Audio & Pemutaran",
    val settingsLyrics: String = "Lirik & Terjemahan",
    val settingsDisplay: String = "Tampilan & Tema",
    val settingsLanguage: String = "Bahasa & Negara",
    val settingsCatalog: String = "Katalog & Wilayah",
    val settingsTimer: String = "Timer & Getar",
    val settingsStorage: String = "Data & Privasi",
    val settingsAbout: String = "Tentang",
    val themeDark: String = "Gelap",
    val themeLight: String = "Terang",
    val themeSystem: String = "Otomatis",
    val surfaceGlass: String = "Liquid Glass",
    val surfaceNormal: String = "Normal",
    val surfaceDefault: String = "Default",
    val onboardingTagline: String = "Musik adalah caramu.",
    val onboardingSub: String = "Temukan suara favorit, ikuti lirik real-time, dan buat poster musik gayamu sendiri.",
    val onboardingLangTitle: String = "Pilih Bahasamu",
    val onboardingLangSub: String = "Semua teks aplikasi akan mengikuti bahasa pilihanmu.",
    val onboardingLookTitle: String = "Atur Tampilan",
    val onboardingLookSub: String = "Pilih suasana terang, gelap, atau efek kaca cair.",
    val onboardingGoogleTitle: String = "Sinkronkan Koleksimu",
    val onboardingGoogleSub: String = "Masuk dengan Google agar playlist & favorit selalu aman di cloud.",
    val onboardingGoogleBtn: String = "Masuk dengan Google",
    val onboardingSkipHome: String = "Masuk ke Koraka",
    val studioTitle: String = "Poster Studio",
    val studioUploadPhoto: String = "Pilih Foto",
    val studioPickSong: String = "Pilih Lagu",
    val studioLayerFront: String = "Di Depan",
    val studioLayerBack: String = "Di Belakang",
    val studioLayerSplit: String = "Split"
)

fun korakaStringsFor(code: String): KorakaStrings = when (code.lowercase()) {
    "en" -> KorakaStrings(
        navHome = "Home", navSearch = "Search", navExplore = "Explore", navLibrary = "Library", navAccount = "Settings",
        greetMorning = "Good morning", greetAfternoon = "Good afternoon", greetEvening = "Good evening", greetNight = "Good night",
        homePopular = "Popular", homeRecent = "Recently Played", homeRegional = "Trending", homeArtists = "Top Artists",
        homeGlobal = "Global Charts", homeMoods = "Moods",
        actionPlay = "Play", actionPlayAll = "Play All", actionShuffle = "Shuffle", actionLyrics = "Lyrics",
        actionVideo = "Video", actionTimer = "Timer", actionQueue = "Queue", actionStudio = "Studio",
        actionFollow = "Follow", actionFollowing = "Following", actionTranslate = "Translate",
        actionSearch = "Search songs, artists, or albums", actionBack = "Back", actionSkip = "Skip", actionNext = "Continue",
        actionStart = "Get Started", actionSave = "Save", actionShare = "Share", actionRetry = "Retry",
        libTitle = "Library", libLiked = "Liked", libPlaylists = "Playlists", libLocal = "Device", libHistory = "History", libArtists = "Artists",
        libNewPlaylist = "Playlist", libImportLocal = "Import",
        artistAbout = "About", artistFollowers = "followers", artistAlbums = "Albums & Singles", artistTopSongs = "Top Tracks", artistHighlights = "Highlights",
        playerNowPlaying = "Now Playing", playerLyrics = "Lyrics", playerVideoLyrics = "Video & Lyrics",
        playerSwipeHint = "Swipe left/right to skip", playerYtUnavailable = "Video embedding restricted by owner",
        playerFallbackAudio = "Play Audio", playerOpenYtMusic = "YouTube Music",
        settingsTitle = "Settings", settingsAccount = "Account & Google", settingsAudio = "Audio & Playback",
        settingsLyrics = "Lyrics & Translation", settingsDisplay = "Appearance & Theme", settingsLanguage = "Language & Country",
        settingsCatalog = "Catalog & Region", settingsTimer = "Sleep Timer & Haptics", settingsStorage = "Storage & Privacy", settingsAbout = "About",
        themeDark = "Dark", themeLight = "Light", themeSystem = "Auto",
        surfaceGlass = "Liquid Glass", surfaceNormal = "Normal", surfaceDefault = "Default",
        onboardingTagline = "Music is your way.",
        onboardingSub = "Discover favorites, follow synced lyrics, and craft liquid-glass music posters.",
        onboardingLangTitle = "Choose Your Language",
        onboardingLangSub = "The whole interface switches immediately to your language.",
        onboardingLookTitle = "Style Your Vibe",
        onboardingLookSub = "Pick dark, light, or liquid glass surfaces.",
        onboardingGoogleTitle = "Sync Your Library",
        onboardingGoogleSub = "Sign in with Google to keep likes and playlists safe in the cloud.",
        onboardingGoogleBtn = "Sign in with Google", onboardingSkipHome = "Enter Koraka",
        studioTitle = "Poster Studio", studioUploadPhoto = "Pick Photo", studioPickSong = "Pick Song",
        studioLayerFront = "In Front", studioLayerBack = "Behind", studioLayerSplit = "Split"
    )
    "ja" -> KorakaStrings(
        navHome = "ホーム", navSearch = "検索", navExplore = "見つける", navLibrary = "ライブラリ", navAccount = "設定",
        greetMorning = "おはよう", greetAfternoon = "こんにちは", greetEvening = "こんばんは", greetNight = "おやすみ",
        homePopular = "人気", homeRecent = "最近の再生", homeRegional = "急上昇", homeArtists = "人気アーティスト",
        homeGlobal = "グローバル", homeMoods = "ムード",
        actionPlay = "再生", actionPlayAll = "すべて再生", actionShuffle = "シャッフル", actionLyrics = "歌詞",
        actionVideo = "動画", actionTimer = "タイマー", actionQueue = "キュー", actionStudio = "スタジオ",
        actionFollow = "フォロー", actionFollowing = "フォロー中", actionTranslate = "翻訳",
        actionSearch = "曲・アーティスト・アルバムを検索", actionBack = "戻る", actionSkip = "スキップ", actionNext = "次へ",
        actionStart = "はじめる", actionSave = "保存", actionShare = "共有", actionRetry = "再試行",
        libTitle = "ライブラリ", libLiked = "いいね", libPlaylists = "プレイリスト", libLocal = "端末", libHistory = "履歴", libArtists = "アーティスト",
        libNewPlaylist = "新規", libImportLocal = "読込",
        artistAbout = "プロフィール", artistFollowers = "フォロワー", artistAlbums = "アルバム", artistTopSongs = "人気曲", artistHighlights = "ハイライト",
        playerNowPlaying = "再生中", playerLyrics = "歌詞", playerVideoLyrics = "動画と歌詞",
        playerSwipeHint = "左右にスワイプして切替", playerYtUnavailable = "埋め込み再生が制限されています",
        playerFallbackAudio = "オーディオ再生", playerOpenYtMusic = "YouTube Music",
        settingsTitle = "設定", settingsAccount = "アカウント", settingsAudio = "オーディオ", settingsLyrics = "歌詞と翻訳",
        settingsDisplay = "表示とテーマ", settingsLanguage = "言語と国", settingsCatalog = "カタログ地域", settingsTimer = "タイマー",
        settingsStorage = "データ管理", settingsAbout = "情報",
        themeDark = "ダーク", themeLight = "ライト", themeSystem = "自動",
        onboardingTagline = "音楽はあなたらしく。",
        onboardingSub = "お気に入りの曲と同期歌詞、そしてリキッドグラスのポスター体験。",
        onboardingLangTitle = "言語を選択", onboardingLangSub = "アプリ全体の表示言語を変更します。",
        onboardingLookTitle = "デザインを選択", onboardingLookSub = "ダーク・ライト・リキッドグラスを自由に。",
        onboardingGoogleTitle = "クラウド同期", onboardingGoogleSub = "Googleでログインしてプレイリストを保存。",
        onboardingGoogleBtn = "Googleでログイン", onboardingSkipHome = "Korakaをはじめる",
        studioTitle = "ポスタースタジオ", studioUploadPhoto = "写真を選択", studioPickSong = "曲を選択",
        studioLayerFront = "前面", studioLayerBack = "背面", studioLayerSplit = "分割"
    )
    "ko" -> KorakaStrings(
        navHome = "홈", navSearch = "검색", navExplore = "탐색", navLibrary = "보관함", navAccount = "설정",
        greetMorning = "좋은 아침이에요", greetAfternoon = "안녕하세요", greetEvening = "좋은 저녁이에요", greetNight = "편안한 밤 되세요",
        homePopular = "인기", homeRecent = "최근 재생", homeRegional = "트렌드", homeArtists = "인기 아티스트",
        homeGlobal = "글로벌 차트", homeMoods = "무드",
        actionPlay = "재생", actionPlayAll = "전체 재생", actionShuffle = "셔플", actionLyrics = "가사",
        actionVideo = "비디오", actionTimer = "타이머", actionQueue = "재생목록", actionStudio = "스튜디오",
        actionFollow = "팔로우", actionFollowing = "팔로잉", actionTranslate = "번역",
        actionSearch = "곡, 아티스트, 앨범 검색", actionBack = "뒤로", actionSkip = "건너뛰기", actionNext = "다음",
        actionStart = "시작하기", actionSave = "저장", actionShare = "공유", actionRetry = "다시 시도",
        libTitle = "보관함", libLiked = "좋아요", libPlaylists = "플레이리스트", libLocal = "기기", libHistory = "기록", libArtists = "아티스트",
        libNewPlaylist = "추가", libImportLocal = "가져오기",
        artistAbout = "소개", artistFollowers = "팔로워", artistAlbums = "앨범 & 싱글", artistTopSongs = "인기 곡", artistHighlights = "하이라이트",
        playerNowPlaying = "재생 중", playerLyrics = "가사", playerVideoLyrics = "영상 & 가사",
        playerSwipeHint = "좌우로 밀어 곡 변경", playerYtUnavailable = "임베드 재생이 제한된 영상입니다",
        playerFallbackAudio = "오디오 재생", playerOpenYtMusic = "YouTube Music",
        settingsTitle = "설정", settingsAccount = "계정", settingsAudio = "오디오", settingsLyrics = "가사 & 번역",
        settingsDisplay = "화면 & 테마", settingsLanguage = "언어 & 국가", settingsCatalog = "카탈로그 지역", settingsTimer = "타이머",
        settingsStorage = "저장공간", settingsAbout = "정보",
        themeDark = "다크", themeLight = "라이트", themeSystem = "자동",
        onboardingTagline = "음악은 당신만의 방식.",
        onboardingSub = "실시간 가사와 리퀴드 글래스 포스터를 만들어 보세요.",
        onboardingLangTitle = "언어 선택", onboardingLangSub = "앱 전체 언어가 즉시 바뀝니다.",
        onboardingLookTitle = "테마 선택", onboardingLookSub = "다크, 라이트, 리퀴드 글래스 스타일.",
        onboardingGoogleTitle = "라이브러리 동기화", onboardingGoogleSub = "Google 로그인으로 안전하게 보관하세요.",
        onboardingGoogleBtn = "Google로 로그인", onboardingSkipHome = "Koraka 시작",
        studioTitle = "포스터 스튜디오", studioUploadPhoto = "사진 선택", studioPickSong = "노래 선택",
        studioLayerFront = "앞으로", studioLayerBack = "뒤로", studioLayerSplit = "분할"
    )
    "ms" -> KorakaStrings(
        navHome = "Utama", navSearch = "Cari", navExplore = "Teroka", navLibrary = "Koleksi", navAccount = "Tetapan",
        homePopular = "Popular", homeRecent = "Baru Dimainkan", homeRegional = "Terkini", homeArtists = "Artis Popular",
        homeGlobal = "Carta Global", homeMoods = "Suasana", actionLyrics = "Lirik", actionFollow = "Ikut", actionFollowing = "Mengikuti",
        onboardingTagline = "Muzik adalah caramu.", onboardingLangTitle = "Pilih Bahasa", onboardingLookTitle = "Pilih Gaya",
        onboardingGoogleTitle = "Segerak Koleksi", onboardingSkipHome = "Masuk ke Koraka"
    )
    "es" -> KorakaStrings(
        navHome = "Inicio", navSearch = "Buscar", navExplore = "Explorar", navLibrary = "Biblioteca", navAccount = "Ajustes",
        greetMorning = "Buenos días", greetAfternoon = "Buenas tardes", greetEvening = "Buenas noches", greetNight = "Buenas noches",
        homePopular = "Populares", homeRecent = "Recientes", homeRegional = "Tendencias", homeArtists = "Artistas",
        homeGlobal = "Éxitos Globales", homeMoods = "Ambiente",
        actionPlay = "Reproducir", actionPlayAll = "Todo", actionShuffle = "Aleatorio", actionLyrics = "Letra",
        actionFollow = "Seguir", actionFollowing = "Siguiendo", actionTranslate = "Traducir",
        actionSearch = "Buscar canciones o artistas", actionBack = "Atrás", actionSkip = "Omitir", actionNext = "Siguiente",
        actionStart = "Comenzar", actionSave = "Guardar", actionShare = "Compartir",
        libTitle = "Biblioteca", libLiked = "Favoritas", libPlaylists = "Playlists", libLocal = "Local", libHistory = "Historial", libArtists = "Artistas",
        artistAbout = "Acerca de", artistFollowers = "seguidores", artistAlbums = "Álbumes", artistTopSongs = "Éxitos",
        settingsTitle = "Ajustes", settingsAccount = "Cuenta", settingsAudio = "Audio", settingsLyrics = "Letra y Traducción",
        settingsDisplay = "Tema y Apariencia", settingsLanguage = "Idioma y País",
        themeDark = "Oscuro", themeLight = "Claro", themeSystem = "Auto",
        onboardingTagline = "La música a tu manera.", onboardingLangTitle = "Elige tu idioma", onboardingLookTitle = "Elige tu estilo",
        onboardingGoogleTitle = "Sincroniza tu música", onboardingSkipHome = "Entrar a Koraka",
        studioTitle = "Estudio de Póster", studioUploadPhoto = "Subir Foto", studioPickSong = "Elegir Canción"
    )
    "fr" -> KorakaStrings(
        navHome = "Accueil", navSearch = "Rechercher", navExplore = "Explorer", navLibrary = "Bibliothèque", navAccount = "Réglages",
        greetMorning = "Bonjour", greetAfternoon = "Bon après-midi", greetEvening = "Bonsoir", greetNight = "Bonne nuit",
        homePopular = "Populaires", homeRecent = "Récents", homeArtists = "Artistes", homeGlobal = "Top Mondial",
        actionPlay = "Lire", actionShuffle = "Aléatoire", actionLyrics = "Paroles", actionFollow = "Suivre", actionFollowing = "Abonné",
        actionTranslate = "Traduire", actionStart = "Commencer", actionSkip = "Passer", actionNext = "Suivant",
        settingsTitle = "Réglages", settingsDisplay = "Apparence", settingsLanguage = "Langue et Pays",
        themeDark = "Sombre", themeLight = "Clair", themeSystem = "Auto",
        onboardingTagline = "La musique à votre façon.", onboardingSkipHome = "Ouvrir Koraka"
    )
    "de" -> KorakaStrings(
        navHome = "Start", navSearch = "Suche", navExplore = "Entdecken", navLibrary = "Bibliothek", navAccount = "Einstell.",
        greetMorning = "Guten Morgen", greetAfternoon = "Guten Tag", greetEvening = "Guten Abend", greetNight = "Gute Nacht",
        homePopular = "Beliebt", homeRecent = "Zuletzt gespielt", homeArtists = "Künstler", homeGlobal = "Global Charts",
        actionPlay = "Abspielen", actionShuffle = "Zufällig", actionLyrics = "Songtext", actionFollow = "Folgen", actionFollowing = "Gefolgt",
        actionTranslate = "Übersetzen", actionStart = "Starten", actionSkip = "Überspringen", actionNext = "Weiter",
        settingsTitle = "Einstellungen", settingsDisplay = "Darstellung", settingsLanguage = "Sprache & Land",
        themeDark = "Dunkel", themeLight = "Hell", themeSystem = "Auto",
        onboardingTagline = "Musik ist dein Weg.", onboardingSkipHome = "Koraka öffnen"
    )
    "zh", "zh-tw" -> KorakaStrings(
        navHome = "首页", navSearch = "搜索", navExplore = "发现", navLibrary = "音乐库", navAccount = "设置",
        greetMorning = "早上好", greetAfternoon = "下午好", greetEvening = "晚上好", greetNight = "晚安",
        homePopular = "热门", homeRecent = "最近播放", homeArtists = "热门歌手", homeGlobal = "全球榜单", homeMoods = "心情",
        actionPlay = "播放", actionShuffle = "随机", actionLyrics = "歌词", actionFollow = "关注", actionFollowing = "已关注",
        actionTranslate = "翻译", actionStart = "开始", actionSkip = "跳过", actionNext = "下一步",
        settingsTitle = "设置", settingsDisplay = "外观与主题", settingsLanguage = "语言与国家",
        themeDark = "深色", themeLight = "浅色", themeSystem = "自动",
        onboardingTagline = "音乐由你定义。", onboardingSkipHome = "进入 Koraka",
        studioTitle = "海报工作室", studioUploadPhoto = "选择照片", studioPickSong = "选择歌曲"
    )
    "ar" -> KorakaStrings(
        navHome = "الرئيسية", navSearch = "بحث", navExplore = "استكشاف", navLibrary = "المكتبة", navAccount = "الإعدادات",
        greetMorning = "صباح الخير", greetAfternoon = "مساء الخير", greetEvening = "مساء النور", greetNight = "ليلة سعيدة",
        homePopular = "شائع", homeRecent = "استمعت مؤخراً", homeArtists = "فنانون", homeGlobal = "العالمية",
        actionPlay = "تشغيل", actionShuffle = "عشوائي", actionLyrics = "كلمات", actionFollow = "متابعة", actionFollowing = "متابَع",
        actionTranslate = "ترجمة", actionStart = "ابدأ", actionSkip = "تخطي", actionNext = "التالي",
        settingsTitle = "الإعدادات", settingsDisplay = "المظهر", settingsLanguage = "اللغة والبلد",
        themeDark = "داكن", themeLight = "فاتح", themeSystem = "تلقائي",
        onboardingTagline = "الموسيقى بطريقتك.", onboardingSkipHome = "الدخول إلى Koraka"
    )
    "th" -> KorakaStrings(
        navHome = "หน้าแรก", navSearch = "ค้นหา", navExplore = "สำรวจ", navLibrary = "คลัง", navAccount = "ตั้งค่า",
        homePopular = "ยอดนิยม", homeArtists = "ศิลปิน", actionPlay = "เล่น", actionLyrics = "เนื้อเพลง",
        settingsTitle = "ตั้งค่า", settingsLanguage = "ภาษาและประเทศ", themeDark = "มืด", themeLight = "สว่าง",
        onboardingTagline = "ดนตรีในแบบของคุณ", onboardingSkipHome = "เข้าสู่ Koraka"
    )
    "vi" -> KorakaStrings(
        navHome = "Trang chủ", navSearch = "Tìm", navExplore = "Khám phá", navLibrary = "Thư viện", navAccount = "Cài đặt",
        homePopular = "Phổ biến", homeArtists = "Nghệ sĩ", actionPlay = "Phát", actionLyrics = "Lời bài hát",
        settingsTitle = "Cài đặt", settingsLanguage = "Ngôn ngữ & Quốc gia", themeDark = "Tối", themeLight = "Sáng",
        onboardingTagline = "Âm nhạc theo cách của bạn.", onboardingSkipHome = "Vào Koraka"
    )
    "pt" -> KorakaStrings(
        navHome = "Início", navSearch = "Buscar", navExplore = "Explorar", navLibrary = "Biblioteca", navAccount = "Ajustes",
        homePopular = "Populares", homeArtists = "Artistas", actionPlay = "Tocar", actionLyrics = "Letra",
        settingsTitle = "Ajustes", settingsLanguage = "Idioma e País", themeDark = "Escuro", themeLight = "Claro",
        onboardingTagline = "Música do seu jeito.", onboardingSkipHome = "Entrar no Koraka"
    )
    "hi" -> KorakaStrings(
        navHome = "होम", navSearch = "खोजें", navExplore = "एक्सप्लोर", navLibrary = "लाइब्रेरी", navAccount = "सेटिंग्स",
        homePopular = "लोकप्रिय", homeArtists = "कलाकार", actionPlay = "चलाएँ", actionLyrics = "बोल",
        settingsTitle = "सेटिंग्स", settingsLanguage = "भाषा और देश", themeDark = "डार्क", themeLight = "लाइट",
        onboardingTagline = "संगीत आपके अंदाज़ में।", onboardingSkipHome = "Koraka शुरू करें"
    )
    "ru" -> KorakaStrings(
        navHome = "Главная", navSearch = "Поиск", navExplore = "Обзор", navLibrary = "Медиатека", navAccount = "Настройки",
        homePopular = "Популярное", homeArtists = "Артисты", actionPlay = "Слушать", actionLyrics = "Текст",
        settingsTitle = "Настройки", settingsLanguage = "Язык и страна", themeDark = "Тёмная", themeLight = "Светлая",
        onboardingTagline = "Музыка по-твоему.", onboardingSkipHome = "Открыть Koraka"
    )
    "tr" -> KorakaStrings(
        navHome = "Ana Sayfa", navSearch = "Ara", navExplore = "Keşfet", navLibrary = "Kitaplık", navAccount = "Ayarlar",
        homePopular = "Popüler", homeArtists = "Sanatçılar", actionPlay = "Çal", actionLyrics = "Sözler",
        settingsTitle = "Ayarlar", settingsLanguage = "Dil ve Ülke", themeDark = "Koyu", themeLight = "Açık",
        onboardingTagline = "Müzik senin tarzın.", onboardingSkipHome = "Koraka'ya Gir"
    )
    "it" -> KorakaStrings(
        navHome = "Home", navSearch = "Cerca", navExplore = "Esplora", navLibrary = "Libreria", navAccount = "Impostazioni",
        homePopular = "Popolari", homeArtists = "Artisti", actionPlay = "Riproduci", actionLyrics = "Testo",
        settingsTitle = "Impostazioni", settingsLanguage = "Lingua e Paese", themeDark = "Scuro", themeLight = "Chiaro",
        onboardingTagline = "La musica a modo tuo.", onboardingSkipHome = "Entra in Koraka"
    )
    "nl" -> KorakaStrings(
        navHome = "Home", navSearch = "Zoeken", navExplore = "Ontdek", navLibrary = "Bibliotheek", navAccount = "Instellingen",
        homePopular = "Populair", homeArtists = "Artiesten", actionPlay = "Speel", actionLyrics = "Songtekst",
        settingsTitle = "Instellingen", settingsLanguage = "Taal & Land", themeDark = "Donker", themeLight = "Licht",
        onboardingTagline = "Muziek op jouw manier.", onboardingSkipHome = "Open Koraka"
    )
    "pl" -> KorakaStrings(
        navHome = "Start", navSearch = "Szukaj", navExplore = "Odkrywaj", navLibrary = "Biblioteka", navAccount = "Ustawienia",
        homePopular = "Popularne", homeArtists = "Artyści", actionPlay = "Odtwórz", actionLyrics = "Tekst",
        settingsTitle = "Ustawienia", settingsLanguage = "Język i kraj", themeDark = "Ciemny", themeLight = "Jasny",
        onboardingTagline = "Muzyka po Twojemu.", onboardingSkipHome = "Wejdź do Koraka"
    )
    "tl" -> KorakaStrings(
        navHome = "Bahay", navSearch = "Hanap", navExplore = "Tuklas", navLibrary = "Koleksyon", navAccount = "Settings",
        homePopular = "Sikat", homeArtists = "Mga Artist", actionPlay = "I-play", actionLyrics = "Lyrics",
        settingsTitle = "Settings", settingsLanguage = "Wika at Bansa", themeDark = "Madilim", themeLight = "Maliwanag",
        onboardingTagline = "Musika sa sarili mong paraan.", onboardingSkipHome = "Buksan ang Koraka"
    )
    else -> KorakaStrings()
}

val LocalKorakaStrings = compositionLocalOf { KorakaStrings() }
