package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class DeezerTracksResponse(
    val data: List<DeezerTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DeezerArtistsResponse(
    val data: List<DeezerArtistDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DeezerAlbumsResponse(
    val data: List<DeezerAlbumDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DeezerChartResponse(
    val tracks: DeezerTracksResponse? = null,
    val artists: DeezerArtistsResponse? = null,
    val albums: DeezerAlbumsResponse? = null
)

@JsonClass(generateAdapter = true)
data class DeezerTrackDto(
    val id: Long,
    val title: String,
    val duration: Int = 0,
    val preview: String? = null,
    val link: String? = null,
    val artist: DeezerArtistRefDto? = null,
    val album: DeezerAlbumRefDto? = null
)

@JsonClass(generateAdapter = true)
data class DeezerArtistRefDto(
    val id: Long = 0,
    val name: String = "",
    @Json(name = "picture_medium") val pictureMedium: String? = null,
    @Json(name = "picture_big") val pictureBig: String? = null
)

@JsonClass(generateAdapter = true)
data class DeezerAlbumRefDto(
    val id: Long = 0,
    val title: String = "",
    @Json(name = "cover_medium") val coverMedium: String? = null,
    @Json(name = "cover_big") val coverBig: String? = null,
    @Json(name = "cover_xl") val coverXl: String? = null
)

@JsonClass(generateAdapter = true)
data class DeezerAlbumDto(
    val id: Long,
    val title: String,
    @Json(name = "nb_tracks") val nbTracks: Int = 0,
    @Json(name = "cover_medium") val coverMedium: String? = null,
    @Json(name = "cover_big") val coverBig: String? = null,
    @Json(name = "cover_xl") val coverXl: String? = null,
    val artist: DeezerArtistRefDto? = null
)

@JsonClass(generateAdapter = true)
data class DeezerArtistDto(
    val id: Long,
    val name: String,
    @Json(name = "nb_album") val nbAlbum: Int = 0,
    @Json(name = "nb_fan") val nbFan: Int = 0,
    @Json(name = "picture_medium") val pictureMedium: String? = null,
    @Json(name = "picture_big") val pictureBig: String? = null
)

interface DeezerApiService {
    @GET("chart/0")
    suspend fun getGlobalChart(
        @Query("limit") limit: Int = 20
    ): DeezerChartResponse

    @GET("search")
    suspend fun searchTracks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 25
    ): DeezerTracksResponse

    @GET("search/album")
    suspend fun searchAlbums(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): DeezerAlbumsResponse

    @GET("search/artist")
    suspend fun searchArtists(
        @Query("q") query: String,
        @Query("limit") limit: Int = 18
    ): DeezerArtistsResponse

    @GET("album/{id}/tracks")
    suspend fun getAlbumTracks(
        @Path("id") albumId: String,
        @Query("limit") limit: Int = 50
    ): DeezerTracksResponse

    @GET("artist/{id}/top")
    suspend fun getArtistTopTracks(
        @Path("id") artistId: String,
        @Query("limit") limit: Int = 20
    ): DeezerTracksResponse

    @GET("artist/{id}")
    suspend fun getArtistDetail(
        @Path("id") artistId: String
    ): DeezerArtistDto

    @GET("artist/{id}/albums")
    suspend fun getArtistAlbums(
        @Path("id") artistId: String,
        @Query("limit") limit: Int = 15
    ): DeezerAlbumsResponse
}
