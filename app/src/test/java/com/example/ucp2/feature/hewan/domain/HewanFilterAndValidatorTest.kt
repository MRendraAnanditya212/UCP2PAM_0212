package com.example.ucp2.feature.hewan.domain

import com.example.ucp2.feature.hewan.data.Hewan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit test TDD untuk [HewanFilterHelper] dan [HewanValidator].
 */
class HewanFilterAndValidatorTest {

    private val sampleData = listOf(
        Hewan(1, "Sapi Limousin", "Sapi", "2023-05-20", 25000000, "tersedia"),
        Hewan(2, "Kambing Etawa", "Kambing", "2024-01-10", 4500000, "terjual"),
        Hewan(3, "Domba Garut", "Domba", "2024-03-15", 3800000, "tersedia")
    )

    @Test
    fun `filter mencari berdasarkan nama atau jenis tanpa case-sensitive`() {
        val byName = HewanFilterHelper.filter(sampleData, "etawa", null, null)
        assertEquals(1, byName.size)
        assertEquals("Kambing Etawa", byName.first().nama)

        val byJenis = HewanFilterHelper.filter(sampleData, "sapi", null, null)
        assertEquals(1, byJenis.size)
        assertEquals(1, byJenis.first().id)
    }

    @Test
    fun `filter menggabungkan filter jenis dan status`() {
        val result = HewanFilterHelper.filter(
            items = sampleData,
            query = "",
            selectedJenis = "Kambing",
            selectedStatus = "terjual"
        )
        assertEquals(1, result.size)
        assertEquals("Kambing Etawa", result.first().nama)
    }

    @Test
    fun `computeStats menghitung total tersedia dan terjual dengan akurat`() {
        val stats = HewanFilterHelper.computeStats(sampleData)
        assertEquals(3, stats.total)
        assertEquals(2, stats.tersedia)
        assertEquals(1, stats.terjual)
    }

    @Test
    fun `validate menolak harga nol atau bukan angka`() {
        assertEquals(
            "Harga harus lebih dari 0",
            HewanValidator.validate("Sapi Bali", "Sapi", "2024-01-01", "0", "tersedia")
        )
        assertEquals(
            "Harga harus berupa angka bulat yang valid",
            HewanValidator.validate("Sapi Bali", "Sapi", "2024-01-01", "abc", "tersedia")
        )
    }

    @Test
    fun `validate menolak format tanggal selain YYYY-MM-DD`() {
        assertEquals(
            "Format tanggal lahir harus YYYY-MM-DD",
            HewanValidator.validate("Sapi Bali", "Sapi", "20-05-2023", "15000000", "tersedia")
        )
    }

    @Test
    fun `validate mengembalikan null jika semua field hewan valid`() {
        assertNull(
            HewanValidator.validate("Sapi Bali", "Sapi", "2023-05-20", "15000000", "tersedia")
        )
    }
}
