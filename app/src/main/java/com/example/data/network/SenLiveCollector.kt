package com.example.data.network

import android.text.Html
import android.util.Xml
import com.example.data.model.LiveSourceStatus
import com.example.data.model.ParteReport
import com.example.data.model.SourceKind
import com.example.data.model.TrackedTelegramChannel
import com.example.data.parser.TelegramParteParser
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

data class LiveSyncResult(
    val fetchedPartes: List<ParteReport>,
    val sourceStatuses: List<LiveSourceStatus>
)

class SenLiveCollector {

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private data class ProvincialFeedSpec(
        val province: String,
        val name: String,
        val domain: String,
        val feedUrl: String
    )

    private val provincialPressFeeds = listOf(
        ProvincialFeedSpec("Pinar del Río", "Guerrillero (Pinar)", "guerrillero.cu", "https://www.guerrillero.cu/feed/"),
        ProvincialFeedSpec("Artemisa", "El Artemiseño", "artemisadiario.cu", "https://www.artemisadiario.cu/feed/"),
        ProvincialFeedSpec("La Habana", "Tribuna de La Habana", "tribuna.cu", "https://www.tribuna.cu/feed/"),
        ProvincialFeedSpec("Matanzas", "Periódico Girón", "giron.cu", "https://www.giron.cu/feed/"),
        ProvincialFeedSpec("Cienfuegos", "5 de Septiembre", "5septiembre.cu", "https://www.5septiembre.cu/feed/"),
        ProvincialFeedSpec("Villa Clara", "Vanguardia", "vanguardia.cu", "https://www.vanguardia.cu/feed/"),
        ProvincialFeedSpec("Sancti Spíritus", "Escambray", "escambray.cu", "https://www.escambray.cu/feed/"),
        ProvincialFeedSpec("Ciego de Ávila", "Invasor", "invasor.cu", "https://www.invasor.cu/feed/"),
        ProvincialFeedSpec("Camagüey", "Adelante", "adelante.cu", "https://www.adelante.cu/feed/"),
        ProvincialFeedSpec("Las Tunas", "Periódico 26", "periodico26.cu", "https://www.periodico26.cu/feed/"),
        ProvincialFeedSpec("Holguín", "¡Ahora!", "ahora.cu", "https://www.ahora.cu/feed/"),
        ProvincialFeedSpec("Granma", "La Demajagua", "lademajagua.cu", "https://lademajagua.cu/feed/"),
        ProvincialFeedSpec("Santiago de Cuba", "Sierra Maestra", "sierramaestra.cu", "https://www.sierramaestra.cu/feed/"),
        ProvincialFeedSpec("Guantánamo", "Venceremos", "venceremos.cu", "https://www.venceremos.cu/feed/")
    )

