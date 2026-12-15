package com.playereden.gridmates.gridhunt

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

/** Decorative candidate assets only, never canonical puzzle landmark identities. */
internal enum class VegetationArtwork(val resourceId: Int, val visibleWidth: Int, val visibleHeight: Int) {
    FERN(R.drawable.gh_veg_fern_cluster, 403, 289),
    YOUNG_PINE(R.drawable.gh_veg_young_pine, 227, 351),
    MATURE_PINE(R.drawable.gh_veg_mature_pine, 312, 448),
    MATURE_OAK(R.drawable.gh_veg_mature_oak, 448, 426),
    FLOWERING_SHRUB(R.drawable.gh_veg_flowering_shrub, 356, 290),
    GROUND_FLOWERS(R.drawable.gh_veg_ground_flowers, 412, 263),
    YOUNG_OAK(R.drawable.gh_veg_young_oak, 252, 336),
    AUTUMN_BROADLEAF(R.drawable.gh_veg_autumn_broadleaf, 334, 374),
    BERRY_SHRUB(R.drawable.gh_veg_berry_shrub, 362, 273);

    // All candidates use an unchanged 512px canvas and a 480px bottom alpha bound.
    val anchorX: Float get() = 0.5f
    val anchorY: Float get() = 480f / 512f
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
