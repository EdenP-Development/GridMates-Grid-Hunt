package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MusicCornerTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun sourceOnlyControlsPersistAndReturnToSettings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("gridhunt_music_v1", Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        val protected = listOf("gridhunt_custom_v1", "gridhunt_campaign_earned_v1",
            QuickPlayStore(context, com.playereden.gridhunt.core.ExplorationMaps.woodland, "gold").namespace)
            .map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val before = protected.map { it.all.toMap() }
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        try {
            check(prefs.edit().clear().commit())
            compose.activityRule.scenario.recreate()
            tap("openSettings")
            tap("settingsMusic")
            compose.onNodeWithTag("musicCurrentTrack").assertTextContains("Tabletop Treasury")
            compose.onNodeWithTag("musicStatus").assertTextContains("Paused")
            tap("musicNext")
            compose.onNodeWithTag("musicCurrentTrack").assertTextContains("Whimsy in the Woods")
            tap("musicPrevious")
            compose.onNodeWithTag("musicCurrentTrack").assertTextContains("Tabletop Treasury")
            tap("musicTrack_tabletop-04")
            tap("musicMode_REPEAT_ONE")
            compose.onNodeWithTag("musicVolume").performScrollTo()
                .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) { it(35f) }
            compose.onNodeWithTag("musicVolumeLabel").assertTextEquals("Music volume · 35%")
            compose.onNodeWithTag("effectsVolumeLabel").assertTextEquals("Sound effects · 0%")
            compose.onNodeWithTag("effectsPreview").assertIsNotEnabled()
            compose.onNodeWithTag("effectsVolume").performScrollTo()
                .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) { it(45f) }
            compose.onNodeWithTag("effectsVolumeLabel").assertTextEquals("Sound effects · 45%")
            compose.onNodeWithTag("effectsPreview").assertIsEnabled()
            compose.onNodeWithTag("musicVolumeLabel").assertTextEquals("Music volume · 35%")

            compose.onNodeWithTag("musicCurrentTrack").assertTextContains("Cozy Woodland Path")
            compose.activityRule.scenario.recreate()
            compose.onNodeWithTag("musicCurrentTrack").assertTextContains("Cozy Woodland Path")
            compose.onNodeWithTag("musicMode_REPEAT_ONE").assertIsSelected()
            compose.onNodeWithTag("musicVolumeLabel").assertTextEquals("Music volume · 35%")
            tap("musicPlayPause")
            compose.onNodeWithTag("musicStatus").assertTextContains("Unavailable")
            assertEquals("tabletop-04", prefs.getString("track", null))
            assertEquals("REPEAT_ONE", prefs.getString("mode", null))
            assertEquals(35, prefs.getInt("volume", -1))
            assertEquals(45, prefs.getInt("effects_volume", -1))
            compose.onNodeWithTag("effectsVolumeLabel").assertTextEquals("Sound effects · 45%")
            assertTrue(prefs.getBoolean("paused", false))
            compose.onNodeWithTag("musicPlayPause").assertTextContains("Play")
            assertEquals(before, protected.map { it.all.toMap() })
            compose.onNodeWithTag("musicBack").assertIsDisplayed().performClick()
            compose.onNodeWithTag("settingsMusic").assertExists()
            tap("settingsBack")
            compose.onNodeWithTag("openQuickPlay").assertExists()
        } finally {
            val edit = prefs.edit().clear()
            original.forEach { (key, value) ->
                when (value) {
                    is String -> edit.putString(key, value)
                    is Boolean -> edit.putBoolean(key, value)
                    is Int -> edit.putInt(key, value)
                    is Long -> edit.putLong(key, value)
                    is Float -> edit.putFloat(key, value)
                    is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            check(edit.commit())
        }
    }
}
