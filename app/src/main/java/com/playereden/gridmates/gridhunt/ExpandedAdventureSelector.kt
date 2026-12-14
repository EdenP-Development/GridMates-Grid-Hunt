package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.gridhunt.core.*

@Composable
internal fun ExpandedAdventureChoice(onClassic: () -> Unit, onExpanded: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
        .verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Adventure", Modifier.weight(1f), color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp).testTag("adventureChoiceBack")) { Text("Back") }
        }
        Text("Choose your expedition", color = Muted)
        Button(onClick = onClassic, modifier = Modifier.fillMaxWidth().testTag("classicAdventure")) {
            Text("Classic Adventure")
        }
        Text("Continue your existing campaign.", color = Muted)
        OutlinedButton(onClick = onExpanded, modifier = Modifier.fillMaxWidth().testTag("expandedAdventure")) {
            Text("Expanded Adventure")
        }
        Text("Development playtest · Chapter content previews · Independent progress", color = Muted)
    }
}

private val expandedRuns = listOf(WoodlandFieldSurveyCandidate.run, WoodlandSupplySurveyCandidate.run,
    WoodlandReturnSurveyCandidate.run, CoastalBeaconSurveyCandidate.run, CoastalTideSurveyCandidate.run,
    CoastalLightSurveyCandidate.run)

@Composable
internal fun ExpandedAdventureSelector(onExit: () -> Unit, hapticsEnabled: Boolean = false, onCue: (HuntCue) -> Unit = {}) {
    val context = LocalContext.current
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    val returnToSelector = { selected = -1 }
    BackHandler(enabled = selected in expandedRuns.indices || selected == expandedRuns.size || selected == expandedRuns.size + 1 || selected == expandedRuns.size + 2 || selected == expandedRuns.size + 3) { returnToSelector() }
    when (selected) {
        0 -> ExpandedFieldSurveyPreview(returnToSelector)
        1 -> ExpandedSupplySurveyPreview(returnToSelector)
        2 -> ExpandedReturnSurveyPreview(returnToSelector)
        3 -> ExpandedBeaconSurveyPreview(returnToSelector)
        4 -> ExpandedTideSurveyPreview(returnToSelector)
        5 -> ExpandedLightSurveyPreview(returnToSelector)
        expandedRuns.size -> FullFieldNotesPreview(returnToSelector)
        expandedRuns.size + 1 -> SearchPrototypePlaytest(returnToSelector)
        expandedRuns.size + 2 -> GrandExpeditionPreview(returnToSelector, hapticsEnabled, onCue)
        expandedRuns.size + 3 -> UnifiedAdventureScreen(returnToSelector, hapticsEnabled, onCue)
        else -> Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Expanded Adventure", Modifier.weight(1f), color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onExit, modifier = Modifier.testTag("expandedBack")) { Text("Back") }
            }
            Text("Development playtest · Independent progress", color = Muted)
            Button(onClick = { selected = expandedRuns.size + 3 },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unifiedAdventure")) {
                Text("Unified Adventure · 24 missions")
            }
            val grandRun = GrandExpedition.run
            val grandRaw = context.getSharedPreferences(grandRun.saveName, Context.MODE_PRIVATE).all["step"]
            val grandStep = (grandRaw as? Int)?.takeIf { it in 0..grandRun.size } ?: 0
            Button(onClick = { selected = expandedRuns.size + 2 },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("grandExpedition")) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Outer Woodland · Grand Expedition", fontWeight = FontWeight.Bold)
                    Text("12 × 12 · 20 landmarks · $grandStep of ${grandRun.size} discoveries", fontSize = 12.sp)
                    Text(when (grandStep) {
                        0 -> "Begin expedition"
                        grandRun.size -> "Review or replay"
                        else -> "Resume expedition"
                    }, fontSize = 12.sp)
                }
            }
            OutlinedButton(onClick = { selected = expandedRuns.size + 1 },
                modifier = Modifier.fillMaxWidth().testTag("searchPrototypeLab")) {
                Text("Search expedition lab · 4 missions")
            }
            val fullRun = fullFieldNotesRun
            val fullPlan = WoodlandFieldMissionComplete.plan
            val fullRaw = context.getSharedPreferences(fullRun.saveName, Context.MODE_PRIVATE).all["step"]
            val fullStep = (fullRaw as? Int)?.takeIf { it in 0..fullRun.size } ?: 0
            OutlinedButton(onClick = { selected = expandedRuns.size },
                modifier = Modifier.fillMaxWidth().testTag("fullFieldNotes")) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("The Missing Field Notes · Full chapter", fontWeight = FontWeight.Bold)
                    Text("${fullPlan.completedMissions(fullStep)} of ${fullPlan.missionCount} missions · $fullStep of ${fullRun.size} discoveries", color = Muted, fontSize = 12.sp)
                    LinearProgressIndicator(progress = { fullStep.toFloat() / fullRun.size }, modifier = Modifier.fillMaxWidth())
                }
            }
            Text("Earlier chapter pilots", color = Muted)
            listOf("Little Woodland", "Whispering Coast").forEachIndexed { world, name ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = JournalPanelBorder) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(name, color = Forest, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("36 discoveries · 3 chapters", color = Muted, fontSize = 12.sp)
                        (world * 3 until world * 3 + 3).forEach { index ->
                            val run = expandedRuns[index]
                            val raw = context.getSharedPreferences(run.saveName, Context.MODE_PRIVATE).all["step"]
                            val count = (raw as? Int)?.takeIf { it in 0..run.size } ?: 0
                            OutlinedButton(onClick = { selected = index },
                                modifier = Modifier.fillMaxWidth().testTag("expandedChapter" + index)) {
                                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(run.chapter.name, fontWeight = FontWeight.Bold)
                                    Text("$count of ${run.size} discoveries", color = Muted, fontSize = 12.sp)
                                    LinearProgressIndicator(progress = { count.toFloat() / run.size }, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
