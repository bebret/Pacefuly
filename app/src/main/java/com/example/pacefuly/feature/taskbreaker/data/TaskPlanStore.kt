package com.example.pacefuly.feature.taskbreaker.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

@Serializable
data class SavedTaskStep(
    val title: String,
    val durationMinutes: Int,
    val subSteps: List<StepDto>? = null,
    val subDone: List<Int> = emptyList(),
)

@Serializable
data class SavedTaskPlan(
    val task: String = "",
    val title: String = "",
    val steps: List<SavedTaskStep> = emptyList(),
    val encouragement: String = "",
    val done: List<Int> = emptyList(),
    val currentIndex: Int = 0,
    val updatedAt: Long = 0L,
) {
    val percent: Int
        get() = if (steps.isEmpty()) 0 else {
            ((done.size.toFloat() / steps.size) * 100).roundToInt().coerceIn(0, 100)
        }

    val remainingMinutes: Int
        get() = steps.filterIndexed { index, _ -> index !in done }.sumOf { it.durationMinutes }
}

/**
 * Menyimpan tugas aktif terakhir (hasil breakdown + progres) di
 * SharedPreferences supaya kartu "Tugas Aktif" di Beranda nyata dan bisa
 * dilanjutkan kapan saja.
 */
object TaskPlanStore {

    private const val PREFS = "pacefuly_task_plan"
    private const val KEY_PLAN = "plan"

    private val json = Json { ignoreUnknownKeys = true }
    private var prefs: SharedPreferences? = null

    private val _active = MutableStateFlow<SavedTaskPlan?>(null)
    val active: StateFlow<SavedTaskPlan?> = _active.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        val raw = store.getString(KEY_PLAN, null)
        if (!raw.isNullOrBlank()) {
            _active.value = runCatching { json.decodeFromString<SavedTaskPlan>(raw) }
                .getOrNull()
                ?.takeIf { it.steps.isNotEmpty() }
        }
    }

    fun save(plan: SavedTaskPlan) {
        val stamped = plan.copy(updatedAt = System.currentTimeMillis())
        _active.value = stamped
        prefs?.edit {
            putString(KEY_PLAN, json.encodeToString(stamped))
        }
    }

    fun clear() {
        _active.value = null
        prefs?.edit { clear() }
    }
}
