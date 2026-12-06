package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class WoodlandFieldMissionDraftTest {
    private val plan = WoodlandFieldMissionDraft.plan
    private val pilot = WoodlandFieldMissionPilot.plan
    private val chapter = plan.chapter
    private val extra = chapter.objectives.drop(pilot.objectiveCount)

    @Test fun extendsPilotWithoutChangingItsAnswersOrMissionBoundaries() {
        assertEquals(3, chapter.revision)
        assertEquals(pilot.chapter.id, chapter.id)
        assertEquals(pilot.chapter.map, chapter.map)
        assertEquals(pilot.chapter.objectives, chapter.objectives.take(12))
        assertEquals(pilot.missions, plan.missions.take(6))
        assertEquals(12, plan.missionCount)
        assertEquals(24, plan.objectiveCount)
        assertFalse(plan.meetsInitialContentTarget)
        assertEquals(listOf(1, 3, 4, 7, 10, 12, 13, 15, 17, 18, 22, 24),
            (1..24).filter { plan.completedMissions(it) > plan.completedMissions(it - 1) })
        assertEquals("verification-assignment", plan.activeMission(12)?.id)
        assertNull(plan.activeMission(24))
    }

    @Test fun newClueAnswersMatchCanonicalCoordinates() {
        assertEquals(listOf("2438", "2737", "2738", "2742", "2641", "2640",
            "2542", "2442", "2441", "2439", "2940", "2739"),
            extra.map { it.expectedCell.reference })
        assertEquals(12, extra.map { it.expectedCell }.distinct().size)
        assertTrue(extra.all { it.expectedCell in chapter.map.cells })
        assertEquals(ReverseTraining.markers.single { it.id == "B" }.cell, extra[3].expectedCell)
        assertEquals(WoodlandLandmarks.acorn.id, extra[4].landmarkId)
        assertEquals(WoodlandLandmarks.acorn.cell, extra[4].expectedCell)

        fun offset(from: GridCell, east: Int, north: Int) =
            GridCell(from.eastIndex + east, from.northIndex + north)

        assertEquals(offset(WoodlandLandmarks.mushrooms.cell, 2, -1), extra[1].expectedCell)
        assertEquals(offset(extra[1].expectedCell, 0, 1), extra[2].expectedCell)
        assertEquals(offset(extra[3].expectedCell, -1, -1), extra[4].expectedCell)
        assertEquals(offset(WoodlandLandmarks.flowers.cell, -2, 0), extra[5].expectedCell)
        assertEquals(offset(ReverseTraining.markers.single { it.id == "D" }.cell, 0, 1),
            extra[6].expectedCell)
        assertEquals(offset(extra[6].expectedCell, -1, 0), extra[7].expectedCell)
        assertEquals(offset(extra[7].expectedCell, 0, -1), extra[8].expectedCell)
        assertEquals(offset(extra[8].expectedCell, 0, -2), extra[9].expectedCell)
        assertEquals(offset(WoodlandLandmarks.waystone.cell, 0, -1), extra[10].expectedCell)
        assertEquals(offset(extra[10].expectedCell, -2, -1), extra[11].expectedCell)
    }

    @Test fun fullDraftAcceptsCorrectAnswersAndRejectsWrongAnswers() {
        val run = ExpeditionPlaythrough(chapter, "gridhunt_field_draft_test_only")
        for ((step, objective) in chapter.objectives.withIndex()) {
            val next = when (objective.verb) {
                ExpeditionVerb.IDENTIFY_LANDMARK -> {
                    val wrong = chapter.map.landmarks.first { it.id != objective.landmarkId }.id
                    assertEquals(step, run.acceptLandmark(step, wrong))
                    run.acceptLandmark(step, objective.landmarkId)
                }
                else -> {
                    val wrong = chapter.map.cells.first { it != objective.expectedCell }.reference
                    assertEquals(step, run.acceptGrid(step, wrong))
                    run.acceptGrid(step, objective.expectedCell.reference)
                }
            }
            assertEquals(step + 1, next)
        }
        assertTrue(run.finished(24))
    }
}
