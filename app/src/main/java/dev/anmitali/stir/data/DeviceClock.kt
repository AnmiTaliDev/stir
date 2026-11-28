package dev.anmitali.stir.data

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import dev.anmitali.stir.domain.model.ClockReading

fun readClock(context: Context): ClockReading = ClockReading(
    elapsedMillis = SystemClock.elapsedRealtime(),
    wallMillis = System.currentTimeMillis(),
    bootCount = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0),
)
