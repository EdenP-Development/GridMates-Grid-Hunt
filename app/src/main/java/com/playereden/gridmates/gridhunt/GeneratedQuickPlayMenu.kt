package com.playereden.gridmates.gridhunt

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.gridhunt.core.ExplorationMaps

/** Primary Quick Play entry point. Legacy authored progress is not displayed as generated progress. */
@Composable
internal fun GeneratedQuickPlayMenu(onMode: (String) -> Unit, onBack: () -> Unit, onClassic: () -> Unit, onSettings: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
        .journalScroll().padding(16.dp).testTag("generatedQuickMenu"),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Quick Play", fontSize = 26.sp, fontWeight = FontWeight.Bold,
                color = Ink, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack, modifier = Modifier.testTag("generatedQuickBack")) { Text("Back") }
        }
        Text("Fresh hunts at your own pace", color = Muted)
        // Choose an existing mode, never replace a saved session implicitly.
        // Invalid slots remain accessible through their explicit mode entries.
        Button(onClick = {
            val eligible = com.playereden.gridhunt.core.QuickPlaySessions.modes.filter { mode ->
                QuickPlayStore(context, ExplorationMaps.woodland, mode).read() != QuickPlayStore.ReadResult.Invalid
            }
            eligible.randomOrNull()?.let(onMode)
        }, enabled = com.playereden.gridhunt.core.QuickPlaySessions.modes.any { mode ->
            QuickPlayStore(context, ExplorationMaps.woodland, mode).read() != QuickPlayStore.ReadResult.Invalid
        }, shape = JournalActionShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generatedQuickRandom")) {
            Text("Surprise me", fontWeight = FontWeight.Bold)
        }
        Text("Pick a random puzzle style. Unfinished hunts resume.", color = Muted, fontSize = 12.sp)
        listOf("grid" to "Trail Treasures", "gold" to "Golden Spots",
            "checklist" to "Treasure Checklist", "identify" to "What's at This Grid?",
            "mixed" to "Mixed Expedition").forEach { (mode, label) ->
            val saved = QuickPlayStore(context, ExplorationMaps.woodland, mode).read()
            val count = if (mode == "mixed") 6 else 3
            val detail = when (saved) {
                QuickPlayStore.ReadResult.Empty -> "$count discoveries · New hunt"
                QuickPlayStore.ReadResult.Invalid -> "Saved hunt needs review"
                is QuickPlayStore.ReadResult.Ready -> if (saved.session.step == count)
                    "$count/$count found · Complete"
                else "${saved.session.step}/$count found · Resume"
            }
            OutlinedButton(onClick = { onMode(mode) },
                shape = JournalActionShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag("generatedQuick_$mode")) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val artwork = when (mode) {
                        "grid" -> "openChapter"
                        "gold" -> "openReverse"
                        "checklist" -> "openTreasure"
                        "identify" -> "openIdentify"
                        else -> "mixed"
                    }
                    PuzzleModeIllustration(artwork, "", Modifier.size(36.dp))
                    Column(Modifier.weight(1f)) {
                        Text(label, color = Ink, fontWeight = FontWeight.Bold)
                        Text(detail, color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        HorizontalDivider()
        Text("Original hunts", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text("Revisit the original handcrafted puzzles and their saved discoveries.",
            color = Muted, fontSize = 12.sp)
        OutlinedButton(onClick = onClassic, shape = JournalActionShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generatedClassicHunts")) {
            Text("Open original hunts")
        }
        OutlinedButton(onClick = onSettings, shape = JournalActionShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generatedQuickSettings")) {
            Text("Settings")
        }
        Text("Each mode keeps its own progress. Existing adventures and custom hunts are unchanged.",
            color = Muted, fontSize = 12.sp)
    }
}
