package com.example.data.model

import androidx.compose.runtime.Immutable

/**
 * Full catalog of audio providers available inside Koraka with clear stability
 * and recommendation metadata.
 */
@Immutable
data class AudioProviderOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val isRecommended: Boolean = false,
    val isStable: Boolean = true
)

object KorakaAudioProviders {
    const val AUTO = "auto"
    const val YOUTUBE_OFFICIAL = "youtube"
    const val PIPED_AUDIO = "piped"
    const val INVIDIOUS_AUDIO = "invidious"
    const val DEEZER_CATALOG = "deezer"
    const val LOCAL_FILE = "local"

    val all: List<AudioProviderOption> = listOf(
        AudioProviderOption(
            id = AUTO,
            title = "Otomatis (Direkomendasikan)",
            subtitle = "Pilih sumber resmi penuh paling stabil & cepat",
            badge = "Direkomendasikan",
            isRecommended = true,
            isStable = true
        ),
        AudioProviderOption(
            id = YOUTUBE_OFFICIAL,
            title = "YouTube Official",
            subtitle = "Audio & video penuh resmi langsung dari YouTube",
            badge = "Stabil • Penuh",
            isRecommended = true,
            isStable = true
        ),
        AudioProviderOption(
            id = PIPED_AUDIO,
            title = "Piped Audio Mirror",
            subtitle = "Stream audio penuh tanpa video (hemat kuota)",
            badge = "Stabil • Audio",
            isRecommended = false,
            isStable = true
        ),
        AudioProviderOption(
            id = INVIDIOUS_AUDIO,
            title = "Invidious Audio",
            subtitle = "Cadangan stream audio penuh saat mirror utama sibuk",
            badge = "Cadangan • Audio",
            isRecommended = false,
            isStable = true
        ),
        AudioProviderOption(
            id = DEEZER_CATALOG,
            title = "Deezer Catalog",
            subtitle = "Metadata & pratinjau cepat (bisa 30 detik)",
            badge = "Metadata • Cepat",
            isRecommended = false,
            isStable = true
        ),
        AudioProviderOption(
            id = LOCAL_FILE,
            title = "File HP Lokal",
            subtitle = "Putar file audio offline yang tersimpan di perangkat",
            badge = "Offline • Stabil",
            isRecommended = false,
            isStable = true
        )
    )

    fun find(id: String): AudioProviderOption =
        all.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: all.first()

    /**
     * Keywords that indicate non-official derivatives (phonk/remix/cover/slowed/etc.).
     */
    private val derivativeKeywords = listOf(
        "phonk", "remix", "rmx", "bootleg", "flip", "trap", "drill",
        "slowed", "sped up", "speed up", "nightcore", "daycore", "8d",
        "bass boosted", "reverb", "karaoke", "instrumental", "cover",
        "acoustic cover", "piano cover", "guitar cover", "drum cover",
        "live at", "fancam", "mashup", "edit", "tribute", "parody",
        "tiktok version", "ver.", "chipmunk", "lo-fi flip", "lofi flip"
    )

    /**
     * Strict anti-remix / anti-phonk / anti-mismatch guard shared across Audius,
     * YouTube, Piped, and Deezer candidate resolution.
     */
    fun isLikelyRemixOrMismatch(
        candidateTitle: String,
        candidateArtist: String,
        requestedTitle: String,
        requestedArtist: String,
        allowLooseArtist: Boolean = false
    ): Boolean {
        val ct = candidateTitle.lowercase().trim()
        val ca = candidateArtist.lowercase().trim()
        val rt = requestedTitle.lowercase().trim()
        val ra = requestedArtist.lowercase().trim()

        if (ct.isBlank() || rt.isBlank()) return true

        // Reject derivative versions unless the user/song itself explicitly asks for them
        for (kw in derivativeKeywords) {
            if (ct.contains(kw) && !rt.contains(kw)) return true
            if (ca.contains(kw) && !ra.contains(kw) && kw in listOf("phonk", "remix", "karaoke", "cover", "nightcore")) {
                return true
            }
        }

        // Core title words must appear in candidate title
        val coreTitleTokens = rt.split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 && it !in setOf("the", "feat", "ft", "official", "audio", "video", "lyrics", "lyric") }
        if (coreTitleTokens.isNotEmpty()) {
            val matchedTitleTokens = coreTitleTokens.count { ct.contains(it) }
            if (matchedTitleTokens < coreTitleTokens.size) return true
        }

        // Strict artist verification when requestedArtist is provided
        if (ra.length >= 2 && !allowLooseArtist) {
            val coreArtistTokens = ra.split(Regex("[^a-z0-9]+"))
                .filter { it.length >= 2 && it !in setOf("the", "and", "feat", "ft", "topic", "vevo", "official") }
            if (coreArtistTokens.isNotEmpty()) {
                val hay = "$ca $ct"
                val matchedArtist = coreArtistTokens.count { hay.contains(it) }
                if (matchedArtist == 0) return true
                if (coreArtistTokens.size >= 2 && matchedArtist < coreArtistTokens.size && !ca.contains(ra)) {
                    return true
                }
            }
        }

        return false
    }

    /**
     * Checks whether a search query result looks like an unwanted phonk/remix entry
     * when the user did NOT search for that modifier.
     */
    fun isUnwantedSearchDerivative(title: String, artist: String, rawQuery: String): Boolean {
        val t = title.lowercase()
        val a = artist.lowercase()
        val q = rawQuery.lowercase()
        val strictMods = listOf("phonk", "remix", "bootleg", "nightcore", "slowed", "sped up", "karaoke", "8d", "bass boosted", "drum cover", "cover", "mashup")
        return strictMods.any { mod ->
            (t.contains(mod) || (mod in listOf("phonk", "karaoke") && a.contains(mod))) && !q.contains(mod)
        }
    }
}
