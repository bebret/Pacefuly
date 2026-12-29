package com.example.pacefuly.feature.vault.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class VaultRulesTest {

    @Test
    fun levelStartsAtOneWithEmptyProgress() {
        assertEquals(1, VaultRules.levelForXp(0))
        val info = VaultRules.levelInfo(0)
        assertEquals(1, info.level)
        assertEquals(0, info.xpIntoLevel)
        assertEquals(0f, info.progress)
    }

    @Test
    fun levelCurveMatchesThresholds() {
        assertEquals(1, VaultRules.levelForXp(49))
        assertEquals(2, VaultRules.levelForXp(50))
        assertEquals(2, VaultRules.levelForXp(119))
        assertEquals(3, VaultRules.levelForXp(120))
    }

    @Test
    fun stepRewardOnlyAddsXpAndKeepsCollection() {
        val snapshot = VaultSnapshot(xp = 10, unlockedIds = setOf("char_mochi"))
        val outcome = VaultRules.applyReward(snapshot, RewardSource.StepDone, Random(1))
        assertTrue(outcome.snapshot.xp > snapshot.xp)
        assertEquals(outcome.snapshot.xp, snapshot.xp + outcome.result.xpGained)
        assertEquals(outcome.result.xpGained, outcome.snapshot.xp - snapshot.xp)
        assertTrue(outcome.snapshot.unlockedIds.contains("char_mochi"))
        assertTrue(outcome.result.xpGained >= VaultRules.xpFor(RewardSource.StepDone))
    }

    @Test
    fun taskCompleteAlwaysDropsNewItem() {
        val outcome = VaultRules.applyReward(VaultSnapshot(), RewardSource.TaskComplete, Random(2))
        val item = outcome.result.item
        assertNotNull(item)
        assertFalse(outcome.result.isDuplicate)
        assertTrue(outcome.snapshot.unlockedIds.contains(item!!.id))
    }

    @Test
    fun duplicateItemBecomesBonusXp() {
        val all = VaultCatalog.items.map { it.id }.toSet()
        val outcome = VaultRules.applyReward(
            VaultSnapshot(unlockedIds = all),
            RewardSource.WelcomeBack,
            Random(3),
        )
        assertTrue(outcome.result.isDuplicate)
        assertTrue(outcome.result.duplicateBonusXp > 0)
        assertEquals(
            VaultRules.xpFor(RewardSource.WelcomeBack) + outcome.result.duplicateBonusXp,
            outcome.result.xpGained,
        )
        assertEquals(all, outcome.snapshot.unlockedIds)
    }

    @Test
    fun levelUpIsReported() {
        val outcome = VaultRules.applyReward(
            VaultSnapshot(xp = 45),
            RewardSource.TaskComplete,
            Random(4),
        )
        assertEquals(2, outcome.result.leveledUpTo)
    }

    @Test
    fun sameSourceNeverLosesProgressAcrossRewards() {
        var snapshot = VaultSnapshot()
        repeat(20) {
            val outcome = VaultRules.applyReward(snapshot, RewardSource.StepDone, Random(it))
            assertTrue(outcome.snapshot.xp >= snapshot.xp)
            assertTrue(outcome.snapshot.unlockedIds.containsAll(snapshot.unlockedIds))
            snapshot = outcome.snapshot
        }
    }
}
