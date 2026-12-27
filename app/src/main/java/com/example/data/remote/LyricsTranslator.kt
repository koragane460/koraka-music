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

    suspend fun translateLines(
        cacheKey: String,
        lines: List<String>,
        targetLangLabel: String
    ): List<String> = withContext(Dispatchers.IO) {
        if (lines.isEmpty()) return@withContext emptyList()
        val tl = langCodeFor(targetLangLabel)
        val fullKey = "${cacheKey}_$tl"
        cache[fullKey]?.let { return@withContext it }

        val chunkedResult = mutableListOf<String>()
        val batches = lines.chunked(24)
        for (batch in batches) {
            val joined = batch.joinToString("\n")
            val translatedBatch = translateViaGtx(joined, tl)
                ?: translateViaMyMemory(joined, tl)
                ?: joined
            val splitLines = translatedBatch.split("\n").map { it.trim() }
            batch.forEachIndexed { idx, original ->
                val translated = splitLines.getOrNull(idx).orEmpty().ifBlank { original }
                chunkedResult.add(translated)
            }
        }
        if (chunkedResult.size == lines.size && chunkedResult.anyIndexed { idx, t -> !t.equals(lines[idx], ignoreCase = true) }) {
            cache[fullKey] = chunkedResult
        }
        chunkedResult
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
        val encoded = Uri.encode(text.take(480))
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

    private inline fun List<String>.anyIndexed(predicate: (Int, String) -> Boolean): Boolean {
        for (i in indices) {
            if (predicate(i, this[i])) return true
        }
        return false
    }
}
