package com.example.ucp2

import android.app.Application
import com.example.ucp2.core.datastore.SessionDataStore
import com.example.ucp2.core.network.ApiConfig
import com.example.ucp2.core.network.UnauthorizedEventBus
import com.example.ucp2.feature.auth.data.AuthApiService
import com.example.ucp2.feature.auth.data.AuthRepository
import com.example.ucp2.feature.hewan.data.HewanApiService
import com.example.ucp2.feature.hewan.data.HewanRepository

/**
 * Container dependensi aplikasi TernakKU yang menginisialisasi DataStore,
 * Retrofit, AuthInterceptor, dan Repository secara terpusat.
 */
class TernakKuApplication : Application() {

    /** Pengelola token JWT berbasis Jetpack DataStore Preferences. */
    val sessionDataStore: SessionDataStore by lazy {
        SessionDataStore(applicationContext)
    }

    /** Pemancar event auto-logout saat server mengembalikan HTTP 401 atau 403. */
    val unauthorizedEventBus: UnauthorizedEventBus by lazy {
        UnauthorizedEventBus()
    }

    private val retrofit by lazy {
        ApiConfig.createRetrofit(
            sessionDataStore = sessionDataStore,
            unauthorizedEventBus = unauthorizedEventBus
        )
    }

    /** Repository otentikasi (Login & Register). */
    val authRepository: AuthRepository by lazy {
        AuthRepository(
            authApiService = retrofit.create(AuthApiService::class.java),
            sessionDataStore = sessionDataStore
        )
    }

    /** Repository CRUDS katalog hewan ternak. */
    val hewanRepository: HewanRepository by lazy {
        HewanRepository(
            hewanApiService = retrofit.create(HewanApiService::class.java)
        )
    }
}
