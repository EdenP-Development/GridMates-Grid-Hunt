package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.gridhunt.core.*
import com.playereden.gridhunt.WorldHuntStore

internal val DiscoveryFeedbackEvent = SemanticsPropertyKey<Int>("DiscoveryFeedbackEvent")

/** Independent custom session: never writes authored campaign or Quick Play saves. */
@Composable
internal fun CustomHuntScreen(mapLook: MapLook, onLook: (MapLook) -> Unit, onHome: () -> Unit,
    map: ExplorationMap = ExplorationMaps.woodland, hapticsEnabled: Boolean = false,
    onCue: (HuntCue) -> Unit = {}) {
    require(TrailChapterCatalog.forAuthoredMap(map) != null)
    key(map.id, map.revision) { MapCustomHuntContent(mapLook, onLook, onHome, map, hapticsEnabled = hapticsEnabled, onCue = onCue) }
}

@Composable
internal fun GeneratedQuickPlayScreen(mode: String, mapLook: MapLook, onLook: (MapLook) -> Unit, onHome: () -> Unit,
    map: ExplorationMap = ExplorationMaps.woodland, hapticsEnabled: Boolean = false,
    onCue: (HuntCue) -> Unit = {}) {
    require(mode in QuickPlaySessions.modes)
    key(map.id, map.revision, mode) { MapCustomHuntContent(mapLook, onLook, onHome, map, mode, hapticsEnabled, onCue) }
}

