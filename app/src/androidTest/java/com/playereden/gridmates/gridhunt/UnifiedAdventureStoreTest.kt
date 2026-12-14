package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UnifiedAdventureStoreTest {
    @Test fun fullCampaignResumesAndRejectsStaleOrIncorrectAnswers() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences(UnifiedAdventureStore.namespace, Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        try {
            assertTrue(prefs.edit().clear().commit())
            var progress = UnifiedAdventureStore.Progress()
            for (entry in UnifiedAdventureCandidate.missions) {
                for (objective in entry.objectives) {
                    val store = UnifiedAdventureStore(context)
                    assertEquals(progress, store.read())
                    assertNull(store.submit(progress, "invalid"))
                    val answer = if (objective.verb == ExpeditionVerb.IDENTIFY_LANDMARK)
                        requireNotNull(objective.landmarkId) else objective.expectedCell.reference
                    val next = requireNotNull(store.submit(progress, answer))
                    assertNull(store.submit(progress, answer))
                    progress = next
                }
                assertEquals(entry.id, progress.completed.last())
                assertEquals(0, progress.step)
            }
            assertEquals(24, progress.completed.size)
            assertNull(UnifiedAdventureStore(context).submit(progress, "2437"))
            assertTrue(UnifiedAdventureStore.namespace in GameResetStore.namespaces(GameResetScope.ADVENTURE))
            assertTrue(UnifiedAdventureStore.namespace in GameResetStore.namespaces(GameResetScope.FULL))
            assertFalse(UnifiedAdventureStore.namespace in GameResetStore.namespaces(GameResetScope.HUNTS))
            assertTrue(prefs.edit().putInt("step", -1).commit())
            assertNull(UnifiedAdventureStore(context).read())
            assertNull(UnifiedAdventureStore(context).submit(progress, "2437"))
        } finally {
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
            assertTrue(editor.commit())
        }
    }
}
