package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AudioSettingsRepository
import com.example.data.local.MusicDatabase
import com.example.data.remote.AiMusicRecommendationService
import com.example.data.remote.AudiusApiService
import com.example.data.remote.DeezerApiService
import com.example.data.remote.GitHubUpdateChecker
import com.example.data.remote.LrcLibApiService
import com.example.data.remote.LyricsOvhApiService
import com.example.data.remote.LyricsTranslator
import com.example.data.remote.YouTubeDataApiService
import com.example.data.repository.CloudSyncRepository
import com.example.data.repository.MusicRepository
import com.example.data.repository.SocialChatRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "KorakaMusic/1.3 (Android)")
                .header("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        })
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val deezerApi = retrofit("https://api.deezer.com/").create(DeezerApiService::class.java)
    private val audiusApi = retrofit("https://api.audius.co/").create(AudiusApiService::class.java)
    private val lrcLibApi = retrofit("https://lrclib.net/").create(LrcLibApiService::class.java)
    private val lyricsOvhApi = retrofit("https://api.lyrics.ovh/").create(LyricsOvhApiService::class.java)
    private val youTubeApi = retrofit("https://www.googleapis.com/youtube/v3/").create(YouTubeDataApiService::class.java)
    private val lyricsTranslator = LyricsTranslator(okHttpClient)

    private val database: MusicDatabase = Room.databaseBuilder(
        appContext,
        MusicDatabase::class.java,
        "koraka_music_db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    val repository = MusicRepository(
        deezerApi = deezerApi,
        audiusApi = audiusApi,
        lrcLibApi = lrcLibApi,
        lyricsOvhApi = lyricsOvhApi,
        youTubeApi = youTubeApi,
        lyricsTranslator = lyricsTranslator,
        dao = database.musicDao()
    )

    val audioSettingsRepository = AudioSettingsRepository(appContext)
    val cloudSyncRepository = CloudSyncRepository(appContext)
    val socialChatRepository = SocialChatRepository(appContext)
    val aiMusicService = AiMusicRecommendationService()
    val gitHubUpdateChecker = GitHubUpdateChecker(okHttpClient)
}
