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
}
