package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class ITunesSearchResponse(
    val resultCount: Int = 0,
    val results: List<ITunesTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ITunesTrackDto(
    val wrapperType: String? = null,
    val kind: String? = null,
    val trackId: Long? = null,
    val collectionId: Long? = null,
    val artistId: Long? = null,
    val trackName: String? = null,
    val collectionName: String? = null,
    val artistName: String? = null,
    val artworkUrl100: String? = null,
    val artworkUrl60: String? = null,
    val previewUrl: String? = null,
    val trackViewUrl: String? = null,
    val collectionViewUrl: String? = null,
    val primaryGenreName: String? = null,
    val releaseDate: String? = null,
    val trackTimeMillis: Long? = null,
    val trackNumber: Int? = null,
    val trackCount: Int? = null
)

interface ITunesApiService {
    @GET("search")
    suspend fun searchSongs(
        @Query("term") term: String,
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("country") country: String = "ID",
        @Query("limit") limit: Int = 25
    ): ITunesSearchResponse

    @GET("search")
    suspend fun searchAlbums(
        @Query("term") term: String,
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "album",
        @Query("country") country: String = "ID",
        @Query("limit") limit: Int = 20
    ): ITunesSearchResponse

    @GET("lookup")
    suspend fun lookupAlbumTracks(
        @Query("id") collectionId: String,
        @Query("entity") entity: String = "song"
    ): ITunesSearchResponse
}
