package com.example.ucp2.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.feature.auth.data.AuthRepository
import com.example.ucp2.feature.auth.domain.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State UI untuk layar Login dan Register TernakKU.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

/**
 * ViewModel yang mengelola alur autentikasi (Login dan Register) menggunakan [AuthRepository]
 * dan validasi input sisi klien melalui [AuthValidator].
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())

    /** State reaktif yang diamati oleh [LoginScreen] dan [RegisterScreen]. */
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /**
     * Memvalidasi kredensial dan memanggil endpoint login.
     */
    fun login(email: String, password: String) {
        val validationError = AuthValidator.validateLogin(email, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true,
                            successMessage = response.message.ifBlank { "Login Berhasil" }
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Login gagal."
                        )
                    }
                }
            )
        }
    }

    /**
     * Memvalidasi data akun baru dan memanggil endpoint register.
     */
    fun register(username: String, email: String, password: String) {
        val validationError = AuthValidator.validateRegister(username, email, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            val result = authRepository.register(username, email, password)
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRegisterSuccess = true,
                            successMessage = response.message.ifBlank {
                                "Registrasi Berhasil, silakan login."
                            }
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Registrasi gagal."
                        )
                    }
                }
            )
        }
    }

    /** Membersihkan pesan error/sukses atau flag navigasi setelah ditangani UI. */
    fun clearFeedback() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                isLoginSuccess = false,
                isRegisterSuccess = false
            )
        }
    }

    companion object {
        /** Factory untuk menginstansiasi [AuthViewModel] dengan [AuthRepository]. */
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
