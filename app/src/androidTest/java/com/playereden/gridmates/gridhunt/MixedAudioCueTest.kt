package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MixedAudioCueTest {
    @get:Rule val compose = createComposeRule()

    @Test fun liveObjectivesEmitExactlyOneCueAndJournalRestoreReplayStaySilent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val run = CoastalExpeditionPreview.chapter(1)
        val woodland = listOf(WoodlandExpedition.saveName, WoodlandSupplyExpedition.saveName,
            WoodlandReturnExpedition.saveName)
        val names = listOf(run.saveName, "gridhunt_campaign_earned_preview_v1") + woodland
        val stores = names.map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val originals = stores.map { it.all.toMap() }
        val prefs = stores.first()
        val visible = mutableStateOf(true)
        val cues = mutableListOf<HuntCue>()
        fun drain(): List<HuntCue> = compose.runOnIdle { cues.toList().also { cues.clear() } }
        fun progress(step: Int) {
            try {
                compose.waitUntil(10000) { prefs.getInt("step", -1) == step }
            } catch (failure: androidx.compose.ui.test.ComposeTimeoutException) {
                throw AssertionError("Expected expedition step $step, stored ${prefs.getInt("step", -1)}", failure)
            }
        }
        fun move(direction: String) {
            compose.onNodeWithContentDescription("Expedition move " + direction).performClick()
        }
        fun pick(east: Int, north: Int) {
            repeat(6) { move("west") }
            repeat(6) { move("south") }
            repeat(east - 42) { move("east") }
            repeat(north - 51) { move("north") }
            compose.onNodeWithTag("mixedSquarePick").assertTextEquals("YOUR PICK  " + east + north)
        }
        try {
            stores.forEach { assertTrue(it.edit().clear().commit()) }
            // Match the established Coastal acceptance prerequisite. A direct
            // host bypasses navigation, but replay still checks campaign access.
            val chapters = GridHuntCampaign.registry.worlds.single().chapters.sortedBy { it.order }
            woodland.zip(chapters).forEach { (name, chapter) ->
                val prerequisite = context.getSharedPreferences(name, Context.MODE_PRIVATE)
                assertTrue(prerequisite.edit().putInt("step", chapter.chapter.objectives.size).commit())
            }
            compose.setContent {
                if (visible.value) WoodlandMixedExpeditionScreen(
                    onHome = { visible.value = false }, mapLook = MapLook.SURVEY_TABLE,
                    onLook = {}, hapticsEnabled = false, coastalPreview = run,
                    onCue = { cues.add(it) })
            }
            progress(0)
            assertTrue(drain().isEmpty())
            pick(42, 51)
            assertTrue(drain().let { it.isNotEmpty() && it.all { cue -> cue == HuntCue.SELECT } })
            move("west")
            assertTrue(drain().isEmpty())
            compose.onNodeWithTag("mixedCheck").performClick()
            progress(0)
            assertTrue(drain().isEmpty())
            run.chapter.objectives.forEachIndexed { index, objective ->
                when (objective.verb) {
                    ExpeditionVerb.FIND_SQUARE -> pick(objective.expectedCell.eastIndex, objective.expectedCell.northIndex)
                    ExpeditionVerb.READ_MARKER, ExpeditionVerb.LOCATE_LANDMARK ->
                        compose.onNodeWithTag("mixedCodeInput").performTextReplacement(objective.expectedCell.reference)
                    ExpeditionVerb.IDENTIFY_LANDMARK ->
                        compose.onNodeWithTag("mixedOption_" + objective.landmarkId).performScrollTo().performClick()
                }
                assertTrue(drain().all { it == HuntCue.SELECT })
                compose.onNodeWithTag("mixedCheck").performClick()
                progress(index + 1)
                assertEquals(listOf(if (index == run.chapter.objectives.lastIndex) HuntCue.COMPLETE else HuntCue.DISCOVERY), drain())
                if (index == 0) {
                    compose.onNodeWithTag("mixedHome").performClick()
                    compose.waitForIdle()
                    compose.runOnIdle { visible.value = true }
                    progress(1)
                    assertTrue(drain().isEmpty())
                    compose.onNodeWithTag("mixedJournal").performClick()
                    compose.onNodeWithTag("closeJournal").performClick()
                    assertTrue(drain().isEmpty())
                }
            }
            compose.onNodeWithTag("finishJournal").performClick()
            compose.onNodeWithTag("journalComplete").assertExists()
            compose.onNodeWithTag("closeJournal").performClick()
            assertTrue(drain().isEmpty())
            compose.onNodeWithTag("finishContinue").performClick()
            progress(0)
            assertTrue(drain().isEmpty())
        } finally {
            compose.runOnIdle { visible.value = false }
            stores.zip(originals).forEach { (store, original) ->
                val edit = store.edit().clear()
                original.forEach { (key, value) ->
                    when (value) {
                        is Boolean -> edit.putBoolean(key, value)
                        is String -> edit.putString(key, value)
                        is Int -> edit.putInt(key, value)
                        is Long -> edit.putLong(key, value)
                        is Float -> edit.putFloat(key, value)
                        is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
                    }
                }
                assertTrue(edit.commit())
            }
        }
    }
}
