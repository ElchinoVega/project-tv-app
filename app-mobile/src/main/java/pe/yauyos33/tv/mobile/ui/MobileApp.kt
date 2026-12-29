package pe.yauyos33.tv.mobile.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import pe.yauyos33.tv.data.HomeViewModel
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.player.playChannel
import pe.yauyos33.tv.player.rememberMediaController
import pe.yauyos33.tv.player.rememberPlayerUiState

@Serializable object LiveRoute
@Serializable object RadioRoute
@Serializable object NewsRoute
@Serializable object ScheduleRoute

private enum class Tab(val label: String, val icon: ImageVector, val route: Any) {
    Live("En vivo", Icons.Rounded.LiveTv, LiveRoute),
    Radio("Radio", Icons.Rounded.Radio, RadioRoute),
    News("Noticias", Icons.Rounded.Newspaper, NewsRoute),
    Schedule("Programación", Icons.Rounded.CalendarMonth, ScheduleRoute),
}

@Composable
fun MobileApp(inPip: Boolean, onPipEligibleChange: (Boolean) -> Unit) {
    val vm: HomeViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val controller = rememberMediaController()
    val playerState = rememberPlayerUiState(controller)
    val config = state.config

    val videoIds = config?.channels?.map { it.id }.orEmpty()
    val playingVideo = playerState.isPlaying && playerState.mediaId in videoIds
    LaunchedEffect(playingVideo) { onPipEligibleChange(playingVideo) }

    // Al abrir la app siempre sale primero el canal de la casa, aunque el servicio siguiera
    // con otro canal de la vez anterior. La radio no se corta.
    var opened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(controller, config) {
        if (opened || controller == null || config == null) return@LaunchedEffect
        opened = true
        val main = config.channels.firstOrNull() ?: return@LaunchedEffect
        val current = controller.currentMediaItem?.mediaId
        if (current != main.id && current in videoIds) controller.playChannel(main)
    }

    // Ventana flotante: solo el video.
    if (inPip) {
        VideoSurface(controller, Modifier.fillMaxSize().background(Color.Black), useController = false)
        return
    }

    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val onLiveTab = destination?.hasRoute(LiveRoute::class) != false
    val immersive = landscape && onLiveTab

    var showSupport by rememberSaveable { mutableStateOf(false) }
    if (showSupport) SupportSheet(onDismiss = { showSupport = false })

    Scaffold(
        containerColor = YColors.Background,
        // Cada pantalla maneja la barra de estado (el video va pegado arriba).
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        bottomBar = {
            if (!immersive) {
                Column {
                    SupportBar(onClick = { showSupport = true })
                    NavigationBar(containerColor = YColors.Surface, tonalElevation = androidx.compose.ui.unit.Dp(0f)) {
                        Tab.entries.forEach { tab ->
                            val selected = destination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = YColors.OnPrimary,
                                    selectedTextColor = YColors.TextPrimary,
                                    indicatorColor = YColors.Primary,
                                    unselectedIconColor = YColors.TextMuted,
                                    unselectedTextColor = YColors.TextMuted,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(if (immersive) androidx.compose.foundation.layout.PaddingValues() else padding)) {
            if (config == null) {
                LoadingScreen()
                return@Box
            }
            NavHost(nav, startDestination = LiveRoute) {
                composable<LiveRoute> { LiveScreen(config, controller, playerState, immersive) }
                composable<RadioRoute> { RadioScreen(config, controller, playerState) }
                composable<NewsRoute> { NewsScreen(state.news, state.newsLoading, onRefresh = vm::refresh) }
                composable<ScheduleRoute> { ScheduleScreen(config) }
            }
        }
    }
}
