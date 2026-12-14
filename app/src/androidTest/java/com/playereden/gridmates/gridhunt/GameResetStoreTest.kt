package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import com.playereden.gridhunt.core.*

@RunWith(AndroidJUnit4::class)
class GameResetStoreTest {
    @Test fun scopesClearOnlyOwnedStoresAndRequireFullVerification() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val names = GameResetStore.namespaces(GameResetScope.FULL)
        val unrelated = "gridhunt_reset_test_unrelated"
        val prefs = (names + unrelated).associateWith {
            context.getSharedPreferences(it, Context.MODE_PRIVATE)
        }
        val originals = prefs.mapValues { it.value.all.toMap() }
        try {
            assertTrue(WoodlandExpedition.saveName in GameResetStore.namespaces(GameResetScope.ADVENTURE))
            assertTrue("gridhunt_campaign_earned_v1" in GameResetStore.namespaces(GameResetScope.ADVENTURE))
            assertTrue(GrandExpedition.saveName in GameResetStore.namespaces(GameResetScope.ADVENTURE))
            assertTrue("gridhunt_custom_v1" in GameResetStore.namespaces(GameResetScope.HUNTS))
            assertTrue(ExplorerAcademy.saveName in GameResetStore.namespaces(GameResetScope.PROGRESS))
            assertFalse("gridhunt_music_v1" in GameResetStore.namespaces(GameResetScope.PROGRESS))
            assertTrue("gridhunt_music_v1" in names)
            assertTrue(GameResetStore.namespaces(GameResetScope.ADVENTURE)
                .intersect(GameResetStore.namespaces(GameResetScope.HUNTS)).isEmpty())
            for (scope in GameResetScope.values()) {
                prefs.values.forEach { assertTrue(it.edit().clear().putInt("reset_probe", 7).commit()) }
                if (scope == GameResetScope.FULL) {
                    assertFalse(GameResetStore.reset(context, scope, "reset"))
                    assertTrue(prefs.values.all { it.getInt("reset_probe", 0) == 7 })
                }
                assertTrue(GameResetStore.reset(context, scope, if (scope == GameResetScope.FULL) "RESET" else ""))
                val cleared = GameResetStore.namespaces(scope)
                for ((name, pref) in prefs) {
                    assertEquals(name, name in cleared, pref.all.isEmpty())
                    val reopened = context.getSharedPreferences(name, Context.MODE_PRIVATE)
                    assertEquals(pref.all, reopened.all)
                }
            }
            val quick = QuickPlayStore(context, ExplorationMaps.woodland, "grid")
            assertEquals(QuickPlayStore.ReadResult.Empty, quick.read())
            assertNotNull(quick.startFresh())
        } finally {
            prefs.forEach { (name, pref) ->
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
                assertTrue(editor.commit())
            }
        }
    }
}
