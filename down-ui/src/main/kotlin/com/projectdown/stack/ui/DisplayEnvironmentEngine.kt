package com.projectdown.stack.ui

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

enum class NavigationBarMode {
    GESTURE,
    THREE_BUTTON,
    TWO_BUTTON,
    HIDDEN
}

enum class ScreenFormFactor {
    COMPACT_PHONE,
    LARGE_PHONE,
    TABLET_OR_FOLDABLE,
    EXPANDED_DESKTOP
}

data class SystemBarsSpec(
    val navigationBarMode: NavigationBarMode,
    val isEdgeToEdgeActive: Boolean,
    val statusBarHeightDp: Dp,
    val navigationBarHeightDp: Dp,
    val cutoutTopDp: Dp,
    val isImeVisible: Boolean
)

data class FontMetricsSpec(
    val fontScale: Float,
    val isLargeFontScale: Boolean,
    val fontWeightAdjustment: Int,
    val isAccessibilityBoldText: Boolean
)

data class ScreenMetricsSpec(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass,
    val formFactor: ScreenFormFactor,
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val smallestScreenWidthDp: Int,
    val density: Float,
    val densityDpi: Int,
    val isLandscape: Boolean,
    val recommendedColumns: Int,
    val useNavigationRail: Boolean
)

object DisplayEnvironmentEngine {

    fun enforceEdgeToEdge(activity: ComponentActivity) {
        activity.enableEdgeToEdge()
    }

    fun detectSystemNavModeSetting(context: Context): NavigationBarMode {
        val mode = runCatching {
            Settings.Secure.getInt(context.contentResolver, "navigation_mode", 0)
        }.getOrDefault(0)
        return when (mode) {
            2 -> NavigationBarMode.GESTURE
            1 -> NavigationBarMode.TWO_BUTTON
            else -> NavigationBarMode.THREE_BUTTON
        }
    }

    @Composable
    fun rememberSystemBarsSpec(isEdgeToEdgeEnforced: Boolean = true): SystemBarsSpec {
        val context = LocalContext.current
        val density = LocalDensity.current

        val navBottomPx = WindowInsets.navigationBars.getBottom(density)
        val tappableBottomPx = WindowInsets.tappableElement.getBottom(density)
        val statusTopPx = WindowInsets.statusBars.getTop(density)
        val cutoutTopPx = WindowInsets.displayCutout.getTop(density)
        val imeBottomPx = WindowInsets.ime.getBottom(density)

        val navMode = when {
            navBottomPx == 0 -> detectSystemNavModeSetting(context)
            tappableBottomPx == 0 && navBottomPx > 0 -> NavigationBarMode.GESTURE
            tappableBottomPx > 0 -> NavigationBarMode.THREE_BUTTON
            else -> NavigationBarMode.HIDDEN
        }

        val edgeToEdgeActive = isEdgeToEdgeEnforced || Build.VERSION.SDK_INT >= 35

        return with(density) {
            SystemBarsSpec(
                navigationBarMode = navMode,
                isEdgeToEdgeActive = edgeToEdgeActive,
                statusBarHeightDp = statusTopPx.toDp(),
                navigationBarHeightDp = navBottomPx.toDp(),
                cutoutTopDp = cutoutTopPx.toDp(),
                isImeVisible = imeBottomPx > navBottomPx
            )
        }
    }

    @Composable
    fun rememberFontMetricsSpec(): FontMetricsSpec {
        val config = LocalConfiguration.current
        val weightAdj = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            config.fontWeightAdjustment
        } else {
            0
        }
        return FontMetricsSpec(
            fontScale = config.fontScale,
            isLargeFontScale = config.fontScale >= 1.3f,
            fontWeightAdjustment = weightAdj,
            isAccessibilityBoldText = weightAdj > 0
        )
    }

    @Composable
    fun rememberScreenMetricsSpec(windowSizeClass: WindowSizeClass): ScreenMetricsSpec {
        val config = LocalConfiguration.current
        val density = LocalDensity.current

        val formFactor = when (windowSizeClass.widthSizeClass) {
            WindowWidthSizeClass.Compact ->
                if (config.screenWidthDp < 360) ScreenFormFactor.COMPACT_PHONE
                else ScreenFormFactor.LARGE_PHONE
            WindowWidthSizeClass.Medium -> ScreenFormFactor.TABLET_OR_FOLDABLE
            WindowWidthSizeClass.Expanded -> ScreenFormFactor.EXPANDED_DESKTOP
            else -> ScreenFormFactor.LARGE_PHONE
        }

        val columns = when (windowSizeClass.widthSizeClass) {
            WindowWidthSizeClass.Compact -> 1
            WindowWidthSizeClass.Medium -> 2
            WindowWidthSizeClass.Expanded -> 3
            else -> 1
        }

        return ScreenMetricsSpec(
            widthSizeClass = windowSizeClass.widthSizeClass,
            heightSizeClass = windowSizeClass.heightSizeClass,
            formFactor = formFactor,
            screenWidthDp = config.screenWidthDp,
            screenHeightDp = config.screenHeightDp,
            smallestScreenWidthDp = config.smallestScreenWidthDp,
            density = density.density,
            densityDpi = config.densityDpi,
            isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE,
            recommendedColumns = columns,
            useNavigationRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
        )
    }
}
