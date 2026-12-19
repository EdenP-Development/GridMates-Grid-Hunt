package com.playereden.gridmates.gridhunt

import android.content.Context
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class GrandExpeditionPlaytestTest {
    @get:Rule val compose = createComposeRule()

    private fun capture(filename: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        android.os.SystemClock.sleep(500L)
        val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        val resolver = instrumentation.targetContext.contentResolver
        var uri: android.net.Uri? = null
        try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/GridHuntVisualQA")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val created = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
            uri = created
            requireNotNull(resolver.openOutputStream(created)).use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            check(resolver.update(created, ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }, null, null) == 1)
        } catch (failure: Throwable) {
            uri?.let { resolver.delete(it, null, null) }
            throw failure
        } finally {
            bitmap.recycle()
        }
    }

    @Test fun playAllSixteenResumeAndReplayWithoutPublishedWrites() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val run = GrandExpedition.run
        val prefs = context.getSharedPreferences(run.saveName, Context.MODE_PRIVATE)
        val protected = listOf(WoodlandExpedition.saveName, WoodlandSupplyExpedition.saveName,
            WoodlandReturnExpedition.saveName, "gridhunt_campaign_earned_v1",
            "gridhunt_campaign_earned_preview_v1", "gridhunt_search_prototype_r1",
            WoodlandFieldSurveyCandidate.run.saveName, WoodlandSupplySurveyCandidate.run.saveName,
            WoodlandReturnSurveyCandidate.run.saveName).map {
            context.getSharedPreferences(it, Context.MODE_PRIVATE)
        }
        val before = protected.map { it.all.toMap() }
        val original = prefs.all.toMap()
        val visible = mutableStateOf(true)
        val cues = mutableListOf<HuntCue>()
        try {
            check(prefs.edit().clear().commit())
            compose.setContent { if (visible.value) GrandExpeditionPreview(onExit = { visible.value = false }, onCue = { cues.add(it) }) }
            val plan = GrandExpedition.plan
            fun progress(n: Int) {
                compose.waitUntil(10000) { prefs.getInt("step", -1) == n }
                compose.onNodeWithTag("mixedProgress").assertTextEquals("$n of 16 discoveries recorded")
                compose.onNodeWithTag("missionPilotProgress").assertTextEquals("${plan.completedMissions(n)} / ${plan.missionCount} missions complete")
                compose.onNodeWithTag("missionPilotTitle").assertTextEquals(plan.activeMission(n)?.title ?: "All missions complete")
            }
            fun move(direction: String) {
                compose.onNodeWithContentDescription("Expedition move $direction").performClick()
            }
            val minE = run.chapter.map.cells.minOf { it.eastIndex }
            val minN = run.chapter.map.cells.minOf { it.northIndex }
            fun pick(cell: GridCell) {
                repeat(12) { move("west") }
                repeat(12) { move("south") }
                repeat(cell.eastIndex - minE) { move("east") }
                repeat(cell.northIndex - minN) { move("north") }
            }
            progress(0)
            capture("59_grand_survey_opening.png")
            // N9D: actual Outer Woodland viewport, not the classic woodland
            // zoom capture in VisualCaptureTest. Navigation must not earn clues.
            compose.onNodeWithTag("mixedMapZoom").assertTextEquals("Overview")
            compose.onNodeWithContentDescription("Zoom in").performClick()
            compose.onNodeWithTag("mixedMapZoom").assertTextEquals("160%")
            capture("64_grand_survey_zoom_bridge.png")
            compose.onNodeWithContentDescription("Zoom in").performClick()
            compose.onNodeWithTag("mixedMapZoom").assertTextEquals("256%")
            capture("65_grand_survey_zoom_landmarks.png")
            compose.onNodeWithContentDescription(
                "Fictional training grid. Tap a square to select; drag and pinch to navigate.")
                .performTouchInput { swipeRight() }
            capture("66_grand_survey_zoom_west.png")
            compose.onNodeWithTag("mixedCheck").assertIsNotEnabled()
            progress(0)
            compose.onNodeWithContentDescription("See all").performClick()
            compose.onNodeWithTag("mixedMapZoom").assertTextEquals("Overview")
            capture("67_grand_survey_return_overview.png")
            compose.onNodeWithTag("missionPilotBriefing").performClick()
            compose.onNodeWithText(plan.missions.first().briefing).assertExists()
            compose.onNodeWithText("Got it").performClick()
            run.chapter.objectives.forEachIndexed { i, objective ->
                when (objective.verb) {
                    ExpeditionVerb.FIND_SQUARE -> pick(objective.expectedCell)
                    ExpeditionVerb.READ_MARKER, ExpeditionVerb.LOCATE_LANDMARK ->
                        compose.onNodeWithTag("mixedCodeInput").performTextReplacement(objective.expectedCell.reference)
                    ExpeditionVerb.IDENTIFY_LANDMARK ->
                        compose.onNodeWithTag("mixedOption_" + objective.landmarkId).performScrollTo().performClick()
                }
                if (i == 1) {
                    compose.onNodeWithTag("mixedCodeInput").performTextReplacement("9999")
                    compose.onNodeWithTag("mixedCheck").performClick()
                    progress(i)
                    compose.runOnIdle { assertEquals(i, cues.count { it == HuntCue.DISCOVERY || it == HuntCue.COMPLETE }) }
                    compose.onNodeWithText("Try again ·", substring = true).assertExists()
                    compose.onNodeWithTag("mixedCodeInput").performTextReplacement(objective.expectedCell.reference)
                }
                compose.onNodeWithTag("mixedCheck").performClick()
                progress(i + 1)
                compose.runOnIdle {
                    assertEquals(minOf(i + 1, 15), cues.count { it == HuntCue.DISCOVERY })
                    assertEquals(if (i == 15) 1 else 0, cues.count { it == HuntCue.COMPLETE })
                }
                if (plan.completedMissions(i + 1) > plan.completedMissions(i)) {
                    val completed = requireNotNull(plan.activeMission(i))
                    compose.onNodeWithTag("missionPilotComplete").assertExists()
                    compose.onNodeWithText(completed.title + "\n\n" + completed.conclusion).assertExists()
                    compose.onNodeWithTag("missionPilotContinue").performClick()
                    compose.onNodeWithTag("missionPilotComplete").assertDoesNotExist()
                    progress(i + 1)
                } else {
                    compose.onNodeWithTag("missionPilotComplete").assertDoesNotExist()
                }
                if (i == 3 || i == 7) {
                    compose.onNodeWithTag("mixedHome").performClick()
                    compose.runOnIdle { visible.value = true }
                    progress(i + 1)
                    if (i == 3) {
                        capture("60_grand_survey_progress.png")
                        compose.onNodeWithTag("mixedJournal").performClick()
                        compose.onNodeWithTag("journalProgress").assertTextEquals("4 of 16 discoveries recorded")
                        capture("61_grand_journal_progress.png")
                        compose.onNodeWithTag("closeJournal").performClick()
                    }
                }
            }
            compose.onNodeWithText("Outer Woodland survey complete!").assertExists()
            capture("62_grand_survey_finish.png")
            compose.onNodeWithTag("finishJournal").performClick()
            compose.onNodeWithTag("journalEntry_" + run.chapter.objectives.last().id)
                .performScrollTo().assertIsDisplayed()
            capture("63_grand_journal_final_entry.png")
            compose.onNodeWithTag("closeJournal").performClick()
            compose.onNodeWithTag("finishContinue").performClick()
            progress(0)
            compose.runOnIdle {
                assertEquals(15, cues.count { it == HuntCue.DISCOVERY })
                assertEquals(1, cues.count { it == HuntCue.COMPLETE })
            }
            assertEquals(before, protected.map { it.all.toMap() })
        } finally {
            compose.runOnIdle { visible.value = false }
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
