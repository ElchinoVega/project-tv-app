package pe.yauyos33.tv.tv

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.tv.material3.Icon
import androidx.compose.runtime.Composable

import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import pe.yauyos33.tv.data.AppConfig
import pe.yauyos33.tv.data.Channel
import pe.yauyos33.tv.data.onAirNow
import pe.yauyos33.tv.designsystem.LiveBadge
import pe.yauyos33.tv.designsystem.R as DsR
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YSpacing
import pe.yauyos33.tv.player.PlayerUiState
import pe.yauyos33.tv.player.playChannel

@Composable
fun TvRadioScreen(config: AppConfig, radio: Channel, player: Player?, state: PlayerUiState) {
    val playing = state.mediaId == radio.id && state.isPlaying
    val focus = remember { FocusRequester() }
    InitialFocus(focus)

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(900.dp).background(YColors.HeroGlow))
        Row(
            Modifier.padding(horizontal = YSpacing.tvSafeHorizontal),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YSpacing.xxl),
        ) {
            val art = Modifier.size(320.dp).clip(RoundedCornerShape(48.dp)).background(YColors.PrimaryContainer)
            radio.logoUrl?.let { AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = art) }
                ?: Image(painterResource(DsR.mipmap.ic_launcher_foreground), contentDescription = null, modifier = art)

            Column(verticalArrangement = Arrangement.spacedBy(YSpacing.md)) {
                LiveBadge(large = true)
                Text(radio.name, style = MaterialTheme.typography.displayMedium, color = YColors.TextPrimary)
                if (radio.description.isNotBlank()) {
                    Text(radio.description, style = MaterialTheme.typography.titleLarge, color = YColors.TextSecondary)
                }
                config.onAirNow(radio.id)?.let {
                    Text("Ahora: ${it.title}", style = MaterialTheme.typography.titleLarge, color = YColors.Gold)
                }
                Spacer(Modifier.height(YSpacing.sm))
                Button(
                    onClick = { if (playing) player?.pause() else player?.playChannel(radio) },
                    modifier = Modifier.focusRequester(focus),
                    colors = ButtonDefaults.colors(
                        containerColor = YColors.Primary,
                        contentColor = YColors.OnPrimary,
                        focusedContainerColor = YColors.TextPrimary,
                        focusedContentColor = YColors.Background,
                        pressedContainerColor = YColors.Gold,
                        pressedContentColor = YColors.Background,
                    ),
                ) {
                    Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(YSpacing.sm))
                    Text(if (playing) "Pausar" else "Escuchar")
                }
                Text("Puedes volver al inicio: la radio sigue sonando", style = MaterialTheme.typography.bodyLarge, color = YColors.TextMuted)
            }
        }
    }
}
