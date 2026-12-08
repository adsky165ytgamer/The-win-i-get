package com.healthindia360.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.healthindia360.app.data.ExerciseDefaults
import com.healthindia360.app.ui.theme.AmberAccent
import com.healthindia360.app.ui.theme.CobaltAccent
import com.healthindia360.app.ui.theme.CoralAccent
import com.healthindia360.app.ui.theme.CyanAccent
import com.healthindia360.app.ui.theme.EmeraldAccent
import com.healthindia360.app.ui.theme.IndigoAccent
import com.healthindia360.app.ui.theme.RimHighlightCyan
import com.healthindia360.app.ui.theme.TextMutedObsidian
import com.healthindia360.app.ui.theme.TextPrimaryObsidian
import com.healthindia360.app.ui.theme.TextSecondaryObsidian
import com.projectdown.stack.optimizer.AnimationBudget
import com.projectdown.stack.ui.LocalAdaptiveUiSpec
import com.projectdown.stack.ui.LocalDownAnimationEngine
import kotlinx.coroutines.launch
import java.util.Locale

private data class BentoTileSpec(
    val title: String,
    val primaryMetric: String,
    val subtitle: String,
    val progress: Float?,
    val accent: Color,
    val sheet: BentoSheet
)

private enum class DashboardJumpTarget(val label: String, val itemIndex: Int) {
    OVERVIEW("Overview", 1),
    BENTO_GRID("3x3 Bento", 2),
    FITNESS("Physical Fitness", 4),
    MEDICINE("Medicine", 6),
    AUDIT("Runtime Status", 8)
}

