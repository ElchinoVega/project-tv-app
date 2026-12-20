package pe.yauyos33.tv.tv

import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YTypography

private val TvColors = darkColorScheme(
    primary = YColors.Primary,
    onPrimary = YColors.OnPrimary,
    secondary = YColors.Gold,
    onSecondary = YColors.Background,
    background = YColors.Background,
    onBackground = YColors.TextPrimary,
    surface = YColors.Surface,
    onSurface = YColors.TextPrimary,
    surfaceVariant = YColors.SurfaceRaised,
    onSurfaceVariant = YColors.TextSecondary,
    border = YColors.FocusRing,
)

/** Misma tipografía que el celular (Plus Jakarta Sans); en TV el sistema escala por densidad. */
private val TvTypography = Typography(
    displayLarge = YTypography.displayLarge,
    displayMedium = YTypography.displayMedium,
    displaySmall = YTypography.displaySmall,
    headlineLarge = YTypography.headlineLarge,
    headlineMedium = YTypography.headlineMedium,
    headlineSmall = YTypography.headlineSmall,
    titleLarge = YTypography.titleLarge,
    titleMedium = YTypography.titleMedium,
    titleSmall = YTypography.titleSmall,
    bodyLarge = YTypography.bodyLarge,
    bodyMedium = YTypography.bodyMedium,
    bodySmall = YTypography.bodySmall,
    labelLarge = YTypography.labelLarge,
    labelMedium = YTypography.labelMedium,
    labelSmall = YTypography.labelSmall,
)

@Composable
fun YauyosTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TvColors, typography = TvTypography, content = content)
}
