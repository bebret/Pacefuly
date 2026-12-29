package com.example.pacefuly.feature.companion.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Riwayat chat companion tersimpan lokal di SharedPreferences supaya
 * percakapan tetap ada walau aplikasi ditutup.
 */
object CompanionStore {

    private const val PREFS = "pacefuly_companion"
    private const val KEY_HISTORY = "history"
    private const val KEY_AVATAR_ID = "avatar_id"
    private const val MAX_STORED_MESSAGES = 100

    const val DEFAULT_AVATAR_ID = "lily"

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null

    private val _history = MutableStateFlow<List<ChatMessage>>(emptyList())
    val history: StateFlow<List<ChatMessage>> = _history.asStateFlow()

    private val _avatarId = MutableStateFlow(DEFAULT_AVATAR_ID)
    val avatarId: StateFlow<String> = _avatarId.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        val raw = store.getString(KEY_HISTORY, null)
        if (!raw.isNullOrBlank()) {
            runCatching { json.decodeFromString<List<ChatMessage>>(raw) }
                .getOrNull()
                ?.let { _history.value = it }
        }
        store.getString(KEY_AVATAR_ID, null)
            ?.takeIf { it.isNotBlank() }
            ?.let { _avatarId.value = it }
    }

    fun selectAvatar(id: String) {
        if (id.isBlank() || id == _avatarId.value) return
        _avatarId.value = id
        prefs?.edit {
            putString(KEY_AVATAR_ID, id)
        }
    }

    fun clear() {
        _history.value = emptyList()
        _avatarId.value = DEFAULT_AVATAR_ID
        prefs?.edit { clear() }
    }

    fun save(messages: List<ChatMessage>) {
        val trimmed = messages.takeLast(MAX_STORED_MESSAGES)
        _history.value = trimmed
        prefs?.edit {
            putString(KEY_HISTORY, json.encodeToString(trimmed))
        }
    }
}
