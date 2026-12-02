package com.example

import com.example.data.parser.TelegramParteParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramParteParserTest {

    @Test
    fun parsesOfficialNationalReportWithPlantOutage() {
        val raw = "PARTE UNE: Disponibilidad 1,920 MW y demanda 3,250 MW con déficit de 1,330 MW. Salida imprevista de CTE Guiteras por avería."
        val parsed = TelegramParteParser.parseTextToParte(
            rawText = raw,
            channelHandle = "@ElectricaCuba"
        )
        assertTrue(parsed.isOfficialChannel)
        assertEquals("NACIONAL", parsed.scope)
        assertEquals(3250, parsed.demandMw)
        assertEquals(1920, parsed.availabilityMw)
        assertEquals(1330, parsed.deficitMw)
        assertNotNull(parsed.plantIncidentSummary)
    }

    @Test
    fun parsesCommunityProvincialReport() {
        val raw = "La Habana: Corte en Bloque 2 y Circuito 1142. Déficit de 210 MW reportado por vecinos."
        val parsed = TelegramParteParser.parseTextToParte(
            rawText = raw,
            channelHandle = "@MonitorElectricoCU"
        )
        assertFalse(parsed.isOfficialChannel)
        assertEquals("PROVINCIAL", parsed.scope)
        assertEquals("La Habana", parsed.province)
        assertEquals(210, parsed.deficitMw)
        assertTrue(parsed.affectedCircuitsSummary.contains("Bloque 2"))
    }
}