    suspend fun syncAllSources(
        preferredProvince: String,
        provincialTelegramSlug: String?,
        customSources: Set<String>
    ): LiveSyncResult = coroutineScope {
        val jobs = mutableListOf<Deferred<Pair<LiveSourceStatus, List<ParteReport>>>>()

        // 1. Official & institutional national RSS feeds
        jobs += async {
            fetchRssFeed(
                url = "https://www.cubadebate.cu/etiqueta/union-electrica/feed/",
                sourceName = "Cubadebate · UNE",
                handleOrDomain = "cubadebate.cu",
                kind = SourceKind.RSS_FEED,
                forceOfficial = true,
                filterRelevant = false
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.cubadebate.cu/etiqueta/sistema-electroenergetico-nacional/feed/",
                sourceName = "Cubadebate · SEN",
                handleOrDomain = "cubadebate.cu/sen",
                kind = SourceKind.RSS_FEED,
                forceOfficial = true,
                filterRelevant = false
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.unionelectrica.cu/feed/",
                sourceName = "Unión Eléctrica (Web)",
                handleOrDomain = "unionelectrica.cu",
                kind = SourceKind.RSS_FEED,
                forceOfficial = true,
                filterRelevant = false
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.granma.cu/feed",
                sourceName = "Granma · Nacional",
                handleOrDomain = "granma.cu",
                kind = SourceKind.RSS_FEED,
                forceOfficial = true,
                filterRelevant = true
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.radiorebelde.cu/feed/",
                sourceName = "Radio Rebelde",
                handleOrDomain = "radiorebelde.cu",
                kind = SourceKind.RSS_FEED,
                forceOfficial = true,
                filterRelevant = true
            )
        }

        // 2. Non-official / independent Cuban news RSS feeds
        jobs += async {
            fetchRssFeed(
                url = "https://www.periodicocubano.com/feed/",
                sourceName = "Periódico Cubano",
                handleOrDomain = "periodicocubano.com",
                kind = SourceKind.RSS_FEED,
                forceOfficial = false,
                filterRelevant = true
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.directoriocubano.info/feed/",
                sourceName = "Directorio Cubano",
                handleOrDomain = "directoriocubano.info",
                kind = SourceKind.RSS_FEED,
                forceOfficial = false,
                filterRelevant = true
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://oncubanews.com/feed/",
                sourceName = "OnCuba News",
                handleOrDomain = "oncubanews.com",
                kind = SourceKind.RSS_FEED,
                forceOfficial = false,
                filterRelevant = true
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.14ymedio.com/rss/",
                sourceName = "14ymedio",
                handleOrDomain = "14ymedio.com",
                kind = SourceKind.RSS_FEED,
                forceOfficial = false,
                filterRelevant = true
            )
        }
        jobs += async {
            fetchRssFeed(
                url = "https://www.cibercuba.com/rss.xml",
                sourceName = "CiberCuba",
                handleOrDomain = "cibercuba.com",
                kind = SourceKind.RSS_FEED,
                forceOfficial = false,
                filterRelevant = true
            )
        }

        // 3. Real-time multi-source Google News RSS (National + Independent Media + All 4 Cuban Regions + Preferred Province)
        val queries = listOf(
            Triple(
                "Noticias SEN Nacional",
                "(\"Unión Eléctrica\" OR \"Sistema Electroenergético Nacional\" OR \"déficit eléctrico\") Cuba",
                null
            ),
            Triple(
                "Medios Alternativos SEN",
                "(site:cibercuba.com OR site:14ymedio.com OR site:eltoque.com OR site:periodicocubano.com OR site:directoriocubano.info OR site:cubanet.org) (\"apagón\" OR \"apagones\" OR \"Unión Eléctrica\" OR \"déficit\" OR \"termoeléctrica\")",
                null
            ),
            Triple(
                "Prensa Occidente (PR/ART/HAB/MAY/IJV)",
                "(\"Empresa Eléctrica\" OR \"apagones\" OR \"afectaciones eléctricas\" OR \"circuitos\") (\"Pinar del Río\" OR \"Artemisa\" OR \"La Habana\" OR \"Mayabeque\" OR \"Isla de la Juventud\")",
                null
            ),
            Triple(
                "Prensa Centro (MTZ/CFG/VC/SS/CA/CMG/LT)",
                "(\"Empresa Eléctrica\" OR \"apagones\" OR \"afectaciones eléctricas\" OR \"circuitos\") (\"Matanzas\" OR \"Cienfuegos\" OR \"Villa Clara\" OR \"Sancti Spíritus\" OR \"Ciego de Ávila\" OR \"Camagüey\" OR \"Las Tunas\")",
                null
            ),
            Triple(
                "Prensa Oriente (HOL/GRA/SCU/GTM)",
                "(\"Empresa Eléctrica\" OR \"apagones\" OR \"afectaciones eléctricas\" OR \"circuitos\") (\"Holguín\" OR \"Granma\" OR \"Santiago de Cuba\" OR \"Guantánamo\")",
                null
            ),
            Triple(
                "Noticias $preferredProvince",
                "(\"Empresa Eléctrica\" OR \"apagones\" OR \"afectaciones\" OR \"circuitos\") \"$preferredProvince\" Cuba",
                preferredProvince
            )
        )

        queries.forEach { (label, queryStr, provHint) ->
            val encoded = URLEncoder.encode(queryStr, "UTF-8")
            jobs += async {
                fetchRssFeed(
                    url = "https://news.google.com/rss/search?q=$encoded&hl=es-419&gl=CU&ceid=CU:es-419",
                    sourceName = label,
                    handleOrDomain = "news.google.com",
                    kind = SourceKind.NEWS_AGGREGATOR,
                    forceOfficial = null,
                    filterRelevant = true,
                    provinceHint = provHint
                )
            }
        }

        // 4. Provincial Newspapers RSS (all 14 provincial WordPress feeds)
        provincialPressFeeds.forEach { spec ->
            jobs += async {
                fetchRssFeed(
                    url = spec.feedUrl,
                    sourceName = spec.name,
                    handleOrDomain = spec.domain,
                    kind = SourceKind.RSS_FEED,
                    forceOfficial = true,
                    filterRelevant = true,
                    provinceHint = spec.province
                )
            }
        }

        // 5. Public Telegram Web Previews (preferred province + key provincial channels)
        val tgSlugs = buildSet {
            if (!provincialTelegramSlug.isNullOrBlank()) add(provincialTelegramSlug)
            add("@ceelh")
            add("@EmpresaElectricaMatanzas")
            add("@electrico1895")
            add("@electricastgo")
        }
        tgSlugs.forEach { slug ->
            jobs += async {
                fetchTelegramChannelWithStatus(
                    channelHandle = slug,
                    sourceName = "Telegram $slug"
                )
            }
        }

        // 6. User-added custom Telegram handles or RSS URLs
        customSources.forEach { custom ->
            if (custom.startsWith("http://", ignoreCase = true) || custom.startsWith("https://", ignoreCase = true)) {
                jobs += async {
                    fetchRssFeed(
                        url = custom,
                        sourceName = "Fuente RSS personalizada",
                        handleOrDomain = custom.substringAfter("://").substringBefore("/"),
                        kind = SourceKind.RSS_FEED,
                        forceOfficial = null,
                        filterRelevant = true
                    )
                }
            } else {
                jobs += async {
                    fetchTelegramChannelWithStatus(
                        channelHandle = custom,
                        sourceName = "Telegram $custom"
                    )
                }
            }
        }

        val results = jobs.awaitAll()
        val statuses = results.map { it.first }
        val allPartes = results.flatMap { it.second }
            .distinctBy { it.externalId }
            .sortedByDescending { it.timestampEpochMs }

        LiveSyncResult(fetchedPartes = allPartes, sourceStatuses = statuses)
    }

