package dev.anmitali.stir.ui.worldclock

import android.icu.text.TimeZoneNames
import dev.anmitali.stir.domain.model.WorldCity
import java.util.Locale

fun localizedCityNames(cities: List<WorldCity>, locale: Locale): Map<WorldCity, String> {
    val timeZoneNames = TimeZoneNames.getInstance(locale)
    return cities.associateWith { timeZoneNames.getExemplarLocationName(it.zoneId) ?: it.name }
}
