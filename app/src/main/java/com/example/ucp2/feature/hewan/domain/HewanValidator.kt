package com.example.ucp2.feature.hewan.domain

/**
 * Validator input form Tambah/Edit hewan agar selaras dengan `hewan.validation.js` di backend.
 */
object HewanValidator {

    private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    /**
     * Memvalidasi seluruh field form hewan.
     * Mengembalikan pesan error berbahasa Indonesia jika ada yang tidak valid, atau null jika valid.
     */
    fun validate(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): String? {
        if (nama.trim().isEmpty()) return "Nama hewan wajib diisi"
        if (jenis.trim().isEmpty()) return "Jenis hewan wajib dipilih"
        if (!DATE_REGEX.matches(tanggalLahir.trim())) {
            return "Format tanggal lahir harus YYYY-MM-DD"
        }
        val harga = hargaText.trim().toIntOrNull()
            ?: return "Harga harus berupa angka bulat yang valid"
        if (harga <= 0) return "Harga harus lebih dari 0"
        if (status != "tersedia" && status != "terjual") {
            return "Status harus 'tersedia' atau 'terjual'"
        }
        return null
    }
}
