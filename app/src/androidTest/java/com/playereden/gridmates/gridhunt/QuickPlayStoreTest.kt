package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.ExplorationMaps
import com.playereden.gridhunt.core.WhisperingCoastDraft
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuickPlayStoreTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun independentSlotsResumeAndRejectUnconfirmedReplacement() {
        val map = ExplorationMaps.woodland
        val grid = QuickPlayStore(context, map, "grid")
        val gold = QuickPlayStore(context, map, "gold")
        val coast = QuickPlayStore(context, WhisperingCoastDraft.map, "grid")
        val slots = listOf(grid, gold, coast)
        val prefs = slots.map { context.getSharedPreferences(it.namespace, Context.MODE_PRIVATE) }
        val originals = prefs.map { it.all.toMap() }
        val protected = listOf("gridhunt_custom_v1", "gridhunt_mixed_woodland_v1",
            "gridhunt_campaign_earned_v1", "gridhunt_first_bearings_v1", "gridhunt_reverse_v1")
            .map { context.getSharedPreferences(it, Context.MODE_PRIVATE) }
        val protectedBefore = protected.map { it.all.toMap() }
        try {
            prefs.forEach { assertTrue(it.edit().clear().commit()) }
            assertEquals(QuickPlayStore.ReadResult.Empty, grid.read())
            val initial = requireNotNull(grid.startFresh(random = Random(12)))
            val advanced = requireNotNull(grid.advance(initial))
            assertEquals(1, advanced.step)
            assertNull(grid.advance(initial))
            assertNull(grid.startFresh())
            val goldStart = requireNotNull(gold.startFresh(random = Random(13)))
            val coastStart = requireNotNull(coast.startFresh(random = Random(14)))
            assertEquals(advanced, (QuickPlayStore(context, map, "grid").read()
                as QuickPlayStore.ReadResult.Ready).session)
            assertNull(grid.advance(goldStart))
            assertNull(grid.advance(coastStart))
            val replacement = requireNotNull(grid.startFresh(true, Random(15)))
            assertEquals(0, replacement.step)
            assertNotEquals(initial.codes, replacement.codes)
            assertEquals(goldStart, (gold.read() as QuickPlayStore.ReadResult.Ready).session)
            assertEquals(coastStart, (coast.read() as QuickPlayStore.ReadResult.Ready).session)
            var finished = replacement
            repeat(3) { finished = requireNotNull(grid.advance(finished)) }
            assertNull(grid.advance(finished))
            assertNotNull(grid.startFresh(random = Random(16)))
            assertEquals(protectedBefore, protected.map { it.all.toMap() })
            assertTrue(prefs[0].edit().putInt("step", 99).commit())
            val invalid = prefs[0].all.toMap()
            assertEquals(QuickPlayStore.ReadResult.Invalid, grid.read())
            assertNull(grid.startFresh())
            assertEquals(invalid, prefs[0].all.toMap())
            assertNotNull(grid.startFresh(true, Random(17)))
        } finally {
            prefs.zip(originals).forEach { (p, original) ->
                val editor = p.edit().clear()
                original.forEach { (key, value) ->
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
