package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val publishedAt: String,
    val hasUpdate: Boolean,
    val currentVersion: String
)

/**
 * Checks GitHub Releases API for newer versions of Koraka.
 * Default repository can be configured by the user in Settings -> Pembaruan.
 */
class GitHubUpdateChecker(private val okHttpClient: OkHttpClient) {

    suspend fun checkLatestRelease(repoSlug: String): Result<GitHubReleaseInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val cleaned = repoSlug.trim()
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .trim('/')
            require(cleaned.contains('/') && cleaned.split('/').size >= 2) {
                "Format repositori harus owner/nama-repo"
            }
            val ownerRepo = cleaned.split('/').take(2).joinToString("/")
            val url = "https://api.github.com/repos/$ownerRepo/releases/latest"

            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "KorakaMusic/${BuildConfig.VERSION_NAME}")
                .build()

            okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val msg = when (resp.code) {
                        404 -> "Belum ada rilis publik di $ownerRepo"
                        403 -> "Batas permintaan GitHub tercapai, coba lagi nanti"
                        else -> "GitHub mengembalikan kode ${resp.code}"
                    }
                    error(msg)
                }
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                val tag = json.optString("tag_name").ifBlank { json.optString("name") }
                val title = json.optString("name").ifBlank { tag }
                val notes = json.optString("body").ifBlank { "Pembaruan performa dan perbaikan terbaru." }
                val htmlUrl = json.optString("html_url").ifBlank { "https://github.com/$ownerRepo/releases" }
                val published = json.optString("published_at").take(10)

                val assets = json.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name").lowercase()
                        if (name.endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                            break
                        }
                    }
                }

                val current = BuildConfig.VERSION_NAME
                GitHubReleaseInfo(
                    tagName = tag,
                    title = title,
                    notes = notes,
                    htmlUrl = htmlUrl,
                    apkDownloadUrl = apkUrl,
                    publishedAt = published,
                    hasUpdate = isRemoteNewer(current, tag),
                    currentVersion = current
                )
            }
        }
    }

    private fun isRemoteNewer(currentRaw: String, remoteRaw: String): Boolean {
        val current = parseVersionParts(currentRaw)
        val remote = parseVersionParts(remoteRaw)
        val maxLen = maxOf(current.size, remote.size)
        for (i in 0 until maxLen) {
            val c = current.getOrElse(i) { 0 }
            val r = remote.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val clean = raw.trim().removePrefix("v").removePrefix("V")
        return Regex("\\d+").findAll(clean).mapNotNull { it.value.toIntOrNull() }.toList()
    }
}
