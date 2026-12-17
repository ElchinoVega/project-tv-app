package pe.yauyos33.tv.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Sello «EN VIVO» con punto que late. Respeta el texto como etiqueta accesible
 * (el color no es el único indicador).
 */
@Composable
fun LiveBadge(modifier: Modifier = Modifier, large: Boolean = false, label: String = "EN VIVO") {
    val pulse by rememberInfiniteTransition(label = "live").animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "dot",
    )
    val dot: Dp = if (large) 10.dp else 7.dp
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(YRadius.sm))
            .background(YColors.Live)
            .padding(horizontal = if (large) 12.dp else 8.dp, vertical = if (large) 6.dp else 3.dp)
            .semantics { contentDescription = "Transmisión en vivo" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(dot).alpha(pulse).clip(CircleShape).background(YColors.TextPrimary))
        Text(
            text = label,
            color = YColors.TextPrimary,
            style = TextStyle(
                fontFamily = JakartaSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (large) 16.sp else 11.sp,
                letterSpacing = 0.08.em,
            ),
        )
    }
}
