package com.example.ucp2.core.network

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

/**
 * Unit test untuk memverifikasi parsing pesan error dari backend `ternak-be`.
 */
class ErrorParserTest {

    @Test
    fun `parseErrorBody mengambil message dari json standar backend`() {
        val body = """{"message":"Email sudah digunakan"}"""
        val result = ErrorParser.parseErrorBody(body, 400)
        assertEquals("Email sudah digunakan", result)
    }

    @Test
    fun `parseErrorBody menggabungkan daftar errors dari express-validator`() {
        val body = """
            {
              "success": false,
              "errors": [
                {"msg": "Username minimal 3 karakter", "path": "username"},
                {"msg": "Password minimal 8 karakter", "path": "password"}
              ]
            }
        """.trimIndent()
        val result = ErrorParser.parseErrorBody(body, 400)
        assertEquals("Username minimal 3 karakter\nPassword minimal 8 karakter", result)
    }

    @Test
    fun `parseErrorBody mengembalikan fallback jika json rusak`() {
        val result = ErrorParser.parseErrorBody("{invalid-json", 403)
        assertEquals("Sesi tidak valid atau telah kedaluwarsa.", result)
    }

    @Test
    fun `parseThrowable mengembalikan pesan koneksi untuk IOException`() {
        val result = ErrorParser.parseThrowable(IOException("Connection refused"))
        assertEquals(
            "Tidak dapat terhubung ke server. Pastikan backend aktif di port 3000.",
            result
        )
    }
}
