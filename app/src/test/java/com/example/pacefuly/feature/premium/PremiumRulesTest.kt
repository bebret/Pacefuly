package com.example.pacefuly.feature.premium

import com.example.pacefuly.feature.premium.data.PremiumRules
import com.example.pacefuly.feature.premium.data.PremiumSnapshot
import com.example.pacefuly.feature.premium.data.PremiumTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumRulesTest {

    private val day = PremiumRules.DAY_MS
    private val start = 1_000L * day

    @Test
    fun defaultSnapshotIsFree() {
        assertEquals(PremiumTier.Free, PremiumRules.tier(PremiumSnapshot(), start))
        assertFalse(PremiumRules.canUseEmpathy(PremiumTier.Free))
    }

    @Test
    fun trialIsActiveForSevenDays() {
        val snapshot = PremiumSnapshot(trialStartedAt = start)

        assertEquals(PremiumTier.Trial, PremiumRules.tier(snapshot, start))
        assertEquals(7, PremiumRules.trialDaysLeft(snapshot, start))
        assertEquals(1, PremiumRules.trialDaysLeft(snapshot, start + 6 * day + 1))
        assertTrue(PremiumRules.canUseEmpathy(PremiumTier.Trial))
        assertFalse(PremiumRules.trialEnded(snapshot, start))
    }

    @Test
    fun trialEndsAfterSevenDays() {
        val snapshot = PremiumSnapshot(trialStartedAt = start)
        val after = start + 7 * day

        assertEquals(PremiumTier.Free, PremiumRules.tier(snapshot, after))
        assertEquals(0, PremiumRules.trialDaysLeft(snapshot, after))
        assertTrue(PremiumRules.trialEnded(snapshot, after))
    }

    @Test
    fun subscriptionOverridesTrialAndExpiry() {
        val snapshot = PremiumSnapshot(subscribed = true, trialStartedAt = start)

        assertEquals(PremiumTier.Premium, PremiumRules.tier(snapshot, start + 30 * day))
        assertTrue(PremiumRules.canUseEmpathy(PremiumTier.Premium))
    }

    @Test
    fun freeLimitsAreBoundedAndPremiumUnlimited() {
        assertEquals(PremiumRules.FREE_DAILY_AI_ACTIONS, PremiumRules.dailyAiActionLimit(PremiumTier.Free))
        assertEquals(
            PremiumRules.FREE_DAILY_COMPANION_MESSAGES,
            PremiumRules.dailyCompanionMessageLimit(PremiumTier.Free),
        )
        assertEquals(
            PremiumRules.FREE_AVATAR_GENERATIONS,
            PremiumRules.avatarGenerationLimit(PremiumTier.Free),
        )

        assertNull(PremiumRules.dailyAiActionLimit(PremiumTier.Trial))
        assertNull(PremiumRules.dailyCompanionMessageLimit(PremiumTier.Premium))
        assertNull(PremiumRules.avatarGenerationLimit(PremiumTier.Premium))
    }

    @Test
    fun normalizeUsageResetsDailyCountersOnNewDay() {
        val snapshot = PremiumSnapshot(
            usageDay = PremiumRules.usageDayOf(start),
            dailyAiActions = 4,
            dailyCompanionMessages = 9,
            avatarGenerations = 1,
        )

        val sameDay = PremiumRules.normalizeUsage(snapshot, start + day / 2)
        assertEquals(4, sameDay.dailyAiActions)
        assertEquals(9, sameDay.dailyCompanionMessages)
        assertEquals(1, sameDay.avatarGenerations)

        val nextDay = PremiumRules.normalizeUsage(snapshot, start + day)
        assertEquals(0, nextDay.dailyAiActions)
        assertEquals(0, nextDay.dailyCompanionMessages)
        assertEquals(1, nextDay.avatarGenerations)
        assertEquals(PremiumRules.usageDayOf(start + day), nextDay.usageDay)
    }
}
