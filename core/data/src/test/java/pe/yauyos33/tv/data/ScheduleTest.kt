package pe.yauyos33.tv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

class ScheduleTest {
    private val grid = listOf(
        ScheduleItem(1, "06:00", "09:00", "Mañanero"),
        ScheduleItem(1, "23:00", "01:00", "Trasnoche"),
        ScheduleItem(2, "12:00", "13:00", "Noticiero"),
    )

    @Test fun findsProgramOnAir() {
        assertEquals("Mañanero", grid.onAirAt(DayOfWeek.MONDAY, LocalTime.of(7, 30))?.title)
    }

    @Test fun endIsExclusive() {
        assertNull(grid.onAirAt(DayOfWeek.MONDAY, LocalTime.of(9, 0)))
    }

    @Test fun slotCrossingMidnight() {
        assertTrue(LocalTime.of(0, 30).isInSlot("23:00", "01:00"))
        assertFalse(LocalTime.of(1, 30).isInSlot("23:00", "01:00"))
    }

    @Test fun forDaySortsByStart() {
        assertEquals(listOf("Mañanero", "Trasnoche"), grid.forDay(DayOfWeek.MONDAY).map { it.title })
    }

    @Test fun scheduleWithoutChannelBelongsToTheStationOnly() {
        val cfg = AppConfig(
            stationName = "Yauyos",
            channels = listOf(Channel("yauyos", "Yauyos", "u"), Channel("dw", "DW", "u")),
            radios = listOf(Channel("radio", "Radio", "u")),
            schedule = grid + ScheduleItem(1, "10:00", "11:00", "Propio de DW", channelId = "dw"),
        )
        assertEquals(grid, cfg.forChannel("yauyos").schedule)
        assertEquals(grid, cfg.forChannel("radio").schedule)
        assertEquals(listOf("Propio de DW"), cfg.forChannel("dw").schedule.map { it.title })
    }

    @Test fun decodesBundledConfigShape() {
        val cfg = ConfigRepository.decode(
            """{"stationName":"X","channels":[{"id":"a","name":"A","streamUrl":"u","type":"audio"}],"extra":1}"""
        )
        assertEquals(StreamType.AUDIO, cfg.channels.single().type)
    }
}
