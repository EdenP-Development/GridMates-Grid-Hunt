package com.playereden.gridmates.gridhunt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.playereden.gridhunt.core.SoundtrackMode
import com.playereden.gridhunt.core.TabletopSoundtrack

/** Local music preferences; no dependency on puzzle or campaign state. */
@Composable
internal fun MusicCorner(music: GridHuntMusic, onBack: () -> Unit) {
    val state = music.state
    Column(Modifier.fillMaxSize().journalPaper().statusBarsPadding().navigationBarsPadding()
        .padding(horizontal = 17.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Music Corner", color = Ink, fontWeight = FontWeight.ExtraBold,
                fontSize = 25.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp).testTag("musicBack")) { Text("Back") }
        }
        Column(Modifier.weight(1f).fillMaxWidth().journalScroll(),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WoodlandPostcard(Modifier.fillMaxWidth().height(56.dp), showLabel = false)
            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFF5E8C9), border = JournalPanelBorder) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TABLETOP STRATEGY · VOL. 1", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(state.track.title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("musicCurrentTrack"))
                    Text(state.status, color = Muted, modifier = Modifier.testTag("musicStatus"))
                    if (state.status == "Unavailable") Text("This build does not have playable audio for this track.",
                        color = Muted, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = music::previousTrack, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("musicPrevious"),
                            contentPadding = PaddingValues(4.dp)) { Text("Previous", fontSize = 12.sp) }
                        Button(onClick = { music.setPaused(!state.paused) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("musicPlayPause"),
                            contentPadding = PaddingValues(4.dp), shape = JournalActionShape) {
                            Text(if (state.paused) "Play" else "Pause")
                        }
                        OutlinedButton(onClick = music::nextTrack, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("musicNext"),
                            contentPadding = PaddingValues(4.dp)) { Text("Next", fontSize = 12.sp) }
                    }
                    Text("Music volume · ${state.volume}%", color = Forest, modifier = Modifier.testTag("musicVolumeLabel"))
                    Slider(value = state.volume.toFloat(), onValueChange = { music.setVolume(it.roundToInt()) },
                        valueRange = 0f..100f, modifier = Modifier.testTag("musicVolume"),
                        colors = SliderDefaults.colors(thumbColor = Forest, activeTrackColor = Forest, inactiveTrackColor = Color(0xFFD9DCC8)))
                    Text("Sound effects · ${state.effectsVolume}%", color = Forest,
                        modifier = Modifier.testTag("effectsVolumeLabel"))
                    Slider(value = state.effectsVolume.toFloat(), onValueChange = { music.setEffectsVolume(it.roundToInt()) },
                        valueRange = 0f..100f, modifier = Modifier.testTag("effectsVolume"),
                        colors = SliderDefaults.colors(thumbColor = Forest, activeTrackColor = Forest, inactiveTrackColor = Color(0xFFD9DCC8)))
                    OutlinedButton(onClick = { music.playCue(com.playereden.gridhunt.core.HuntCue.DISCOVERY) },
                        enabled = state.effectsVolume > 0, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("effectsPreview")) {
                        Text("Preview discovery sound")
                    }
                    Text("Playback order", color = Forest, fontWeight = FontWeight.Bold)
                    SoundtrackMode.values().forEach { mode ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = state.mode == mode, onClick = { music.setMode(mode) },
                                modifier = Modifier.testTag("musicMode_${mode.name}"))
                            Text(mode.label, color = Ink)
                        }
                    }
                }
            }
            Text("Choose a track", color = Forest, fontWeight = FontWeight.Bold)
            TabletopSoundtrack.tracks.forEach { track ->
                OutlinedButton(onClick = { music.selectTrack(track.id) }, shape = JournalActionShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("musicTrack_${track.id}")) {
                    Text((if (track == state.track) "✓  " else "") + track.title,
                        modifier = Modifier.weight(1f), color = Ink)
                }
            }
            Text("Shared with GridMates: Crossroads. Music plays locally when available.", color = Muted, fontSize = 12.sp)
        }
    }
}
