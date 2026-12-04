package com.playereden.gridhunt.core

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.exp
import kotlin.math.sin

/** Original short exploration cues, adapted from the Crossroads synthesis approach.
 * No soundtrack assets, sampled recordings or gameplay RNG required.
 */
enum class HuntCue(val frequencies: List<Int>, val durationMs: Int) {
    CLICK(listOf(620), 65),
    SELECT(listOf(420), 95),
    DISCOVERY(listOf(523, 659, 784), 360),
    COMPLETE(listOf(523, 659, 784, 1047), 560)
}

object HuntSoundCues {
    const val RATE = 22050
    fun pcm(cue: HuntCue): ShortArray {
        val count = RATE * cue.durationMs / 1000
        val segment = count / cue.frequencies.size
        val samples = ShortArray(count)
        cue.frequencies.forEachIndexed { index, frequency ->
            val start = index * segment
            val length = if (index == cue.frequencies.lastIndex) count - start else segment
            for (j in 0 until length) {
                val t = j.toDouble() / RATE
                val tail = (length - 1 - j).toDouble() / RATE
                val impact = cue == HuntCue.CLICK || cue == HuntCue.SELECT
                val envelope = minOf(1.0, t / .004, tail / .012)
                    .coerceAtLeast(0.0) * exp(-t * if (impact) 55.0 else 14.0)
                val phase = 2.0 * Math.PI * frequency * t
                val texture = if (impact) .25 * sin(phase * 2.71) else .16 * sin(phase * 2)
                samples[start + j] = ((sin(phase) + texture) * envelope *
                    (if (impact) 5200 else 7600)).toInt().coerceIn(-12000,12000).toShort()
            }
        }
        return samples
    }

    fun wav(cue: HuntCue): ByteArray {
        val pcm = pcm(cue)
        val b = ByteBuffer.allocate(44 + pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray(Charsets.US_ASCII)).putInt(36 + pcm.size * 2)
        b.put("WAVEfmt ".toByteArray(Charsets.US_ASCII)).putInt(16)
        b.putShort(1.toShort()).putShort(1.toShort())
        b.putInt(RATE).putInt(RATE * 2).putShort(2.toShort()).putShort(16.toShort())
        b.put("data".toByteArray(Charsets.US_ASCII)).putInt(pcm.size * 2)
        pcm.forEach { b.putShort(it) }
        return b.array()
    }
}
