package dev.anmitali.stir.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.anmitali.stir.domain.model.WorldCity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.worldClockDataStore by preferencesDataStore(name = "stir_world_clock")

private const val SEPARATOR = "\n"

class WorldClockRepository(private val context: Context) {

    private val zoneIdsKey = stringPreferencesKey("zone_ids")

    fun observeAll(): Flow<List<WorldCity>> =
        context.worldClockDataStore.data.map { prefs -> prefs.zoneIds().map { WorldCity(it) } }

    suspend fun add(city: WorldCity) {
        context.worldClockDataStore.edit { prefs ->
            val zoneIds = prefs.zoneIds()
            if (city.zoneId !in zoneIds) {
                prefs[zoneIdsKey] = (zoneIds + city.zoneId).joinToString(SEPARATOR)
            }
        }
    }

    suspend fun remove(city: WorldCity) {
        context.worldClockDataStore.edit { prefs ->
            prefs[zoneIdsKey] = (prefs.zoneIds() - city.zoneId).joinToString(SEPARATOR)
        }
    }

    private fun Preferences.zoneIds(): List<String> =
        this[zoneIdsKey]?.split(SEPARATOR)?.filter { it.isNotEmpty() }.orEmpty()
}
