package com.playereden.gridmates.gridhunt

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.playereden.gridhunt.core.ExplorationMap
import com.playereden.gridhunt.core.SearchExpeditionPrototype
import com.playereden.gridhunt.core.WoodlandLandmark
import com.playereden.gridhunt.core.WoodlandLandmarks

/** Exact candidate allowlist. Never substitute this for a published scene. */
internal fun isExpandedSearchMap(map: ExplorationMap): Boolean =
    map == SearchExpeditionPrototype.survey.chapter.map ||
        map == SearchExpeditionPrototype.milestone.chapter.map

/**
 * Temporary cartographic symbol language for readability experiments.
 * All features (including distractors) are drawn from canonical map data.
 * No active objective, answer or target selection is supplied to this renderer.
 */
internal fun DrawScope.drawSearchPrototypeSymbol(landmark: WoodlandLandmark, center: Offset, radius: Float) {
    if (WoodlandLandmarks.byId(landmark.id) == landmark) {
        drawWoodlandLandmark(landmark.id, center, radius * .72f, false)
        return
    }
    val ink = Color(0xFF425E49)
    drawCircle(Color(0xFFECE2C5), radius, center)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(54, 75, 56)
        textAlign = Paint.Align.CENTER
        textSize = radius * 1.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawText(landmark.glyph, center.x,
            center.y - (paint.ascent() + paint.descent()) / 2f, paint)
    }
    drawCircle(ink, radius, center, style = androidx.compose.ui.graphics.drawscope.Stroke(radius * .08f))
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
