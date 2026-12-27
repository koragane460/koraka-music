package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class AppleRssResponse(
    val feed: AppleRssFeed? = null
)

@JsonClass(generateAdapter = true)
data class AppleRssFeed(
    val title: String? = null,
    val results: List<AppleRssTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AppleRssTrackDto(
    val id: String,
    val name: String,
    val artistName: String,
    val artistId: String? = null,
    val artworkUrl100: String? = null,
    val releaseDate: String? = null,
    val url: String? = null,
    val genres: List<AppleRssGenreDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AppleRssGenreDto(
    val name: String = ""
)

interface AppleChartsApiService {
    @GET("api/v2/{country}/music/most-played/25/songs.json")
    suspend fun getTopSongsChart(
        @Path("country") country: String = "id"
    ): AppleRssResponse
}
