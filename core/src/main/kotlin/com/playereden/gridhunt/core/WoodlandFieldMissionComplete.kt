package com.playereden.gridhunt.core

/** Complete 24-mission authoring candidate; not yet registered for live gameplay. */
object WoodlandFieldMissionComplete {
    private val previous = WoodlandFieldMissionSecondDraft.plan
    private val map = previous.chapter.map
    private fun square(id: String, title: String, prompt: String, ref: String, note: String) =
        ExpeditionObjective(id, ExpeditionVerb.FIND_SQUARE, title, prompt,
            requireNotNull(map.cell(ref)), discovery = note, map = map)
    private fun identify(id: String, title: String, prompt: String, target: WoodlandLandmark, note: String) =
        ExpeditionObjective(id, ExpeditionVerb.IDENTIFY_LANDMARK, title, prompt,
            target.cell, landmarkId = target.id, discovery = note, map = map)
    private fun marker(id: String, markerId: String, title: String, prompt: String, note: String): ExpeditionObjective {
        val marker = ReverseTraining.markers.single { it.id == markerId }
        return ExpeditionObjective(id, ExpeditionVerb.READ_MARKER, title, prompt,
            marker.cell, markerId = marker.id, discovery = note, map = map)
    }

    val chapter = previous.chapter.copy(
        revision = 5,
        objectives = previous.chapter.objectives + listOf(
            square("final-index", "Prepare the index",
                "The journal's final assignment starts at the intersection of easting 27 and northing 40. Tap that square.",
                "2740", "The final expedition record is open."),
            square("final-midpoint", "Find the middle checkpoint",
                "Two reference squares lie at 2440 and 2840. Tap the square exactly halfway between them.",
                "2640", "The midpoint establishes a shared reference for the survey."),
            marker("final-west-light", "D", "Confirm the western light",
                "Read the four-digit square containing the active golden marker.",
                "The western light is confirmed."),
            square("final-return-origin", "Recover the starting point",
                "A route ended at 2541 after moving two squares north and one square east. Tap the square where it began.",
                "2439", "The route's starting point is recovered."),
            identify("final-acorn", "Match the northern sketch",
                "The index lists a sketch at 2641. Which landmark belongs to that entry?",
                WoodlandLandmarks.acorn, "The northern sketch has been checked."),
            square("final-diagonal", "Check the southeast corner",
                "From Acorn Nook count two squares east and three south. Tap the destination.",
                "2838", "The southeastern reference is checked."),
            square("final-north-end", "Locate the far checkpoint",
                "From 2838 count four squares north. Tap the resulting square.",
                "2842", "The northern endpoint is checked."),
            square("final-two-columns", "Reconcile the route",
                "The endpoint is 2842. Move two squares west, then one south. Tap the result.",
                "2641", "The route returns to a known landmark."),
            square("final-southern-reference", "Complete the margin",
                "Use the easting of Buttercup Glade and the northing of the original trailhead at 2437. Tap the intersection.",
                "2837", "The southern margin is complete."),
            marker("final-eastern-light", "E", "Record the last light",
                "Enter the grid reference of the active golden survey marker.",
                "The last light is recorded."),
            identify("final-waystone", "The meeting place",
                "From the last light at 2942, count one square south. Which landmark is there?",
                WoodlandLandmarks.waystone, "The meeting place is confirmed."),
            square("final-trailhead", "Deliver the field journal",
                "The explorer is waiting at the original trailhead, 2437. Tap that square to deliver the completed journal.",
                "2437", "The field journal is restored and checked. The explorer thanks you and mentions supplies needed for the next expedition.")
        )
    )
    val plan = ExpeditionMissionPlan(chapter, previous.missions + listOf(
        ExpeditionMission("final-assignment", "One Last Assignment",
            "The explorer asks for a final index before the journal can be put back into service.",
            "The last expedition has begun.", MissionDifficulty.EASY, MissionLength.SHORT,
            listOf("final-index")),
        ExpeditionMission("midpoint-check", "The Survey Midpoint",
            "Check the middle of a reference line and confirm a known survey light.",
            "Both reference points agree with the survey.", MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("final-midpoint", "final-west-light")),
        ExpeditionMission("lost-origin", "Where the Journey Began",
            "Recover a route's missing origin by reasoning backward from its recorded destination.",
            "The starting point is restored.", MissionDifficulty.CHALLENGING, MissionLength.SHORT,
            listOf("final-return-origin")),
        ExpeditionMission("northern-circuit", "The Northern Circuit",
            "Check a familiar landmark, traverse a series of offsets and close the circuit at a known reference.",
            "The circuit closes at the northern landmark.", MissionDifficulty.CHALLENGING, MissionLength.EXTENDED,
            listOf("final-acorn", "final-diagonal", "final-north-end", "final-two-columns")),
        ExpeditionMission("last-margin", "The Last Margin",
            "Complete a missing coordinate intersection and confirm the final survey light.",
            "The journal's survey record is complete.", MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("final-southern-reference", "final-eastern-light")),
        ExpeditionMission("journal-delivery", "A Journal Returned",
            "Confirm the meeting place and return to the original trailhead to deliver the completed journal.",
            "The explorer has a reliable journal again. A new assignment awaits: help prepare the supplies for the next woodland expedition.",
            MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("final-waystone", "final-trailhead"))
    ))
    val expansion = ChapterExpansionPlan(previous.chapter, chapter)
}
