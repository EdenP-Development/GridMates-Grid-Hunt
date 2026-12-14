package com.playereden.gridmates.gridhunt

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.playereden.gridhunt.core.HuntCue
import androidx.compose.runtime.mutableStateOf
import com.playereden.gridhunt.core.MusicPlaybackPolicy
import com.playereden.gridhunt.core.SoundtrackMode
import com.playereden.gridhunt.core.SoundtrackRotation
import com.playereden.gridhunt.core.SoundtrackTrack
import com.playereden.gridhunt.core.TabletopSoundtrack

/** Main-thread, activity-owned offline player. Missing private assets stay silent. */
internal class GridHuntMusic(context: Context) : AutoCloseable {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("gridhunt_music_v1", Context.MODE_PRIVATE)
    private val manager = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val rotation = SoundtrackRotation()
    private var track = TabletopSoundtrack.resolve(prefs.savedString("track", ""))
    private var mode = SoundtrackMode.restore(prefs.savedString("mode", ""))
    private var paused = prefs.savedBoolean("paused", true)
    private var volume = prefs.savedInt("volume", 60).coerceIn(0,100)
    private val effects = HuntEffects(app)
    private var effectsVolume = prefs.savedInt("effects_volume", 0).coerceIn(0,100)
    private val handler = Handler(Looper.getMainLooper())
    private var effectsActive = false
    private var effectsTimeoutScheduled = false
    private val endEffects = Runnable {
        effectsTimeoutScheduled = false
        effectsActive = false
        reconcileFocus()
        updatePlayback()
    }
    private var foreground = false
    private var closed = false
    private var requested = false
    private var focused = false
    private var prepared = false
    private var unavailable = false
    private var player: MediaPlayer? = null

    data class State(val track: SoundtrackTrack, val mode: SoundtrackMode,
        val paused: Boolean, val volume: Int, val status: String, val effectsVolume: Int)
    private val observable = mutableStateOf(State(track, mode, paused, volume, "Not started", effectsVolume))
    val state: State get() = observable.value

    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(attributes)
        .setWillPauseWhenDucked(true)
        .setOnAudioFocusChangeListener({ change ->
            if (!closed && foreground && requested) {
                focused = change == AudioManager.AUDIOFOCUS_GAIN
                if (!focused) stopEffects()
                if (change == AudioManager.AUDIOFOCUS_LOSS) {
                    // Permanent loss requires a fresh user action, not automatic restart.
                    paused = true
                    prefs.edit().putBoolean("paused", true).apply()
                    abandonFocus()
                } else if (!focused) {
                    // Effects have stopped and their expiry was cancelled. Release
                    // an effects-only request, but retain an active music request
                    // so temporary interruptions can resume music on focus gain.
                    reconcileFocus()
                }
                updatePlayback()
            }
        }, Handler(Looper.getMainLooper())).build()

    private fun publish() {
        val playing = prepared && runCatching { player?.isPlaying == true }.getOrDefault(false)
        observable.value = State(track, mode, paused, volume, when {
            unavailable -> "Unavailable"
            playing -> "Playing"
            paused -> "Paused"
            volume == 0 -> "Muted"
            !prepared -> "Loading"
            !focused -> "Waiting for audio focus"
            else -> "Ready"
        }, effectsVolume)
    }

    private fun abandonFocus() {
        if (requested) manager.abandonAudioFocusRequest(focus)
        requested = false
        focused = false
    }

    private fun reconcileFocus() {
        if (!MusicPlaybackPolicy.wantsSharedFocus(foreground, prepared, paused, volume,
            effectsActive, effectsVolume)) {
            abandonFocus()
        } else if (!requested) {
            requested = manager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            focused = requested
        }
    }

    private fun updatePlayback() {
        val active = player
        if (prepared && active != null) {
            runCatching {
                val gain = volume / 100f
                active.setVolume(gain, gain)
                val play = MusicPlaybackPolicy.canPlay(foreground, prepared, paused, volume, focused)
                if (play && !active.isPlaying) active.start()
                else if (!play && active.isPlaying) active.pause()
            }.onFailure { fail(active) }
        }
        publish()
    }

    private fun releasePlayer() {
        val old = player
        player = null
        prepared = false
        old?.release()
    }