    suspend fun syncSingleSource(source: TrackedTelegramChannel): Pair<LiveSourceStatus, List<ParteReport>> {
        return when (source.kind) {
            SourceKind.TELEGRAM_PUBLIC -> fetchTelegramChannelWithStatus(source.handle, source.displayName)
            SourceKind.RSS_FEED -> fetchRssFeed(
                url = source.endpointUrl,
                sourceName = source.displayName,
                handleOrDomain = source.handle,
                kind = source.kind,
                forceOfficial = if (source.isOfficial) true else false,
                filterRelevant = !source.handle.contains("cubadebate.cu/") && !source.handle.contains("unionelectrica"),
                provinceHint = source.province
            )
            SourceKind.NEWS_AGGREGATOR -> fetchRssFeed(
                url = source.endpointUrl,
                sourceName = source.displayName,
                handleOrDomain = source.handle,
                kind = source.kind,
                forceOfficial = null,
                filterRelevant = true,
                provinceHint = source.province
            )
        }
    }

    suspend fun fetchLatestFromPublicChannel(channelHandle: String): Result<List<ParteReport>> =
        withContext(Dispatchers.IO) {
            val (status, items) = fetchTelegramChannelWithStatus(channelHandle, channelHandle)
            if (status.isSuccess && items.isNotEmpty()) {
                Result.success(items)
            } else {
                Result.failure(IllegalStateException(status.detailMessage))
            }
        }

