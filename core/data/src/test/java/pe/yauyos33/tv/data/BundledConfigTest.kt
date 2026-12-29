package pe.yauyos33.tv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Valida el config.json que va dentro del APK. */
class BundledConfigTest {
    private val config = ConfigRepository.decode(File("src/main/assets/config.json").readText())

    @Test fun yauyosIsAlwaysFirst() {
        assertEquals("senal-principal", config.channels.first().id)
    }

    @Test fun includesTheAddedChannels() {
        assertEquals(
            listOf("latina", "atv", "dw-espanol", "rt-espanol", "cgtn-espanol"),
            config.channels.drop(1).map { it.id },
        )
    }

    @Test fun shortNamesFitTheTile() {
        assertEquals(listOf("Y33", "L", "ATV", "DW", "RT", "CGTN"), config.channels.map { it.shortName })
    }

    @Test fun idsAreUniqueAndUrlsUseHttps() {
        val all = config.channels + config.radios
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertTrue(all.all { it.streamUrl.startsWith("https://") })
    }
}
