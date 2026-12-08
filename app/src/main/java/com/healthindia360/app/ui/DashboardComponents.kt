package com.healthindia360.app.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.healthindia360.app.ui.theme.BentoTileShape
import com.healthindia360.app.ui.theme.CyanAccent
import com.healthindia360.app.ui.theme.EmeraldAccent
import com.healthindia360.app.ui.theme.GlassCardBottom
import com.healthindia360.app.ui.theme.GlassCardTop
import com.healthindia360.app.ui.theme.HeroShape
import com.healthindia360.app.ui.theme.IndigoAccent
import com.healthindia360.app.ui.theme.ObsidianBottom
import com.healthindia360.app.ui.theme.ObsidianRadialGlow
import com.healthindia360.app.ui.theme.ObsidianTop
import com.healthindia360.app.ui.theme.PillShape
import com.healthindia360.app.ui.theme.RimHighlightCyan
import com.healthindia360.app.ui.theme.RimHighlightTopLeft
import com.healthindia360.app.ui.theme.RimTransparent
import com.healthindia360.app.ui.theme.TextMutedObsidian
import com.healthindia360.app.ui.theme.TextPrimaryObsidian
import com.healthindia360.app.ui.theme.TextSecondaryObsidian
import com.projectdown.stack.optimizer.AnimationBudget
import com.projectdown.stack.ui.LocalDownAnimationEngine

/**
 * Deep obsidian/carbon backdrop with a subtle top-left radial cyan glow.
 */
@Composable
fun ObsidianBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ObsidianTop, ObsidianBottom))
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ObsidianRadialGlow, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.maxDimension * 0.55f
                )
            },
        content = content
    )
}

/**
 * Glassmorphic elevated card with top-left directional specular rim highlight
 * and Project Down animation-budget awareness.
 */
@Composable
fun ObsidianGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = BentoTileShape,
    accentRimColor: Color = RimHighlightTopLeft,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val downAnim = LocalDownAnimationEngine.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        animationSpec = when {
            downAnim.effectiveScale == 0f -> snap()
            downAnim.budget == AnimationBudget.REDUCED -> tween(downAnim.durationMs(90))
            else -> spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "glass_press_scale"
    )

    val cardModifier = modifier
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .clip(shape)
        .background(
            Brush.verticalGradient(listOf(GlassCardTop, GlassCardBottom))
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(accentRimColor, accentRimColor.copy(alpha = 0.14f), RimTransparent),
                start = Offset.Zero,
                end = Offset(520f, 520f)
            ),
            shape = shape
        )
        .let { base ->
            if (onClick != null) {
                base.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
            } else {
                base
            }
        }
        .animateContentSize(animationSpec = downAnim.sizeSpec())
        .padding(padding)

    Column(modifier = cardModifier, content = content)
}

/**
 * Rich multi-stop dark indigo-cyan / emerald-teal hero card with specular rim lighting.
 */
@Composable
fun HeroGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val downAnim = LocalDownAnimationEngine.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0E1D38),
                        Color(0xFF0B2534),
                        Color(0xFF10192B)
                    ),
                    start = Offset.Zero,
                    end = Offset(900f, 650f)
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(RimHighlightCyan, IndigoAccent.copy(alpha = 0.25f), RimTransparent),
                    start = Offset.Zero,
                    end = Offset(700f, 500f)
                ),
                shape = HeroShape
            )
            .animateContentSize(animationSpec = downAnim.sizeSpec())
            .padding(20.dp),
        content = content
    )
}

/**
 * Tabular-numeral text (`tnum`) so counters, timers, step counts, and bills never jitter.
 */
@Composable
fun TnumText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = TextPrimaryObsidian,
    fontWeight: FontWeight? = null,
    maxLines: Int = 1
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = style.copy(fontFeatureSettings = "tnum")
    )
}

@Composable
fun SpecularActionPill(
    label: String,
    accent: Color = CyanAccent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(accent.copy(alpha = 0.16f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.55f), Color.Transparent)
                ),
                shape = PillShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimaryObsidian,
            maxLines = 1
        )
    }
}

@Composable
fun DashboardJumpChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) CyanAccent.copy(alpha = 0.20f) else Color(0x99111827)
    val rim = if (selected) CyanAccent.copy(alpha = 0.70f) else RimHighlightTopLeft.copy(alpha = 0.25f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, rim, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) TextPrimaryObsidian else TextSecondaryObsidian,
            maxLines = 1
        )
    }
}

@Composable
fun DashboardSectionHeader(
    title: String,
    subtitle: String,
    accent: Color = EmeraldAccent,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryObsidian
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMutedObsidian
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}
