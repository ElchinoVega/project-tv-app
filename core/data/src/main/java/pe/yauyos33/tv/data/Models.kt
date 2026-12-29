package pe.yauyos33.tv.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppConfig(
    val stationName: String,
    val tagline: String = "",
    val channels: List<Channel> = emptyList(),
    val radios: List<Channel> = emptyList(),
    val newsFeeds: List<String> = emptyList(),
    val schedule: List<ScheduleItem> = emptyList(),
    val social: Social = Social(),
    /** Zona horaria de la grilla (la del canal, no la del espectador). */
    val timeZone: String = "America/Lima",
)

@Serializable
data class Channel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val description: String = "",
    val logoUrl: String? = null,
    val posterUrl: String? = null,
    val type: StreamType = StreamType.VIDEO,
)

/** Siglas para la miniatura cuando no hay logo: «ATV», «DW», «Y33», «L». */
val Channel.shortName: String
    get() {
        val words = name.trim().split(Regex("\\s+"))
        val first = words.first()
        if (first.length <= 4) return first.uppercase()
        val number = words.drop(1).firstOrNull { it.all(Char::isDigit) }.orEmpty()
        return first.take(1).uppercase() + number
    }

@Serializable
enum class StreamType {
    @SerialName("video") VIDEO,
    @SerialName("audio") AUDIO,
}

/**
 * Bloque de la grilla. [dayOfWeek] usa 1 = lunes … 7 = domingo (ISO-8601),
 * horas en formato "HH:mm" en la zona horaria del canal.
 */
@Serializable
data class ScheduleItem(
    val dayOfWeek: Int,
    val start: String,
    val end: String,
    val title: String,
    val host: String = "",
    val channelId: String = "",
)

@Serializable
data class Social(
    val whatsapp: String? = null,
    val facebook: String? = null,
    val website: String? = null,
)

data class NewsItem(
    val title: String,
    val link: String,
    val summary: String,
    val imageUrl: String?,
    val publishedAt: String?,
    val source: String,
)
