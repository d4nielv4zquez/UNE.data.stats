package com.example.data.local

import com.example.data.model.CircuitInfo
import com.example.data.model.CircuitStatus
import com.example.data.model.CubaProvinces
import com.example.data.model.DailySenStat
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
import com.example.data.model.ThermalPlant
import com.example.data.model.TrackedTelegramChannel

object SenPilotSeedData {

    val trackedChannels: List<TrackedTelegramChannel> = listOf(
        TrackedTelegramChannel(
            handle = "@ElectricaCuba",
            displayName = "Unión Eléctrica UNE",
            scopeLabel = "Nacional",
            isOfficial = true,
            description = "Canal oficial nacional con partes diarios de disponibilidad, demanda, déficit y averías en CTE."
        ),
        TrackedTelegramChannel(
            handle = "@EmpresaElectricaHabana",
            displayName = "Empresa Eléctrica La Habana",
            scopeLabel = "La Habana",
            isOfficial = true,
            description = "Canal oficial provincial con programación de bloques B1-B4, emergencias y circuitos."
        ),
        TrackedTelegramChannel(
            handle = "@EEMatanzasOficial",
            displayName = "Empresa Eléctrica Matanzas",
            scopeLabel = "Matanzas",
            isOfficial = true,
            description = "Canal oficial de Matanzas sobre rotación de circuitos y estado de enlace con CTE Guiteras."
        ),
        TrackedTelegramChannel(
            handle = "@EESantiagoOficial",
            displayName = "Empresa Eléctrica Santiago",
            scopeLabel = "Santiago de Cuba",
            isOfficial = true,
            description = "Canal oficial de Santiago de Cuba con afectaciones por bloques y reportes de CTE Renté."
        ),
        TrackedTelegramChannel(
            handle = "@EEVillaClaraOficial",
            displayName = "Empresa Eléctrica Villa Clara",
            scopeLabel = "Villa Clara",
            isOfficial = true,
            description = "Canal oficial de Villa Clara con horarios de circuitos urbanos y rurales."
        ),
        TrackedTelegramChannel(
            handle = "@MonitorElectricoCU",
            displayName = "Monitor Eléctrico Ciudadano",
            scopeLabel = "Nacional / Varias",
            isOfficial = false,
            description = "Canal comunitario de Telegram que consolida reportes ciudadanos de cortes y restablecimientos."
        ),
        TrackedTelegramChannel(
            handle = "@CircuitosHabanaComunidad",
            displayName = "Red Vecinal Circuitos Habana",
            scopeLabel = "La Habana",
            isOfficial = false,
            description = "Canal comunitario donde usuarios reportan en tiempo real apagones por reparto y circuito."
        )
    )

