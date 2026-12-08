package com.projectdown.stack.ui

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.projectdown.stack.optimizer.AnimationBudget
import com.projectdown.stack.optimizer.DownOptimizer

data class AdaptiveUiSpec(
    val animationBudget: AnimationBudget,
    val animationEngine: DownAnimationEngine,
    val systemBars: SystemBarsSpec,
    val font: FontMetricsSpec,
    val screen: ScreenMetricsSpec
) {
    val widthSizeClass: WindowWidthSizeClass get() = screen.widthSizeClass
    val fontScale: Float get() = font.fontScale
    val isLargeFontScale: Boolean get() = font.isLargeFontScale
    val recommendedColumns: Int get() = screen.recommendedColumns
}

val LocalAdaptiveUiSpec = staticCompositionLocalOf<AdaptiveUiSpec?> { null }

@Composable
fun DownAdaptiveRoot(
    windowSizeClass: WindowSizeClass,
    optimizer: DownOptimizer,
    systemAnimatorScale: Float = 1.0f,
    isEdgeToEdgeEnforced: Boolean = true,
    content: @Composable (AdaptiveUiSpec) -> Unit
) {
    val optConfig by optimizer.config.collectAsState()
    val systemBars = DisplayEnvironmentEngine.rememberSystemBarsSpec(isEdgeToEdgeEnforced)
    val fontMetrics = DisplayEnvironmentEngine.rememberFontMetricsSpec()
    val screenMetrics = DisplayEnvironmentEngine.rememberScreenMetricsSpec(windowSizeClass)
    val animationEngine = remember(optConfig.animationBudget, systemAnimatorScale) {
        DownAnimationEngine(optConfig.animationBudget, systemAnimatorScale)
    }

    val spec = AdaptiveUiSpec(
        animationBudget = optConfig.animationBudget,
        animationEngine = animationEngine,
        systemBars = systemBars,
        font = fontMetrics,
        screen = screenMetrics
    )

    CompositionLocalProvider(
        LocalDownAnimationEngine provides animationEngine,
        LocalAdaptiveUiSpec provides spec
    ) {
        content(spec)
    }
}
