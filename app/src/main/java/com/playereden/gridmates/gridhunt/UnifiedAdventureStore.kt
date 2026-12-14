package com.playereden.gridmates.gridhunt

import android.content.Context
import com.playereden.gridhunt.core.*

/** Isolated QA campaign ledger. One envelope; no legacy progress migration. */
internal class UnifiedAdventureStore(context: Context) {
    companion object { const val namespace = "gridhunt_unified_adventure_r1" }
    private val prefs = context.getSharedPreferences(namespace, Context.MODE_PRIVATE)
    data class Progress(val completed: List<String> = emptyList(), val step: Int = 0)
    private val missions get() = UnifiedAdventureCandidate.missions

    fun valid(progress: Progress): Boolean {
        if (progress.completed != missions.take(progress.completed.size).map { it.id }) return false
        val next = missions.getOrNull(progress.completed.size)
        return if (next == null) progress.step == 0 else progress.step in 0 until next.objectives.size
    }

    /** Null denotes malformed storage, not fresh progress. Never silently overwrite it. */
    fun read(): Progress? {
        val raw = prefs.all
        if (raw.isEmpty()) return Progress()
        if (raw["schema"] != 1) return null
        val ids = raw["completed"] as? String ?: return null
        val step = raw["step"] as? Int ?: return null
        return Progress(if (ids.isEmpty()) emptyList() else ids.split("|"), step).takeIf(::valid)
    }

    private fun run(entry: UnifiedAdventureCandidate.Entry) = ExpeditionPlaythrough(
        entry.source.copy(objectives = entry.objectives), namespace)

    /** Reject stale callbacks and wrong answers. Advance only via canonical validator. */
    fun submit(expected: Progress, answer: String): Progress? {
        if (!valid(expected) || read() != expected) return null
        val entry = missions.getOrNull(expected.completed.size) ?: return null
        val runtime = run(entry)
        val objective = runtime.objectiveAt(expected.step) ?: return null
        val nextStep = if (objective.verb == ExpeditionVerb.IDENTIFY_LANDMARK)
            runtime.acceptLandmark(expected.step, answer) else runtime.acceptGrid(expected.step, answer)
        if (nextStep != expected.step + 1) return null
        val next = if (nextStep == runtime.size) Progress(expected.completed + entry.id)
            else expected.copy(step = nextStep)
        if (!valid(next)) return null
        return next.takeIf { prefs.edit().clear().putInt("schema", 1)
            .putString("completed", next.completed.joinToString("|")).putInt("step", next.step).commit() }
    }
}
