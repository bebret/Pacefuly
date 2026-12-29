package com.example.pacefuly.feature.vault.data

import kotlin.math.min
import kotlin.random.Random

/**
 * Aturan reward Vault. Ketat nol-penalti: XP hanya bisa bertambah, koleksi
 * yang sudah didapat tidak pernah hilang, dan tidak ada streak yang hangus.
 */
object VaultRules {

    private val LEVEL_TITLES = listOf(
        "Langkah Pertama",
        "Penyusun Kecil",
        "Penjelajah Pelan",
        "Ahli Ritme",
        "Bintang Lembut",
        "Legenda Pacefuly",
    )

    fun xpFor(source: RewardSource): Int = when (source) {
        RewardSource.StepDone -> 12
        RewardSource.TaskComplete -> 45
        RewardSource.FocusSession -> 25
        RewardSource.WelcomeBack -> 20
    }

    /** Peluang mendapat koleksi. Kejadian penuh selalu memberi kejutan. */
    fun dropChance(source: RewardSource): Float = when (source) {
        RewardSource.StepDone -> 0.40f
        RewardSource.TaskComplete -> 1f
        RewardSource.FocusSession -> 0.70f
        RewardSource.WelcomeBack -> 1f
    }

    /** XP untuk naik dari [level] ke level berikutnya. Level 1 = 0 XP. */
    fun xpRequiredForLevel(level: Int): Int = 50 + (level - 1).coerceAtLeast(0) * 20

    fun totalXpToReach(level: Int): Int {
        var total = 0
        for (current in 1 until level) total += xpRequiredForLevel(current)
        return total
    }

    fun levelForXp(xp: Int): Int {
        var level = 1
        while (xp >= totalXpToReach(level + 1)) level++
        return level
    }

    fun titleForLevel(level: Int): String =
        LEVEL_TITLES[min(level.coerceAtLeast(1), LEVEL_TITLES.size) - 1]

    fun levelInfo(totalXp: Int): LevelInfo {
        val level = levelForXp(totalXp)
        return LevelInfo(
            level = level,
            title = titleForLevel(level),
            xpIntoLevel = totalXp - totalXpToReach(level),
            xpForNextLevel = xpRequiredForLevel(level),
            totalXp = totalXp,
        )
    }

    fun duplicateXp(rarity: VaultRarity): Int = when (rarity) {
        VaultRarity.Common -> 8
        VaultRarity.Rare -> 15
        VaultRarity.Epic -> 30
    }

    fun applyReward(
        snapshot: VaultSnapshot,
        source: RewardSource,
        random: Random = Random.Default,
    ): VaultOutcome {
        val levelBefore = levelForXp(snapshot.xp)
        val baseXp = xpFor(source)
        val drop = rollDrop(snapshot, source, random)

        var bonusXp = 0
        var unlocked = snapshot.unlockedIds
        var isDuplicate = false

        if (drop != null) {
            if (drop.id in unlocked) {
                isDuplicate = true
                bonusXp = duplicateXp(drop.rarity)
            } else {
                unlocked = unlocked + drop.id
            }
        }

        val gained = baseXp + bonusXp
        val nextXp = snapshot.xp + gained
        val levelAfter = levelForXp(nextXp)

        val result = RewardResult(
            source = source,
            xpGained = gained,
            item = drop,
            isDuplicate = isDuplicate,
            duplicateBonusXp = bonusXp,
            leveledUpTo = levelAfter.takeIf { it > levelBefore },
        )

        return VaultOutcome(
            snapshot = snapshot.copy(xp = nextXp, unlockedIds = unlocked),
            result = result,
        )
    }

    private fun rollDrop(
        snapshot: VaultSnapshot,
        source: RewardSource,
        random: Random,
    ): VaultCollectible? {
        val chance = dropChance(source)
        if (chance < 1f && random.nextFloat() >= chance) return null

        val rarity = pickRarity(random)
        val owned = snapshot.unlockedIds
        val all = VaultCatalog.items

        val fresh = all.filter { it.rarity == rarity && it.id !in owned }
            .ifEmpty { all.filter { it.id !in owned } }
        if (fresh.isNotEmpty()) return fresh[random.nextInt(fresh.size)]

        // Semua sudah dimiliki: ubah jadi hadiah XP supaya tetap terasa bermakna.
        val duplicates = all.filter { it.rarity == rarity }.ifEmpty { all }
        return duplicates[random.nextInt(duplicates.size)]
    }

    private fun pickRarity(random: Random): VaultRarity {
        val roll = random.nextFloat()
        return when {
            roll < 0.60f -> VaultRarity.Common
            roll < 0.90f -> VaultRarity.Rare
            else -> VaultRarity.Epic
        }
    }
}
