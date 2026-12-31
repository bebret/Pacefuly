package com.example.pacefuly.feature.premium.data

/**
 * Aturan freemium Pacefuly. Paket Free tetap bisa dipakai untuk fitur inti
 * (Focus Room, Vault, task breaker harian); Premium membuka kuota AI tanpa
 * batas dan Empathy AI. Masa coba gratis 7 hari memberi akses penuh Premium.
 */
object PremiumRules {

    const val TRIAL_DAYS = 7
    const val FREE_DAILY_AI_ACTIONS = 5
    const val FREE_DAILY_COMPANION_MESSAGES = 20
    const val FREE_AVATAR_GENERATIONS = 1
    const val PREMIUM_PRODUCT_ID = "pacefuly_premium_monthly"

    const val DAY_MS = 24L * 60 * 60 * 1000

    fun usageDayOf(now: Long): Long = now / DAY_MS

    fun tier(snapshot: PremiumSnapshot, now: Long = System.currentTimeMillis()): PremiumTier {
        if (snapshot.subscribed) return PremiumTier.Premium
        if (isTrialActive(snapshot, now)) return PremiumTier.Trial
        return PremiumTier.Free
    }

    fun isTrialActive(snapshot: PremiumSnapshot, now: Long = System.currentTimeMillis()): Boolean =
        snapshot.trialStartedAt > 0L && now < snapshot.trialStartedAt + TRIAL_DAYS * DAY_MS

    fun trialEnded(snapshot: PremiumSnapshot, now: Long = System.currentTimeMillis()): Boolean =
        snapshot.trialStartedAt > 0L && !isTrialActive(snapshot, now)

    fun trialDaysLeft(snapshot: PremiumSnapshot, now: Long = System.currentTimeMillis()): Int {
        if (!isTrialActive(snapshot, now)) return 0
        val remaining = snapshot.trialStartedAt + TRIAL_DAYS * DAY_MS - now
        return ((remaining + DAY_MS - 1) / DAY_MS).toInt()
    }

    /** Batas aksi AI per hari; null berarti tanpa batas. */
    fun dailyAiActionLimit(tier: PremiumTier): Int? =
        if (tier == PremiumTier.Free) FREE_DAILY_AI_ACTIONS else null

    /** Batas pesan companion per hari; null berarti tanpa batas. */
    fun dailyCompanionMessageLimit(tier: PremiumTier): Int? =
        if (tier == PremiumTier.Free) FREE_DAILY_COMPANION_MESSAGES else null

    /** Batas pembuatan avatar kustom seumur akun; null berarti tanpa batas. */
    fun avatarGenerationLimit(tier: PremiumTier): Int? =
        if (tier == PremiumTier.Free) FREE_AVATAR_GENERATIONS else null

    fun canUseEmpathy(tier: PremiumTier): Boolean = tier != PremiumTier.Free

    /** Reset kuota harian saat hari berganti. */
    fun normalizeUsage(snapshot: PremiumSnapshot, now: Long): PremiumSnapshot {
        val today = usageDayOf(now)
        if (snapshot.usageDay == today) return snapshot
        return snapshot.copy(
            usageDay = today,
            dailyAiActions = 0,
            dailyCompanionMessages = 0,
        )
    }
}
