package com.playereden.gridmates.gridhunt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.playereden.gridhunt.core.ExplorationMap
import com.playereden.gridhunt.core.SearchExpeditionPrototype
import com.playereden.gridhunt.core.SearchTerrainPrototype
import com.playereden.gridhunt.core.WorldPoint
import com.playereden.gridhunt.core.WoodlandLandmark
import com.playereden.gridhunt.core.WoodlandLandmarks

/** Exact candidate allowlist. Never substitute this for a published scene. */
internal fun isExpandedSearchMap(map: ExplorationMap): Boolean =
    map == SearchExpeditionPrototype.survey.chapter.map ||
        map == SearchExpeditionPrototype.milestone.chapter.map

/**
 * Shared woodland illustration language for readability experiments.
 * All features (including distractors) are drawn from canonical map data.
 * No active objective, answer or target selection is supplied to this renderer.
 */
internal fun DrawScope.drawSearchPrototypeSymbol(landmark: WoodlandLandmark, center: Offset, radius: Float, sprite: ImageBitmap? = null) {
    if (sprite != null) {
        val side = (radius * 2f).roundToInt().coerceAtLeast(1)
        drawImage(sprite, dstOffset = IntOffset((center.x - side / 2f).roundToInt(),
            (center.y - side / 2f).roundToInt()), dstSize = IntSize(side, side))
        return
    }
    if (WoodlandLandmarks.byId(landmark.id) == landmark) {
        drawWoodlandLandmark(landmark.id, center, radius * .72f, false)
        return
    }
    drawSearchLandmarkIllustration(landmark.id, center, radius)
}

@Composable
internal fun SearchPrototypeSwatch(landmark: WoodlandLandmark, symbolSize: Dp) {
    val sprite = expandedWoodlandBitmap(landmark.id)
    Canvas(Modifier.size(symbolSize).background(Color(0xFFF3E8CE))
        .semantics { contentDescription = landmark.name + " map symbol" }) {
        drawSearchPrototypeSymbol(landmark, center, size.minDimension * .43f, sprite)
    }
}

