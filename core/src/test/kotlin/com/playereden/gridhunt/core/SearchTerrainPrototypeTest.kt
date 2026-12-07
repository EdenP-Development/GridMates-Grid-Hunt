package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class SearchTerrainPrototypeTest {
    private val medium = SearchExpeditionPrototype.survey.chapter.map
    private val large = SearchExpeditionPrototype.milestone.chapter.map

    @Test fun terrainRemainsStableAcrossExpansion() {
        assertEquals(SearchTerrainPrototype.forMap(medium), SearchTerrainPrototype.forMap(large))
        assertTrue(runCatching { SearchTerrainPrototype.forMap(ExplorationMaps.woodland) }.isFailure)
    }

    @Test fun streamAndTrailConnectionsUseCanonicalLandmarkPoints() {
        for (map in listOf(medium, large)) {
            val terrain = SearchTerrainPrototype.forMap(map)
            fun point(id: String) = requireNotNull(map.landmark(id)).point
            assertTrue(point("wooden-bridge") in terrain.stream)
            assertTrue(point("reed-pool") in terrain.stream)
            for (id in listOf("wooden-bridge", "survey-cabin", "forked-oak", "stone-arch")) {
                assertTrue("$id must connect to a trail", terrain.trails.any { point(id) in it })
            }
            assertTrue(terrain.trails.all { it.size >= 2 && it.zipWithNext().all { (a,b) -> a != b } })
            assertTrue(terrain.stream.zipWithNext().all { (a,b) -> a != b })
        }
        assertTrue(requireNotNull(large.landmark("water-wheel")).point in SearchTerrainPrototype.westernStream)
    }
}
