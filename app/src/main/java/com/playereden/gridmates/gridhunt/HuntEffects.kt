package com.playereden.gridmates.gridhunt

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import com.playereden.gridhunt.core.HuntCue
import com.playereden.gridhunt.core.HuntSoundCues
import java.io.File

/** Main-thread owned, short bounded cues. No independent audio-focus request. */
internal class HuntEffects(context: Context) : AutoCloseable {
    private val pool = SoundPool.Builder().setMaxStreams(2)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val samples = mutableMapOf<HuntCue, Int>()
    private val ready = mutableSetOf<Int>()
    private val streams = ArrayDeque<Int>()
    private var lastPlayed = -1000L
    private var closed = false

    init {
        pool.setOnLoadCompleteListener { _, id, status ->
            if (!closed && status == 0) ready.add(id)
        }
        HuntCue.values().forEach { cue ->
            runCatching {
                val file = File(context.cacheDir, "gridhunt_cue_v1_${cue.name}.wav")
                file.writeBytes(HuntSoundCues.wav(cue))
                val id = pool.load(file.absolutePath, 1)
                if (id != 0) samples[cue] = id
            }
        }
    }

    fun isReady(cue: HuntCue): Boolean = !closed && samples[cue] in ready

    fun play(cue: HuntCue, volume: Int): Boolean {
        if (closed || volume <= 0 || !isReady(cue)) return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastPlayed < 75 && cue != HuntCue.COMPLETE && cue != HuntCue.DISCOVERY) return false
        // A discovery or completion replaces minor interaction sounds.
        if (cue == HuntCue.DISCOVERY || cue == HuntCue.COMPLETE) stop()
        while (streams.size >= 2) pool.stop(streams.removeFirst())
        val gain = volume.coerceIn(0,100) / 100f
        val id = pool.play(samples.getValue(cue), gain, gain, 1, 0, 1f)
        if (id == 0) return false
        streams.addLast(id)
        lastPlayed = now
        return true
    }

    fun stop() {
        if (!closed) streams.forEach { pool.stop(it) }
        streams.clear()
    }

    override fun close() {
        if (closed) return
        stop()
        closed = true
        pool.release()
        ready.clear()
        samples.clear()
    }
}
