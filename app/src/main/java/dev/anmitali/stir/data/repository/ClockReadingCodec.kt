package dev.anmitali.stir.data.repository

import dev.anmitali.stir.domain.model.ClockReading

fun encodeClockReading(reading: ClockReading): String =
    "${reading.elapsedMillis},${reading.wallMillis},${reading.bootCount}"

fun decodeClockReading(text: String): ClockReading {
    val (elapsed, wall, bootCount) = text.split(',')
    return ClockReading(elapsed.toLong(), wall.toLong(), bootCount.toInt())
}
