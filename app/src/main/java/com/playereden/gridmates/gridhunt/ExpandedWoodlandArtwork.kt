package com.playereden.gridmates.gridhunt

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

/** Canonical landmark identity only; never depends on the active puzzle target. */
internal val expandedWoodlandResources = mapOf(
    "forked-oak" to R.drawable.gh_search_forked_oak,
    "stone-arch" to R.drawable.gh_search_stone_arch,
    "wooden-bridge" to R.drawable.gh_search_wooden_bridge,
    "reed-pool" to R.drawable.gh_search_reed_pool,
    "survey-cabin" to R.drawable.gh_search_survey_cabin,
    "fallen-log" to R.drawable.gh_search_fallen_log,
    "fern-patch" to R.drawable.gh_search_fern_patch,
    "stone-cairn" to R.drawable.gh_search_stone_cairn,
    "lookout" to R.drawable.gh_search_lookout,
    "trail-shelter" to R.drawable.gh_search_trail_shelter,
    "round-pond" to R.drawable.gh_search_round_pond,
    "split-boulder" to R.drawable.gh_search_split_boulder,
    "wildflower-bank" to R.drawable.gh_search_wildflower_bank,
    "trail-gate" to R.drawable.gh_search_trail_gate,
    "hollow-stump" to R.drawable.gh_search_hollow_stump,
    "water-wheel" to R.drawable.gh_search_water_wheel
)

@Composable
internal fun expandedWoodlandBitmap(id: String): ImageBitmap? {
    val resource = expandedWoodlandResources[id] ?: return null
    return ImageBitmap.imageResource(resource)
}

@Composable
internal fun expandedWoodlandBitmaps(ids: List<String>): Map<String, ImageBitmap> {
    val result = mutableMapOf<String, ImageBitmap>()
    for (id in ids) {
        expandedWoodlandBitmap(id)?.let { result[id] = it }
    }
    return result
}
