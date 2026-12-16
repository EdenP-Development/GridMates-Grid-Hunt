package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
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
            val input = compose.onNodeWithTag("customGoldInput")
            input.performTextReplacement(code)
            input.assertTextContains(code)
            compose.onNodeWithTag("customGoldCheck").assertIsEnabled()
            input.performImeAction()
            compose.waitForIdle()
        }
        try {
            slots.forEach { assertTrue(it.edit().clear().commit()) }
            tap("openQuickPlay")
            tap("generatedQuick_gold")
            tap("customStart")
            val first = saved(gold)
            compose.onNodeWithTag("generatedQuickProgress").assertTextContains("0 of 3 discoveries found")
            compose.onNodeWithTag("generatedReadingGuide").performClick()
            compose.onNodeWithTag("guideExampleCell_1234").performScrollTo().performClick()
            compose.onNodeWithTag("dismissGridGuide").performClick()
            assertEquals(first, saved(gold))
            val codes = first.codes.split(",")
            assertEquals(3, codes.size)
            solve("0000")
            assertEquals(first, saved(gold))
            compose.onNodeWithTag("generatedQuickProgress").assert(SemanticsMatcher.expectValue(DiscoveryFeedbackEvent, 0))
            solve(codes[0])
            val partial = saved(gold)
            assertEquals(first.copy(step = 1), partial)
            compose.onNodeWithTag("generatedQuickProgress").assert(SemanticsMatcher.expectValue(DiscoveryFeedbackEvent, 1))
            // Simulate leaving the application without destroying its activity.
            compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
            assertEquals(partial, saved(gold))
            compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
            compose.waitForIdle()
            compose.onNodeWithTag("generatedQuickProgress").assertTextContains("1 of 3 discoveries found")
            compose.onNodeWithTag("generatedQuickProgress").assert(SemanticsMatcher.expectValue(DiscoveryFeedbackEvent, 0))
            assertEquals(partial, saved(gold))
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
            compose.onNodeWithTag("generatedQuickProgress").assert(SemanticsMatcher.expectValue(DiscoveryFeedbackEvent, 0))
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

    @Test fun randomModePreservesUnfinishedHuntAndExcludesInvalidSlots() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val modes = com.playereden.gridhunt.core.QuickPlaySessions.modes
        val stores = modes.map { QuickPlayStore(context, ExplorationMaps.woodland, it) }
        val slots = stores.map { context.getSharedPreferences(it.namespace, Context.MODE_PRIVATE) }
        val originals = slots.map { it.all.toMap() }
        val gold = stores[modes.indexOf("gold")]
        try {
            slots.forEach { assertTrue(it.edit().clear().putInt("schema", -1).commit()) }
            compose.onNodeWithTag("openQuickPlay").performScrollTo().performClick()
            compose.onNodeWithTag("generatedQuickRandom").assertIsNotEnabled()
            compose.onNodeWithTag("generatedQuickBack").performClick()
            assertTrue(slots[modes.indexOf("gold")].edit().clear().commit())
            val initial = requireNotNull(gold.startFresh(random = kotlin.random.Random(27)))
            val partial = requireNotNull(gold.advance(initial))
            val before = slots.map { it.all.toMap() }
            compose.onNodeWithTag("openQuickPlay").performScrollTo().performClick()
            compose.onNodeWithTag("generatedQuickRandom").assertIsEnabled()
            compose.onNodeWithTag("generatedQuickRandom").performScrollTo().performClick()
            compose.onNodeWithTag("customResume").assertExists()
            assertEquals(before, slots.map { it.all.toMap() })
            compose.onNodeWithTag("customResume").performScrollTo().performClick()
            compose.onNodeWithTag("generatedQuickProgress").assertTextContains("1 of 3 discoveries found")
            assertEquals(partial, (gold.read() as QuickPlayStore.ReadResult.Ready).session)
            assertEquals(before, slots.map { it.all.toMap() })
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

    @Test fun generatedTrailCompletes() = exerciseGeneratedMode("grid")
    @Test fun generatedChecklistCompletes() = exerciseGeneratedMode("checklist")
    @Test fun generatedIdentifyCompletes() = exerciseGeneratedMode("identify")
    @Test fun generatedMixedCompletes() = exerciseGeneratedMode("mixed")

    private fun exerciseGeneratedMode(mode: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val map = ExplorationMaps.woodland
        val store = QuickPlayStore(context, map, mode)
        val slot = context.getSharedPreferences(store.namespace, Context.MODE_PRIVATE)
        val precision = context.getSharedPreferences("gridhunt_ui_preferences", Context.MODE_PRIVATE)
        val original = slot.all.toMap()
        val oldPrecision = precision.all["precise_selection"]
        val protected = listOf("gridhunt_custom_v1", "gridhunt_first_bearings_v1",
            "gridhunt_reverse_v1", "gridhunt_campaign_earned_v1", "gridhunt_mixed_woodland_v1",
            "gridhunt_woodland_supplies_v1", "gridhunt_woodland_return_v1",
            "gridhunt_treasure_checklist_v1", "gridhunt_identify_v1")
            .map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val before = protected.map { it.all.toMap() }
        fun saved() = (store.read() as QuickPlayStore.ReadResult.Ready).session
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        try {
            assertTrue(slot.edit().clear().commit())
            assertTrue(precision.edit().putBoolean("precise_selection", true).commit())
            tap("openQuickPlay")
            tap("generatedQuick_$mode")
            tap("customStart")
            val first = saved()
            val codes = first.codes.split(",")
            val types = if (mode == "mixed") first.kinds.split(",") else List(codes.size) { mode }
            val count = if (mode == "mixed") 6 else 3
            assertEquals(count, codes.size)
            assertEquals(count, codes.toSet().size)
            val ids = mapOf("2538" to "mushroom-nook", "2840" to "buttercup-glade",
                "2641" to "acorn-nook", "2941" to "old-waystone")
            types.zip(codes).forEachIndexed { index, (kind, code) ->
                compose.onNodeWithTag("generatedQuickProgress").assertTextContains("$index of $count discoveries found")
                val help = when (kind) {
                    "gold" -> "Find the gold dot and enter its square’s code."
                    "checklist" -> "Find the pictured landmark and enter its square’s code."
                    "identify" -> "Find the given square and choose the matching landmark."
                    else -> "Read right, then up. Select the matching square."
                }
                compose.onNodeWithTag("generatedQuickActionHelp").assertTextContains(help)
                when (kind) {
                    "grid" -> {
                        val e = code.take(2).toInt()
                        val n = code.takeLast(2).toInt()
                        val startE = if (e == 26 && n == 40) 25 else 26
                        if (startE == 25) compose.onNodeWithContentDescription("Move selected square west").performClick()
                        repeat((startE-e).coerceAtLeast(0)) { compose.onNodeWithContentDescription("Move selected square west").performClick() }
                        repeat((e-startE).coerceAtLeast(0)) { compose.onNodeWithContentDescription("Move selected square east").performClick() }
                        repeat((40-n).coerceAtLeast(0)) { compose.onNodeWithContentDescription("Move selected square south").performClick() }
                        repeat((n-40).coerceAtLeast(0)) { compose.onNodeWithContentDescription("Move selected square north").performClick() }
                        compose.onNodeWithTag("checkChapter").performClick()
                    }
                    "gold", "checklist" -> {
                        val prefix = if (kind == "gold") "customGold" else "customChecklist"
                        val input = compose.onNodeWithTag(prefix + "Input")
                        input.performTextReplacement(code)
                        input.assertTextContains(code)
                        compose.onNodeWithTag(prefix + "Check").assertIsEnabled()
                        // The IME Done action and the visible button share submitCode.
                        // Avoid tapping a control while the first keyboard resize is settling.
                        input.performImeAction()
                    }
                    "identify" -> {
                        compose.onNodeWithTag("customIdentify_${ids.getValue(code)}").performClick()
                        compose.onNodeWithTag("customIdentifyCheck").performClick()
                    }
                    else -> error("Unknown generated verb: $kind")
                }
                compose.waitForIdle()
                assertEquals("mode=$mode objective=$index kind=$kind code=$code",
                    first.copy(step = index + 1), saved())
                if (index == 0) {
                    compose.onNodeWithTag("customBack").performClick()
                    compose.onNodeWithTag("customBack").performClick()
                    compose.activityRule.scenario.recreate()
                    tap("generatedQuick_$mode")
                    tap("customResume")
                    assertEquals(first.copy(step = 1), saved())
                }
            }
            compose.onNodeWithTag("puzzleFinishCard").assertExists()
            compose.onNodeWithTag("finishHome").performClick()
            compose.onNodeWithTag("generatedQuickMenu").assertExists()
            compose.onNodeWithText("$count/$count found · Complete").assertExists()
            assertEquals(first.copy(step = count), saved())
            assertEquals(before, protected.map { it.all.toMap() })
        } finally {
            val edit = slot.edit().clear()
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
            val preciseEdit = precision.edit()
            if (oldPrecision is Boolean) preciseEdit.putBoolean("precise_selection", oldPrecision)
            else preciseEdit.remove("precise_selection")
            assertTrue(preciseEdit.commit())
        }
    }


    @Test fun originalHuntsRemainAccessibleFromGeneratedMenu() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val names = listOf("gridhunt_first_bearings_v1", "gridhunt_reverse_v1",
            "gridhunt_treasure_checklist_v1", "gridhunt_identify_v1", "gridhunt_mixed_woodland_v1")
        val prefs = names.map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val before = prefs.map { it.all.toMap() }
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        tap("openQuickPlay")
        tap("generatedClassicHunts")
        compose.onNodeWithTag("openChapter").assertExists()
        compose.onNodeWithTag("openReverse").assertExists()
        compose.onNodeWithTag("openTreasure").assertExists()
        compose.onNodeWithTag("openIdentify").assertExists()
        compose.onNodeWithTag("openExpedition").performScrollTo().assertExists()
        tap("quickBack")
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        assertEquals(before, prefs.map { it.all.toMap() })
    }


    @Test fun generatedFirstNavigationPreservesOriginalRoutesAndSettings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val names = listOf("gridhunt_first_bearings_v1", "gridhunt_reverse_v1",
            "gridhunt_treasure_checklist_v1", "gridhunt_identify_v1", "gridhunt_mixed_woodland_v1")
        val prefs = names.map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val originals = prefs.map { it.all.toMap() }
        // Use valid populated records so this test proves actual discoveries survive
        // navigation, not merely that absent preference files remain absent.
        val seeded = listOf(
            mapOf("guide_seen" to true, "hint_stage" to 0, "hunt_index" to 0, "objective_index" to 1),
            mapOf("answer" to "", "step" to 2, "hint" to 0),
            mapOf("answer" to "", "completed_ids" to "mushroom-nook,buttercup-glade"),
            mapOf("step" to 2),
            mapOf("step" to 2, "entered_code" to "")
        )
        fun restore(index: Int, values: Map<String, *>) {
            val editor = prefs[index].edit().clear()
            values.forEach { (key, value) ->
                when (value) {
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            assertTrue(editor.commit())
        }
        try {
        seeded.forEachIndexed(::restore)
        val before = prefs.map { it.all.toMap() }
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        tap("openQuickPlay")
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        tap("generatedQuickSettings")
        tap("settingsBack")
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        tap("generatedClassicHunts")
        compose.onNodeWithText("Original hunts").assertExists()
        compose.onNodeWithTag("openChapter").assertExists()
        compose.onNodeWithTag("openReverse").assertExists()
        compose.onNodeWithTag("openTreasure").assertExists()
        compose.onNodeWithTag("openIdentify").assertExists()
        compose.onNodeWithTag("openExpedition").performScrollTo().assertExists()
        tap("quickSettings")
        tap("settingsBack")
        compose.onNodeWithText("Original hunts").assertExists()
        // Exercise system Back from each real authored puzzle, including any
        // first-time guide overlay. Do not solve or restart existing hunts.
        listOf("openChapter", "openReverse", "openTreasure", "openIdentify", "openExpedition").forEach { tag ->
            tap(tag)
            if (compose.onAllNodesWithTag("dismissGridGuide").fetchSemanticsNodes().isNotEmpty()) {
                compose.onNodeWithTag("dismissGridGuide").performClick()
            }
            compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
            compose.onNodeWithText("Original hunts").assertExists()
            compose.onNodeWithTag("openChapter").assertExists()
        }
        tap("quickBack")
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        tap("generatedQuickBack")
        tap("openQuickPlay")
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        tap("generatedQuickBack")
        tap("openQuickPlay")
        compose.onNodeWithTag("generatedQuickMenu").assertExists()
        assertEquals(before, prefs.map { it.all.toMap() })
        } finally {
            originals.forEachIndexed(::restore)
        }
    }

}