    val thermalPlants: List<ThermalPlant> = listOf(
        ThermalPlant(
            id = "cte_rente",
            name = "CTE Antonio Maceo (Renté)",
            shortName = "CTE Renté",
            province = "Santiago de Cuba",
            unitStatusSummary = "Unidad 5 en avería · Unidad 3 y 6 en línea",
            status = PlantStatus.AVERIA.name,
            availableMw = 165,
            capacityMw = 380,
            incidentNote = "Salida imprevista de la Unidad 5 a las 04:40 h por salidero en caldera. En proceso de enfriamiento.",
            lastUpdated = "Hoy 06:30 h",
            isCriticalNationalImpact = true
        ),
        ThermalPlant(
            id = "cte_felton",
            name = "CTE Lidio Ramón Pérez (Felton)",
            shortName = "CTE Felton",
            province = "Holguín",
            unitStatusSummary = "Unidad 1 en línea · Unidad 2 fuera por avería",
            status = PlantStatus.AVERIA.name,
            availableMw = 215,
            capacityMw = 480,
            incidentNote = "Unidad 1 aporta 215 MW estables. Unidad 2 permanece fuera de servicio por reparación capital.",
            lastUpdated = "Hoy 06:15 h",
            isCriticalNationalImpact = true
        ),
        ThermalPlant(
            id = "cte_nuevitas",
            name = "CTE 10 de Octubre (Nuevitas)",
            shortName = "CTE Nuevitas",
            province = "Camagüey",
            unitStatusSummary = "Unidad 5 operativa · Unidad 6 en mantenimiento",
            status = PlantStatus.MANTENIMIENTO.name,
            availableMw = 105,
            capacityMw = 230,
            incidentNote = "Unidad 6 en mantenimiento ligero programado (10 días) para limpieza de regeneradores.",
            lastUpdated = "Hoy 06:00 h",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_guiteras",
            name = "CTE Antonio Guiteras",
            shortName = "CTE Guiteras",
            province = "Matanzas",
            unitStatusSummary = "Bloque único sincronizado con limitación técnica",
            status = PlantStatus.LIMITADA.name,
            availableMw = 245,
            capacityMw = 295,
            incidentNote = "Generando 245 MW estables al SEN; mantiene limitación de 50 MW por temperatura en bomba de alimentación.",
            lastUpdated = "Hoy 06:45 h",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_santa_cruz",
            name = "CTE Ernesto Guevara (Santa Cruz)",
            shortName = "CTE Santa Cruz",
            province = "Mayabeque",
            unitStatusSummary = "Unidades 1 y 3 en línea · Unidad 2 en mantenimiento",
            status = PlantStatus.MANTENIMIENTO.name,
            availableMw = 155,
            capacityMw = 260,
            incidentNote = "Unidad 2 en mantenimiento programado de turbina.",
            lastUpdated = "Hoy 06:10 h",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_mariel",
            name = "CTE Máximo Gómez (Mariel)",
            shortName = "CTE Mariel",
            province = "Artemisa",
            unitStatusSummary = "Unidades 6 y 8 sincronizadas · Motores con límite de diésel",
            status = PlantStatus.LIMITADA.name,
            availableMw = 175,
            capacityMw = 270,
            incidentNote = "Limitaciones parciales en generación distribuida asociada por disponibilidad de fuel.",
            lastUpdated = "Hoy 06:05 h",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_cienfuegos",
            name = "CTE Carlos Manuel de Céspedes",
            shortName = "CTE Cienfuegos",
            province = "Cienfuegos",
            unitStatusSummary = "Unidades 3 y 4 sincronizadas al SEN",
            status = PlantStatus.OPERATIVA.name,
            availableMw = 260,
            capacityMw = 300,
            incidentNote = "Operación estable dentro de parámetros nominales.",
            lastUpdated = "Hoy 06:00 h",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "energas_patanas",
            name = "Energás y Centrales Flotantes",
            shortName = "Energás / Patanas",
            province = "Varios polos",
            unitStatusSummary = "Boca de Jaruco, Varadero y patanas de La Habana/Santiago",
            status = PlantStatus.LIMITADA.name,
            availableMw = 620,
            capacityMw = 940,
            incidentNote = "320 MW indisponibles en motores de generación distribuida y patanas por déficit de combustible.",
            lastUpdated = "Hoy 06:30 h",
            isCriticalNationalImpact = false
        )
    )

