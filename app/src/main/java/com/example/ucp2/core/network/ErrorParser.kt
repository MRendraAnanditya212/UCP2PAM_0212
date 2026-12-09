package com.example.ucp2.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

/**
 * Representasi item error validasi dari express-validator pada backend `ternak-be`.
 */
@Serializable
data class ValidationErrorItem(
    val msg: String = "",
    val path: String = ""
)

/**
 * Struktur JSON respon error standar dari backend `ternak-be`.
 */
@Serializable
data class BackendErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

/**
 * Utilitas untuk mem-parsing pesan error dari Retrofit [HttpException] maupun error jaringan
 * menjadi pesan berbahasa Indonesia yang ramah bagi pengguna.
 */
object ErrorParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Mengubah [Throwable] menjadi pesan error yang siap ditampilkan di UI.
     */
    fun parseThrowable(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                val rawBody = throwable.response()?.errorBody()?.string()
                parseErrorBody(rawBody, throwable.code())
            }
            is IOException -> "Tidak dapat terhubung ke server. Pastikan backend aktif di port 3000."
            else -> throwable.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Terjadi kesalahan yang tidak diketahui."
        }
    }

    /**
     * Mem-parsing string JSON error body dari backend `ternak-be`.
     * Mendukung format `{ "message": "..." }` maupun `{ "errors": [ { "msg": "..." } ] }`.
     *
     * @param errorBody Isi JSON dari errorBody HTTP.
     * @param statusCode Kode status HTTP sebagai fallback apabila body kosong atau tidak valid.
     */
    fun parseErrorBody(errorBody: String?, statusCode: Int): String {
        if (!errorBody.isNullOrBlank()) {
            try {
                val parsed = json.decodeFromString<BackendErrorResponse>(errorBody)
                val firstValidationMsg = parsed.errors
                    ?.mapNotNull { it.msg.takeIf(String::isNotBlank) }
                    ?.joinToString("\n")
                if (!firstValidationMsg.isNullOrBlank()) {
                    return firstValidationMsg
                }
                if (!parsed.message.isNullOrBlank()) {
                    return parsed.message
                }
            } catch (_: Exception) {
                // Abaikan error parsing JSON dan gunakan pesan fallback berdasarkan statusCode
            }
        }

        return when (statusCode) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang dimasukkan."
            401 -> "Email atau password salah, atau akses ditolak."
            403 -> "Sesi tidak valid atau telah kedaluwarsa."
            404 -> "Data tidak ditemukan."
            500 -> "Terjadi gangguan pada server."
            else -> "Gagal memproses permintaan (HTTP $statusCode)."
        }
    }
}
