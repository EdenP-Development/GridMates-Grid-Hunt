package com.playereden.gridmates.gridhunt

import com.playereden.gridhunt.core.ExplorationMap
import com.playereden.gridhunt.core.SearchTerrainPrototype
import com.playereden.gridhunt.core.WorldPoint
import kotlin.math.hypot

internal data class VegetationPlacement(
    val artwork: VegetationArtwork, val easting: Double, val northing: Double, val meters: Double
)

private fun distanceToSegment(x: Double, y: Double, a: WorldPoint, b: WorldPoint): Double {
    val dx = b.easting - a.easting
    val dy = b.northing - a.northing
    val lengthSquared = dx * dx + dy * dy
    val t = if (lengthSquared == 0.0) 0.0 else
        (((x - a.easting) * dx + (y - a.northing) * dy) / lengthSquared).coerceIn(0.0, 1.0)
    return hypot(x - a.easting - t * dx, y - a.northing - t * dy)
}

/** Stable, decorative only. Reserve the entire sprite envelope, not just its anchor. */
internal fun searchVegetationPlacements(map: ExplorationMap): List<VegetationPlacement> {
    require(isExpandedSearchMap(map))
    val terrain = SearchTerrainPrototype.forMap(map)
    val streams = listOf(terrain.stream, SearchTerrainPrototype.westernStream)
    val occupied = map.landmarks.map { it.cell }.toSet()
    val result = mutableListOf<VegetationPlacement>()
    for (cell in map.cells) {
        val seed = Math.floorMod(cell.eastIndex * 37 + cell.northIndex * 19, 997)
        if (cell in occupied || seed % 7 > 2) continue
        for (i in 0..2) {
            val kind = VegetationArtwork.entries[(seed + i * 4) % VegetationArtwork.entries.size]
            val meters = when (kind) {
                VegetationArtwork.MATURE_OAK, VegetationArtwork.MATURE_PINE -> 410.0
                VegetationArtwork.YOUNG_OAK, VegetationArtwork.YOUNG_PINE, VegetationArtwork.AUTUMN_BROADLEAF -> 330.0
                else -> 230.0
            }
            val e = cell.westMeters + 500.0 + (i - 1) * 235.0
            val n = cell.southMeters + 440.0 + ((seed + i * 7) % 5 - 2) * 40.0
            val half = meters / 2
            val top = n + meters * kind.anchorY
            val bottom = n - meters * (1 - kind.anchorY)
            if (!map.bounds.contains(WorldPoint(e - half, bottom)) ||
                !map.bounds.contains(WorldPoint(e + half, top))) continue
            // Circumscribed envelope around ground anchor conservatively protects routes.
            val reach = hypot(half, meters * maxOf(kind.anchorY, 1f - kind.anchorY))
            if (map.landmarks.any { hypot(it.point.easting - e, it.point.northing - n) < reach + 350.0 }) continue
            if (streams.any { line -> line.zipWithNext().any { (a,b) -> distanceToSegment(e,n,a,b) < reach + 170.0 } }) continue
            if (terrain.trails.any { line -> line.zipWithNext().any { (a,b) -> distanceToSegment(e,n,a,b) < reach + 85.0 } }) continue
            result += VegetationPlacement(kind, e, n, meters)
        }
    }
    // North first, so southern foreground plants naturally overlap northern ones.
    return result.sortedWith(compareByDescending<VegetationPlacement> { it.northing }.thenBy { it.easting })
}
