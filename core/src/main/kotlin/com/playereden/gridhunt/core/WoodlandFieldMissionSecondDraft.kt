package com.playereden.gridhunt.core

/** Unregistered revision-four content candidate, extending the first twelve missions. */
object WoodlandFieldMissionSecondDraft {
    private val previous = WoodlandFieldMissionDraft.plan
    private val map = previous.chapter.map
    private fun square(id: String, title: String, prompt: String, ref: String, note: String) =
        ExpeditionObjective(id, ExpeditionVerb.FIND_SQUARE, title, prompt,
            requireNotNull(map.cell(ref)), discovery = note, map = map)
    private fun identify(id: String, title: String, prompt: String, target: WoodlandLandmark, note: String) =
        ExpeditionObjective(id, ExpeditionVerb.IDENTIFY_LANDMARK, title, prompt,
            target.cell, landmarkId = target.id, discovery = note, map = map)
    private fun locate(id: String, title: String, prompt: String, target: WoodlandLandmark, note: String) =
        ExpeditionObjective(id, ExpeditionVerb.LOCATE_LANDMARK, title, prompt,
            target.cell, landmarkId = target.id, discovery = note, map = map)

    val chapter = previous.chapter.copy(
        revision = 4,
        objectives = previous.chapter.objectives + listOf(
            identify("review-transposed", "An uncertain label",
                "A copied record places the Old Waystone at 2840. Identify the landmark actually occupying 2840.",
                WoodlandLandmarks.flowers, "The copied label belongs to Buttercup Glade."),
            locate("review-waystone", "Recover the correct entry",
                "Locate the Old Waystone itself and enter its four-digit reference.",
                WoodlandLandmarks.waystone, "The corrected waystone entry is recorded."),
            square("review-middle", "Between two familiar places",
                "Mushroom Nook is in 2538 and Acorn Nook is in 2641. Tap the square in Acorn Nook's column and Mushroom Nook's row.",
                "2638", "A cross-reference connects the two landmark records."),
            square("review-east-margin", "The missing margin",
                "The chart's easternmost column is 29. Tap the square in that column on northing row 37.",
                "2937", "The southeast margin is checked."),
            square("review-east-turn", "Turn toward the clearing",
                "From 2937, move one square west and two north. Tap the resulting reference.",
                "2839", "The approach toward the clearing is recorded."),
            identify("review-clearing", "Confirm the destination",
                "From 2839, move one square north. Which landmark occupies the resulting square?",
                WoodlandLandmarks.flowers, "The route reaches Buttercup Glade as intended."),
            locate("review-mushrooms", "A familiar sketch",
                "The journal sketch shows two small mushrooms. Find Mushroom Nook and enter its reference.",
                WoodlandLandmarks.mushrooms, "The sketch is linked to its correct map entry."),
            square("review-column", "Reconstruct the missing column",
                "A torn record preserves northing 42. The easting is the same as Mushroom Nook. Tap the complete reference.",
                "2542", "The incomplete reference is reconstructed."),
            square("review-reverse", "Work backward",
                "An explorer ended at 2542 after moving two squares north and one west from an unknown square. Tap the starting square.",
                "2640", "The missing starting square is recovered."),
            square("review-intersection", "A second cross-reference",
                "Use the easting of the Old Waystone and the northing of the reconstructed starting square at 2640. Tap the result.",
                "2940", "The reconstructed route joins the eastern record."),
            square("review-final-offset", "Check the remaining gap",
                "From 2940, move one square west and two south. Tap the result.",
                "2838", "The remaining reference gap is closed."),
            identify("review-final-label", "Return to a reliable landmark",
                "One square north and one east of 2838 is 2939. Instead, move another two squares north to reach 2941. Which landmark is there?",
                WoodlandLandmarks.waystone, "The final label agrees with the corrected waystone entry.")
        )
    )
    val plan = ExpeditionMissionPlan(chapter, previous.missions + listOf(
        ExpeditionMission("corrected-labels", "The Mixed-up Labels",
            "A copied survey contains a mislabeled square. Compare the map with the record and repair the two entries.",
            "The landmark labels are reliable again.", MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("review-transposed", "review-waystone")),
        ExpeditionMission("cross-reference", "Between Familiar Places",
            "Use a pair of familiar landmarks to reconstruct a missing reference.",
            "The cross-reference is restored.", MissionDifficulty.EASY, MissionLength.SHORT,
            listOf("review-middle")),
        ExpeditionMission("eastern-margin", "Along the Eastern Margin",
            "Check the chart's southeastern edge, then reconstruct a short approach to the flower clearing.",
            "The eastern margin and its connection to the clearing are checked.",
            MissionDifficulty.MODERATE, MissionLength.EXTENDED,
            listOf("review-east-margin", "review-east-turn", "review-clearing")),
        ExpeditionMission("sketch-index", "The Little Mushroom Sketch",
            "Take a moment to index a familiar drawing before returning to the incomplete survey.",
            "The sketch has a reliable map reference.", MissionDifficulty.EASY, MissionLength.SHORT,
            listOf("review-mushrooms")),
        ExpeditionMission("reconstruct-route", "The Torn Route Record",
            "Rebuild an incomplete coordinate, work backward from the recorded destination and connect the reconstructed route to the eastern record.",
            "The missing section of the record is reconstructed.",
            MissionDifficulty.CHALLENGING, MissionLength.EXTENDED,
            listOf("review-column", "review-reverse", "review-intersection")),
        ExpeditionMission("closing-review", "The Last Discrepancy",
            "Resolve the remaining gap and check the corrected landmark label once more.",
            "The review is complete. The field journal is ready for its final expedition.",
            MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("review-final-offset", "review-final-label"))
    ))
    val expansion = ChapterExpansionPlan(previous.chapter, chapter)
}