    fun initialPartes(nowMs: Long): List<ParteReport> = listOf(
        ParteReport(
            title = "Parte Nacional SEN · Mañana (06:30 h)",
            channelName = "Unión Eléctrica UNE",
            channelHandle = "@ElectricaCuba",
            isOfficialChannel = true,
            scope = "NACIONAL",
            province = null,
            timestampEpochMs = nowMs - 20 * 60_000L,
            timestampDisplay = "Hoy · 06:30 h",
            dateKey = "2026-12-02",
            demandMw = 3180,
            availabilityMw = 1940,
            deficitMw = 1240,
            affectedCircuitsSummary = "Afectación estimada de 1,240 MW en horario pico nocturno en todo el país.",
            plantIncidentSummary = "Salida imprevista de Unidad 5 de CTE Renté (salidero en caldera). Felton U2 y Nuevitas U6 fuera.",
            fullText = "PARTE INFORMATIVO SEN (06:30 h): La disponibilidad del SEN es de 1,940 MW y la demanda de 2,710 MW, con 770 MW afectados en la mañana. Para el horario pico nocturno se estima una demanda máxima de 3,180 MW y una afectación de 1,240 MW. Se reporta avería en la Unidad 5 de CTE Renté (salidero en caldera). Permanecen en mantenimiento Unidad 2 de Santa Cruz y Unidad 6 de Nuevitas, además de 320 MW fuera por déficit de combustible.",
            sourceNote = "Canal oficial nacional verificado"
        ),
        ParteReport(
            title = "Programación de Bloques B1-B4 · La Habana",
            channelName = "Empresa Eléctrica La Habana",
            channelHandle = "@EmpresaElectricaHabana",
            isOfficialChannel = true,
            scope = "PROVINCIAL",
            province = "La Habana",
            timestampEpochMs = nowMs - 45 * 60_000L,
            timestampDisplay = "Hoy · 06:05 h",
            dateKey = "2026-12-02",
            demandMw = 720,
            availabilityMw = 510,
            deficitMw = 210,
            affectedCircuitsSummary = "Bloque 2 afectado 06:00-10:00 h; Bloque 4 previsto 10:00-14:00 h. Circuitos 1142, 204 y 318.",
            plantIncidentSummary = null,
            fullText = "EMPRESA ELÉCTRICA DE LA HABANA: Debido al déficit de generación nacional de 1,240 MW previsto para hoy, se aplica rotación de bloques de 4 horas. Bloque 2 (Vedado Sur, Cerro, 10 de Octubre) en afectación de 06:00 a 10:00 h. Bloque 4 (Playa, Marianao, Lisa) previsto de 10:00 a 14:00 h.",
            sourceNote = "Canal oficial provincial verificado"
        ),
        ParteReport(
            title = "Reporte Vecinal: Apagón en circuito 204 Santos Suárez",
            channelName = "Red Vecinal Circuitos Habana",
            channelHandle = "@CircuitosHabanaComunidad",
            isOfficialChannel = false,
            scope = "PROVINCIAL",
            province = "La Habana",
            timestampEpochMs = nowMs - 70 * 60_000L,
            timestampDisplay = "Hoy · 05:40 h",
            dateKey = "2026-12-02",
            demandMw = 720,
            availabilityMw = 510,
            deficitMw = 210,
            affectedCircuitsSummary = "Circuito 204 (Santos Suárez / Víbora) sin fluido desde las 05:35 h antes del cambio de bloque.",
            plantIncidentSummary = null,
            fullText = "REPORTE COMUNITARIO: Vecinos reportan corte anticipado en el Circuito 204 (Santos Suárez, Víbora) desde las 05:35 h coincidiendo con la salida de Renté U5.",
            sourceNote = "Canal comunitario de Telegram (no oficial)"
        ),
        ParteReport(
            title = "Actualización de Circuitos y Enlace Guiteras · Matanzas",
            channelName = "Empresa Eléctrica Matanzas",
            channelHandle = "@EEMatanzasOficial",
            isOfficialChannel = true,
            scope = "PROVINCIAL",
            province = "Matanzas",
            timestampEpochMs = nowMs - 110 * 60_000L,
            timestampDisplay = "Hoy · 05:00 h",
            dateKey = "2026-12-02",
            demandMw = 265,
            availabilityMw = 155,
            deficitMw = 110,
            affectedCircuitsSummary = "Circuitos MT-18 (Cárdenas), MT-07 (Versalles) y MT-31 (Jovellanos) afectados por déficit.",
            plantIncidentSummary = "CTE Antonio Guiteras mantiene generación estable de 245 MW.",
            fullText = "EMPRESA ELÉCTRICA MATANZAS: Afectación provincial de 110 MW en la madrugada. Circuitos MT-18 Cárdenas y MT-31 Jovellanos fuera de servicio desde las 04:15 h. Guiteras se mantiene sincronizada con 245 MW.",
            sourceNote = "Canal oficial provincial verificado"
        ),
        ParteReport(
            title = "Alerta Santiago de Cuba tras disparo de Renté U5",
            channelName = "Empresa Eléctrica Santiago",
            channelHandle = "@EESantiagoOficial",
            isOfficialChannel = true,
            scope = "PROVINCIAL",
            province = "Santiago de Cuba",
            timestampEpochMs = nowMs - 130 * 60_000L,
            timestampDisplay = "Hoy · 04:45 h",
            dateKey = "2026-12-02",
            demandMw = 290,
            availabilityMw = 135,
            deficitMw = 155,
            affectedCircuitsSummary = "Circuitos SC-14 (Vista Alegre), SC-22 (Sueño) y SC-41 (Palma Soriano) desconectados por emergencia.",
            plantIncidentSummary = "Unidad 5 de CTE Antonio Maceo (Renté) salió del SEN a las 04:40 h.",
            fullText = "AVISO URGENTE SANTIAGO DE CUBA: Tras la salida imprevista de la Unidad 5 de CTE Renté a las 04:40 h, se incrementan los cortes por déficit de emergencia en los circuitos SC-14, SC-22 y municipios Palma Soriano y Contramaestre.",
            sourceNote = "Canal oficial provincial verificado"
        ),
        ParteReport(
            title = "Resumen Nocturno SEN · Cierre de ayer",
            channelName = "Unión Eléctrica UNE",
            channelHandle = "@ElectricaCuba",
            isOfficialChannel = true,
            scope = "NACIONAL",
            province = null,
            timestampEpochMs = nowMs - 10 * 3_600_000L,
            timestampDisplay = "Ayer · 20:50 h",
            dateKey = "2026-12-01",
            demandMw = 3290,
            availabilityMw = 1910,
            deficitMw = 1380,
            affectedCircuitsSummary = "Máxima afectación de ayer alcanzó 1,380 MW a las 19:40 h por alta demanda nocturna.",
            plantIncidentSummary = "Felton U2 y Mariel con déficit de fuel; Guiteras aportando 245 MW.",
            fullText = "RESUMEN NOCTURNO UNE (01 Dic): La máxima afectación registrada fue de 1,380 MW a las 19:40 horas, coincidiendo con la hora pico. La demanda alcanzó 3,290 MW frente a una disponibilidad de 1,910 MW.",
            sourceNote = "Canal oficial nacional verificado"
        ),
        ParteReport(
            title = "Consolidado Ciudadano · Villa Clara y Centro",
            channelName = "Monitor Eléctrico Ciudadano",
            channelHandle = "@MonitorElectricoCU",
            isOfficialChannel = false,
            scope = "PROVINCIAL",
            province = "Villa Clara",
            timestampEpochMs = nowMs - 14 * 3_600_000L,
            timestampDisplay = "Ayer · 16:40 h",
            dateKey = "2026-12-01",
            demandMw = 230,
            availabilityMw = 120,
            deficitMw = 110,
            affectedCircuitsSummary = "Circuitos VC-09 (Santa Clara Sur), VC-16 (Placetas) y VC-21 (Sagua la Grande) con 6h de corte.",
            plantIncidentSummary = null,
            fullText = "MONITOR ELÉCTRICO CU: Usuarios de Villa Clara reportan cortes prolongados de hasta 6 horas continuas en Santa Clara Sur (VC-09) y Placetas (VC-16) durante la tarde.",
            sourceNote = "Canal comunitario de Telegram (no oficial)"
        )
    )