    private suspend fun fetchTelegramChannelWithStatus(
        channelHandle: String,
        sourceName: String
    ): Pair<LiveSourceStatus, List<ParteReport>> = withContext(Dispatchers.IO) {
        val cleanSlug = channelHandle.trim()
            .removePrefix("@")
            .removePrefix("https://t.me/s/")
            .removePrefix("https://t.me/")
            .removePrefix("t.me/")
            .substringBefore("?")
            .trim('/')

        if (cleanSlug.isBlank()) {
            return@withContext LiveSourceStatus(
                sourceName = sourceName,
                handleOrDomain = channelHandle,
                kind = SourceKind.TELEGRAM_PUBLIC,
                isSuccess = false,
                itemsFound = 0,
                detailMessage = "Nombre de canal inválido."
            ) to emptyList()
        }

        val url = "https://t.me/s/$cleanSlug"
        runCatching {
            val html = executeGet(url)
            val textRegex = Regex(
                """<div class="tgme_widget_message_text[^"]*"[^>]*>(.*?)</div>""",
                setOf(RegexOption.DOT_MATCHES_ALL)
            )
            val timeRegex = Regex("""datetime="([^"]+)"""")
            val linkRegex = Regex("""data-post="([^"]+)"""")

            val messageTexts = textRegex.findAll(html).toList()
            if (messageTexts.isEmpty()) {
                val isRestricted = html.contains("tgme_page_extra") || html.contains("You can view and join") || html.contains("tgme_action_button_new")
                val reason = if (isRestricted) {
                    "Canal @$cleanSlug restringido en vista web; cubierto por prensa y agregadores."
                } else {
                    "Sin mensajes públicos visibles en t.me/s/$cleanSlug."
                }
                return@withContext LiveSourceStatus(
                    sourceName = sourceName,
                    handleOrDomain = "@$cleanSlug",
                    kind = SourceKind.TELEGRAM_PUBLIC,
                    isSuccess = false,
                    itemsFound = 0,
                    detailMessage = reason
                ) to emptyList()
            }

            val postMatches = linkRegex.findAll(html).map { it.groupValues[1] }.toList()
            val timeMatches = timeRegex.findAll(html).map { it.groupValues[1] }.toList()

            val recent = messageTexts.takeLast(8).reversed()
            val totalMsgs = messageTexts.size
            val parsed = recent.mapIndexedNotNull { revIdx, match ->
                val originalIdx = totalMsgs - 1 - revIdx
                val rawHtml = match.groupValues[1]
                    .replace("<br/>", "\n")
                    .replace("<br>", "\n")
                val plainText = Html.fromHtml(rawHtml, Html.FROM_HTML_MODE_COMPACT).toString().trim()
                if (plainText.length < 25) return@mapIndexedNotNull null

                val postSlug = postMatches.getOrNull(originalIdx)
                val postUrl = if (postSlug != null) "https://t.me/$postSlug" else url
                val ts = parseIsoDate(timeMatches.getOrNull(originalIdx)) ?: System.currentTimeMillis()

                TelegramParteParser.parseTextToParte(
                    rawText = plainText,
                    channelHandle = "@$cleanSlug",
                    timestampMs = ts,
                    sourceUrl = postUrl,
                    isLiveNetworkSource = true
                )
            }

            LiveSourceStatus(
                sourceName = sourceName,
                handleOrDomain = "@$cleanSlug",
                kind = SourceKind.TELEGRAM_PUBLIC,
                isSuccess = parsed.isNotEmpty(),
                itemsFound = parsed.size,
                detailMessage = if (parsed.isNotEmpty()) "${parsed.size} partes leídos en vivo" else "Sin partes relevantes"
            ) to parsed
        }.getOrElse { err ->
            LiveSourceStatus(
                sourceName = sourceName,
                handleOrDomain = "@$cleanSlug",
                kind = SourceKind.TELEGRAM_PUBLIC,
                isSuccess = false,
                itemsFound = 0,
                detailMessage = err.message ?: "Error de conexión con Telegram web"
            ) to emptyList()
        }
    }

    private suspend fun fetchRssFeed(
        url: String,
        sourceName: String,
        handleOrDomain: String,
        kind: SourceKind,
        forceOfficial: Boolean?,
        filterRelevant: Boolean,
        provinceHint: String? = null
    ): Pair<LiveSourceStatus, List<ParteReport>> = withContext(Dispatchers.IO) {
        runCatching {
            val xml = executeGet(url)
            val items = parseRssXml(xml)
            val converted = items.take(15).mapNotNull { item ->
                val combinedText = buildString {
                    append(item.title)
                    if (item.description.isNotBlank()) {
                        append("\n\n")
                        append(item.description)
                    }
                }
                if (filterRelevant && !TelegramParteParser.isSenRelevantText(combinedText)) {
                    return@mapNotNull null
                }

                val effectiveChannelName = item.sourceName ?: sourceName
                val effectiveHandle = item.sourceDomain ?: handleOrDomain
                val parsed = TelegramParteParser.parseTextToParte(
                    rawText = combinedText,
                    channelHandle = effectiveHandle,
                    channelName = effectiveChannelName,
                    titleOverride = item.title,
                    timestampMs = item.pubDateMs ?: System.currentTimeMillis(),
                    sourceUrl = item.link.ifBlank { url },
                    forceOfficial = forceOfficial,
                    isLiveNetworkSource = true
                )

                if (provinceHint != null && parsed.province == null) {
                    parsed.copy(scope = "PROVINCIAL", province = provinceHint)
                } else {
                    parsed
                }
            }

            LiveSourceStatus(
                sourceName = sourceName,
                handleOrDomain = handleOrDomain,
                kind = kind,
                isSuccess = true,
                itemsFound = converted.size,
                detailMessage = if (converted.isNotEmpty()) "${converted.size} reportes sincronizados" else "Conectado (sin notas eléctricas recientes)"
            ) to converted
        }.getOrElse { err ->
            LiveSourceStatus(
                sourceName = sourceName,
                handleOrDomain = handleOrDomain,
                kind = kind,
                isSuccess = false,
                itemsFound = 0,
                detailMessage = err.message ?: "Error al consultar fuente"
            ) to emptyList()
        }
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 PulsoSEN/2.0")
            .header("Accept", "application/rss+xml, application/xml, text/xml, text/html;q=0.9")
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code} en ${url.substringAfter("://").substringBefore("/")}")
            }
            response.body?.string().orEmpty()
        }
    }

    private data class RawRssItem(
        val title: String,
        val link: String,
        val description: String,
        val pubDateMs: Long?,
        val sourceName: String?,
        val sourceDomain: String?
    )

    private fun parseRssXml(xmlContent: String): List<RawRssItem> {
        val items = mutableListOf<RawRssItem>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xmlContent))

        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var contentEncoded = ""
        var pubDate: String? = null
        var sourceName: String? = null
        var sourceUrlAttr: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name?.lowercase(Locale.ROOT)
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (tagName) {
                        "item", "entry" -> {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            contentEncoded = ""
                            pubDate = null
                            sourceName = null
                            sourceUrlAttr = null
                        }
                        "title" -> if (insideItem) title = stripHtml(safeNextText(parser))
                        "link" -> if (insideItem) {
                            val href = parser.getAttributeValue(null, "href")
                            val text = safeNextText(parser)
                            link = href?.takeIf { it.isNotBlank() } ?: text.trim()
                        }
                        "description", "summary" -> if (insideItem) description = stripHtml(safeNextText(parser))
                        "content:encoded", "content" -> if (insideItem) contentEncoded = stripHtml(safeNextText(parser))
                        "pubdate", "published", "updated" -> if (insideItem) pubDate = safeNextText(parser).trim()
                        "source" -> if (insideItem) {
                            sourceUrlAttr = parser.getAttributeValue(null, "url")
                            sourceName = safeNextText(parser).trim().takeIf { it.isNotBlank() }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if ((tagName == "item" || tagName == "entry") && insideItem) {
                        val bestBody = if (contentEncoded.length > description.length) contentEncoded else description
                        if (title.isNotBlank()) {
                            items.add(
                                RawRssItem(
                                    title = title.trim(),
                                    link = link.trim(),
                                    description = bestBody.trim(),
                                    pubDateMs = parseRssDate(pubDate),
                                    sourceName = sourceName,
                                    sourceDomain = sourceUrlAttr?.substringAfter("://")?.substringBefore("/")
                                )
                            )
                        }
                        insideItem = false
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun stripHtml(raw: String): String {
        if (raw.isBlank()) return ""
        val normalizedBreaks = raw
            .replace("</p>", "\n")
            .replace("<br/>", "\n")
            .replace("<br>", "\n")
        return Html.fromHtml(normalizedBreaks, Html.FROM_HTML_MODE_COMPACT)
            .toString()
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun parseRssDate(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (p in patterns) {
            try {
                return SimpleDateFormat(p, Locale.ENGLISH).parse(raw)?.time
            } catch (_: Exception) { }
        }
        return parseIsoDate(raw)
    }

    private fun parseIsoDate(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val clean = raw.trim()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (p in patterns) {
            try {
                return SimpleDateFormat(p, Locale.US).parse(clean)?.time
            } catch (_: Exception) { }
        }
        return null
    }
}
