package pe.yauyos33.tv.mobile.ui

import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView

/** Superficie de video de Media3 con controles mínimos para TV en vivo. */
@OptIn(UnstableApi::class)
@Composable
fun VideoSurface(player: Player?, modifier: Modifier = Modifier, useController: Boolean = true) {
    val activity = LocalActivity.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                setShowNextButton(false)
                setShowPreviousButton(false)
                setShowFastForwardButton(false)
                setShowRewindButton(false)
                setShowSubtitleButton(true)
                controllerShowTimeoutMs = 2_500
                setKeepContentOnPlayerReset(true)
                setFullscreenButtonClickListener { full ->
                    activity?.requestedOrientation =
                        if (full) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        },
        update = {
            it.player = player
            it.useController = useController
        },
        onRelease = { it.player = null },
    )
}
