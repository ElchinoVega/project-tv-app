package pe.yauyos33.tv.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.tv.material3.Icon
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import pe.yauyos33.tv.data.AppConfig
import pe.yauyos33.tv.data.Channel
import pe.yauyos33.tv.data.ScheduleItem
import pe.yauyos33.tv.data.forDay
import pe.yauyos33.tv.data.onAirNow
import pe.yauyos33.tv.data.stationNow
import pe.yauyos33.tv.designsystem.LiveBadge
import pe.yauyos33.tv.designsystem.Support
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YRadius
import pe.yauyos33.tv.designsystem.YSpacing
import pe.yauyos33.tv.player.PlayerUiState

@Composable
fun TvHomeScreen(
    config: AppConfig,
    playerState: PlayerUiState,
    onWatch: (Channel) -> Unit,
    onListen: (Channel) -> Unit,
    onSupport: () -> Unit,
) {
    val main = config.channels.firstOrNull()
    val onAir = config.onAirNow()
    val today = config.schedule.forDay(config.stationNow().dayOfWeek)
    val primaryFocus = remember { FocusRequester() }
    InitialFocus(primaryFocus)

    Box(Modifier.fillMaxSize()) {
        // Fondo: resplandor rojo suave arriba a la izquierda + degradado índigo.
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(YColors.SurfaceSelected.copy(alpha = 0.55f), YColors.Background, YColors.Background)),
            ),
        )
        Box(Modifier.size(720.dp).background(YColors.HeroGlow))

        CompositionLocalProvider(LocalBringIntoViewSpec provides MinimalScroll) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = YSpacing.tvSafeVertical),
            verticalArrangement = Arrangement.spacedBy(YSpacing.xl),
        ) {
            item {
                Column(
                    Modifier.padding(horizontal = YSpacing.tvSafeHorizontal).padding(top = YSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(YSpacing.md),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(YSpacing.md)) {
                        LiveBadge(large = true)
                        onAir?.let { Text("Ahora: ${it.title}", style = MaterialTheme.typography.titleLarge, color = YColors.Gold) }
                    }
                    Text(config.stationName, style = MaterialTheme.typography.displayLarge, color = YColors.TextPrimary)
                    if (config.tagline.isNotBlank()) {
                        Text(config.tagline, style = MaterialTheme.typography.titleLarge, color = YColors.TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(YSpacing.md), modifier = Modifier.padding(top = YSpacing.sm)) {
                        main?.let {
                            Button(
                                onClick = { onWatch(it) },
                                modifier = Modifier.focusRequester(primaryFocus),
                                colors = ButtonDefaults.colors(
                                    containerColor = YColors.Primary,
                                    contentColor = YColors.OnPrimary,
                                    focusedContainerColor = YColors.TextPrimary,
                                    focusedContentColor = YColors.Background,
                                    pressedContainerColor = YColors.Gold,
                                    pressedContentColor = YColors.Background,
                                ),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(YSpacing.sm))
                                Text("Ver en vivo")
                            }
                        }
                        config.radios.firstOrNull()?.let { r ->
                            val sounding = playerState.mediaId == r.id && playerState.isPlaying
                            OutlinedButton(onClick = { onListen(r) }) {
                                Icon(Icons.Rounded.Radio, contentDescription = null)
                                Spacer(Modifier.width(YSpacing.sm))
                                Text(if (sounding) "Radio sonando" else "Escuchar radio")
                            }
                        }
                        OutlinedButton(onClick = onSupport) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null)
                            Spacer(Modifier.width(YSpacing.sm))
                            Text(Support.ACTION)
                        }
                    }
                }
            }

            if (config.channels.isNotEmpty()) {
                item {
                    Shelf("Canales en vivo") {
                        items(config.channels, key = { it.id }) { ch -> ChannelCard(ch) { onWatch(ch) } }
                    }
                }
            }
            if (today.isNotEmpty()) {
                item {
                    Shelf("Programación de hoy") {
                        items(today, key = { "${it.start}-${it.title}" }) { p -> ScheduleCard(p, isOnAir = p == onAir) }
                    }
                }
            }
            if (config.radios.size > 1) {
                item {
                    Shelf("Radios") {
                        items(config.radios, key = { it.id }) { r -> ChannelCard(r) { onListen(r) } }
                    }
                }
            }
        }
        }
    }
}

/**
 * En el eje vertical, desplaza solo lo justo (con margen) en vez de pivotar al centro:
 * así el encabezado no se corta al enfocar «Ver en vivo».
 */
@OptIn(ExperimentalFoundationApi::class)
private val MinimalScroll = object : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val margin = 120f
        val end = offset + size
        return when {
            offset >= 0 && end <= containerSize -> 0f        // ya visible: no mover
            offset < 0 -> offset - margin                      // está arriba: subir con margen
            else -> end - containerSize + margin               // está abajo: bajar con margen
        }
    }
}

@Composable
private fun Shelf(title: String, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(YSpacing.md)) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = YColors.TextPrimary,
            modifier = Modifier.padding(horizontal = YSpacing.tvSafeHorizontal),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = YSpacing.tvSafeHorizontal),
            horizontalArrangement = Arrangement.spacedBy(YSpacing.lg),
            content = content,
        )
    }
}

private val cardShape = RoundedCornerShape(YRadius.md)

@Composable
private fun ChannelCard(channel: Channel, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(300.dp).aspectRatio(16f / 9f),
        shape = CardDefaults.shape(cardShape),
        scale = CardDefaults.scale(focusedScale = 1.08f),
        border = CardDefaults.border(focusedBorder = Border(BorderStroke(3.dp, YColors.FocusRing), shape = cardShape)),
        colors = CardDefaults.colors(containerColor = YColors.SurfaceRaised),
    ) {
        Box(Modifier.fillMaxSize()) {
            (channel.posterUrl ?: channel.logoUrl)?.let {
                AsyncImage(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } ?: Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(YColors.Primary, YColors.SurfaceSelected))))
            Box(Modifier.fillMaxSize().background(YColors.Scrim))
            LiveBadge(Modifier.align(Alignment.TopStart).padding(YSpacing.md))
            Column(Modifier.align(Alignment.BottomStart).padding(YSpacing.md)) {
                Text(channel.name, style = MaterialTheme.typography.titleLarge, color = YColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (channel.description.isNotBlank()) {
                    Text(channel.description, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ScheduleCard(item: ScheduleItem, isOnAir: Boolean) {
    Card(
        onClick = {},
        modifier = Modifier.width(260.dp).height(130.dp),
        shape = CardDefaults.shape(cardShape),
        scale = CardDefaults.scale(focusedScale = 1.05f),
        border = CardDefaults.border(
            border = if (isOnAir) Border(BorderStroke(2.dp, YColors.Primary), shape = cardShape) else Border.None,
            focusedBorder = Border(BorderStroke(3.dp, YColors.FocusRing), shape = cardShape),
        ),
        colors = CardDefaults.colors(
            containerColor = if (isOnAir) YColors.SurfaceSelected else YColors.Surface,
            focusedContainerColor = YColors.SurfaceFocused,
        ),
    ) {
        Column(Modifier.fillMaxSize().padding(YSpacing.md), verticalArrangement = Arrangement.spacedBy(YSpacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(YSpacing.sm)) {
                Text("${item.start} – ${item.end}", style = MaterialTheme.typography.titleSmall, color = YColors.Gold)
                if (isOnAir) LiveBadge(label = "AL AIRE")
            }
            Text(item.title, style = MaterialTheme.typography.titleLarge, color = YColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (item.host.isNotBlank()) Text(item.host, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary, maxLines = 1)
        }
    }
}

