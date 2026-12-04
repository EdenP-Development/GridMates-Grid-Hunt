package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class TabletopSoundtrackTest {
    @Test fun catalogMatchesSharedCrossroadsContract() {
        val tracks = TabletopSoundtrack.tracks
        assertEquals(listOf("tabletop-05","tabletop-01","tabletop-02","tabletop-03","tabletop-04","tabletop-06"), tracks.map { it.id })
        assertEquals(listOf("Tabletop Treasury","Whimsy in the Woods","Tabletop Adventure","Race Across the Map","Cozy Woodland Path","Tabletop Discovery"), tracks.map { it.title })
        assertEquals(listOf("tabletop_05.m4a","tabletop_01.m4a","tabletop_02.m4a","tabletop_03.m4a","tabletop_04.m4a","tabletop_06.m4a"), tracks.map { it.filename })
        assertEquals(tracks.first(), TabletopSoundtrack.resolve(null))
        assertEquals(tracks.first(), TabletopSoundtrack.resolve("unknown"))
        assertEquals(tracks.first(), TabletopSoundtrack.next("unknown"))
    }

    @Test fun sequentialWrapsAndRepeatKeepsCurrentTrack() {
        val rotation = SoundtrackRotation(Random(12))
        val tracks = TabletopSoundtrack.tracks
        tracks.forEachIndexed { i, track ->
            assertEquals(tracks[(i+1)%tracks.size], rotation.next(track.id, SoundtrackMode.SEQUENTIAL))
            assertEquals(track, rotation.next(track.id, SoundtrackMode.REPEAT_ONE))
        }
    }

    @Test fun shuffleVisitsOtherTracksBeforeRepeatingAndAvoidsImmediateRepeat() {
        repeat(100) { seed ->
            val rotation = SoundtrackRotation(Random(seed))
            var current = TabletopSoundtrack.defaultTrack
            repeat(4) {
                val first = current.id
                val visited = mutableSetOf(first)
                repeat(5) {
                    val next = rotation.next(current.id, SoundtrackMode.SHUFFLE)
                    assertNotEquals(current.id, next.id)
                    assertTrue(visited.add(next.id))
                    current = next
                }
                assertEquals(TabletopSoundtrack.tracks.map { it.id }.toSet(), visited)
            }
        }
    }

    @Test fun preferencesRestoreWithSafeDefaults() {
        assertEquals(SoundtrackMode.SEQUENTIAL, SoundtrackMode.restore(null))
        assertEquals(SoundtrackMode.SEQUENTIAL, SoundtrackMode.restore("invalid"))
        SoundtrackMode.values().forEach { assertEquals(it, SoundtrackMode.restore(it.name)) }
    }
}