    val initialCircuits: List<CircuitInfo> = listOf(
        // La Habana
        CircuitInfo("hab_1142", "La Habana", "C-1142", "Plaza de la Revolución", "Vedado Sur, Calle 23 a Zapata", "Bloque 2", CircuitStatus.AFECTADO.name, "06:00 h", "10:00 h", "@EmpresaElectricaHabana", true, isStarred = true),
        CircuitInfo("hab_204", "La Habana", "C-204", "Diez de Octubre", "Santos Suárez, Víbora", "Bloque 2", CircuitStatus.AFECTADO.name, "05:35 h", "10:00 h", "@CircuitosHabanaComunidad", false, isStarred = true),
        CircuitInfo("hab_318", "La Habana", "C-318", "Playa", "Miramar, Kohly, Almendares", "Bloque 4", CircuitStatus.PROXIMO.name, "Prog. 10:00 h", "14:00 h", "@EmpresaElectricaHabana", true),
        CircuitInfo("hab_411", "La Habana", "C-411", "Boyeros", "Fontanar, Wajay, Abel Santamaría", "Bloque 1", CircuitStatus.CON_SERVICIO.name, "Restablecido 04:00 h", "Próx. 14:00 h", "@EmpresaElectricaHabana", true),
        CircuitInfo("hab_509", "La Habana", "C-509", "Habana del Este", "Alamar Zonas 6 y 8", "Bloque 3", CircuitStatus.CON_SERVICIO.name, "Restablecido 02:00 h", "Próx. 18:00 h", "@EmpresaElectricaHabana", true),

        // Matanzas
        CircuitInfo("mat_18", "Matanzas", "MT-18", "Cárdenas", "Centro Histórico, Versalles Cárdenas", "Bloque A", CircuitStatus.AFECTADO.name, "04:15 h", "09:15 h", "@EEMatanzasOficial", true, isStarred = true),
        CircuitInfo("mat_07", "Matanzas", "MT-07", "Matanzas", "Versalles, Pueblo Nuevo", "Bloque B", CircuitStatus.PROXIMO.name, "Prog. 09:30 h", "14:30 h", "@EEMatanzasOficial", true),
        CircuitInfo("mat_31", "Matanzas", "MT-31", "Jovellanos", "Casco Urbano, Carlos Rojas", "Bloque A", CircuitStatus.AFECTADO.name, "04:15 h", "09:15 h", "@EEMatanzasOficial", true),

        // Santiago de Cuba
        CircuitInfo("scu_14", "Santiago de Cuba", "SC-14", "Santiago de Cuba", "Vista Alegre, Sueño", "Bloque 1", CircuitStatus.AFECTADO.name, "04:45 h", "10:45 h", "@EESantiagoOficial", true),
        CircuitInfo("scu_22", "Santiago de Cuba", "SC-22", "Santiago de Cuba", "José Martí, Altamira", "Bloque 2", CircuitStatus.AFECTADO.name, "04:45 h", "10:45 h", "@EESantiagoOficial", true),
        CircuitInfo("scu_41", "Santiago de Cuba", "SC-41", "Palma Soriano", "Centro Urbano, Dos Ríos", "Bloque 3", CircuitStatus.PROXIMO.name, "Prog. 11:00 h", "17:00 h", "@EESantiagoOficial", true),

        // Villa Clara
        CircuitInfo("vcl_09", "Villa Clara", "VC-09", "Santa Clara", "Condado Sur, Vigía", "Bloque 2", CircuitStatus.AFECTADO.name, "05:00 h", "11:00 h", "@EEVillaClaraOficial", true),
        CircuitInfo("vcl_16", "Villa Clara", "VC-16", "Placetas", "Zona Sur, Báez", "Bloque 3", CircuitStatus.PROXIMO.name, "Prog. 11:00 h", "17:00 h", "@MonitorElectricoCU", false),

        // Other provinces so every single one of the 16 territories has live pilot data!
        CircuitInfo("pri_04", "Pinar del Río", "PR-04", "Pinar del Río", "Hermanos Cruz, Centro", "Bloque 1", CircuitStatus.AFECTADO.name, "05:30 h", "11:30 h", "@ElectricaCuba", true),
        CircuitInfo("art_12", "Artemisa", "AR-12", "Artemisa", "Zona Urbana, Cañas", "Bloque 2", CircuitStatus.AFECTADO.name, "06:00 h", "11:00 h", "@MonitorElectricoCU", false),
        CircuitInfo("may_06", "Mayabeque", "MY-06", "San José de las Lajas", "Centro, Jamaica", "Bloque 3", CircuitStatus.PROXIMO.name, "Prog. 10:00 h", "15:00 h", "@MonitorElectricoCU", false),
        CircuitInfo("cfg_05", "Cienfuegos", "CF-05", "Cienfuegos", "Punta Gorda, Pueblo Griffo", "Bloque 1", CircuitStatus.CON_SERVICIO.name, "Restablecido 05:00 h", "Próx. 13:00 h", "@ElectricaCuba", true),
        CircuitInfo("ssp_08", "Sancti Spíritus", "SS-08", "Sancti Spíritus", "Los Olivos, Colón", "Bloque 2", CircuitStatus.AFECTADO.name, "04:30 h", "10:30 h", "@MonitorElectricoCU", false),
        CircuitInfo("cav_11", "Ciego de Ávila", "CA-11", "Ciego de Ávila", "Micro A, Vista Hermosa", "Bloque 4", CircuitStatus.AFECTADO.name, "05:00 h", "11:00 h", "@MonitorElectricoCU", false),
        CircuitInfo("cmg_19", "Camagüey", "CM-19", "Camagüey", "La Vigía, Garrido", "Bloque 2", CircuitStatus.AFECTADO.name, "04:00 h", "10:00 h", "@ElectricaCuba", true),
        CircuitInfo("ltu_07", "Las Tunas", "LT-07", "Las Tunas", "Buena Vista, Velázquez", "Bloque 1", CircuitStatus.AFECTADO.name, "05:15 h", "11:15 h", "@MonitorElectricoCU", false),
        CircuitInfo("hol_15", "Holguín", "HG-15", "Holguín", "Peralta, Pueblo Nuevo", "Bloque 3", CircuitStatus.AFECTADO.name, "04:50 h", "10:50 h", "@ElectricaCuba", true),
        CircuitInfo("gra_10", "Granma", "GR-10", "Bayamo", "Jesús Menéndez, El Valle", "Bloque 2", CircuitStatus.AFECTADO.name, "04:30 h", "10:30 h", "@MonitorElectricoCU", false),
        CircuitInfo("gtm_03", "Guantánamo", "GT-03", "Guantánamo", "Caribe, Centro Sur", "Bloque 1", CircuitStatus.AFECTADO.name, "05:00 h", "11:00 h", "@MonitorElectricoCU", false),
        CircuitInfo("ijv_02", "Isla de la Juventud", "IJ-02", "Nueva Gerona", "Sierra Caballos, Micro 70", "Bloque Ún.", CircuitStatus.CON_SERVICIO.name, "Estable", "Sin corte prog.", "@ElectricaCuba", true)
    )

