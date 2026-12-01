package com.playereden.gridmates.gridhunt

import android.content.Context
import com.playereden.gridhunt.core.ExplorationMap
import com.playereden.gridhunt.core.MapHuntSession
import com.playereden.gridhunt.core.MapHuntSessions
import com.playereden.gridhunt.core.QuickPlaySessions
import com.playereden.gridhunt.core.RestoredMapHunt
import kotlin.random.Random

/** Independent mode-scoped slot. Never reads or writes Custom or authored progress. */
internal class QuickPlayStore(context: Context, private val map: ExplorationMap, private val mode: String) {
    init {
        require(map.id.matches(Regex("[a-z0-9][a-z0-9-]{0,79}")))
        require(mode in QuickPlaySessions.modes)
    }
    internal val namespace = "gridhunt_quick_session_v1_${map.id}_r${map.revision}_$mode"
    private val prefs = context.getSharedPreferences(namespace, Context.MODE_PRIVATE)

    sealed interface ReadResult {
        object Empty : ReadResult
        object Invalid : ReadResult
        data class Ready(val session: MapHuntSession, val restored: RestoredMapHunt) : ReadResult
    }

    fun read(): ReadResult {
        val values = prefs.all
        if (values.isEmpty()) return ReadResult.Empty
        if (values["schema"] != 1) return ReadResult.Invalid
        val session = MapHuntSession(
            mapId = values["map_id"] as? String ?: return ReadResult.Invalid,
            mapRevision = values["map_revision"] as? Int ?: return ReadResult.Invalid,
            mode = values["mode"] as? String ?: return ReadResult.Invalid,
            codes = values["codes"] as? String ?: return ReadResult.Invalid,
            kinds = values["kinds"] as? String ?: return ReadResult.Invalid,
            step = values["step"] as? Int ?: return ReadResult.Invalid
        )
        val restored = validate(session) ?: return ReadResult.Invalid
        return ReadResult.Ready(session, restored)
    }

    private fun validate(session: MapHuntSession): RestoredMapHunt? {
        if (session.mode != mode) return null
        val restored = MapHuntSessions.restore(session, map) ?: return null
        return restored.takeIf { it.objectives.size == if (mode == "mixed") 6 else 3 }
    }

    private fun write(session: MapHuntSession): Boolean {
        if (validate(session) == null) return false
        return prefs.edit().clear()
            .putInt("schema", 1)
            .putString("map_id", session.mapId)
            .putInt("map_revision", session.mapRevision)
            .putString("mode", session.mode)
            .putString("codes", session.codes)
            .putString("kinds", session.kinds)
            .putInt("step", session.step)
            .commit()
    }

    /** Invalid or unfinished slots require explicit replacement consent. */
    fun startFresh(replaceUnfinished: Boolean = false, random: Random = Random.Default): MapHuntSession? {
        val current = read()
        if (current == ReadResult.Invalid && !replaceUnfinished) return null
        val prior = (current as? ReadResult.Ready)?.session
        if (current is ReadResult.Ready && current.session.step < current.restored.objectives.size &&
            !replaceUnfinished) return null
        val next = QuickPlaySessions.fresh(map, mode, prior, random)
        return next.takeIf { write(it) }
    }

    /** Reject stale callbacks, skipped objectives and writes from a different session. */
    fun advance(expected: MapHuntSession): MapHuntSession? {
        val current = read() as? ReadResult.Ready ?: return null
        if (current.session != expected || expected.step >= current.restored.objectives.size) return null
        val next = expected.copy(step = expected.step + 1)
        return next.takeIf { write(it) }
    }
}
