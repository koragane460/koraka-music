package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.SerializationException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONException
import org.json.JSONObject

private const val TAG = "AiMusicService"
private const val PRIMARY_TIMEOUT_MS = 24_000L
private const val FALLBACK_TIMEOUT_MS = 34_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AiTrackSuggestion(
    val title: String,
    val artist: String,
    val genre: String,
    val year: String,
    val vibeTag: String,
    val reason: String,
    val energyLevel: String,
    val searchQuery: String,
    val remixQuery: String = ""
)

data class AiRecommendationResult(
    val sessionTitle: String,
    val curatorNote: String,
    val suggestedMoodMix: String,
    val suggestions: List<AiTrackSuggestion>
)

data class AiChatTurnInput(
    val isUser: Boolean,
    val text: String
)

data class AiChatTurnResult(
    val replyText: String,
    val suggestions: List<AiTrackSuggestion>
)

/**
 * Gemini music companion powered by Firebase AI Logic (`Firebase.ai`).
 * Primary: gemini-4-hydrogen (ThinkingLevel.LOW)
 * Fallback: gemini-3.5-flash-lite (ThinkingLevel.MINIMAL)
 * Uses 6144 maxOutputTokens & safe JSON parsing inside failover so responses never truncate or fail noisily.
 */
class AiMusicRecommendationService {

