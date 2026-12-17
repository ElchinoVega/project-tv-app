package pe.yauyos33.tv.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.Font as ResFont

/**
 * Tokens de Yauyos 33 TV — «cine oscuro + rojo en vivo».
 * Base: paleta Video Streaming/OTT de ui-ux-pro-max, con un dorado andino como acento propio.
 * Todos los pares texto/fondo cumplen contraste WCAG AA (≥ 4.5:1).
 */
object YColors {
    val Background = Color(0xFF07070B)
    val Surface = Color(0xFF111118)
    val SurfaceRaised = Color(0xFF1A1A24)
    val SurfaceFocused = Color(0xFF26263A)
    val Indigo = Color(0xFF1E1B4B)
    val Outline = Color(0xFF312E81)

    val Live = Color(0xFFE11D48)        // rojo «EN VIVO» / acción principal
    val LiveDim = Color(0xFF9F1239)
    val Gold = Color(0xFFF5B841)        // dorado andino: acentos, horarios, destacados

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFB4BCCB)
    val TextMuted = Color(0xFF8590A3)
    val FocusRing = Color(0xFFFFFFFF)

    /** Velo inferior para leer texto sobre video o fotos. */
    val Scrim = Brush.verticalGradient(0f to Color.Transparent, 1f to Color(0xE6000000))
    val HeroGlow = Brush.radialGradient(listOf(Color(0x66E11D48), Color.Transparent))
}

object YSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
    /** Margen seguro de TV (overscan): 5 % de 960 dp × 540 dp. */
    val tvSafeHorizontal = 48.dp
    val tvSafeVertical = 27.dp
}

object YRadius {
    val sm = 8.dp
    val md = 14.dp
    val lg = 22.dp
    val pill = 999.dp
}

private fun jakarta(weight: FontWeight) = ResFont(
    resId = R.font.plus_jakarta_sans,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val JakartaSans = FontFamily(
    jakarta(FontWeight.Normal),
    jakarta(FontWeight.Medium),
    jakarta(FontWeight.SemiBold),
    jakarta(FontWeight.Bold),
    jakarta(FontWeight.ExtraBold),
)
