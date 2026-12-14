package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class GrandExpeditionTest {
    private val run = GrandExpedition.run
    private val chapter = GrandExpedition.chapter
    private val map = GrandExpedition.map

    @Test fun mapIdentityAndMissionPartitionRemainIndependent() {
        assertSame(SearchExpeditionPrototype.milestone.chapter.map, map)
        assertEquals(144, map.cells.size)
        assertEquals(20, map.landmarks.size)
        assertEquals(16, run.size)
        assertEquals(16, chapter.objectives.map { it.expectedCell }.distinct().size)
        assertEquals(listOf(4,4,4,4), GrandExpedition.plan.missions.map { it.objectiveIds.size })
        assertEquals(listOf(2,0,10,4), ExpeditionVerb.values().map { verb ->
            chapter.objectives.count { it.verb == verb }
        })
        assertFalse(SearchExpeditionPrototype.stages.any { it.chapter.id == chapter.id })
        assertFalse(ExplorationMaps.all.contains(map))
        assertNotEquals(WoodlandExpedition.saveName, GrandExpedition.saveName)
        assertNotEquals(WoodlandSupplyExpedition.saveName, GrandExpedition.saveName)
        assertNotEquals(WoodlandReturnExpedition.saveName, GrandExpedition.saveName)
        assertEquals("gridhunt_grand_expedition_r1", GrandExpedition.saveName)
    }

    @Test fun allAnswersAcceptOnlyTheirCanonicalTargetAndCorrectInputType() {
        assertEquals(listOf("2235","2234","2736","2339","3037","2343","3042","2744",
            "2142","2136","2245","3240","3144","3245","2934","2334"),
            chapter.objectives.map { it.expectedCell.reference })
        chapter.objectives.forEachIndexed { step, objective ->
            assertTrue(objective.expectedCell in map.cells)
            for (cell in map.cells) {
                val accepted = objective.verb != ExpeditionVerb.IDENTIFY_LANDMARK && cell == objective.expectedCell
                assertEquals(if (accepted) step + 1 else step, run.acceptGrid(step, cell.reference))
            }
            for (landmark in map.landmarks) {
                val accepted = objective.verb == ExpeditionVerb.IDENTIFY_LANDMARK && landmark.id == objective.landmarkId
                assertEquals(if (accepted) step + 1 else step, run.acceptLandmark(step, landmark.id))
            }
            for (invalid in listOf(null,"","9999","abcd","12345")) {
                assertEquals(step, run.acceptGrid(step, invalid))
                assertEquals(step, run.acceptLandmark(step, invalid))
            }
            assertEquals(chapter.objectives.take(step).map { it.expectedCell },run.solvedCells(step))
            assertFalse(run.finished(step))
        }
        assertTrue(run.finished(16))
        assertEquals(16,run.acceptGrid(16,"2235"))
        assertEquals(16,run.acceptLandmark(16,"trail-gate"))
    }

    @Test fun phaseBoundariesAndProgressRestoreAreConsistent() {
        for (step in 0..16) {
            assertEquals(step / 4, GrandExpedition.plan.completedMissions(step))
            assertEquals(GrandExpedition.plan.missions.getOrNull(step / 4),
                GrandExpedition.plan.activeMission(step))
            assertEquals(step,run.restoreStep(step))
        }
        assertEquals(0,run.restoreStep(-1))
        assertEquals(16,run.restoreStep(17))
    }
}
