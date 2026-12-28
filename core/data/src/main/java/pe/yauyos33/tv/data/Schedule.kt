package pe.yauyos33.tv.data

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** Devuelve el programa al aire en [day]/[time], o null si no hay ninguno. */
fun List<ScheduleItem>.onAirAt(day: DayOfWeek, time: LocalTime, channelId: String? = null): ScheduleItem? =
    firstOrNull { item ->
        item.dayOfWeek == day.value &&
            (channelId == null || item.channelId.isEmpty() || item.channelId == channelId) &&
            time.isInSlot(item.start, item.end)
    }

/** Programas de un día ordenados por hora de inicio. */
fun List<ScheduleItem>.forDay(day: DayOfWeek): List<ScheduleItem> =
    filter { it.dayOfWeek == day.value }.sortedBy { parseTime(it.start) }

internal fun LocalTime.isInSlot(start: String, end: String): Boolean {
    val s = parseTime(start) ?: return false
    val e = parseTime(end) ?: return false
    // Un bloque que cruza la medianoche (p. ej. 23:00–01:00).
    return if (e > s) this >= s && this < e else this >= s || this < e
}

internal fun parseTime(value: String): LocalTime? = runCatching { LocalTime.parse(value) }.getOrNull()

/** Hora actual en la zona del canal (los espectadores pueden estar fuera de Perú). */
fun AppConfig.stationNow(): ZonedDateTime =
    ZonedDateTime.now(runCatching { ZoneId.of(timeZone) }.getOrDefault(ZoneId.of("America/Lima")))

/**
 * Copia con solo la programación de [channelId]. Los bloques sin canal son de la casa
 * (el primer canal y las radios), nunca de los canales de terceros.
 */
fun AppConfig.forChannel(channelId: String): AppConfig {
    val own = channelId == channels.firstOrNull()?.id || radios.any { it.id == channelId }
    return copy(schedule = schedule.filter { it.channelId == channelId || (own && it.channelId.isEmpty()) })
}

/** Programa al aire ahora mismo según la grilla. */
fun AppConfig.onAirNow(channelId: String? = null): ScheduleItem? {
    val now = stationNow()
    return schedule.onAirAt(now.dayOfWeek, now.toLocalTime(), channelId)
}

/** Siguiente programa de hoy después del actual. */
fun AppConfig.upNext(): ScheduleItem? {
    val now = stationNow()
    val t = now.toLocalTime()
    return schedule.forDay(now.dayOfWeek).firstOrNull { item -> parseTime(item.start)?.let { it > t } == true }
}
