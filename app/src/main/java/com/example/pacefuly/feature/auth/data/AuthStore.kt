package com.example.pacefuly.feature.auth.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Akun lokal (MVP): email, nama panggilan, dan hash password bersalt. */
@Serializable
data class LocalAccount(
    val email: String,
    val displayName: String,
    val salt: String,
    val passwordHash: String,
)

/**
 * Menyimpan akun lokal di perangkat. Sementara untuk MVP; saat migrasi ke
 * Firebase/backend, cukup ganti AuthRepository tanpa mengubah layar.
 */
object AuthStore {

    private const val PREFS = "pacefuly_auth"
    private const val KEY_ACCOUNTS = "accounts"

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null
    private var accounts: List<LocalAccount> = emptyList()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        val raw = store.getString(KEY_ACCOUNTS, null)
        if (!raw.isNullOrBlank()) {
            accounts = runCatching { json.decodeFromString<List<LocalAccount>>(raw) }
                .getOrDefault(emptyList())
        }
    }

    fun find(email: String): LocalAccount? {
        val key = email.trim().lowercase()
        return accounts.firstOrNull { it.email == key }
    }

    fun save(account: LocalAccount) {
        val key = account.email.trim().lowercase()
        accounts = accounts.filterNot { it.email == key } + account.copy(email = key)
        prefs?.edit {
            putString(KEY_ACCOUNTS, json.encodeToString(accounts))
        }
    }

    fun clear() {
        accounts = emptyList()
        prefs?.edit { clear() }
    }
}
