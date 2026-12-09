package com.example.ucp2.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit test TDD untuk validasi form Login dan Register pada [AuthValidator].
 */
class AuthValidatorTest {

    @Test
    fun `validateLogin mengembalikan null jika email dan password valid`() {
        assertNull(AuthValidator.validateLogin("peternak@ternakku.id", "12345678"))
    }

    @Test
    fun `validateLogin menolak format email yang salah`() {
        assertEquals(
            "Format email tidak valid",
            AuthValidator.validateLogin("bukan-email", "12345678")
        )
    }

    @Test
    fun `validateRegister menolak username kurang dari 3 karakter`() {
        assertEquals(
            "Username minimal 3 karakter",
            AuthValidator.validateRegister("ab", "ab@mail.com", "12345678")
        )
    }

    @Test
    fun `validateRegister menolak username yang mengandung spasi`() {
        assertEquals(
            "Username tidak boleh mengandung spasi",
            AuthValidator.validateRegister("ab zaaa", "ab@mail.com", "12345678")
        )
    }

    @Test
    fun `validateRegister menolak password kurang dari 8 karakter`() {
        assertEquals(
            "Password minimal 8 karakter",
            AuthValidator.validateRegister("peternak01", "ab@mail.com", "12345")
        )
    }

    @Test
    fun `validateRegister mengembalikan null jika seluruh field valid`() {
        assertNull(
            AuthValidator.validateRegister("peternak01", "peternak@mail.com", "12345678")
        )
    }
}
