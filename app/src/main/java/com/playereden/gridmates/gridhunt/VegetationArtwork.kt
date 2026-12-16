package com.playereden.gridmates.gridhunt

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

/** Decorative candidate assets only, never canonical puzzle landmark identities. */
internal enum class VegetationArtwork(val resourceId: Int, val visibleWidth: Int, val visibleHeight: Int, private val centerY: Int) {
    FERN(R.drawable.gh_story_env_fern, 448, 226, 367),
    YOUNG_PINE(R.drawable.gh_story_env_pine, 398, 448, 256),
    MATURE_PINE(R.drawable.gh_story_env_pine, 398, 448, 256),
    MATURE_OAK(R.drawable.gh_story_env_broadleaf, 448, 387, 286),
    FLOWERING_SHRUB(R.drawable.gh_story_env_flowering_shrub, 448, 326, 317),
    GROUND_FLOWERS(R.drawable.gh_story_env_grass, 448, 253, 353),
    YOUNG_OAK(R.drawable.gh_story_env_broadleaf, 448, 387, 286),
    AUTUMN_BROADLEAF(R.drawable.gh_story_env_broadleaf, 448, 387, 286),
    BERRY_SHRUB(R.drawable.gh_story_env_berry_shrub, 448, 322, 319);

    // Center of the verified alpha bounds, not center of the padded canvas.
    val anchorX: Float get() = 0.5f
    val anchorY: Float get() = centerY / 512f
}

/** Call only from the illustrated map path once placement is enabled. */
@Composable
internal fun vegetationBitmaps(): Map<VegetationArtwork, ImageBitmap> {
    val result = mutableMapOf<VegetationArtwork, ImageBitmap>()
    for (artwork in VegetationArtwork.entries) {
        result[artwork] = ImageBitmap.imageResource(artwork.resourceId)
    }
    return result
}
