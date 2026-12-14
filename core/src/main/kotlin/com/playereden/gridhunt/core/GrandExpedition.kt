package com.playereden.gridhunt.core

/** QA candidate only; not registered in the published campaign. */
object GrandExpedition {
    const val saveName = "gridhunt_grand_expedition_r1"
    val map = SearchExpeditionPrototype.milestone.chapter.map

    private fun locate(id: String, target: String, prompt: String, discovery: String): ExpeditionObjective {
        val landmark = requireNotNull(map.landmark(target))
        return ExpeditionObjective(id, ExpeditionVerb.LOCATE_LANDMARK, landmark.name,
            prompt, landmark.cell, landmarkId = target, discovery = discovery, map = map)
    }

    private fun identify(id: String, target: String, title: String, discovery: String): ExpeditionObjective {
        val landmark = requireNotNull(map.landmark(target))
        return ExpeditionObjective(id, ExpeditionVerb.IDENTIFY_LANDMARK, title,
            "The survey notes give ${landmark.cell.reference}. Which landmark occupies that square?",
            landmark.cell, landmarkId = target, discovery = discovery, map = map)
    }

    private fun square(id: String, reference: String, title: String, prompt: String, discovery: String) =
        ExpeditionObjective(id, ExpeditionVerb.FIND_SQUARE, title, prompt,
            requireNotNull(map.cell(reference)), discovery = discovery, map = map)

    val chapter = ExpeditionChapter(
        "outer-woodland-grand-r1", 1, "The Outer Woodland Grand Expedition",
        "An unfinished survey needs your help. Recover the route, inspect its features and complete a new field journal.",
        listOf(
            square("entry", "2235", "Establish bearings", "Mark the starting survey square at 2235.", "Starting position recorded."),
            locate("gate", "trail-gate", "From the starting square, search one square south for the entrance gate.", "Entrance recorded. Look for the bridge next."),
            locate("bridge", "wooden-bridge", "The first crossing lies east and north of the entrance gate. Trace the stream until you find the wooden bridge.", "Crossing located. The survey can continue."),
            identify("oak", "forked-oak", "Check the tree sketch", "The distinctive tree is recorded."),
            locate("pool", "reed-pool", "Search for a pool bordered by reeds.", "Water feature recorded."),
            identify("cabin", "survey-cabin", "Verify the survey station", "Survey station confirmed."),
            locate("arch", "stone-arch", "From the survey cabin, look east and slightly south for the stone arch rather than a stack of stones.", "Arch recorded in the geological notes."),
            locate("cairn", "stone-cairn", "The next stone marker lies north and west of the arch. Find the stacked stones.", "The route's stone marker is recorded."),
            locate("wheel", "water-wheel", "Travel west from the stone cairn and search the western watercourse for the wheel.", "Western water feature recorded."),
            identify("pond", "round-pond", "Verify the western water feature", "Round pond distinguished from the reed pool."),
            locate("lookout", "lookout", "From the round pond, search north and slightly east for the raised lookout platform.", "Northern observation point recorded."),
            locate("boulder", "split-boulder", "Across the woodland, east and south of the lookout, find the rock split in two.", "Eastern rock formation recorded."),
            identify("shelter", "trail-shelter", "Check the shelter entry", "Shelter verified."),
            locate("stump", "hollow-stump", "From the trail shelter, look one square east and one square north for the hollow stump.", "Tree remains recorded."),
            locate("flowers", "wildflower-bank", "Head south and west from the hollow stump to the southern edge of the region. Find the wildflower bank.", "Southern vegetation recorded."),
            square("finish", "2334", "Close the survey", "Mark the final survey checkpoint at 2334 to complete the record.", "The Outer Woodland field journal is complete.")
        ), map
    )

    val plan = ExpeditionMissionPlan(chapter, listOf(
        ExpeditionMission("entry", "Entering the Outer Woodland", "Establish bearings and identify the entrance features.",
            "The approach is recorded.", MissionDifficulty.EASY, MissionLength.STANDARD, chapter.objectives.take(4).map { it.id }),
        ExpeditionMission("survey", "Following the Survey Route", "Inspect water, buildings and stone features.",
            "The central survey notes are complete.", MissionDifficulty.MODERATE, MissionLength.STANDARD, chapter.objectives.drop(4).take(4).map { it.id }),
        ExpeditionMission("outer", "Beyond Familiar Paths", "Search the wider western, northern and eastern areas.",
            "The outer survey is recorded.", MissionDifficulty.CHALLENGING, MissionLength.EXTENDED, chapter.objectives.drop(8).take(4).map { it.id }),
        ExpeditionMission("journal", "Completing the Field Journal", "Verify the remaining features and close the survey.",
            "The expedition record is complete.", MissionDifficulty.MODERATE, MissionLength.STANDARD, chapter.objectives.drop(12).map { it.id })
    ))
    val run = ExpeditionPlaythrough(chapter, saveName)
}
