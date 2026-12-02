package com.example.data.network

import android.text.Html
import com.example.data.model.ParteReport
import com.example.data.parser.TelegramParteParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class PublicTelegramFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLatestFromPublicChannel(channelHandle: String): Result<List<ParteReport>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanSlug = channelHandle.trim().removePrefix("@").removePrefix("https://t.me/").removePrefix("t.me/").removePrefix("s/")
                require(cleanSlug.isNotBlank()) { "El canal de Telegram está vacío." }

                val url = "https://t.me/s/$cleanSlug"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) PulsoSEN/1.0")
                    .build()

                val html = client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("No se pudo acceder a t.me/s/$cleanSlug (HTTP ${response.code}).")
                    }
                    response.body?.string().orEmpty()
                }

                val messageRegex = Regex(
                    """<div class="tgme_widget_message_text[^"]*"[^>]*>(.*?)</div>""",
                    setOf(RegexOption.DOT_MATCHES_ALL)
                )

                val matches = messageRegex.findAll(html).toList().takeLast(3).reversed()
                if (matches.isEmpty()) {
                    error("No se encontraron mensajes públicos visibles en @$cleanSlug.")
                }

                matches.map { match ->
                    val rawHtml = match.groupValues[1]
                        .replace("<br/>", "\n")
                        .replace("<br>", "\n")
                    val plainText = Html.fromHtml(rawHtml, Html.FROM_HTML_MODE_COMPACT).toString().trim()
                    TelegramParteParser.parseTextToParte(
                        rawText = plainText,
                        channelHandle = "@$cleanSlug"
                    )
                }
            }
        }
}
