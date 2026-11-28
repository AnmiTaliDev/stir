package dev.anmitali.stir.domain.model

data class ClockReading(
    val elapsedMillis: Long,
    val wallMillis: Long,
    val bootCount: Int,
) {
    fun millisUntil(later: ClockReading): Long {
        val difference = if (bootCount == later.bootCount) {
            later.elapsedMillis - elapsedMillis
        } else {
            later.wallMillis - wallMillis
        }
        return difference.coerceAtLeast(0)
    }
}
