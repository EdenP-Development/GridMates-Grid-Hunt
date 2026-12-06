package com.playereden.gridhunt.core

/** Authoring metadata, not a measured difficulty rating or elapsed-time promise. */
enum class MissionDifficulty { EASY, MODERATE, CHALLENGING }
enum class MissionLength { SHORT, STANDARD, EXTENDED }

data class ExpeditionMission(
    val id: String,
    val title: String,
    val briefing: String,
    val conclusion: String,
    val difficulty: MissionDifficulty,
    val length: MissionLength,
    val objectiveIds: List<String>
) {
    init {
        require(id.isNotBlank() && title.isNotBlank() && briefing.isNotBlank() && conclusion.isNotBlank())
        require(objectiveIds.isNotEmpty() && objectiveIds.all { it.isNotBlank() })
        require(objectiveIds.distinct().size == objectiveIds.size)
    }
}

/**
 * Read-only authoring layer over the canonical chapter. Each objective belongs
 * to exactly one mission, in its original order. No live registration, save
 * mutation, unlock changes or new answer engine.
 */
class ExpeditionMissionPlan(
    val chapter: ExpeditionChapter,
    missions: List<ExpeditionMission>
) {
    val missions: List<ExpeditionMission> = missions.map { it.copy(objectiveIds = it.objectiveIds.toList()) }

    init {
        require(this.missions.isNotEmpty())
        require(this.missions.map { it.id }.distinct().size == this.missions.size)
        require(this.missions.flatMap { it.objectiveIds } == chapter.objectives.map { it.id }) {
            "Missions must partition the canonical chapter objectives in order"
        }
    }

    val missionCount: Int get() = missions.size
    val objectiveCount: Int get() = chapter.objectives.size
    val meetsInitialContentTarget: Boolean get() = missionCount >= 24

    fun completedMissions(step: Int): Int {
        require(step in 0..objectiveCount)
        var boundary = 0
        return missions.count { mission ->
            boundary += mission.objectiveIds.size
            boundary <= step
        }
    }

    fun activeMission(step: Int): ExpeditionMission? =
        missions.getOrNull(completedMissions(step))

    fun objectivesFor(missionId: String): List<ExpeditionObjective> {
        val mission = requireNotNull(missions.find { it.id == missionId })
        return chapter.objectives.filter { it.id in mission.objectiveIds }
    }
}
