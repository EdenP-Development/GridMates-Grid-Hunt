package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class TerrainRelationshipsTest {
    @Test fun distanceUsesSegmentsAndClampsBeyondEndpoints() {
        val route = listOf(WorldPoint(0.0, 0.0), WorldPoint(1000.0, 0.0))
        assertEquals(100.0, TerrainRelationships.distanceToRoute(WorldPoint(500.0, 100.0), route), 0.000001)
        assertEquals(500.0, TerrainRelationships.distanceToRoute(WorldPoint(1300.0, 400.0), route), 0.000001)
        assertTrue(TerrainRelationships.besideRoute(WorldPoint(500.0, 100.0), route, 100.0))
        assertFalse(TerrainRelationships.besideRoute(WorldPoint(500.0, 100.0), route, 99.0))
        assertTrue(runCatching { TerrainRelationships.distanceToRoute(WorldPoint(0.0, 0.0), listOf(route.first(), route.first())) }.isFailure)
    }

    @Test fun canonicalWaterAndTrailRelationships() {
        val map = GrandExpedition.map
        val terrain = SearchTerrainPrototype.forMap(map)
        fun point(id: String) = requireNotNull(map.landmark(id)).point
        assertTrue(TerrainRelationships.besideRoute(point("water-wheel"), SearchTerrainPrototype.westernStream, 0.0))
        assertTrue(TerrainRelationships.besideRoute(point("wooden-bridge"), terrain.stream, 0.0))
        assertTrue(terrain.trails.any { TerrainRelationships.besideRoute(point("wooden-bridge"), it, 0.0) })
        assertFalse(TerrainRelationships.besideRoute(point("lookout"), terrain.stream, 100.0))
    }
}
