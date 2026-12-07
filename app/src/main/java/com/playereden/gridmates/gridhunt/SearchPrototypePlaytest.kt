package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.playereden.gridhunt.core.*

/** QA-only sequence. No campaign entitlements or existing save writes. */
@Composable
internal fun SearchPrototypePlaytest(onExit: () -> Unit) {
    val context = LocalContext.current
    val stages = SearchExpeditionPrototype.stages
    val prefs = remember(context) {
        context.getSharedPreferences("gridhunt_search_prototype_r1", Context.MODE_PRIVATE)
    }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    BackHandler { if (selected >= 0) selected = -1 else onExit() }
    if (selected in stages.indices) {
        key(selected) {
            SearchPrototypeStage(stages[selected], prefs, onBack = { selected = -1 },
                onNext = { selected = if (selected < stages.lastIndex) selected + 1 else -1 })
        }
    } else {
        Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row {
                Text("Search expedition lab", Modifier.weight(1f), color = Ink)
                TextButton(onClick = onExit) { Text("Back") }
            }
            Text("Four experimental missions · Independent progress", color = Muted)
            var unlocked = true
            stages.forEachIndexed { index, plan ->
                val id = plan.chapter.id
                val progress = (prefs.all[id] as? Int ?: 0).coerceIn(0, plan.objectiveCount)
                val map = plan.chapter.map
                val columns = ((map.bounds.east - map.bounds.west) / 1000).toInt()
                val rows = ((map.bounds.north - map.bounds.south) / 1000).toInt()
                OutlinedButton(onClick = { selected = index }, enabled = unlocked,
                    modifier = Modifier.fillMaxWidth().testTag("searchStage" + index)) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(plan.chapter.name)
                        Text("${columns} × ${rows} · $progress / ${plan.objectiveCount} discoveries")
                    }
                }
                unlocked = unlocked && progress == plan.objectiveCount
            }
        }
    }
}

@Composable
private fun SearchPrototypeStage(plan: ExpeditionMissionPlan, prefs: android.content.SharedPreferences,
    onBack: () -> Unit, onNext: () -> Unit) {
    val chapter = plan.chapter
    val map = chapter.map
    val run = remember(chapter) { ExpeditionPlaythrough(chapter, "gridhunt_search_prototype_r1") }
    var step by rememberSaveable(chapter.id) {
        mutableIntStateOf(run.restoreStep(prefs.all[chapter.id] as? Int ?: 0))
    }
    var answer by rememberSaveable(chapter.id) { mutableStateOf("") }
    var feedback by rememberSaveable(chapter.id) { mutableStateOf("") }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var camera by remember { mutableStateOf<MapCamera?>(null) }
    val scene = if (map == ExplorationMaps.woodland) woodlandMapScene(MapLook.FIELD_GUIDE)
        else remember(map) { searchPrototypeScene(map) }
    val objective = run.objectiveAt(step)
    val focus = LocalFocusManager.current
    val submit: () -> Unit = {
        if (objective != null && answer.length == 4) {
            focus.clearFocus()
            val next = run.acceptGrid(step, answer)
            if (next > step) {
                if (prefs.edit().putInt(chapter.id, next).commit()) {
                    step = next
                    answer = ""
                    feedback = objective.discovery
                } else feedback = "Progress could not be saved. Please try again."
            } else feedback = "Not quite. Check the feature\u0027s square."
        }
    }
    Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
        .padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Text(chapter.name, Modifier.weight(1f), color = Ink)
            TextButton(onClick = onBack, modifier = Modifier.testTag("searchBack")) { Text("Back") }
        }
        Text("$step / ${run.size} discoveries", color = Forest,
            modifier = Modifier.testTag("searchProgress"))
        if (objective != null) Text(objective.prompt, color = Ink)
        HuntMapPanel(Modifier.fillMaxWidth().weight(1f), map.bounds, camera, null,
            run.solvedCells(step), viewport,
            onViewport = { size ->
                if (size != viewport) {
                    viewport = size
                    camera = if (size.width > 80 && size.height > 80)
                        MapCamera.fit(map.bounds, size.width.toDouble(), size.height.toDouble()) else null
                }
            }, onCamera = { camera = it }, onSelect = {}, enableSelect = false,
            mapLook = MapLook.FIELD_GUIDE, scene = scene, map = map)
        Row {
            TextButton(onClick = {
                if (viewport.width > 80 && viewport.height > 80)
                    camera = MapCamera.fit(map.bounds, viewport.width.toDouble(), viewport.height.toDouble())
            }) { Text("See all") }
            if (objective != null) {
                val landmark = requireNotNull(map.landmark(requireNotNull(objective.landmarkId)))
                if (map == ExplorationMaps.woodland)
                    WoodlandLandmarkSwatch(landmark.id, MapLook.FIELD_GUIDE, symbolSize = 48.dp)
                else SearchPrototypeSwatch(landmark, 48.dp)
            }
        }
        if (objective == null) {
            Text(plan.missions.single().conclusion, color = Forest)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().testTag("searchNext")) {
                Text("Continue")
            }
        } else {
            OutlinedTextField(value = answer, onValueChange = { answer = it.filter { c -> c in '0'..'9' }.take(4) },
                label = { Text("Four-digit reference") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth().testTag("searchAnswer"))
            Button(onClick = submit, enabled = answer.length == 4, modifier = Modifier.fillMaxWidth().testTag("searchCheck")) {
                Text("Record discovery")
            }
        }
        if (feedback.isNotBlank()) Text(feedback, color = Muted)
    }
}
