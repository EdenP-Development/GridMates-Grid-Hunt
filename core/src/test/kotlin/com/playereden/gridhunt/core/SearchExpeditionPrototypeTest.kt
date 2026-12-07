package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class SearchExpeditionPrototypeTest {
    private val stages = SearchExpeditionPrototype.stages

    @Test fun scaleAndRecoveryFollowSearchFirstDesign() {
        assertEquals(listOf(36, 100, 144, 100), stages.map { it.chapter.map.cells.size })
        assertEquals(listOf(4, 12, 20, 12), stages.map { it.chapter.map.landmarks.size })
        assertEquals(listOf(1, 2, 3, 1), stages.map { it.objectiveCount })
        assertEquals(4, stages.map { it.chapter.id }.distinct().size)
        assertEquals(stages[1].chapter.map, stages[3].chapter.map)
        assertEquals(MissionDifficulty.CHALLENGING, stages[2].missions.single().difficulty)
        assertEquals(MissionDifficulty.EASY, stages[3].missions.single().difficulty)
    }

    @Test fun expandingRegionsPreserveEarlierLandmarks() {
        for ((small, large) in stages.take(3).zipWithNext()) {
            assertTrue(large.chapter.map.cells.containsAll(small.chapter.map.cells))
            for (landmark in small.chapter.map.landmarks) {
                assertEquals(landmark, large.chapter.map.landmark(landmark.id))
            }
        }
        for (stage in stages) {
            val map = stage.chapter.map
            assertEquals(map.landmarks.size, map.landmarks.map { it.cell }.distinct().size)
            assertTrue(map.landmarks.all { it.cell in map.cells })
        }
    }

    @Test fun everySearchAcceptsOnlyItsCanonicalCell() {
        val expected = listOf("2538", "3042", "2343", "2245", "3240", "2142", "2635")
        assertEquals(expected, stages.flatMap { it.chapter.objectives }.map { it.expectedCell.reference })
        for (stage in stages) {
            val run = ExpeditionPlaythrough(stage.chapter, "search_test")
            for ((step, objective) in stage.chapter.objectives.withIndex()) {
                assertEquals(ExpeditionVerb.LOCATE_LANDMARK, objective.verb)
                assertEquals(objective.expectedCell, stage.chapter.map.landmark(requireNotNull(objective.landmarkId))?.cell)
                for (cell in stage.chapter.map.cells) {
                    assertEquals(if (cell == objective.expectedCell) step + 1 else step,
                        run.acceptGrid(step, cell.reference))
                }
                assertEquals(step, run.acceptGrid(step, "9999"))
                assertEquals(step, run.acceptGrid(step, ""))
                assertFalse(run.finished(step))
            }
            assertTrue(run.finished(run.size))
        }
    }
}
