package com.playereden.gridhunt.core

/** Playback is allowed only after an explicit local preference and audio focus. */
object MusicPlaybackPolicy {
    fun wantsFocus(foreground: Boolean, prepared: Boolean, paused: Boolean, volume: Int): Boolean =
        foreground && prepared && !paused && volume.coerceIn(0, 100) > 0

    /** Shared focus demand; stopping effects must remove their demand immediately. */
    fun wantsSharedFocus(foreground: Boolean, prepared: Boolean, paused: Boolean, volume: Int,
        effectsActive: Boolean, effectsVolume: Int): Boolean =
        wantsFocus(foreground, prepared, paused, volume) ||
            (foreground && effectsActive && effectsVolume.coerceIn(0, 100) > 0)

    fun canPlay(foreground: Boolean, prepared: Boolean, paused: Boolean, volume: Int,
        focused: Boolean): Boolean = focused && wantsFocus(foreground, prepared, paused, volume)
}
