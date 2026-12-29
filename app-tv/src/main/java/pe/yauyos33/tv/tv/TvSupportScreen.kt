package pe.yauyos33.tv.tv

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import pe.yauyos33.tv.designsystem.Support
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YRadius
import pe.yauyos33.tv.designsystem.YSpacing

/** Mensaje de apoyo con el QR grande, para escanearlo con el celular desde el sillón. */
@Composable
fun TvSupportScreen(onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    InitialFocus(focus)
    Row(
        Modifier.fillMaxSize().padding(horizontal = YSpacing.tvSafeHorizontal, vertical = YSpacing.tvSafeVertical),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YSpacing.xxl),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(YSpacing.lg)) {
            Text(Support.TITLE, style = MaterialTheme.typography.headlineLarge, color = YColors.TextPrimary)
            Text(Support.MESSAGE, style = MaterialTheme.typography.titleLarge, color = YColors.TextSecondary)
            OutlinedButton(onClick = onBack, modifier = Modifier.focusRequester(focus)) { Text("Volver") }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(YSpacing.md)) {
            Image(
                painterResource(Support.qr),
                contentDescription = Support.QR_DESCRIPTION,
                modifier = Modifier.size(320.dp).clip(RoundedCornerShape(YRadius.md)).background(Color.White),
            )
            Text(Support.RECIPIENT, style = MaterialTheme.typography.titleLarge, color = YColors.Gold)
        }
    }
}
