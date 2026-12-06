package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class ExpeditionMissionTest {
    private val chapter = WoodlandFieldSurveyCandidate.chapter
    private val ids = chapter.objectives.map { it.id }

    private fun mission(id: String, objectives: List<String>) = ExpeditionMission(
        id, "Mission $id", "Explore the woodland.", "Discovery recorded.",
        MissionDifficulty.MODERATE, MissionLength.STANDARD, objectives
    )

    private val missions = listOf(
        mission("journal", ids.take(4)),
        mission("baseline", ids.subList(4, 8)),
        mission("survey", ids.drop(8))
    )

    @Test fun everyObjectiveStepMapsToCorrectMission() {
        val plan = ExpeditionMissionPlan(chapter, missions)
        assertEquals(3, plan.missionCount)
        assertEquals(12, plan.objectiveCount)
        assertFalse(plan.meetsInitialContentTarget)
        for (step in 0..12) {
            assertEquals(step / 4, plan.completedMissions(step))
            assertEquals(missions.getOrNull(step / 4), plan.activeMission(step))
        }
        assertEquals(chapter.objectives.subList(4, 8), plan.objectivesFor("baseline"))
        assertThrows(IllegalArgumentException::class.java) { plan.activeMission(-1) }
        assertThrows(IllegalArgumentException::class.java) { plan.completedMissions(13) }
        assertThrows(IllegalArgumentException::class.java) { plan.objectivesFor("unknown") }
    }

    @Test fun unequalMissionLengthsAndSingleObjectiveMissionsWork() {
        val plan = ExpeditionMissionPlan(chapter, listOf(
            mission("first", ids.take(1)),
            mission("middle", ids.subList(1, 5)),
            mission("last", ids.drop(5))
        ))
        val expected = listOf(0, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 3)
        assertEquals(expected, (0..12).map(plan::completedMissions))
    }

    @Test fun invalidPartitionsFailClosed() {
        assertThrows(IllegalArgumentException::class.java) { ExpeditionMissionPlan(chapter, emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { ExpeditionMissionPlan(chapter, missions.dropLast(1)) }
        assertThrows(IllegalArgumentException::class.java) { ExpeditionMissionPlan(chapter, missions.reversed()) }
        assertThrows(IllegalArgumentException::class.java) {
            ExpeditionMissionPlan(chapter, listOf(missions[0], missions[1].copy(id = missions[0].id), missions[2]))
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExpeditionMissionPlan(chapter, listOf(missions[0], mission("bad", listOf("unknown") + ids.subList(5, 8)), missions[2]))
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExpeditionMissionPlan(chapter, listOf(missions[0], mission("overlap", ids.subList(3, 8)), missions[2]))
        }
        assertThrows(IllegalArgumentException::class.java) { mission("empty", emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { mission("duplicate", listOf(ids.first(), ids.first())) }
    }

    @Test fun targetCountsMissionsNotObjectives() {
        val expanded = chapter.copy(objectives = chapter.objectives + chapter.objectives.map {
            it.copy(id = "additional-" + it.id)
        })
        val grouped = ExpeditionMissionPlan(expanded, listOf(mission("all", expanded.objectives.map { it.id })))
        assertFalse(grouped.meetsInitialContentTarget)
        val separate = ExpeditionMissionPlan(expanded, expanded.objectives.map { mission(it.id, listOf(it.id)) })
        assertEquals(24, separate.missionCount)
        assertTrue(separate.meetsInitialContentTarget)
    }
}
