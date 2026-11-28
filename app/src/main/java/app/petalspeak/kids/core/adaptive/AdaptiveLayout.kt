package app.petalspeak.kids.core.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Full 5-class Window Width Size system (Section 21.2):
 * Compact (<600dp), Medium (600-839dp), Expanded (840-1199dp),
 * Large (1200-1599dp), Extra Large (>=1600dp).
 */
enum class WidthSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
    LARGE,
    EXTRA_LARGE,
}

enum class HeightSizeClass {
    COMPACT, // <480dp (landscape phone / split screen)
    MEDIUM,  // 480-899dp
    EXPANDED, // >=900dp
}

data class AdaptiveLayoutInfo(
    val widthDp: Dp = 400.dp,
    val heightDp: Dp = 800.dp,
    val widthClass: WidthSizeClass = WidthSizeClass.COMPACT,
    val heightClass: HeightSizeClass = HeightSizeClass.MEDIUM,
) {
    val useNavigationRail: Boolean
        get() = widthClass != WidthSizeClass.COMPACT

    val useTwoPane: Boolean
        get() = widthClass >= WidthSizeClass.EXPANDED

    val isShortHeight: Boolean
        get() = heightClass == HeightSizeClass.COMPACT

    val gridColumns: Int
        get() = when (widthClass) {
            WidthSizeClass.COMPACT -> 1
            WidthSizeClass.MEDIUM -> 2
            WidthSizeClass.EXPANDED -> 3
            WidthSizeClass.LARGE -> 3
            WidthSizeClass.EXTRA_LARGE -> 4
        }

    val cardGridColumns: Int
        get() = when (widthClass) {
            WidthSizeClass.COMPACT -> 2
            WidthSizeClass.MEDIUM -> 3
            WidthSizeClass.EXPANDED -> 4
            WidthSizeClass.LARGE -> 4
            WidthSizeClass.EXTRA_LARGE -> 5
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

val LocalAdaptiveInfo = staticCompositionLocalOf { AdaptiveLayoutInfo() }

@Composable
fun currentAdaptiveInfo(): AdaptiveLayoutInfo = LocalAdaptiveInfo.current
