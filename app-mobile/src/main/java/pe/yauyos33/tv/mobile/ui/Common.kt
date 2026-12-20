package pe.yauyos33.tv.mobile.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import kotlinx.coroutines.delay
import pe.yauyos33.tv.data.AppConfig
import pe.yauyos33.tv.data.stationNow
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YSpacing
import java.time.ZonedDateTime

const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=pe.yauyos33.tv"

@Composable
fun LoadingScreen() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = YColors.Primary)
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(YSpacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = YColors.TextMuted, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(YSpacing.md))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(YSpacing.sm))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary, textAlign = TextAlign.Center)
    }
}

/** Hora del canal, refrescada cada 30 s para que «Ahora» y «AL AIRE» estén al día. */
@Composable
fun rememberStationNow(config: AppConfig): ZonedDateTime {
    val now by produceState(config.stationNow(), config) {
        while (true) {
            delay(30_000)
            value = config.stationNow()
        }
    }
    return now
}

fun Context.openUrl(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

fun Context.shareApp(stationName: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Mira $stationName en vivo desde tu celular o Smart TV: $PLAY_STORE_URL")
    }
    startActivity(Intent.createChooser(send, "Compartir $stationName"))
}
