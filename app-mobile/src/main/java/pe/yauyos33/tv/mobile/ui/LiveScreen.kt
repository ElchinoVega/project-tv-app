package pe.yauyos33.tv.mobile.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import pe.yauyos33.tv.data.AppConfig
import pe.yauyos33.tv.data.Channel
import pe.yauyos33.tv.data.forChannel
import pe.yauyos33.tv.data.onAirAt
import pe.yauyos33.tv.data.upNext
import pe.yauyos33.tv.designsystem.LiveBadge
import pe.yauyos33.tv.designsystem.Support
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YRadius
import pe.yauyos33.tv.designsystem.YSpacing
import pe.yauyos33.tv.player.PlayerUiState
import pe.yauyos33.tv.player.playChannel

@Composable
fun LiveScreen(config: AppConfig, player: Player?, state: PlayerUiState, immersive: Boolean) {
    val channels = config.channels
    if (channels.isEmpty()) {
        EmptyState(Icons.Rounded.WifiOff, "Sin señal configurada", "Vuelve a intentarlo en unos minutos.")
        return
    }
    var selectedId by remember { mutableStateOf(channels.firstOrNull { it.id == state.mediaId }?.id ?: channels.first().id) }
    val channel = channels.first { it.id == selectedId }

    // La ficha sigue a lo que suena, también si el cambio viene de fuera de esta pantalla.
    LaunchedEffect(state.mediaId) { channels.firstOrNull { it.id == state.mediaId }?.let { selectedId = it.id } }

    // TV en vivo = abrir y ver. Solo arranca si no hay nada sonando (no corta la radio).
    LaunchedEffect(player) { if (player != null && player.currentMediaItem == null) player.playChannel(channel) }

    SystemBarsHidden(immersive)

    if (immersive) {
        VideoSurface(player, Modifier.fillMaxSize().background(Color.Black))
        return
    }

    val context = LocalContext.current
    val now = rememberStationNow(config)
    val own = config.forChannel(channel.id)
    val onAir = own.schedule.onAirAt(now.dayOfWeek, now.toLocalTime(), channel.id)
    val next = own.upNext()
    var showSupport by rememberSaveable { mutableStateOf(false) }
    if (showSupport) SupportSheet(onDismiss = { showSupport = false })
    val isThisPlaying = state.mediaId == channel.id

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.background(Color.Black).statusBarsPadding().fillMaxWidth().aspectRatio(16f / 9f)) {
            VideoSurface(player, Modifier.fillMaxSize())
            if (!isThisPlaying) {
                // Otra señal (p. ej. la radio) está sonando: ofrecer volver al video.
                Box(
                    Modifier.fillMaxSize().background(YColors.Scrim).clickable { player?.playChannel(channel) },
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(shape = RoundedCornerShape(YRadius.pill), color = YColors.Primary) {
                        Row(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(YSpacing.sm))
                            Text("Ver en vivo", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        Column(Modifier.padding(YSpacing.md), verticalArrangement = Arrangement.spacedBy(YSpacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(YSpacing.sm)) {
                LiveBadge()
                when {
                    isThisPlaying && state.hasError -> StatusText("Reconectando…")
                    isThisPlaying && state.isBuffering -> StatusText("Conectando…")
                }
            }
            Text(channel.name, style = MaterialTheme.typography.headlineMedium)
            onAir?.let {
                Text("Ahora: ${it.title}", style = MaterialTheme.typography.titleMedium, color = YColors.Gold)
                if (it.host.isNotBlank()) Text("Con ${it.host}", style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary)
            }
            if (channel.description.isNotBlank()) {
                Text(channel.description, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary)
            }

            FlowRow(Modifier.padding(top = YSpacing.sm), horizontalArrangement = Arrangement.spacedBy(YSpacing.sm)) {
                FilledTonalButton(onClick = { context.shareApp(config.stationName) }) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(YSpacing.sm))
                    Text("Compartir")
                }
                // Solo en el canal de la casa: el aporte no es para los demás canales.
                if (channel.id == channels.first().id) {
                    OutlinedButton(onClick = { showSupport = true }) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(YSpacing.sm))
                        Text(Support.ACTION)
                    }
                }
                config.social.whatsapp?.let { wa ->
                    OutlinedButton(onClick = { context.openUrl("https://wa.me/${wa.filter(Char::isDigit)}") }) {
                        Text("Escríbenos por WhatsApp")
                    }
                }
            }

            next?.let { NextUpCard(it.start, it.title) }
        }

        if (channels.size > 1) {
            Text(
                "Más canales",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = YSpacing.md, vertical = YSpacing.sm),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = YSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(YSpacing.sm),
            ) {
                items(channels, key = { it.id }) { ch ->
                    ChannelChip(ch, selected = ch.id == selectedId) {
                        selectedId = ch.id
                        player?.playChannel(ch)
                    }
                }
            }
            Spacer(Modifier.height(YSpacing.lg))
        }
    }
}

@Composable
private fun StatusText(text: String) =
    Text(text, style = MaterialTheme.typography.labelMedium, color = YColors.TextSecondary)

@Composable
private fun NextUpCard(start: String, title: String) {
    Surface(
        color = YColors.SurfaceRaised,
        shape = RoundedCornerShape(YRadius.md),
        modifier = Modifier.fillMaxWidth().padding(top = YSpacing.sm),
    ) {
        Row(Modifier.padding(YSpacing.md), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = YColors.Gold)
            Spacer(Modifier.width(YSpacing.md))
            Column(Modifier.weight(1f)) {
                Text("A continuación · $start", style = MaterialTheme.typography.labelMedium, color = YColors.Gold)
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ChannelChip(channel: Channel, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(YRadius.md),
        color = if (selected) YColors.SurfaceSelected else YColors.SurfaceRaised,
        border = if (selected) BorderStroke(2.dp, YColors.Primary) else null,
        modifier = Modifier.width(180.dp),
    ) {
        Column(Modifier.padding(YSpacing.md)) {
            Text(channel.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                channel.description.ifBlank { "En vivo" },
                style = MaterialTheme.typography.bodySmall,
                color = YColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Pantalla completa real (sin barras del sistema) cuando el celular está horizontal. */
@Composable
private fun SystemBarsHidden(hidden: Boolean) {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(hidden) {
        val ctrl = WindowCompat.getInsetsController(window, window.decorView)
        if (hidden) {
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            ctrl.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { ctrl.show(WindowInsetsCompat.Type.systemBars()) }
    }
}
