package no.jene.hundo.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.jene.hundo.R
import no.jene.hundo.data.Category

// Icons are original single-colour drawings (res/drawable/ic_cat_*, ic_platform_*).
// The lists are explicit (no lookup by name at run time) so the release build keeps them.

/** Category icons, by the name used in the game files' "icon" field. */
val categoryIcons: Map<String, Int> = mapOf(
    "heart" to R.drawable.ic_cat_heart,
    "drop" to R.drawable.ic_cat_drop,
    "map" to R.drawable.ic_cat_map,
    "frog" to R.drawable.ic_cat_frog,
    "anchor" to R.drawable.ic_cat_anchor,
    "star" to R.drawable.ic_cat_star,
    "spider" to R.drawable.ic_cat_spider,
    "heart-piece" to R.drawable.ic_cat_heart_piece,
    "bottle" to R.drawable.ic_cat_bottle,
    "tank" to R.drawable.ic_cat_tank,
    "missile" to R.drawable.ic_cat_missile,
    "bolt" to R.drawable.ic_cat_bolt,
    "beam" to R.drawable.ic_cat_beam,
    "crystal" to R.drawable.ic_cat_crystal,
    "ghost" to R.drawable.ic_cat_ghost,
)

/** Platform icons, by platform name as written in the game files. */
private val platformIcons: Map<String, Int> = mapOf(
    "Nintendo DS" to R.drawable.ic_platform_dual_screen,
    "Nintendo 3DS" to R.drawable.ic_platform_dual_screen,
    "Nintendo 64" to R.drawable.ic_platform_cartridge,
    "Nintendo Switch" to R.drawable.ic_platform_hybrid,
    "Nintendo Switch 2" to R.drawable.ic_platform_hybrid,
    "Super Nintendo" to R.drawable.ic_platform_cartridge,
    "NES" to R.drawable.ic_platform_cartridge,
)

@DrawableRes
fun platformIcon(platform: String): Int = platformIcons[platform] ?: R.drawable.ic_platform_generic

@Composable
fun CategoryIcon(category: Category, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Icon(
        painter = painterResource(categoryIcons[category.icon] ?: R.drawable.ic_cat_star),
        contentDescription = null,
        tint = category.color?.let { Color(it) } ?: MaterialTheme.colorScheme.primary,
        modifier = modifier.size(size),
    )
}

@Composable
fun PlatformIcon(platform: String, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Icon(
        painter = painterResource(platformIcon(platform)),
        contentDescription = platform,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.size(size),
    )
}
