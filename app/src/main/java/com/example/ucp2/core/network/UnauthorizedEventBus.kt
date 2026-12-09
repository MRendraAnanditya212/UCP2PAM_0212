package com.example.ucp2.core.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Event bus ringan untuk menyiarkan kejadian HTTP 401/403 (token tidak ada, tidak valid,
 * atau kedaluwarsa) dari layer network ke UI agar aplikasi otomatis melakukan logout.
 */
class UnauthorizedEventBus {
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)

    /** Stream pesan sesi berakhir yang diamati oleh root navigasi aplikasi. */
    val events: SharedFlow<String> = _events.asSharedFlow()

    /**
     * Memancarkan sinyal bahwa otorisasi ditolak oleh server.
     *
     * @param message Pesan alasan penolakan dari server atau default.
     */
    fun emitUnauthorized(message: String) {
        _events.tryEmit(message)
    }
}
