package pe.yauyos33.tv.mobile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import pe.yauyos33.tv.data.AppConfig
import pe.yauyos33.tv.data.onAirAt
import pe.yauyos33.tv.designsystem.LiveBadge
import pe.yauyos33.tv.designsystem.R as DsR
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YSpacing
import pe.yauyos33.tv.player.PlayerUiState
import pe.yauyos33.tv.player.playChannel

@Composable
fun RadioScreen(config: AppConfig, player: Player?, state: PlayerUiState) {
    val radios = config.radios
    if (radios.isEmpty()) {
        EmptyState(Icons.Rounded.Radio, "Radio no disponible", "Muy pronto podrás escuchar nuestra radio aquí.")
        return
    }
    var selectedId by remember { mutableStateOf(radios.firstOrNull { it.id == state.mediaId }?.id ?: radios.first().id) }
    val radio = radios.first { it.id == selectedId }
    val isThis = state.mediaId == radio.id
    val playing = isThis && state.isPlaying
    val now = rememberStationNow(config)
    val onAir = config.schedule.onAirAt(now.dayOfWeek, now.toLocalTime(), radio.id)

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(YSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(YSpacing.md),
    ) {
        Spacer(Modifier.height(YSpacing.lg))
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(300.dp).background(YColors.HeroGlow))
            val artModifier = Modifier.size(220.dp).clip(RoundedCornerShape(36.dp)).background(YColors.SurfaceRaised)
            if (radio.logoUrl != null) {
                AsyncImage(radio.logoUrl, contentDescription = radio.name, contentScale = ContentScale.Crop, modifier = artModifier)
            } else {
                Image(painterResource(DsR.mipmap.ic_launcher_foreground), contentDescription = radio.name, modifier = artModifier.background(YColors.PrimaryContainer))
            }
        }
        LiveBadge()
        Text(radio.name, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        if (radio.description.isNotBlank()) {
            Text(radio.description, style = MaterialTheme.typography.bodyLarge, color = YColors.TextSecondary, textAlign = TextAlign.Center)
        }
        onAir?.let { Text("Ahora: ${it.title}", style = MaterialTheme.typography.titleMedium, color = YColors.Gold) }

        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = YSpacing.md)) {
            FilledIconButton(
                onClick = { if (playing) player?.pause() else player?.playChannel(radio) },
                modifier = Modifier.size(88.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = YColors.Primary, contentColor = YColors.OnPrimary),
            ) {
                Icon(
                    if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playing) "Pausar radio" else "Escuchar radio",
                    modifier = Modifier.size(48.dp),
                )
            }
            if (isThis && state.isBuffering) {
                CircularProgressIndicator(Modifier.size(100.dp), color = YColors.Gold, strokeWidth = 3.dp)
            }
        }
        Text(
            "Sigue sonando aunque apagues la pantalla",
            style = MaterialTheme.typography.bodySmall,
            color = YColors.TextMuted,
        )

        if (radios.size > 1) {
            radios.forEach { r ->
                FilterChip(
                    selected = r.id == selectedId,
                    onClick = { selectedId = r.id; player?.playChannel(r) },
                    label = { Text(r.name) },
                )
            }
        }
    }
}
