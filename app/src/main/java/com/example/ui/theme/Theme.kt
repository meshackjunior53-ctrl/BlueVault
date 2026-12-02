package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlueBlackColorScheme = darkColorScheme(
    primary = ElectricCobalt,
    onPrimary = CrispIce,
    primaryContainer = DeepCobaltContainer,
    onPrimaryContainer = SapphireMist,
    secondary = IceCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = DeepCyanContainer,
    onSecondaryContainer = IceCyan,
    tertiary = IncomeEmerald,
    onTertiary = ObsidianVoid,
    tertiaryContainer = IncomeEmeraldContainer,
    onTertiaryContainer = IncomeEmerald,
    error = ExpenseCoral,
    onError = CrispIce,
    errorContainer = ExpenseCoralContainer,
    onErrorContainer = ExpenseCoral,
    background = ObsidianVoid,
    onBackground = CrispIce,
    surface = MidnightSurface,
    onSurface = CrispIce,
    surfaceVariant = DeepSlateBlue,
    onSurfaceVariant = SteelBlueText,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = DeepSlateBlue,
    surfaceContainerHigh = AbyssalNavy,
    surfaceContainerHighest = ElevatedNavy,
    outline = HairlineBlue,
    outlineVariant = ColorTokens.SubtleBorder,
)

private object ColorTokens {
    val SubtleBorder = HairlineBlue.copy(alpha = 0.65f)
}

val BlueVaultShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun BlueVaultTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BlueBlackColorScheme,
        typography = BlueVaultTypography,
        shapes = BlueVaultShapes,
        content = content,
    )
}
