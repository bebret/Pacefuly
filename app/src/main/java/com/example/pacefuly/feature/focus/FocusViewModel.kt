package com.example.pacefuly.feature.focus

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pacefuly.core.session.SessionStore
import com.example.pacefuly.feature.focus.data.FocusSessionStore
import com.example.pacefuly.feature.focus.data.FocusTimerStore
import com.example.pacefuly.feature.focus.data.SavedFocusSession
import com.example.pacefuly.feature.vault.data.RewardSource
import com.example.pacefuly.feature.vault.data.VaultStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Efek sekali-jalan yang dikonsumsi UI (getaran halus saat sesi selesai). */
sealed interface FocusEffect {
    data object SessionComplete : FocusEffect
}

class FocusViewModel @JvmOverloads constructor(
    application: Application,
    private val sessionStore: FocusSessionStore = FocusTimerStore,
    private val timerController: FocusTimerController = AndroidFocusTimerController(application),
) : AndroidViewModel(application) {

    // Preferensi ramah sensorik: getaran saat sesi selesai mati secara default.
    private val _uiState = MutableStateFlow(
        FocusUiState(hapticOnEnd = !SessionStore.sensoryFriendly()),
    )
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private val _effects = Channel<FocusEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val ambientPlayer = AmbientSoundPlayer()

    private var timerJob: Job? = null

    // Timer berbasis timestamp: tetap akurat walau layar mati atau app di background.
    private var anchorRemainingMillis = 0L
    private var anchorAtElapsed = 0L

    init {
        restoreSavedSession()
    }

    fun onEvent(event: FocusEvent) {
        when (event) {
            is FocusEvent.SelectDuration -> selectDuration(event.duration)
            is FocusEvent.SetCustomMinutes -> setCustomMinutes(event.minutes)
            is FocusEvent.SelectAmbient -> selectAmbient(event.ambient)
            FocusEvent.ToggleSoftAnimations ->
                _uiState.update { it.copy(softAnimations = !it.softAnimations) }

            FocusEvent.ToggleHaptic -> _uiState.update { it.copy(hapticOnEnd = !it.hapticOnEnd) }
            FocusEvent.Start -> start()
            FocusEvent.Pause -> pause()
            FocusEvent.Resume -> resume()
            FocusEvent.Reset -> reset()
            FocusEvent.SkipToSetup -> toSetup()
            FocusEvent.DismissReward -> _uiState.update { it.copy(reward = null) }
        }
    }

    private fun selectDuration(duration: FocusDuration) {
        val state = _uiState.value
        if (state.phase != FocusPhase.Setup) return
        val minutes = if (duration == FocusDuration.Custom) state.customMinutes else duration.minutes
        applySetupMinutes(duration = duration, minutes = minutes)
    }

    private fun setCustomMinutes(minutes: Int) {
        if (_uiState.value.phase != FocusPhase.Setup) return
        val clamped = minutes
            .coerceIn(FocusDuration.MinCustomMinutes, FocusDuration.MaxCustomMinutes)
        applySetupMinutes(duration = FocusDuration.Custom, minutes = clamped)
    }

    private fun applySetupMinutes(duration: FocusDuration, minutes: Int) {
        val seconds = minutes * 60
        _uiState.update {
            it.copy(
                duration = duration,
                customMinutes = if (duration == FocusDuration.Custom) minutes else it.customMinutes,
                remainingSeconds = seconds,
                totalSeconds = seconds,
                hasInteracted = true,
            )
        }
    }

    private fun selectAmbient(ambient: AmbientSound) {
        _uiState.update { it.copy(ambient = ambient) }
        syncAmbient()
    }

    private fun start() {
        val state = _uiState.value
        if (state.phase == FocusPhase.Running) return
        val seconds = if (state.phase == FocusPhase.Setup) {
            state.selectedMinutes * 60
        } else {
            state.remainingSeconds
        }
        if (seconds <= 0) return

        _uiState.update {
            it.copy(
                phase = FocusPhase.Running,
                remainingSeconds = seconds,
                totalSeconds = if (it.phase == FocusPhase.Setup) seconds else it.totalSeconds,
                hasInteracted = true,
            )
        }
        beginRunning(seconds)
    }

    private fun pause() {
        if (_uiState.value.phase != FocusPhase.Running) return
        pauseTimer()
        _uiState.update { it.copy(phase = FocusPhase.Paused) }
        persistPaused()
        timerController.stop()
        ambientPlayer.setSound(viewModelScope, AmbientSound.None)
    }

    private fun resume() {
        if (_uiState.value.phase != FocusPhase.Paused) return
        val remaining = _uiState.value.remainingSeconds
        if (remaining <= 0) return
        _uiState.update { it.copy(phase = FocusPhase.Running) }
        beginRunning(remaining)
    }

    private fun reset() {
        pauseTimer()
        ambientPlayer.setSound(viewModelScope, AmbientSound.None)
        sessionStore.clear()
        timerController.stop()
        val state = _uiState.value
        val seconds = state.selectedMinutes * 60
        _uiState.update {
            it.copy(
                phase = FocusPhase.Setup,
                remainingSeconds = seconds,
                totalSeconds = seconds,
                isAmbientLoading = false,
                completedMinutes = 0,
                reward = null,
            )
        }
    }

    private fun toSetup() {
        reset()
        _uiState.update { it.copy(ambient = AmbientSound.None, hasInteracted = true) }
    }

    private fun beginRunning(seconds: Int) {
        val endAtMillis = System.currentTimeMillis() + seconds * 1000L
        persistRunning(endAtMillis)
        timerController.start(endAtMillis = endAtMillis, minutes = _uiState.value.totalSeconds / 60)
        runTimer(seconds)
        syncAmbient()
    }

    private fun syncAmbient() {
        val state = _uiState.value
        val active = state.phase == FocusPhase.Running || state.phase == FocusPhase.Paused
        val target = if (active) state.ambient else AmbientSound.None
        _uiState.update { it.copy(isAmbientLoading = target != AmbientSound.None) }
        ambientPlayer.setSound(viewModelScope, target)
        if (target != AmbientSound.None) {
            viewModelScope.launch {
                delay(450)
                _uiState.update { it.copy(isAmbientLoading = false) }
            }
        }
    }

    private fun runTimer(seconds: Int) {
        timerJob?.cancel()
        anchorRemainingMillis = seconds * 1000L
        anchorAtElapsed = SystemClock.elapsedRealtime()

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(TICK_MS)
                val elapsed = SystemClock.elapsedRealtime() - anchorAtElapsed
                val remainingMillis = (anchorRemainingMillis - elapsed).coerceAtLeast(0L)
                val remaining = ((remainingMillis + 999L) / 1000L).toInt()
                _uiState.update { state ->
                    if (state.phase != FocusPhase.Running) state
                    else state.copy(remainingSeconds = remaining)
                }
                if (remainingMillis <= 0L) {
                    complete()
                    break
                }
            }
        }
    }

    private fun pauseTimer() {
        anchorRemainingMillis = _uiState.value.remainingSeconds * 1000L
        anchorAtElapsed = SystemClock.elapsedRealtime()
        timerJob?.cancel()
        timerJob = null
    }

    private fun complete(notifyEffect: Boolean = true) {
        timerJob = null
        ambientPlayer.setSound(viewModelScope, AmbientSound.None)
        sessionStore.clear()
        timerController.stop()
        val reward = VaultStore.award(RewardSource.FocusSession)
        _uiState.update {
            it.copy(
                phase = FocusPhase.Complete,
                remainingSeconds = 0,
                isAmbientLoading = false,
                cyclesCompleted = it.cyclesCompleted + 1,
                completedMinutes = it.totalSeconds / 60,
                reward = reward,
            )
        }
        if (notifyEffect) _effects.trySend(FocusEffect.SessionComplete)
    }

    private fun persistRunning(endAtMillis: Long) {
        persist(phase = FocusPhase.Running.name, endAtMillis = endAtMillis)
    }

    private fun persistPaused() {
        persist(phase = FocusPhase.Paused.name, endAtMillis = 0L)
    }

    private fun persist(phase: String, endAtMillis: Long) {
        val state = _uiState.value
        sessionStore.save(
            SavedFocusSession(
                phase = phase,
                duration = state.duration.name,
                customMinutes = state.customMinutes,
                totalSeconds = state.totalSeconds,
                remainingSeconds = state.remainingSeconds,
                endAtMillis = endAtMillis,
                ambient = state.ambient.name,
                softAnimations = state.softAnimations,
                hapticOnEnd = state.hapticOnEnd,
                cyclesCompleted = state.cyclesCompleted,
                completedMinutes = state.completedMinutes,
                hasInteracted = state.hasInteracted,
            ),
        )
    }

    /**
     * Pulihkan sesi yang tersimpan setelah proses mati. Sesi yang ternyata
     * sudah selesai saat app tidak dibuka langsung dituntaskan + diberi hadiah.
     */
    private fun restoreSavedSession() {
        val saved = sessionStore.load() ?: return
        val phase = runCatching { FocusPhase.valueOf(saved.phase) }
            .getOrDefault(FocusPhase.Setup)
        val base = FocusUiState(
            duration = runCatching { FocusDuration.valueOf(saved.duration) }
                .getOrDefault(FocusDuration.Classic),
            customMinutes = saved.customMinutes,
            totalSeconds = saved.totalSeconds,
            remainingSeconds = saved.remainingSeconds,
            ambient = runCatching { AmbientSound.valueOf(saved.ambient) }
                .getOrDefault(AmbientSound.None),
            softAnimations = saved.softAnimations,
            hapticOnEnd = saved.hapticOnEnd,
            cyclesCompleted = saved.cyclesCompleted,
            completedMinutes = saved.completedMinutes,
            hasInteracted = saved.hasInteracted,
        )

        when (phase) {
            FocusPhase.Running -> {
                val remainingMillis = saved.endAtMillis - System.currentTimeMillis()
                if (remainingMillis > 0L) {
                    val remaining = ((remainingMillis + 999L) / 1000L).toInt()
                    _uiState.value = base.copy(
                        phase = FocusPhase.Running,
                        remainingSeconds = remaining,
                    )
                    timerController.start(
                        endAtMillis = saved.endAtMillis,
                        minutes = saved.totalSeconds / 60,
                    )
                    runTimer(remaining)
                    syncAmbient()
                } else {
                    _uiState.value = base
                    complete(notifyEffect = false)
                }
            }

            FocusPhase.Paused -> _uiState.value = base.copy(phase = FocusPhase.Paused)

            else -> FocusTimerStore.clear()
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        ambientPlayer.release()
    }

    private companion object {
        const val TICK_MS = 250L
    }
}
