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
class GameResetSettingsTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun cancelProtectsProgressAndFullResetSurvivesRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val stores = GameResetStore.namespaces(GameResetScope.FULL).associateWith {
            context.getSharedPreferences(it, Context.MODE_PRIVATE)
        }
        val originals = stores.mapValues { it.value.all.toMap() }
        val campaign = stores.getValue("gridhunt_mixed_woodland_v1")
        val music = stores.getValue("gridhunt_music_v1")
        val controls = stores.getValue("gridhunt_ui_preferences")
        fun tap(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        try {
            check(campaign.edit().putInt("step", 1).commit())
            check(music.edit().putInt("volume", 35).putInt("effects_volume", 40).putBoolean("paused", true).commit())
            check(controls.edit().putBoolean("precise_selection", true).commit())
            tap("openSettings")
            tap("settingsReset_ADVENTURE")
            compose.onNodeWithTag("resetCancel").performClick()
            assertEquals(1, campaign.getInt("step", -1))
            tap("settingsReset_FULL")
            compose.onNodeWithTag("resetConfirm").assertIsNotEnabled()
            compose.onNodeWithTag("resetVerification").performTextInput("reset")
            compose.onNodeWithTag("resetConfirm").assertIsNotEnabled()
            compose.onNodeWithTag("resetCancel").performClick()
            assertEquals(35, music.getInt("volume", -1))
            tap("settingsReset_FULL")
            compose.onNodeWithTag("resetVerification").performTextInput("RESET")
            compose.onNodeWithTag("resetConfirm").assertIsEnabled().performClick()
            compose.onNodeWithTag("openSettings").assertExists()
            assertTrue(campaign.all.isEmpty())
            assertTrue(controls.all.isEmpty())
            assertTrue(music.all.isEmpty())
            compose.activityRule.scenario.recreate()
            compose.onNodeWithTag("openSettings").assertExists()
            assertTrue(campaign.all.isEmpty())
            assertTrue(music.all.isEmpty())
            tap("openSettings")
            compose.onNodeWithTag("settingsHaptics").assertIsOn()
            compose.onNodeWithTag("settingsPrecise").assertIsOff()
            tap("settingsMusic")
            compose.onNodeWithTag("musicVolumeLabel").assertTextEquals("Music volume · 60%")
            compose.onNodeWithTag("effectsVolumeLabel").assertTextEquals("Sound effects · 0%")
            compose.onNodeWithTag("musicBack").performClick()
            compose.onNodeWithTag("settingsBack").performClick()
        } finally {
            stores.forEach { (name, pref) ->
                val editor = pref.edit().clear()
                originals.getValue(name).forEach { (key, value) ->
                    when (value) {
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is String -> editor.putString(key, value)
                        is Boolean -> editor.putBoolean(key, value)
                        is Float -> editor.putFloat(key, value)
                        is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                    }
                }
                check(editor.commit())
            }
        }
    }
}
