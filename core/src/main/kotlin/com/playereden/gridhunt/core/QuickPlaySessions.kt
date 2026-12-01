package com.playereden.gridhunt.core

import kotlin.random.Random

/**
 * Quick Play policy, separate from authored campaign and configurable Custom Play.
 * Each new session is validated with the existing versioned map envelope.
 */
object QuickPlaySessions {
    val modes = listOf("grid", "gold", "identify", "checklist", "mixed")

    fun fresh(
        map: ExplorationMap,
        mode: String,
        previous: MapHuntSession? = null,
        random: Random = Random.Default
    ): MapHuntSession {
        require(mode in modes)
        val generator = MapHuntGenerator(map)
        val prior = previous?.takeIf { it.mode == mode }
            ?.let { MapHuntSessions.restore(it, map) }
            ?.objectives?.map { it.cell }?.toSet().orEmpty()
        val mixed = if (mode == "mixed")
            generator.generateFreshMixed(6, prior, random) else emptyList()
        val cells = when (mode) {
            "mixed" -> mixed.map { it.cell }
            "identify", "checklist" -> generator.generateFreshLandmarks(prior, random)
            else -> generator.generateFresh(3, prior, random)
        }
        return MapHuntSession(
            map.id, map.revision, mode, generator.encode(cells),
            mixed.joinToString(",") { it.type }, 0
        ).also { check(MapHuntSessions.restore(it, map) != null) }
    }
}
