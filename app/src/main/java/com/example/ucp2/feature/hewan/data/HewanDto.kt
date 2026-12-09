package com.example.ucp2.feature.hewan.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.util.Locale

/**
 * DTO data hewan ternak yang diterima dari REST API `ternak-be`.
 */
@Serializable
data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Payload JSON untuk endpoint `POST /api/v1/hewan` dan `PUT /api/v1/hewan/{id}`.
 */
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Int,
    val status: String
)

/**
 * Respon JSON untuk daftar hewan (`GET /api/v1/hewan`).
 */
@Serializable
data class HewanListResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: List<HewanDto> = emptyList()
)

/**
 * Respon JSON untuk satu item hewan (`GET/POST/PUT /api/v1/hewan`).
 */
@Serializable
data class HewanSingleResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: HewanDto? = null
)

/**
 * Respon JSON untuk penghapusan hewan (`DELETE /api/v1/hewan/{id}`).
 */
@Serializable
data class DeleteHewanResponse(
    val success: Boolean = true,
    val message: String = ""
)

/**
 * Model domain Hewan yang digunakan oleh layer UI dan ViewModel TernakKU.
 */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String,
    val harga: Int,
    val status: String
) {
    /** Mengembalikan true jika status ternak masih tersedia untuk dijual. */
    val isTersedia: Boolean get() = status.equals("tersedia", ignoreCase = true)

    /** Format harga Rupiah penuh, misalnya `Rp 4.500.000`. */
    val formattedHarga: String get() = formatRupiah(harga)
}

/** Mengubah [HewanDto] menjadi model domain [Hewan]. */
fun HewanDto.toDomain(): Hewan = Hewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.orEmpty(),
    harga = harga,
    status = status.lowercase()
)

/**
 * Memformat nilai integer menjadi format mata uang Rupiah penuh (tanpa desimal).
 */
fun formatRupiah(amount: Int): String {
    val localeId = Locale("in", "ID")
    val formatter = NumberFormat.getNumberInstance(localeId)
    return "Rp ${formatter.format(amount)}"
}
