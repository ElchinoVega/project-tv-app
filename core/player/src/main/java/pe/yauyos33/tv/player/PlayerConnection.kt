package pe.yauyos33.tv.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import pe.yauyos33.tv.data.Channel
import pe.yauyos33.tv.data.StreamType

/** Conecta la UI al [PlaybackService]. Devuelve null mientras se establece la conexión. */
@Composable
fun rememberMediaController(): MediaController? {
    val context = LocalContext.current.applicationContext
    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(context) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ controller = runCatching { future.get() }.getOrNull() }, MoreExecutors.directExecutor())
        onDispose {
            MediaController.releaseFuture(future)
            controller = null
        }
    }
    return controller
}

/** Reproduce [channel] salvo que ya esté sonando. */
fun Player.playChannel(channel: Channel) {
    if (currentMediaItem?.mediaId == channel.id && playbackState != Player.STATE_IDLE) {
        play()
        return
    }
    // Libera el decodificador: reutilizarlo entre canales de distinta resolución puede dejar
    // el video encogido sobre la imagen del canal anterior.
    stop()
    setMediaItem(channel.toMediaItem())
    prepare()
    play()
}

fun Channel.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id)
    .setUri(streamUrl)
    .apply { if (streamUrl.contains(".m3u8")) setMimeType(MimeTypes.APPLICATION_M3U8) }
    .setLiveConfiguration(MediaItem.LiveConfiguration.Builder().setTargetOffsetMs(8_000).build())
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(name)
            .setArtist(description.ifBlank { "En vivo" })
            .setIsPlayable(true)
            .setMediaType(
                if (type == StreamType.AUDIO) MediaMetadata.MEDIA_TYPE_RADIO_STATION
                else MediaMetadata.MEDIA_TYPE_TV_CHANNEL,
            )
            .apply { (posterUrl ?: logoUrl)?.let { setArtworkUri(Uri.parse(it)) } }
            .build(),
    )
    .build()

