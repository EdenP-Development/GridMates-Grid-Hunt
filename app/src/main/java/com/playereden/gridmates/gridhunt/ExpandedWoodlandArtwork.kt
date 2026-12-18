package com.playereden.gridmates.gridhunt

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

/** Canonical landmark identity only; never depends on the active puzzle target.
 * GH-V68-N9A: 20 storybook landmark images for expanded search maps only.
 * Classic woodland artwork, coordinates, and identities remain unchanged.
 */
internal val expandedWoodlandResources = mapOf(
    "mushroom-nook" to R.drawable.gh_story_mushroom_nook,
    "buttercup-glade" to R.drawable.gh_story_buttercup_glade,
    "acorn-nook" to R.drawable.gh_story_acorn_nook,
    "old-waystone" to R.drawable.gh_story_old_waystone,
    "forked-oak" to R.drawable.gh_story_forked_oak,
    "stone-arch" to R.drawable.gh_story_stone_arch,
    "wooden-bridge" to R.drawable.gh_story_wooden_bridge,
    "reed-pool" to R.drawable.gh_story_reed_pool,
    "survey-cabin" to R.drawable.gh_story_survey_cabin,
    "fallen-log" to R.drawable.gh_story_fallen_log,
    "fern-patch" to R.drawable.gh_story_fern_patch,
    "stone-cairn" to R.drawable.gh_story_stone_cairn,
    "lookout" to R.drawable.gh_story_lookout,
    "trail-shelter" to R.drawable.gh_story_trail_shelter,
    "round-pond" to R.drawable.gh_story_round_pond,
    "split-boulder" to R.drawable.gh_story_split_boulder,
    "wildflower-bank" to R.drawable.gh_story_wildflower_bank,
    "trail-gate" to R.drawable.gh_story_trail_gate,
    "hollow-stump" to R.drawable.gh_story_hollow_stump,
    "water-wheel" to R.drawable.gh_story_water_wheel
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
