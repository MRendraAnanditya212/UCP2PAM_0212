package com.example.ucp2.feature.auth.data

import kotlinx.serialization.Serializable

/**
 * Payload JSON untuk endpoint `POST /api/v1/auth/login`.
 */
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Payload JSON untuk endpoint `POST /api/v1/auth/register`.
 */
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/**
 * Informasi ringkas pengguna pada respon login.
 */
@Serializable
data class AuthUserDto(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

/**
 * Respon JSON dari endpoint `POST /api/v1/auth/login`.
 */
@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: AuthUserDto? = null
)

/**
 * Respon JSON dari endpoint `POST /api/v1/auth/register`.
 */
@Serializable
data class RegisterResponse(
    val message: String = "",
    val data: AuthUserDto? = null
)
