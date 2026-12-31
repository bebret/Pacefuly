package com.example.pacefuly.feature.taskbreaker

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pacefuly.feature.premium.data.PremiumStore
import com.example.pacefuly.feature.taskbreaker.data.BreakdownResponse
import com.example.pacefuly.feature.taskbreaker.data.SavedTaskPlan
import com.example.pacefuly.feature.taskbreaker.data.SavedTaskStep
import com.example.pacefuly.feature.taskbreaker.data.StepDto
import com.example.pacefuly.feature.taskbreaker.data.TaskBreakerRepository
import com.example.pacefuly.feature.taskbreaker.data.TaskPlanStore
import com.example.pacefuly.feature.vault.data.RewardResult
import com.example.pacefuly.feature.vault.data.RewardSource
import com.example.pacefuly.feature.vault.data.VaultStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MicroStep(
    val title: String,
    val durationMinutes: Int,
    val subSteps: List<StepDto>? = null,
    val subDone: Set<Int> = emptySet(),
    val isLoadingSub: Boolean = false,
    val subError: String? = null,
    val isExpanded: Boolean = false,
)

sealed interface BreakdownResult {
    data class Success(
        val title: String,
        val steps: List<MicroStep>,
        val encouragement: String,
    ) : BreakdownResult

    data class Refused(val reason: String) : BreakdownResult
}

enum class FocusDialog { TimeUp, AddTime }

/** State sesi kerja: langkah aktif, timer, dan progres checklist. */
data class FocusUiState(
    val currentIndex: Int = 0,
    val done: Set<Int> = emptySet(),
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false,
    val dialog: FocusDialog? = null,
    val isComplete: Boolean = false,
)

data class TaskBreakerUiState(
    val task: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val paywall: Boolean = false,
    val result: BreakdownResult? = null,
    val showFocus: Boolean = false,
    val focus: FocusUiState = FocusUiState(),
    val reward: RewardResult? = null,
) {
    val canSubmit: Boolean
        get() = task.isNotBlank() && task.length >= 3 && !isSubmitting
}

sealed interface TaskBreakerEvent {
    data class TaskChanged(val value: String) : TaskBreakerEvent
    data object Submit : TaskBreakerEvent
    data object Reset : TaskBreakerEvent
    data class ToggleStep(val index: Int) : TaskBreakerEvent
    data class RetrySubSteps(val index: Int) : TaskBreakerEvent

    data object StartFocus : TaskBreakerEvent
    data object BackToResult : TaskBreakerEvent
    data class ToggleStepDone(val index: Int) : TaskBreakerEvent
    data class ToggleSubDone(val index: Int, val subIndex: Int) : TaskBreakerEvent
    data object BreakCurrentStep : TaskBreakerEvent
    data object ToggleTimer : TaskBreakerEvent
    data object OpenAddTime : TaskBreakerEvent
    data class AddTime(val minutes: Int) : TaskBreakerEvent
    data object DismissDialog : TaskBreakerEvent
    data object DismissReward : TaskBreakerEvent
}

