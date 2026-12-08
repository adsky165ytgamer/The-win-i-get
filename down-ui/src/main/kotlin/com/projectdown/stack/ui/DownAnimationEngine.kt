package com.projectdown.stack.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.projectdown.stack.optimizer.AnimationBudget

enum class DownAnimatedRole {
    SCREEN_TRANSITION,
    POPUP_MENU,
    DIALOG_OR_SHEET,
    CARD_OR_SECTION,
    STATE_CONTENT
}

class DownAnimationEngine(
    val budget: AnimationBudget,
    val systemScale: Float = 1.0f
) {
    val effectiveScale: Float = when {
        systemScale <= 0f || budget == AnimationBudget.NONE -> 0f
        budget == AnimationBudget.REDUCED -> (systemScale * 0.55f).coerceIn(0.25f, 0.7f)
        else -> systemScale.coerceIn(0.5f, 1.5f)
    }

    fun durationMs(baseMs: Int): Int =
        if (effectiveScale == 0f) 0 else (baseMs * effectiveScale).toInt().coerceAtLeast(50)

    fun sizeSpec(): FiniteAnimationSpec<IntSize> = when {
        effectiveScale == 0f -> snap()
        budget == AnimationBudget.REDUCED -> tween(durationMillis = durationMs(140))
        else -> spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    fun enterTransition(role: DownAnimatedRole): EnterTransition {
        if (effectiveScale == 0f) return EnterTransition.None
        return when (role) {
            DownAnimatedRole.POPUP_MENU -> {
                val ms = durationMs(160)
                fadeIn(tween(ms)) + scaleIn(
                    initialScale = if (budget == AnimationBudget.REDUCED) 0.96f else 0.88f,
                    transformOrigin = TransformOrigin(1f, 0f),
                    animationSpec = tween(ms)
                )
            }
            DownAnimatedRole.DIALOG_OR_SHEET -> {
                val ms = durationMs(220)
                fadeIn(tween(ms)) + scaleIn(initialScale = 0.92f, animationSpec = tween(ms))
            }
            DownAnimatedRole.SCREEN_TRANSITION -> {
                val ms = durationMs(260)
                fadeIn(tween(ms)) + slideInVertically(tween(ms)) { it / 12 }
            }
            DownAnimatedRole.CARD_OR_SECTION -> {
                val ms = durationMs(200)
                fadeIn(tween(ms)) + expandVertically(tween(ms))
            }
            DownAnimatedRole.STATE_CONTENT -> {
                val ms = durationMs(180)
                fadeIn(tween(ms))
            }
        }
    }

    fun exitTransition(role: DownAnimatedRole): ExitTransition {
        if (effectiveScale == 0f) return ExitTransition.None
        return when (role) {
            DownAnimatedRole.POPUP_MENU -> {
                val ms = durationMs(110)
                fadeOut(tween(ms)) + scaleOut(
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(1f, 0f),
                    animationSpec = tween(ms)
                )
            }
            DownAnimatedRole.DIALOG_OR_SHEET -> {
                val ms = durationMs(150)
                fadeOut(tween(ms)) + scaleOut(targetScale = 0.94f, animationSpec = tween(ms))
            }
            DownAnimatedRole.SCREEN_TRANSITION -> {
                val ms = durationMs(180)
                fadeOut(tween(ms)) + slideOutVertically(tween(ms)) { -it / 16 }
            }
            DownAnimatedRole.CARD_OR_SECTION -> {
                val ms = durationMs(150)
                fadeOut(tween(ms)) + shrinkVertically(tween(ms))
            }
            DownAnimatedRole.STATE_CONTENT -> {
                val ms = durationMs(120)
                fadeOut(tween(ms))
            }
        }
    }

    fun <S> contentTransform(): AnimatedContentTransitionScope<S>.() -> ContentTransform = {
        enterTransition(DownAnimatedRole.STATE_CONTENT) togetherWith
            exitTransition(DownAnimatedRole.STATE_CONTENT)
    }
}

val LocalDownAnimationEngine = staticCompositionLocalOf {
    DownAnimationEngine(AnimationBudget.FULL, 1.0f)
}

fun Modifier.downAutoAnimate(): Modifier = composed {
    val engine = LocalDownAnimationEngine.current
    animateContentSize(animationSpec = engine.sizeSpec())
}

@Composable
fun DownAnimatedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val engine = LocalDownAnimationEngine.current
    val visibleState = remember { MutableTransitionState(false) }
    LaunchedEffect(Unit) { visibleState.targetState = true }

    AnimatedVisibility(
        visibleState = visibleState,
        enter = engine.enterTransition(DownAnimatedRole.CARD_OR_SECTION),
        exit = engine.exitTransition(DownAnimatedRole.CARD_OR_SECTION)
    ) {
        Card(modifier = modifier.downAutoAnimate()) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
fun DownPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val engine = LocalDownAnimationEngine.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.downAutoAnimate()
    ) {
        val visibleState = remember { MutableTransitionState(false) }
        LaunchedEffect(expanded) { visibleState.targetState = expanded }

        AnimatedVisibility(
            visibleState = visibleState,
            enter = engine.enterTransition(DownAnimatedRole.POPUP_MENU),
            exit = engine.exitTransition(DownAnimatedRole.POPUP_MENU)
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun <T> DownAnimatedContent(
    targetState: T,
    modifier: Modifier = Modifier,
    label: String = "DownAnimatedContent",
    content: @Composable (T) -> Unit
) {
    val engine = LocalDownAnimationEngine.current
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = engine.contentTransform(),
        label = label
    ) { state ->
        content(state)
    }
}
