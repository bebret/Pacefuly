package com.example.pacefuly.feature.focus

import com.example.pacefuly.feature.vault.data.RewardResult

/** Durasi sesi fokus: tiga preset ditambah opsi custom. */
enum class FocusDuration(val minutes: Int, val label: String, val caption: String) {
    Short(15, "15 menit", "Sesi singkat, start kecil"),
    Classic(25, "25 menit", "Pomodoro klasik"),
    Deep(50, "50 menit", "Fokus dalam, tanpa terburu"),
    Custom(30, "Custom", "Atur durasimu sendiri"),
    ;

    companion object {
        const val MinCustomMinutes = 5
        const val MaxCustomMinutes = 120
        const val CustomStep = 5
    }
}

enum class AmbientSound(val label: String, val caption: String) {
    None("Hening", "Tanpa suara latar"),
    Rain("Hujan", "Rintik hujan yang menenangkan"),
    Wind("Angin", "Semilir angin pelan"),
    Cafe("Kafe", "Gemuruh kafe yang jauh"),
}

enum class FocusPhase { Setup, Running, Paused, Complete }

data class FocusUiState(
    val phase: FocusPhase = FocusPhase.Setup,
    val duration: FocusDuration = FocusDuration.Classic,
    val customMinutes: Int = FocusDuration.Custom.minutes,
    val remainingSeconds: Int = FocusDuration.Classic.minutes * 60,
    val totalSeconds: Int = FocusDuration.Classic.minutes * 60,
    val ambient: AmbientSound = AmbientSound.None,
    val softAnimations: Boolean = true,
    val hapticOnEnd: Boolean = true,
    val isAmbientLoading: Boolean = false,
    val cyclesCompleted: Int = 0,
    val completedMinutes: Int = 0,
    val hasInteracted: Boolean = false,
    val reward: RewardResult? = null,
) {
    /** Durasi efektif: preset memakai menitnya sendiri, custom memakai pilihan pengguna. */
    val selectedMinutes: Int
        get() = if (duration == FocusDuration.Custom) customMinutes else duration.minutes

    val durationLabel: String
        get() = if (duration == FocusDuration.Custom) "$customMinutes menit" else duration.label

    val progress: Float
        get() = if (totalSeconds <= 0) 0f else {
            ((totalSeconds - remainingSeconds).toFloat() / totalSeconds).coerceIn(0f, 1f)
        }

    val isIdle: Boolean get() = phase == FocusPhase.Setup
}

sealed interface FocusEvent {
    data class SelectDuration(val duration: FocusDuration) : FocusEvent
    data class SetCustomMinutes(val minutes: Int) : FocusEvent
    data class SelectAmbient(val ambient: AmbientSound) : FocusEvent
    data object ToggleSoftAnimations : FocusEvent
    data object ToggleHaptic : FocusEvent
    data object Start : FocusEvent
    data object Pause : FocusEvent
    data object Resume : FocusEvent
    data object Reset : FocusEvent
    data object SkipToSetup : FocusEvent
    data object DismissReward : FocusEvent
}