class TaskBreakerViewModel(
    private val repository: TaskBreakerRepository = TaskBreakerRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskBreakerUiState())
    val uiState: StateFlow<TaskBreakerUiState> = _uiState.asStateFlow()

    private var submitJob: Job? = null
    private var timerJob: Job? = null

    // Penjaga supaya satu langkah tidak memberi XP dua kali saat dicentang ulang.
    private val rewardedSteps = mutableSetOf<Int>()
    private var taskRewardGiven = false
    private var hasRestored = false

    // Timer berbasis timestamp supaya tidak melenceng walau UI sempat tidak aktif.
    private var anchorRemaining = 0
    private var anchorAt = 0L

    fun onEvent(event: TaskBreakerEvent) {
        when (event) {
            is TaskBreakerEvent.TaskChanged ->
                _uiState.update { it.copy(task = event.value, error = null, paywall = false) }

            TaskBreakerEvent.Submit -> submit()

            TaskBreakerEvent.Reset -> reset()

            is TaskBreakerEvent.ToggleStep -> toggleStep(event.index)

            is TaskBreakerEvent.RetrySubSteps -> fetchSubSteps(event.index, force = true)

            TaskBreakerEvent.StartFocus -> startFocus()

            TaskBreakerEvent.BackToResult -> backToResult()

            is TaskBreakerEvent.ToggleStepDone -> toggleStepDone(event.index)

            is TaskBreakerEvent.ToggleSubDone -> toggleSubDone(event.index, event.subIndex)

            TaskBreakerEvent.BreakCurrentStep ->
                fetchSubSteps(_uiState.value.focus.currentIndex)

            TaskBreakerEvent.ToggleTimer -> toggleTimer()

            TaskBreakerEvent.OpenAddTime ->
                _uiState.update { it.copy(focus = it.focus.copy(dialog = FocusDialog.AddTime)) }

            is TaskBreakerEvent.AddTime -> addTime(event.minutes)

            TaskBreakerEvent.DismissDialog ->
                _uiState.update { it.copy(focus = it.focus.copy(dialog = null)) }

            TaskBreakerEvent.DismissReward ->
                _uiState.update { it.copy(reward = null) }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    /**
     * Muat kembali tugas aktif tersimpan (dari tombol "Lanjutkan" di Beranda)
     * lalu langsung buka layar kerja dengan progres terakhir.
     */
    fun restoreSavedPlan() {
        if (hasRestored) return
        hasRestored = true
        val plan = TaskPlanStore.active.value ?: return
        if (plan.steps.isEmpty()) return

        val steps = plan.steps.map { saved ->
            MicroStep(
                title = saved.title,
                durationMinutes = saved.durationMinutes,
                subSteps = saved.subSteps,
                subDone = saved.subDone.toSet(),
            )
        }
        val done = plan.done.filter { it in steps.indices }.toSet()
        val currentIndex = plan.currentIndex.coerceIn(0, steps.lastIndex)
        rewardedSteps.addAll(done)

        _uiState.update {
            it.copy(
                task = plan.task,
                result = BreakdownResult.Success(
                    title = plan.title.ifBlank { "Rencana Tugas" },
                    steps = steps,
                    encouragement = plan.encouragement.ifBlank { "Satu langkah kecil dulu, ya." },
                ),
                showFocus = true,
                focus = FocusUiState(
                    currentIndex = currentIndex,
                    done = done,
                    remainingSeconds = steps[currentIndex].durationMinutes * 60,
                    isRunning = false,
                    isComplete = false,
                ),
            )
        }
    }

    private fun syncPlan() {
        val state = _uiState.value
        val success = state.result as? BreakdownResult.Success ?: return
        if (success.steps.isEmpty()) return

        TaskPlanStore.save(
            SavedTaskPlan(
                task = state.task.trim(),
                title = success.title,
                steps = success.steps.map { step ->
                    SavedTaskStep(
                        title = step.title,
                        durationMinutes = step.durationMinutes,
                        subSteps = step.subSteps,
                        subDone = step.subDone.toList(),
                    )
                },
                encouragement = success.encouragement,
                done = state.focus.done.toList(),
                currentIndex = state.focus.currentIndex,
            ),
        )
    }

    private fun submit() {
        val current = _uiState.value
        if (!current.canSubmit) return
        if (PremiumStore.remainingAiActions() == 0) {
            _uiState.update { it.copy(error = AI_QUOTA_MESSAGE, paywall = true) }
            return
        }

        submitJob?.cancel()
        timerJob?.cancel()
        rewardedSteps.clear()
        taskRewardGiven = false
        _uiState.update {
            it.copy(
                isSubmitting = true,
                error = null,
                paywall = false,
                result = null,
                showFocus = false,
                focus = FocusUiState(),
                reward = null,
            )
        }

        submitJob = viewModelScope.launch {
            val outcome = repository.breakdown(current.task.trim())
            outcome.fold(
                onSuccess = { response ->
                    PremiumStore.consumeAiAction()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            result = response.toResult(),
                        )
                    }
                    syncPlan()
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = e.message ?: "Terjadi kesalahan. Coba lagi, ya.",
                        )
                    }
                },
            )
        }
    }

    private fun reset() {
        submitJob?.cancel()
        timerJob?.cancel()
        rewardedSteps.clear()
        taskRewardGiven = false
        _uiState.update { TaskBreakerUiState() }
    }

    private fun BreakdownResponse.toResult(): BreakdownResult {
        if (!allowed) {
            return BreakdownResult.Refused(
                reason ?: "Aku cuma bisa bantu memecah tugas jadi langkah kecil. Coba tulis tugasmu, ya.",
            )
        }
        val mapped = steps.map {
            MicroStep(title = it.title, durationMinutes = it.duration)
        }
        if (mapped.isEmpty()) {
            return BreakdownResult.Refused(
                "Aku belum bisa memecah itu jadi langkah tugas. Coba tulis tugas yang lebih konkret, ya.",
            )
        }
        return BreakdownResult.Success(
            title = title?.takeIf { it.isNotBlank() } ?: "Rencana Tugas",
            steps = mapped,
            encouragement = encouragement?.takeIf { it.isNotBlank() }
                ?: "Satu langkah kecil dulu, ya.",
        )
    }

    private fun toggleStep(index: Int) {
        val success = _uiState.value.result as? BreakdownResult.Success ?: return
        val step = success.steps.getOrNull(index) ?: return
        val opening = !step.isExpanded

        updateStep(index) { it.copy(isExpanded = opening) }

        val needsFetch = opening && step.subSteps == null && !step.isLoadingSub && step.subError == null
        if (needsFetch) fetchSubSteps(index)
    }

    private fun fetchSubSteps(index: Int, force: Boolean = false) {
        val state = _uiState.value
        val success = state.result as? BreakdownResult.Success ?: return
        val step = success.steps.getOrNull(index) ?: return
        if (step.isLoadingSub) return
        if (!force && step.subSteps != null) return
        if (PremiumStore.remainingAiActions() == 0) {
            updateStep(index) { it.copy(subError = AI_QUOTA_MESSAGE) }
            _uiState.update { it.copy(paywall = true) }
            return
        }

        updateStep(index) { it.copy(isLoadingSub = true, subError = null) }

        viewModelScope.launch {
            val result = repository.breakdownSub(
                task = state.task.trim(),
                step = step.title,
                prevStep = success.steps.getOrNull(index - 1)?.title.orEmpty(),
            )
            result.fold(
                onSuccess = { res ->
                    PremiumStore.consumeAiAction()
                    if (res.allowed) {
                        updateStep(index) {
                            it.copy(
                                isLoadingSub = false,
                                subSteps = res.subSteps,
                                subDone = emptySet(),
                                subError = null,
                            )
                        }
                        _uiState.update { it.copy(paywall = false) }
                        syncPlan()
                    } else {
                        updateStep(index) {
                            it.copy(
                                isLoadingSub = false,
                                subError = res.reason
                                    ?: "Langkah ini tidak bisa dipecah lebih kecil.",
                            )
                        }
                    }
                },
                onFailure = { e ->
                    updateStep(index) {
                        it.copy(
                            isLoadingSub = false,
                            subError = e.message ?: "Gagal memecah langkah. Coba lagi, ya.",
                        )
                    }
                },
            )
        }
    }

    private fun updateStep(index: Int, transform: (MicroStep) -> MicroStep) {
        _uiState.update { current ->
            val success = current.result as? BreakdownResult.Success ?: return@update current
            val updated = success.steps.mapIndexed { i, s ->
                if (i == index) transform(s) else s
            }
            current.copy(result = success.copy(steps = updated))
        }
    }

    /* ---------- Sesi kerja (timer + checklist) ---------- */

    private fun startFocus() {
        val success = _uiState.value.result as? BreakdownResult.Success ?: return
        val first = success.steps.indices.firstOrNull() ?: return

        _uiState.update {
            it.copy(
                showFocus = true,
                focus = FocusUiState(currentIndex = first),
            )
        }
        startTimer(success.steps[first].durationMinutes * 60)
    }

    private fun backToResult() {
        pauseTimer()
        _uiState.update {
            it.copy(showFocus = false, focus = it.focus.copy(dialog = null))
        }
        syncPlan()
    }

    private fun toggleStepDone(index: Int) {
        val success = _uiState.value.result as? BreakdownResult.Success ?: return
        success.steps.getOrNull(index) ?: return

        val focus = _uiState.value.focus
        if (index in focus.done) {
            timerJob?.cancel()
            _uiState.update {
                it.copy(focus = it.focus.copy(done = it.focus.done - index, isComplete = false))
            }
            syncPlan()
            return
        }

        val nextDone = focus.done + index
        if (nextDone.size >= success.steps.size) {
            timerJob?.cancel()
            val reward = if (!taskRewardGiven) {
                taskRewardGiven = true
                VaultStore.award(RewardSource.TaskComplete)
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    focus = it.focus.copy(
                        done = nextDone,
                        isComplete = true,
                        isRunning = false,
                        dialog = null,
                    ),
                    reward = reward ?: it.reward,
                )
            }
            TaskPlanStore.clear()
            return
        }

        val next = success.steps.indices.first { it !in nextDone }
        val reward = if (rewardedSteps.add(index)) {
            VaultStore.award(RewardSource.StepDone)
        } else {
            null
        }
        _uiState.update {
            it.copy(
                focus = it.focus.copy(
                    done = nextDone,
                    currentIndex = next,
                    isComplete = false,
                    dialog = null,
                ),
                reward = reward ?: it.reward,
            )
        }
        syncPlan()
        startTimer(success.steps[next].durationMinutes * 60)
    }

    private fun toggleSubDone(index: Int, subIndex: Int) {
        val success = _uiState.value.result as? BreakdownResult.Success ?: return
        val step = success.steps.getOrNull(index) ?: return
        val subs = step.subSteps ?: return
        if (subIndex !in subs.indices) return

        val nextDone = if (subIndex in step.subDone) {
            step.subDone - subIndex
        } else {
            step.subDone + subIndex
        }
        updateStep(index) { it.copy(subDone = nextDone) }

        val allChecked = subs.isNotEmpty() && nextDone.size >= subs.size
        if (allChecked && index !in _uiState.value.focus.done) {
            toggleStepDone(index)
        } else {
            syncPlan()
        }
    }

    private fun toggleTimer() {
        val focus = _uiState.value.focus
        if (focus.isRunning) {
            pauseTimer()
        } else if (focus.remainingSeconds > 0) {
            startTimer(focus.remainingSeconds)
        }
    }

    private fun addTime(minutes: Int) {
        val extra = minutes * 60
        startTimer(_uiState.value.focus.remainingSeconds + extra)
    }

    private fun startTimer(seconds: Int) {
        timerJob?.cancel()
        anchorRemaining = seconds
        anchorAt = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(
                focus = it.focus.copy(
                    remainingSeconds = seconds,
                    isRunning = seconds > 0,
                    dialog = null,
                ),
            )
        }
        if (seconds <= 0) return

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(TICK_MS)
                val elapsed = ((SystemClock.elapsedRealtime() - anchorAt) / 1000L).toInt()
                val remaining = (anchorRemaining - elapsed).coerceAtLeast(0)
                _uiState.update { it.copy(focus = it.focus.copy(remainingSeconds = remaining)) }
                if (remaining <= 0) {
                    _uiState.update {
                        it.copy(
                            focus = it.focus.copy(isRunning = false, dialog = FocusDialog.TimeUp),
                        )
                    }
                    break
                }
            }
        }
    }

    private fun pauseTimer() {
        anchorRemaining = _uiState.value.focus.remainingSeconds
        anchorAt = SystemClock.elapsedRealtime()
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(focus = it.focus.copy(isRunning = false)) }
    }

    private companion object {
        const val TICK_MS = 250L
        const val AI_QUOTA_MESSAGE =
            "Kuota AI Task Breaker hari ini sudah habis. Besok kuotanya segar lagi, " +
                "atau buka Pacefuly Premium untuk tanpa batas."
    }
}
