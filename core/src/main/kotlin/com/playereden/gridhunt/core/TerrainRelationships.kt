package com.playereden.gridhunt.core

import kotlin.math.hypot

/** World-space geometry only; proximity is not a claim of navigability. */
object TerrainRelationships {
    fun distanceToRoute(point: WorldPoint, route: List<WorldPoint>): Double {
        require(route.size >= 2)
        require((route + point).all { it.easting.isFinite() && it.northing.isFinite() })
        return route.zipWithNext().minOf { (a, b) ->
            val dx = b.easting - a.easting
            val dy = b.northing - a.northing
            val lengthSquared = dx * dx + dy * dy
            require(lengthSquared.isFinite() && lengthSquared > 0.0)
            val t = (((point.easting - a.easting) * dx +
                (point.northing - a.northing) * dy) / lengthSquared).coerceIn(0.0, 1.0)
            hypot(point.easting - (a.easting + t * dx),
                point.northing - (a.northing + t * dy))
        }
    }

    fun besideRoute(point: WorldPoint, route: List<WorldPoint>, maxMeters: Double): Boolean {
        require(maxMeters.isFinite() && maxMeters >= 0.0)
        return distanceToRoute(point, route) <= maxMeters
    }
}
