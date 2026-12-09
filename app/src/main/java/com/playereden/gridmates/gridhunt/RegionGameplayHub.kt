package com.playereden.gridmates.gridhunt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.gridhunt.core.CampaignChapter
import com.playereden.gridhunt.core.CampaignChapterStatus
import com.playereden.gridhunt.core.WorldDestination

/**
 * Catalog-driven regional hub. A preview host must supply its own isolated
 * navigation store and explicit gameplay callbacks. This is not a publication
 * switch and does not change existing Home or Adventure navigation.
 */
@Composable
internal fun RegionGameplayHub(
    navigation: WorldNavigationStore,
    destination: WorldDestination,
    onChapter: (CampaignChapter) -> Unit,
    onQuickPlay: (WorldDestination) -> Unit,
    onCustomPlay: (WorldDestination) -> Unit,
    onBack: () -> Unit
) {
    fun available() = navigation.choices().firstOrNull {
        it.destination == destination && it.unlocked
    }
    val choice = available()
    Column(
        Modifier.fillMaxSize().journalPaper()
            .statusBarsPadding().navigationBarsPadding().journalScroll()
            .padding(horizontal = 17.dp, vertical = 8.dp)
            .testTag("regionGameplayHub"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(destination.world.name, color = Ink, fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp)
                Text("Your regional adventures", color = Muted, fontSize = 12.sp)
            }
            TextButton(onClick = onBack,
                modifier = Modifier.heightIn(min = 48.dp).testTag("regionBack")) {
                Text("Atlas", color = Forest)
            }
        }
        if (choice == null) {
            Text("This region is unavailable. Return to the Atlas to choose another region.",
                color = Ink, fontSize = 14.sp, modifier = Modifier.testTag("regionUnavailable"))
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                RegionMapPortrait(destination.map,Modifier.size(100.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("${choice.completedChapters} of ${choice.chapters.size} chapters complete",
                        color = Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        modifier = Modifier.testTag("regionProgress"))
                    Text("${destination.map.cells.size} grid squares to explore",
                        color = Muted, fontSize = 12.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { available()?.destination?.let(onQuickPlay) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("regionQuickPlay"),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest), shape = JournalActionShape) {
                    Text("Quick Play")
                }
                Button(onClick = { available()?.destination?.let(onCustomPlay) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("regionCustomPlay"),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest), shape = JournalActionShape) {
                    Text("Custom Play")
                }
            }
            Text("Adventure", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            val chapters = destination.world.chapters.sortedBy { it.order }
            var selected by rememberSaveable(destination.world.id) {
                mutableIntStateOf(chapters.indexOfFirst { chapter ->
                    choice.chapters.any { it.chapterId == chapter.chapter.id &&
                        it.status == CampaignChapterStatus.IN_PROGRESS }
                }.takeIf { it >= 0 } ?: chapters.indexOfFirst { chapter ->
                    choice.chapters.any { it.chapterId == chapter.chapter.id &&
                        it.status == CampaignChapterStatus.READY }
                }.takeIf { it >= 0 } ?: 0)
            }
            val page = selected.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
            if (chapters.size > 1) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { selected = page - 1 }, enabled = page > 0,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("regionPrevious")) { Text("‹ Previous") }
                    Text("Chapter ${page + 1} of ${chapters.size}", color = Forest,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.weight(1f).testTag("regionChapterPage"))
                    TextButton(onClick = { selected = page + 1 }, enabled = page < chapters.lastIndex,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("regionNext")) { Text("Next ›") }
                }
            }
            chapters.getOrNull(page)?.let { chapter ->
                val progress = choice.chapters.first { it.chapterId == chapter.chapter.id }
                val locked = progress.status == CampaignChapterStatus.LOCKED
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp), border = JournalPanelBorder,
                    color = if (locked) Color(0xFFF3E9D2) else Color(0xFFE4EDDA)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("CHAPTER ${chapter.order + 1}", color = Forest,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(chapter.chapter.name, color = Ink,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(if (locked) "Complete prerequisite chapters to unlock"
                            else "${progress.completedObjectives} of ${progress.totalObjectives} objectives solved",
                            color = Muted, fontSize = 12.sp)
                        if (progress.everCompleted) {
                            Text("✓ Previously completed", color = Forest, fontSize = 12.sp,
                                modifier = Modifier.testTag("regionEarned_${chapter.chapter.id}"))
                        }
                        Button(
                            onClick = {
                                if (available() != null) {
                                    navigation.openChapter(destination.world.id,chapter.chapter.id)
                                        ?.takeIf { it == chapter }?.let(onChapter)
                                }
                            },
                            enabled = !locked,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .testTag("regionChapter_${chapter.chapter.id}"),
                            shape = JournalActionShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Forest)
                        ) {
                            Text(when (progress.status) {
                                CampaignChapterStatus.LOCKED -> "Locked"
                                CampaignChapterStatus.COMPLETE -> "Revisit chapter"
                                CampaignChapterStatus.IN_PROGRESS -> if (progress.everCompleted) "Continue replay" else "Continue chapter"
                                CampaignChapterStatus.READY -> if (progress.everCompleted) "Revisit chapter" else "Start chapter"
                            })
                        }
                    }
                }
            }

        }
    }
}
