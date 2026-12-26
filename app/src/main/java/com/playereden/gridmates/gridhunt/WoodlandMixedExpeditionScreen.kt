package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import kotlin.math.roundToInt
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.gridhunt.core.CoastalExpeditionPreview
import com.playereden.gridhunt.core.ExplorationMaps
import com.playereden.gridhunt.core.SurveyMarkerCatalog
import com.playereden.gridhunt.core.TrailChapterCatalog
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.playereden.gridhunt.core.PublishedWorlds
import com.playereden.gridhunt.core.ExpeditionObjective
import com.playereden.gridhunt.core.HuntCue
import com.playereden.gridhunt.core.ExpeditionVerb
import com.playereden.gridhunt.core.GridReference
import com.playereden.gridhunt.core.MapCamera
import com.playereden.gridhunt.core.PixelPoint
import com.playereden.gridhunt.core.ReverseTraining
import com.playereden.gridhunt.core.WoodlandExpedition
import com.playereden.gridhunt.core.WoodlandFieldSurveyCandidate
import com.playereden.gridhunt.core.WoodlandSupplySurveyCandidate
import com.playereden.gridhunt.core.WoodlandReturnSurveyCandidate
import com.playereden.gridhunt.core.CoastalBeaconSurveyCandidate
import com.playereden.gridhunt.core.CoastalTideSurveyCandidate
import com.playereden.gridhunt.core.CoastalLightSurveyCandidate
import com.playereden.gridhunt.core.WoodlandSupplyExpedition
import com.playereden.gridhunt.core.WoodlandReturnExpedition
import com.playereden.gridhunt.core.ExpeditionPlaythrough
import com.playereden.gridhunt.core.ExpeditionMissionPlan
import com.playereden.gridhunt.core.GrandExpedition
import com.playereden.gridhunt.core.UnifiedAdventureCandidate
import com.playereden.gridhunt.core.GridCell
import com.playereden.gridhunt.core.WoodlandFieldMissionPilot
import com.playereden.gridhunt.core.WoodlandFieldMissionComplete
import com.playereden.gridhunt.core.WoodlandIdentifyMission
import com.playereden.gridhunt.core.WoodlandLandmarks
import com.playereden.gridhunt.core.WoodlandTrainingMap
import com.playereden.gridhunt.core.WorldPoint

/**
 * GH-V13: first mixed-verb story chapter, one native Android screen, one map.
 * The stage's authored ID/answer is validated by pure Kotlin core, never
 * derived from where the icon happens to be painted.
 *
 * Dedicated save space: replaying the expedition NEVER resets existing
 * Trail Treasures, Golden Spots, Treasure Checklist or Identify progress.
 */
@Composable
internal fun WoodlandMixedExpeditionScreen(
    onHome: () -> Unit,
    mapLook: MapLook,
    onLook: (MapLook) -> Unit,
    hapticsEnabled: Boolean,
    chapterTwo: Boolean = false,
    onNextChapter: (() -> Unit)? = null,
    chapterThree: Boolean = false,
    coastalPreview: ExpeditionPlaythrough? = null,
    onCue: (HuntCue) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val mission = remember(chapterTwo, chapterThree, coastalPreview) {
        if (coastalPreview != null) coastalPreview
        else if (chapterThree) WoodlandReturnExpedition.run
        else if (chapterTwo) WoodlandSupplyExpedition.run
        else ExpeditionPlaythrough(WoodlandExpedition.chapter, WoodlandExpedition.saveName)
    }
    val coastalNumber = coastalPreview?.let { requireNotNull(CoastalExpeditionPreview.numberOf(it)) }
    val chapterNumber = coastalNumber ?: if (chapterThree) 3 else if (chapterTwo) 2 else 1
    key(mission.chapter.id, mission.chapter.revision) {
        MapExpeditionContent(mission, chapterNumber, onHome, mapLook, onLook, hapticsEnabled, onNextChapter, onCue)
    }
}

/** Internal preview only. Never exposed from the published navigation or ledger. */
@Composable
internal fun ExpandedFieldSurveyPreview(onExit: () -> Unit) =
    ExpandedWoodlandPreview(1, onExit)

@Composable
internal fun ExpandedSupplySurveyPreview(onExit: () -> Unit) =
    ExpandedWoodlandPreview(2, onExit)

@Composable
internal fun ExpandedReturnSurveyPreview(onExit: () -> Unit) =
    ExpandedWoodlandPreview(3, onExit)

/** Exact internal candidate allowlist; no arbitrary run or live navigation entry. */
@Composable
private fun ExpandedWoodlandPreview(chapterNumber: Int, onExit: () -> Unit) {
    val mission = when (chapterNumber) {
        1 -> WoodlandFieldSurveyCandidate.run
        2 -> WoodlandSupplySurveyCandidate.run
        3 -> WoodlandReturnSurveyCandidate.run
        else -> error("Unsupported expanded chapter")
    }
    key(mission.chapter.id, mission.chapter.revision) {
        MapExpeditionContent(mission, chapterNumber, onExit, MapLook.FIELD_GUIDE, {}, false, null)
    }
}

/** Separate full-chapter QA slot; preserves the earlier 12-objective pilot. */
internal val fullFieldNotesRun by lazy {
    ExpeditionPlaythrough(WoodlandFieldMissionComplete.chapter, "gridhunt_candidate_field_missions_r5")
}

@Composable
internal fun FullFieldNotesPreview(onExit: () -> Unit) {
    key(fullFieldNotesRun.chapter.id, fullFieldNotesRun.chapter.revision) {
        MapExpeditionContent(fullFieldNotesRun, 1, onExit, MapLook.FIELD_GUIDE, {}, false, null)
    }
}

/** Internal coastal revision-two preview, not a published navigation destination. */
@Composable
internal fun ExpandedBeaconSurveyPreview(onExit: () -> Unit) =
    ExpandedCoastalSurveyPreview(1, onExit)