    private fun fail(active: MediaPlayer?) {
        if (closed || player !== active) return
        releasePlayer()
        reconcileFocus()
        unavailable = true
        paused = true
        prefs.edit().putBoolean("paused", true).apply()
        publish()
    }

    private fun loadTrack(next: SoundtrackTrack) {
        if (closed) return
        releasePlayer()
        reconcileFocus()
        track = next
        unavailable = false
        publish()
        try {
            val active = MediaPlayer()
            player = active
            active.setAudioAttributes(attributes)
            app.assets.openFd("soundtrack/" + track.filename).use { fd ->
                active.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            active.setOnPreparedListener {
                if (!closed && player === it) {
                    prepared = true
                    reconcileFocus()
                    updatePlayback()
                }
            }
            active.setOnCompletionListener {
                if (!closed && player === it && !paused && foreground && focused) {
                    changeTrack(rotation.next(track.id, mode))
                }
            }
            active.setOnErrorListener { mp, _, _ ->
                fail(mp)
                true
            }
            active.prepareAsync()
        } catch (_: Exception) {
            fail(player)
        }
    }

    private fun changeTrack(next: SoundtrackTrack) {
        track = next
        prefs.edit().putString("track", next.id).apply()
        if (!paused || player != null) loadTrack(next)
        else { unavailable = false; publish() }
    }

    fun selectTrack(id: String) {
        if (closed) return
        rotation.reset()
        changeTrack(TabletopSoundtrack.resolve(id))
    }

    fun nextTrack() {
        if (closed) return
        changeTrack(rotation.next(track.id,
            if (mode == SoundtrackMode.REPEAT_ONE) SoundtrackMode.SEQUENTIAL else mode))
    }

    fun previousTrack() {
        val tracks = TabletopSoundtrack.tracks
        selectTrack(tracks[(tracks.indexOf(track) + tracks.size - 1) % tracks.size].id)
    }

    fun setMode(value: SoundtrackMode) {
        if (closed) return
        mode = value
        rotation.reset()
        prefs.edit().putString("mode", value.name).apply()
        publish()
    }

    fun setVolume(value: Int) {
        if (closed) return
        volume = value.coerceIn(0,100)
        prefs.edit().putInt("volume", volume).apply()
        reconcileFocus()
        updatePlayback()
    }

    fun setPaused(value: Boolean) {
        if (closed) return
        paused = value
        prefs.edit().putBoolean("paused", value).apply()
        if (!paused && foreground && player == null) loadTrack(track)
        else {
            reconcileFocus()
            updatePlayback()
        }
    }

    private fun stopEffects() {
        handler.removeCallbacks(endEffects)
        effectsTimeoutScheduled = false
        effectsActive = false
        effects.stop()
    }

    fun setEffectsVolume(value: Int) {
        if (closed) return
        effectsVolume = value.coerceIn(0,100)
        prefs.edit().putInt("effects_volume", effectsVolume).apply()
        if (effectsVolume == 0) stopEffects()
        reconcileFocus()
        updatePlayback()
    }

    fun playCue(cue: HuntCue) {
        if (closed || !foreground || effectsVolume == 0 || !effects.isReady(cue)) return
        effectsActive = true
        reconcileFocus()
        if (!focused || !effects.play(cue, effectsVolume)) {
            if (!effectsTimeoutScheduled) {
                effectsActive = false
                reconcileFocus()
            }
            return
        }
        handler.removeCallbacks(endEffects)
        effectsTimeoutScheduled = true
        handler.postDelayed(endEffects, 650L)
    }

    fun setForeground(value: Boolean) {
        if (closed) return
        foreground = value
        if (!foreground) stopEffects()
        if (foreground && !paused && player == null && !unavailable) loadTrack(track)
        else {
            reconcileFocus()
            updatePlayback()
        }
    }

    /** Refresh in-memory preferences after a confirmed full local reset. */
    fun reloadDefaultsAfterReset() {
        if (closed) return
        stopEffects()
        releasePlayer()
        abandonFocus()
        rotation.reset()
        track = TabletopSoundtrack.resolve("")
        mode = SoundtrackMode.restore("")
        paused = true
        volume = 60
        effectsVolume = 0
        unavailable = false
        publish()
    }

    override fun close() {
        if (closed) return
        stopEffects()
        effects.close()
        closed = true
        abandonFocus()
        releasePlayer()
    }
}
