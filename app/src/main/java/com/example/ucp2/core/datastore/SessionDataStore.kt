package com.example.ucp2.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ternakku_session_prefs"
)

/**
 * Representasi data sesi pengguna yang tersimpan di Jetpack DataStore Preferences.
 *
 * @property token Token JWT hasil login yang digunakan pada header Authorization.
 * @property userId ID unik pengguna dari backend.
 * @property username Nama pengguna yang ditampilkan pada beranda aplikasi.
 */
data class UserSession(
    val token: String = "",
    val userId: String = "",
    val username: String = ""
) {
    /** Mengembalikan true apabila token JWT tersedia dan tidak kosong. */
    val isLoggedIn: Boolean get() = token.isNotBlank()
}

/**
 * Pengelola penyimpanan sesi otentikasi berbasis Jetpack DataStore Preferences.
 * Layer keamanan pertama (Authentication) untuk menyimpan dan memeriksa token JWT secara persisten.
 *
 * @param context Context aplikasi untuk mengakses instance DataStore.
 */
class SessionDataStore(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("jwt_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
    }

    /** Aliran reaktif sesi pengguna yang selalu terbarui saat login atau logout. */
    val sessionFlow: Flow<UserSession> = context.sessionDataStore.data.map { prefs ->
        UserSession(
            token = prefs[Keys.TOKEN].orEmpty(),
            userId = prefs[Keys.USER_ID].orEmpty(),
            username = prefs[Keys.USERNAME].orEmpty()
        )
    }

    /**
     * Menyimpan token JWT beserta identitas pengguna setelah login berhasil.
     */
    suspend fun saveSession(token: String, userId: String, username: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USERNAME] = username
        }
    }

    /**
     * Mengambil token JWT secara sinkron di dalam coroutine (dipakai oleh OkHttp Interceptor).
     */
    suspend fun getToken(): String? {
        val token = context.sessionDataStore.data.first()[Keys.TOKEN]
        return token?.takeIf { it.isNotBlank() }
    }

    /**
     * Menghapus seluruh data sesi saat pengguna logout atau token ditolak (HTTP 401/403).
     */
    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
