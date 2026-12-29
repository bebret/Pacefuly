package com.example.pacefuly.feature.vault.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

/**
 * Sumber data lokal untuk Dopamine Vault. Tersimpan di SharedPreferences
 * sehingga XP dan koleksi tetap ada walau aplikasi offline atau ditutup.
 */
object VaultStore {

    private const val PREFS = "pacefuly_vault"
    private const val KEY_SNAPSHOT = "snapshot"
    private const val DAY_MS = 24L * 60 * 60 * 1000
    private const val WELCOME_BACK_AFTER_MS = 2 * DAY_MS

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(VaultSnapshot())
    val state: StateFlow<VaultSnapshot> = _state.asStateFlow()

    private val _welcomeBack = MutableStateFlow<WelcomeBackOffer?>(null)
    val welcomeBack: StateFlow<WelcomeBackOffer?> = _welcomeBack.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        val raw = store.getString(KEY_SNAPSHOT, null)
        if (!raw.isNullOrBlank()) {
            runCatching { json.decodeFromString<VaultSnapshot>(raw) }
                .getOrNull()
                ?.let { _state.value = it }
        }
    }

    /**
     * Dipanggil sekali saat aplikasi dibuka. Kalau sudah lama tidak mampir,
     * siapkan tawaran hadiah yang ramah — tanpa hukuman apa pun.
     */
    fun openApp(now: Long = System.currentTimeMillis()) {
        synchronized(this) {
            val current = _state.value
            val gap = now - current.lastOpenedAt
            if (current.lastOpenedAt > 0L && gap >= WELCOME_BACK_AFTER_MS) {
                val daysAway = (gap / DAY_MS).toInt().coerceAtLeast(1)
                _welcomeBack.value = WelcomeBackOffer(
                    daysAway = daysAway,
                    giftXp = VaultRules.xpFor(RewardSource.WelcomeBack),
                )
            }
            persist(current.copy(lastOpenedAt = now))
        }
    }

    fun dismissWelcomeBack() {
        _welcomeBack.value = null
    }

    fun clear() {
        _welcomeBack.value = null
        _state.value = VaultSnapshot()
        prefs?.edit { clear() }
    }

    fun claimWelcomeGift(): RewardResult {
        _welcomeBack.value = null
        return award(RewardSource.WelcomeBack)
    }

    fun award(source: RewardSource, random: Random = Random.Default): RewardResult =
        synchronized(this) {
            val outcome = VaultRules.applyReward(_state.value, source, random)
            persist(outcome.snapshot)
            outcome.result
        }

    private fun persist(snapshot: VaultSnapshot) {
        _state.value = snapshot
        prefs?.edit {
            putString(KEY_SNAPSHOT, json.encodeToString(snapshot))
        }
    }
}
