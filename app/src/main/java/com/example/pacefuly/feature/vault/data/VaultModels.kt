package com.example.pacefuly.feature.vault.data

import kotlinx.serialization.Serializable

/** Jenis koleksi di Dopamine Vault. */
enum class VaultKind(val label: String) {
    Character("Karakter"),
    Item("Item"),
    Banner("Banner"),
    Frame("Frame"),
}

enum class VaultRarity(val label: String) {
    Common("Umum"),
    Rare("Langka"),
    Epic("Epik"),
}

/** Satu benda koleksi. Unik lewat [id] supaya aman disimpan lokal. */
data class VaultCollectible(
    val id: String,
    val name: String,
    val kind: VaultKind,
    val rarity: VaultRarity,
    val emoji: String,
    val description: String,
)

/** Progres pengguna di Vault. Tidak ada field streak atau penalti — sengaja. */
@Serializable
data class VaultSnapshot(
    val xp: Int = 0,
    val unlockedIds: Set<String> = emptySet(),
    val lastOpenedAt: Long = 0L,
)

/** Momen yang memberi hadiah. Semua positif, tidak pernah mengurangi. */
enum class RewardSource {
    StepDone,
    TaskComplete,
    FocusSession,
    WelcomeBack,
}

data class RewardResult(
    val source: RewardSource,
    val xpGained: Int,
    val item: VaultCollectible?,
    val isDuplicate: Boolean,
    val duplicateBonusXp: Int,
    val leveledUpTo: Int?,
)

data class VaultOutcome(
    val snapshot: VaultSnapshot,
    val result: RewardResult,
)

/** Tawaran ramah saat pengguna kembali setelah lama tidak membuka app. */
data class WelcomeBackOffer(
    val daysAway: Int,
    val giftXp: Int,
)

data class LevelInfo(
    val level: Int,
    val title: String,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
    val totalXp: Int,
) {
    val progress: Float
        get() = if (xpForNextLevel <= 0) 1f
        else (xpIntoLevel.toFloat() / xpForNextLevel).coerceIn(0f, 1f)

    val xpRemaining: Int
        get() = (xpForNextLevel - xpIntoLevel).coerceAtLeast(0)
}
