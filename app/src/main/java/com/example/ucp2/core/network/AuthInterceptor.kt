package com.example.ucp2.core.network

import com.example.ucp2.core.datastore.SessionDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor sebagai layer keamanan kedua (Authorization).
 * Menyisipkan header `Authorization: Bearer <token>` pada setiap request terproteksi
 * dan memantau respon HTTP 401/403 untuk memicu logout paksa.
 *
 * @property sessionDataStore Sumber token JWT dari Jetpack DataStore.
 * @property unauthorizedEventBus Pemancar event saat server menolak token (401/403).
 */
class AuthInterceptor(
    private val sessionDataStore: SessionDataStore,
    private val unauthorizedEventBus: UnauthorizedEventBus
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Endpoint auth (/auth/login dan /auth/register) tidak membutuhkan header Bearer token
        val isAuthEndpoint = path.contains("/auth/login") || path.contains("/auth/register")

        val token = if (isAuthEndpoint) {
            null
        } else {
            runBlocking { sessionDataStore.getToken() }
        }

        val requestWithAuth = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(requestWithAuth)

        // Jika endpoint terproteksi mengembalikan 401 atau 403, bersihkan sesi dan paksa logout
        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { sessionDataStore.clearSession() }
            unauthorizedEventBus.emitUnauthorized(
                "Sesi Anda telah berakhir. Silakan login kembali."
            )
        }

        return response
    }
}
