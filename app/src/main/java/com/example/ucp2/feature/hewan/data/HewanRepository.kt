package com.example.ucp2.feature.hewan.data

import com.example.ucp2.core.network.ErrorParser

/**
 * Repository katalog hewan yang menangani operasi CRUDS ke [HewanApiService]
 * serta mengonversi error HTTP/jaringan menjadi pesan yang jelas melalui [ErrorParser].
 */
class HewanRepository(
    private val hewanApiService: HewanApiService
) {

    /** Mengambil seluruh data hewan dari server. */
    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = hewanApiService.getAllHewan()
            Result.success(response.data.map { it.toDomain() })
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }

    /** Mengambil detail satu hewan berdasarkan [id]. */
    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = hewanApiService.getHewanById(id)
            val dto = response.data
                ?: return Result.failure(IllegalStateException("Data hewan tidak ditemukan."))
            Result.success(dto.toDomain())
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }

    /** Menambahkan hewan baru ke katalog server. */
    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = hewanApiService.createHewan(request)
            val dto = response.data
                ?: return Result.failure(IllegalStateException("Respon server tidak berisi data hewan."))
            Result.success(dto.toDomain())
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }

    /** Memperbarui data hewan dengan [id] tertentu. */
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = hewanApiService.updateHewan(id, request)
            val dto = response.data
                ?: return Result.failure(IllegalStateException("Respon server tidak berisi data hewan."))
            Result.success(dto.toDomain())
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }

    /** Menghapus data hewan dengan [id] tertentu. */
    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = hewanApiService.deleteHewan(id)
            Result.success(response.message.ifBlank { "Data hewan berhasil dihapus." })
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ErrorParser.parseThrowable(t), t))
        }
    }
}
