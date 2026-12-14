package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class UnifiedAdventureCandidateTest {
    @Test fun compositionRetainsCanonicalAnswersAndRegionalPacing() {
        val missions = UnifiedAdventureCandidate.missions
        assertEquals(24, missions.size)
        assertEquals(listOf(10, 4, 4, 6), missions.groupBy { it.region }.values.map { it.size })
        assertEquals(24, missions.map { it.id }.distinct().size)
        for (entry in missions) {
            assertEquals(entry.mission.objectiveIds, entry.objectives.map { it.id })
            assertTrue(entry.objectives.all { it in entry.source.objectives })
        }
        for ((chapter, entries) in missions.groupBy { it.source }) {
            assertEquals(chapter.objectives, entries.flatMap { it.objectives })
        }
        assertEquals(GrandExpedition.map, missions[14].source.map)
    }

    @Test fun progressionOnlyAcceptsExactOrderedPrefix() {
        val missions = UnifiedAdventureCandidate.missions
        val ids = missions.map { it.id }
        for (i in 0..ids.size) assertEquals(missions.getOrNull(i), UnifiedAdventureCandidate.next(ids.take(i)))
        assertTrue(runCatching { UnifiedAdventureCandidate.next(listOf(ids[1])) }.isFailure)
        assertTrue(runCatching { UnifiedAdventureCandidate.next(listOf(ids[0], ids[0])) }.isFailure)
        assertTrue(runCatching { UnifiedAdventureCandidate.next(ids + "unknown") }.isFailure)
    }
}
