package com.example.ucp2.feature.hewan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.feature.hewan.data.Hewan
import com.example.ucp2.feature.hewan.data.HewanRepository
import com.example.ucp2.feature.hewan.data.HewanRequest
import com.example.ucp2.feature.hewan.domain.HewanValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State UI untuk layar Detail dan Form Tambah/Edit Hewan.
 */
data class HewanDetailFormUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val hewan: Hewan? = null,
    val errorMessage: String? = null,
    val isActionSuccess: Boolean = false,
    val actionMessage: String? = null
)

/**
 * ViewModel bersama untuk layar Detail ([HewanDetailScreen]) dan Form ([HewanFormScreen]).
 * Menangani pengambilan detail berdasarkan ID, tambah data, ubah data, serta hapus data.
 */
class HewanFormViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailFormUiState())

    /** State reaktif untuk layar detail dan form hewan. */
    val uiState: StateFlow<HewanDetailFormUiState> = _uiState.asStateFlow()

    /** Memuat detail hewan berdasarkan [hewanId] dari endpoint `GET /api/v1/hewan/{id}`. */
    fun loadDetail(hewanId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getHewanById(hewanId)
            result.fold(
                onSuccess = { hewan ->
                    _uiState.update { it.copy(isLoading = false, hewan = hewan) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat detail hewan."
                        )
                    }
                }
            )
        }
    }

    /**
     * Memvalidasi lalu menyimpan data hewan baru (`editingId == null`) atau
     * memperbarui data hewan yang ada (`editingId != null`).
     */
    fun saveHewan(
        editingId: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = HewanValidator.validate(
            nama = nama,
            jenis = jenis,
            tanggalLahir = tanggalLahir,
            hargaText = hargaText,
            status = status
        )
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = hargaText.trim().toInt(),
            status = status.lowercase()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (editingId == null) {
                hewanRepository.createHewan(request)
            } else {
                hewanRepository.updateHewan(editingId, request)
            }
            result.fold(
                onSuccess = { saved ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            hewan = saved,
                            isActionSuccess = true,
                            actionMessage = if (editingId == null) {
                                "Hewan berhasil ditambahkan!"
                            } else {
                                "Data hewan berhasil diperbarui!"
                            }
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menyimpan data hewan."
                        )
                    }
                }
            )
        }
    }

    /** Menghapus data hewan berdasarkan [hewanId] (`DELETE /api/v1/hewan/{id}`). */
    fun deleteHewan(hewanId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = hewanRepository.deleteHewan(hewanId)
            result.fold(
                onSuccess = { message ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isActionSuccess = true,
                            actionMessage = message
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menghapus data hewan."
                        )
                    }
                }
            )
        }
    }

    /** Mengatur ulang flag sukses/error setelah ditangani oleh navigasi UI. */
    fun clearStatus() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                isActionSuccess = false,
                actionMessage = null
            )
        }
    }

    companion object {
        /** Factory untuk menginstansiasi [HewanFormViewModel]. */
        fun provideFactory(hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanFormViewModel(hewanRepository) as T
                }
            }
    }
}
