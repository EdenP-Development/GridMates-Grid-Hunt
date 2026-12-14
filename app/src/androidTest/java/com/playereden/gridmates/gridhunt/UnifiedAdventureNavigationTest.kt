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
}
