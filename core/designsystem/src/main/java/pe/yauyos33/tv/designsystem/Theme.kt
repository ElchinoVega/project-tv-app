package pe.yauyos33.tv.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val MobileColors = darkColorScheme(
    primary = YColors.Primary,
    onPrimary = YColors.OnPrimary,
    primaryContainer = YColors.PrimaryContainer,
    onPrimaryContainer = YColors.TextPrimary,
    secondary = YColors.Gold,
    onSecondary = YColors.Background,
    secondaryContainer = YColors.SurfaceSelected,
    onSecondaryContainer = YColors.TextPrimary,
    tertiary = YColors.Lime,
    background = YColors.Background,
    onBackground = YColors.TextPrimary,
    surface = YColors.Surface,
    onSurface = YColors.TextPrimary,
    surfaceVariant = YColors.SurfaceRaised,
    onSurfaceVariant = YColors.TextSecondary,
    surfaceContainer = YColors.Surface,
    surfaceContainerHigh = YColors.SurfaceRaised,
    outline = YColors.Outline,
    outlineVariant = YColors.SurfaceFocused,
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = JakartaSans, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = tracking.em,
)

val YTypography = Typography(
    displayLarge = style(48, 56, FontWeight.ExtraBold, -0.02),
    displayMedium = style(40, 48, FontWeight.ExtraBold, -0.02),
    displaySmall = style(32, 40, FontWeight.Bold, -0.01),
    headlineLarge = style(28, 36, FontWeight.Bold, -0.01),
    headlineMedium = style(24, 32, FontWeight.Bold),
    headlineSmall = style(20, 28, FontWeight.Bold),
    titleLarge = style(20, 28, FontWeight.SemiBold),
    titleMedium = style(16, 24, FontWeight.SemiBold),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 21, FontWeight.Normal),
    bodySmall = style(12, 18, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.Bold, 0.01),
    labelMedium = style(12, 16, FontWeight.Bold, 0.04),
    labelSmall = style(11, 16, FontWeight.Bold, 0.06),
)

/** Tema de la app de celular (Material 3). La app de TV arma el suyo con los mismos tokens. */
@Composable
fun YauyosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MobileColors,
        typography = YTypography,
        shapes = Shapes(
            small = RoundedCornerShape(YRadius.sm),
            medium = RoundedCornerShape(YRadius.md),
            large = RoundedCornerShape(YRadius.lg),
        ),
        content = content,
    )
}
