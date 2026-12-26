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

class UnifiedAdventureNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun resumeSurveyAndShowRegionalRecapWithoutLegacyWrites() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences(UnifiedAdventureStore.namespace, Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        val legacy = context.getSharedPreferences(WoodlandExpedition.saveName, Context.MODE_PRIVATE)
        val before = legacy.all.toMap()
        val visible = mutableStateOf(true)
        val missions = UnifiedAdventureCandidate.missions
        val entry = missions[11]
        val completed = missions.take(11).map { it.id }
        try {
            check(prefs.edit().clear().putInt("schema", 1)
                .putString("completed", completed.joinToString("|")).putInt("step", 0).commit())
            compose.setContent {
                if (visible.value) UnifiedAdventureScreen({ visible.value = false }, false, {})
            }
            compose.onNodeWithTag("unifiedProgress").assertTextEquals("11 of 24 missions complete")
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            compose.onNodeWithTag("mixedCodeInput").performTextReplacement(entry.objectives[0].expectedCell.reference)
            compose.onNodeWithTag("mixedCheck").performClick()
            compose.onNodeWithTag("mixedHome").performClick()
            compose.onNodeWithTag("unifiedContinue").assertTextContains("Resume mission")
            compose.onNodeWithTag("unifiedBack").performClick()
            compose.runOnIdle { visible.value = true }
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            compose.onNodeWithTag("mixedCodeInput").performTextReplacement(entry.objectives[1].expectedCell.reference)
            compose.onNodeWithTag("mixedCheck").performClick()
            compose.onNodeWithTag("unifiedRecap").assertTextEquals("Mission complete!")
            compose.onNodeWithTag("unifiedRecapJournal").performScrollTo().performClick()
            compose.onNodeWithTag("unifiedProgress").assertTextEquals("12 of 24 missions complete")
            assertEquals(before, legacy.all.toMap())
            assertEquals(12, UnifiedAdventureStore(context).read()?.completed?.size)
        } finally {
            compose.runOnIdle { visible.value = false }
            val editor = prefs.edit().clear()
            original.forEach { (key, value) ->
                when (value) {
                    is Int -> editor.putInt(key, value)
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            check(editor.commit())
        }
    }

    @Test fun outerWoodlandCompletionOpensCoastWithoutLegacyWrites() {
        val missions = UnifiedAdventureCandidate.missions
        val outer = missions[17]
        val coast = missions[18]
        assertEquals("outer-woodland", outer.region)
        assertEquals("whispering-coast", coast.region)
        withCampaignFixture(17, outer.objectives.lastIndex) { context, _ ->
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            answerObjective(outer.objectives.last())
            compose.onNodeWithTag("unifiedRecap").assertTextEquals("Expedition complete!")
            compose.onNodeWithText("Next region: Whispering Coast").assertExists()
            compose.onNodeWithText(coast.mission.title).assertExists()
            assertEquals(18, UnifiedAdventureStore(context).read()?.completed?.size)
            compose.onNodeWithTag("unifiedNextMission").performScrollTo().performClick()
            compose.onNodeWithText(coast.mission.title).assertExists()
            compose.onNodeWithTag("mixedProgress").assertTextContains("0 of", substring = true)
            compose.onNodeWithTag("mixedHome").performClick()
            compose.onNodeWithTag("unifiedProgress").assertTextEquals("18 of 24 missions complete")
            assertEquals(0, UnifiedAdventureStore(context).read()?.step)
        }
    }

    @Test fun completeFinalMissionAndReturnToFinishedJournal() {
        val finalEntry = UnifiedAdventureCandidate.missions.last()
        withCampaignFixture(23, 0) { context, visible ->
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            finalEntry.objectives.forEachIndexed { index, objective ->
                answerObjective(objective)
                val completed = index == finalEntry.objectives.lastIndex
                compose.waitUntil(10000) {
                    val progress = UnifiedAdventureStore(context).read()
                    progress?.completed?.size == (if (completed) 24 else 23) &&
                        progress?.step == (if (completed) 0 else index + 1)
                }
            }
            compose.onNodeWithTag("unifiedRecap").assertTextEquals("Adventure complete!")
            compose.onNodeWithTag("unifiedNextMission").assertDoesNotExist()
            compose.onNodeWithText(finalEntry.mission.conclusion).assertExists()
            compose.onNodeWithTag("unifiedRecapJournal").performScrollTo().performClick()
            compose.onNodeWithTag("unifiedProgress").assertTextEquals("24 of 24 missions complete")
            compose.onNodeWithTag("unifiedComplete").assertExists()
            compose.onNodeWithTag("unifiedContinue").assertDoesNotExist()
            compose.onNodeWithTag("unifiedBack").performClick()
            compose.runOnIdle { visible.value = true }
            compose.onNodeWithTag("unifiedComplete").assertExists()
            assertEquals(UnifiedAdventureCandidate.missions.map { it.id },
                UnifiedAdventureStore(context).read()?.completed)
        }
    }


    // GH-V69-B: reproduce the actual cross-mission context gap at the start of
    // Beyond Familiar Paths. Its first clue refers to the already earned cairn.
    @Test fun priorMissionDiscoveryRemainsAvailableInJournalAfterReentry() {
        val missions = UnifiedAdventureCandidate.missions
        val prior = missions[15]
        val current = missions[16]
        val cairn = prior.objectives.single { it.id == "cairn" }
        assertEquals("wheel", current.objectives.first().id)
        assertEquals(prior.source.map, current.source.map)
        withCampaignFixture(16, 0) { context, visible ->
            fun openAndCheckJournal() {
                compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
                compose.onNodeWithTag("mixedJournal").performClick()
                compose.onNodeWithTag("expeditionJournal").assertExists()
                compose.onNodeWithText(cairn.title, substring = false).assertExists()
                compose.onNodeWithText("Grid ${cairn.expectedCell.reference}", substring = false).assertExists()
                compose.onNodeWithTag("journalHistory_${prior.id}_${cairn.id}")
                    .performScrollTo().assertIsDisplayed()
                compose.onNodeWithTag("journalEntry_wheel").assertDoesNotExist()
                // The forthcoming pond answer must never be an earned entry.
                compose.onNodeWithTag("journalEntry_pond").assertDoesNotExist()
                compose.onNodeWithTag("closeJournal").performClick()
                compose.onNodeWithTag("mixedHome").performClick()
            }
            val before = UnifiedAdventureStore(context).read()
            openAndCheckJournal()
            compose.onNodeWithTag("unifiedBack").performClick()
            compose.runOnIdle { visible.value = true }
            openAndCheckJournal()
            assertEquals(before, UnifiedAdventureStore(context).read())
        }
    }

    @Test fun freshMissionJournalHasNoEarnedLocations() {
        withCampaignFixture(0, 0) { context, _ ->
            val before = UnifiedAdventureStore(context).read()
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            compose.onNodeWithTag("mixedJournal").performClick()
            compose.onNodeWithTag("journalHistory").assertDoesNotExist()
            val current = UnifiedAdventureCandidate.missions.first().objectives.first()
            compose.onNodeWithTag("journalEntry_${current.id}").assertDoesNotExist()
            compose.onNodeWithTag("journalGrid_${current.id}").assertDoesNotExist()
            assertEquals(before, UnifiedAdventureStore(context).read())
        }
    }

    @Test fun newMapJournalDoesNotIncludePreviousMaps() {
        val previous = UnifiedAdventureCandidate.missions[17]
        val current = UnifiedAdventureCandidate.missions[18]
        assertNotEquals(previous.source.map, current.source.map)
        withCampaignFixture(18, 0) { context, _ ->
            val before = UnifiedAdventureStore(context).read()
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            compose.onNodeWithTag("mixedJournal").performClick()
            compose.onNodeWithTag("journalHistory").assertDoesNotExist()
            compose.onNodeWithTag("journalEntry_${current.objectives.first().id}").assertDoesNotExist()
            assertEquals(before, UnifiedAdventureStore(context).read())
        }
    }

    @Test fun currentEarnedGridIsRecordedButNextObjectiveIsNot() {
        val current = UnifiedAdventureCandidate.missions[16]
        val earned = current.objectives.first()
        val future = current.objectives[1]
        withCampaignFixture(16, 1) { context, _ ->
            val before = UnifiedAdventureStore(context).read()
            compose.onNodeWithTag("unifiedContinue").performScrollTo().performClick()
            compose.onNodeWithTag("mixedJournal").performClick()
            compose.onNodeWithTag("journalGrid_${earned.id}").performScrollTo()
                .assertTextEquals("Grid ${earned.expectedCell.reference}")
            compose.onNodeWithTag("journalEntry_${future.id}").assertDoesNotExist()
            compose.onNodeWithTag("journalGrid_${future.id}").assertDoesNotExist()
            assertEquals(before, UnifiedAdventureStore(context).read())
        }
    }

    private fun answerObjective(objective: ExpeditionObjective) {
        when (objective.verb) {
            ExpeditionVerb.FIND_SQUARE -> {
                val minE = objective.map.cells.minOf { it.eastIndex }
                val minN = objective.map.cells.minOf { it.northIndex }
                val width = objective.map.cells.maxOf { it.eastIndex } - minE + 1
                val height = objective.map.cells.maxOf { it.northIndex } - minN + 1
                fun move(direction: String) =
                    compose.onNodeWithContentDescription("Expedition move $direction").performClick()
                repeat(width) { move("west") }
                repeat(height) { move("south") }
                repeat(objective.expectedCell.eastIndex - minE) { move("east") }
                repeat(objective.expectedCell.northIndex - minN) { move("north") }
                compose.onNodeWithTag("mixedSquarePick")
                    .assertTextEquals("YOUR PICK  " + objective.expectedCell.reference)
            }
            ExpeditionVerb.READ_MARKER, ExpeditionVerb.LOCATE_LANDMARK ->
                compose.onNodeWithTag("mixedCodeInput").performTextReplacement(objective.expectedCell.reference)
            ExpeditionVerb.IDENTIFY_LANDMARK ->
                compose.onNodeWithTag("mixedOption_" + objective.landmarkId).performScrollTo().performClick()
        }
        compose.onNodeWithTag("mixedCheck").assertIsEnabled().performClick()
    }

    private fun withCampaignFixture(completedCount: Int, step: Int,
        test: (Context, androidx.compose.runtime.MutableState<Boolean>) -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences(UnifiedAdventureStore.namespace, Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        val protected = GameResetStore.namespaces(GameResetScope.FULL)
            .filterNot { it == UnifiedAdventureStore.namespace }
            .map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val before = protected.map { it.all.toMap() }
        val visible = mutableStateOf(true)
        try {
            val completed = UnifiedAdventureCandidate.missions.take(completedCount).map { it.id }
            check(prefs.edit().clear().putInt("schema", 1)
                .putString("completed", completed.joinToString("|")).putInt("step", step).commit())
            compose.setContent {
                if (visible.value) UnifiedAdventureScreen({ visible.value = false }, false, {})
            }
            test(context, visible)
            assertEquals(before, protected.map { it.all.toMap() })
        } finally {
            compose.runOnIdle { visible.value = false }
            val editor = prefs.edit().clear()
            original.forEach { (key, value) ->
                when (value) {
                    is Int -> editor.putInt(key, value)
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            check(editor.commit())
        }
    }
}
