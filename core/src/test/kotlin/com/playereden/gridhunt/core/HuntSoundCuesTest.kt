package com.playereden.gridhunt.core

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.*
import org.junit.Test

class HuntSoundCuesTest {
    @Test fun cuesAreDeterministicBoundedAndHaveSilentEdges() {
        HuntCue.values().forEach { cue ->
            val pcm = HuntSoundCues.pcm(cue)
            assertEquals(HuntSoundCues.RATE * cue.durationMs / 1000, pcm.size)
            assertArrayEquals(pcm, HuntSoundCues.pcm(cue))
            assertEquals(0, pcm.first().toInt())
            assertEquals(0, pcm.last().toInt())
            assertTrue(pcm.any { it.toInt() != 0 })
            assertTrue(pcm.all { it.toInt() in -12000..12000 })
        }
    }

    @Test fun waveHeadersAndPayloadMatchPcm() {
        HuntCue.values().forEach { cue ->
            val bytes = HuntSoundCues.wav(cue)
            val pcm = HuntSoundCues.pcm(cue)
            val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals("RIFF", String(bytes,0,4,Charsets.US_ASCII))
            assertEquals(bytes.size - 8, b.getInt(4))
            assertEquals("WAVEfmt ", String(bytes,8,8,Charsets.US_ASCII))
            assertEquals(1, b.getShort(20).toInt())
            assertEquals(1, b.getShort(22).toInt())
            assertEquals(22050, b.getInt(24))
            assertEquals(44100, b.getInt(28))
            assertEquals(16, b.getShort(34).toInt())
            assertEquals("data", String(bytes,36,4,Charsets.US_ASCII))
            assertEquals(pcm.size * 2, b.getInt(40))
            assertEquals(44 + pcm.size * 2, bytes.size)
            pcm.forEachIndexed { i, sample -> assertEquals(sample, b.getShort(44+i*2)) }
        }
    }
}
