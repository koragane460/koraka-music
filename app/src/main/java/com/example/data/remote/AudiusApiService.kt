package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AudiusTrackListResponse(
    val data: List<AudiusTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AudiusTrackDto(
    val id: String? = null,
    val title: String? = null,
    val duration: Int = 0,
    val genre: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    val permalink: String? = null,
    val artwork: AudiusArtworkDto? = null,
    val user: AudiusUserDto? = null,
    @Json(name = "is_streamable") val isStreamable: Boolean = true
)

@JsonClass(generateAdapter = true)
data class AudiusArtworkDto(
    @Json(name = "150x150") val small: String? = null,
    @Json(name = "480x480") val medium: String? = null,
    @Json(name = "1000x1000") val large: String? = null
)

@JsonClass(generateAdapter = true)
data class AudiusUserDto(
    val id: String? = null,
    val name: String? = null,
    val handle: String? = null,
    @Json(name = "profile_picture") val profilePicture: AudiusArtworkDto? = null
)

interface AudiusApiService {
    @GET("v1/tracks/trending")
    suspend fun getTrendingTracks(
        @Query("genre") genre: String? = null,
        @Query("time") time: String = "week",
        @Query("limit") limit: Int = 25,
        @Query("app_name") appName: String = "KorakaMusic"
    ): AudiusTrackListResponse

    @GET("v1/tracks/search")
    suspend fun searchTracks(
        @Query("query") query: String,
        @Query("limit") limit: Int = 25,
        @Query("app_name") appName: String = "KorakaMusic"
    ): AudiusTrackListResponse
}
