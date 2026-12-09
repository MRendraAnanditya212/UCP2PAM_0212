package com.example.ucp2.feature.hewan.domain

import com.example.ucp2.feature.hewan.data.Hewan

/**
 * Ringkasan statistik katalog ternak yang ditampilkan pada kartu ringkasan beranda.
 */
data class HewanStats(
    val total: Int = 0,
    val tersedia: Int = 0,
    val terjual: Int = 0
)

/**
 * Utilitas pencarian dan penyaringan data hewan di sisi klien (ViewModel),
 * karena backend `ternak-be` tidak menyediakan query parameter search/filter.
 */
object HewanFilterHelper {

    /**
     * Menyaring daftar [items] berdasarkan kata kunci [query] (cocok dengan `nama` atau `jenis`),
     * [selectedJenis] (misal `"Sapi"`, `"Kambing"`, atau null untuk semua), dan
     * [selectedStatus] (`"tersedia"`, `"terjual"`, atau null untuk semua).
     */
    fun filter(
        items: List<Hewan>,
        query: String,
        selectedJenis: String?,
        selectedStatus: String?
    ): List<Hewan> {
        val normalizedQuery = query.trim().lowercase()
        val normalizedJenis = selectedJenis?.trim()?.takeIf { it.isNotEmpty() }?.lowercase()
        val normalizedStatus = selectedStatus?.trim()?.takeIf { it.isNotEmpty() }?.lowercase()

        return items.filter { hewan ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                hewan.nama.lowercase().contains(normalizedQuery) ||
                hewan.jenis.lowercase().contains(normalizedQuery)

            val matchesJenis = normalizedJenis == null ||
                hewan.jenis.lowercase() == normalizedJenis

            val matchesStatus = normalizedStatus == null ||
                hewan.status.lowercase() == normalizedStatus

            matchesQuery && matchesJenis && matchesStatus
        }
    }

    /**
     * Menghitung ringkasan jumlah total, tersedia, dan terjual dari daftar [items].
     */
    fun computeStats(items: List<Hewan>): HewanStats {
        val tersediaCount = items.count { it.status.equals("tersedia", ignoreCase = true) }
        val terjualCount = items.count { it.status.equals("terjual", ignoreCase = true) }
        return HewanStats(
            total = items.size,
            tersedia = tersediaCount,
            terjual = terjualCount
        )
    }

    /**
     * Mengambil daftar jenis hewan unik yang tersedia (digabung dengan preset standar peternakan)
     * untuk ditampilkan pada pilihan filter.
     */
    fun availableJenisOptions(items: List<Hewan>): List<String> {
        val presets = listOf("Sapi", "Kambing", "Domba", "Ayam", "Bebek", "Kerbau")
        val fromData = items.mapNotNull { it.jenis.trim().takeIf(String::isNotEmpty) }
        return (presets + fromData).distinctBy { it.lowercase() }
    }
}
