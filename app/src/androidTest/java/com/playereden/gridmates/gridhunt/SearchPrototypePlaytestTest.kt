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