@Composable
private fun MapCustomHuntContent(mapLook: MapLook, onLook: (MapLook) -> Unit, onHome: () -> Unit, map: ExplorationMap, quickMode: String? = null, hapticsEnabled: Boolean = false, onCue: (HuntCue) -> Unit = {}) {
    val woodland = map == ExplorationMaps.woodland
    val generator = remember(map) { MapHuntGenerator(map) }
    val scene = if (woodland) publishedMapScene(map,mapLook) else coastalTerrainDraftScene(map,mapLook)
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val quickStore = remember(context, map, quickMode) { quickMode?.let { QuickPlayStore(context, map, it) } }
    val quickInitial = remember(quickStore) { quickStore?.read() }
    val prefs = remember(context,map,quickMode) { if (woodland && quickMode == null) context.getSharedPreferences("gridhunt_custom_v1", Context.MODE_PRIVATE) else null }
    val store = remember(context,map) { if (woodland || quickMode != null) null else WorldHuntStore(context,map) }
    val initial = remember(store) { store?.read() }
    val restored = (quickInitial as? QuickPlayStore.ReadResult.Ready)?.session ?: (initial as? WorldHuntStore.ReadResult.Ready)?.session
    var invalidSession by remember { mutableStateOf(initial == WorldHuntStore.ReadResult.Invalid || quickInitial == QuickPlayStore.ReadResult.Invalid) }
    var count by rememberSaveable { mutableIntStateOf((prefs?.savedInt("count", 3) ?: restored?.codes?.split(",")?.size ?: 3).let { if ((prefs?.savedString("mode", "grid") ?: restored?.mode ?: "grid") == "mixed" && it !in generator.mixedLengths) 6 else if (it in generator.lengths) it else 3 }) }
    var mode by rememberSaveable { mutableStateOf((prefs?.savedString("mode", "grid") ?: restored?.mode ?: quickMode ?: "grid")?.takeIf { it in listOf("grid", "gold", "identify", "checklist", "mixed") } ?: "grid") }
    var nextMode by rememberSaveable { mutableStateOf(mode) }
    var answer by rememberSaveable { mutableStateOf("") }
    var codes by rememberSaveable { mutableStateOf(prefs?.savedString("codes", "") ?: restored?.codes ?: "") }
    var kinds by rememberSaveable { mutableStateOf(prefs?.savedString("kinds", "") ?: restored?.kinds ?: "") }
    val mixed = remember(codes, kinds, mode) { if (mode == "mixed") generator.restoreMixed(codes, kinds) else emptyList() }
    val targets = remember(codes, mode, mixed) {
        if (mode == "mixed") mixed.map { it.cell }
        else if (mode in listOf("identify", "checklist")) generator.restoreLandmarks(codes) else generator.restore(codes)
    }
    var step by rememberSaveable { mutableIntStateOf((prefs?.savedInt("step", 0) ?: restored?.step ?: 0).coerceIn(0, targets.size)) }
    var playing by rememberSaveable { mutableStateOf(false) }
    // Transient response to a live accepted answer, never restored from a save.
    var discoveryEvent by remember { mutableIntStateOf(0) }
    val discoveryPulse = remember { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var foreground by remember(lifecycle) {
        mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (!foreground) discoveryEvent = 0
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(playing, foreground, discoveryEvent) {
        discoveryPulse.snapTo(0f)
        if (playing && foreground && discoveryEvent > 0) {
            discoveryPulse.snapTo(1f)
            discoveryPulse.animateTo(0f, tween(550))
        }
    }
    fun leavePlay() { discoveryEvent = 0; playing = false }
    var replaceHunt by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = playing) { leavePlay() }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    fun instruction(type: String) = when(type) { "gold" -> "Read the gold dot’s square."; "identify" -> "Which landmark is there?"; "checklist" -> "Find the landmark and read its square."; else -> "Tap the matching square." }
    var feedback by rememberSaveable { mutableStateOf(instruction(if (mode == "mixed") mixed.getOrNull(step)?.type ?: "grid" else mode)) }
    var showGuide by rememberSaveable { mutableStateOf(false) }
    var showReadingGuide by rememberSaveable { mutableStateOf(false) }
    var hint by rememberSaveable { mutableIntStateOf(0) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var camera by remember { mutableStateOf<MapCamera?>(null) }
    val bounds = map.bounds
    fun fit() {
        if (viewport.width > 80 && viewport.height > 80)
            camera = MapCamera.fit(bounds, viewport.width.toDouble(), viewport.height.toDouble())
    }
    fun zoom(scale: Double) {
        if (viewport.width > 80 && viewport.height > 80)
            camera = camera?.transform(bounds, viewport.width.toDouble(), viewport.height.toDouble(),
                PixelPoint(viewport.width/2.0,viewport.height/2.0),PixelPoint(0.0,0.0),scale)
    }
    fun persistCustomStep() {
        if (woodland) prefs!!.edit().putInt("step",step).apply()
        else check(store!!.apply(MapHuntSession(map.id,map.revision,mode,codes,kinds,step)))
    }
    fun advanceStep(): Boolean {
        if (quickStore != null) {
            val expected = MapHuntSession(map.id,map.revision,mode,codes,kinds,step)
            val next = quickStore.advance(expected)
            if (next == null) {
                feedback = "Progress could not be saved. Please try again."
                return false
            }
            step = next.step
        } else {
            step += 1
            persistCustomStep()
        }
        if (foreground) {
            if (quickMode != null) discoveryEvent += 1
            onCue(if (step >= targets.size) HuntCue.COMPLETE else HuntCue.DISCOVERY)
        }
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        return true
    }
    fun start(confirmed: Boolean = false) {
        discoveryEvent = 0
        if (quickStore != null) {
            val fresh = quickStore.startFresh(confirmed)
            if (fresh == null) { feedback = "Could not start a new session. Your saved hunt is unchanged."; return }
            codes = fresh.codes; kinds = fresh.kinds; mode = fresh.mode; step = fresh.step
            selected = null; answer = ""; hint = 0
            feedback = instruction(if (mode == "mixed") generator.restoreMixed(codes,kinds).first().type else mode)
            invalidSession = false; playing = true; fit()
            return
        }
        val previous = targets.toSet()
        val generated = if (nextMode == "mixed") generator.generateFreshMixed(count, previous) else emptyList()
        kinds = generated.joinToString(",") { it.type }
        codes = generator.encode(if (generated.isNotEmpty()) generated.map { it.cell } else if (nextMode in listOf("identify", "checklist")) generator.generateFreshLandmarks(previous) else generator.generateFresh(count, previous))
        mode = nextMode
        step = 0; selected = null; answer = ""; hint = 0; feedback = instruction(generated.firstOrNull()?.type ?: mode)
        if (woodland) prefs!!.edit().putInt("count", count).putString("codes", codes).putString("mode", mode).putString("kinds", kinds).putInt("step", 0).apply()
        else check(store!!.apply(MapHuntSession(map.id,map.revision,mode,codes,kinds,0)))
        invalidSession = false
        playing = true
        fit()
    }
    if (showReadingGuide) GridReadingGuide { showReadingGuide = false }
    if (showGuide) {
        if (woodland) WoodlandMapGuideDialog(mapLook = mapLook, onDismiss = { showGuide = false })
        else CoastalMapGuideDialog(mapLook, onDismiss = { showGuide = false })
    }
    if (replaceHunt) AlertDialog(
        onDismissRequest = { replaceHunt = false },
        title = { Text("Start a new hunt?") },
        text = { Text(if (invalidSession) "This saved hunt could not be restored. Replace it with a new hunt?" else "Your unfinished hunt will be replaced.") },
        confirmButton = { TextButton(onClick = { replaceHunt = false; start(true) },
            modifier = Modifier.testTag("customConfirmReplace")) { Text("New hunt") } },
        dismissButton = { TextButton(onClick = { replaceHunt = false },
            modifier = Modifier.testTag("customCancelReplace")) { Text("Keep hunt") } }
    )
    Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding().imePadding()
        .padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(if (quickMode == null) "Custom Play" else "Quick Play", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.weight(1f))
            if (playing && quickMode != null) TextButton(onClick = { showReadingGuide = true },
                modifier = Modifier.heightIn(min = 48.dp).testTag("generatedReadingGuide")) { Text("How to") }
            if (playing) HuntToolButton(ExplorerTool.GUIDE, Modifier.size(48.dp).testTag("customGuide"), { showGuide = true })
            TextButton(onClick = { if (playing) leavePlay() else onHome() },
                modifier = Modifier.testTag("customBack")) { Text(if (playing && quickMode == null) "Setup" else "Back") }
        }
        if (!playing) {
            Column(Modifier.weight(1f).journalScroll(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (woodland) WoodlandPostcard(Modifier.fillMaxWidth().height(96.dp))
                else Text(map.name, fontWeight = FontWeight.Bold, color = Forest)
                if (invalidSession) Text("Saved hunt could not be restored. It has not been changed.", color = Forest)
                if (quickMode == null) {
                Text("Choose your puzzle", fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                Text(if (woodland) "Make a fresh woodland adventure at your own pace." else "Make a fresh coastal adventure at your own pace.", color = Muted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("grid" to "Trail Treasures", "gold" to "Golden Spots").forEach { (id,label) ->
                        FilterChip(selected = nextMode == id, onClick = { nextMode = id },
                            label = { CustomModeLabel(id, label) }, colors = customChipColors(), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("customMode_$id"))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("identify" to "What's at This Grid?", "checklist" to "Treasure Checklist").forEach { (id,label) ->
                        FilterChip(selected = nextMode == id, onClick = { nextMode = id; count = 3 },
                            label = { CustomModeLabel(id, label) }, colors = customChipColors(), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("customMode_$id"))
                    }
                }
                FilterChip(selected = nextMode == "mixed", onClick = { nextMode = "mixed"; if (count !in generator.mixedLengths) count = 6 },
                    label = { CustomModeLabel("mixed", "Mixed Expedition") }, colors = customChipColors(), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("customMode_mixed"))
                if (nextMode !in listOf("identify", "checklist")) Text("Discoveries", color = Ink, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (when(nextMode) { "mixed" -> generator.mixedLengths; "identify", "checklist" -> generator.landmarkLengths; else -> generator.lengths }).forEach { n ->
                        if (nextMode in listOf("identify", "checklist")) Text("3 discoveries", color = Forest, modifier = Modifier.testTag("customLength_$n"))
                        else FilterChip(selected = count == n, onClick = { count = n },
                            label = { Text(n.toString(), modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }, colors = customChipColors(), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("customLength_$n"))
                    }
                }
                } else {
                    Text(when (quickMode) { "grid" -> "Trail Treasures"; "gold" -> "Golden Spots"; "identify" -> "What’s at This Grid?"; "checklist" -> "Treasure Checklist"; else -> "Mixed Expedition" }, fontWeight = FontWeight.Bold, color = Ink)
                    Text("A fresh short hunt, at your own pace.", color = Muted)
                    Text(feedback, color = Muted, fontSize = 12.sp)
                }
                if (targets.isNotEmpty() && step < targets.size) {
                    OutlinedButton(onClick = { playing = true }, shape = JournalActionShape, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("customResume")) {
                        Text("Resume · " + (when(mode) { "gold" -> "Golden Spots"; "identify" -> "Landmark Identification"; "checklist" -> "Treasure Checklist"; "mixed" -> "Mixed Expedition"; else -> "Trail Treasures" }) + " · $step/${targets.size}")
                    }
                }
                Button(onClick = { if (invalidSession || (targets.isNotEmpty() && step < targets.size)) replaceHunt = true else start() }, shape = JournalActionShape, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("customStart")) {
                    Text("New hunt")
                }
                Text(if (quickMode == null) "Each new hunt chooses a fresh set of discoveries. Existing Adventure and Quick Play progress stays separate." else "Your Adventure and Custom Play progress stays separate.", color = Muted, fontSize = 11.sp)
            }
        } else if (targets.isEmpty()) {
            Text("This hunt could not be restored.", color = Forest)
            Button(shape = JournalActionShape, onClick = { leavePlay() }) { Text("Return to setup") }
        } else {
            val active = targets.getOrNull(step)
            val objectiveMode = if (mode == "mixed") mixed.getOrNull(step)?.type ?: "grid" else mode
            val landmark = if (objectiveMode == "checklist") map.landmarks.firstOrNull { it.cell == active } else null
            val animatedProgress by animateFloatAsState(
                targetValue = step.toFloat() / targets.size,
                animationSpec = tween(240), label = "discoveryProgress")
            val prompt: @Composable () -> Unit = {
            if (active != null) {
                if (quickMode != null) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("$step of ${targets.size} discoveries found", color = Forest,
                            fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                            modifier = Modifier.weight(1f).testTag("generatedQuickProgress")
                                .semantics { this[DiscoveryFeedbackEvent] = discoveryEvent })
                        // A fixed-size accent, never on the map or over a target.
                        Text("✦", color = lerp(Forest, Color(0xFFB77A25), discoveryPulse.value),
                            fontSize = 16.sp, modifier = Modifier.graphicsLayer {
                                alpha = discoveryPulse.value
                                scaleX = 1f + 0.18f * discoveryPulse.value
                                scaleY = scaleX
                            }.clearAndSetSemantics {}.testTag("generatedDiscoveryAccent"))
                    }
                    LinearProgressIndicator(progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().height(5.dp).testTag("generatedQuickProgressBar"),
                        color = Forest, trackColor = androidx.compose.ui.graphics.Color(0xFFE0E5D8))
                    Text(when (objectiveMode) {
                        "gold" -> "Find the gold dot and enter its square’s code."
                        "checklist" -> "Find the pictured landmark and enter its square’s code."
                        "identify" -> "Find the given square and choose the matching landmark."
                        else -> "Read right, then up. Select the matching square."
                    }, color = Muted, fontSize = 12.sp,
                        modifier = Modifier.testTag("generatedQuickActionHelp"))
                }
                if (objectiveMode == "gold") Text("Golden spot ${step+1} of ${targets.size}", color = Forest, fontWeight = FontWeight.Bold)
                else if (objectiveMode == "identify") Text("Which landmark is at ${active.reference}? · ${step+1}/${targets.size}", fontWeight = FontWeight.Bold, color = Forest)
                else if (objectiveMode == "checklist") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        val checklistTargets = if (mode == "mixed") listOf(active) else targets
                        checklistTargets.forEachIndexed { index, cell ->
                            val item = map.landmarks.first { it.cell == cell }
                            Surface(modifier = Modifier.weight(1f), color = if (mode != "mixed" && index < step)
                                androidx.compose.ui.graphics.Color(0xFFDDE9D4) else if (mode == "mixed" || index == step)
                                androidx.compose.ui.graphics.Color(0xFFF8DDA0) else androidx.compose.ui.graphics.Color(0xFFFFFAEC)) {
                                Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (woodland) WoodlandLandmarkSwatch(item.id, mapLook, symbolSize = 32.dp) else CoastalLandmarkSwatch(item,mapLook,32.dp)
                                    Text((if (mode != "mixed" && index < step) "✓ " else "") + item.name, fontSize = 10.sp,
                                        modifier = Modifier.testTag("customChecklistItem_${item.id}"))
                                }
                            }
                        }
                    }
                    Text("Find: " + (landmark?.name ?: ""), fontWeight = FontWeight.Bold, color = Forest)
                } else ObjectiveRibbon(step, targets.size, active, map.name, false)
            }
            }
            val mapPanel: @Composable (Modifier) -> Unit = { mapModifier ->
            HuntMapPanel(modifier = mapModifier.testTag("customMap"),
                bounds = bounds, camera = camera,
                selectedCell = selected?.let { runCatching { GridReference.parse(it) }.getOrNull() },
                completed = targets.take(step), viewport = viewport,
                onViewport = { if (it != viewport || camera == null) { viewport = it; fit() } },
                onCamera = { camera = it }, onSelect = {
                    if (foreground && active != null && objectiveMode == "grid" && selected != it) onCue(HuntCue.SELECT)
                    selected = it
                },
                markerPoint = if (objectiveMode == "gold") active?.let { WorldPoint(it.eastIndex * 1000.0 + 500.0, it.northIndex * 1000.0 + 500.0) } else null,
                enableSelect = active != null && objectiveMode == "grid", mapLook = mapLook, onLook = onLook, scene = scene, map = map)
            }
            val controls: @Composable () -> Unit = {
            if (active == null) PuzzleFinishCard("Your hunt is complete!", if (woodland) "A little woodland adventure, all yours." else "A little coastal adventure, all yours.",
                "${targets.size} OF ${targets.size} FOUND", "New hunt", { nextMode = mode; count = targets.size; start() }, onHome, returnLabel = "Back")
            else if (objectiveMode in listOf("gold", "checklist")) {
                val focusManager = LocalFocusManager.current
                val submitCode: () -> Unit = {
                    if (answer.length == 4) {
                        focusManager.clearFocus()

                    if (answer == active.reference) {
                        if (advanceStep()) { answer = ""; selected = null; hint = 0; feedback = "Found it!" }
                    } else { hint = 0; feedback = "Check the square containing the target. Read its left edge, then its bottom edge." }
                    }
                }
                OutlinedTextField(value = answer, onValueChange = { answer = it.filter { c -> c in '0'..'9' }.take(4) },
                    label = { Text("Four-digit map code") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                    modifier = Modifier.fillMaxWidth().testTag(if (objectiveMode == "gold") "customGoldInput" else "customChecklistInput"))
                Text(if (objectiveMode == "checklist" && hint > 0) landmark?.clue ?: feedback else when(hint) {
                    1 -> "Read the grid line left of the dot."
                    2 -> "Then read the line below the dot."
                    else -> feedback
                }, color = Forest, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HuntToolButton(ExplorerTool.HINT, Modifier.weight(1f), { hint = (hint+1).coerceAtMost(2) })
                    HuntToolButton(ExplorerTool.ZOOM_IN, Modifier.weight(1f), { zoom(1.6) })
                    HuntToolButton(ExplorerTool.ZOOM_OUT, Modifier.weight(1f), { zoom(1.0/1.6) })
                    HuntToolButton(ExplorerTool.FIT, Modifier.weight(1f), ::fit)
                }
                val checkInteraction = remember { MutableInteractionSource() }
                Button(shape = JournalActionShape, onClick = submitCode, enabled = answer.length == 4,
                    interactionSource = checkInteraction,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(if (objectiveMode == "gold") "customGoldCheck" else "customChecklistCheck")) {
                    Text(if (objectiveMode == "gold") "Try this code" else "Mark found",
                        modifier = Modifier.huntPressedContent(checkInteraction, answer.length == 4))
                }
            } else if (objectiveMode == "identify") {
                map.landmarks.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        pair.forEach { landmark ->
                            OutlinedButton(shape = JournalActionShape, onClick = { answer = landmark.id }, modifier = Modifier.weight(1f).heightIn(min = 60.dp).testTag("customIdentify_${landmark.id}"),
                                contentPadding = PaddingValues(4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = if (answer == landmark.id) androidx.compose.ui.graphics.Color(0xFFF7DDA2) else androidx.compose.ui.graphics.Color(0xFFFFFBF0))) {
                                if (woodland) WoodlandLandmarkSwatch(landmark.id, mapLook, symbolSize = 32.dp) else CoastalLandmarkSwatch(landmark,mapLook,32.dp)
                                Text(landmark.name, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                Text(feedback, color = Forest, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HuntToolButton(ExplorerTool.ZOOM_IN, Modifier.weight(1f), { zoom(1.6) })
                    HuntToolButton(ExplorerTool.ZOOM_OUT, Modifier.weight(1f), { zoom(1.0/1.6) })
                    HuntToolButton(ExplorerTool.FIT, Modifier.weight(1f), ::fit)
                }
                val identifyInteraction = remember { MutableInteractionSource() }
                Button(shape = JournalActionShape, interactionSource = identifyInteraction, onClick = {
                    if (map.landmark(answer)?.cell == active) {
                        if (advanceStep()) { answer = ""; selected = null; hint = 0; feedback = "Found it!" }
                    } else feedback = "Find the clue’s square again and match the symbol inside it."
                }, enabled = answer.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("customIdentifyCheck")) { Text("Check find", modifier = Modifier.huntPressedContent(identifyInteraction, answer.isNotEmpty())) }
            } else HuntControlPanel(step, targets.size, selected, feedback, hint, false,
                onMove = { dx,dy ->
                    val cell = selected?.let(GridReference::parse)
                    val next = TrailChapterCatalog.forAuthoredMap(map)!!.moveSelection(cell,dx,dy).reference
                    if (foreground && selected != next) onCue(HuntCue.SELECT)
                    selected = next
                },
                onZoom = { scale ->
                    camera = camera?.transform(bounds, viewport.width.toDouble(), viewport.height.toDouble(),
                        PixelPoint(viewport.width/2.0,viewport.height/2.0),PixelPoint(0.0,0.0),scale)
                },
                onUndo = { selected = null }, onHint = { hint = (hint+1).coerceAtMost(2) }, onFit = ::fit,
                onCheck = {
                    if (selected == active.reference) {
                        if (advanceStep()) { selected = null; hint = 0; feedback = if (quickMode != null) "Found it!" else "Found it! On to the next square." }
                    } else { hint = 0; feedback = "Read the first two digits along the bottom, then the last two up the side. Pick above-right." }
                }, actionLabel = "Try this square")
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val wide = maxWidth >= 600.dp
                if (wide) {
                    Row(Modifier.fillMaxSize().testTag("customWideLayout"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        mapPanel(Modifier.weight(1.25f).fillMaxHeight())
                        Column(Modifier.weight(1f).fillMaxHeight().journalScroll(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            prompt()
                            controls()
                        }
                    }
                } else {
                    // On short viewports (including the open IME), keep a usable map
                    // and allow the control area to scroll rather than collapsing it.
                    val short = maxHeight < 420.dp
                    if (short) {
                        Column(Modifier.fillMaxSize().journalScroll().testTag("customShortLayout"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            prompt()
                            mapPanel(Modifier.fillMaxWidth().height(240.dp))
                            controls()
                        }
                    } else {
                        Column(Modifier.fillMaxSize().testTag("customPortraitLayout"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            prompt()
                            mapPanel(Modifier.fillMaxWidth().weight(1f))
                            controls()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun customChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = androidx.compose.ui.graphics.Color(0xFFFFFAEC), labelColor = Ink,
    selectedContainerColor = Forest, selectedLabelColor = androidx.compose.ui.graphics.Color.White
)

/** Same icon artwork as Quick Play; replacing a shared illustration updates both menus. */
@Composable
private fun CustomModeLabel(id: String, label: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        val tag = when(id) {
            "grid" -> "openChapter"
            "gold" -> "openReverse"
            "identify" -> "openIdentify"
            "checklist" -> "openTreasure"
            else -> "mixed"
        }
        PuzzleModeIllustration(tag, "", Modifier.size(32.dp))
        Text(label, modifier = Modifier.weight(1f), fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold)
    }
}
