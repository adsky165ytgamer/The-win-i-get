package com.healthindia360.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ObsidianColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = ObsidianTop,
    onBackground = TextPrimaryObsidian,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark
)

@Immutable
data class BentoAccentTokens(
    val fitnessAccent: Color,
    val fitnessContainer: Color,
    val onFitnessContainer: Color,
    val energyAccent: Color,
    val energyContainer: Color,
    val onEnergyContainer: Color,
    val medicineAccent: Color,
    val medicineContainer: Color,
    val onMedicineContainer: Color
)

private val ObsidianBentoTokens = BentoAccentTokens(
    fitnessAccent = EmeraldAccent,
    fitnessContainer = PrimaryContainerDark,
    onFitnessContainer = OnPrimaryContainerDark,
    energyAccent = CoralAccent,
    energyContainer = TertiaryContainerDark,
    onEnergyContainer = OnTertiaryContainerDark,
    medicineAccent = CobaltAccent,
    medicineContainer = SecondaryContainerDark,
    onMedicineContainer = OnSecondaryContainerDark
)

val LocalBentoColors = staticCompositionLocalOf { ObsidianBentoTokens }

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val HeroShape = RoundedCornerShape(28.dp)
val HeroShapeAlt = RoundedCornerShape(24.dp)
val BentoTileShape = RoundedCornerShape(24.dp)
val PillShape = RoundedCornerShape(16.dp)

@Composable
fun HealthIndia360Theme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalBentoColors provides ObsidianBentoTokens) {
        MaterialTheme(
            colorScheme = ObsidianColorScheme,
            typography = HealthIndiaTypography,
            shapes = ExpressiveShapes,
            content = content
        )
    }
}
