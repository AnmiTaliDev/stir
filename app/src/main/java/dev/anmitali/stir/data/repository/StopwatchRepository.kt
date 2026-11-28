package dev.anmitali.stir.data.repository

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.anmitali.stir.data.readClock
import dev.anmitali.stir.domain.model.StopwatchState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stopwatchDataStore by preferencesDataStore(name = "stir_stopwatch")

class StopwatchRepository(private val context: Context) {

    private val accumulatedKey = longPreferencesKey("accumulated_millis")
    private val startedAtKey = stringPreferencesKey("started_at")
    private val lapsKey = stringPreferencesKey("laps_millis")

    fun observe(): Flow<StopwatchState> = context.stopwatchDataStore.data.map { it.toState() }

    suspend fun start() {
        context.stopwatchDataStore.edit { it.write(it.toState().start(readClock(context))) }
    }

    suspend fun pause() {
        context.stopwatchDataStore.edit { it.write(it.toState().pause(readClock(context))) }
    }

    suspend fun lap() {
        context.stopwatchDataStore.edit { it.write(it.toState().lap(readClock(context))) }
    }

    suspend fun reset() {
        context.stopwatchDataStore.edit { it.write(StopwatchState()) }
    }

    private fun Preferences.toState() = StopwatchState(
        accumulatedMillis = this[accumulatedKey] ?: 0,
        startedAt = this[startedAtKey]?.let(::decodeClockReading),
        lapsMillis = this[lapsKey]?.split(',')?.filter { it.isNotEmpty() }?.map { it.toLong() }.orEmpty(),
    )

    private fun MutablePreferences.write(state: StopwatchState) {
        this[accumulatedKey] = state.accumulatedMillis
        val startedAt = state.startedAt
        if (startedAt == null) remove(startedAtKey) else this[startedAtKey] = encodeClockReading(startedAt)
        this[lapsKey] = state.lapsMillis.joinToString(",")
    }
}
