package com.playereden.gridmates.gridhunt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
internal fun DrawScope.drawSearchPrototypeSymbol(landmark: WoodlandLandmark, center: Offset, radius: Float) {
    if (WoodlandLandmarks.byId(landmark.id) == landmark) {
        drawWoodlandLandmark(landmark.id, center, radius * .72f, false)
        return
    }
    drawSearchLandmarkIllustration(landmark.id, center, radius)
}

@Composable
internal fun SearchPrototypeSwatch(landmark: WoodlandLandmark, symbolSize: Dp) {
    Canvas(Modifier.size(symbolSize).background(Color(0xFFF3E8CE))
        .semantics { contentDescription = landmark.name + " map symbol" }) {
        drawSearchPrototypeSymbol(landmark, center, size.minDimension * .35f)
    }
}

internal fun searchPrototypeScene(map: ExplorationMap): MapScene {
    require(isExpandedSearchMap(map))
    val terrain = SearchTerrainPrototype.forMap(map)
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
                for (i in 0..2) {
                    val c = point + Offset((i - 1) * cellSize * .19f, (i % 2) * cellSize * .13f)
                    drawCircle(Color(0x557B9967), cellSize * .13f, c)
                    drawCircle(Color(0x44729357), cellSize * .085f, c - Offset(cellSize * .025f, cellSize * .04f))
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
                route(stream, Color(0xFF8DAE91), cellSize * .28f)
                route(stream, Color(0xFF79A7AE), cellSize * .16f)
            }
            for (trail in terrain.trails) {
                route(trail, Color(0xFFB69B70), cellSize * .115f)
                route(trail, Color(0xFFD5BB91), cellSize * .07f)
            }
            val radius = (cellSize * .32f).coerceIn(4f, 28f)
            for (landmark in map.landmarks) {
                val point = p(landmark.point.easting, landmark.point.northing)
                if (point.x in -radius..(size.width + radius) &&
                    point.y in -radius..(size.height + radius)) {
                    drawSearchPrototypeSymbol(landmark, point, radius)
                }
            }
        }
    )
}