    fun initialDailyStats(): List<DailySenStat> {
        val list = mutableListOf<DailySenStat>()

        // Historical monthly snapshots (Jul 2026 - Oct 2026, 5 representative days per month so monthly history is accurate and rich)
        data class MonthSeed(
            val monthKey: String,
            val monthLabel: String,
            val baseDemand: Int,
            val baseDeficit: Int,
            val outageHours: Float,
            val issue: String
        )
        val pastMonths = listOf(
            MonthSeed("2026-07", "Jul 2026", 3420, 1180, 9.2f, "Alta demanda de verano · Felton U2 fuera"),
            MonthSeed("2026-08", "Ago 2026", 3540, 1410, 11.4f, "Pico estival + salida temporal Guiteras (48h)"),
            MonthSeed("2026-09", "Sep 2026", 3460, 1320, 10.6f, "Limitaciones de combustible en generación distribuida"),
            MonthSeed("2026-10", "Oct 2026", 3310, 1260, 10.1f, "Mantenimiento en Santa Cruz U2 y déficit fuel")
        )

        for (m in pastMonths) {
            for (d in listOf(3, 9, 15, 21, 27)) {
                val dayStr = d.toString().padStart(2, '0')
                val demand = m.baseDemand + ((d % 4) - 1) * 45
                val deficit = m.baseDeficit + ((d % 3) - 1) * 85
                val avail = (demand - deficit).coerceAtLeast(1500)
                list.add(
                    DailySenStat(
                        dateKey = "${m.monthKey}-$dayStr",
                        dayLabel = "$dayStr ${m.monthLabel.take(3)}",
                        monthKey = m.monthKey,
                        monthLabel = m.monthLabel,
                        maxDemandMw = demand,
                        availabilityAtPeakMw = avail,
                        maxDeficitMw = deficit,
                        outageHoursAvg = m.outageHours + ((d % 3) * 0.4f),
                        mainPlantIssue = m.issue,
                        officialReportsCount = 2,
                        communityReportsCount = 3 + (d % 3)
                    )
                )
            }
        }

        // Full 30-day continuous history: Nov 3 to Nov 30 (28 days) + Dec 1 & Dec 2 (30 days total!)
        val novIssues = listOf(
            "Guiteras operando estable · déficit de fuel en patanas",
            "Salida imprevista Renté U3 por fallo eléctrico",
            "Nuevitas U6 entra a mantenimiento programado",
            "Cienfuegos U4 limita carga por caldera",
            "Felton U2 en reparación; Mariel U6 con baja reserva"
        )
        for (day in 3..30) {
            val dayStr = day.toString().padStart(2, '0')
            val wave = ((day * 7) % 5) - 2 // -2..2
            val spike = if (day == 14 || day == 22 || day == 28) 210 else 0
            val demand = 3150 + wave * 40 + (if (day > 20) 50 else 0)
            val deficit = (1090 + wave * 75 + spike).coerceIn(720, 1560)
            val avail = demand - deficit
            list.add(
                DailySenStat(
                    dateKey = "2026-11-$dayStr",
                    dayLabel = "$dayStr Nov",
                    monthKey = "2026-11",
                    monthLabel = "Nov 2026",
                    maxDemandMw = demand,
                    availabilityAtPeakMw = avail,
                    maxDeficitMw = deficit,
                    outageHoursAvg = (deficit / 120f).coerceIn(5.5f, 14.5f),
                    mainPlantIssue = novIssues[day % novIssues.size],
                    officialReportsCount = 2,
                    communityReportsCount = 4 + (day % 4)
                )
            )
        }

        // Dec 1 & Dec 2 (Today)
        list.add(
            DailySenStat(
                dateKey = "2026-12-01",
                dayLabel = "01 Dic",
                monthKey = "2026-12",
                monthLabel = "Dic 2026",
                maxDemandMw = 3290,
                availabilityAtPeakMw = 1910,
                maxDeficitMw = 1380,
                outageHoursAvg = 11.5f,
                mainPlantIssue = "Felton U2 y Nuevitas U6 fuera; déficit de fuel en 320 MW",
                officialReportsCount = 3,
                communityReportsCount = 5
            )
        )
        list.add(
            DailySenStat(
                dateKey = "2026-12-02",
                dayLabel = "02 Dic",
                monthKey = "2026-12",
                monthLabel = "Dic 2026",
                maxDemandMw = 3180,
                availabilityAtPeakMw = 1940,
                maxDeficitMw = 1240,
                outageHoursAvg = 10.4f,
                mainPlantIssue = "Salida imprevista CTE Renté U5 (04:40 h) por salidero en caldera",
                officialReportsCount = 4,
                communityReportsCount = 6
            )
        )

        return list
    }

