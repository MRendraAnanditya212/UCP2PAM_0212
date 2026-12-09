package com.example.ucp2.feature.hewan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.core.datastore.SessionDataStore
import com.example.ucp2.feature.hewan.data.Hewan
import com.example.ucp2.feature.hewan.data.HewanRepository
import com.example.ucp2.feature.hewan.domain.HewanFilterHelper
import com.example.ucp2.feature.hewan.domain.HewanStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State UI untuk layar Beranda Katalog Hewan ([HomeScreen]).
 */
data class HewanListUiState(
    val isLoading: Boolean = false,
    val allItems: List<Hewan> = emptyList(),
    val filteredItems: List<Hewan> = emptyList(),
    val stats: HewanStats = HewanStats(),
    val searchQuery: String = "",
    val selectedJenis: String? = null,
    val selectedStatus: String? = null,
    val availableJenis: List<String> = emptyList(),
    val errorMessage: String? = null
) {
    /** Jumlah filter aktif selain kata kunci pencarian. */
    val activeFilterCount: Int
        get() = listOfNotNull(selectedJenis, selectedStatus).size
}

/**
 * ViewModel untuk katalog hewan pada [HomeScreen].
 * Menangani pengambilan data dari server serta pencarian dan filter di sisi klien.
 */
class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val sessionDataStore: SessionDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())

    /** State reaktif katalog hewan yang diamati oleh [HomeScreen]. */
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    init {
        loadHewan()
    }

    /** Memuat ulang daftar hewan dari endpoint `GET /api/v1/hewan`. */
    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getAllHewan()
            result.fold(
                onSuccess = { items ->
                    _uiState.update { current ->
                        applyFilterAndStats(
                            state = current.copy(
                                isLoading = false,
                                allItems = items,
                                availableJenis = HewanFilterHelper.availableJenisOptions(items)
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat data hewan."
                        )
                    }
                }
            )
        }
    }

    /** Memperbarui kata kunci pencarian (`nama` atau `jenis`) secara real-time. */
    fun onSearchQueryChange(query: String) {
        _uiState.update { current ->
            applyFilterAndStats(current.copy(searchQuery = query))
        }
    }

    /** Menerapkan filter jenis dan status dari `ModalBottomSheet`. */
    fun applyFilters(jenis: String?, status: String?) {
        _uiState.update { current ->
            applyFilterAndStats(
                current.copy(
                    selectedJenis = jenis,
                    selectedStatus = status
                )
            )
        }
    }

    /** Mengatur ulang seluruh filter jenis dan status. */
    fun resetFilters() {
        applyFilters(jenis = null, status = null)
    }

    /** Menghapus sesi JWT pengguna saat logout dikonfirmasi. */
    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            sessionDataStore.clearSession()
            onComplete()
        }
    }

    private fun applyFilterAndStats(state: HewanListUiState): HewanListUiState {
        val filtered = HewanFilterHelper.filter(
            items = state.allItems,
            query = state.searchQuery,
            selectedJenis = state.selectedJenis,
            selectedStatus = state.selectedStatus
        )
        val stats = HewanFilterHelper.computeStats(state.allItems)
        return state.copy(filteredItems = filtered, stats = stats)
    }

    companion object {
        /** Factory untuk menginstansiasi [HewanListViewModel]. */
        fun provideFactory(
            hewanRepository: HewanRepository,
            sessionDataStore: SessionDataStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HewanListViewModel(hewanRepository, sessionDataStore) as T
            }
        }
    }
}
