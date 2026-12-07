package app.zabanino.kids.core.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WidthSizeClass {
    COMPACT,      // < 600dp (phones, portrait)
    MEDIUM,       // 600dp .. 839dp (small tablets, unfolded inner screens)
    EXPANDED,     // 840dp .. 1199dp (tablets, landscape phones/foldables)
    LARGE,        // 1200dp .. 1599dp (large tablets, Chromebooks)
    EXTRA_LARGE,  // >= 1600dp (desktop windows)
}

enum class HeightSizeClass {
    COMPACT,      // < 480dp (landscape phones)
    MEDIUM,       // 480dp .. 899dp
    EXPANDED,     // >= 900dp
}

data class AdaptiveLayoutInfo(
    val widthDp: Dp = 412.dp,
    val heightDp: Dp = 892.dp,
    val widthClass: WidthSizeClass = WidthSizeClass.COMPACT,
    val heightClass: HeightSizeClass = HeightSizeClass.MEDIUM,
) {
    /** Narrow phones (< 380dp such as 320dp or 360dp Samsung Galaxy devices). */
    val isNarrowPhone: Boolean
        get() = widthDp < 380.dp

    val horizontalPadding: Dp
        get() = if (isNarrowPhone) 12.dp else 16.dp

    val useNavigationRail: Boolean
        get() = widthClass != WidthSizeClass.COMPACT

    val useTwoPane: Boolean
        get() = widthClass in setOf(WidthSizeClass.EXPANDED, WidthSizeClass.LARGE, WidthSizeClass.EXTRA_LARGE)

    val gridColumns: Int
        get() = when (widthClass) {
            WidthSizeClass.COMPACT -> 1
            WidthSizeClass.MEDIUM -> 2
            WidthSizeClass.EXPANDED -> 3
            WidthSizeClass.LARGE, WidthSizeClass.EXTRA_LARGE -> 4
        }

    /** Wide cards on phones reduce dead vertical space while preserving readable full-width content. */
    val cardAspectRatio: Float
        get() = if (widthClass == WidthSizeClass.COMPACT) 1.3f else 1f

    val cardGridColumns: Int
        get() = when (widthClass) {
            // Persian descriptions need breathing room on compact phones; prefer a single column until cards can remain roughly 180dp wide.
            WidthSizeClass.COMPACT -> if (widthDp < 420.dp) 1 else 2
            WidthSizeClass.MEDIUM -> 3
            WidthSizeClass.EXPANDED -> 4
            WidthSizeClass.LARGE, WidthSizeClass.EXTRA_LARGE -> 5
        }
}

fun calculateAdaptiveLayoutInfo(widthDp: Dp, heightDp: Dp): AdaptiveLayoutInfo {
    val wClass = when {
        widthDp < 600.dp -> WidthSizeClass.COMPACT
        widthDp < 840.dp -> WidthSizeClass.MEDIUM
        widthDp < 1200.dp -> WidthSizeClass.EXPANDED
        widthDp < 1600.dp -> WidthSizeClass.LARGE
        else -> WidthSizeClass.EXTRA_LARGE
    }
    val hClass = when {
        heightDp < 480.dp -> HeightSizeClass.COMPACT
        heightDp < 900.dp -> HeightSizeClass.MEDIUM
        else -> HeightSizeClass.EXPANDED
    }
    return AdaptiveLayoutInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = wClass,
        heightClass = hClass,
    )
}

val LocalAdaptiveInfo = compositionLocalOf { AdaptiveLayoutInfo() }

@Composable
fun currentAdaptiveInfo(): AdaptiveLayoutInfo = LocalAdaptiveInfo.current
