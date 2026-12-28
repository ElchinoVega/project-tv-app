package pe.yauyos33.tv.tv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.yauyos33.tv.data.HomeViewModel
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.player.playChannel
import pe.yauyos33.tv.player.rememberMediaController
import pe.yauyos33.tv.player.rememberPlayerUiState

/** Pantallas de TV: inicio, video a pantalla completa y radio. */
private sealed interface TvScreen {
    data object Home : TvScreen
    data object Support : TvScreen
    data class Watch(val channelId: String) : TvScreen
    data class Listen(val radioId: String) : TvScreen
}

@Composable
fun TvApp() {
    val vm: HomeViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val controller = rememberMediaController()
    val playerState = rememberPlayerUiState(controller)
    var screenKey by rememberSaveable { mutableStateOf("home") }
    val config = state.config

    val screen: TvScreen = when {
        screenKey.startsWith("watch:") -> TvScreen.Watch(screenKey.removePrefix("watch:"))
        screenKey.startsWith("listen:") -> TvScreen.Listen(screenKey.removePrefix("listen:"))
        screenKey == "support" -> TvScreen.Support
        else -> TvScreen.Home
    }

    BackHandler(enabled = screen != TvScreen.Home) {
        // Al salir del video se detiene (ahorra datos); la radio sigue sonando de fondo.
        if (screen is TvScreen.Watch) controller?.stop()
        screenKey = "home"
    }

    Box(Modifier.fillMaxSize().background(YColors.Background)) {
        if (config == null) return@Box
        when (screen) {
            TvScreen.Home -> TvHomeScreen(
                config = config,
                playerState = playerState,
                onSupport = { screenKey = "support" },
                onWatch = { ch ->
                    controller?.playChannel(ch)
                    screenKey = "watch:${ch.id}"
                },
                onListen = { r ->
                    controller?.playChannel(r)
                    screenKey = "listen:${r.id}"
                },
            )
            TvScreen.Support -> TvSupportScreen(onBack = { screenKey = "home" })
            is TvScreen.Watch -> config.channels.firstOrNull { it.id == screen.channelId }?.let { ch ->
                TvPlayerScreen(ch, controller, playerState)
            }
            is TvScreen.Listen -> config.radios.firstOrNull { it.id == screen.radioId }?.let { r ->
                TvRadioScreen(config, r, controller, playerState)
            }
        }
    }
}