@Composable
internal fun ExpandedTideSurveyPreview(onExit: () -> Unit) =
    ExpandedCoastalSurveyPreview(2, onExit)

@Composable
internal fun ExpandedLightSurveyPreview(onExit: () -> Unit) =
    ExpandedCoastalSurveyPreview(3, onExit)

@Composable
private fun ExpandedCoastalSurveyPreview(chapterNumber: Int, onExit: () -> Unit) {
    val mission = when (chapterNumber) {
        1 -> CoastalBeaconSurveyCandidate.run
        2 -> CoastalTideSurveyCandidate.run
        3 -> CoastalLightSurveyCandidate.run
        else -> error("Unsupported expanded coastal chapter")
    }
    key(mission.chapter.id, mission.chapter.revision) {
        MapExpeditionContent(mission, chapterNumber, onExit, MapLook.FIELD_GUIDE, {}, false, null)
    }
}

@Composable
internal fun GrandExpeditionPreview(onExit: () -> Unit, hapticsEnabled: Boolean = false, onCue: (HuntCue) -> Unit = {}) {
    key(GrandExpedition.chapter.id, GrandExpedition.chapter.revision) {
        MapExpeditionContent(GrandExpedition.run, 1, onExit, MapLook.FIELD_GUIDE, {}, hapticsEnabled, null, onCue)
    }
}

@Composable
internal fun UnifiedMissionPreview(entry: UnifiedAdventureCandidate.Entry, progress: UnifiedAdventureStore.Progress,
    onExit: () -> Unit, onSubmit: (UnifiedAdventureStore.Progress, String) -> UnifiedAdventureStore.Progress?,
    hapticsEnabled: Boolean, onCue: (HuntCue) -> Unit) {
    val run = remember(entry.id) { ExpeditionPlaythrough(entry.source.copy(
        name = entry.mission.title, story = entry.mission.briefing, objectives = entry.objectives),
        UnifiedAdventureStore.namespace) }
    // Reconstruct history from the exact ordered, completed mission prefix.
    // A map revision (or a different map) must not lend answers to this map.
    val completed = UnifiedAdventureCandidate.missions.take(progress.completed.size)
    val earlierMissions = if (completed.map { it.id } == progress.completed &&
        UnifiedAdventureCandidate.missions.getOrNull(completed.size)?.id == entry.id) {
        completed.filter { it.source.map == entry.source.map }
    } else emptyList()
    MapExpeditionContent(run, 1, onExit, MapLook.FIELD_GUIDE, {}, hapticsEnabled, null, onCue,
        unifiedProgress = progress, unifiedSubmit = onSubmit, earlierMissions = earlierMissions)
}

