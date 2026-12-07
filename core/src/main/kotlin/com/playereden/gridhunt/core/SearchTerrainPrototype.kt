package com.playereden.gridhunt.core

/** Candidate environmental geometry, not a navigability or answer contract. */
object SearchTerrainPrototype {
    data class Terrain(val stream: List<WorldPoint>, val trails: List<List<WorldPoint>>)

    fun forMap(map: ExplorationMap): Terrain {
        require(map == SearchExpeditionPrototype.survey.chapter.map ||
            map == SearchExpeditionPrototype.milestone.chapter.map)
        fun p(e: Double, n: Double) = WorldPoint(e,n)
        fun landmark(id: String) = requireNotNull(map.landmark(id)).point
        // Same world-space geometry on both map sizes. Clip at the visible map
        // boundary rather than moving established terrain as the area expands.
        val stream = listOf(
            p(32900.0,44900.0), p(31200.0,42100.0),
            p(29900.0,39900.0), landmark("reed-pool"),
            p(29000.0,37000.0), landmark("wooden-bridge"),
            p(25000.0,35600.0), p(21000.0,34500.0)
        )
        val trails = listOf(
            listOf(p(22500.0,34500.0), p(24500.0,35300.0),
                landmark("wooden-bridge"), p(27800.0,39200.0),
                p(26300.0,42000.0), landmark("survey-cabin"), p(22400.0,45900.0)),
            listOf(p(21300.0,39800.0), landmark("forked-oak"),
                p(26300.0,40100.0), p(28800.0,41200.0), landmark("stone-arch"),
                p(31500.0,44500.0)),
            listOf(p(21400.0,42100.0), p(23300.0,41100.0), p(26300.0,40100.0)),
            listOf(p(26300.0,42000.0), p(27800.0,43900.0), p(31500.0,44500.0),
                p(32500.0,45500.0))
        )
        // Separate watercourse passes the outer wheel. It is a shared
        // world-space line even where outside the medium map.
        return Terrain(stream, trails)
    }

    val westernStream: List<WorldPoint> = listOf(
        WorldPoint(21100.0,46000.0), WorldPoint(21500.0,42500.0),
        WorldPoint(21800.0,40300.0), WorldPoint(21000.0,38000.0),
        WorldPoint(20900.0,34000.0)
    )
}
