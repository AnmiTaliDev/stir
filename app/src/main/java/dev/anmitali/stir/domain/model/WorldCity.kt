package dev.anmitali.stir.domain.model

import java.time.ZoneId

private val CITY_ZONE_AREAS = setOf(
    "Africa",
    "America",
    "Antarctica",
    "Arctic",
    "Asia",
    "Atlantic",
    "Australia",
    "Europe",
    "Indian",
    "Pacific",
)

data class WorldCity(val zoneId: String) {
    val name: String get() = zoneId.substringAfterLast('/').replace('_', ' ')
    val area: String get() = zoneId.substringBeforeLast('/').replace('_', ' ')
}

fun availableWorldCities(): List<WorldCity> =
    ZoneId.getAvailableZoneIds()
        .filter { it.substringBefore('/') in CITY_ZONE_AREAS }
        .map { WorldCity(it) }
        .sortedWith(compareBy({ it.name }, { it.zoneId }))
