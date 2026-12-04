package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class MusicPlaybackPolicyTest {
    @Test fun onlyPreparedForegroundUnpausedAudibleFocusedMusicPlays() {
        for (foreground in listOf(false,true))
            for (prepared in listOf(false,true))
                for (paused in listOf(false,true))
                    for (volume in listOf(-1,0,1,60,100,101))
                        for (focused in listOf(false,true)) {
                            val expected = foreground && prepared && !paused && volume > 0
                            assertEquals(expected, MusicPlaybackPolicy.wantsFocus(foreground,prepared,paused,volume))
                            assertEquals(expected && focused, MusicPlaybackPolicy.canPlay(foreground,prepared,paused,volume,focused))
                        }
    }
    @Test fun sharedFocusDemandMatchesEveryMusicAndEffectsState() {
        for (foreground in listOf(false, true))
            for (prepared in listOf(false, true))
                for (paused in listOf(false, true))
                    for (volume in listOf(-1, 0, 1, 60, 100, 101))
                        for (effectsActive in listOf(false, true))
                            for (effectsVolume in listOf(-1, 0, 1, 45, 100, 101)) {
                                val expected = foreground &&
                                    ((prepared && !paused && volume > 0) ||
                                     (effectsActive && effectsVolume > 0))
                                assertEquals(expected, MusicPlaybackPolicy.wantsSharedFocus(
                                    foreground, prepared, paused, volume, effectsActive, effectsVolume))
                            }
    }

    @Test fun stoppingInterruptedEffectsReleasesOnlyUnneededFocus() {
        assertTrue(MusicPlaybackPolicy.wantsSharedFocus(true, false, true, 60, true, 45))
        assertFalse(MusicPlaybackPolicy.wantsSharedFocus(true, false, true, 60, false, 45))
        assertTrue(MusicPlaybackPolicy.wantsSharedFocus(true, true, false, 60, false, 45))
        assertFalse(MusicPlaybackPolicy.canPlay(true, true, false, 60, false))
        assertTrue(MusicPlaybackPolicy.canPlay(true, true, false, 60, true))
    }
}
