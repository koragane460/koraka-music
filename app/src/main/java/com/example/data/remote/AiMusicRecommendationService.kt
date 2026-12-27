package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "AiMusicService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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
    val searchQuery: String
)

data class AiRecommendationResult(
    val sessionTitle: String,
    val curatorNote: String,
    val suggestedMoodMix: String,
    val suggestions: List<AiTrackSuggestion>
)

/**
 * Real Gemini-powered music curator via Firebase AI Logic (zero API keys required).
 * Uses gemini-4-hydrogen (ThinkingLevel.LOW) with automatic failover to gemini-3.5-flash-lite (MINIMAL).
 */
class AiMusicRecommendationService {

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "sessionTitle" to Schema.string("Short editorial playlist title (3-6 words)"),
            "curatorNote" to Schema.string("Concise 2-sentence explanation of the musical direction and sonic thread"),
            "suggestedMoodMix" to Schema.string("1-2 word search query suitable for a continuous mix"),
            "suggestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Exact song title"),
                        "artist" to Schema.string("Primary recording artist"),
                        "genre" to Schema.string("Genre label"),
                        "year" to Schema.string("Release year as 4 digits"),
                        "vibeTag" to Schema.string("Short 2-word vibe tag e.g. Warm Analog"),
                        "reason" to Schema.string("Specific 1-2 sentence explanation why this song fits the user prompt"),
                        "energyLevel" to Schema.string("Calm, Moderate, or High"),
                        "searchQuery" to Schema.string("Best search query: Title Artist")
                    )
                ),
                description = "6 to 8 real, well-matched songs"
            )
        )
    )

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = responseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Koraka's music curator. Recommend REAL, verifiable, well-crafted songs " +
                        "that precisely match the listener's mood, activity, language preference, and taste history. " +
                        "Write natural, restrained, knowledgeable editorial notes — avoid generic hype, clichés, or emojis. " +
                        "Always respond strictly in the language requested by the user prompt."
                )
            }
        )

    private val primaryModel by lazy {
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
            appendLine("Respond strictly in: $responseLanguageName.")
            appendLine("Listener request: ${userPrompt.ifBlank { moodPreset }}")
            appendLine("Mood / context: $moodPreset")
            appendLine("Desired energy: $energyPreference")
            appendLine("Preferred era: $eraPreference")
            appendLine("Regional catalog hint: $regionHint")
            if (likedArtists.isNotEmpty()) {
                appendLine("Artists the listener enjoys: ${likedArtists.distinct().take(8).joinToString(", ")}")
            }
            if (recentTitles.isNotEmpty()) {
                appendLine("Recently played (avoid exact repeats): ${recentTitles.distinct().take(8).joinToString(", ")}")
            }
            appendLine("Return 7 real song recommendations with thoughtful, specific reasons.")
        }

        return try {
            val rawJson = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        sb.append(delta)
                    }
                }
                sb.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI mengembalikan respons kosong."))
            }
            Result.success(parseResult(rawJson))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI recommendation timed out after fallback", e)
            Result.failure(IllegalStateException("Permintaan AI melewati batas waktu. Coba lagi sebentar."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI recommendation failed", e)
            Result.failure(e)
        }
    }

    private fun parseResult(rawJson: String): AiRecommendationResult {
        val obj = JSONObject(rawJson)
        val arr = obj.optJSONArray("suggestions")
        val list = mutableListOf<AiTrackSuggestion>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val title = item.optString("title").trim()
                val artist = item.optString("artist").trim()
                if (title.isBlank() || artist.isBlank()) continue
                list.add(
                    AiTrackSuggestion(
                        title = title,
                        artist = artist,
                        genre = item.optString("genre", "Music").trim(),
                        year = item.optString("year", "").trim(),
                        vibeTag = item.optString("vibeTag", "").trim(),
                        reason = item.optString("reason", "").trim(),
                        energyLevel = item.optString("energyLevel", "Moderate").trim(),
                        searchQuery = item.optString("searchQuery").ifBlank { "$title $artist" }.trim()
                    )
                )
            }
        }
        return AiRecommendationResult(
            sessionTitle = obj.optString("sessionTitle", "Kurasi Personal").trim(),
            curatorNote = obj.optString("curatorNote", "").trim(),
            suggestedMoodMix = obj.optString("suggestedMoodMix", "chill").trim(),
            suggestions = list
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