@Composable
private fun MapExpeditionContent(mission: ExpeditionPlaythrough, chapterNumber: Int, onHome: () -> Unit,
    mapLook: MapLook, onLook: (MapLook) -> Unit, hapticsEnabled: Boolean, onNextChapter: (() -> Unit)?, onCue: (HuntCue) -> Unit = {},
    unifiedProgress: UnifiedAdventureStore.Progress? = null,
    unifiedSubmit: ((UnifiedAdventureStore.Progress, String) -> UnifiedAdventureStore.Progress?)? = null,
    earlierMissions: List<UnifiedAdventureCandidate.Entry> = emptyList()) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val map = mission.chapter.map
    val woodland = map == ExplorationMaps.woodland
    val chapterTwo = chapterNumber == 2
    val chapterThree = chapterNumber == 3
    val grand = mission === GrandExpedition.run
    val searchMap = isExpandedSearchMap(map)
    val unified = unifiedProgress != null
    val expandedPreview = unified || grand || mission === fullFieldNotesRun || mission === WoodlandFieldSurveyCandidate.run ||
        mission === WoodlandSupplySurveyCandidate.run ||
        mission === WoodlandReturnSurveyCandidate.run ||
        mission === CoastalBeaconSurveyCandidate.run ||
        mission === CoastalTideSurveyCandidate.run ||
        mission === CoastalLightSurveyCandidate.run
    val clueChapter = !woodland || chapterTwo || chapterThree || expandedPreview
    val scene = when {
        searchMap -> searchPrototypeScene(map)
        woodland -> publishedMapScene(map,mapLook)
        else -> coastalTerrainDraftScene(map,mapLook)
    }
    val prefs = remember(context, mission.saveName) {
        context.getSharedPreferences(mission.saveName, Context.MODE_PRIVATE)
    }
    var step by androidx.compose.runtime.saveable.rememberSaveable(mission.chapter.id) {
        mutableStateOf(unifiedProgress?.step ?: mission.restoreStep(prefs.savedInt("step", 0)))
    }
    var selectedCell by rememberSaveable(mission.chapter.id) {
        mutableStateOf(prefs.savedString("selected_cell", null)?.takeIf {
            runCatching { GridReference.parse(it) in map.cells }.getOrDefault(false)
        })
    }
    var enteredCode by rememberSaveable(mission.chapter.id) {
        mutableStateOf((prefs.savedString("entered_code", "") ?: "")
            .filter { it in '0'..'9' }.take(4))
    }
    var chosenLandmark by rememberSaveable(mission.chapter.id) {
        mutableStateOf(prefs.savedString("chosen_landmark", null)?.takeIf { id ->
            map.landmark(id) != null
        })
    }
    var showGuide by rememberSaveable(mission.chapter.id) { mutableStateOf(false) }
    var showJournal by rememberSaveable(mission.chapter.id) { mutableStateOf(false) }
    var discoveryEarned by rememberSaveable(mission.chapter.id) { mutableStateOf(false) }
    var retryFeedback by rememberSaveable(mission.chapter.id) { mutableStateOf(false) }
    var feedback by rememberSaveable(mission.chapter.id) {
        mutableStateOf(mission.chapter.objectives.getOrNull(step - 1)?.discovery
            ?.takeIf { it.isNotBlank() } ?: if (!woodland) mission.chapter.story
            else if (chapterThree) "Record the route back to the trailhead."
            else if (chapterTwo)
            "Follow the journal notes to trace the missing supplies."
            else "Follow the next clue to recover the missing field notes.")
    }
    val completion = remember(context, woodland, expandedPreview) {
        if (expandedPreview) null else CampaignCompletionStore(context, if (woodland) PublishedWorlds.selection else CoastalExpeditionPreview.selection, !woodland)
    }
    val scope = rememberCoroutineScope()
    var replayPending by remember { mutableStateOf(false) }
    var replaySaveError by remember { mutableStateOf(false) }
    val active = mission.objectiveAt(step)
    val finished = mission.finished(step)
    // Pilot uses existing candidate progress; no separate mission save or public route.
    val missionPlan = when {
        grand -> GrandExpedition.plan
        mission === fullFieldNotesRun -> WoodlandFieldMissionComplete.plan
        mission === WoodlandFieldSurveyCandidate.run -> WoodlandFieldMissionPilot.plan
        else -> null
    }
    var missionNotice by rememberSaveable(mission.chapter.id) { mutableStateOf<String?>(null) }
    var showMissionBriefing by rememberSaveable(mission.chapter.id) { mutableStateOf(false) }
    val activeMission = missionPlan?.activeMission(step)
    LaunchedEffect(mission.chapter.id, step, selectedCell, enteredCode, chosenLandmark) {
        if (!unified) prefs.edit()
            .putInt("step", step)
            .putString("selected_cell", selectedCell)
            .putString("entered_code", enteredCode)
            .putString("chosen_landmark", chosenLandmark)
            .apply()
    }

    val bounds = map.bounds
    var viewport by remember(mission.chapter.id) { mutableStateOf(IntSize.Zero) }
    var camera by remember(mission.chapter.id) { mutableStateOf<MapCamera?>(null) }
    var centerE by rememberSaveable(mission.chapter.id) { mutableStateOf(bounds.center.easting) }
    var centerN by rememberSaveable(mission.chapter.id) { mutableStateOf(bounds.center.northing) }
    var zoom by rememberSaveable(mission.chapter.id) { mutableStateOf(1.0) }

    fun setCamera(next: MapCamera) {
        camera = next
        centerE = next.center.easting
        centerN = next.center.northing
        if (viewport.width > 80 && viewport.height > 80) {
            zoom = next.pixelsPerMeter /
                MapCamera.fit(bounds, viewport.width.toDouble(), viewport.height.toDouble())
                    .pixelsPerMeter
        }
    }
    fun fit() {
        if (viewport.width > 80 && viewport.height > 80) {
            setCamera(MapCamera.fit(bounds, viewport.width.toDouble(), viewport.height.toDouble()))
        }
    }
    fun zoomBy(factor: Double) {
        if (viewport.width > 80 && viewport.height > 80) {
            camera?.transform(
                bounds, viewport.width.toDouble(), viewport.height.toDouble(),
                PixelPoint(viewport.width / 2.0, viewport.height / 2.0),
                PixelPoint(0.0, 0.0), factor
            )?.let(::setCamera)
        }
    }
    val onViewport: (IntSize) -> Unit = { size ->
        if (size != viewport) {
            viewport = size
            if (size.width > 80 && size.height > 80) {
                val fitted = MapCamera.fit(bounds, size.width.toDouble(), size.height.toDouble())
                // Store the constrained camera as well as rendering it. A resize
                // must not retain an obsolete center for the next recreation.
                setCamera(MapCamera(WorldPoint(centerE, centerN), fitted.pixelsPerMeter * zoom)
                    .transform(
                        bounds, size.width.toDouble(), size.height.toDouble(),
                        PixelPoint(size.width / 2.0, size.height / 2.0),
                        PixelPoint(0.0, 0.0), 1.0
                    ))
            }
        }
    }
    fun moveSelection(dx: Int, dy: Int) {
        val base = selectedCell?.let {
            runCatching { GridReference.parse(it) }.getOrNull()
        }
        val next = if (searchMap) {
            val minE = map.cells.minOf { it.eastIndex }
            val maxE = map.cells.maxOf { it.eastIndex }
            val minN = map.cells.minOf { it.northIndex }
            val maxN = map.cells.maxOf { it.northIndex }
            val origin = base?.takeIf { it in map.cells } ?: GridCell((minE + maxE) / 2, (minN + maxN + 1) / 2)
            GridCell((origin.eastIndex + dx).coerceIn(minE,maxE),
                (origin.northIndex + dy).coerceIn(minN,maxN)).reference
        } else requireNotNull(TrailChapterCatalog.forAuthoredMap(map)).moveSelection(base,dx,dy).reference
        if (selectedCell != next) onCue(HuntCue.SELECT)
        selectedCell = next
    }
    val check: () -> Unit = checkAction@{
        val current = active
        if (current != null) {
            val next = when (current.verb) {
                ExpeditionVerb.FIND_SQUARE -> mission.acceptGrid(step, selectedCell)
                ExpeditionVerb.READ_MARKER, ExpeditionVerb.LOCATE_LANDMARK ->
                    mission.acceptGrid(step, enteredCode)
                ExpeditionVerb.IDENTIFY_LANDMARK ->
                    mission.acceptLandmark(step, chosenLandmark)
            }
            if (next > step) {
                if (unified) {
                    val answer = when (current.verb) {
                        ExpeditionVerb.FIND_SQUARE -> selectedCell
                        ExpeditionVerb.IDENTIFY_LANDMARK -> chosenLandmark
                        else -> enteredCode
                    }
                    if (answer == null || unifiedSubmit?.invoke(requireNotNull(unifiedProgress), answer) == null) {
                        retryFeedback = true
                        feedback = "Progress could not be saved. Please try again."
                        return@checkAction
                    }
                }
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                // Persist the earned objective before navigating away or
                // recomposing. A sudden Home tap cannot lose the unlock.
                if (!unified) prefs.edit().putInt("step", next)
                    .remove("selected_cell").remove("entered_code")
                    .remove("chosen_landmark").apply()
                if (missionPlan != null && missionPlan.completedMissions(next) > missionPlan.completedMissions(step)) {
                    missionNotice = missionPlan.activeMission(step)?.id
                }
                step = next
                selectedCell = null
                enteredCode = ""
                chosenLandmark = null
                discoveryEarned = true
                retryFeedback = false
                onCue(if (mission.finished(step)) HuntCue.COMPLETE else HuntCue.DISCOVERY)
                feedback = current.discovery.takeIf { it.isNotBlank() } ?: if (mission.finished(step)) {
                    if (!woodland) "Your coastal chapter is complete!"
                    else if (chapterThree) "Your woodland circuit is complete!"
                    else if (chapterTwo) "The last stop has been found! The supplies trail is complete."
                    else "Every missing page recovered. Your woodland chapter is complete!"
                } else if (clueChapter) "A new trail note found! Follow the next clue."
                else "A page found! The next clue asks for something different."
            } else {
                discoveryEarned = false
                retryFeedback = true
                feedback = when (current.verb) {
                    ExpeditionVerb.FIND_SQUARE ->
                        "Try reading the first two digits along the bottom, then the last two up the side. Pick the square above-right."
                    ExpeditionVerb.READ_MARKER ->
                        "Find the square containing the marker. Read its left edge, then its bottom edge."
                    ExpeditionVerb.LOCATE_LANDMARK ->
                        "Check that the drawing matches, then read its square’s left and bottom edges."
                    ExpeditionVerb.IDENTIFY_LANDMARK ->
                        "Check the clue’s square again. Match the symbol inside it to one of the pictures."
                }
            }
        }
    }
    val replay: () -> Unit = replayAction@{
        if (unified || replayPending) return@replayAction
        replayPending = true
        scope.launch {
            try {
                val recorded = withContext(Dispatchers.IO) {
                    if (expandedPreview) true else requireNotNull(completion).let {
                        it.captureCompleted() && mission.chapter.id in it.snapshot().earnedChapterIds
                    }
                }
                if (!recorded) {
                    replaySaveError = true
                    return@launch
                }
        prefs.edit().putInt("step", 0)
            .remove("selected_cell").remove("entered_code")
            .remove("chosen_landmark").apply()
        step = 0
        missionNotice = null
        showMissionBriefing = false
        discoveryEarned = false
        retryFeedback = false
        selectedCell = null
        enteredCode = ""
        chosenLandmark = null
        feedback = if (grand) "The Outer Woodland survey is ready to explore again."
            else if (expandedPreview && !woodland && chapterThree) "The coastal verification record is ready to explore again."
            else if (expandedPreview && !woodland && chapterTwo) "The tide route is ready to explore again."
            else if (expandedPreview && !woodland) "The coastal chart is ready to explore again."
            else if (expandedPreview && chapterThree) "The navigation circuit is ready to explore again."
            else if (expandedPreview && chapterTwo) "The supply route is ready to explore again."
            else if (expandedPreview) "The journal and survey are ready to explore again."
            else if (!woodland) "The coastal clues are ready to explore again."
            else if (chapterThree) "The return trail is ready to explore again."
            else if (chapterTwo) "The supply clues are ready to trace again."
            else "All four notes have been hidden again. Enjoy the hunt!"
        fit()
            } finally {
                replayPending = false
            }
        }
    }
    if (replaySaveError) {
        AlertDialog(
            onDismissRequest = { replaySaveError = false },
            title = { Text("Progress protected") },
            text = { Text("Your completed chapter could not be recorded permanently. Replay has not started. Please try again.") },
            confirmButton = { TextButton(onClick = { replaySaveError = false }) { Text("OK") } }
        )
    }
    val onMapSelect: (String) -> Unit = { reference ->
        if (active?.verb == ExpeditionVerb.FIND_SQUARE) {
            if (selectedCell != reference) onCue(HuntCue.SELECT)
            selectedCell = reference
        }
    }
    val marker = if (active?.verb == ExpeditionVerb.READ_MARKER) {
        SurveyMarkerCatalog.forAuthoredMap(map)?.find(active.markerId ?: "")?.point
    } else null

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Paper)
            .statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        val wide = maxWidth > maxHeight && maxWidth >= 600.dp
        val sideWidth = (maxWidth * 0.45f).coerceAtMost(365.dp)
        val selected = if (active?.verb == ExpeditionVerb.FIND_SQUARE) {
            selectedCell?.let { runCatching { GridReference.parse(it) }.getOrNull() }
        } else null
        if (wide) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    MixedMapZoomStatus(zoom)
                    HuntMapPanel(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        bounds = bounds, camera = camera,
                        selectedCell = selected, completed = mission.solvedCells(step),
                        viewport = viewport, onViewport = onViewport, onCamera = ::setCamera,
                        onSelect = onMapSelect, markerPoint = marker,
                        enableSelect = active?.verb == ExpeditionVerb.FIND_SQUARE,
                        mapLook = mapLook, onLook = onLook, scene = scene, map = map,
                        showCompassOverlay = false
                    )
                }
                Column(
                    Modifier.width(sideWidth).fillMaxHeight()
                        .journalScroll(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    MixedExpeditionHeader(mission.chapter.name, clueChapter, step, mission.size,
                        onHome, onGuide = { showGuide = true }, onJournal = { showJournal = true })
                    if (missionPlan != null) MissionPilotHeader(missionPlan, step) { showMissionBriefing = true }
                    if (finished) MixedExpeditionFinish(chapterNumber, mission.size, onHome, replay, woodland = woodland, chapterName = mission.chapter.name, grand = grand,
                        onJournal = { showJournal = true }, onNextChapter = onNextChapter)
                    else if (active != null) {
                        MixedExpeditionPrompt(active, clueChapter, step + 1, mission.size)
                        MixedExpeditionControls(
                            active, mapLook, selectedCell, enteredCode, chosenLandmark,
                            feedback, discoveryEarned, retryFeedback, onSelected = { selectedCell = it },
                            onCode = { enteredCode = it }, onChoose = { chosenLandmark = it },
                            onMove = ::moveSelection, onZoom = ::zoomBy,
                            onFit = ::fit, onCheck = check
                        )
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MixedExpeditionHeader(mission.chapter.name, clueChapter, step, mission.size, onHome,
                    onGuide = { showGuide = true }, onJournal = { showJournal = true })
                if (missionPlan != null) MissionPilotHeader(missionPlan, step) { showMissionBriefing = true }
                if (active != null) MixedExpeditionPrompt(active, clueChapter, step + 1, mission.size)
                Column(Modifier.fillMaxWidth().weight(1f)) {
                    MixedMapZoomStatus(zoom)
                    HuntMapPanel(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        bounds = bounds, camera = camera,
                        selectedCell = selected, completed = mission.solvedCells(step),
                        viewport = viewport, onViewport = onViewport, onCamera = ::setCamera,
                        onSelect = onMapSelect, markerPoint = marker,
                        enableSelect = active?.verb == ExpeditionVerb.FIND_SQUARE,
                        mapLook = mapLook, onLook = onLook, scene = scene, map = map,
                        showCompassOverlay = false
                    )
                }
                if (finished) MixedExpeditionFinish(chapterNumber, mission.size, onHome, replay, woodland = woodland, chapterName = mission.chapter.name, grand = grand,
                        onJournal = { showJournal = true }, onNextChapter = onNextChapter)
                else if (active != null) {
                    MixedExpeditionControls(
                        active, mapLook, selectedCell, enteredCode, chosenLandmark,
                        feedback, discoveryEarned, retryFeedback, onSelected = { selectedCell = it },
                        onCode = { enteredCode = it }, onChoose = { chosenLandmark = it },
                        onMove = ::moveSelection, onZoom = ::zoomBy,
                        onFit = ::fit, onCheck = check
                    )
                }
            }
        }
    }
    if (missionPlan != null && showMissionBriefing) {
        AlertDialog(onDismissRequest = { showMissionBriefing = false },
            containerColor = Color(0xFFFFFBF1), titleContentColor = Ink, textContentColor = Ink,
            title = { Text(activeMission?.title ?: "Chapter complete") },
            text = { Text(activeMission?.briefing ?: missionPlan.missions.last().conclusion) },
            confirmButton = { TextButton(onClick = { showMissionBriefing = false }) { Text("Got it") } })
    }
    // Completion recap does not change the durable objective step.
    val completedMission = missionPlan?.missions?.find { it.id == missionNotice }
    if (completedMission != null) {
        AlertDialog(onDismissRequest = { missionNotice = null },
            containerColor = Color(0xFFFFFBF1), titleContentColor = Ink, textContentColor = Ink,
            title = { Text("Mission complete", modifier = Modifier.testTag("missionPilotComplete")) },
            text = { Text(completedMission.title + "\n\n" + completedMission.conclusion) },
            confirmButton = { TextButton(onClick = { missionNotice = null }, modifier = Modifier.testTag("missionPilotContinue")) { Text("Continue") } })
    }
    if (showJournal) {
        ExpeditionJournalDialog(mission, step, chapterNumber,
            earlierMissions = earlierMissions, includeEarnedLocation = unified) { showJournal = false }
    }
    if (showGuide) {
        if (searchMap) AlertDialog(onDismissRequest = { showGuide = false },
            title = { Text("Outer Woodland map guide") },
            text = { Text("North is up. Read right, then up. Pinch or use the zoom tools to inspect features, drag to pan, and use See all for the overview. Match the illustrated landmarks or select the requested square.") },
            confirmButton = { TextButton(onClick = { showGuide = false }) { Text("Done") } })
        else if (woodland) WoodlandMapGuideDialog(mapLook = mapLook, onDismiss = { showGuide = false })
        else CoastalMapGuideDialog(mapLook, onDismiss = { showGuide = false })
    }
}

