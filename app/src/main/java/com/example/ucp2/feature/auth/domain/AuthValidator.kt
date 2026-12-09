package com.example.ucp2.feature.auth.domain

/**
 * Validator input form Login dan Register agar selaras dengan aturan validasi
 * pada backend `ternak-be` (`auth.validation.js`).
 */
object AuthValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    /**
     * Memvalidasi input login (email & password).
     * Mengembalikan pesan error pertama jika tidak valid, atau null jika valid.
     */
    fun validateLogin(email: String, password: String): String? {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) return "Email wajib diisi"
        if (!EMAIL_REGEX.matches(trimmedEmail)) return "Format email tidak valid"
        if (password.isEmpty()) return "Password wajib diisi"
        return null
    }

    /**
     * Memvalidasi input registrasi (username minimal 3 karakter tanpa spasi, email valid, password >= 8).
     * Mengembalikan pesan error pertama jika tidak valid, atau null jika valid.
     */
    fun validateRegister(username: String, email: String, password: String): String? {
        val trimmedUsername = username.trim()
        if (trimmedUsername.isEmpty()) return "Username wajib diisi"
        if (trimmedUsername.length < 3) return "Username minimal 3 karakter"
        if (trimmedUsername.any { it.isWhitespace() }) return "Username tidak boleh mengandung spasi"

        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) return "Email wajib diisi"
        if (!EMAIL_REGEX.matches(trimmedEmail)) return "Format email tidak valid"

        if (password.length < 8) return "Password minimal 8 karakter"
        return null
    }
}