    fun buildSimulatedTelegramUpdate(step: Int, nowMs: Long): ParteReport {
        return when (step % 3) {
            0 -> ParteReport(
                title = "Parte Especial UNE · Mediodía",
                channelName = "Unión Eléctrica UNE",
                channelHandle = "@ElectricaCuba",
                isOfficialChannel = true,
                scope = "NACIONAL",
                province = null,
                timestampEpochMs = nowMs,
                timestampDisplay = "Ahora · Tiempo real",
                dateKey = "2026-12-02",
                demandMw = 3210,
                availabilityMw = 1860,
                deficitMw = 1350,
                affectedCircuitsSummary = "Afectación asciende a 1,350 MW tras parada de Renté U5 y limitación en Mariel.",
                plantIncidentSummary = "Confirmada parada de CTE Renté U5 (110 MW); brigadas en enfriamiento de caldera.",
                fullText = "PARTE ESPECIAL UNE: Se eleva el déficit estimado a 1,350 MW (Demanda 3,210 MW / Disponibilidad 1,860 MW) tras confirmarse la salida de Renté U5 y baja presión en motores de Mariel.",
                sourceNote = "Canal oficial nacional verificado"
            )
            1 -> ParteReport(
                title = "Rotación de Emergencia Bloque 3 · La Habana",
                channelName = "Empresa Eléctrica La Habana",
                channelHandle = "@EmpresaElectricaHabana",
                isOfficialChannel = true,
                scope = "PROVINCIAL",
                province = "La Habana",
                timestampEpochMs = nowMs,
                timestampDisplay = "Ahora · Tiempo real",
                dateKey = "2026-12-02",
                demandMw = 735,
                availabilityMw = 495,
                deficitMw = 240,
                affectedCircuitsSummary = "Bloque 3 (Alamar, Regla, Guanabacoa) entra en rotación por déficit nacional de 1,350 MW.",
                plantIncidentSummary = null,
                fullText = "EMPRESA ELÉCTRICA LA HABANA: Por incremento del déficit nacional se adelanta la afectación del Bloque 3 en Habana del Este, Regla y Guanabacoa por 4 horas.",
                sourceNote = "Canal oficial provincial verificado"
            )
            else -> ParteReport(
                title = "Reporte Ciudadano: Caída de voltaje en Matanzas",
                channelName = "Monitor Eléctrico Ciudadano",
                channelHandle = "@MonitorElectricoCU",
                isOfficialChannel = false,
                scope = "PROVINCIAL",
                province = "Matanzas",
                timestampEpochMs = nowMs,
                timestampDisplay = "Ahora · Tiempo real",
                dateKey = "2026-12-02",
                demandMw = 270,
                availabilityMw = 145,
                deficitMw = 125,
                affectedCircuitsSummary = "Reportan corte en circuitos de Varadero Oeste y Cárdenas Centro (MT-18).",
                plantIncidentSummary = null,
                fullText = "CANAL COMUNITARIO: Usuarios reportan corte simultáneo en Cárdenas (MT-18) y zonas de Matanzas Norte. Se espera confirmación de la Empresa Eléctrica.",
                sourceNote = "Canal comunitario de Telegram (no oficial)"
            )
        }
    }

    fun getAllProvinces(): List<String> = CubaProvinces.ALL
}