    private val chatSchema = Schema.obj(
        properties = mapOf(
            "replyText" to Schema.string(
                "Natural, helpful conversational reply strictly about music. Zero emojis. 2 to 4 concise sentences."
            ),
            "suggestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Exact real song title"),
                        "artist" to Schema.string("Primary recording artist"),
                        "genre" to Schema.string("Concise genre label"),
                        "year" to Schema.string("4-digit release year"),
                        "vibeTag" to Schema.string("2-word sonic mood label without emojis"),
                        "reason" to Schema.string("Concise 1-sentence reason why this track fits without emojis"),
                        "energyLevel" to Schema.string("Calm, Moderate, or High"),
                        "searchQuery" to Schema.string("Exact search query: Title Artist"),
                        "remixQuery" to Schema.string("Remix or alternate version query: Title Artist remix")
                    )
                ),
                description = "5 to 6 real, verifiable songs matching the conversation"
            )
        )
    )

    private val legacySchema = Schema.obj(
        properties = mapOf(
            "sessionTitle" to Schema.string("Short editorial playlist title (3-6 words)"),
            "curatorNote" to Schema.string("Concise 2-sentence explanation without emojis"),
            "suggestedMoodMix" to Schema.string("1-2 word search query"),
            "suggestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Exact song title"),
                        "artist" to Schema.string("Primary recording artist"),
                        "genre" to Schema.string("Genre label"),
                        "year" to Schema.string("Release year as 4 digits"),
                        "vibeTag" to Schema.string("Short 2-word vibe tag"),
                        "reason" to Schema.string("Specific 1-sentence reason why this song fits"),
                        "energyLevel" to Schema.string("Calm, Moderate, or High"),
                        "searchQuery" to Schema.string("Best search query: Title Artist"),
                        "remixQuery" to Schema.string("Remix query: Title Artist remix")
                    )
                ),
                description = "6 real, well-matched songs"
            )
        )
    )

    private fun buildChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chatSchema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Koraka Music Assistant, an articulate and warm music expert. " +
                        "RULES: " +
                        "1. Keep responses focused on music (songs, artists, albums, moods, genres, lyrics, playlists). " +
                        "2. Never use emojis or emoticons anywhere in your response. " +
                        "3. Write clear, helpful, natural prose without weird formatting or filler. " +
                        "4. Recommend 5 real songs in `suggestions` with accurate title, artist, searchQuery, and remixQuery. " +
                        "5. Reply strictly in the exact language specified in the prompt."
                )
            }
        )

    private fun buildLegacyModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = legacySchema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Koraka's music curator. Recommend REAL songs without emojis in the exact language requested."
                )
            }
        )

    // Primary: gemini-4-hydrogen with LOW thinking
    private val chatPrimary by lazy {
        buildChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    // Fallback: gemini-3.5-flash-lite with MINIMAL thinking
    private val chatFallback by lazy {
        buildChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val legacyPrimary by lazy {
        buildLegacyModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val legacyFallback by lazy {
        buildLegacyModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    suspend fun chatMusicAssistant(
        userMessage: String,
        history: List<AiChatTurnInput>,
        regionHint: String,
        likedArtists: List<String>,
        recentTitles: List<String>,
        responseLanguageName: String
    ): Result<AiChatTurnResult> {
        val prompt = buildString {
            appendLine("Output language strictly: $responseLanguageName.")
            appendLine("Listener region preference: $regionHint.")
            if (likedArtists.isNotEmpty()) {
                appendLine("Listener likes: ${likedArtists.distinct().take(6).joinToString(", ")}.")
            }
            if (recentTitles.isNotEmpty()) {
                appendLine("Recently played: ${recentTitles.distinct().take(6).joinToString(", ")}.")
            }
            if (history.isNotEmpty()) {
                appendLine("Conversation history:")
                history.takeLast(6).forEach { turn ->
                    val speaker = if (turn.isUser) "Listener" else "Assistant"
                    appendLine("$speaker: ${turn.text.take(260)}")
                }
            }
            appendLine("Listener message: ${userMessage.trim()}")
            appendLine("Reply naturally in $responseLanguageName with zero emojis and include 5 real songs matching this request.")
        }

        return try {
            val parsed = runWithFallback(chatPrimary, chatFallback) { model ->
                val raw = collectStreamText(model, prompt)
                parseChatTurnResult(extractJsonObject(raw))
            }
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI chat timed out", e)
            Result.failure(IllegalStateException("Permintaan AI habis waktu. Silakan coba kirim ulang."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI chat failed", e)
            Result.failure(IllegalStateException(formatUserError(e)))
        }
    }

    suspend fun recommendTracks(
        userPrompt: String,
        moodPreset: String,
        energyPreference: String,
        eraPreference: String,
        regionHint: String,
        likedArtists: List<String>,
        recentTitles: List<String>,
        responseLanguageName: String
    ): Result<AiRecommendationResult> {
        val prompt = buildString {
            appendLine("Respond strictly in: $responseLanguageName with zero emojis.")
            appendLine("Listener request: ${userPrompt.ifBlank { moodPreset }}")
            appendLine("Mood: $moodPreset | Energy: $energyPreference | Era: $eraPreference | Region: $regionHint")
            if (likedArtists.isNotEmpty()) {
                appendLine("Artists enjoyed: ${likedArtists.distinct().take(6).joinToString(", ")}")
            }
            if (recentTitles.isNotEmpty()) {
                appendLine("Recently played: ${recentTitles.distinct().take(6).joinToString(", ")}")
            }
            appendLine("Return 6 real song recommendations.")
        }

        return try {
            val parsed = runWithFallback(legacyPrimary, legacyFallback) { model ->
                val raw = collectStreamText(model, prompt)
                parseLegacyResult(extractJsonObject(raw))
            }
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Permintaan kurator AI habis waktu. Coba lagi."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(formatUserError(e)))
        }
    }

    private suspend fun collectStreamText(model: GenerativeModel, prompt: String): String {
        val sb = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) sb.append(delta)
        }
        val raw = sb.toString().trim()
        if (raw.isBlank()) {
            throw JSONException("Empty AI response")
        }
        return raw
    }

    private fun extractJsonObject(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.startsWith("```")) {
            cleaned = cleaned
                .removePrefix("```json")
                .removePrefix("```JSON")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        }
        val firstBrace = cleaned.indexOf('{')
        val lastBrace = cleaned.lastIndexOf('}')
        return if (firstBrace >= 0 && lastBrace > firstBrace) {
            cleaned.substring(firstBrace, lastBrace + 1)
        } else {
            cleaned
        }
    }

    private fun formatUserError(e: Exception): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("app check", ignoreCase = true) ->
                "Verifikasi App Check belum siap. Pastikan koneksi internet aktif dan buka ulang Koraka."
            msg.contains("network", ignoreCase = true) ||
                msg.contains("unable to resolve host", ignoreCase = true) ||
                msg.contains("connect", ignoreCase = true) ->
                "Koneksi internet tidak stabil. Periksa jaringan lalu coba lagi."
            else -> "Asisten AI sedang sibuk saat ini. Ketuk Coba Lagi beberapa detik lagi."
        }
    }

    private fun stripEmojis(input: String): String {
        val cleaned = buildString(input.length) {
            var i = 0
            while (i < input.length) {
                val cp = input.codePointAt(i)
                val charCount = Character.charCount(cp)
                val isEmojiRange = (cp in 0x1F300..0x1FAFF) ||
                    (cp in 0x2600..0x27BF) ||
                    (cp in 0xFE00..0xFE0F) ||
                    cp == 0x200D
                if (!isEmojiRange) {
                    appendCodePoint(cp)
                }
                i += charCount
            }
        }
        return cleaned.replace(Regex(" {2,}"), " ").trim()
    }

    private fun parseChatTurnResult(rawJson: String): AiChatTurnResult {
        val obj = JSONObject(rawJson)
        val reply = stripEmojis(obj.optString("replyText").trim())
        val list = parseSuggestionsArray(obj.optJSONArray("suggestions"))
        if (reply.isBlank() && list.isEmpty()) {
            throw JSONException("Blank parsed reply and empty suggestions")
        }
        val finalReply = reply.ifBlank {
            "Berikut beberapa pilihan lagu yang sesuai dengan seleramu."
        }
        return AiChatTurnResult(
            replyText = finalReply,
            suggestions = list
        )
    }

    private fun parseLegacyResult(rawJson: String): AiRecommendationResult {
        val obj = JSONObject(rawJson)
        return AiRecommendationResult(
            sessionTitle = stripEmojis(obj.optString("sessionTitle", "Mix Pilihan Koraka")).ifBlank { "Mix Pilihan Koraka" },
            curatorNote = stripEmojis(obj.optString("curatorNote", "")),
            suggestedMoodMix = stripEmojis(obj.optString("suggestedMoodMix", "chill")).ifBlank { "chill" },
            suggestions = parseSuggestionsArray(obj.optJSONArray("suggestions"))
        )
    }

    private fun parseSuggestionsArray(arr: org.json.JSONArray?): List<AiTrackSuggestion> {
        val list = mutableListOf<AiTrackSuggestion>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val title = stripEmojis(item.optString("title"))
                val artist = stripEmojis(item.optString("artist"))
                if (title.isBlank() || artist.isBlank()) continue
                val query = stripEmojis(item.optString("searchQuery")).ifBlank { "$title $artist" }
                val remix = stripEmojis(item.optString("remixQuery")).ifBlank { "$title $artist remix" }
                list.add(
                    AiTrackSuggestion(
                        title = title,
                        artist = artist,
                        genre = stripEmojis(item.optString("genre", "Music")),
                        year = stripEmojis(item.optString("year", "")),
                        vibeTag = stripEmojis(item.optString("vibeTag", "")),
                        reason = stripEmojis(item.optString("reason", "")),
                        energyLevel = stripEmojis(item.optString("energyLevel", "Moderate")),
                        searchQuery = query,
                        remixQuery = remix
                    )
                )
            }
        }
        return list
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException ||
            e is QuotaExceededException ||
            e is ResponseStoppedException ||
            e is SerializationException ||
            e is JSONException
        ) {
            return true
        }
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }
}
