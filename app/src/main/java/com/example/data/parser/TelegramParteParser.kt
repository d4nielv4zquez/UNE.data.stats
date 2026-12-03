package com.example.data.parser

import com.example.data.model.CubaProvinces
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
import com.example.data.model.ThermalPlant
import java.security.MessageDigest
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TelegramParteParser {

    // Verified official UNE & Provincial Empresa Eléctrica Telegram handles (from MEP / Granma / Cubadebate)
    private val officialHandles = setOf(
        "ceelh",
        "empresaelectricadelahabana",
        "empresaelectricamatanzas",
        "electrico1895",
        "electricastgo",
        "elecpinar",
        "eeartemisa",
        "electricamayabeque",
        "empresaelectricacienfuegos1",
        "informateessp",
        "eecav",
        "empresa_electrica",
        "eleclastunas",
        "elecholguin",
        "une_eeg",
        "osde_une",
        "unionelectrica",
        "electricacuba",
        "empresaelectricahabana",
        "eematanzasoficial",
        "eesantiagooficial",
        "eevillaclaraoficial"
    )

    // Official or institutional Cuban news / energy portals replicating UNE dispatches
    private val officialDomains = listOf(
        "unionelectrica.cu",
        "cubadebate.cu",
        "granma.cu",
        "acn.cu",
        "radiorebelde.cu",
        "juventudrebelde.cu",
        "canalcaribe.icrt.cu",
        "tribuna.cu",
        "giron.cu",
        "vanguardia.cu",
        "escambray.cu",
        "adelante.cu",
        "invasor.cu",
        "ahora.cu",
        "venceremos.cu",
        "periodico26.cu",
        "guerrillero.cu",
        "lademajagua.cu",
        "5septiembre.cu",
        "artemisadiario.cu",
        "sierramaestra.cu",
        "isladelajuventud.gob.cu",
        "lahabana.gob.cu",
        "mep.gob.cu"
    )

    private val nonOfficialSources = listOf(
        "cibercuba",
        "14ymedio",
        "eltoque",
        "periodicocubano",
        "directoriocubano",
        "cubanet",
        "oncubanews",
        "marti",
        "diariodecuba",
        "cubanoticias360",
        "asere",
        "monitorelectrico"
    )

    private val plantKeywords = listOf(
        "guiteras", "felton", "rente", "nuevitas", "santa cruz",
        "mariel", "cienfuegos", "energas", "termoelectrica", "cte", "patana"
    )

    fun isKnownOfficialHandle(handle: String): Boolean {
        val clean = handle.trim().lowercase(Locale.ROOT).removePrefix("@")
        return officialHandles.any { clean == it || clean.contains(it) }
    }

    fun isOfficialSourceUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase(Locale.ROOT)
        return officialDomains.any { lower.contains(it) }
    }

    fun isSenRelevantText(text: String): Boolean {
        val norm = normalizeForSearch(text)
        val keywords = listOf(
            "union electrica", "sistema electroenergetico", "sen ", "sen.", "sen,",
            "deficit", "termoelectrica", "cte ", "guiteras", "felton", "rente",
            "nuevitas", "apagon", "apagones", "afectacion electrica", "afectaciones electricas",
            "empresa electrica", "servicio electrico", "mw", "megawatt", "generacion distribuida",
            "fluido electrico", "corte electrico", "cortes electricos", "rotacion de bloques",
            "circuitos afectados", "sistema electrico"
        )
        return keywords.any { norm.contains(it) }
    }

    fun parseTextToParte(
        rawText: String,
        channelHandle: String,
        channelName: String? = null,
        titleOverride: String? = null,
        timestampMs: Long = System.currentTimeMillis(),
        sourceUrl: String? = null,
        forceOfficial: Boolean? = null,
        isLiveNetworkSource: Boolean = false
    ): ParteReport {
        val normalizedHandle = channelHandle.trim().ifEmpty { "@TelegramManual" }.let {
            if (it.startsWith("@") || it.contains(".")) it else "@$it"
        }
        val normText = normalizeForSearch("${titleOverride.orEmpty()} $rawText")
        val normOrigin = normalizeForSearch("${channelName.orEmpty()} $normalizedHandle ${sourceUrl.orEmpty()}")

        val explicitlyNonOfficial = nonOfficialSources.any { normOrigin.contains(it) }
        val inferredOfficial = !explicitlyNonOfficial && (
            isKnownOfficialHandle(normalizedHandle) ||
                isOfficialSourceUrl(sourceUrl) ||
                normOrigin.contains("cubadebate") ||
                normOrigin.contains("granma") ||
                normOrigin.contains("union electrica") ||
                normOrigin.contains("empresa electrica") ||
                normOrigin.contains("acn") ||
                normOrigin.contains("radio rebelde") ||
                normOrigin.contains("tribuna") ||
                normOrigin.contains("escambray") ||
                normOrigin.contains("vanguardia") ||
                normOrigin.contains("giron")
            )

        val isOfficial = forceOfficial ?: inferredOfficial

        val detectedProvince = detectProvince(normText)
        val isNationalIndicator = normText.contains("sistema electroenergetico") ||
            normText.contains("sen ") ||
            normText.contains("union electrica") ||
            normText.contains("todo el pais") ||
            normText.contains("horario pico") ||
            normText.contains("hora pico")

        val scope = if (detectedProvince != null && !isNationalIndicator) {
            "PROVINCIAL"
        } else {
            "NACIONAL"
        }

        // Extract MW numbers supporting Cuban formats ("1 615 MW", "1,615 MW", "1615 MW")
        // Prioritize peak ("hora pico" / "se estima") slice if available for national UNE reports
        val peakSlice = extractPeakSection(rawText)
        val searchSlice = peakSlice ?: rawText

        val deficitMw = extractMwNear(searchSlice, listOf("afectacion", "afectación", "deficit", "déficit", "afectados"))
            ?: extractMwNear(rawText, listOf("deficit", "déficit", "afectacion", "afectación", "afectados"))
            ?: 0

        val demandMw = extractMwNear(searchSlice, listOf("demanda maxima", "demanda máxima", "demanda"))
            ?: extractMwNear(rawText, listOf("demanda maxima", "demanda máxima", "demanda"))
            ?: 0

        var availabilityMw = extractMwNear(searchSlice, listOf("disponibilidad", "disponible"))
            ?: extractMwNear(rawText, listOf("disponibilidad", "disponible"))
            ?: 0

        if (availabilityMw == 0 && demandMw > 0 && deficitMw in 1 until demandMw) {
            availabilityMw = demandMw - deficitMw
        }
        val resolvedDeficit = if (deficitMw == 0 && demandMw > availabilityMw && availabilityMw > 0) {
            demandMw - availabilityMw
        } else {
            deficitMw
        }

        val detectedPlants = plantKeywords.filter { normText.contains(it) }
        val hasPlantOutage = detectedPlants.isNotEmpty() && (
            normText.contains("averia") || normText.contains("salida") ||
                normText.contains("salio") || normText.contains("mantenimiento") ||
                normText.contains("fuera de servicio") || normText.contains("fuera ") ||
                normText.contains("disparo") || normText.contains("limitacion")
            )

        val plantSummary = if (hasPlantOutage) {
            extractPlantSentence(rawText) ?: "Incidencias reportadas en ${detectedPlants.distinct().joinToString(", ").uppercase(Locale.ROOT)}."
        } else null

        val blockMatches = Regex("""(?i)(bloque\s*[0-9a-zA-Z]+|circuito\s*[a-zA-Z0-9\-]+)""")
            .findAll(rawText)
            .map { it.value.trim() }
            .distinct()
            .take(5)
            .toList()

        val circuitsSummary = when {
            blockMatches.isNotEmpty() -> "Reporta ${blockMatches.joinToString(", ")}."
            resolvedDeficit > 0 && scope == "NACIONAL" ->
                "Déficit estimado de ${formatNumber(resolvedDeficit)} MW${if (demandMw > 0) " frente a ${formatNumber(demandMw)} MW de demanda" else ""}."
            resolvedDeficit > 0 -> "Afectación reportada de ${formatNumber(resolvedDeficit)} MW en ${detectedProvince ?: "la red"}."
            else -> rawText.replace(Regex("\\s+"), " ").trim().take(150)
        }

        val timeFmt = SimpleDateFormat("dd MMM · HH:mm", Locale.forLanguageTag("es"))
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val resolvedChannelName = channelName?.takeIf { it.isNotBlank() } ?: when {
            isOfficial && detectedProvince != null && scope == "PROVINCIAL" -> "Empresa Eléctrica $detectedProvince"
            isOfficial -> "Unión Eléctrica / Prensa Oficial"
            else -> normalizedHandle
        }

        val resolvedTitle = titleOverride?.takeIf { it.isNotBlank() } ?: buildString {
            append(if (scope == "NACIONAL") "Parte Nacional SEN" else "Parte $detectedProvince")
            if (resolvedDeficit > 0) append(" · ${formatNumber(resolvedDeficit)} MW")
        }

        val extId = sourceUrl?.takeIf { it.isNotBlank() }
            ?: sha256("$normalizedHandle|${resolvedTitle.take(60)}|${rawText.take(160)}")

        return ParteReport(
            externalId = extId,
            title = resolvedTitle,
            channelName = resolvedChannelName,
            channelHandle = normalizedHandle,
            isOfficialChannel = isOfficial,
            scope = scope,
            province = if (scope == "PROVINCIAL") detectedProvince else detectedProvince,
            timestampEpochMs = timestampMs,
            timestampDisplay = "${timeFmt.format(Date(timestampMs))} h",
            dateKey = dateFmt.format(Date(timestampMs)),
            demandMw = demandMw,
            availabilityMw = availabilityMw,
            deficitMw = resolvedDeficit,
            affectedCircuitsSummary = circuitsSummary,
            plantIncidentSummary = plantSummary,
            fullText = rawText.trim(),
            sourceNote = when {
                isOfficial && sourceUrl != null -> "Fuente oficial verificada ($resolvedChannelName)"
                isOfficial -> "Canal oficial verificado ($normalizedHandle)"
                else -> "Fuente alternativa / comunitaria ($normalizedHandle)"
            },
            sourceUrl = sourceUrl,
            isLiveNetworkSource = isLiveNetworkSource
        )
    }

    /**
     * Updates ThermalPlant statuses in Room based on real phrases in national UNE dispatches.
     */
    fun deriveUpdatedPlants(
        existingPlants: List<ThermalPlant>,
        report: ParteReport
    ): List<ThermalPlant> {
        if (report.scope != "NACIONAL") return emptyList()
        val norm = normalizeForSearch(report.fullText)
        if (!norm.contains("averia") && !norm.contains("mantenimiento") && !norm.contains("limitacion")) {
            return emptyList()
        }

        val sentences = report.fullText.split(Regex("[.;\n]")).map { it.trim() }.filter { it.isNotEmpty() }
        val updated = mutableListOf<ThermalPlant>()

        val plantMatchers: Map<String, List<String>> = mapOf(
            "cte_rente" to listOf("rente", "antonio maceo"),
            "cte_felton" to listOf("felton", "lidio ramon perez"),
            "cte_nuevitas" to listOf("nuevitas", "10 de octubre", "diez de octubre"),
            "cte_guiteras" to listOf("guiteras", "antonio guiteras"),
            "cte_santa_cruz" to listOf("santa cruz", "ernesto guevara"),
            "cte_mariel" to listOf("mariel", "maximo gomez"),
            "cte_cienfuegos" to listOf("cienfuegos", "carlos manuel de cespedes"),
            "energas_patanas" to listOf("energas", "patana", "generacion distribuida", "combustible")
        )

        for (plant in existingPlants) {
            val keys = plantMatchers[plant.id] ?: continue
            val matchingSentences = sentences.filter { s ->
                val ns = normalizeForSearch(s)
                keys.any { k -> ns.contains(k) }
            }
            if (matchingSentences.isEmpty()) continue

            val combined = normalizeForSearch(matchingSentences.joinToString(" "))
            val newStatus = when {
                combined.contains("averia") || combined.contains("salio") || combined.contains("salida imprevista") ->
                    PlantStatus.AVERIA.name
                combined.contains("mantenimiento") ->
                    PlantStatus.MANTENIMIENTO.name
                combined.contains("limitacion") || combined.contains("combustible") || combined.contains("fuera") ->
                    PlantStatus.LIMITADA.name
                combined.contains("sincronizo") || combined.contains("en linea") ->
                    PlantStatus.OPERATIVA.name
                else -> plant.status
            }

            updated.add(
                plant.copy(
                    status = newStatus,
                    incidentNote = matchingSentences.joinToString(". "),
                    lastUpdated = report.timestampDisplay,
                    isCriticalNationalImpact = newStatus == PlantStatus.AVERIA.name
                )
            )
        }
        return updated
    }

    private fun detectProvince(normText: String): String? {
        return CubaProvinces.ALL.firstOrNull { province ->
            normText.contains(normalizeForSearch(province))
        }
    }

    private fun extractPeakSection(text: String): String? {
        val norm = normalizeForSearch(text)
        val idx = listOf(
            norm.indexOf("hora pico"),
            norm.indexOf("horario pico"),
            norm.indexOf("se estima para la noche"),
            norm.indexOf("para el pico")
        ).filter { it >= 0 }.minOrNull() ?: return null
        return text.substring(idx.coerceAtMost(text.length))
    }

    private fun extractPlantSentence(text: String): String? {
        val sentences = text.split(Regex("[.\n]")).map { it.trim() }.filter { it.isNotBlank() }
        val matched = sentences.filter { s ->
            val ns = normalizeForSearch(s)
            plantKeywords.any { ns.contains(it) } &&
                (ns.contains("averia") || ns.contains("mantenimiento") || ns.contains("salida") || ns.contains("fuera"))
        }
        return if (matched.isNotEmpty()) matched.take(2).joinToString(". ") else null
    }

    private fun extractMwNear(text: String, keywords: List<String>): Int? {
        val norm = normalizeForSearch(text)
        val mwNumberPattern = """([0-9](?:[\s.,]?[0-9]{3})|[0-9]{2,4})\s*mw"""
        for (kw in keywords) {
            val nkw = normalizeForSearch(kw)
            val forward = Regex("""$nkw[^0-9]{0,36}$mwNumberPattern""")
            forward.find(norm)?.let { match ->
                parseMwDigits(match.groupValues[1])?.let { return it }
            }
            val backward = Regex("""$mwNumberPattern[^.\n]{0,28}$nkw""")
            backward.find(norm)?.let { match ->
                parseMwDigits(match.groupValues[1])?.let { return it }
            }
        }
        return null
    }

    private fun parseMwDigits(raw: String): Int? {
        val digits = raw.replace(Regex("[^0-9]"), "")
        val num = digits.toIntOrNull() ?: return null
        return if (num in 20..6500) num else null
    }

    fun normalizeForSearch(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase(Locale.ROOT)
    }

    private fun formatNumber(value: Int): String = String.format(Locale.US, "%,d", value)

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(24)
    }
}
