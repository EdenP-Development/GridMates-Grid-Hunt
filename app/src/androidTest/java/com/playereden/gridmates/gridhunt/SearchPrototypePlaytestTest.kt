package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SearchPrototypePlaytestTest {
    @get:Rule val compose = createComposeRule()

    @Test fun expandedWoodlandHasDistinctDecodableArtworkForEveryCanonicalLandmark() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val canonicalIds = SearchExpeditionPrototype.milestone.chapter.map.landmarks.map { it.id }.toSet()
        assertEquals(20, canonicalIds.size)
        assertEquals(canonicalIds, expandedWoodlandResources.keys)
        assertEquals(20, expandedWoodlandResources.values.toSet().size)
        for ((id, resource) in expandedWoodlandResources) {
            val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeResource(context.resources, resource, options)
            assertEquals("$id width", 512, options.outWidth)
            assertEquals("$id height", 512, options.outHeight)
        }
        assertNull(expandedWoodlandResources["not-a-canonical-landmark"])
    }

    @Test fun cartographicCurvesPreserveVerticesAndStayInsideReservedCorridors() {
        // Outermost visible stroke radius plus the maximum curve deviation
        // must fit within the decoration clearance even at maximum zoom.
        assertTrue(STREAM_DECORATION_CLEARANCE_METERS >= STREAM_ROUTE_DEVIATION_METERS + 150.0)
        assertTrue(TRAIL_DECORATION_CLEARANCE_METERS >= TRAIL_ROUTE_DEVIATION_METERS + 75.0)
        var curvedSegments = 0
        for (map in listOf(SearchExpeditionPrototype.survey.chapter.map,
            SearchExpeditionPrototype.milestone.chapter.map)) {
            val terrain = SearchTerrainPrototype.forMap(map)
            val routes = listOf(terrain.stream, SearchTerrainPrototype.westernStream)
                .map { it to STREAM_ROUTE_DEVIATION_METERS } +
                terrain.trails.map { it to TRAIL_ROUTE_DEVIATION_METERS }
            for ((points, budget) in routes) {
                val curves = cartographicRouteCurves(points, budget)
                assertEquals(curves, cartographicRouteCurves(points, budget))
                assertEquals(points.size - 1, curves.size)
                for ((i, segment) in curves.withIndex()) {
                    assertEquals(points[i], segment.start)
                    assertEquals(points[i + 1], segment.end)
                    val dx = segment.end.easting - segment.start.easting
                    val dy = segment.end.northing - segment.start.northing
                    val length = kotlin.math.hypot(dx, dy)
                    if (length == 0.0) continue
                    fun check(point: WorldPoint): Double {
                        val x = point.easting - segment.start.easting
                        val y = point.northing - segment.start.northing
                        val along = (x * dx + y * dy) / length
                        val across = kotlin.math.abs(-x * dy + y * dx) / length
                        assertTrue(along >= -.000001 && along <= length + .000001)
                        assertTrue(across <= budget + .000001)
                        return across
                    }
                    val firstOffset = check(segment.control1)
                    val secondOffset = check(segment.control2)
                    if (firstOffset > 1.0 || secondOffset > 1.0) curvedSegments++
                    // Also inspect samples of the actual cubic, not only its controls.
                    for (step in 0..20) {
                        val x = step / 20.0
                        val u = 1.0 - x
                        fun blend(a: Double, b: Double, c: Double, d: Double) =
                            u*u*u*a + 3*u*u*x*b + 3*u*x*x*c + x*x*x*d
                        check(WorldPoint(blend(segment.start.easting, segment.control1.easting,
                            segment.control2.easting, segment.end.easting),
                            blend(segment.start.northing, segment.control1.northing,
                                segment.control2.northing, segment.end.northing)))
                    }
                }
            }
        }
        assertTrue("Actual curves are not just straight segments", curvedSegments > 0)
        val point = WorldPoint(25000.0, 38000.0)
        assertEquals(CartographicCubic(point, point, point, point),
            cartographicRouteCurves(listOf(point, point), STREAM_ROUTE_DEVIATION_METERS).single())
    }

    @Test fun expandedVegetationIsStableVariedAndClearOfCanonicalFeatures() {
        fun segmentDistance(plant: VegetationPlacement, a: WorldPoint, b: WorldPoint): Double {
            val dx = b.easting - a.easting
            val dy = b.northing - a.northing
            val squared = dx * dx + dy * dy
            val along = if (squared == 0.0) 0.0 else
                (((plant.easting - a.easting) * dx + (plant.northing - a.northing) * dy) / squared)
                    .coerceIn(0.0, 1.0)
            return kotlin.math.hypot(plant.easting - (a.easting + along * dx),
                plant.northing - (a.northing + along * dy))
        }
        for (map in listOf(SearchExpeditionPrototype.survey.chapter.map,
            SearchExpeditionPrototype.milestone.chapter.map)) {
            val plants = searchVegetationPlacements(map)
            assertEquals(plants, searchVegetationPlacements(map))
            assertTrue("Nonempty, bounded decoration", plants.size in 10..(map.cells.size * 4))
            assertTrue("Multiple artwork families", plants.map { it.artwork.resourceId }.distinct().size >= 3)
            assertTrue("Nonuniform optical sizes", plants.map { it.meters }.distinct().size > 10)
            val terrain = SearchTerrainPrototype.forMap(map)
            val streams = listOf(terrain.stream, SearchTerrainPrototype.westernStream)
            for ((index, plant) in plants.withIndex()) {
                val half = plant.meters / 2
                val top = plant.northing + plant.meters * plant.artwork.anchorY
                val bottom = plant.northing - plant.meters * (1 - plant.artwork.anchorY)
                assertTrue(map.bounds.contains(WorldPoint(plant.easting - half, bottom)))
                assertTrue(map.bounds.contains(WorldPoint(plant.easting + half, top)))
                val reach = kotlin.math.hypot(half, plant.meters *
                    maxOf(plant.artwork.anchorY, 1f - plant.artwork.anchorY))
                for (landmark in map.landmarks) {
                    assertFalse(landmark.cell.eastIndex == (plant.easting / 1000).toInt() &&
                        landmark.cell.northIndex == (plant.northing / 1000).toInt())
                    assertTrue(kotlin.math.hypot(landmark.point.easting - plant.easting,
                        landmark.point.northing - plant.northing) >= reach + 350.0)
                }
                for (line in streams) for ((a, b) in line.zipWithNext()) {
                    assertTrue(segmentDistance(plant, a, b) >= reach + STREAM_DECORATION_CLEARANCE_METERS - .000001)
                }
                for (line in terrain.trails) for ((a, b) in line.zipWithNext()) {
                    assertTrue(segmentDistance(plant, a, b) >= reach + TRAIL_DECORATION_CLEARANCE_METERS - .000001)
                }
                for (other in plants.drop(index + 1)) {
                    assertTrue(kotlin.math.hypot(plant.easting - other.easting,
                        plant.northing - other.northing) >= (plant.meters + other.meters) * .38 + 30.0)
                }
            }
        }
    }

    @Test fun completeAllFourStagesAndResumePartialSearch() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("gridhunt_search_prototype_r1", Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        val protected = listOf(WoodlandExpedition.saveName, WoodlandFieldSurveyCandidate.run.saveName,
            "gridhunt_candidate_field_missions_r5", "gridhunt_campaign_earned_v1")
            .map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val before = protected.map { it.all.toMap() }
        try {
            check(prefs.edit().clear().commit())
            compose.setContent { SearchPrototypePlaytest {} }
            compose.onNodeWithTag("searchStage0").assertIsEnabled().performClick()
            val stages = SearchExpeditionPrototype.stages
            for ((index, stage) in stages.withIndex()) {
                val chapter = stage.chapter
                for ((step, objective) in chapter.objectives.withIndex()) {
                    compose.onNodeWithTag("searchProgress").assertTextEquals("$step / ${stage.objectiveCount} discoveries")
                    if (index == 0) {
                        compose.onNodeWithTag("searchAnswer").performTextReplacement("9999")
                        compose.onNodeWithTag("searchAnswer").performImeAction()
                        compose.onNodeWithText("Not quite. Check the feature's square.").assertExists()
                        assertEquals(0, prefs.getInt(chapter.id, 0))
                    }
                    compose.onNodeWithTag("searchAnswer").performTextReplacement(objective.expectedCell.reference)
                    compose.onNodeWithTag("searchAnswer").performImeAction()
                    compose.waitUntil(10000) { prefs.getInt(chapter.id, -1) == step + 1 }
                    if (index == 1 && step == 0) {
                        compose.onNodeWithTag("searchBack").performClick()
                        compose.onNodeWithTag("searchStage2").assertIsNotEnabled()
                        compose.onNodeWithTag("searchStage1").performClick()
                        compose.onNodeWithTag("searchProgress").assertTextEquals("1 / 2 discoveries")
                    }
                }
                compose.onNodeWithTag("searchProgress").assertTextEquals("${stage.objectiveCount} / ${stage.objectiveCount} discoveries")
                compose.onNodeWithTag("searchNext").performClick()
            }
            stages.forEachIndexed { index, stage ->
                compose.onNodeWithTag("searchStage" + index).assertIsEnabled()
                assertEquals(stage.objectiveCount, prefs.getInt(stage.chapter.id, -1))
            }
            assertEquals(before, protected.map { it.all.toMap() })
        } finally {
            val editor = prefs.edit().clear()
            original.forEach { (k,v) ->
                when(v) {
                    is Int -> editor.putInt(k,v)
                    is String -> editor.putString(k,v)
                    is Boolean -> editor.putBoolean(k,v)
                    is Long -> editor.putLong(k,v)
                    is Float -> editor.putFloat(k,v)
                    is Set<*> -> editor.putStringSet(k,v.filterIsInstance<String>().toSet())
                }
            }
            check(editor.commit())
        }
    }
}
