package com.playereden.gridhunt.core

/** Bounded decorative motion; no puzzle state or random input. */
object AmbientMotionPolicy {
    const val TICK_MILLIS = 100L
    const val CYCLE_TICKS = 48
    fun treeAngle(tick: Int, index: Int): Float {
        val phase = Math.floorMod(tick, CYCLE_TICKS) * 2.0 * Math.PI / CYCLE_TICKS
        return (1.5 * kotlin.math.sin(phase + index * 0.47)).toFloat()
    }
}
