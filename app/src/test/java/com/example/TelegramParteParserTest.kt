package com.example

import com.example.data.local.SenPilotSeedData
import com.example.data.model.PlantStatus
import com.example.data.parser.TelegramParteParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramParteParserTest {

    @Test
    fun parsesCubadebateUneReportWithSpacedThousandsAndPeakForecast() {
        val raw = """
            La disponibilidad del SEN a las 06:00 horas es de 1 135 MW y la demanda 2 750 MW, con 1 615 MW afectados.
            Se estima para la hora pico una disponibilidad de 1 200 MW y una demanda máxima de 2 950 MW, para un déficit de 1 750 MW, por lo que se pronostica una afectación de 1 820 MW en este horario.
            Se encuentran en avería la unidad 5 de la CTE Renté y la unidad 2 de la CTE Felton. En mantenimiento la unidad 6 de Nuevitas.
        """.trimIndent()

        val parsed = TelegramParteParser.parseTextToParte(
            rawText = raw,
            channelHandle = "cubadebate.cu",
            sourceUrl = "https://www.cubadebate.cu/noticias/2026/12/02/une-sen/",
            isLiveNetworkSource = true
        )

        assertTrue(parsed.isOfficialChannel)
        assertTrue(parsed.isLiveNetworkSource)
        assertEquals("NACIONAL", parsed.scope)
        assertEquals(2950, parsed.demandMw)
        assertEquals(1200, parsed.availabilityMw)
        assertEquals(1820, parsed.deficitMw)
        assertNotNull(parsed.plantIncidentSummary)

        val updatedPlants = TelegramParteParser.deriveUpdatedPlants(
            SenPilotSeedData.thermalPlants,
            parsed
        )
        val rente = updatedPlants.firstOrNull { it.id == "cte_rente" }
        val nuevitas = updatedPlants.firstOrNull { it.id == "cte_nuevitas" }
        assertEquals(PlantStatus.AVERIA.name, rente?.status)
        assertEquals(PlantStatus.MANTENIMIENTO.name, nuevitas?.status)
    }

    @Test
    fun parsesOfficialLaHabanaTelegramHandle() {
        val raw = "La Habana: Bloque 2 y Circuito 1142 afectados de 10:00 a 14:00 h por déficit de 210 MW."
        val parsed = TelegramParteParser.parseTextToParte(
            rawText = raw,
            channelHandle = "@ceelh"
        )
        assertTrue(parsed.isOfficialChannel)
        assertEquals("PROVINCIAL", parsed.scope)
        assertEquals("La Habana", parsed.province)
        assertEquals(210, parsed.deficitMw)
        assertTrue(parsed.affectedCircuitsSummary.contains("Bloque 2"))
    }

    @Test
    fun parsesCommunityReportAsNonOfficial() {
        val raw = "Matanzas: Vecinos reportan corte en Cárdenas MT-18 por déficit de 140 MW."
        val parsed = TelegramParteParser.parseTextToParte(
            rawText = raw,
            channelHandle = "@MonitorElectricoCU"
        )
        assertFalse(parsed.isOfficialChannel)
        assertEquals("PROVINCIAL", parsed.scope)
        assertEquals("Matanzas", parsed.province)
    }

    @Test
    fun classifiesIndependentMediaAsNonOfficialAndProvincialPressAsOfficial() {
        val indie = TelegramParteParser.parseTextToParte(
            rawText = "Holguín sufre apagones prolongados con déficit de 1 680 MW en el sistema eléctrico.",
            channelHandle = "cibercuba.com",
            sourceUrl = "https://www.cibercuba.com/noticias/apagones-cuba-holguin",
            isLiveNetworkSource = true
        )
        assertFalse(indie.isOfficialChannel)
        assertEquals("Holguín", indie.province)

        val provincialOfficial = TelegramParteParser.parseTextToParte(
            rawText = "Villa Clara: Rotación de circuitos por déficit en el SEN de 1 500 MW.",
            channelHandle = "vanguardia.cu",
            sourceUrl = "https://www.vanguardia.cu/villa-clara/apagones",
            isLiveNetworkSource = true
        )
        assertTrue(provincialOfficial.isOfficialChannel)
        assertEquals("Villa Clara", provincialOfficial.province)
    }
}
