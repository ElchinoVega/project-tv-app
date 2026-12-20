package pe.yauyos33.tv.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.Font as ResFont

/**
 * Paleta oficial, medida sobre el logo animado «Yauyos 33 Televisión».
 * Fuente de verdad de la marca: docs/marca/PALETA.md. No cambiar sin actualizar ese documento.
 */
object YBrand {
    val Navy = Color(0xFF091C34)        // contorno del logo
    val DeepBlue = Color(0xFF1A4564)    // nevado
    val AndeanBlue = Color(0xFF285F87)
    val Turquoise = Color(0xFF3296B5)   // río y ondas
    val Aqua = Color(0xFF4BACC5)
    val Ice = Color(0xFFA0CDDC)         // brillos del agua
    val Gold = Color(0xFFDEAA3F)        // antena y andenes
    val Amber = Color(0xFFD28930)
    val Lime = Color(0xFFACB947)        // andenes
    val White = Color(0xFFF8FAFC)
}

/**
 * Colores por función en la interfaz; parten de [YBrand].
 * Todos los pares texto/fondo cumplen contraste WCAG AA (≥ 4.5:1).
 */
object YColors {
    val Background = YBrand.Navy
    val Surface = Color(0xFF0E2642)         // marino aclarado
    val SurfaceRaised = Color(0xFF14304F)   // marino aclarado
    val SurfaceFocused = YBrand.DeepBlue
    val SurfaceSelected = YBrand.DeepBlue
    val Outline = YBrand.AndeanBlue

    val Primary = YBrand.Turquoise          // botones, pestaña activa, selección
    val OnPrimary = YBrand.Navy             // el blanco sobre turquesa no llega a 4.5:1
    val PrimaryContainer = YBrand.AndeanBlue
    val Gold = YBrand.Gold                  // horarios y destacados
    val Lime = YBrand.Lime                  // acento menor

    /** Único color ajeno al logo: reservado para el sello «EN VIVO». */
    val Live = Color(0xFFE11D48)
    val OnLive = Color(0xFFFFFFFF)

    val TextPrimary = YBrand.White
    val TextSecondary = Color(0xFFB9CBD8)
    val TextMuted = Color(0xFFA0B4C3)
    val FocusRing = Color(0xFFFFFFFF)

    /** Velo inferior para leer texto sobre video o fotos. */
    val Scrim = Brush.verticalGradient(0f to Color.Transparent, 1f to Color(0xE6000000))
    val HeroGlow = Brush.radialGradient(listOf(YBrand.Turquoise.copy(alpha = 0.4f), Color.Transparent))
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
