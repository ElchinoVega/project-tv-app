package pe.yauyos33.tv.tv

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import pe.yauyos33.tv.data.Channel
import pe.yauyos33.tv.designsystem.LiveBadge
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YSpacing
import pe.yauyos33.tv.player.PlayerUiState

/** Video a pantalla completa. El control remoto maneja los controles de PlayerView. */
@OptIn(UnstableApi::class)
@Composable
fun TvPlayerScreen(channel: Channel, player: Player?, state: PlayerUiState) {
    var showInfo by remember { mutableStateOf(true) }
    LaunchedEffect(channel.id) {
        showInfo = true
        delay(5_000)
        showInfo = false
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    setShowNextButton(false)
                    setShowPreviousButton(false)
                    setShowFastForwardButton(false)
                    setShowRewindButton(false)
                    controllerShowTimeoutMs = 4_000
                    isFocusable = true
                    isFocusableInTouchMode = true
                    post { requestFocus() }
                }
            },
            update = { it.player = player },
            onRelease = { it.player = null },
        )

        AnimatedVisibility(visible = showInfo || state.hasError, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxWidth().background(
                    Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)),
                ),
            ) {
                Column(
                    Modifier.padding(horizontal = YSpacing.tvSafeHorizontal, vertical = YSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(YSpacing.sm),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(YSpacing.md)) {
                        LiveBadge(large = true)
                        Text(channel.name, style = MaterialTheme.typography.headlineMedium, color = YColors.TextPrimary)
                    }
                    when {
                        state.hasError -> Text("Reconectando con la señal…", style = MaterialTheme.typography.titleMedium, color = YColors.Gold)
                        state.isBuffering -> Text("Conectando…", style = MaterialTheme.typography.titleMedium, color = YColors.TextSecondary)
                        else -> Text("Pulsa OK para ver los controles · Atrás para volver", style = MaterialTheme.typography.bodyLarge, color = YColors.TextSecondary)
                    }
                }
            }
        }
    }
}
