package dev.anmitali.stir.data.repository

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.anmitali.stir.domain.model.ActiveTimer
import dev.anmitali.stir.domain.model.DEFAULT_TIMER_DURATION_MILLIS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.timerDataStore by preferencesDataStore(name = "stir_timer")

class TimerRepository(private val context: Context) {

    private val timersKey = stringPreferencesKey("timers")
    private val lastIdKey = longPreferencesKey("last_id")
    private val lastDurationKey = longPreferencesKey("duration_millis")

    fun observeAll(): Flow<List<ActiveTimer>> = context.timerDataStore.data.map { it.timers() }

    fun observeLastDuration(): Flow<Long> =
        context.timerDataStore.data.map { it[lastDurationKey] ?: DEFAULT_TIMER_DURATION_MILLIS }

    suspend fun getAll(): List<ActiveTimer> = observeAll().first()

    suspend fun get(id: Long): ActiveTimer? = getAll().firstOrNull { it.id == id }

    suspend fun add(timer: ActiveTimer): ActiveTimer {
        var added = timer
        context.timerDataStore.edit { prefs ->
            val id = (prefs[lastIdKey] ?: 0) + 1
            added = timer.copy(id = id)
            prefs[lastIdKey] = id
            prefs[lastDurationKey] = timer.durationMillis
            prefs.write(prefs.timers() + added)
        }
        return added
    }

    suspend fun update(timer: ActiveTimer) {
        context.timerDataStore.edit { prefs ->
            prefs.write(prefs.timers().map { if (it.id == timer.id) timer else it })
        }
    }

    suspend fun remove(id: Long) {
        context.timerDataStore.edit { prefs ->
            prefs.write(prefs.timers().filterNot { it.id == id })
        }
    }

    private fun Preferences.timers(): List<ActiveTimer> = this[timersKey]?.let(::decodeTimers).orEmpty()

    private fun MutablePreferences.write(timers: List<ActiveTimer>) {
        this[timersKey] = encodeTimers(timers)
    }
}
