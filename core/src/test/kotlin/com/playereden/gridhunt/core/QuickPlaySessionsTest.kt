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

    @Test fun extendedReplayCoversAvailableLocationsWithoutAvoidableAdjacentRepeats() {
        for (map in listOf(ExplorationMaps.woodland, WhisperingCoastDraft.map)) {
            for (mode in QuickPlaySessions.modes) {
                val random = Random(4804)
                val landmarkCells = map.landmarks.map { it.cell }.toSet()
                val eligible = if (mode in listOf("identify", "checklist")) landmarkCells else map.cells.toSet()
                val seen = mutableSetOf<GridCell>()
                val sequences = mutableSetOf<Pair<String, String>>()
                var previous: MapHuntSession? = null
                var priorCells = emptySet<GridCell>()
                val count = if (mode == "mixed") 6 else 3
                repeat(100) { index ->
                    val label = "${map.id}/$mode/session=$index"
                    val session = QuickPlaySessions.fresh(map, mode, previous, random)
                    val restored = requireNotNull(MapHuntSessions.restore(session, map))
                    val cells = restored.objectives.map { it.cell }.toSet()
                    assertEquals(label, count, cells.size)
                    assertEquals(label, 0, restored.step)
                    assertTrue(label, cells.all { it in eligible })
                    if (mode == "mixed") {
                        assertEquals(label, setOf("grid", "gold", "identify", "checklist"),
                            restored.objectives.map { it.type }.toSet())
                        val selectedLandmarks = restored.objectives
                            .filter { it.type in listOf("identify", "checklist") }.map { it.cell }.toSet()
                        assertTrue(label, selectedLandmarks.all { it in landmarkCells })
                        assertEquals(label, (2 - (landmarkCells - priorCells).size).coerceAtLeast(0),
                            selectedLandmarks.intersect(priorCells).size)
                        val ordinary = cells - selectedLandmarks
                        assertEquals(label, (count - 2 - (eligible - selectedLandmarks - priorCells).size).coerceAtLeast(0),
                            ordinary.intersect(priorCells).size)
                    } else {
                        assertEquals(label, (count - (eligible - priorCells).size).coerceAtLeast(0),
                            cells.intersect(priorCells).size)
                    }
                    assertEquals(label, restored.objectives,
                        MapHuntSessions.restore(session.copy(step = count), map)?.objectives)
                    seen.addAll(cells)
                    sequences.add(session.codes to session.kinds)
                    priorCells = cells
                    previous = session.copy(step = count)
                }
                assertEquals("${map.id}/$mode location coverage", eligible, seen)
                assertTrue("${map.id}/$mode ordered variety: ${sequences.size}", sequences.size >= 6)
                println("Replay audit: ${map.id}/$mode 100 sessions, ${seen.size}/${eligible.size} locations, ${sequences.size} distinct ordered hunts")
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
