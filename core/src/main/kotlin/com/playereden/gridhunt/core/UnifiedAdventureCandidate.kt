package com.playereden.gridhunt.core

/** Isolated initial campaign composition. No publication or save migration. */
object UnifiedAdventureCandidate {
    data class Entry(val region: String, val source: ExpeditionChapter, val mission: ExpeditionMission) {
        val id get() = "${source.id}:${mission.id}"
        val objectives get() = mission.objectiveIds.map { id -> source.objectives.single { it.id == id } }
    }
    private fun entries(region: String, plan: ExpeditionMissionPlan) =
        plan.missions.map { Entry(region, plan.chapter, it) }

    private fun pair(region: String, chapter: ExpeditionChapter, id: String,
        firstTitle: String, secondTitle: String): List<Entry> {
        val groups = listOf(chapter.objectives.take(4), chapter.objectives.drop(4))
        val plan = ExpeditionMissionPlan(chapter, groups.mapIndexed { index, group ->
            ExpeditionMission("$id-$index", if (index == 0) firstTitle else secondTitle,
                if (index == 0) chapter.story else "Continue the recorded survey.",
                group.last().discovery.ifBlank { "Survey record complete." },
                if (index == 0) MissionDifficulty.MODERATE else MissionDifficulty.CHALLENGING,
                if (index == 0) MissionLength.STANDARD else MissionLength.EXTENDED,
                group.map { it.id })
        })
        return entries(region, plan)
    }

    val missions: List<Entry> =
        entries("little-woodland", WoodlandFieldMissionPilot.plan) +
        pair("little-woodland", WoodlandSupplySurveyCandidate.chapter, "supplies", "Missing Supplies", "The Supply Survey") +
        pair("little-woodland", WoodlandReturnSurveyCandidate.chapter, "return", "The Return Trail", "The Navigation Circuit") +
        SearchExpeditionPrototype.stages.flatMap { entries("survey-grounds", it) } +
        entries("outer-woodland", GrandExpedition.plan) +
        pair("whispering-coast", CoastalBeaconSurveyCandidate.chapter, "beacon", "The Missing Chart", "The Coastal Survey") +
        pair("whispering-coast", CoastalTideSurveyCandidate.chapter, "tide", "The Tide Route", "Coastal Cross-check") +
        pair("whispering-coast", CoastalLightSurveyCandidate.chapter, "light", "The Final Light", "The Completed Chart")

    init {
        require(missions.size == 24)
        require(missions.map { it.id }.distinct().size == missions.size)
        require(missions.all { it.objectives.isNotEmpty() && it.objectives.all { objective -> objective.map == it.source.map } })
    }

    /** Strict ordered prefix; unknown, duplicate or out-of-order accomplishments are invalid. */
    fun next(completedIds: List<String>): Entry? {
        require(completedIds == missions.take(completedIds.size).map { it.id })
        return missions.getOrNull(completedIds.size)
    }
}
