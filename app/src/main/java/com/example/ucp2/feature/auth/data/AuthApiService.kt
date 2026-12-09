package com.example.ucp2.feature.auth.data

import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Kontrak endpoint otentikasi Retrofit sesuai REST API `ternak-be`.
 */
interface AuthApiService {

    /**
     * Melakukan login pengguna menggunakan email dan password untuk memperoleh JWT token.
     */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    /**
     * Mendaftarkan akun pengguna baru ke sistem TernakKU.
     */
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse
}
