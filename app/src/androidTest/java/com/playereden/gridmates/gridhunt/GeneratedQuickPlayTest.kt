package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.ExplorationMaps
import com.playereden.gridhunt.core.MapHuntSession
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeneratedQuickPlayTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun goldenSessionResumesAcrossModesAndCompletesFreshReplay() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val map = ExplorationMaps.woodland
        val gold = QuickPlayStore(context, map, "gold")
        val grid = QuickPlayStore(context, map, "grid")
        val slots = listOf(gold, grid).map {
            context.getSharedPreferences(it.namespace, Context.MODE_PRIVATE)
        }
        val originals = slots.map { it.all.toMap() }
        val protected = listOf("gridhunt_custom_v1", "gridhunt_first_bearings_v1",
            "gridhunt_reverse_v1", "gridhunt_campaign_earned_v1", "gridhunt_mixed_woodland_v1",
            "gridhunt_woodland_supplies_v1", "gridhunt_woodland_return_v1",
            "gridhunt_treasure_checklist_v1", "gridhunt_identify_v1")
            .map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val before = protected.map { it.all.toMap() }
        fun saved(store: QuickPlayStore): MapHuntSession =
            (store.read() as QuickPlayStore.ReadResult.Ready).session
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        fun solve(code: String) {
            compose.onNodeWithTag("customGoldInput").performTextReplacement(code)
            compose.onNodeWithTag("customGoldCheck").performClick()
            compose.waitForIdle()
        }
        try {
            slots.forEach { assertTrue(it.edit().clear().commit()) }
            tap("openQuickPlay")
            tap("openGeneratedQuick")
            tap("generatedQuick_gold")
            tap("customStart")
            val first = saved(gold)
            val codes = first.codes.split(",")
            assertEquals(3, codes.size)
            solve("0000")
            assertEquals(first, saved(gold))
            solve(codes[0])
            val partial = saved(gold)
            assertEquals(first.copy(step = 1), partial)
            compose.onNodeWithTag("customBack").performClick()
            tap("customStart")
            compose.onNodeWithTag("customCancelReplace").performClick()
            assertEquals(partial, saved(gold))
            compose.onNodeWithTag("customBack").performClick()
            compose.onNodeWithText("1/3 found · Resume").assertExists()
            tap("generatedQuick_grid")
            tap("customStart")
            compose.onNodeWithTag("customMap").assertExists()
            val gridSession = saved(grid)
            assertEquals(0, gridSession.step)
            compose.onNodeWithTag("customBack").performClick()
            compose.onNodeWithTag("customBack").performClick()
            compose.activityRule.scenario.recreate()
            compose.onNodeWithTag("generatedQuickMenu").assertExists()
            tap("generatedQuick_gold")
            tap("customResume")
            assertEquals(partial, saved(gold))
            codes.drop(1).forEach(::solve)
            compose.onNodeWithTag("puzzleFinishCard").assertExists()
            assertEquals(first.copy(step = 3), saved(gold))
            compose.onNodeWithTag("finishContinue").performClick()
            val replay = saved(gold)
            assertEquals(0, replay.step)
            assertTrue(replay.codes.split(",").toSet().intersect(codes.toSet()).isEmpty())
            assertEquals(gridSession, saved(grid))
            assertEquals(before, protected.map { it.all.toMap() })
            compose.onNodeWithTag("customBack").performClick()
            tap("customStart")
            compose.onNodeWithTag("customConfirmReplace").performClick()
            assertNotEquals(replay.codes, saved(gold).codes)
            assertEquals(0, saved(gold).step)
            assertEquals(gridSession, saved(grid))
            assertEquals(before, protected.map { it.all.toMap() })
        } finally {
            slots.zip(originals).forEach { (prefs, original) ->
                val edit = prefs.edit().clear()
                original.forEach { (key, value) ->
                    when (value) {
                        is Int -> edit.putInt(key, value)
                        is Long -> edit.putLong(key, value)
                        is String -> edit.putString(key, value)
                        is Boolean -> edit.putBoolean(key, value)
                        is Float -> edit.putFloat(key, value)
                        is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
                    }
                }
                assertTrue(edit.commit())
            }
        }
    }
}
