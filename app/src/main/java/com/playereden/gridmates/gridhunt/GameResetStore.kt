package com.playereden.gridmates.gridhunt

import android.content.Context
import com.playereden.gridhunt.core.*

internal enum class GameResetScope(val title: String, val explanation: String) {
    ADVENTURE("Reset Adventure", "Erase campaign discoveries and earned campaign unlocks. Keep other modes and settings."),
    HUNTS("Reset Quick & Custom Play", "Erase saved Quick and Custom hunts. Keep Adventure, Academy and settings."),
    PROGRESS("Reset all game progress", "Erase all gameplay progress and Academy qualifications. Keep personal settings."),
    FULL("Full reset", "Erase all gameplay progress and personal settings on this device.");

    fun confirms(typed: String): Boolean = this != FULL || typed == "RESET"
}

/** Explicit application-owned stores. Extend this registry when adding persistence. */
internal object GameResetStore {
    private val maps get() = listOf(ExplorationMaps.woodland, WhisperingCoastDraft.map,
        SearchExpeditionPrototype.survey.chapter.map, GrandExpedition.map).distinct()
    private val adventure get() = setOf(
        WoodlandExpedition.saveName, WoodlandSupplyExpedition.saveName, WoodlandReturnExpedition.saveName,
        CoastalBeaconExpedition.saveName, CoastalTideExpedition.saveName, CoastalLightExpedition.saveName,
        WoodlandFieldSurveyCandidate.run.saveName, WoodlandSupplySurveyCandidate.run.saveName,
        WoodlandReturnSurveyCandidate.run.saveName, CoastalBeaconSurveyCandidate.run.saveName,
        CoastalTideSurveyCandidate.run.saveName, CoastalLightSurveyCandidate.run.saveName,
        fullFieldNotesRun.saveName, GrandExpedition.saveName, "gridhunt_search_prototype_r1",
        "gridhunt_campaign_earned_v1", "gridhunt_campaign_earned_preview_v1",
        "gridhunt_world_selection_v1", "gridhunt_world_selection_preview_v1"
    )
    private val hunts get() = setOf("gridhunt_first_bearings_v1", "gridhunt_reverse_v1",
        "gridhunt_treasure_checklist_v1", WoodlandIdentifyMission.saveName, "gridhunt_custom_v1",
        "gridhunt_first_bearings_whispering-coast-01_r1_v1",
        "gridhunt_identify_whispering-coast-01_r1_v1") + maps.flatMap { map ->
        val suffix = "${map.id}_r${map.revision}"
        listOf("gridhunt_world_hunt_v1_$suffix", "gridhunt_reverse_${suffix}_v1",
            "gridhunt_treasure_checklist_${suffix}_v1") +
            QuickPlaySessions.modes.map { "gridhunt_quick_session_v1_${suffix}_$it" }
    }
    private val settings = setOf("gridhunt_visual_lab_v1", "gridhunt_ui_preferences", "gridhunt_music_v1")

    fun namespaces(scope: GameResetScope): Set<String> = when (scope) {
        GameResetScope.ADVENTURE -> adventure
        GameResetScope.HUNTS -> hunts
        GameResetScope.PROGRESS -> adventure + hunts + ExplorerAcademy.saveName
        GameResetScope.FULL -> adventure + hunts + ExplorerAcademy.saveName + settings
    }

    /** Report partial persistence failure explicitly; never claim an atomic multi-file transaction. */
    fun reset(context: Context, scope: GameResetScope, typed: String): Boolean {
        if (!scope.confirms(typed)) return false
        var success = true
        for (name in namespaces(scope)) {
            val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            if (prefs.all.isNotEmpty() && !prefs.edit().clear().commit()) success = false
        }
        return success
    }
}
