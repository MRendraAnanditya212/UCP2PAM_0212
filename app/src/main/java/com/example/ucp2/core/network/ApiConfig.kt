package com.example.ucp2.core.network

import com.example.ucp2.BuildConfig
import com.example.ucp2.core.datastore.SessionDataStore
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Konfigurasi Retrofit dan OkHttpClient untuk berkomunikasi dengan backend `ternak-be`.
 * Menggunakan `http://10.0.2.2:3000/api/v1/` agar Android Emulator dapat mengakses localhost komputer.
 */
object ApiConfig {

    /** Base URL backend Express untuk Android Emulator (port 3000). */
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    /**
     * Membangun instance [Retrofit] lengkap dengan [AuthInterceptor] dan `kotlinx-serialization-converter`.
     */
    fun createRetrofit(
        sessionDataStore: SessionDataStore,
        unauthorizedEventBus: UnauthorizedEventBus
    ): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionDataStore, unauthorizedEventBus))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }
}