@Composable
internal fun searchPrototypeScene(map: ExplorationMap): MapScene {
    require(isExpandedSearchMap(map))
    val terrain = SearchTerrainPrototype.forMap(map)
    val sprites = expandedWoodlandBitmaps(map.landmarks.map { it.id })
    val vegetation = vegetationBitmaps()
    val waterCurves = remember(map) {
        listOf(terrain.stream, SearchTerrainPrototype.westernStream)
            .map { cartographicRouteCurves(it, STREAM_ROUTE_DEVIATION_METERS) }
    }
    val trailCurves = remember(map) {
        terrain.trails.map { cartographicRouteCurves(it, TRAIL_ROUTE_DEVIATION_METERS) }
    }
    val placements = remember(map) { searchVegetationPlacements(map) }
    return MapScene(
        map = map,
        backdrop = listOf(Color(0xFFCFDBCB), Color(0xFFB4C9B3)),
        paper = Color(0xFFEDE4CB),
        gridInk = Color(0x88778667),
        drawTerrain = { bounds, camera, p ->
            require(bounds == map.bounds)
            val cellSize = (camera.pixelsPerMeter * 1000.0).toFloat()
            // Overlapping, irregular woodland washes rather than repeated cell circles.
            // These are purely decorative: no contours, named terrain or answer changes.
            fun wash(e: Double, n: Double, re: Double, rn: Double, seed: Int, ink: Color) {
                val points = (0 until 14).map { i ->
                    val angle = i * Math.PI / 7.0
                    val variation = .87 + .12 * kotlin.math.sin(angle * 3 + seed * .71) + .08 * kotlin.math.cos(angle * 5 + seed * .39)
                    p(e + kotlin.math.cos(angle) * re * variation,
                        n + kotlin.math.sin(angle) * rn * variation)
                }
                val patch = Path().apply {
                    val first = (points.last() + points.first()) / 2f
                    moveTo(first.x, first.y)
                    points.forEachIndexed { i, point ->
                        val next = points[(i + 1) % points.size]
                        val mid = (point + next) / 2f
                        quadraticBezierTo(point.x, point.y, mid.x, mid.y)
                    }
                    close()
                }
                drawPath(patch, ink)
            }
            for (cell in map.cells) {
                val seed = Math.floorMod(cell.eastIndex * 37 + cell.northIndex * 19, 997)
                if (seed % 7 > 1) continue
                val e = cell.westMeters + 500.0 + (seed % 7 - 3) * 95.0
                val n = cell.southMeters + 500.0 + (seed % 9 - 4) * 65.0
                val center = p(e,n)
                if (center.x !in -cellSize*2..(size.width + cellSize*2) ||
                    center.y !in -cellSize*2..(size.height + cellSize*2)) continue
                val re = 950.0 + (seed % 5) * 150.0
                val rn = 650.0 + (seed % 4) * 140.0
                wash(e,n,re,rn,seed,Color(0x20799A67))
                wash(e+130,n-90,re*.66,rn*.75,seed+11,Color(0x1291AC73))
            }
            // Ground-anchored decoration, independent of objective and camera.
            for (plant in placements) {
                val bitmap = vegetation[plant.artwork] ?: continue
                val ground = p(plant.easting, plant.northing)
                val side = (plant.meters * camera.pixelsPerMeter).toFloat()
                if (side < 3f || ground.x + side < 0 || ground.x - side > size.width ||
                    ground.y + side < 0 || ground.y - side > size.height) continue
                val pixels = side.roundToInt().coerceAtLeast(1)
                val origin = IntOffset(
                    (ground.x - pixels * plant.artwork.anchorX).roundToInt(),
                    (ground.y - pixels * plant.artwork.anchorY).roundToInt())
                val extent = IntSize(pixels, pixels)
                // Overhead canopy shadow follows the actual visible footprint.
                // The illustrated PNG already contains its own ink outline.
                val width = side * plant.artwork.visibleWidth / 512f * .83f
                val height = side * plant.artwork.visibleHeight / 512f * .78f
                drawOval(Color(0x20665E40),
                    topLeft = ground - Offset(width / 2f, height / 2f) + Offset(side * .025f, side * .035f),
                    size = Size(width, height))
                drawImage(bitmap, dstOffset = origin, dstSize = extent, alpha = .92f)
            }
            // Water and trails are below every canonical landmark and grid overlay.
            fun routePath(segments: List<CartographicCubic>): Path =
                Path().apply {
                    val first = p(segments.first().start.easting, segments.first().start.northing)
                    moveTo(first.x, first.y)
                    for (segment in segments) {
                        val c1 = p(segment.control1.easting, segment.control1.northing)
                        val c2 = p(segment.control2.easting, segment.control2.northing)
                        val end = p(segment.end.easting, segment.end.northing)
                        cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)
                    }
                }
            fun route(path: Path, color: Color, width: Float) {
                drawPath(path, color, style = Stroke(width = width,
                    cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            for (stream in waterCurves) {
                val path = routePath(stream)
                // A subdued wet bank, darker river edge and broad water surface
                // read as one watercourse rather than three parallel stripes.
                route(path, Color(0x337A9D78), cellSize * .30f)
                route(path, Color(0xFF91AA93), cellSize * .22f)
                route(path, Color(0xFF6F9D9F), cellSize * .17f)
                route(path, Color(0xFF94B9B8), cellSize * .11f)
            }
            for (trail in trailCurves) {
                val path = routePath(trail)
                route(path, Color(0x268D7855), cellSize * .15f)
                route(path, Color(0xFFC3AB83), cellSize * .115f)
                route(path, Color(0xFFDDC9A4), cellSize * .078f)
            }
            val radius = (cellSize * .32f).coerceIn(4f, 28f)
            for (landmark in map.landmarks) {
                val point = p(landmark.point.easting, landmark.point.northing)
                if (point.x in -radius..(size.width + radius) &&
                    point.y in -radius..(size.height + radius)) {
                    drawSearchPrototypeSymbol(landmark, point, radius, sprites[landmark.id])
                }
            }
        }
    )
}
