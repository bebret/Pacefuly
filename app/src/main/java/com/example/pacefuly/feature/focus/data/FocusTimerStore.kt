package com.example.pacefuly.feature.focus.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Snapshot sesi fokus yang sedang berjalan, untuk dipulihkan setelah proses mati. */
@Serializable
data class SavedFocusSession(
    val phase: String,
    val duration: String,
    val customMinutes: Int,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val endAtMillis: Long,
    val ambient: String,
    val softAnimations: Boolean,
    val hapticOnEnd: Boolean,
    val cyclesCompleted: Int,
    val completedMinutes: Int,
    val hasInteracted: Boolean,
)

/**
 * Menyimpan sesi fokus yang aktif (Running/Paused) di SharedPreferences supaya
 * timer bisa dipulihkan saat proses aplikasi dimatikan sistem.
 */
object FocusTimerStore {

    private const val PREFS = "pacefuly_focus"
    private const val KEY_SESSION = "active_session"

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun load(): SavedFocusSession? {
        val raw = prefs?.getString(KEY_SESSION, null) ?: return null
        if (raw.isBlank()) return null
        return runCatching { json.decodeFromString<SavedFocusSession>(raw) }.getOrNull()
    }

    fun save(session: SavedFocusSession) {
        prefs?.edit { putString(KEY_SESSION, json.encodeToString(session)) }
    }

    fun clear() {
        prefs?.edit { remove(KEY_SESSION) }
    }
}
