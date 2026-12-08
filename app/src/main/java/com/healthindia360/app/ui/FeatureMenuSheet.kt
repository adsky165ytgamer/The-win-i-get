package com.healthindia360.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.healthindia360.app.data.ExerciseDefaults
import com.healthindia360.app.data.SleepMath
import com.healthindia360.app.ui.theme.AmberAccent
import com.healthindia360.app.ui.theme.CobaltAccent
import com.healthindia360.app.ui.theme.CoralAccent
import com.healthindia360.app.ui.theme.CyanAccent
import com.healthindia360.app.ui.theme.EmeraldAccent
import com.healthindia360.app.ui.theme.GlassCardTop
import com.healthindia360.app.ui.theme.IndigoAccent
import com.healthindia360.app.ui.theme.TextPrimaryObsidian
import com.healthindia360.app.ui.theme.TextSecondaryObsidian

data class FeatureMenuItem(
    val title: String,
    val category: String,
    val liveStatus: String,
    val accent: Color,
    val targetSheet: BentoSheet
)

/**
 * Scrollable settings & feature inspection menu.
 * Includes the live Demo Mode toggle (switches cleanly between Real Base and Demo Mode)
 * plus one-tap Inspect triggers for every app flow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureMenuSheet(
    demoModeEnabled: Boolean,
    onToggleDemoMode: (Boolean) -> Unit,
    waterState: UiState,
    stepsState: StepsUiState,
    exerciseState: ExerciseUiState,
    sleepState: SleepUiState,
    insightsState: InsightsUiState,
    medicineState: MedicineUiState,
    onDismiss: () -> Unit,
    onInspectFeature: (BentoSheet) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalBillInr = medicineState.bills.sumOf { it.amountInr }
    val takenCount = medicineState.reminders.count { it.isTakenToday() }

    val items = listOf(
        FeatureMenuItem(
            title = "Water Hydration",
            category = "Physical Fitness",
            liveStatus = "${waterState.summary.totalMl} / ${waterState.summary.goalMl} mL",
            accent = CyanAccent,
            targetSheet = BentoSheet.WATER
        ),
        FeatureMenuItem(
            title = "Steps Counter",
            category = "Physical Fitness",
            liveStatus = "${stepsState.summary.totalSteps} / ${stepsState.summary.goal} steps",
            accent = EmeraldAccent,
            targetSheet = BentoSheet.STEPS
        ),
        FeatureMenuItem(
            title = "Exercise & Routines",
            category = "Physical Fitness",
            liveStatus = "${exerciseState.summary.totalMinutes} / ${ExerciseDefaults.DEFAULT_GOAL_MINUTES} min",
            accent = CoralAccent,
            targetSheet = BentoSheet.EXERCISE
        ),
        FeatureMenuItem(
            title = "Sleep Recovery",
            category = "Physical Fitness",
            liveStatus = "${SleepMath.formatDuration(sleepState.summary.totalMinutes)} (target ${sleepState.summary.goalHours} hr)",
            accent = IndigoAccent,
            targetSheet = BentoSheet.SLEEP
        ),
        FeatureMenuItem(
            title = "OCR Strip Scan",
            category = "Medicine",
            liveStatus = "${medicineState.scannedMedicines.size} scanned strip(s) saved",
            accent = CobaltAccent,
            targetSheet = BentoSheet.OCR
        ),
        FeatureMenuItem(
            title = "Bill Tracker",
            category = "Medicine",
            liveStatus = "${medicineState.bills.size} bill(s) • ₹$totalBillInr total",
            accent = AmberAccent,
            targetSheet = BentoSheet.BILLS
        ),
        FeatureMenuItem(
            title = "Medication Reminders",
            category = "Medicine",
            liveStatus = "$takenCount / ${medicineState.reminders.size} doses taken today",
            accent = EmeraldAccent,
            targetSheet = BentoSheet.REMINDERS
        ),
        FeatureMenuItem(
            title = "Nearby Pharmacies",
            category = "Medicine",
            liveStatus = "Open pharmacy locator & bill vault",
            accent = CobaltAccent,
            targetSheet = BentoSheet.BILLS
        ),
        FeatureMenuItem(
            title = "360° AI Insights",
            category = "Intelligence",
            liveStatus = "Readiness ${insightsState.report.readinessScore}/100 • ${insightsState.report.statusLabel}",
            accent = CyanAccent,
            targetSheet = BentoSheet.INSIGHTS
        ),
        FeatureMenuItem(
            title = "7-Day Balance Streak",
            category = "Overview",
            liveStatus = "Weekly pillar consistency breakdown",
            accent = AmberAccent,
            targetSheet = BentoSheet.STREAK
        )
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassCardTop,
        contentColor = TextPrimaryObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Settings & Feature Menu",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryObsidian
            )
            Text(
                text = "Switch between Real Base and Demo Mode, or jump to any feature.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryObsidian
            )
            Spacer(Modifier.height(12.dp))

            ObsidianGlassCard(
                accentRimColor = if (demoModeEnabled) AmberAccent.copy(alpha = 0.7f) else EmeraldAccent.copy(alpha = 0.6f),
                padding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Demo Mode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryObsidian
                        )
                        Text(
                            text = if (demoModeEnabled) {
                                "ON — Sample fitness, OCR, bills & reminders active. Turn off to return to real data."
                            } else {
                                "OFF — Real mode active. Only your logged entries & real scans appear."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryObsidian
                        )
                    }
                    Switch(
                        checked = demoModeEnabled,
                        onCheckedChange = onToggleDemoMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimaryObsidian,
                            checkedTrackColor = AmberAccent,
                            uncheckedThumbColor = TextSecondaryObsidian
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(items, key = { it.title }) { item ->
                    ObsidianGlassCard(
                        accentRimColor = item.accent.copy(alpha = 0.55f),
                        padding = 14.dp,
                        onClick = {
                            onDismiss()
                            onInspectFeature(item.targetSheet)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = item.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimaryObsidian
                                )
                                TnumText(
                                    text = item.liveStatus,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondaryObsidian
                                )
                            }
                            SpecularActionPill(
                                label = "Open",
                                accent = item.accent,
                                onClick = {
                                    onDismiss()
                                    onInspectFeature(item.targetSheet)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
