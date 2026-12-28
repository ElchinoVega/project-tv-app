package pe.yauyos33.tv.player

import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Servicio de reproducción único para TV en vivo y radio.
 * Mantiene el audio con la pantalla apagada, muestra controles en la notificación /
 * pantalla de bloqueo y reconecta solo si la señal se cae.
 */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null
    private val handler = Handler(Looper.getMainLooper())
    private var retries = 0

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setLoadControl(
                DefaultLoadControl.Builder()
                    // Arranque rápido: empieza a reproducir con 1,5 s de buffer.
                    .setBufferDurationsMs(15_000, 50_000, 1_500, 3_000)
                    .build(),
            )
            .build()

        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) = scheduleReconnect(player, error)
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                // Canal nuevo, reintentos nuevos: que uno caído no deje sin reconexión al siguiente.
                retries = 0
                handler.removeCallbacksAndMessages(null)
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) retries = 0
            }
        })

        session = MediaSession.Builder(this, player).build()
    }

    private fun scheduleReconnect(player: ExoPlayer, error: PlaybackException) {
        if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
            player.seekToDefaultPosition()
            player.prepare()
            return
        }
        if (retries >= MAX_RETRIES) return
        val delay = (1_000L shl retries).coerceAtMost(16_000L) // 1, 2, 4, 8, 16 s
        retries++
        handler.postDelayed({
            if (player.playerError != null) {
                player.seekToDefaultPosition()
                player.prepare()
            }
        }, delay)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: android.content.Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }

    private companion object {
        const val MAX_RETRIES = 6
    }
}
