package com.example.pacefuly.feature.focus

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Permintaan lintas-tab untuk membuka Focus Room dengan durasi tertentu,
 * mis. tombol "Istirahat 5 menit" dari Empathy AI.
 */
object FocusShortcut {

    private val _pendingMinutes = MutableStateFlow<Int?>(null)
    val pendingMinutes: StateFlow<Int?> = _pendingMinutes.asStateFlow()

    fun requestBreak(minutes: Int) {
        _pendingMinutes.value = minutes
    }

    fun consume() {
        _pendingMinutes.value = null
    }
}
