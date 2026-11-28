package dev.anmitali.stir.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.anmitali.stir.domain.model.DEFAULT_TIMER_DURATION_MILLIS
import dev.anmitali.stir.domain.model.TimerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.timerDataStore by preferencesDataStore(name = "stir_timer")

class TimerRepository(private val context: Context) {

    private val durationKey = longPreferencesKey("duration_millis")
    private val leftKey = longPreferencesKey("left_millis")
    private val startedAtKey = stringPreferencesKey("started_at")

    fun observe(): Flow<TimerState> = context.timerDataStore.data.map { it.toState() }

    suspend fun get(): TimerState = observe().first()

    suspend fun save(state: TimerState) {
        context.timerDataStore.edit { prefs ->
            prefs[durationKey] = state.durationMillis
            val left = state.leftMillis
            if (left == null) prefs.remove(leftKey) else prefs[leftKey] = left
            val startedAt = state.startedAt
            if (startedAt == null) prefs.remove(startedAtKey) else prefs[startedAtKey] = encodeClockReading(startedAt)
        }
    }

    private fun Preferences.toState() = TimerState(
        durationMillis = this[durationKey] ?: DEFAULT_TIMER_DURATION_MILLIS,
        leftMillis = this[leftKey],
        startedAt = this[startedAtKey]?.let(::decodeClockReading),
    )
}
