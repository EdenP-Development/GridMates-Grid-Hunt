package com.playereden.gridhunt.core

/**
 * Narrative pilot for existing revision-two objectives. Not registered as
 * public campaign content. The six missions are a first authoring sample,
 * not the completed 24-mission chapter.
 */
object WoodlandFieldMissionPilot {
    val plan = ExpeditionMissionPlan(
        WoodlandFieldSurveyCandidate.chapter,
        listOf(
            ExpeditionMission(
                "recover-first-page", "A Journal in Pieces",
                "A woodland explorer has misplaced four pages of a field journal. Start with the address on its cover.",
                "The first page is safe. Its description of a golden light gives you a new lead.",
                MissionDifficulty.EASY, MissionLength.SHORT,
                listOf("locate-trailhead")
            ),
            ExpeditionMission(
                "follow-journal-sketch", "The Light and the Sketch",
                "Follow the recovered page's description, then use the mushroom sketch to locate another missing page.",
                "Three pages are recovered. The remaining page has a recorded grid address.",
                MissionDifficulty.EASY, MissionLength.STANDARD,
                listOf("read-glow-a", "find-mushrooms")
            ),
            ExpeditionMission(
                "recover-last-page", "The Waystone's Secret",
                "The third page contains an address. Identify the landmark at that location to recover the last page.",
                "The journal is whole again. Its recovered notes provide a starting point for a woodland survey.",
                MissionDifficulty.MODERATE, MissionLength.SHORT,
                listOf("identify-waystone")
            ),
            ExpeditionMission(
                "eastern-survey", "The Southern Baseline",
                "Begin the survey appendix near Mushroom Nook. Establish a baseline and compare the eastern survey light with a known clearing.",
                "The southern baseline and eastern column are confirmed. The survey can now extend into the woodland interior.",
                MissionDifficulty.MODERATE, MissionLength.EXTENDED,
                listOf("survey-south-baseline", "survey-glow-c", "survey-identify-flowers")
            ),
            ExpeditionMission(
                "northern-survey", "Across the Woodland",
                "Cross-check the middle of the map, record Acorn Nook and establish the western survey light.",
                "The middle and northern landmarks are recorded. One final survey line remains.",
                MissionDifficulty.CHALLENGING, MissionLength.EXTENDED,
                listOf("survey-west-offset", "survey-locate-acorn", "survey-glow-d")
            ),
            ExpeditionMission(
                "finish-survey", "The Completed Field Journal",
                "Use the western survey marker to complete the final line, then record the last northern light.",
                "The recovered field journal now has a completed survey appendix. Your discoveries are ready for the next expedition.",
                MissionDifficulty.MODERATE, MissionLength.STANDARD,
                listOf("survey-east-offset", "survey-glow-e")
            )
        )
    )
}
