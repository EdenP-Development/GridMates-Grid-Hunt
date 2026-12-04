package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class AmbientMotionPolicyTest {
    @Test fun boundedAndPeriodic() {
        for (index in 0..11) for (tick in -48..96) {
            val angle = AmbientMotionPolicy.treeAngle(tick, index)
            assertTrue(angle in -1.5f..1.5f)
            assertEquals(angle, AmbientMotionPolicy.treeAngle(tick + 48, index), 0.00001f)
        }
    }
    @Test fun cadenceAndDifferentTreePhases() {
        assertEquals(4800L, AmbientMotionPolicy.TICK_MILLIS * AmbientMotionPolicy.CYCLE_TICKS)
        assertNotEquals(AmbientMotionPolicy.treeAngle(0, 0), AmbientMotionPolicy.treeAngle(0, 3))
    }
}
