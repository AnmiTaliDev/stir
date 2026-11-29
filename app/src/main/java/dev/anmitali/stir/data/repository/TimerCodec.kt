package dev.anmitali.stir.data.repository

import dev.anmitali.stir.domain.model.ActiveTimer
import org.json.JSONArray
import org.json.JSONObject

fun encodeTimers(timers: List<ActiveTimer>): String {
    val array = JSONArray()
    for (timer in timers) {
        val item = JSONObject()
            .put("id", timer.id)
            .put("name", timer.name)
            .put("duration", timer.durationMillis)
            .put("left", timer.leftMillis)
        timer.startedAt?.let { item.put("startedAt", encodeClockReading(it)) }
        array.put(item)
    }
    return array.toString()
}

fun decodeTimers(text: String): List<ActiveTimer> {
    val array = JSONArray(text)
    return List(array.length()) { index ->
        val item = array.getJSONObject(index)
        ActiveTimer(
            id = item.getLong("id"),
            name = item.getString("name"),
            durationMillis = item.getLong("duration"),
            leftMillis = item.getLong("left"),
            startedAt = if (item.has("startedAt")) decodeClockReading(item.getString("startedAt")) else null,
        )
    }
}
