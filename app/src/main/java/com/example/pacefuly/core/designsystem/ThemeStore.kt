package com.example.pacefuly.core.designsystem

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Menyimpan preferensi tema (mode terang/gelap) secara lokal di perangkat.
 */
object ThemeStore {

    private const val PREFS = "pacefuly_theme"
    private const val KEY_DARK_MODE = "dark_mode"

    private var prefs: SharedPreferences? = null

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        _isDarkMode.value = store.getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        prefs?.edit { putBoolean(KEY_DARK_MODE, enabled) }
    }

    fun toggle() {
        setDarkMode(!_isDarkMode.value)
    }
}
