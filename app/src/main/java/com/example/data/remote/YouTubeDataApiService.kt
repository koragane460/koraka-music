package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class YouTubeSearchResponse(
    val items: List<YouTubeSearchItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YouTubeSearchItemDto(
    val id: YouTubeVideoIdDto? = null,
    val snippet: YouTubeSnippetDto? = null
)

@JsonClass(generateAdapter = true)
data class YouTubeVideoIdDto(
    val videoId: String? = null
)

@JsonClass(generateAdapter = true)
data class YouTubeSnippetDto(
    val title: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnailsDto? = null
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbnailsDto(
    val default: YouTubeThumbnailDto? = null,
    val medium: YouTubeThumbnailDto? = null,
    val high: YouTubeThumbnailDto? = null
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbnailDto(
    val url: String? = null
)

interface YouTubeDataApiService {
    @GET("search")
    suspend fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("videoCategoryId") videoCategoryId: String = "10",
        @Query("videoEmbeddable") videoEmbeddable: String = "true",
        @Query("videoSyndicated") videoSyndicated: String = "true",
        @Query("maxResults") maxResults: Int = 5,
        @Query("q") query: String,
        @Query("key") apiKey: String
    ): YouTubeSearchResponse
}
