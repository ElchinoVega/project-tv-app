package pe.yauyos33.tv.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

/** Lee feeds RSS 2.0 / Atom y los combina en una sola lista. */
class NewsRepository(private val client: OkHttpClient = ConfigRepository.defaultClient) {

    suspend fun load(feeds: List<String>): List<NewsItem> = withContext(Dispatchers.IO) {
        coroutineScope {
            feeds.map { url -> async { runCatching { fetch(url) }.getOrDefault(emptyList()) } }
                .awaitAll()
                .flatten()
        }
    }

    private fun fetch(url: String): List<NewsItem> =
        client.newCall(Request.Builder().url(url).build()).execute().use { res ->
            check(res.isSuccessful) { "HTTP ${res.code}" }
            res.body.byteStream().use { parse(it, url) }
        }

    internal fun parse(input: InputStream, source: String): List<NewsItem> {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(input, null)
        }
        val items = mutableListOf<NewsItem>()
        var feedTitle = source
        var inItem = false
        var title = ""; var link = ""; var summary = ""; var image: String? = null; var date: String? = null

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            val name = parser.name ?: continue
            when (parser.eventType) {
                XmlPullParser.START_TAG -> when (name) {
                    "item", "entry" -> {
                        inItem = true
                        title = ""; link = ""; summary = ""; image = null; date = null
                    }
                    "title" -> parser.nextText().trim().let { if (inItem) title = it else if (feedTitle == source) feedTitle = it }
                    "link" -> if (inItem) {
                        val href = parser.getAttributeValue(null, "href")
                        link = href ?: parser.nextText().trim()
                    }
                    "description", "summary", "content:encoded" -> if (inItem) {
                        val raw = parser.nextText()
                        if (image == null) image = IMG_SRC.find(raw)?.groupValues?.get(1)
                        if (summary.isEmpty()) summary = raw.stripHtml()
                    }
                    "enclosure", "media:content", "media:thumbnail" -> if (inItem && image == null) {
                        val type = parser.getAttributeValue(null, "type").orEmpty()
                        if (type.isEmpty() || type.startsWith("image")) image = parser.getAttributeValue(null, "url")
                    }
                    "pubDate", "published", "updated" -> if (inItem && date == null) date = parser.nextText().trim()
                }
                XmlPullParser.END_TAG -> if (name == "item" || name == "entry") {
                    inItem = false
                    if (title.isNotBlank() && link.isNotBlank()) {
                        items += NewsItem(title, link, summary.take(280), image, date, feedTitle)
                    }
                }
            }
        }
        return items
    }

    private companion object {
        val IMG_SRC = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        fun String.stripHtml() = replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")
            .replace(Regex("\\s+"), " ").trim()
    }
}
