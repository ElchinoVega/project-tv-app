package pe.yauyos33.tv.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Configuración de la app (canales, radios, grilla, feeds).
 * Orden: remoto → última copia remota en caché → assets/config.json incluido en el APK.
 */
class ConfigRepository(
    private val context: Context,
    private val configUrl: String = BuildConfig.CONFIG_URL,
    private val client: OkHttpClient = defaultClient,
) {
    private val cacheFile get() = File(context.filesDir, "config-cache.json")

    suspend fun load(): AppConfig = withContext(Dispatchers.IO) {
        fetchRemote()?.let { return@withContext it }
        runCatching { decode(cacheFile.readText()) }.getOrNull()
            ?: decode(context.assets.open("config.json").bufferedReader().use { it.readText() })
    }

    private fun fetchRemote(): AppConfig? {
        if (configUrl.isBlank()) return null
        return runCatching {
            client.newCall(Request.Builder().url(configUrl).build()).execute().use { res ->
                check(res.isSuccessful) { "HTTP ${res.code}" }
                val body = res.body.string()
                decode(body).also { cacheFile.writeText(body) }
            }
        }.getOrNull()
    }

    companion object {
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        fun decode(text: String): AppConfig = json.decodeFromString(AppConfig.serializer(), text)

        internal val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
        }
    }
}