@Composable
private fun MixedMapZoomStatus(zoom: Double) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text("↑ N · North is up", color = Forest, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { contentDescription = "North is up" }.testTag("mapNorthCompass"))
        Text(if (zoom <= 1.001) "Overview" else "${(zoom * 100).roundToInt()}%",
            color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("mixedMapZoom"))
    }
}

@Composable
private fun MissionPilotHeader(plan: ExpeditionMissionPlan, step: Int, onBriefing: () -> Unit) {
    val complete = plan.completedMissions(step)
    val active = plan.activeMission(step)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("$complete / ${plan.missionCount} missions complete", color = Forest, fontSize = 12.sp,
                modifier = Modifier.testTag("missionPilotProgress"))
            Text(active?.title ?: "All missions complete", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.testTag("missionPilotTitle"))
        }
        TextButton(onClick = onBriefing, modifier = Modifier.heightIn(min = 48.dp).testTag("missionPilotBriefing")) {
            Text(if (active == null) "Summary" else "Briefing")
        }
    }
}

@Composable
private fun MixedExpeditionHeader(
    chapterName: String, chapterTwo: Boolean, step: Int, total: Int,
    onHome: () -> Unit, onGuide: () -> Unit, onJournal: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Text(chapterName, color = Ink,
            fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, maxLines = 2)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(if (total > 4) "$step of $total discoveries recorded"
             else if (chapterTwo) "$step of $total clues solved"
             else "$step of $total pages found", color = Forest, fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).testTag("mixedProgress"))
            TextButton(onClick = onJournal, modifier = Modifier.testTag("mixedJournal")) {
                Text("Journal", color = Forest, fontSize = 11.sp)
            }
            TextButton(onClick = onGuide, modifier = Modifier.testTag("mixedGuide")) {
                Text("Map Guide", color = Forest, fontSize = 11.sp)
            }
            TextButton(onClick = onHome, modifier = Modifier.testTag("mixedHome")) {
                Text("Back", color = Forest, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MixedExpeditionPrompt(
    objective: ExpeditionObjective, chapterTwo: Boolean, stage: Int, total: Int
) {
    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFFFF0CF)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text((if (total > 4) "DISCOVERY" else if (chapterTwo) "CLUE" else "PAGE") + " $stage OF $total · " + when (objective.verb) {
                ExpeditionVerb.FIND_SQUARE -> "FIND THE SQUARE"
                ExpeditionVerb.READ_MARKER -> "READ THE GOLDEN DOT"
                ExpeditionVerb.LOCATE_LANDMARK -> "FIND THE LANDMARK"
                ExpeditionVerb.IDENTIFY_LANDMARK -> "IDENTIFY THE OBJECT"
            }, color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(objective.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(objective.prompt, color = Ink, fontSize = 12.sp,
                modifier = Modifier.testTag("mixedPrompt"))
            Text(when (objective.verb) {
                ExpeditionVerb.FIND_SQUARE -> "Select a square · right, then up"
                ExpeditionVerb.READ_MARKER -> "Enter the marked square’s 4-digit code"
                ExpeditionVerb.LOCATE_LANDMARK -> "Enter the landmark’s 4-digit code"
                ExpeditionVerb.IDENTIFY_LANDMARK -> "Choose the matching landmark"
            }, color = Muted, fontSize = 11.sp, modifier = Modifier.testTag("mixedActionHelp"))
        }
    }
}

@Composable
private fun MixedExpeditionControls(
    active: ExpeditionObjective,
    mapLook: MapLook,
    selectedCell: String?,
    enteredCode: String,
    chosenLandmark: String?,
    feedback: String,
    discoveryEarned: Boolean,
    retryFeedback: Boolean,
    onSelected: (String?) -> Unit,
    onCode: (String) -> Unit,
    onChoose: (String) -> Unit,
    onMove: (Int, Int) -> Unit,
    onZoom: (Double) -> Unit,
    onFit: () -> Unit,
    onCheck: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val submitCode: () -> Unit = {
        if (enteredCode.length == 4) {
            focusManager.clearFocus()
            onCheck()
        }
    }
    val actionReady = when (active.verb) {
        ExpeditionVerb.FIND_SQUARE -> selectedCell != null
        ExpeditionVerb.READ_MARKER, ExpeditionVerb.LOCATE_LANDMARK ->
            enteredCode.length == 4
        ExpeditionVerb.IDENTIFY_LANDMARK -> chosenLandmark != null
    }
    when (active.verb) {
        ExpeditionVerb.FIND_SQUARE -> {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                listOf(
                    Triple("←", -1, 0), Triple("→", 1, 0),
                    Triple("↑", 0, 1), Triple("↓", 0, -1)
                ).forEach { (symbol, dx, dy) ->
                    OutlinedButton(
                        onClick = { onMove(dx, dy) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            .semantics { contentDescription = when (symbol) {
                                "←" -> "Expedition move west"
                                "→" -> "Expedition move east"
                                "↑" -> "Expedition move north"
                                else -> "Expedition move south"
                            } },
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(symbol, fontSize = 17.sp, color = Forest) }
                }
                OutlinedButton(
                    onClick = { onSelected(null) },
                    modifier = Modifier.weight(0.8f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("Clear", fontSize = 10.sp, color = Forest) }
            }
            Text("YOUR PICK  " + (selectedCell ?: "Tap a square"),
                fontSize = 11.sp, color = Forest, fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("mixedSquarePick"))
        }
        ExpeditionVerb.READ_MARKER, ExpeditionVerb.LOCATE_LANDMARK -> {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (active.verb == ExpeditionVerb.LOCATE_LANDMARK) {
                    if (active.map == ExplorationMaps.woodland) WoodlandLandmarkSwatch(active.landmarkId!!, mapLook, symbolSize = 48.dp)
                    else if (isExpandedSearchMap(active.map)) SearchPrototypeSwatch(requireNotNull(active.map.landmark(active.landmarkId!!)),48.dp)
                    else CoastalLandmarkSwatch(requireNotNull(active.map.landmark(active.landmarkId!!)),mapLook,48.dp)
                }
                OutlinedTextField(
                    value = enteredCode,
                    onValueChange = { input ->
                        onCode(input.filter { it in '0'..'9' }.take(4))
                    },
                    singleLine = true,
                    placeholder = { Text("Enter 4 digits") },
                    label = { Text("Grid square") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                    modifier = Modifier.weight(1f).testTag("mixedCodeInput"),
                    trailingIcon = {
                        if (enteredCode.isNotEmpty()) {
                            androidx.compose.material3.IconButton(
                                onClick = { onCode("") },
                                modifier = Modifier.testTag("mixedClearCode")
                                    .semantics { contentDescription = "Clear grid reference" }
                            ) { Text("×", color = Forest, fontSize = 22.sp) }
                        }
                    }
                )
            }
            Text("Easting first · Northing second · ${enteredCode.length}/4 digits",
                color = Muted, fontSize = 11.sp, modifier = Modifier.testTag("mixedCodeHelp"))
        }
        ExpeditionVerb.IDENTIFY_LANDMARK -> {
            // Keep all answers reachable without taking vertical space from the map.
            // The bounded strip scrolls horizontally, not the gameplay screen.
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .testTag("mixedLandmarkChoices"),
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                active.map.landmarks.forEach { landmark ->
                    OutlinedButton(
                        onClick = { onChoose(landmark.id) },
                        shape = JournalActionShape,
                        modifier = Modifier.width(132.dp).heightIn(min = 56.dp)
                            .testTag("mixedOption_${landmark.id}")
                            .semantics { selected = chosenLandmark == landmark.id },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (chosenLandmark == landmark.id)
                                Color(0xFFF8DCA0) else Color(0xFFFFFBF2)
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (active.map == ExplorationMaps.woodland) WoodlandLandmarkSwatch(landmark.id,mapLook,symbolSize=32.dp)
                            else if (isExpandedSearchMap(active.map)) SearchPrototypeSwatch(landmark,32.dp)
                            else CoastalLandmarkSwatch(landmark,mapLook,32.dp)
                            Text(landmark.name, fontSize = 11.sp, color = Ink,
                                modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            val chosenName = active.map.landmarks.firstOrNull { it.id == chosenLandmark }?.name
            Text(if (chosenName == null) "Swipe to browse ${active.map.landmarks.size} landmarks"
                else "Selected: $chosenName · Swipe to browse",
                color = if (chosenName == null) Muted else Forest, fontSize = 11.sp,
                modifier = Modifier.testTag("mixedLandmarkSelection"))
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = when {
            discoveryEarned -> Color(0xFFE0EBD4)
            retryFeedback -> Color(0xFFFFE8BF)
            else -> Color.Transparent
        }
    ) {
        Text(when {
            discoveryEarned -> "✓ $feedback"
            retryFeedback -> "Try again · $feedback"
            else -> feedback
        }, fontSize = 11.sp,
            color = when {
                discoveryEarned -> Forest
                retryFeedback -> Color(0xFF69451F)
                else -> Muted
            },
            fontWeight = if (discoveryEarned || retryFeedback) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                .testTag("mixedFeedback").semantics {
                    liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite
                })
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        HuntToolButton(ExplorerTool.ZOOM_IN, Modifier.weight(0.85f), { onZoom(1.6) })
        HuntToolButton(ExplorerTool.ZOOM_OUT, Modifier.weight(0.85f), { onZoom(1.0 / 1.6) })
        HuntToolButton(ExplorerTool.FIT, Modifier.weight(0.85f), onFit)
        Button(
            shape = JournalActionShape,
            onClick = { if (active.verb == ExpeditionVerb.READ_MARKER || active.verb == ExpeditionVerb.LOCATE_LANDMARK) submitCode() else onCheck() }, enabled = actionReady,
            modifier = Modifier.weight(1.6f).heightIn(min = 50.dp)
                .testTag("mixedCheck"),
            colors = ButtonDefaults.buttonColors(containerColor = Forest),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            Text("Check clue", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MixedExpeditionFinish(
    chapterNumber: Int, total: Int, onHome: () -> Unit, onReplay: () -> Unit,
    onJournal: () -> Unit, onNextChapter: (() -> Unit)?, woodland: Boolean, chapterName: String, grand: Boolean = false
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        PuzzleFinishCard(
            title = if (grand) "Outer Woodland survey complete!" else if (total > 4 && !woodland && chapterNumber == 3) "Coastal verification complete!" else if (total > 4 && !woodland && chapterNumber == 2) "Tide route complete!" else if (total > 4 && !woodland) "Coastal chart complete!" else if (total > 4 && woodland && chapterNumber == 3) "Navigation circuit complete!" else if (total > 4 && woodland && chapterNumber == 2) "Supply route complete!" else if (total > 4) "Field survey complete!" else if (!woodland) "$chapterName complete!" else when (chapterNumber) {
                3 -> "Your woodland circuit is complete!"
                2 -> "The supply trail is complete!"
                else -> "The field notes are together!"
            },
            description = if (grand) "All sixteen discoveries are recorded in your field journal." else if (total > 4 && !woodland && chapterNumber == 3) "The original survey and final chart checks are recorded in your journal." else if (total > 4 && !woodland && chapterNumber == 2) "The supply stop and coastal route checks are recorded in your journal." else if (total > 4 && !woodland) "The recovered chart and coastal survey entries are recorded in your journal." else if (total > 4 && woodland && chapterNumber == 3) "Both woodland circuits and the navigation checks are recorded in your journal." else if (total > 4 && woodland && chapterNumber == 2) "The last known stop and route checks are recorded in your journal." else if (total > 4) "The recovered journal and survey appendix are complete." else if (!woodland) "Every coastal discovery is recorded in your journal." else when (chapterNumber) {
                3 -> "You recorded the return route and reached the trailhead."
                2 -> "You traced the supplies to their last known stop."
                else -> "Every lost page has been recovered. Your field journal is whole."
            },
            discoveries = if (total > 4) "$total OF $total DISCOVERIES RECORDED" else if (!woodland || chapterNumber > 1) "$total OF $total CLUES SOLVED" else "$total OF $total PAGES RECOVERED",
            primaryLabel = if (onNextChapter != null) {
                if (!woodland) "Continue · " + (CoastalExpeditionPreview.nextName(chapterNumber) ?: "Next chapter")
                else if (chapterNumber == 1) "Continue · The Lost Supplies" else "Continue · The Return Trail"
            } else "Explore again",
            onPrimary = onNextChapter ?: onReplay,
            onHome = onHome,
            primaryTag = if (onNextChapter != null) "nextExpedition" else "finishContinue",
            returnLabel = "Back"
        )
        if (onNextChapter != null) {
            TextButton(onClick = onReplay,
                modifier = Modifier.fillMaxWidth().testTag("finishReplay")) {
                Text("Explore again", color = Forest)
            }
        }
        TextButton(onClick = onJournal,
            modifier = Modifier.fillMaxWidth().testTag("finishJournal")) {
            Text("Read completed journal", color = Forest)
        }
    }
}

/** Only earned entries and the active prompt are rendered; no future answers. */
@Composable
internal fun ExpeditionJournalDialog(
    mission: ExpeditionPlaythrough, step: Int, chapterNumber: Int,
    onDismiss: () -> Unit
) = ExpeditionJournalDialog(mission, step, chapterNumber, emptyList(), false, onDismiss)

@Composable
private fun ExpeditionJournalDialog(
    mission: ExpeditionPlaythrough, step: Int, chapterNumber: Int,
    earlierMissions: List<UnifiedAdventureCandidate.Entry>, includeEarnedLocation: Boolean,
    onDismiss: () -> Unit
) {
    val earned = mission.discoveries(step)
    val active = mission.objectiveAt(step)
    val woodland = mission.chapter.map == ExplorationMaps.woodland
    val expanded = mission.size > 4
    val unit = if (expanded) "Discovery" else if (!woodland || chapterNumber > 1) "Clue" else "Page"
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("expeditionJournal"),
        containerColor = Color(0xFFFFF0CF),
        title = { Text("Explorer's Journal", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().journalScroll(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = Color(0xFFE6D6AD), border = JournalPanelBorder,
                    shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Image(painterResource(R.drawable.gh_tool_notebook), contentDescription = null,
                            modifier = Modifier.size(52.dp))
                        Column(Modifier.weight(1f)) {
                            Text((mission.chapter.map.name.uppercase(java.util.Locale.ROOT)) + " · CHAPTER $chapterNumber",
                                color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(mission.chapter.name, color = Ink, fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp)
                        }
                    }
                }
                Text(mission.chapter.story, color = Ink, fontSize = 13.sp, lineHeight = 18.sp)
                Text(if (expanded) "${earned.size} of ${mission.size} discoveries recorded"
                    else if (!woodland || chapterNumber > 1) "${earned.size} of ${mission.size} clues solved"
                    else "${earned.size} of ${mission.size} pages found",
                    color = Forest, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("journalProgress"))
                Column(Modifier.fillMaxWidth().testTag("journalPageCollection"),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    (0 until mission.size).chunked(4).forEach { indices ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    indices.forEach { index ->
                        val recovered = index < earned.size
                        Surface(modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                            .semantics { contentDescription = "$unit ${index + 1}, " +
                                if (recovered) "recovered" else if (index == earned.size) "current objective" else "not yet recovered" },
                            shape = RoundedCornerShape(7.dp), border = JournalPanelBorder,
                            color = when {
                                recovered -> Color(0xFFDDE9CD)
                                index == earned.size -> Color(0xFFF8DCA0)
                                else -> Color(0xFFF9EBCB)
                            }) {
                            Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (recovered) "✓" else if (index == earned.size) "✦" else "◇",
                                    color = if (index == earned.size) Ink else Forest, fontWeight = FontWeight.Bold)
                                Text((index + 1).toString(), color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
                        }
                    }
                if (earned.isEmpty()) {
                    Text("Your discoveries will appear here as you explore.",
                        color = Muted, modifier = Modifier.testTag("journalEmpty"))
                }
                earned.forEachIndexed { index, objective ->
                    Surface(
                        color = Color(0xFFFFFBF2), shape = RoundedCornerShape(10.dp), border = JournalPanelBorder,
                        modifier = Modifier.fillMaxWidth().testTag("journalEntry_${objective.id}")
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text(if (mission === GrandExpedition.run) "RECOVERED · Discovery ${index + 1}" else if (expanded && index >= 4) "${if (!woodland) { when (chapterNumber) { 3 -> "VERIFICATION"; 2 -> "ROUTE"; else -> "CHART" } } else when (chapterNumber) { 3 -> "NAVIGATION"; 2 -> "ROUTE"; else -> "SURVEY" }} · ENTRY ${index - 3}" else "RECOVERED · $unit ${index + 1}", color = Forest, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Text(objective.title, color = Ink,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (includeEarnedLocation) JournalEarnedLocation(objective,
                                Modifier.testTag("journalGrid_${objective.id}"))
                            Text(objective.discovery.ifBlank { "Discovery recorded." },
                                color = Ink, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
                if (active != null) {
                    Surface(color = Color(0xFFF8DCA0), shape = RoundedCornerShape(10.dp), border = JournalPanelBorder,
                        modifier = Modifier.fillMaxWidth().testTag("journalCurrent")) {
                        Column(Modifier.padding(10.dp)) {
                            Text("CURRENT OBJECTIVE", color = Forest,
                                fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(active.title, color = Ink, fontWeight = FontWeight.Bold)
                            Text(active.prompt, color = Ink, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                } else {
                    Text("Expedition complete. All discoveries recorded.", color = Forest,
                        fontWeight = FontWeight.Bold, modifier = Modifier.testTag("journalComplete"))
                }
                if (earlierMissions.isNotEmpty()) {
                    Text("Earlier discoveries on this map", color = Forest,
                        fontWeight = FontWeight.Bold, modifier = Modifier.testTag("journalHistory"))
                    earlierMissions.asReversed().forEach { entry ->
                        Text(entry.mission.title, color = Forest, fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp)
                        entry.objectives.asReversed().forEach { objective ->
                            Surface(color = Color(0xFFFFFBF2), shape = RoundedCornerShape(10.dp),
                                border = JournalPanelBorder,
                                modifier = Modifier.fillMaxWidth()
                                    .testTag("journalHistory_${entry.id}_${objective.id}")) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(objective.title, color = Ink,
                                        fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    JournalEarnedLocation(objective)
                                    Text(objective.discovery.ifBlank { "Discovery recorded." },
                                        color = Ink, fontSize = 13.sp, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("closeJournal")) {
                Text("Return to exploration", color = Forest)
            }
        }
    )
}


/** Canonical location is rendered only for an already earned objective. */
@Composable
private fun JournalEarnedLocation(objective: ExpeditionObjective, gridModifier: Modifier = Modifier) {
    val landmark = objective.landmarkId?.let { objective.map.landmark(it)?.name }
    if (landmark != null && landmark != objective.title) {
        Text(landmark, color = Forest, fontSize = 12.sp)
    }
    objective.markerId?.let { Text("Marker $it", color = Forest, fontSize = 12.sp) }
    Text("Grid ${objective.expectedCell.reference}", color = Forest,
        fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = gridModifier)
}
