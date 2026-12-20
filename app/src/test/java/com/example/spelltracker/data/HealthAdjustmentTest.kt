package com.example.spelltracker.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HealthAdjustmentTest {
    private val hero = HpState(maxHp = 20, currentHp = 18, tempHp = 3)

    @Test fun temporaryHpAbsorbsSmallHits() {
        assertEquals(hero.copy(tempHp = 1), hero.adjusted(-2))
    }

    @Test fun overflowDamageReducesCurrentHpOnce() {
        assertEquals(HpState(20, 16, 0), hero.adjusted(-5))
    }

    @Test fun healingCapsAtMaximumAndKeepsTemporaryHp() {
        assertEquals(hero.copy(currentHp = 20), hero.adjusted(5))
    }

    @Test fun damageCannotDropBelowZero() {
        assertEquals(HpState(20, 0, 0), hero.adjusted(-100))
    }
}
