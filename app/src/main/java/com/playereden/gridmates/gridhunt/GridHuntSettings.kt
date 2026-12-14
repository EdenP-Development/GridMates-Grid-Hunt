package com.playereden.gridmates.gridhunt

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color

/** Central entry to existing preferences; no migration, new account or reset. */
@Composable
internal fun GridHuntSettings(
    haptics: Boolean, onHaptics: (Boolean) -> Unit, mapLook: MapLook,
    onBack: () -> Unit, onMusic: () -> Unit,
    onReset: (GameResetScope, String) -> Boolean = { _, _ -> false }
) {
    val context = LocalContext.current
    val controls = remember(context) {
        context.getSharedPreferences("gridhunt_ui_preferences", Context.MODE_PRIVATE)
    }
    var precise by remember { mutableStateOf(controls.savedBoolean("precise_selection", false)) }
    val ambientPreviewAvailable = context.packageName == "com.playereden.gridmates.gridhunt.qa" &&
        (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    var ambientPreview by remember { mutableStateOf(controls.savedBoolean("ambient_woodland_preview", false)) }
    var guide by remember { mutableStateOf(false) }
    var resetScope by remember { mutableStateOf<GameResetScope?>(null) }
    var resetText by remember { mutableStateOf("") }
    var resetFailed by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
            .journalScroll().padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Settings", color = Ink, fontWeight = FontWeight.ExtraBold,
                fontSize = 27.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack, modifier = Modifier.testTag("settingsBack")) {
                Text("Back", color = Forest)
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFF5E8C9),
            border = JournalPanelBorder) {
            Column(Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PLAY & ACCESSIBILITY", color = Forest, fontWeight = FontWeight.Bold,
                    fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Victory vibration", color = Ink, fontWeight = FontWeight.Bold)
                        Text("A little buzz on supported puzzle successes.", color = Muted, fontSize = 12.sp)
                    }
                    Switch(checked = haptics, onCheckedChange = onHaptics,
                        modifier = Modifier.testTag("settingsHaptics"))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Precise selection arrows", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Optional directional buttons for selecting grid squares.", color = Muted, fontSize = 12.sp)
                    }
                    Switch(checked = precise, onCheckedChange = {
                        precise = it
                        controls.edit().putBoolean("precise_selection", it).apply()
                    }, modifier = Modifier.testTag("settingsPrecise"))
                }
                if (ambientPreviewAvailable) Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Woodland motion · QA preview", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Optional gentle tree movement. Off by default.", color = Muted, fontSize = 12.sp)
                    }
                    Switch(checked = ambientPreview, onCheckedChange = {
                        ambientPreview = it
                        controls.edit().putBoolean("ambient_woodland_preview", it).apply()
                    }, modifier = Modifier.testTag("settingsAmbientPreview"))
                }
            }
        }
        OutlinedButton(onClick = onMusic, shape = JournalActionShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settingsMusic")) {
            Text("Music Corner")
        }
        OutlinedButton(onClick = { guide = true },
            shape = JournalActionShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settingsGuide")) {
            Text("Map guide")
        }
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFE4EDDA),
            border = JournalPanelBorder) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.gh_tool_notebook),
                        contentDescription = null, modifier = Modifier.size(40.dp))
                    Column(Modifier.weight(1f)) {
                        Text("GridMates: Grid Hunt", color = Ink, fontWeight = FontWeight.Bold)
                        Text("A game by Spudacus", color = Muted, fontSize = 11.sp)
                    }
                }
                Text("Little maps. Big discoveries.", color = Muted, fontSize = 13.sp)
                Text("Play offline. Puzzle progress stays on your device.", color = Muted, fontSize = 12.sp)
            }
        }
        Text("RESET & DATA", color = Forest, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        GameResetScope.values().forEach { scope ->
            OutlinedButton(onClick = { resetScope = scope; resetText = ""; resetFailed = false },
                shape = JournalActionShape, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .testTag("settingsReset_${scope.name}")) {
                Column(Modifier.fillMaxWidth()) {
                    Text(scope.title, color = Ink, fontWeight = FontWeight.Bold)
                    Text(scope.explanation, color = Muted, fontSize = 11.sp)
                }
            }
        }
        WoodlandPostcard(Modifier.fillMaxWidth().height(96.dp), showLabel = false)
    }
    resetScope?.let { scope ->
        AlertDialog(onDismissRequest = { resetScope = null },
            title = { Text(scope.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(scope.explanation)
                    Text("This cannot be undone.", fontWeight = FontWeight.Bold)
                    if (scope == GameResetScope.FULL) OutlinedTextField(
                        value = resetText, onValueChange = { resetText = it },
                        label = { Text("Type RESET to confirm") }, singleLine = true,
                        modifier = Modifier.testTag("resetVerification"))
                    if (resetFailed) Text("Reset could not be completed. Some data may have been cleared. Please retry.",
                        color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = { TextButton(enabled = scope.confirms(resetText), onClick = {
                if (onReset(scope, resetText)) resetScope = null else resetFailed = true
            }, modifier = Modifier.testTag("resetConfirm")) {
                Text("Confirm reset", color = if (scope.confirms(resetText)) MaterialTheme.colorScheme.error else Muted)
            } },
            dismissButton = { TextButton(onClick = { resetScope = null },
                modifier = Modifier.testTag("resetCancel")) { Text("Cancel") } })
    }
    if (guide) WoodlandMapGuideDialog(mapLook = mapLook, onDismiss = { guide = false })
}
