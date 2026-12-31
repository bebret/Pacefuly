package com.example.pacefuly.feature.premium.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Sumber data lokal untuk status freemium: langganan Premium, masa coba
 * gratis, dan kuota harian fitur AI. Tersimpan di SharedPreferences.
 */
object PremiumStore {

    private const val PREFS = "pacefuly_premium"
    private const val KEY_SNAPSHOT = "snapshot"

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(PremiumSnapshot())
    val state: StateFlow<PremiumSnapshot> = _state.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        val raw = store.getString(KEY_SNAPSHOT, null)
        if (!raw.isNullOrBlank()) {
            runCatching { json.decodeFromString<PremiumSnapshot>(raw) }
                .getOrNull()
                ?.let { _state.value = it }
        }
    }

    fun clear() {
        _state.value = PremiumSnapshot()
        prefs?.edit { clear() }
    }

    fun setSubscribed(value: Boolean) {
        synchronized(this) {
            persist(_state.value.copy(subscribed = value))
        }
    }

    /** Mulai masa coba gratis 7 hari. Hanya bisa sekali per akun. */
    fun startTrial(now: Long = System.currentTimeMillis()): Boolean = synchronized(this) {
        val current = _state.value
        if (current.subscribed || current.trialStartedAt > 0L) return false
        persist(current.copy(trialStartedAt = now))
        true
    }

    fun consumeAiAction(now: Long = System.currentTimeMillis()): Boolean = synchronized(this) {
        consumeDaily(
            now = now,
            limitOf = { PremiumRules.dailyAiActionLimit(it) },
            countOf = { it.dailyAiActions },
            increment = { it.copy(dailyAiActions = it.dailyAiActions + 1) },
        )
    }

    fun consumeCompanionMessage(now: Long = System.currentTimeMillis()): Boolean =
        synchronized(this) {
            consumeDaily(
                now = now,
                limitOf = { PremiumRules.dailyCompanionMessageLimit(it) },
                countOf = { it.dailyCompanionMessages },
                increment = { it.copy(dailyCompanionMessages = it.dailyCompanionMessages + 1) },
            )
        }

    fun consumeAvatarGeneration(now: Long = System.currentTimeMillis()): Boolean =
        synchronized(this) {
            val normalized = PremiumRules.normalizeUsage(_state.value, now)
            val tier = PremiumRules.tier(normalized, now)
            val limit = PremiumRules.avatarGenerationLimit(tier)
            if (limit != null && normalized.avatarGenerations >= limit) {
                if (normalized != _state.value) persist(normalized)
                return false
            }
            persist(normalized.copy(avatarGenerations = normalized.avatarGenerations + 1))
            true
        }

    fun remainingAiActions(now: Long = System.currentTimeMillis()): Int? = remaining(
        now,
        { PremiumRules.dailyAiActionLimit(it) },
        { it.dailyAiActions },
    )

    fun remainingCompanionMessages(now: Long = System.currentTimeMillis()): Int? = remaining(
        now,
        { PremiumRules.dailyCompanionMessageLimit(it) },
        { it.dailyCompanionMessages },
    )

    fun remainingAvatarGenerations(now: Long = System.currentTimeMillis()): Int? {
        val normalized = PremiumRules.normalizeUsage(_state.value, now)
        val limit = PremiumRules.avatarGenerationLimit(PremiumRules.tier(normalized, now))
            ?: return null
        return (limit - normalized.avatarGenerations).coerceAtLeast(0)
    }

    private fun remaining(
        now: Long,
        limitOf: (PremiumTier) -> Int?,
        countOf: (PremiumSnapshot) -> Int,
    ): Int? {
        val normalized = PremiumRules.normalizeUsage(_state.value, now)
        val limit = limitOf(PremiumRules.tier(normalized, now)) ?: return null
        return (limit - countOf(normalized)).coerceAtLeast(0)
    }

    private fun consumeDaily(
        now: Long,
        limitOf: (PremiumTier) -> Int?,
        countOf: (PremiumSnapshot) -> Int,
        increment: (PremiumSnapshot) -> PremiumSnapshot,
    ): Boolean {
        val normalized = PremiumRules.normalizeUsage(_state.value, now)
        val limit = limitOf(PremiumRules.tier(normalized, now))
        val used = countOf(normalized)
        if (limit != null && used >= limit) {
            if (normalized != _state.value) persist(normalized)
            return false
        }
        persist(increment(normalized))
        return true
    }

    private fun persist(snapshot: PremiumSnapshot) {
        _state.value = snapshot
        prefs?.edit {
            putString(KEY_SNAPSHOT, json.encodeToString(snapshot))
        }
    }
}
