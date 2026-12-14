package com.playereden.gridmates.gridhunt

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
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

/** QA-only campaign host; the existing published Adventure remains untouched. */
@Composable
internal fun UnifiedAdventureScreen(onExit: () -> Unit, hapticsEnabled: Boolean, onCue: (HuntCue) -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { UnifiedAdventureStore(context) }
    var progress by remember { mutableStateOf(store.read()) }
    var open by rememberSaveable { mutableStateOf(false) }
    var recapId by rememberSaveable { mutableStateOf<String?>(null) }
    val current = progress
    val entry = current?.let { UnifiedAdventureCandidate.next(it.completed) }
    val missions = UnifiedAdventureCandidate.missions
    val recap = missions.firstOrNull { it.id == recapId && it.id == current?.completed?.lastOrNull() }
    BackHandler(enabled = open || recap != null) { open = false; recapId = null }
    if (recap != null && current != null) {
        Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
            .journalScroll().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val regionFinished = entry?.region != recap.region
            Text(if (entry == null) "Adventure complete!" else if (regionFinished) "Expedition complete!" else "Mission complete!",
                color = Forest, fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("unifiedRecap"))
            Text(recap.mission.title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(recap.mission.conclusion, color = Ink)
            Text("${recap.objectives.size} discoveries recorded · ${current.completed.size} of ${missions.size} missions complete", color = Forest)
            LinearProgressIndicator(progress = { current.completed.size.toFloat() / missions.size }, modifier = Modifier.fillMaxWidth())
            if (entry != null) {
                Text(if (regionFinished) "Next region: ${regionName(entry.region)}" else "Next mission", color = Forest, fontWeight = FontWeight.Bold)
                Text(entry.mission.title, color = Ink)
                Button(onClick = { recapId = null; open = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unifiedNextMission")) { Text("Continue") }
            }
            OutlinedButton(onClick = { recapId = null; open = false }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unifiedRecapJournal")) { Text("Return to journal") }
        }
    } else if (open && entry != null && current != null) {
        key(entry.id) {
            UnifiedMissionPreview(entry, current, onExit = { open = false },
                onSubmit = { expected, answer ->
                    store.submit(expected, answer)?.also {
                        if (it.completed.size > expected.completed.size) {
                            recapId = it.completed.last()
                            open = false
                        }
                        progress = it
                    }
                }, hapticsEnabled = hapticsEnabled, onCue = onCue)
        }
    } else {
        Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
            .journalScroll().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Adventure journal", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = onExit, modifier = Modifier.testTag("unifiedBack")) { Text("Back") }
            }
            if (current == null) {
                Text("Saved progress is unreadable. Use Settings to reset Adventure if you wish to start again.", color = Ink)
            } else {
                Text("${current.completed.size} of ${missions.size} missions complete", color = Forest,
                    modifier = Modifier.testTag("unifiedProgress"))
                LinearProgressIndicator(progress = { current.completed.size.toFloat() / missions.size }, modifier = Modifier.fillMaxWidth())
                if (entry != null) {
                    Text(entry.mission.title, fontWeight = FontWeight.Bold, color = Ink)
                    Text(entry.mission.briefing, color = Muted)
                    Button(onClick = { open = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .testTag("unifiedContinue")) {
                        Text(if (current.step > 0) "Resume mission" else "Begin mission")
                    }
                } else {
                    Text("Adventure complete! Your expedition journal is finished.", color = Forest,
                        modifier = Modifier.testTag("unifiedComplete"))
                }
                missions.groupBy { it.region }.forEach { (region, group) ->
                    Text(regionName(region), color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    group.forEach { item ->
                        val index = missions.indexOf(item)
                        val status = when {
                            item.id in current.completed -> "Complete"
                            item == entry -> "Available"
                            else -> "Locked"
                        }
                        Text("${index + 1}. ${item.mission.title} · $status", color = Ink, fontSize = 13.sp,
                            modifier = Modifier.testTag("unifiedMission_$index"))
                    }
                }
            }
        }
    }
}

private fun regionName(region: String): String = when (region) {
    "little-woodland" -> "Little Woodland"
    "survey-grounds" -> "Woodland Survey Grounds"
    "outer-woodland" -> "Outer Woodland"
    "whispering-coast" -> "Whispering Coast"
    else -> region
}
