package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class WoodlandFieldMissionCompleteTest {
    private val plan = WoodlandFieldMissionComplete.plan
    private val chapter = plan.chapter

    @Test fun completeChapterPreservesEarlierContentAndCountsActualMissions() {
        val previous = WoodlandFieldMissionSecondDraft.plan
        assertEquals(previous.chapter.objectives, chapter.objectives.take(36))
        assertEquals(previous.missions, plan.missions.take(18))
        assertEquals(24, plan.missionCount)
        assertEquals(48, plan.objectiveCount)
        assertTrue(plan.meetsInitialContentTarget)
        assertEquals(listOf(1,3,4,7,10,12,13,15,17,18,22,24,26,27,30,31,34,36,37,39,40,44,46,48),
            (1..48).filter { plan.completedMissions(it) > plan.completedMissions(it - 1) })
        assertEquals("journal-delivery", plan.activeMission(46)?.id)
        assertNull(plan.activeMission(48))
        assertEquals(mapOf(MissionDifficulty.EASY to 7, MissionDifficulty.MODERATE to 12,
            MissionDifficulty.CHALLENGING to 5), plan.missions.groupingBy { it.difficulty }.eachCount())
    }

    @Test fun lateChapterAnswersAgreeWithMapAndDirectionalArithmetic() {
        val review = chapter.objectives.subList(24, 36)
        val finale = chapter.objectives.drop(36)
        assertEquals(listOf("2840","2941","2638","2937","2839","2840","2538","2542","2640","2940","2838","2941"),
            review.map { it.expectedCell.reference })
        assertEquals(listOf("2740","2640","2541","2439","2641","2838","2842","2641","2837","2942","2941","2437"),
            finale.map { it.expectedCell.reference })
        fun offset(cell: GridCell, east: Int, north: Int) =
            GridCell(cell.eastIndex + east, cell.northIndex + north)
        assertEquals(offset(review[3].expectedCell,-1,2), review[4].expectedCell)
        assertEquals(offset(review[4].expectedCell,0,1), review[5].expectedCell)
        assertEquals(offset(review[7].expectedCell,1,-2), review[8].expectedCell)
        assertEquals(offset(review[9].expectedCell,-1,-2), review[10].expectedCell)
        assertEquals(offset(review[10].expectedCell,1,3), review[11].expectedCell)
        assertEquals(offset(finale[2].expectedCell,-1,-2), finale[3].expectedCell)
        assertEquals(offset(finale[4].expectedCell,2,-3), finale[5].expectedCell)
        assertEquals(offset(finale[5].expectedCell,0,4), finale[6].expectedCell)
        assertEquals(offset(finale[6].expectedCell,-2,-1), finale[7].expectedCell)
        assertEquals(offset(finale[9].expectedCell,0,-1), finale[10].expectedCell)
        assertEquals(chapter.objectives.first().expectedCell, finale.last().expectedCell)
        assertTrue(chapter.objectives.all { it.expectedCell in chapter.map.cells })
    }

    @Test fun everyObjectiveAcceptsOnlyItsCanonicalAnswer() {
        val run = ExpeditionPlaythrough(chapter, "gridhunt_field_complete_test_only")
        for ((step, objective) in chapter.objectives.withIndex()) {
            if (objective.verb == ExpeditionVerb.IDENTIFY_LANDMARK) {
                chapter.map.landmarks.forEach {
                    assertEquals(if (it.id == objective.landmarkId) step + 1 else step,
                        run.acceptLandmark(step, it.id))
                }
            } else {
                chapter.map.cells.forEach {
                    assertEquals(if (it == objective.expectedCell) step + 1 else step,
                        run.acceptGrid(step, it.reference))
                }
            }
            assertFalse(run.finished(step))
        }
        assertTrue(run.finished(48))
    }
}
