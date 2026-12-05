package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.ExplorationMaps
import com.playereden.gridhunt.core.HuntCue
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class GeneratedAudioCueTest {
    @get:Rule val compose = createComposeRule()

    @Test fun acceptedProgressOnlyEmitsOneCueAndStaleSaveStaysSilent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val map = ExplorationMaps.woodland
        val store = QuickPlayStore(context, map, "gold")
        val prefs = context.getSharedPreferences(store.namespace, Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        val visible = mutableStateOf(true)
        val cues = mutableListOf<HuntCue>()
        fun drain(): List<HuntCue> = compose.runOnIdle { cues.toList().also { cues.clear() } }
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        fun solve(code: String) {
            compose.onNodeWithTag("customGoldInput").performTextReplacement(code)
            compose.onNodeWithTag("customGoldCheck").performClick()
            compose.waitForIdle()
        }
        try {
            assertTrue(prefs.edit().clear().commit())
            compose.setContent {
                if (visible.value) GeneratedQuickPlayScreen("gold", MapLook.SURVEY_TABLE,
                    {}, { visible.value = false }, onCue = { cues.add(it) })
            }
            tap("customStart")
            val first = (store.read() as QuickPlayStore.ReadResult.Ready).session
            val codes = first.codes.split(",")
            assertTrue(drain().isEmpty())
            solve("0000")
            assertEquals(first, (store.read() as QuickPlayStore.ReadResult.Ready).session)
            assertTrue(drain().isEmpty())
            solve(codes[0])
            val partial = first.copy(step = 1)
            assertEquals(partial, (store.read() as QuickPlayStore.ReadResult.Ready).session)
            assertEquals(listOf(HuntCue.DISCOVERY), drain())

            // Simulate another writer changing the durable slot while UI still
            // holds the previous session. Correct input must not celebrate.
            compose.runOnIdle { assertTrue(prefs.edit().putInt("step", 2).commit()) }
            solve(codes[1])
            assertEquals(first.copy(step = 2), (store.read() as QuickPlayStore.ReadResult.Ready).session)
            compose.onNodeWithText("Progress could not be saved. Please try again.").assertExists()
            assertTrue(drain().isEmpty())
            // Restore the exact expected slot, then retry the live answer.
            compose.runOnIdle { assertTrue(prefs.edit().putInt("step", 1).commit()) }
            solve(codes[1])
            assertEquals(listOf(HuntCue.DISCOVERY), drain())

            compose.onNodeWithTag("customBack").performClick()
            compose.onNodeWithTag("customBack").performClick()
            compose.waitForIdle()
            compose.runOnIdle { visible.value = true }
            tap("customResume")
            assertTrue(drain().isEmpty())
            solve(codes[2])
            assertEquals(first.copy(step = 3), (store.read() as QuickPlayStore.ReadResult.Ready).session)
            assertEquals(listOf(HuntCue.COMPLETE), drain())
            compose.onNodeWithTag("finishContinue").performClick()
            assertEquals(0, (store.read() as QuickPlayStore.ReadResult.Ready).session.step)
            assertTrue(drain().isEmpty())
        } finally {
            compose.runOnIdle { visible.value = false }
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
