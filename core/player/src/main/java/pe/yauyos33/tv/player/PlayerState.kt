package pe.yauyos33.tv.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.media3.common.Player

@Immutable
data class PlayerUiState(
    val mediaId: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val hasError: Boolean = false,
) {
    val isIdle get() = mediaId == null
}

/** Observa el [player] y devuelve un estado inmutable apto para Compose. */
@Composable
fun rememberPlayerUiState(player: Player?): PlayerUiState {
    var state by remember { mutableStateOf(PlayerUiState()) }
    DisposableEffect(player) {
        if (player == null) return@DisposableEffect onDispose { }
        fun sync() {
            state = PlayerUiState(
                mediaId = player.currentMediaItem?.mediaId,
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                hasError = player.playerError != null,
            )
        }
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) = sync()
        }
        sync()
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    return state
}