@Composable
fun HealthIndia360DashboardScreen(
    waterState: UiState,
    stepsState: StepsUiState,
    exerciseState: ExerciseUiState,
    sleepState: SleepUiState,
    insightsState: InsightsUiState,
    medicineState: MedicineUiState,
    demoModeEnabled: Boolean,
    onQuickAddWater: (Int) -> Unit,
    onQuickAddSteps: (Int) -> Unit,
    onQuickLogExercise: () -> Unit,
    onQuickMarkNextDose: () -> Unit,
    onOpenFeatureMenu: () -> Unit,
    onOpenSheet: (BentoSheet) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selectedJumpIndex by remember { mutableIntStateOf(0) }

    val totalBillInr = medicineState.bills.sumOf { it.amountInr }
    val takenDoses = medicineState.reminders.count { it.isTakenToday() }
    val sleepHoursFormatted = String.format(Locale.US, "%.1f hr", sleepState.summary.roundedHalfHours)
    val distanceKm = String.format(Locale.US, "%.1f km", stepsState.summary.distanceKm)

    val bentoTiles = listOf(
        BentoTileSpec(
            title = "Water",
            primaryMetric = "${waterState.summary.totalMl} mL",
            subtitle = "Goal ${waterState.summary.goalMl} mL",
            progress = (waterState.summary.progressPercent / 100f).coerceIn(0f, 1f),
            accent = CyanAccent,
            sheet = BentoSheet.WATER
        ),
        BentoTileSpec(
            title = "Steps",
            primaryMetric = "${stepsState.summary.totalSteps}",
            subtitle = "$distanceKm • ${stepsState.summary.goal}",
            progress = (stepsState.summary.progressPercent / 100f).coerceIn(0f, 1f),
            accent = EmeraldAccent,
            sheet = BentoSheet.STEPS
        ),
        BentoTileSpec(
            title = "Exercise",
            primaryMetric = "${exerciseState.summary.totalMinutes} min",
            subtitle = "Goal ${ExerciseDefaults.DEFAULT_GOAL_MINUTES} min",
            progress = (exerciseState.summary.totalMinutes.toFloat() / ExerciseDefaults.DEFAULT_GOAL_MINUTES.toFloat()).coerceIn(0f, 1f),
            accent = CoralAccent,
            sheet = BentoSheet.EXERCISE
        ),
        BentoTileSpec(
            title = "Sleep",
            primaryMetric = sleepHoursFormatted,
            subtitle = sleepState.summary.consistencyLabel,
            progress = sleepState.summary.progressRatio.coerceIn(0f, 1f),
            accent = IndigoAccent,
            sheet = BentoSheet.SLEEP
        ),
        BentoTileSpec(
            title = "OCR Scan",
            primaryMetric = "${medicineState.scannedMedicines.size} strips",
            subtitle = "Camera scanner",
            progress = null,
            accent = CobaltAccent,
            sheet = BentoSheet.OCR
        ),
        BentoTileSpec(
            title = "Bills",
            primaryMetric = "₹$totalBillInr",
            subtitle = "${medicineState.bills.size} itemized",
            progress = null,
            accent = AmberAccent,
            sheet = BentoSheet.BILLS
        ),
        BentoTileSpec(
            title = "Reminders",
            primaryMetric = "$takenDoses/${medicineState.reminders.size}",
            subtitle = "Doses today",
            progress = if (medicineState.reminders.isEmpty()) 0f
            else (takenDoses.toFloat() / medicineState.reminders.size).coerceIn(0f, 1f),
            accent = EmeraldAccent,
            sheet = BentoSheet.REMINDERS
        ),
        BentoTileSpec(
            title = "Pharmacies",
            primaryMetric = "Nearby",
            subtitle = "Hours & routes",
            progress = null,
            accent = CobaltAccent,
            sheet = BentoSheet.BILLS
        ),
        BentoTileSpec(
            title = "360° AI",
            primaryMetric = "${insightsState.report.readinessScore}/100",
            subtitle = insightsState.report.statusLabel,
            progress = (insightsState.report.readinessScore / 100f).coerceIn(0f, 1f),
            accent = CyanAccent,
            sheet = BentoSheet.INSIGHTS
        )
    )

    ObsidianBackdrop(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header_and_menu") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "HealthIndia360",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryObsidian
                                )
                                Text(
                                    text = if (demoModeEnabled) "Demo Mode Active • Project Down Stack"
                                    else "Project Down Stack • Real Mode",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (demoModeEnabled) AmberAccent else TextSecondaryObsidian
                                )
                            }
                            IconButton(onClick = onOpenFeatureMenu) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Open Settings & Feature Menu",
                                    tint = TextPrimaryObsidian
                                )
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(DashboardJumpTarget.entries) { idx, target ->
                                DashboardJumpChip(
                                    label = target.label,
                                    selected = selectedJumpIndex == idx,
                                    onClick = {
                                        selectedJumpIndex = idx
                                        scope.launch {
                                            listState.animateScrollToItem(target.itemIndex)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "hero_summary") {
                    HeroReadinessSection(
                        readinessScore = insightsState.report.readinessScore,
                        statusLabel = insightsState.report.statusLabel,
                        headline = insightsState.report.headline,
                        waterMl = waterState.summary.totalMl,
                        stepsCount = stepsState.summary.totalSteps,
                        exerciseMin = exerciseState.summary.totalMinutes,
                        sleepText = sleepHoursFormatted,
                        onOpenInsights = { onOpenSheet(BentoSheet.INSIGHTS) },
                        onOpenStreak = { onOpenSheet(BentoSheet.STREAK) }
                    )
                }

                item(key = "bento_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashboardSectionHeader(
                            title = "3×3 Command Bento",
                            subtitle = "Tap any tile to open its workspace",
                            accent = CyanAccent
                        )
                        BentoThreeByThreeGrid(
                            tiles = bentoTiles,
                            onTileClick = { sheet ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenSheet(sheet)
                            }
                        )
                    }
                }

                item(key = "fitness_header") {
                    DashboardSectionHeader(
                        title = "Physical Fitness",
                        subtitle = "Log real activity & inspect progress",
                        accent = EmeraldAccent
                    )
                }

                item(key = "fitness_controls") {
                    ObsidianGlassCard(accentRimColor = EmeraldAccent.copy(alpha = 0.5f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FitnessQuickRow(
                                title = "Water Hydration",
                                metric = "${waterState.summary.totalMl} / ${waterState.summary.goalMl} mL",
                                progress = (waterState.summary.progressPercent / 100f).coerceIn(0f, 1f),
                                accent = CyanAccent,
                                actions = {
                                    SpecularActionPill("+250 mL", CyanAccent, { onQuickAddWater(250) })
                                    SpecularActionPill("+500 mL", CyanAccent, { onQuickAddWater(500) })
                                    SpecularActionPill("Open", EmeraldAccent, { onOpenSheet(BentoSheet.WATER) })
                                }
                            )
                            FitnessQuickRow(
                                title = "Steps Counter",
                                metric = "${stepsState.summary.totalSteps} / ${stepsState.summary.goal} steps ($distanceKm)",
                                progress = (stepsState.summary.progressPercent / 100f).coerceIn(0f, 1f),
                                accent = EmeraldAccent,
                                actions = {
                                    SpecularActionPill("+1,000", EmeraldAccent, { onQuickAddSteps(1000) })
                                    SpecularActionPill("Open", CyanAccent, { onOpenSheet(BentoSheet.STEPS) })
                                }
                            )
                            FitnessQuickRow(
                                title = "Exercise",
                                metric = "${exerciseState.summary.totalMinutes} / ${ExerciseDefaults.DEFAULT_GOAL_MINUTES} min",
                                progress = (exerciseState.summary.totalMinutes.toFloat() / ExerciseDefaults.DEFAULT_GOAL_MINUTES.toFloat()).coerceIn(0f, 1f),
                                accent = CoralAccent,
                                actions = {
                                    SpecularActionPill("+20m Walk", CoralAccent, onQuickLogExercise)
                                    SpecularActionPill("Open", CyanAccent, { onOpenSheet(BentoSheet.EXERCISE) })
                                }
                            )
                            FitnessQuickRow(
                                title = "Sleep Recovery",
                                metric = "$sleepHoursFormatted • ${sleepState.summary.consistencyLabel}",
                                progress = sleepState.summary.progressRatio.coerceIn(0f, 1f),
                                accent = IndigoAccent,
                                actions = {
                                    SpecularActionPill("Log Sleep", IndigoAccent, { onOpenSheet(BentoSheet.SLEEP) })
                                }
                            )
                        }
                    }
                }

                item(key = "medicine_header") {
                    DashboardSectionHeader(
                        title = "Medicine & Care Vault",
                        subtitle = "Camera OCR scanner, bills, reminders & nearby pharmacies",
                        accent = CobaltAccent
                    )
                }

                item(key = "medicine_controls") {
                    ObsidianGlassCard(accentRimColor = CobaltAccent.copy(alpha = 0.55f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MedicineControlRow(
                                title = "OCR Strip Scan",
                                detail = "${medicineState.scannedMedicines.size} strip(s) saved • CameraX + ML Kit OCR",
                                accent = CobaltAccent,
                                primaryLabel = "Scan Strip",
                                onPrimary = { onOpenSheet(BentoSheet.OCR) }
                            )
                            MedicineControlRow(
                                title = "Medication Reminders",
                                detail = "$takenDoses / ${medicineState.reminders.size} doses taken today",
                                accent = EmeraldAccent,
                                primaryLabel = if (medicineState.reminders.any { !it.isTakenToday() }) "Mark Next" else "Manage",
                                onPrimary = {
                                    if (medicineState.reminders.any { !it.isTakenToday() }) {
                                        onQuickMarkNextDose()
                                    } else {
                                        onOpenSheet(BentoSheet.REMINDERS)
                                    }
                                }
                            )
                            MedicineControlRow(
                                title = "Bill Tracker",
                                detail = "${medicineState.bills.size} itemized bill(s) • Total ₹$totalBillInr",
                                accent = AmberAccent,
                                primaryLabel = "Manage Bills",
                                onPrimary = { onOpenSheet(BentoSheet.BILLS) }
                            )
                            MedicineControlRow(
                                title = "Nearby Pharmacies",
                                detail = "Open pharmacy locator, hours & map directions",
                                accent = CyanAccent,
                                primaryLabel = "Open Map List",
                                onPrimary = { onOpenSheet(BentoSheet.BILLS) }
                            )
                        }
                    }
                }

                item(key = "audit_header") {
                    DashboardSectionHeader(
                        title = "Runtime Status & Settings",
                        subtitle = "Project Down Stack telemetry & Demo Mode switch",
                        accent = AmberAccent
                    )
                }

                item(key = "audit_card") {
                    val uiSpec = LocalAdaptiveUiSpec.current
                    val anim = LocalDownAnimationEngine.current
                    ObsidianGlassCard(accentRimColor = AmberAccent.copy(alpha = 0.5f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (demoModeEnabled) "Mode: Demo" else "Mode: Real Base",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryObsidian
                                )
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (demoModeEnabled) AmberAccent else EmeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            TnumText(
                                text = "Animation Budget: ${anim.budget} (scale=${anim.effectiveScale}) • Nav: ${uiSpec?.systemBars?.navigationBarMode ?: "AUTO"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryObsidian,
                                maxLines = 2
                            )
                            TnumText(
                                text = "Screen: ${uiSpec?.screen?.formFactor ?: "ADAPTIVE"} • FontScale: ${uiSpec?.fontScale ?: 1.0f}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryObsidian
                            )
                            Spacer(Modifier.height(4.dp))
                            SpecularActionPill(
                                label = "Open Settings & Feature Menu",
                                accent = CyanAccent,
                                onClick = onOpenFeatureMenu,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroReadinessSection(
    readinessScore: Int,
    statusLabel: String,
    headline: String,
    waterMl: Int,
    stepsCount: Int,
    exerciseMin: Int,
    sleepText: String,
    onOpenInsights: () -> Unit,
    onOpenStreak: () -> Unit
) {
    val downAnim = LocalDownAnimationEngine.current
    val animatedScore by animateIntAsState(
        targetValue = readinessScore,
        animationSpec = if (downAnim.effectiveScale == 0f) snap() else tween(downAnim.durationMs(480)),
        label = "obsidian_hero_score"
    )
    val animatedRatio by animateFloatAsState(
        targetValue = (readinessScore / 100f).coerceIn(0f, 1f),
        animationSpec = if (downAnim.effectiveScale == 0f) snap()
        else if (downAnim.budget == AnimationBudget.REDUCED) tween(downAnim.durationMs(200))
        else spring(dampingRatio = 0.85f, stiffness = 260f),
        label = "obsidian_hero_ratio"
    )

    val pulseAlpha = if (downAnim.budget == AnimationBudget.FULL && downAnim.effectiveScale > 0f) {
        val pulse = rememberInfiniteTransition(label = "obsidian_pulse")
        val value by pulse.animateFloat(
            initialValue = 0.22f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(
                animation = tween(downAnim.durationMs(1600), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "obsidian_pulse_alpha"
        )
        value
    } else {
        0.32f
    }

    HeroGlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 9.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.10f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(CyanAccent, EmeraldAccent, IndigoAccent, CyanAccent)),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedRatio,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = RimHighlightCyan.copy(alpha = pulseAlpha * 0.25f),
                        radius = size.minDimension / 2.6f
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TnumText(
                        text = "$animatedScore",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryObsidian
                    )
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedObsidian
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = statusLabel.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
                Text(
                    text = headline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimaryObsidian,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpecularActionPill("AI Insights", CyanAccent, onOpenInsights)
                    SpecularActionPill("7-Day Streak", AmberAccent, onOpenStreak)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SnapshotPill("Water", "${waterMl}mL", CyanAccent, Modifier.weight(1f))
            SnapshotPill("Steps", "$stepsCount", EmeraldAccent, Modifier.weight(1f))
            SnapshotPill("Exercise", "${exerciseMin}m", CoralAccent, Modifier.weight(1f))
            SnapshotPill("Sleep", sleepText, IndigoAccent, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SnapshotPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x6606080D))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMutedObsidian,
            maxLines = 1
        )
        TnumText(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}

@Composable
private fun BentoThreeByThreeGrid(
    tiles: List<BentoTileSpec>,
    onTileClick: (BentoSheet) -> Unit
) {
    val rows = tiles.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTiles.forEach { tile ->
                    ObsidianGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(126.dp),
                        accentRimColor = tile.accent.copy(alpha = 0.60f),
                        padding = 12.dp,
                        onClick = { onTileClick(tile.sheet) }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = tile.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Column {
                                TnumText(
                                    text = tile.primaryMetric,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryObsidian
                                )
                                TnumText(
                                    text = tile.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondaryObsidian
                                )
                            }
                            if (tile.progress != null) {
                                LinearProgressIndicator(
                                    progress = { tile.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = tile.accent,
                                    trackColor = Color.White.copy(alpha = 0.08f)
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = tile.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FitnessQuickRow(
    title: String,
    metric: String,
    progress: Float,
    accent: Color,
    actions: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimaryObsidian
            )
            TnumText(
                text = metric,
                style = MaterialTheme.typography.bodySmall,
                color = accent
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = accent,
            trackColor = Color.White.copy(alpha = 0.08f)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            actions()
        }
    }
}

@Composable
private fun MedicineControlRow(
    title: String,
    detail: String,
    accent: Color,
    primaryLabel: String,
    onPrimary: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimaryObsidian
            )
            TnumText(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryObsidian,
                maxLines = 2
            )
        }
        SpecularActionPill(primaryLabel, accent, onPrimary)
    }
}
