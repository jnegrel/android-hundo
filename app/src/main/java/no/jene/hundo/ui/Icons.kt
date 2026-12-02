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
)

/** Platform icons, by platform name as written in the game files. */
private val platformIcons: Map<String, Int> = mapOf(
    "Nintendo DS" to R.drawable.ic_platform_dual_screen,
    "Nintendo 3DS" to R.drawable.ic_platform_dual_screen,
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
