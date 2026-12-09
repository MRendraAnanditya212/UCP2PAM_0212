package com.example.ucp2.feature.auth.data

import com.example.ucp2.core.datastore.SessionDataStore
import com.example.ucp2.core.network.ErrorParser

/**
 * Repository otentikasi yang menjembatani [AuthApiService] dan [SessionDataStore].
 * Bertanggung jawab melakukan login, registrasi, dan menyimpan sesi JWT secara aman.
 */
class AuthRepository(
    private val authApiService: AuthApiService,
    private val sessionDataStore: SessionDataStore
) {

    /**
     * Mengirim kredensial login ke server dan menyimpan token JWT ke DataStore jika berhasil.
     */
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = authApiService.login(LoginRequest(email.trim(), password))
            val user = response.user
            if (response.token.isBlank()) {
                return Result.failure(IllegalStateException("Token JWT tidak ditemukan pada respon server."))
            }
            sessionDataStore.saveSession(
                token = response.token,
                userId = user?.id.orEmpty(),
                username = user?.username.orEmpty()
            )
            Result.success(response)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }

    /**
     * Mendaftarkan akun baru melalui endpoint register.
     */
    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = authApiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            Result.success(response)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }

    /**
     * Menghapus sesi pengguna dari DataStore saat logout.
     */
    suspend fun logout() {
        sessionDataStore.clearSession()
    }
}
