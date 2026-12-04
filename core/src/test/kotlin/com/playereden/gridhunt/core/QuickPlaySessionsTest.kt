package com.playereden.gridhunt.core

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class QuickPlaySessionsTest {
    @Test fun shortSessionsRestoreAndPreferUnusedLocations() {
        for (map in listOf(ExplorationMaps.woodland, WhisperingCoastDraft.map)) {
            for (mode in QuickPlaySessions.modes) {
                for (seed in 0..49) {
                    val first = QuickPlaySessions.fresh(map, mode, random = Random(seed))
                    val restored = requireNotNull(MapHuntSessions.restore(first, map))
                    val count = if (mode == "mixed") 6 else 3
                    assertEquals(count, restored.objectives.size)
                    assertEquals(count, restored.objectives.map { it.cell }.toSet().size)
                    assertEquals(0, restored.step)
                    val next = QuickPlaySessions.fresh(map, mode, first.copy(step = count), Random(seed))
                    val nextCells = requireNotNull(MapHuntSessions.restore(next, map))
                        .objectives.map { it.cell }.toSet()
                    val prior = restored.objectives.map { it.cell }.toSet()
                    if (mode == "grid" || mode == "gold") {
                        assertTrue(nextCells.intersect(prior).isEmpty())
                    }
                    if (mode == "identify" || mode == "checklist") {
                        val available = map.landmarks.map { it.cell }.toSet()
                        assertEquals((count - (available - prior).size).coerceAtLeast(0),
                            nextCells.intersect(prior).size)
                    }
                    assertEquals(restored.objectives,
                        MapHuntSessions.restore(first.copy(step = 1), map)?.objectives)
                }
            }
        }
    }

    @Test fun unrelatedOrInvalidPreviousSessionDoesNotAffectGeneration() {
        val map = ExplorationMaps.woodland
        val expected = QuickPlaySessions.fresh(map, "grid", random = Random(42))
        val wrongMode = QuickPlaySessions.fresh(map, "gold", random = Random(8))
        assertEquals(expected, QuickPlaySessions.fresh(map, "grid", wrongMode, Random(42)))
        val invalid = expected.copy(mapRevision = map.revision + 1)
        assertEquals(expected, QuickPlaySessions.fresh(map, "grid", invalid, Random(42)))
    }
}
