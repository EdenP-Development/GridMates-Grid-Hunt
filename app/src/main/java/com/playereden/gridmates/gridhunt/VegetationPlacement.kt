package com.playereden.gridmates.gridhunt

import com.playereden.gridhunt.core.ExplorationMap
import com.playereden.gridhunt.core.SearchTerrainPrototype
import com.playereden.gridhunt.core.WorldPoint
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.cos
import kotlin.random.Random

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
        if (cell in occupied) continue
        // Absolute world coordinates keep the pattern independent of viewport,
        // objective, and map-local row/column offsets. Broad patches form groves
        // and clearings rather than evenly spaced three-sprite rows.
        val random = Random(cell.eastIndex * 73856093 xor cell.northIndex * 19349663)
        val x = cell.westMeters + 500.0
        val y = cell.southMeters + 500.0
        val density = .58 * sin(x * .0017 + y * .00034) +
            .42 * cos(y * .0015 - x * .00022)
        val coniferStand = sin(x * .0011 - y * .00083) > 0.0
        val attempts = when {
            density < -.38 -> if (random.nextDouble() < .35) 1 else 0
            density < .05 -> 1
            density < .55 -> 2
            else -> 3 + random.nextInt(2)
        }
        repeat(attempts) {
            val treeChance = when {
                density < -.38 -> .18
                density < .05 -> .36
                else -> .67
            }
            val kind = if (random.nextDouble() < treeChance) {
                val pine = if (coniferStand) random.nextDouble() < .72 else random.nextDouble() < .22
                val mature = random.nextDouble() < .56
                if (pine) {
                    if (mature) VegetationArtwork.MATURE_PINE else VegetationArtwork.YOUNG_PINE
                } else {
                    if (mature) VegetationArtwork.MATURE_OAK else VegetationArtwork.YOUNG_OAK
                }
            } else {
                when (random.nextInt(10)) {
                    0, 1, 2, 3 -> VegetationArtwork.GROUND_FLOWERS
                    4, 5 -> VegetationArtwork.FERN
                    6, 7, 8 -> VegetationArtwork.BERRY_SHRUB
                    else -> VegetationArtwork.FLOWERING_SHRUB
                }
            }
            val meters = when (kind) {
                VegetationArtwork.MATURE_OAK, VegetationArtwork.MATURE_PINE ->
                    390.0 + random.nextDouble() * 100.0
                VegetationArtwork.YOUNG_OAK, VegetationArtwork.YOUNG_PINE ->
                    260.0 + random.nextDouble() * 100.0
                else -> 160.0 + random.nextDouble() * 100.0
            }
            val e = cell.westMeters + 105.0 + random.nextDouble() * 790.0
            val n = cell.southMeters + 105.0 + random.nextDouble() * 790.0
            val half = meters / 2
            val top = n + meters * kind.anchorY
            val bottom = n - meters * (1 - kind.anchorY)
            if (!map.bounds.contains(WorldPoint(e - half, bottom)) ||
                !map.bounds.contains(WorldPoint(e + half, top))) return@repeat
            // Keep the existing conservative route/landmark envelopes.
            val reach = hypot(half, meters * maxOf(kind.anchorY, 1f - kind.anchorY))
            if (map.landmarks.any { hypot(it.point.easting - e, it.point.northing - n) < reach + 350.0 }) return@repeat
            if (streams.any { line -> line.zipWithNext().any { (a,b) -> distanceToSegment(e,n,a,b) < reach + STREAM_DECORATION_CLEARANCE_METERS } }) return@repeat
            if (terrain.trails.any { line -> line.zipWithNext().any { (a,b) -> distanceToSegment(e,n,a,b) < reach + TRAIL_DECORATION_CLEARANCE_METERS } }) return@repeat
            // Allow close vegetation groups but reject almost-coincident canopies.
            // This includes neighboring cells, not just the current candidate cell.
            if (result.any { hypot(it.easting - e, it.northing - n) < (it.meters + meters) * .38 + 30.0 }) return@repeat
            result += VegetationPlacement(kind, e, n, meters)
        }
    }
    // North first, so southern foreground plants naturally overlap northern ones.
    return result.sortedWith(compareByDescending<VegetationPlacement> { it.northing }.thenBy { it.easting })
}
