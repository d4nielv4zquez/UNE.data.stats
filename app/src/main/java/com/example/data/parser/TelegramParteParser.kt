package com.example.data.parser

import com.example.data.model.CubaProvinces
import com.example.data.model.ParteReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TelegramParteParser {

    private val officialHandles = setOf(
        "@electricacuba",
        "@empresaelectricahabana",
        "@eematanzasoficial",
        "@eesantiagooficial",
        "@eevillaclaraoficial",
        "@union_electrica",
        "@une_cuba",
        "@empresaelectrica"
    )

    private val plantKeywords = listOf(
        "guiteras", "felton", "renté", "rente", "nuevitas", "santa cruz",
        "mariel", "cienfuegos", "energas", "energás", "termoeléctrica", "termoelectrica", "cte"
    )

    fun isKnownOfficialHandle(handle: String): Boolean {
        val clean = handle.trim().lowercase(Locale.ROOT).let {
            if (it.startsWith("@")) it else "@$it"
        }
        return officialHandles.any { clean.contains(it.removePrefix("@")) }
    }

    fun parseTextToParte(
        rawText: String,
        channelHandle: String,
        channelName: String? = null,
        forceOfficial: Boolean? = null
    ): ParteReport {
        val normalizedHandle = channelHandle.trim().ifEmpty { "@TelegramManual" }.let {
            if (it.startsWith("@")) it else "@$it"
        }
        val lower = rawText.lowercase(Locale.ROOT)
        val isOfficial = forceOfficial ?: (isKnownOfficialHandle(normalizedHandle) ||
            lower.contains("unión eléctrica") ||
            lower.contains("union electrica") ||
            lower.contains("empresa eléctrica") ||
            lower.contains("empresa electrica"))

        val detectedProvince = CubaProvinces.ALL.firstOrNull { province ->
            lower.contains(province.lowercase(Locale.ROOT))
        }
        val scope = if (detectedProvince != null && !lower.contains("sen ") && !lower.contains("todo el país")) {
            "PROVINCIAL"
        } else {
            "NACIONAL"
        }

        val deficitMw = extractMwNear(rawText, listOf("déficit", "deficit", "afectación", "afectacion", "afectados")) ?: 0
        val demandMw = extractMwNear(rawText, listOf("demanda")) ?: 0
        val availabilityMw = extractMwNear(rawText, listOf("disponibilidad", "disponible"))
            ?: if (demandMw > 0 && deficitMw in 1 until demandMw) demandMw - deficitMw else 0

        val detectedPlants = plantKeywords.filter { lower.contains(it) }
        val hasPlantOutage = detectedPlants.isNotEmpty() && (
            lower.contains("avería") || lower.contains("averia") ||
                lower.contains("salida") || lower.contains("salió") ||
                lower.contains("salio") || lower.contains("mantenimiento") ||
                lower.contains("fuera") || lower.contains("disparo")
            )

        val plantSummary = if (hasPlantOutage) {
            "Mención de termoeléctrica (${detectedPlants.distinct().joinToString(", ")}) en el parte."
        } else null

        val blockMatches = Regex("""(?i)(bloque\s*[0-9a-zA-Z]+|circuito\s*[a-zA-Z0-9\-]+)""")
            .findAll(rawText)
            .map { it.value.trim() }
            .distinct()
            .take(5)
            .toList()

        val circuitsSummary = when {
            blockMatches.isNotEmpty() -> "Reporta ${blockMatches.joinToString(", ")}."
            deficitMw > 0 -> "Déficit reportado de ${formatNumber(deficitMw)} MW."
            else -> rawText.trim().take(120)
        }

        val now = System.currentTimeMillis()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val resolvedChannelName = channelName?.takeIf { it.isNotBlank() } ?: when {
            isOfficial && detectedProvince != null -> "Empresa Eléctrica $detectedProvince"
            isOfficial -> "Canal Oficial UNE / Eléctrica"
            else -> normalizedHandle
        }

        val title = buildString {
            append(if (scope == "NACIONAL") "Parte Nacional" else "Parte $detectedProvince")
            if (deficitMw > 0) append(" · ${formatNumber(deficitMw)} MW")
        }

        return ParteReport(
            title = title,
            channelName = resolvedChannelName,
            channelHandle = normalizedHandle,
            isOfficialChannel = isOfficial,
            scope = scope,
            province = if (scope == "PROVINCIAL") detectedProvince else detectedProvince,
            timestampEpochMs = now,
            timestampDisplay = "Ingestado · ${timeFmt.format(Date(now))} h",
            dateKey = dateFmt.format(Date(now)),
            demandMw = demandMw,
            availabilityMw = availabilityMw,
            deficitMw = deficitMw,
            affectedCircuitsSummary = circuitsSummary,
            plantIncidentSummary = plantSummary,
            fullText = rawText.trim(),
            sourceNote = if (isOfficial) "Canal oficial verificado ($normalizedHandle)" else "Canal Telegram comunitario ($normalizedHandle)"
        )
    }

    private fun extractMwNear(text: String, keywords: List<String>): Int? {
        for (kw in keywords) {
            val regex = Regex("""(?i)$kw[^0-9]{0,28}([0-9][0-9.,\s]{1,6})\s*mw""")
            val match = regex.find(text)
            if (match != null) {
                val digits = match.groupValues[1].replace(Regex("[^0-9]"), "")
                digits.toIntOrNull()?.let { if (it in 10..6000) return it }
            }
            val reverseRegex = Regex("""(?i)([0-9][0-9.,\s]{1,6})\s*mw[^.\n]{0,25}$kw""")
            val revMatch = reverseRegex.find(text)
            if (revMatch != null) {
                val digits = revMatch.groupValues[1].replace(Regex("[^0-9]"), "")
                digits.toIntOrNull()?.let { if (it in 10..6000) return it }
            }
        }
        return null
    }

    private fun formatNumber(value: Int): String {
        return String.format(Locale.US, "%,d", value)
    }
}
