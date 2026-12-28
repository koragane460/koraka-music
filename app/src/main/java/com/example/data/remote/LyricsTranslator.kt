package com.example.data.remote

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

class LyricsTranslator(
    private val okHttpClient: OkHttpClient
) {
    private val cache = mutableMapOf<String, List<String>>()

    fun langCodeFor(label: String): String = when (label) {
        "English" -> "en"
        "Jepang" -> "ja"
        "Korea" -> "ko"
        else -> "id"
    }

    /**
     * Translates lyric lines with strict index markers so lines NEVER drift or shift
     * out of sync with the song when the translation engine merges/splits line breaks.
     */
    suspend fun translateLines(
        cacheKey: String,
        lines: List<String>,
        targetLangLabel: String
    ): List<String> = withContext(Dispatchers.IO) {
        if (lines.isEmpty()) return@withContext emptyList()
        val tl = langCodeFor(targetLangLabel)
        val fullKey = "${cacheKey}_${tl}_v2"
        cache[fullKey]?.let { return@withContext it }

        val result = MutableList(lines.size) { lines[it] }
        val batches = lines.indices.toList().chunked(10)
        val markerRegex = Regex("(?:\\[\\[|⟦|\\()\\s*K(\\d+)\\s*(?:]]|⟧|\\))\\s*:?\\s*")

        for (indexBatch in batches) {
            val taggedPayload = indexBatch.joinToString("\n") { i ->
                "[[K$i]] ${lines[i].trim()}"
            }
            val rawTranslated = translateViaGtx(taggedPayload, tl)
            val parsedMap = mutableMapOf<Int, String>()

            if (!rawTranslated.isNullOrBlank()) {
                val matches = markerRegex.findAll(rawTranslated).toList()
                for (mIdx in matches.indices) {
                    val m = matches[mIdx]
                    val targetIdx = m.groupValues[1].toIntOrNull() ?: continue
                    val start = m.range.last + 1
                    val end = if (mIdx + 1 < matches.size) matches[mIdx + 1].range.first else rawTranslated.length
                    val piece = rawTranslated.substring(start, end)
                        .replace("\n", " ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    if (piece.isNotBlank() && targetIdx in indexBatch) {
                        parsedMap[targetIdx] = piece
                    }
                }
            }

            for (i in indexBatch) {
                val orig = lines[i].trim()
                if (orig.isBlank()) {
                    result[i] = ""
                    continue
                }
                val fromBatch = parsedMap[i]
                if (!fromBatch.isNullOrBlank()) {
                    result[i] = fromBatch
                } else {
                    // Exact per-line fallback guarantees zero cross-line shift
                    val single = translateViaGtx(orig, tl)
                        ?: translateViaMyMemory(orig, tl)
                    result[i] = single
                        ?.replace("\n", " ")
                        ?.trim()
                        ?.takeIf { it.isNotBlank() }
                        ?: orig
                }
            }
        }

        if (result.size == lines.size && result.indices.any { !result[it].equals(lines[it], ignoreCase = true) }) {
            cache[fullKey] = result
        }
        result
    }

    private fun translateViaGtx(text: String, targetCode: String): String? = runCatching {
        val encoded = Uri.encode(text)
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetCode&dt=t&q=$encoded"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0")
            .build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@runCatching null
            val body = resp.body?.string().orEmpty()
            val outer = JSONArray(body)
            val segments = outer.optJSONArray(0) ?: return@runCatching null
            val sb = StringBuilder()
            for (i in 0 until segments.length()) {
                val seg = segments.optJSONArray(i) ?: continue
                sb.append(seg.optString(0))
            }
            sb.toString().takeIf { it.isNotBlank() }
        }
    }.getOrNull()

    private fun translateViaMyMemory(text: String, targetCode: String): String? = runCatching {
        val encoded = Uri.encode(text.take(450))
        val url = "https://api.mymemory.translated.net/get?q=$encoded&langpair=autodetect|$targetCode"
        val req = Request.Builder().url(url).build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@runCatching null
            val body = resp.body?.string().orEmpty()
            val obj = JSONObject(body)
            obj.optJSONObject("responseData")?.optString("translatedText")
                ?.takeIf { it.isNotBlank() && !it.startsWith("MYMEMORY WARNING") }
        }
    }.getOrNull()
}
