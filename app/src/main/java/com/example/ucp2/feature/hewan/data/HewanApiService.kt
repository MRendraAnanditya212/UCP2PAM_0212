package com.example.ucp2.feature.hewan.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Kontrak endpoint CRUDS hewan ternak Retrofit sesuai REST API `ternak-be`.
 * Seluruh endpoint otomatis disisipi header `Authorization: Bearer <token>` oleh AuthInterceptor.
 */
interface HewanApiService {

    /** Mengambil seluruh daftar hewan ternak dari server. */
    @GET("hewan")
    suspend fun getAllHewan(): HewanListResponse

    /** Mengambil detail satu hewan berdasarkan ID. */
    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanSingleResponse

    /** Menambahkan data hewan ternak baru. */
    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): HewanSingleResponse

    /** Memperbarui data hewan ternak berdasarkan ID. */
    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): HewanSingleResponse

    /** Menghapus data hewan ternak berdasarkan ID. */
    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): DeleteHewanResponse
}
