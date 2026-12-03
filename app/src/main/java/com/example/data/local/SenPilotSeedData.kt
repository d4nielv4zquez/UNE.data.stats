package com.example.data.local

import com.example.data.model.CircuitInfo
import com.example.data.model.CircuitStatus
import com.example.data.model.CubaProvinces
import com.example.data.model.DailySenStat
import com.example.data.model.ParteReport
import com.example.data.model.PlantStatus
import com.example.data.model.SourceKind
import com.example.data.model.ThermalPlant
import com.example.data.model.TrackedTelegramChannel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SenPilotSeedData {

    data class ProvincialLoadSpec(
        val shortCode: String,
        val demandShare: Float,
        val deficitFactor: Float
    )

    // Mainland demand shares sum to 1.000; Isla de la Juventud runs an isolated local system (~32 MW)
    val provincialLoadSpecs: Map<String, ProvincialLoadSpec> = mapOf(
        "Pinar del Río" to ProvincialLoadSpec("PRI", 0.048f, 1.08f),
        "Artemisa" to ProvincialLoadSpec("ART", 0.047f, 1.07f),
        "La Habana" to ProvincialLoadSpec("HAB", 0.213f, 0.66f),
        "Mayabeque" to ProvincialLoadSpec("MAY", 0.032f, 1.06f),
        "Matanzas" to ProvincialLoadSpec("MTZ", 0.070f, 1.02f),
        "Cienfuegos" to ProvincialLoadSpec("CFG", 0.035f, 1.06f),
        "Villa Clara" to ProvincialLoadSpec("VC", 0.075f, 1.10f),
        "Sancti Spíritus" to ProvincialLoadSpec("SS", 0.041f, 1.09f),
        "Ciego de Ávila" to ProvincialLoadSpec("CA", 0.041f, 1.10f),
        "Camagüey" to ProvincialLoadSpec("CMG", 0.070f, 1.11f),
        "Las Tunas" to ProvincialLoadSpec("LT", 0.040f, 1.12f),
        "Holguín" to ProvincialLoadSpec("HOL", 0.092f, 1.10f),
        "Granma" to ProvincialLoadSpec("GRA", 0.064f, 1.13f),
        "Santiago de Cuba" to ProvincialLoadSpec("SCU", 0.095f, 1.10f),
        "Guantánamo" to ProvincialLoadSpec("GTM", 0.037f, 1.14f),
        "Isla de la Juventud" to ProvincialLoadSpec("IJV", 0.000f, 0.00f)
    )

    val provincialTelegramHandles: Map<String, String> = mapOf(
        "Pinar del Río" to "@elecpinar",
        "Artemisa" to "@EEArtemisa",
        "La Habana" to "@ceelh",
        "Mayabeque" to "@electricamayabeque",
        "Matanzas" to "@EmpresaElectricaMatanzas",
        "Cienfuegos" to "@empresaelectricacienfuegos1",
        "Villa Clara" to "@electrico1895",
        "Sancti Spíritus" to "@informateessp",
        "Ciego de Ávila" to "@eecav",
        "Camagüey" to "@empresa_electrica",
        "Las Tunas" to "@eleclastunas",
        "Holguín" to "@elecholguin",
        "Granma" to "@UNE_EEG",
        "Santiago de Cuba" to "@electricastgo"
    )

    val trackedChannels: List<TrackedTelegramChannel> = listOf(
        TrackedTelegramChannel(
            handle = "cubadebate.cu/une",
            displayName = "Cubadebate · Parte Oficial UNE",
            scopeLabel = "Nacional",
            province = null,
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.cubadebate.cu/etiqueta/union-electrica/feed/",
            description = "Replica íntegro el parte diario oficial de la Unión Eléctrica y averías en CTE."
        ),
        TrackedTelegramChannel(
            handle = "unionelectrica.cu",
            displayName = "Sitio Oficial Unión Eléctrica",
            scopeLabel = "Nacional",
            province = null,
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.unionelectrica.cu/feed/",
            description = "Feed institucional directo de la OSDE Unión Eléctrica de Cuba."
        ),
        TrackedTelegramChannel(
            handle = "periodicocubano.com",
            displayName = "Periódico Cubano (Alternativo)",
            scopeLabel = "Nacional / Provincias",
            province = null,
            isOfficial = false,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.periodicocubano.com/feed/",
            description = "Fuente independiente con seguimiento diario de apagones, partes de la UNE y reportes provinciales."
        ),
        TrackedTelegramChannel(
            handle = "directoriocubano.info",
            displayName = "Directorio Cubano (Alternativo)",
            scopeLabel = "Nacional / Provincias",
            province = null,
            isOfficial = false,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.directoriocubano.info/feed/",
            description = "Portal alternativo que publica partes del SEN, horarios de bloques y avisos provinciales."
        ),
        TrackedTelegramChannel(
            handle = "oncubanews.com",
            displayName = "OnCuba News (Alternativo)",
            scopeLabel = "Nacional",
            province = null,
            isOfficial = false,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://oncubanews.com/feed/",
            description = "Cobertura periodística independiente sobre déficit energético y salidas de termoeléctricas."
        ),
        TrackedTelegramChannel(
            handle = "14ymedio.com",
            displayName = "14ymedio (Independiente)",
            scopeLabel = "Nacional / Provincias",
            province = null,
            isOfficial = false,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.14ymedio.com/rss/",
            description = "Reportes ciudadanos e independientes sobre crisis eléctrica y afectaciones en provincias."
        ),
        TrackedTelegramChannel(
            handle = "cibercuba.com",
            displayName = "CiberCuba · Apagones",
            scopeLabel = "Nacional / Provincias",
            province = null,
            isOfficial = false,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.cibercuba.com/rss.xml",
            description = "Cobertura en tiempo real de apagones, déficit en MW y reportes ciudadanos."
        ),
        TrackedTelegramChannel(
            handle = "news.google.com/sen",
            displayName = "Agregador Regional (16 provincias)",
            scopeLabel = "Todas las provincias",
            province = null,
            isOfficial = false,
            kind = SourceKind.NEWS_AGGREGATOR,
            endpointUrl = "https://news.google.com/rss/search?q=(%22Uni%C3%B3n+El%C3%A9ctrica%22+OR+%22apagones%22+OR+%22Sistema+Electroenerg%C3%A9tico%22)+Cuba&hl=es-419&gl=CU&ceid=CU:es-419",
            description = "Agregador abierto que combina prensa provincial, medios independientes y reportes de Empresa Eléctrica."
        ),
        TrackedTelegramChannel(
            handle = "tribuna.cu",
            displayName = "Tribuna de La Habana",
            scopeLabel = "La Habana",
            province = "La Habana",
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.tribuna.cu/feed/",
            description = "Prensa provincial de La Habana con rotaciones de bloques e incidencias eléctricas."
        ),
        TrackedTelegramChannel(
            handle = "giron.cu",
            displayName = "Periódico Girón (Matanzas)",
            scopeLabel = "Matanzas",
            province = "Matanzas",
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.giron.cu/feed/",
            description = "Prensa provincial de Matanzas sobre circuitos y CTE Guiteras."
        ),
        TrackedTelegramChannel(
            handle = "vanguardia.cu",
            displayName = "Vanguardia (Villa Clara)",
            scopeLabel = "Villa Clara",
            province = "Villa Clara",
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.vanguardia.cu/feed/",
            description = "Prensa provincial de Villa Clara."
        ),
        TrackedTelegramChannel(
            handle = "escambray.cu",
            displayName = "Escambray (Sancti Spíritus)",
            scopeLabel = "Sancti Spíritus",
            province = "Sancti Spíritus",
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.escambray.cu/feed/",
            description = "Prensa provincial de Sancti Spíritus."
        ),
        TrackedTelegramChannel(
            handle = "sierramaestra.cu",
            displayName = "Sierra Maestra (Santiago)",
            scopeLabel = "Santiago de Cuba",
            province = "Santiago de Cuba",
            isOfficial = true,
            kind = SourceKind.RSS_FEED,
            endpointUrl = "https://www.sierramaestra.cu/feed/",
            description = "Prensa provincial de Santiago de Cuba."
        ),
        TrackedTelegramChannel(
            handle = "@ceelh",
            displayName = "Empresa Eléctrica La Habana",
            scopeLabel = "La Habana",
            province = "La Habana",
            isOfficial = true,
            kind = SourceKind.TELEGRAM_PUBLIC,
            endpointUrl = "https://t.me/s/ceelh",
            description = "Canal oficial de Telegram de La Habana."
        ),
        TrackedTelegramChannel(
            handle = "@EmpresaElectricaMatanzas",
            displayName = "Empresa Eléctrica Matanzas",
            scopeLabel = "Matanzas",
            province = "Matanzas",
            isOfficial = true,
            kind = SourceKind.TELEGRAM_PUBLIC,
            endpointUrl = "https://t.me/s/EmpresaElectricaMatanzas",
            description = "Canal oficial de Telegram de Matanzas."
        ),
        TrackedTelegramChannel(
            handle = "@electrico1895",
            displayName = "Empresa Eléctrica Villa Clara",
            scopeLabel = "Villa Clara",
            province = "Villa Clara",
            isOfficial = true,
            kind = SourceKind.TELEGRAM_PUBLIC,
            endpointUrl = "https://t.me/s/electrico1895",
            description = "Canal oficial de Telegram de Villa Clara."
        ),
        TrackedTelegramChannel(
            handle = "@electricastgo",
            displayName = "Empresa Eléctrica Santiago",
            scopeLabel = "Santiago de Cuba",
            province = "Santiago de Cuba",
            isOfficial = true,
            kind = SourceKind.TELEGRAM_PUBLIC,
            endpointUrl = "https://t.me/s/electricastgo",
            description = "Canal oficial de Telegram de Santiago de Cuba."
        )
    )

    val thermalPlants: List<ThermalPlant> = listOf(
        ThermalPlant(
            id = "cte_rente",
            name = "CTE Antonio Maceo (Renté)",
            shortName = "CTE Renté",
            province = "Santiago de Cuba",
            unitStatusSummary = "Unidades térmicas monitoreadas por partes UNE",
            status = PlantStatus.AVERIA.name,
            availableMw = 165,
            capacityMw = 380,
            incidentNote = "Referencia inicial offline; se actualiza automáticamente al sincronizar el parte nacional.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = true
        ),
        ThermalPlant(
            id = "cte_felton",
            name = "CTE Lidio Ramón Pérez (Felton)",
            shortName = "CTE Felton",
            province = "Holguín",
            unitStatusSummary = "Unidad 1 · Unidad 2",
            status = PlantStatus.AVERIA.name,
            availableMw = 215,
            capacityMw = 480,
            incidentNote = "Referencia inicial offline; se actualiza con cada parte UNE.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = true
        ),
        ThermalPlant(
            id = "cte_nuevitas",
            name = "CTE 10 de Octubre (Nuevitas)",
            shortName = "CTE Nuevitas",
            province = "Camagüey",
            unitStatusSummary = "Unidades 5 y 6",
            status = PlantStatus.MANTENIMIENTO.name,
            availableMw = 105,
            capacityMw = 230,
            incidentNote = "Referencia inicial offline; pendiente de sincronización en vivo.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_guiteras",
            name = "CTE Antonio Guiteras",
            shortName = "CTE Guiteras",
            province = "Matanzas",
            unitStatusSummary = "Bloque único de generación base",
            status = PlantStatus.OPERATIVA.name,
            availableMw = 245,
            capacityMw = 295,
            incidentNote = "Referencia inicial offline; pendiente de sincronización en vivo.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_santa_cruz",
            name = "CTE Ernesto Guevara (Santa Cruz)",
            shortName = "CTE Santa Cruz",
            province = "Mayabeque",
            unitStatusSummary = "Unidades 1, 2 y 3",
            status = PlantStatus.MANTENIMIENTO.name,
            availableMw = 155,
            capacityMw = 260,
            incidentNote = "Referencia inicial offline; pendiente de sincronización en vivo.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_mariel",
            name = "CTE Máximo Gómez (Mariel)",
            shortName = "CTE Mariel",
            province = "Artemisa",
            unitStatusSummary = "Unidades 6 y 8 + motores",
            status = PlantStatus.LIMITADA.name,
            availableMw = 175,
            capacityMw = 270,
            incidentNote = "Referencia inicial offline; pendiente de sincronización en vivo.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "cte_cienfuegos",
            name = "CTE Carlos Manuel de Céspedes",
            shortName = "CTE Cienfuegos",
            province = "Cienfuegos",
            unitStatusSummary = "Unidades 3 y 4",
            status = PlantStatus.OPERATIVA.name,
            availableMw = 260,
            capacityMw = 300,
            incidentNote = "Referencia inicial offline; pendiente de sincronización en vivo.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = false
        ),
        ThermalPlant(
            id = "energas_patanas",
            name = "Energás y Generación Distribuida",
            shortName = "Energás / Fuel",
            province = "Varios polos",
            unitStatusSummary = "Boca de Jaruco, Varadero y motores distribuidos",
            status = PlantStatus.LIMITADA.name,
            availableMw = 620,
            capacityMw = 940,
            incidentNote = "Referencia inicial offline; depende de disponibilidad de combustible.",
            lastUpdated = "Base local",
            isCriticalNationalImpact = false
        )
    )

    fun initialPartes(nowMs: Long): List<ParteReport> {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))
        return listOf(
            ParteReport(
                externalId = "baseline_offline_national",
                title = "Referencia local · Esperando sincronización en vivo",
                channelName = "Cubadebate / UNE (caché inicial)",
                channelHandle = "cubadebate.cu",
                isOfficialChannel = true,
                scope = "NACIONAL",
                province = null,
                timestampEpochMs = nowMs - 3600_000L,
                timestampDisplay = "Caché offline",
                dateKey = dateKey,
                demandMw = 2950,
                availabilityMw = 1200,
                deficitMw = 1750,
                affectedCircuitsSummary = "Conectando con fuentes públicas reales (Cubadebate, UNE, Granma y Noticias SEN)...",
                plantIncidentSummary = "Sincroniza en vivo para obtener las averías y mantenimientos del día.",
                fullText = "Esta tarjeta actúa como respaldo inicial sin conexión. Al pulsar 'Actualizar en vivo' o al abrir la app con internet, Pulso SEN descarga los partes reales publicados en Cubadebate, unionelectrica.cu, Granma, agregadores de noticias y canales públicos de Telegram.",
                sourceNote = "Respaldo inicial offline",
                sourceUrl = "https://www.cubadebate.cu/etiqueta/union-electrica/",
                isLiveNetworkSource = false
            )
        )
    }

    val initialCircuits: List<CircuitInfo> = listOf(
        CircuitInfo("hab_1142", "La Habana", "C-1142", "Plaza de la Revolución", "Vedado Sur, Calle 23 a Zapata", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación 4h", "Ver parte diario", "@ceelh", true, isStarred = true),
        CircuitInfo("hab_204", "La Habana", "C-204", "Diez de Octubre", "Santos Suárez, Víbora", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación 4h", "Ver parte diario", "@ceelh", true, isStarred = true),
        CircuitInfo("hab_318", "La Habana", "C-318", "Playa", "Miramar, Kohly, Almendares", "Bloque 4", CircuitStatus.PROXIMO.name, "Según déficit", "Rotación B4", "@ceelh", true),
        CircuitInfo("hab_411", "La Habana", "C-411", "Boyeros", "Fontanar, Wajay, Abel Santamaría", "Bloque 1", CircuitStatus.CON_SERVICIO.name, "Bloque 1", "Rotación B1", "@ceelh", true),
        CircuitInfo("hab_509", "La Habana", "C-509", "Habana del Este", "Alamar Zonas 6 y 8", "Bloque 3", CircuitStatus.CON_SERVICIO.name, "Bloque 3", "Rotación B3", "@ceelh", true),
        CircuitInfo("mat_18", "Matanzas", "MT-18", "Cárdenas", "Centro Histórico, Versalles Cárdenas", "Bloque A", CircuitStatus.AFECTADO.name, "Rotación", "Ver @EmpresaElectricaMatanzas", "@EmpresaElectricaMatanzas", true, isStarred = true),
        CircuitInfo("mat_07", "Matanzas", "MT-07", "Matanzas", "Versalles, Pueblo Nuevo", "Bloque B", CircuitStatus.PROXIMO.name, "Rotación", "Ver @EmpresaElectricaMatanzas", "@EmpresaElectricaMatanzas", true),
        CircuitInfo("scu_14", "Santiago de Cuba", "SC-14", "Santiago de Cuba", "Vista Alegre, Sueño", "Bloque 1", CircuitStatus.AFECTADO.name, "Rotación", "Ver @electricastgo", "@electricastgo", true),
        CircuitInfo("scu_22", "Santiago de Cuba", "SC-22", "Santiago de Cuba", "José Martí, Altamira", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación", "Ver @electricastgo", "@electricastgo", true),
        CircuitInfo("vcl_09", "Villa Clara", "VC-09", "Santa Clara", "Condado Sur, Vigía", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación", "Ver @electrico1895", "@electrico1895", true),
        CircuitInfo("pri_04", "Pinar del Río", "PR-04", "Pinar del Río", "Hermanos Cruz, Centro", "Bloque 1", CircuitStatus.AFECTADO.name, "Rotación", "Ver @elecpinar", "@elecpinar", true),
        CircuitInfo("art_12", "Artemisa", "AR-12", "Artemisa", "Zona Urbana, Cañas", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación", "Ver @EEArtemisa", "@EEArtemisa", true),
        CircuitInfo("may_06", "Mayabeque", "MY-06", "San José de las Lajas", "Centro, Jamaica", "Bloque 3", CircuitStatus.PROXIMO.name, "Rotación", "Ver @electricamayabeque", "@electricamayabeque", true),
        CircuitInfo("cfg_05", "Cienfuegos", "CF-05", "Cienfuegos", "Punta Gorda, Pueblo Griffo", "Bloque 1", CircuitStatus.CON_SERVICIO.name, "Rotación", "Ver @empresaelectricacienfuegos1", "@empresaelectricacienfuegos1", true),
        CircuitInfo("ssp_08", "Sancti Spíritus", "SS-08", "Sancti Spíritus", "Los Olivos, Colón", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación", "Ver @informateessp", "@informateessp", true),
        CircuitInfo("cav_11", "Ciego de Ávila", "CA-11", "Ciego de Ávila", "Micro A, Vista Hermosa", "Bloque 4", CircuitStatus.AFECTADO.name, "Rotación", "Ver @eecav", "@eecav", true),
        CircuitInfo("cmg_19", "Camagüey", "CM-19", "Camagüey", "La Vigía, Garrido", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación", "Ver @empresa_electrica", "@empresa_electrica", true),
        CircuitInfo("ltu_07", "Las Tunas", "LT-07", "Las Tunas", "Buena Vista, Velázquez", "Bloque 1", CircuitStatus.AFECTADO.name, "Rotación", "Ver @eleclastunas", "@eleclastunas", true),
        CircuitInfo("hol_15", "Holguín", "HG-15", "Holguín", "Peralta, Pueblo Nuevo", "Bloque 3", CircuitStatus.AFECTADO.name, "Rotación", "Ver @elecholguin", "@elecholguin", true),
        CircuitInfo("gra_10", "Granma", "GR-10", "Bayamo", "Jesús Menéndez, El Valle", "Bloque 2", CircuitStatus.AFECTADO.name, "Rotación", "Ver @UNE_EEG", "@UNE_EEG", true),
        CircuitInfo("gtm_03", "Guantánamo", "GT-03", "Guantánamo", "Caribe, Centro Sur", "Bloque 1", CircuitStatus.AFECTADO.name, "Rotación", "Ver prensa local", "Prensa Guantánamo", true),
        CircuitInfo("ijv_02", "Isla de la Juventud", "IJ-02", "Nueva Gerona", "Sierra Caballos, Micro 70", "Sistema local", CircuitStatus.CON_SERVICIO.name, "Estable", "Sistema aislado", "EE Isla de la Juventud", true)
    )

    fun initialDailyStats(nowMs: Long = System.currentTimeMillis()): List<DailySenStat> {
        val list = mutableListOf<DailySenStat>()
        val dateKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLabelFmt = SimpleDateFormat("dd MMM", Locale.forLanguageTag("es"))
        val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val monthLabelFmt = SimpleDateFormat("MMM yyyy", Locale.forLanguageTag("es"))

        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }

        // Build 4 previous months (5 checkpoints each) + last 30 days dynamically anchored to today
        for (monthOffset in 4 downTo 2) {
            val mCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -monthOffset) }
            val mKey = monthKeyFmt.format(mCal.time)
            val mLabel = monthLabelFmt.format(mCal.time).replaceFirstChar { it.uppercase() }
            for (dayNum in listOf(3, 9, 15, 21, 27)) {
                mCal.set(Calendar.DAY_OF_MONTH, dayNum)
                val dDate = mCal.time
                val demand = 3100 + ((dayNum % 4) * 55)
                val deficit = 1380 + ((dayNum % 3) * 110)
                val avail = (demand - deficit).coerceAtLeast(950)
                list.add(
                    DailySenStat(
                        dateKey = dateKeyFmt.format(dDate),
                        dayLabel = dayLabelFmt.format(dDate),
                        monthKey = mKey,
                        monthLabel = mLabel,
                        maxDemandMw = demand,
                        availabilityAtPeakMw = avail,
                        maxDeficitMw = deficit,
                        outageHoursAvg = (deficit / 115f).coerceIn(8f, 16f),
                        mainPlantIssue = "Referencia histórica mensual (se actualiza con partes sincronizados)",
                        officialReportsCount = 2,
                        communityReportsCount = 3
                    )
                )
            }
        }

        // Last 30 days ending today
        for (daysAgo in 29 downTo 0) {
            val dCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val dDate = dCal.time
            val wave = ((daysAgo * 5) % 4) - 1
            val demand = 2850 + wave * 65
            val deficit = (1580 + wave * 95).coerceIn(1150, 1880)
            val avail = (demand - deficit).coerceAtLeast(950)
            list.add(
                DailySenStat(
                    dateKey = dateKeyFmt.format(dDate),
                    dayLabel = dayLabelFmt.format(dDate),
                    monthKey = monthKeyFmt.format(dDate),
                    monthLabel = monthLabelFmt.format(dDate).replaceFirstChar { it.uppercase() },
                    maxDemandMw = demand,
                    availabilityAtPeakMw = avail,
                    maxDeficitMw = deficit,
                    outageHoursAvg = (deficit / 115f).coerceIn(8f, 16.5f),
                    mainPlantIssue = if (daysAgo == 0) {
                        "Se actualizará automáticamente con el parte oficial del día"
                    } else {
                        "Serie histórica base · déficit por salidas en CTE y combustible"
                    },
                    officialReportsCount = 1,
                    communityReportsCount = 2
                )
            )
        }

        return list.distinctBy { it.dateKey }.sortedBy { it.dateKey }
    }

    fun getAllProvinces(): List<String> = CubaProvinces.ALL
}
