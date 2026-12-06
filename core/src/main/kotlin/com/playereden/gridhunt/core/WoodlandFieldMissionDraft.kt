package com.playereden.gridhunt.core

/**
 * Revision-three content draft. Preserves the existing six-mission pilot and
 * adds a follow-up verification assignment. Not registered in live gameplay.
 */
object WoodlandFieldMissionDraft {
    private val pilot = WoodlandFieldMissionPilot.plan
    private val map = pilot.chapter.map

    private fun square(id: String, title: String, prompt: String, ref: String, note: String) =
        ExpeditionObjective(id, ExpeditionVerb.FIND_SQUARE, title, prompt,
            requireNotNull(map.cell(ref)), discovery = note, map = map)

    private val markerB = ReverseTraining.markers.single { it.id == "B" }
    private val acorn = WoodlandLandmarks.acorn

    val chapter = pilot.chapter.copy(
        revision = 3,
        objectives = pilot.chapter.objectives + listOf(
            square("verify-margin", "A note in the margin",
                "A follow-up assignment lists the check square 2438. Tap that square to open the verification record.",
                "2438", "The check square is recorded. The southern route needs a second look."),
            square("verify-south-start", "Revisit the southern route",
                "From Mushroom Nook count two squares east and one south. Tap the resulting square.",
                "2737", "The southern checkpoint is recorded."),
            square("verify-south-return", "Link the next checkpoint",
                "From the recorded checkpoint at 2737, count one square north. Tap the next checkpoint.",
                "2738", "The southern pair is verified."),
            ExpeditionObjective("verify-marker-b", ExpeditionVerb.READ_MARKER,
                "Read the remaining light", "Enter the four-digit square containing the active golden survey marker B.",
                markerB.cell, markerId = markerB.id, discovery = "The remaining light is recorded at 2742.", map = map),
            ExpeditionObjective("verify-marker-b-landmark", ExpeditionVerb.IDENTIFY_LANDMARK,
                "Check the neighboring landmark",
                "From the recorded light at 2742, count one square west and one south. Which landmark occupies that square?",
                acorn.cell, landmarkId = acorn.id, discovery = "Acorn Nook confirms the northern check.", map = map),
            square("verify-detour", "Mark a reference square",
                "Find Buttercup Glade, then count two squares west. Tap the result.",
                "2640", "A central reference square is added to the verification record."),
            square("verify-west-start", "Start the western line",
                "The earlier western light D was recorded at 2541. Tap the square one north of it.",
                "2542", "Northern end of the western line recorded."),
            square("verify-west-corner", "Mark the corner",
                "From 2542, count one square west. Tap the result.",
                "2442", "The corner of the survey line is recorded."),
            square("verify-west-leg", "Continue south",
                "From 2442, count one square south. Tap the next survey square.",
                "2441", "The first southward checkpoint is recorded."),
            square("verify-west-end", "Close the western line",
                "From 2441, count two squares south. Tap the final checkpoint.",
                "2439", "The western survey line is verified."),
            square("verify-east-approach", "Check the eastern approach",
                "Find the Old Waystone. Tap the square directly south of its square.",
                "2940", "The eastern approach is recorded."),
            square("verify-central-link", "Link the survey records",
                "From the eastern checkpoint at 2940, count two squares west and one south. Tap the result.",
                "2739", "The follow-up verification record is ready for review.")
        )
    )

    val plan = ExpeditionMissionPlan(chapter, pilot.missions + listOf(
        ExpeditionMission("verification-assignment", "A New Assignment",
            "The recovered journal is useful again. A follow-up request asks you to check the survey's reference squares.",
            "The verification record is open. Begin with the southern checkpoints.",
            MissionDifficulty.EASY, MissionLength.SHORT, listOf("verify-margin")),
        ExpeditionMission("southern-cross-check", "The Southern Cross-check",
            "Return to Mushroom Nook and establish two connected checkpoints south of the original survey.",
            "The southern checkpoints are verified and ready for the next survey entry.",
            MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("verify-south-start", "verify-south-return")),
        ExpeditionMission("unrecorded-light", "The Unrecorded Light",
            "One survey light remains outside the earlier journal record. Read it and compare its position with a nearby landmark.",
            "The additional light and Acorn Nook agree with the recorded map.",
            MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("verify-marker-b", "verify-marker-b-landmark")),
        ExpeditionMission("explorer-detour", "An Explorer's Detour",
            "Take a short break from the survey lines to mark a central reference square relative to Buttercup Glade.",
            "The central reference is recorded.",
            MissionDifficulty.EASY, MissionLength.SHORT, listOf("verify-detour")),
        ExpeditionMission("western-line", "The Western Survey Line",
            "Trace a four-checkpoint line using the earlier western survey light as your starting reference.",
            "The western line is checked. The survey record now contains a continuous sequence of reference points.",
            MissionDifficulty.CHALLENGING, MissionLength.EXTENDED,
            listOf("verify-west-start", "verify-west-corner", "verify-west-leg", "verify-west-end")),
        ExpeditionMission("east-central-link", "Linking the Records",
            "Check a square near the Old Waystone and link it to a central survey reference.",
            "The follow-up verification is ready for review. There is still more woodland to explore.",
            MissionDifficulty.MODERATE, MissionLength.STANDARD,
            listOf("verify-east-approach", "verify-central-link"))
    ))

    val expansion = ChapterExpansionPlan(pilot.chapter, chapter)
}
