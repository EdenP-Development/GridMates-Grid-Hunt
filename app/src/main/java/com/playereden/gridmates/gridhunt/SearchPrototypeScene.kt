package com.playereden.gridmates.gridhunt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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
    return MapScene(
        map = map,
        backdrop = listOf(Color(0xFFCFDBCB), Color(0xFFB4C9B3)),
        paper = Color(0xFFEDE4CB),
        gridInk = Color(0x88778667),
        drawTerrain = { bounds, camera, p ->
            require(bounds == map.bounds)
            val cellSize = (camera.pixelsPerMeter * 1000.0).toFloat()
            // Subtle noninteractive ground patches, independent of the target.
            for (cell in map.cells) {
                if ((cell.eastIndex * 17 + cell.northIndex * 31) % 5 == 0) {
                    val point = p(cell.westMeters + 500.0, cell.southMeters + 500.0)
                    if (point.x in -cellSize..(size.width + cellSize) &&
                        point.y in -cellSize..(size.height + cellSize)) {
                        drawOval(Color(0x226D9566),
                            topLeft = point - Offset(cellSize * .35f, cellSize * .28f),
                            size = Size(cellSize * .7f, cellSize * .56f))
                    }
                }
            }
            // Low-contrast woodland clusters, deliberately excluded from landmark
            // cells and drawn below paths so they cannot hide searchable objects.
            val occupied = map.landmarks.map { it.cell }.toSet()
            for (cell in map.cells) {
                if (cell in occupied || (cell.eastIndex * 37 + cell.northIndex * 19) % 7 > 1) continue
                val point = p(cell.westMeters + 500.0, cell.southMeters + 500.0)
                if (point.x !in -cellSize..(size.width + cellSize) ||
                    point.y !in -cellSize..(size.height + cellSize)) continue
                // Decorative groves use a stable cell seed, never the objective.
                val seed = cell.eastIndex * 37 + cell.northIndex * 19
                drawOval(Color(0x18728A58), point - Offset(cellSize * .37f, cellSize * .22f),
                    Size(cellSize * .74f, cellSize * .44f))
                for (i in 0..2) {
                    val c = point + Offset((i - 1) * cellSize * .21f,
                        (((seed + i * 7) % 5) - 2) * cellSize * .055f)
                    val r = cellSize * (.105f + ((seed + i * 3) % 4) * .012f)
                    drawOval(Color(0x224A6644), c + Offset(-r, r * .38f), Size(r * 2.2f, r * .95f))
                    if ((seed + i) % 3 == 0) {
                        // Quiet tapered evergreen silhouette, distinct from named landmark art.
                        val tree = Path().apply {
                            moveTo(c.x, c.y - r * 1.55f)
                            lineTo(c.x - r * .72f, c.y - r * .12f)
                            lineTo(c.x - r * .4f, c.y - r * .12f)
                            lineTo(c.x - r, c.y + r * .66f)
                            lineTo(c.x + r, c.y + r * .66f)
                            lineTo(c.x + r * .4f, c.y - r * .12f)
                            lineTo(c.x + r * .72f, c.y - r * .12f)
                            close()
                        }
                        drawPath(tree, Color(0x66728F62))
                    } else {
                        drawOval(Color(0x6686A370), c - Offset(r, r * .9f), Size(r * 2f, r * 1.8f))
                        drawOval(Color(0x559EAF7A), c - Offset(r * .72f, r * .75f), Size(r * 1.2f, r))
                    }
                }
            }
            // Water and trails are below every canonical landmark and grid overlay.
            fun route(points: List<WorldPoint>, color: Color, width: Float) {
                val path = Path().apply {
                    val first = p(points.first().easting, points.first().northing)
                    moveTo(first.x, first.y)
                    points.drop(1).forEach { point ->
                        val next = p(point.easting, point.northing)
                        lineTo(next.x, next.y)
                    }
                }
                drawPath(path, color, style = Stroke(width = width,
                    cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            for (stream in listOf(terrain.stream, SearchTerrainPrototype.westernStream)) {
                route(stream, Color(0x4483A783), cellSize * .32f)
                route(stream, Color(0xFF9BB5A2), cellSize * .22f)
                route(stream, Color(0xFF79A7AE), cellSize * .15f)
                route(stream, Color(0x669BC4C7), cellSize * .065f)
            }
            for (trail in terrain.trails) {
                route(trail, Color(0x338E7953), cellSize * .15f)
                route(trail, Color(0xFFB69B70), cellSize * .105f)
                route(trail, Color(0xFFDDC49B), cellSize * .065f)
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
