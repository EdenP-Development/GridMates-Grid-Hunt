package com.playereden.gridmates.gridhunt

import com.playereden.gridhunt.core.WorldPoint
import kotlin.math.hypot

// Display-only. Every original vertex, crossing landmark and shared route
// junction stays fixed; control points are bounded by the canonical segment.
internal const val STREAM_ROUTE_DEVIATION_METERS = 160.0
internal const val TRAIL_ROUTE_DEVIATION_METERS = 95.0
internal const val STREAM_DECORATION_CLEARANCE_METERS = 325.0
internal const val TRAIL_DECORATION_CLEARANCE_METERS = 180.0

internal data class CartographicCubic(
    val start: WorldPoint, val control1: WorldPoint,
    val control2: WorldPoint, val end: WorldPoint
)

/**
 * Convert the existing polyline into a chain of constrained cubic curves.
 * Neighbor-derived tangents soften bends; projecting controls into the
 * segment's bounding strip keeps the curve within the visual deviation
 * budget by the convex-hull property. No world data or navigation changes.
 */
internal fun cartographicRouteCurves(
    points: List<WorldPoint>, maxDeviation: Double
): List<CartographicCubic> {
    require(points.size >= 2 && maxDeviation.isFinite() && maxDeviation >= 0.0)
    return (0 until points.lastIndex).map { i ->
        val a = points[i]
        val b = points[i + 1]
        val prev = points.getOrElse(i - 1) { a }
        val next = points.getOrElse(i + 2) { b }
        val dx = b.easting - a.easting
        val dy = b.northing - a.northing
        val length = hypot(dx, dy)
        if (length == 0.0) {
            CartographicCubic(a, a, b, b)
        } else {
            val ux = dx / length
            val uy = dy / length
            fun constrain(x: Double, y: Double, minimum: Double, maximum: Double): WorldPoint {
                val rx = x - a.easting
                val ry = y - a.northing
                val along = (rx * ux + ry * uy).coerceIn(minimum, maximum)
                val across = (-rx * uy + ry * ux).coerceIn(-maxDeviation, maxDeviation)
                return WorldPoint(a.easting + along * ux - across * uy,
                    a.northing + along * uy + across * ux)
            }
            val first = constrain(a.easting + (b.easting - prev.easting) / 6.0,
                a.northing + (b.northing - prev.northing) / 6.0,
                length * .08, length * .48)
            val second = constrain(b.easting - (next.easting - a.easting) / 6.0,
                b.northing - (next.northing - a.northing) / 6.0,
                length * .52, length * .92)
            CartographicCubic(a, first, second, b)
        }
    }
}
