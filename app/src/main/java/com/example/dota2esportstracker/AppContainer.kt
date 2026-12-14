package com.example.dota2esportstracker

import android.content.Context
import com.example.dota2esportstracker.data.api.OpenDotaApi
import com.example.dota2esportstracker.data.api.openDotaJson
import com.example.dota2esportstracker.data.db.AppDatabase
import com.example.dota2esportstracker.data.db.NotifiedEventDao
import com.example.dota2esportstracker.data.repository.FavoritesRepository
import com.example.dota2esportstracker.data.repository.LiveRepository
import com.example.dota2esportstracker.data.repository.MatchDetailRepository
import com.example.dota2esportstracker.data.repository.MatchesRepository
import com.example.dota2esportstracker.data.repository.SettingsRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Creates and holds the app's shared objects by hand, instead of using a
 * dependency injection framework such as Hilt.
 *
 * Everything is created with `by lazy`, so an object is built the first time it
 * is actually needed and then reused for the lifetime of the process.
 */
class AppContainer(private val context: Context) {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC)
                    )
                }
            }
            .build()
    }

    private val openDotaApi: OpenDotaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(openDotaJson.asConverterFactory(JSON_MEDIA_TYPE))
            .build()
            .create(OpenDotaApi::class.java)
    }

    val matchesRepository: MatchesRepository by lazy { MatchesRepository(openDotaApi) }

    val matchDetailRepository: MatchDetailRepository by lazy { MatchDetailRepository(openDotaApi) }

    val liveRepository: LiveRepository by lazy {
        LiveRepository(api = openDotaApi, matchesRepository = matchesRepository)
    }

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(context) }

    private val database: AppDatabase by lazy { AppDatabase.create(context) }

    /** Used by the background worker to avoid repeating a notification. */
    val notifiedEventDao: NotifiedEventDao by lazy { database.notifiedEventDao() }

    val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepository(
            api = openDotaApi,
            teamDao = database.favoriteTeamDao(),
            playerDao = database.favoritePlayerDao(),
        )
    }

    private companion object {
        const val BASE_URL = "https://api.opendota.com/api/"
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }
}
