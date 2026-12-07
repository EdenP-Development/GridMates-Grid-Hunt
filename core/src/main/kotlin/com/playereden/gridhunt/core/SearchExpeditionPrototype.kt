package com.playereden.gridhunt.core

/**
 * Isolated search-first experiment. Each mission owns a validated single-map
 * chapter so existing answer contracts remain intact. No public registry or
 * persistence changes. New landmark artwork and runtime map binding pending.
 */
object SearchExpeditionPrototype {
    private fun feature(id: String, name: String, ref: String, clue: String, glyph: String): WoodlandLandmark {
        val cell = GridReference.parse(ref)
        return WoodlandLandmark(id, name,
            WorldPoint(cell.westMeters + 500.0, cell.southMeters + 500.0), clue, glyph)
    }

    private val medium = ExplorationMap("woodland-search-medium", 1, "Woodland Survey Grounds",
        WorldBounds(22000.0, 35000.0, 32000.0, 45000.0),
        WoodlandLandmarks.all + listOf(
            feature("forked-oak", "Forked Oak", "2339", "A tree with two main trunks.", "Y"),
            feature("stone-arch", "Stone Arch", "3042", "An arch made of stone.", "∩"),
            feature("wooden-bridge", "Wooden Bridge", "2736", "A bridge with wooden planks.", "═"),
            feature("reed-pool", "Reed Pool", "3037", "A pool bordered by reeds.", "≈"),
            feature("survey-cabin", "Survey Cabin", "2343", "A small roofed cabin.", "⌂"),
            feature("fallen-log", "Fallen Log", "3140", "A fallen tree trunk.", "▬"),
            feature("fern-patch", "Fern Patch", "2635", "A cluster of fern leaves.", "❧"),
            feature("stone-cairn", "Stone Cairn", "2744", "A stack of small stones.", "▲")
        ))

    private val large = ExplorationMap("woodland-search-large", 1, "Outer Woodland",
        WorldBounds(21000.0, 34000.0, 33000.0, 46000.0),
        medium.landmarks + listOf(
            feature("lookout", "Lookout Tower", "2245", "A raised lookout platform.", "♜"),
            feature("trail-shelter", "Trail Shelter", "3144", "An open-sided shelter.", "△"),
            feature("round-pond", "Round Pond", "2136", "A round pool of water.", "○"),
            feature("split-boulder", "Split Boulder", "3240", "A large rock split in two.", "◈"),
            feature("wildflower-bank", "Wildflower Bank", "2934", "A bank of wildflowers.", "✿"),
            feature("trail-gate", "Trail Gate", "2234", "A gate marking a trail entrance.", "Π"),
            feature("hollow-stump", "Hollow Stump", "3245", "A stump with a hollow center.", "◎"),
            feature("water-wheel", "Water Wheel", "2142", "A wheel beside water.", "☸")
        ))

    private fun locate(map: ExplorationMap, id: String, targetId: String, prompt: String): ExpeditionObjective {
        val target = requireNotNull(map.landmark(targetId))
        return ExpeditionObjective(id, ExpeditionVerb.LOCATE_LANDMARK, target.name,
            prompt, target.cell, landmarkId = target.id,
            discovery = "${target.name} recorded in the field journal.", map = map)
    }

    private fun stage(id: String, name: String, story: String, map: ExplorationMap,
        difficulty: MissionDifficulty, length: MissionLength, objectives: List<ExpeditionObjective>): ExpeditionMissionPlan {
        val chapter = ExpeditionChapter("search-prototype-$id", 1, name, story, objectives, map)
        return ExpeditionMissionPlan(chapter, listOf(ExpeditionMission(id, name, story,
            "The search record is complete.", difficulty, length, objectives.map { it.id })))
    }

    val intro = stage("intro", "A Woodland Sketch", "Learn to find a recognizable feature before recording its grid reference.",
        ExplorationMaps.woodland, MissionDifficulty.EASY, MissionLength.SHORT, listOf(
            locate(ExplorationMaps.woodland, "intro-mushrooms", "mushroom-nook",
                "Find the pair of mushrooms beside the southern trail. Enter its grid reference.")))

    val survey = stage("survey", "The Survey Grounds", "Find two distinct features in a wider woodland area.",
        medium, MissionDifficulty.MODERATE, MissionLength.STANDARD, listOf(
            locate(medium, "survey-arch", "stone-arch", "Find the stone arch, not the stacked stones. Record its grid reference."),
            locate(medium, "survey-cabin", "survey-cabin", "Find the small roofed survey cabin. Record its grid reference.")))

    val milestone = stage("milestone", "The Outer Woodland Expedition", "Search the wider region for three field-journal entries.",
        large, MissionDifficulty.CHALLENGING, MissionLength.EXTENDED, listOf(
            locate(large, "outer-lookout", "lookout", "Find the raised lookout platform and record its grid reference."),
            locate(large, "outer-boulder", "split-boulder", "Find the rock split in two, rather than the stone arch or cairn. Record its reference."),
            locate(large, "outer-wheel", "water-wheel", "Find the water wheel. Record its grid reference.")))

    val recovery = stage("recovery", "A Quiet Stop", "Take a shorter search in the familiar survey grounds.",
        medium, MissionDifficulty.EASY, MissionLength.SHORT, listOf(
            locate(medium, "recovery-fern", "fern-patch", "Find the cluster of fern leaves. Record its grid reference.")))

    val stages = listOf(intro, survey, milestone, recovery)
}
